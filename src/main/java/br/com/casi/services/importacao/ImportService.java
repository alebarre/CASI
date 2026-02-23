package br.com.casi.services.importacao;

import br.com.casi.dtos.importacao.ImportResultDTO;
import br.com.casi.models.individuo.Individuo;
import br.com.casi.models.individuo.Sexo;
import br.com.casi.models.localidade.LocalidadeAporte;
import br.com.casi.models.registro.OrigemRegistro;
import br.com.casi.models.registro.Registro;
import br.com.casi.models.registro.RegistroAcao;
import br.com.casi.models.registro.RegistroSituacao;
import br.com.casi.models.registro.RegistroVulnerabilidade;
import br.com.casi.models.registro.TipoResponsavel;
import br.com.casi.repositories.IndividuoRepository;
import br.com.casi.repositories.LocalidadeRepository;
import br.com.casi.repositories.RegistroRepository;
import br.com.casi.util.CsvUtil;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.Charset;
import java.time.LocalDate;
import java.util.*;

/**
 * Serviço responsável por importar o legado (Excel/CSV) para o modelo normalizado do banco.
 *
 * Características importantes para satisfazer a importação:
 * - Lê os CSVs em ISO-8859-1 (acentos do arquivo legado).
 * - Aportes: carrega hierarquia geográfica (província/município/comuna/aldeia).
 * - Cadastros: cria/atualiza indivíduos (dedupe por Cod_Sigas).
 * - Registros: cria registros e normaliza slots 1..5 para listas 1..N (sem buracos).
 * - Faz limpeza de strings (NBSP, trim) e tratamento básico de dados “sujos” do legado.
 */
@Service
public class ImportService {

  /**
   * Charset do legado. Os arquivos vieram em ISO-8859-1 (Latin-1).
   */
  private static final Charset LEGACY_CHARSET = Charset.forName("ISO-8859-1");

  private final IndividuoRepository individuoRepo;
  private final RegistroRepository registroRepo;
  private final LocalidadeRepository localidadeRepo;

  public ImportService(IndividuoRepository individuoRepo, RegistroRepository registroRepo, LocalidadeRepository localidadeRepo) {
    this.individuoRepo = individuoRepo;
    this.registroRepo = registroRepo;
    this.localidadeRepo = localidadeRepo;
  }

  /**
   * Importa Aportes.csv.
   *
   * - Ler o CSV e, para cada linha válida, inserir um registro de localidade.
   * - Usamos apenas a parte “vertical” (Provincia/Municipio/Comuna/Aldeia), que alimenta combos no frontend.
   *
   * Observação:
   * - Hoje não há dedupe/upsert aqui. Se você rodar duas vezes, vai duplicar localidades.
   *   (Se quiser, podemos ajustar para TRUNCATE + LOAD ou deduplicar por chave composta.)
   */
  @Transactional
  public ImportResultDTO importAportes(MultipartFile file) throws IOException {
    List<CSVRecord> records = CsvUtil.parse(file.getInputStream(), LEGACY_CHARSET);

    int processed = 0, inserted = 0, updated = 0, skipped = 0;

    for (CSVRecord r : records) {
      processed++;

      String provincia = CsvUtil.get(r, "Provincia");
      String municipio = CsvUtil.get(r, "Municipio");
      String comuna = CsvUtil.get(r, "Comuna");
      String aldeia = CsvUtil.get(r, "Aldeia");

      // Regras mínimas para uma localidade “válida”
      if (provincia == null || municipio == null) {
        skipped++;
        continue;
      }

      LocalidadeAporte l = new LocalidadeAporte();
      l.setProvincia(provincia);
      l.setMunicipio(municipio);
      l.setComuna(comuna);
      l.setAldeia(aldeia);

      localidadeRepo.save(l);
      inserted++;
    }

    return new ImportResultDTO("Aportes.csv", processed, inserted, updated, skipped);
  }

