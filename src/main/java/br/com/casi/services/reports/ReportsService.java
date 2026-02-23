package br.com.casi.services.reports;

import br.com.casi.dtos.individuo.IndividuoResponseDTO;   // ajuste se necessário
import br.com.casi.dtos.reports.AtendimentoIndividuoReportDTO;
import br.com.casi.dtos.reports.AtendimentoReportItemDTO;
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