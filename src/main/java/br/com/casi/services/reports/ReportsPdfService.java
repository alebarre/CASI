package br.com.casi.services.reports;

import br.com.casi.dtos.reports.AtendimentoIndividuoReportDTO;
import br.com.casi.dtos.reports.AtendimentoReportItemDTO;
import br.com.casi.dtos.reports.RankingItemDTO;
import br.com.casi.dtos.reports.RelatorioGeralDTO;
import br.com.casi.dtos.registro.RegistroItemDTO;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

@Service
public class ReportsPdfService {

    private static final DateTimeFormatter DF = DateTimeFormatter.ISO_DATE;

    // =========================
    // Public API
    // =========================

    public byte[] buildRelatorioGeralPdf(RelatorioGeralDTO report) {
        String html = htmlRelatorioGeral(report);
        return renderPdf(html);
    }

    public byte[] buildAtendimentosIndividuoPdf(AtendimentoIndividuoReportDTO report) {
        String html = htmlRelatorioIndividual(report);
        return renderPdf(html);
    }

    // =========================
    // Render (HTML -> PDF)
    // =========================

    private byte[] renderPdf(String html) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, null);
            builder.toStream(out);
            builder.run();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalArgumentException("Falha ao gerar PDF: " + e.getMessage(), e);
        }
    }

    // =========================
    // HTML templates
    // =========================

    private String htmlBase(String title, String body) {
        return """
      <!DOCTYPE html>
      <html>
      <head>
        <meta charset="UTF-8"/>
        <style>
          @page { size: A4 portrait; margin: 18mm; }
          body { font-family: Arial, sans-serif; font-size: 11px; color: #111; }
          h1 { font-size: 16px; margin: 0 0 6px 0; }
          h2 { font-size: 13px; margin: 14px 0 6px 0; }
          .muted { color: #444; }
          .box { border: 1px solid #ddd; padding: 10px; border-radius: 6px; margin: 8px 0; }
          .kv { width: 100%; border-collapse: collapse; }
          .kv td { padding: 3px 4px; vertical-align: top; }
          .kv td.key { width: 140px; font-weight: bold; }
          .table { width: 100%; border-collapse: collapse; margin-top: 6px; }
          .table th, .table td { border: 1px solid #ddd; padding: 6px; }
          .table th { background: #f3f3f3; text-align: left; }
          .small { font-size: 10px; }
          .pill { display: inline-block; padding: 2px 6px; border: 1px solid #ddd; border-radius: 999px; margin-right: 4px; margin-top: 3px; }
          .hr { height: 1px; background: #eee; margin: 10px 0; }
        </style>
      </head>
      <body>
        <h1>""" + escape(title) + """
        </h1>
        """ + body + """
      </body>
      </html>
      """;
    }

    // -------------------------
    // Geral
    // -------------------------

    private String htmlRelatorioGeral(RelatorioGeralDTO r) {
        StringBuilder sb = new StringBuilder();

        // Cabeçalho explicativo
        sb.append("<div class='box'>")
                .append("<div class='muted'>").append(escape(nvl(r.header().descricao()))).append("</div>")
                .append("<div class='hr'></div>")
                .append("<table class='kv'>")
                .append(kv("Período", escape(r.header().from() + " a " + r.header().to())))
                .append(kv("Gerado em", escape(String.valueOf(r.header().geradoEm()))))
                .append(kv("Fonte", escape(nvl(r.header().fonte()))))
                .append("</table>")
                .append("<div class='hr'></div>")
                .append("<div><b>Como ler:</b></div><ul>");
        for (String line : r.header().comoLer()) {
            sb.append("<li>").append(escape(line)).append("</li>");
        }
        sb.append("</ul></div>");

        // Totais
        sb.append("<h2>Totais</h2>")
                .append("<div class='box'><table class='kv'>")
                .append(kv("Total de Registros", String.valueOf(r.totalRegistros())))
                .append(kv("Indivíduos Únicos", String.valueOf(r.individuosUnicos())))
                .append("</table></div>");

        // Rankings (Top)
        sb.append(rankingTable("Por Tipo (Top 10)", r.porTipo()));
        sb.append(rankingTable("Por Status (Top 10)", r.porStatus()));
        sb.append(rankingTable("Vulnerabilidades (Top 10)", r.vulnerabilidadesTop()));
        sb.append(rankingTable("Por Província (Top 10)", r.porProvinciaTop()));
        sb.append(rankingTable("Por Município (Top 10)", r.porMunicipioTop()));

        // Série mensal
        sb.append("<h2>Série Mensal</h2>")
                .append("<table class='table'>")
                .append("<tr><th>Ano-Mês (YYYY-MM)</th><th>Total</th></tr>");
        for (var p : r.serieMensal()) {
            sb.append("<tr><td>").append(escape(p.anoMes())).append("</td><td>").append(p.total()).append("</td></tr>");
        }
        sb.append("</table>");

        return htmlBase(r.header().titulo(), sb.toString());
    }

    private String rankingTable(String title, List<RankingItemDTO> items) {
        StringBuilder sb = new StringBuilder();
        sb.append("<h2>").append(escape(title)).append("</h2>");
        sb.append("<table class='table'>")
                .append("<tr><th>Item</th><th>Total</th><th>%</th></tr>");

        if (items != null) {
            for (RankingItemDTO it : items) {
                sb.append("<tr>")
                        .append("<td>").append(escape(nvl(it.label()))).append("</td>")
                        .append("<td>").append(it.total()).append("</td>")
                        .append("<td>").append(String.format(Locale.ROOT, "%.2f", it.percentual())).append("</td>")
                        .append("</tr>");
            }
        }

        sb.append("</table>");
        return sb.toString();
    }

    // -------------------------
    // Individual
    // -------------------------

    private String htmlRelatorioIndividual(AtendimentoIndividuoReportDTO r) {
        StringBuilder sb = new StringBuilder();
        var ind = r.individuo();

        // Cabeçalho explicativo (curto)
        sb.append("<div class='box'>")
                .append("<div class='muted'>Este relatório lista os atendimentos/casos do indivíduo no período selecionado, ")
                .append("incluindo vulnerabilidades, situações e ações registradas.</div>")
                .append("<div class='hr'></div>")
                .append("<table class='kv'>")
                .append(kv("Cod SIGAS", escape(nvl(ind.codSigas()))))
                .append(kv("Nome", escape(nvl(ind.nome()))))
                .append(kv("Sexo", ind.sexo() != null ? escape(ind.sexo().name()) : ""))
                .append(kv("Idade", ind.idade() != null ? String.valueOf(ind.idade()) : ""))
                .append(kv("Localidade", escape(nvl(ind.provincia()) + " / " + nvl(ind.municipio()) + " / " + nvl(ind.comuna()) + " / " + nvl(ind.aldeia()))))
                .append(kv("Período", escape(r.from() + " a " + r.to())))
                .append(kv("Total Registros", String.valueOf(r.totalRegistros())))
                .append("</table>")
                .append("</div>");

        // Resumo agregado (Map -> pills)
        sb.append("<h2>Resumo</h2>");
        sb.append(rankingMiniMap("Por Tipo", r.porTipo(), 5));
        sb.append(rankingMiniMap("Por Status", r.porStatus(), 5));
        sb.append(rankingMiniMap("Vulnerabilidades (Top)", r.vulnerabilidadesTop(), 5));

        // Registros (blocos)
        sb.append("<h2>Registros</h2>");
        for (AtendimentoReportItemDTO it : r.registros()) {
            sb.append("<div class='box'>");

            sb.append("<table class='kv'>")
                    .append(kv("Data", it.dataRegistro() != null ? escape(DF.format(it.dataRegistro())) : ""))
                    .append(kv("Tipo", escape(nvl(it.tipo()))))
                    .append(kv("Status", escape(nvl(it.status()))))
                    .append(kv("Origem", it.origem() != null ? escape(it.origem().name()) : ""))
                    .append(kv("Texto", escape(nvl(it.texto()))))
                    .append(kv("Responsável", escape(nvl(it.responsavelNome()))))
                    .append(kv("Resp. Tipo", it.responsavelTipo() != null ? escape(it.responsavelTipo().name()) : ""))
                    .append("</table>");

            // Vulnerabilidades do registro
            sb.append("<div class='hr'></div><div><b>Vulnerabilidades:</b> ");
            if (it.vulnerabilidades() == null || it.vulnerabilidades().isEmpty()) {
                sb.append("<span class='muted'>Nenhuma</span>");
            } else {
                for (String v : it.vulnerabilidades()) sb.append("<span class='pill'>").append(escape(nvl(v))).append("</span>");
            }
            sb.append("</div>");

            // Situações
            sb.append("<div class='hr'></div><div><b>Situações:</b></div>");
            sb.append(itemsList(it.situacoes()));

            // Ações
            sb.append("<div class='hr'></div><div><b>Ações:</b></div>");
            sb.append(itemsList(it.acoes()));

            sb.append("</div>");
        }

        return htmlBase("Relatório Individual de Atendimentos — CASI", sb.toString());
    }

    private String rankingMiniMap(String title, Map<String, Long> map, int topN) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div class='box'><b>").append(escape(title)).append(":</b> ");

        List<RankingItemDTO> items = mapToRankingTop(map, topN);
        if (items.isEmpty()) {
            sb.append("<span class='muted'>N/D</span>");
        } else {
            for (RankingItemDTO it : items) {
                sb.append("<span class='pill'>")
                        .append(escape(nvl(it.label()))).append(": ").append(it.total())
                        .append("</span>");
            }
        }

        sb.append("</div>");
        return sb.toString();
    }

    private List<RankingItemDTO> mapToRankingTop(Map<String, Long> map, int topN) {
        if (map == null || map.isEmpty()) return List.of();

        return map.entrySet().stream()
                .filter(e -> e.getKey() != null && e.getValue() != null)
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(topN)
                .map(e -> new RankingItemDTO(e.getKey(), e.getValue(), 0.0))
                .toList();
    }

    private String itemsList(List<RegistroItemDTO> items) {
        if (items == null || items.isEmpty()) {
            return "<div class='muted'>Nenhuma</div>";
        }
        StringBuilder sb = new StringBuilder("<ul>");
        for (RegistroItemDTO it : items) {
            if (it == null) continue;
            sb.append("<li>")
                    .append(escape(nvl(it.descricao())));
            if (it.area() != null && !it.area().isBlank()) {
                sb.append(" <span class='muted small'>(Área: ").append(escape(it.area())).append(")</span>");
            }
            sb.append("</li>");
        }
        sb.append("</ul>");
        return sb.toString();
    }

    // =========================
    // Small helpers
    // =========================

    private static String kv(String k, String v) {
        return "<tr><td class='key'>" + escape(k) + "</td><td>" + (v == null ? "" : v) + "</td></tr>";
    }

    private static String nvl(String s) {
        return (s == null) ? "" : s;
    }

    private static String escape(String s) {
        if (s == null) return "";
        String x = s;
        x = x.replace("&", "&amp;");
        x = x.replace("<", "&lt;");
        x = x.replace(">", "&gt;");
        x = x.replace("\"", "&quot;");
        x = x.replace("'", "&#39;");
        return x;
    }
}