  /**
   * Importa Cadastros.csv.
   *
   * - Ler o CSV e criar/atualizar indivíduos usando Cod_Sigas como chave única.
   * - Converter data de nascimento (Dia/Mês/Ano) para LocalDate.
   * - Normalizar “Nome” porque no legado alguns valores vêm contaminados (ex.: “41969 N'HareaMasculino”).
   * - Remover NBSP e espaços estranhos vindos do Excel.
   */
  @Transactional
  public ImportResultDTO importCadastros(MultipartFile file) throws IOException {
    List<CSVRecord> records = CsvUtil.parse(file.getInputStream(), LEGACY_CHARSET);

    int processed = 0, inserted = 0, updated = 0, skipped = 0;

    for (CSVRecord r : records) {
      processed++;

      String cod = CsvUtil.get(r, "Cod_Sigas");
      String nomeRaw = CsvUtil.get(r, "Nome");
      String sexoStr = CsvUtil.get(r, "Sexo");
      String dia = CsvUtil.get(r, "Nasc_Dia");
      String mes = CsvUtil.get(r, "Nasc_Mes");
      String ano = CsvUtil.get(r, "Nasc_Ano");

      String aldeia = CsvUtil.get(r, "Aldeia");
      String comuna = CsvUtil.get(r, "Comuna");
      String municipio = CsvUtil.get(r, "Municipio");
      String provincia = CsvUtil.get(r, "Provincia");
      String nacao = CsvUtil.get(r, "Nacao");

      // Se faltar um dos campos essenciais, não dá para importar com segurança.
      if (cod == null || nomeRaw == null || sexoStr == null || dia == null || mes == null || ano == null || municipio == null) {
        skipped++;
        continue;
      }

      Sexo sexo = parseSexo(sexoStr);
      if (sexo == null) {
        skipped++;
        continue;
      }

      LocalDate dataNasc;
      try {
        dataNasc = toDate(dia, mes, ano);
      } catch (Exception e) {
        skipped++;
        continue;
      }

      String nome = limparNome(nomeRaw);

      // Dedupe por Cod_Sigas (chave única do legado)
      Optional<Individuo> opt = individuoRepo.findByCodSigasIgnoreCase(cod);
      Individuo i = opt.orElseGet(Individuo::new);
      boolean isNew = opt.isEmpty();

      i.setCodSigas(cod);
      i.setNome(nome);
      i.setSexo(sexo);
      i.setDataNascimento(dataNasc);

      i.setNacao((nacao == null || nacao.isBlank()) ? "Angola" : nacao);
      i.setProvincia(provincia);
      i.setMunicipio(municipio);
      i.setComuna(comuna);
      i.setAldeia(aldeia);

      individuoRepo.save(i);
      if (isNew) inserted++; else updated++;
    }

    return new ImportResultDTO("Cadastros.csv", processed, inserted, updated, skipped);
  }

