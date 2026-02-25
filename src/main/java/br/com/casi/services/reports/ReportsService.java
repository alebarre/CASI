package br.com.casi.services.reports;

import br.com.casi.dtos.individuo.IndividuoResponseDTO;   // ajuste se necessário
import br.com.casi.dtos.reports.*;
import br.com.casi.dtos.registro.RegistroItemDTO;
import br.com.casi.mappers.IndividuoMapper;               // ajuste se no seu projeto o mapper está em br.com.casi.mappers
import br.com.casi.models.individuo.Individuo;
import br.com.casi.models.registro.Registro;
import br.com.casi.models.registro.RegistroAcao;
import br.com.casi.models.registro.RegistroSituacao;
import br.com.casi.models.registro.RegistroVulnerabilidade;
import br.com.casi.repositories.RegistroRepository;
import br.com.casi.services.IndividuoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportsService {

    private final RegistroRepository registroRepo;
    private final IndividuoService individuoService;

    public ReportsService(RegistroRepository registroRepo, IndividuoService individuoService) {
        this.registroRepo = registroRepo;
        this.individuoService = individuoService;
    }

    // ==========================
    // RELATÓRIO GERAL (NOVO)
    // ==========================
    @Transactional(readOnly = true)
    public RelatorioGeralDTO relatorioGeral(LocalDate from, LocalDate to) {
        LocalDate f = (from != null) ? from : LocalDate.of(1900, 1, 1);
        LocalDate t = (to != null) ? to : LocalDate.of(3000, 12, 31);

        long totalRegistros = registroRepo.countRegistrosNoPeriodo(f, t);
        long individuosUnicos = registroRepo.countIndividuosUnicosNoPeriodo(f, t);

        int topN = 10;

        List<RankingItemDTO> porTipo = toRanking(registroRepo.countPorTipo(f, t), totalRegistros, topN);
        List<RankingItemDTO> porStatus = toRanking(registroRepo.countPorStatus(f, t), totalRegistros, topN);
        List<RankingItemDTO> vulnerabilidadesTop = toRanking(registroRepo.countPorVulnerabilidade(f, t), totalRegistros, topN);

        List<RankingItemDTO> porProvinciaTop = toRanking(registroRepo.countPorProvincia(f, t), totalRegistros, topN);
        List<RankingItemDTO> porMunicipioTop = toRanking(registroRepo.countPorMunicipio(f, t), totalRegistros, topN);

        List<SerieMensalDTO> serieMensal = registroRepo.serieMensal(f, t).stream()
                .map(arr -> new SerieMensalDTO(String.valueOf(arr[0]), ((Number) arr[1]).longValue()))
                .toList();

        ReportHeaderDTO header = buildHeaderGeral(f, t);

        return new RelatorioGeralDTO(
                header,
                totalRegistros,
                individuosUnicos,
                porTipo,
                porStatus,
                vulnerabilidadesTop,
                porProvinciaTop,
                porMunicipioTop,
                serieMensal
        );
    }

    private ReportHeaderDTO buildHeaderGeral(LocalDate from, LocalDate to) {
        String titulo = "Relatório Geral de Atendimentos e Casos — CASI";

        String descricao =
                "Este relatório consolida os registros (atendimentos/casos) cadastrados no período selecionado. " +
                        "Ele apresenta totais, distribuição por tipo e status, vulnerabilidades mais recorrentes e a distribuição " +
                        "geográfica (por província e município). Use este relatório para monitorar volume de atendimentos, " +
                        "identificar padrões e apoiar decisões de priorização e encaminhamento.";

        List<String> comoLer = List.of(
                "Total de Registros: quantidade de registros no período (linhas do legado normalizadas).",
                "Indivíduos Únicos: total de pessoas distintas que possuem ao menos um registro no período.",
                "Por Tipo / Por Status: contagem agregada por Reg_Tipo e Reg_Status.",
                "Vulnerabilidades (Top): vulnerabilidades mais recorrentes no período (por contagem).",
                "Distribuição Geográfica: registros agrupados por província e município (Top 10).",
                "Série Mensal: quantidade de registros por mês (YYYY-MM) no período."
        );

        String fonte = "Base: Cadastros.csv (indivíduos) + Temp.csv (registros), importados e normalizados no banco.";

        return new ReportHeaderDTO(
                titulo,
                descricao,
                comoLer,
                from,
                to,
                OffsetDateTime.now(),
                fonte
        );
    }

    private static List<RankingItemDTO> toRanking(List<Object[]> rows, long totalBase, int topN) {
        if (rows == null) return List.of();

        List<RankingItemDTO> all = rows.stream()
                .map(arr -> {
                    String label = (arr[0] == null) ? "N/D" : String.valueOf(arr[0]).trim();
                    long total = ((Number) arr[1]).longValue();
                    double pct = (totalBase <= 0) ? 0.0 : (total * 100.0 / totalBase);
                    return new RankingItemDTO(label, total, pct);
                })
                .collect(Collectors.toList());

        return all.stream().limit(topN).toList();
    }

    @Transactional(readOnly = true)
    public AtendimentoIndividuoReportDTO relatorioAtendimentosIndividuo(UUID individuoId, LocalDate from, LocalDate to) {

        // Defaults (se vier vazio)
        LocalDate f = (from != null) ? from : LocalDate.of(1900, 1, 1);
        LocalDate t = (to != null) ? to : LocalDate.of(3000, 12, 31);

        Individuo individuo = individuoService.getOrThrow(individuoId);
        IndividuoResponseDTO individuoDTO = IndividuoMapper.toResponse(individuo);

        List<Registro> regs = registroRepo.findByIndividuoIdAndDataRegistroBetweenOrderByDataRegistroAsc(individuoId, f, t);

        List<AtendimentoReportItemDTO> itens = regs.stream().map(this::toItem).toList();

        Map<String, Long> porTipo = regs.stream()
                .collect(Collectors.groupingBy(Registro::getTipo, LinkedHashMap::new, Collectors.counting()));

        Map<String, Long> porStatus = regs.stream()
                .collect(Collectors.groupingBy(Registro::getStatus, LinkedHashMap::new, Collectors.counting()));

        // vulnerabilidades top (contagem)
        Map<String, Long> vulCount = regs.stream()
                .flatMap(r -> r.getVulnerabilidades().stream())
                .map(RegistroVulnerabilidade::getVulnerabilidade)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .collect(Collectors.groupingBy(v -> v, LinkedHashMap::new, Collectors.counting()));

        return new AtendimentoIndividuoReportDTO(
                individuoDTO,
                f,
                t,
                regs.size(),
                porTipo,
                porStatus,
                vulCount,
                itens
        );
    }

    private AtendimentoReportItemDTO toItem(Registro r) {
        List<RegistroItemDTO> situacoes = r.getSituacoes().stream()
                .map(this::toItemDTO)
                .toList();

        List<RegistroItemDTO> acoes = r.getAcoes().stream()
                .map(this::toItemDTO)
                .toList();

        List<String> vuls = r.getVulnerabilidades().stream()
                .map(RegistroVulnerabilidade::getVulnerabilidade)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .distinct()
                .toList();

        return new AtendimentoReportItemDTO(
                r.getId(),
                r.getDataRegistro(),
                r.getTipo(),
                r.getStatus(),
                r.getOrigem(),
                r.getResponsavelNome(),
                r.getResponsavelTipo(),
                r.getTexto(),
                situacoes,
                acoes,
                vuls
        );
    }

    private RegistroItemDTO toItemDTO(RegistroSituacao s) {
        return new RegistroItemDTO(s.getOrdem(), s.getDescricao(), s.getArea());
    }

    private RegistroItemDTO toItemDTO(RegistroAcao a) {
        return new RegistroItemDTO(a.getOrdem(), a.getDescricao(), a.getArea());
    }
}