  /**
   * Importa Temp.csv (registros/atendimentos).
   *
   * - Cada linha do Temp.csv vira um Registro.
   * - Registro é vinculado ao Indivíduo via Cod_Sigas (por isso: cadastros precisam ser importados antes).
   * - Converte data do registro (Reg_Dia/Reg_Mes/Reg_Ano) para LocalDate.
   * - Mapeia responsável: preferencialmente Técnico; senão Ativista.
   * - Normaliza vulnerabilidades: quebra por delimitadores, remove duplicatas, remove vazios.
   * - NORMALIZA slots 1..5 de Situações/Ações:
   *     - No legado pode existir Reg_Sit_5 sem Reg_Sit_2..4.
   *     - No banco, compactamos para 1..N (sem buracos) para manter paridade com o comportamento/validações do sistema web.
   */
  @Transactional
  public ImportResultDTO importRegistros(MultipartFile file) throws IOException {
    List<CSVRecord> records = CsvUtil.parse(file.getInputStream(), LEGACY_CHARSET);

    int processed = 0, inserted = 0, updated = 0, skipped = 0;

    for (CSVRecord r : records) {
      processed++;

      // 1) Precisamos do Cod_Sigas para vincular ao indivíduo
      String cod = CsvUtil.get(r, "Cod_Sigas");
      if (cod == null) {
        skipped++;
        continue;
      }

      // 2) O indivíduo precisa existir (ordem de importação: Cadastros antes)
      Individuo individuo = individuoRepo.findByCodSigasIgnoreCase(cod).orElse(null);
      if (individuo == null) {
        skipped++;
        continue;
      }

      // 3) Campos essenciais do registro
      String regDia = CsvUtil.get(r, "Reg_Dia");
      String regMes = CsvUtil.get(r, "Reg_Mes");
      String regAno = CsvUtil.get(r, "Reg_Ano");
      String tipo = CsvUtil.get(r, "Reg_Tipo");
      String status = CsvUtil.get(r, "Reg_Status");

      if (regDia == null || regMes == null || regAno == null || tipo == null || status == null) {
        skipped++;
        continue;
      }

      LocalDate dataRegistro;
      try {
        dataRegistro = toDate(regDia, regMes, regAno);
      } catch (Exception e) {
        skipped++;
        continue;
      }

      // 4) Monta o registro principal
      Registro reg = new Registro();
      reg.setIndividuo(individuo);
      reg.setDataRegistro(dataRegistro);
      reg.setTipo(tipo);
      reg.setStatus(status);

      // Texto livre do legado (ex.: “Busca Com”, “Busca Mun”, etc.)
      reg.setTexto(CsvUtil.get(r, "Registro"));

      // Origem ainda não vem estruturada do CSV (no VBA é derivada do combo).
      // Mantemos UNKNOWN por enquanto (podemos mapear depois).
      reg.setOrigem(OrigemRegistro.UNKNOWN);

      // 5) Responsável: se houver técnico, usa técnico; senão ativista
      String respAt = CsvUtil.get(r, "Reg_Resp_At");
      String respTc = CsvUtil.get(r, "Reg_Resp_Tc");
      if (respTc != null) {
        reg.setResponsavelNome(respTc);
        reg.setResponsavelTipo(TipoResponsavel.TECNICO);
      } else if (respAt != null) {
        reg.setResponsavelNome(respAt);
        reg.setResponsavelTipo(TipoResponsavel.ATIVISTA);
      }

      // 6) Vulnerabilidades (pode ser lista com delimitadores inconsistentes)
      String regVul = CsvUtil.get(r, "Reg_Vul");
      for (String v : splitMultiDedup(regVul)) {
        RegistroVulnerabilidade rv = new RegistroVulnerabilidade();
        rv.setVulnerabilidade(v);
        reg.addVulnerabilidade(rv);
      }

      // 7) Situações (slots 1..5 no CSV) -> compacta para 1..N no banco
      int ordemSit = 0;
      for (int i = 1; i <= 5; i++) {
        String desc = CsvUtil.get(r, "Reg_Sit_" + i);
        if (desc == null) continue;

        ordemSit++;

        RegistroSituacao s = new RegistroSituacao();
        s.setOrdem(ordemSit);
        s.setDescricao(normalizeText(desc));

        // No legado, áreas aparecem a partir do 2..5 (por isso checagem i>=2)
        if (i >= 2) {
          String area = CsvUtil.get(r, "Reg_Sit_Area_" + i);
          s.setArea(normalizeNullable(area));
        }

        reg.addSituacao(s);
      }

      // 8) Ações (slots 1..5 no CSV) -> compacta para 1..N no banco
      int ordemAcao = 0;
      for (int i = 1; i <= 5; i++) {
        String desc = CsvUtil.get(r, "Reg_Acao_" + i);
        if (desc == null) continue;

        ordemAcao++;

        RegistroAcao a = new RegistroAcao();
        a.setOrdem(ordemAcao);
        a.setDescricao(normalizeText(desc));

        // Em alguns exports, áreas aparecem somente em algumas colunas (ex.: 4/5)
        String area = CsvUtil.get(r, "Reg_Acao_Area_" + i);
        a.setArea(normalizeNullable(area));

        reg.addAcao(a);
      }

      // 9) Persiste tudo (registro + filhos) via cascade
      registroRepo.save(reg);
      inserted++;
    }

    return new ImportResultDTO("Temp.csv", processed, inserted, updated, skipped);
  }

  // =========================
  // Helpers (limpeza e parsing)
  // =========================

  /**
   * Normaliza “Nome” do legado.
   *
   * O CSV tem entradas em que a coluna Nome vem contaminada, por exemplo:
   * - "41969 N'HareaMasculino"
   *
   * Regras seguras:
   * - Remove NBSP e trim.
   * - Remove sufixo de sexo colado no final (Masculino/Feminino).
   * - Remove prefixo numérico (sequência de dígitos no início).
   * - Se ficar vazio, retorna o original normalizado (para não perder informação).
   */
  private static String limparNome(String raw) {
    if (raw == null) return null;

    String original = raw.replace('\u00A0', ' ').trim();
    String s = original;

    s = s.replaceAll("(?i)(Masculino|Feminino)\\s*$", "").trim();
    s = s.replaceFirst("^\\d+\\s*", "").trim();

    return s.isBlank() ? original : s;
  }

  /**
   * Normaliza texto obrigatório (remove NBSP e trim).
   */
  private static String normalizeText(String s) {
    return s == null ? null : s.replace('\u00A0', ' ').trim();
  }

  /**
   * Normaliza texto opcional: devolve null se ficar vazio.
   */
  private static String normalizeNullable(String s) {
    if (s == null) return null;
    String v = normalizeText(s);
    return v.isBlank() ? null : v;
  }

  /**
   * Parse do sexo do legado.
   */
  private static Sexo parseSexo(String s) {
    if (s == null) return null;
    String v = s.replace('\u00A0', ' ').trim();
    if (v.equalsIgnoreCase("Masculino")) return Sexo.Masculino;
    if (v.equalsIgnoreCase("Feminino")) return Sexo.Feminino;
    return null;
  }

  /**
   * Converte dia/mês/ano do legado em LocalDate.
   * Mês pode vir como número (1..12) ou abreviação PT (Jan/Fev/.../Dez).
   */
  private static LocalDate toDate(String diaStr, String mesStr, String anoStr) {
    int day = Integer.parseInt(diaStr.trim());
    int year = Integer.parseInt(anoStr.trim());
    int month = parseMes(mesStr);
    return LocalDate.of(year, month, day);
  }

  private static int parseMes(String mesStr) {
    if (mesStr == null) throw new IllegalArgumentException("Mês inválido");

    String m = mesStr.replace('\u00A0', ' ').trim();

    if (m.matches("\\d+")) {
      int v = Integer.parseInt(m);
      if (v < 1 || v > 12) throw new IllegalArgumentException("Mês inválido: " + mesStr);
      return v;
    }

    return switch (m.toLowerCase(Locale.ROOT)) {
      case "jan" -> 1;
      case "fev" -> 2;
      case "mar" -> 3;
      case "abr" -> 4;
      case "mai" -> 5;
      case "jun" -> 6;
      case "jul" -> 7;
      case "ago" -> 8;
      case "set" -> 9;
      case "out" -> 10;
      case "nov" -> 11;
      case "dez" -> 12;
      default -> throw new IllegalArgumentException("Mês inválido: " + mesStr);
    };
  }

  /**
   * Quebra uma string multi-valor (vulnerabilidades) e deduplica preservando ordem.
   *
   * Objetivo:
   * - Legado pode vir com "a1, a1" ou "x; y | z".
   * - A API quer lista limpa: sem duplicatas, sem vazios, com trim e NBSP removido.
   */
  private static List<String> splitMultiDedup(String raw) {
    if (raw == null) return List.of();

    String s = raw.replace('\u00A0', ' ').trim();
    if (s.isBlank()) return List.of();

    String[] parts = s.split("[,;|/]+");

    LinkedHashSet<String> out = new LinkedHashSet<>();
    for (String p : parts) {
      String v = p.replace('\u00A0', ' ').trim();
      if (!v.isBlank()) out.add(v);
    }

    return new ArrayList<>(out);
  }
}