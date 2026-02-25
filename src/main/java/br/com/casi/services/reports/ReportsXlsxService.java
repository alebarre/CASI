package br.com.casi.services.reports;

import br.com.casi.dtos.reports.AtendimentoIndividuoReportDTO;
import br.com.casi.dtos.reports.AtendimentoReportItemDTO;
import br.com.casi.dtos.registro.RegistroItemDTO;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ReportsXlsxService {

    private static final DateTimeFormatter DF = DateTimeFormatter.ISO_DATE;

    public byte[] buildAtendimentosIndividuoXlsx(AtendimentoIndividuoReportDTO report) throws IOException {
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sh = wb.createSheet("Atendimentos");

            // estilos simples
            CellStyle headerStyle = wb.createCellStyle();
            Font headerFont = wb.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            int rowIdx = 0;

            // ===== Cabeçalho (metadados do relatório) =====
            rowIdx = writeMeta(sh, headerStyle, rowIdx, report);

            // linha em branco
            rowIdx++;

            // ===== Header da tabela =====
            Row header = sh.createRow(rowIdx++);
            int c = 0;

            c = put(header, c, "Data", headerStyle);
            c = put(header, c, "Tipo", headerStyle);
            c = put(header, c, "Status", headerStyle);
            c = put(header, c, "Origem", headerStyle);
            c = put(header, c, "Texto", headerStyle);
            c = put(header, c, "Responsável", headerStyle);
            c = put(header, c, "Resp. Tipo", headerStyle);

            // Vulnerabilidades (até 5)
            for (int i = 1; i <= 5; i++) c = put(header, c, "VUL_" + i, headerStyle);

            // Situações (até 5) + áreas
            for (int i = 1; i <= 5; i++) c = put(header, c, "SIT_" + i, headerStyle);
            for (int i = 1; i <= 5; i++) c = put(header, c, "SIT_AREA_" + i, headerStyle);

            // Ações (até 5) + áreas
            for (int i = 1; i <= 5; i++) c = put(header, c, "ACAO_" + i, headerStyle);
            for (int i = 1; i <= 5; i++) c = put(header, c, "ACAO_AREA_" + i, headerStyle);

            // ===== Linhas =====
            for (AtendimentoReportItemDTO it : report.registros()) {
                Row r = sh.createRow(rowIdx++);
                int col = 0;

                col = put(r, col, it.dataRegistro() != null ? DF.format(it.dataRegistro()) : null, null);
                col = put(r, col, it.tipo(), null);
                col = put(r, col, it.status(), null);
                col = put(r, col, it.origem() != null ? it.origem().name() : null, null);
                col = put(r, col, it.texto(), null);
                col = put(r, col, it.responsavelNome(), null);
                col = put(r, col, it.responsavelTipo() != null ? it.responsavelTipo().name() : null, null);

                // Vul 1..5
                col = putListFixed(r, col, it.vulnerabilidades(), 5);

                // Sit 1..5 + area 1..5
                col = putRegistroItemsFixed(r, col, it.situacoes(), 5, false); // descrições
                col = putRegistroItemsFixed(r, col, it.situacoes(), 5, true);  // áreas

                // Ação 1..5 + area 1..5
                col = putRegistroItemsFixed(r, col, it.acoes(), 5, false); // descrições
                col = putRegistroItemsFixed(r, col, it.acoes(), 5, true);  // áreas
            }

            // autosize (limite para não ficar lento)
            int totalCols = header.getLastCellNum();
            for (int i = 0; i < Math.min(totalCols, 25); i++) sh.autoSizeColumn(i);

            wb.write(out);
            return out.toByteArray();
        }
    }

    private int writeMeta(Sheet sh, CellStyle headerStyle, int rowIdx, AtendimentoIndividuoReportDTO report) {
        var ind = report.individuo();

        rowIdx = metaLine(sh, headerStyle, rowIdx, "Cod SIGAS", ind.codSigas());
        rowIdx = metaLine(sh, headerStyle, rowIdx, "Nome", ind.nome());
        rowIdx = metaLine(sh, headerStyle, rowIdx, "Sexo", ind.sexo() != null ? ind.sexo().name() : null);
        rowIdx = metaLine(sh, headerStyle, rowIdx, "Idade", ind.idade() != null ? String.valueOf(ind.idade()) : null);
        rowIdx = metaLine(sh, headerStyle, rowIdx, "Província", ind.provincia());
        rowIdx = metaLine(sh, headerStyle, rowIdx, "Município", ind.municipio());
        rowIdx = metaLine(sh, headerStyle, rowIdx, "Comuna", ind.comuna());
        rowIdx = metaLine(sh, headerStyle, rowIdx, "Aldeia", ind.aldeia());
        rowIdx = metaLine(sh, headerStyle, rowIdx, "Período", (report.from() + " a " + report.to()));
        rowIdx = metaLine(sh, headerStyle, rowIdx, "Total Registros", String.valueOf(report.totalRegistros()));

        return rowIdx;
    }

    private int metaLine(Sheet sh, CellStyle headerStyle, int rowIdx, String k, String v) {
        Row r = sh.createRow(rowIdx++);
        int c = 0;
        put(r, c++, k, headerStyle);
        put(r, c, v, null);
        return rowIdx;
    }

    private int put(Row r, int col, String val, CellStyle style) {
        Cell cell = r.createCell(col);
        if (style != null) cell.setCellStyle(style);
        cell.setCellValue(val == null ? "" : val);
        return col + 1;
    }

    private int putListFixed(Row r, int col, List<String> values, int max) {
        for (int i = 0; i < max; i++) {
            String v = (values != null && i < values.size()) ? values.get(i) : null;
            col = put(r, col, v, null);
        }
        return col;
    }

    private int putRegistroItemsFixed(Row r, int col, List<RegistroItemDTO> items, int max, boolean area) {
        for (int i = 1; i <= max; i++) {
            RegistroItemDTO found = null;
            if (items != null) {
                for (RegistroItemDTO it : items) {
                    if (it != null && it.ordem() == i) { found = it; break; }
                }
            }
            String v = null;
            if (found != null) v = area ? found.area() : found.descricao();
            col = put(r, col, v, null);
        }
        return col;
    }

    public byte[] buildRelatorioGeralXlsx(br.com.casi.dtos.reports.RelatorioGeralDTO report) throws IOException {
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sh = wb.createSheet("Relatorio Geral");

            CellStyle headerStyle = wb.createCellStyle();
            Font headerFont = wb.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            int rowIdx = 0;

            // ===== Cabeçalho explicativo =====
            rowIdx = meta(sh, headerStyle, rowIdx, "Título", report.header().titulo());
            rowIdx = meta(sh, headerStyle, rowIdx, "Descrição", report.header().descricao());
            rowIdx = meta(sh, headerStyle, rowIdx, "Período", report.header().from() + " a " + report.header().to());
            rowIdx = meta(sh, headerStyle, rowIdx, "Gerado em", String.valueOf(report.header().geradoEm()));
            rowIdx = meta(sh, headerStyle, rowIdx, "Fonte", report.header().fonte());

            rowIdx++;
            rowIdx = meta(sh, headerStyle, rowIdx, "Como ler", "");
            for (String line : report.header().comoLer()) {
                rowIdx = meta(sh, null, rowIdx, "•", line);
            }

            rowIdx++;

            // ===== Totais =====
            rowIdx = sectionTitle(sh, headerStyle, rowIdx, "Totais");
            rowIdx = meta(sh, headerStyle, rowIdx, "Total de Registros", String.valueOf(report.totalRegistros()));
            rowIdx = meta(sh, headerStyle, rowIdx, "Indivíduos Únicos", String.valueOf(report.individuosUnicos()));

            rowIdx++;

            // ===== Tabelas (Top) =====
            rowIdx = writeRankingTable(sh, headerStyle, rowIdx, "Por Tipo (Top 10)", report.porTipo());
            rowIdx = writeRankingTable(sh, headerStyle, rowIdx, "Por Status (Top 10)", report.porStatus());
            rowIdx = writeRankingTable(sh, headerStyle, rowIdx, "Vulnerabilidades (Top 10)", report.vulnerabilidadesTop());
            rowIdx = writeRankingTable(sh, headerStyle, rowIdx, "Por Província (Top 10)", report.porProvinciaTop());
            rowIdx = writeRankingTable(sh, headerStyle, rowIdx, "Por Município (Top 10)", report.porMunicipioTop());

            // ===== Série Mensal =====
            rowIdx = sectionTitle(sh, headerStyle, rowIdx + 1, "Série Mensal");
            Row h = sh.createRow(rowIdx++);
            put(h, 0, "Ano-Mês (YYYY-MM)", headerStyle);
            put(h, 1, "Total", headerStyle);

            for (var p : report.serieMensal()) {
                Row r = sh.createRow(rowIdx++);
                put(r, 0, p.anoMes(), null);
                put(r, 1, String.valueOf(p.total()), null);
            }

            // autosize parcial
            for (int i = 0; i < 8; i++) sh.autoSizeColumn(i);

            wb.write(out);
            return out.toByteArray();
        }
    }

    // ===== Helpers adicionais (cole dentro da classe ReportsXlsxService) =====
    private int sectionTitle(Sheet sh, CellStyle headerStyle, int rowIdx, String title) {
        Row r = sh.createRow(rowIdx++);
        put(r, 0, title, headerStyle);
        return rowIdx;
    }

    private int meta(Sheet sh, CellStyle keyStyle, int rowIdx, String k, String v) {
        Row r = sh.createRow(rowIdx++);
        put(r, 0, k, keyStyle);
        put(r, 1, v, null);
        return rowIdx;
    }

    private int writeRankingTable(Sheet sh, CellStyle headerStyle, int rowIdx, String title, List<br.com.casi.dtos.reports.RankingItemDTO> items) {
        rowIdx = sectionTitle(sh, headerStyle, rowIdx, title);

        Row h = sh.createRow(rowIdx++);
        put(h, 0, "Item", headerStyle);
        put(h, 1, "Total", headerStyle);
        put(h, 2, "%", headerStyle);

        if (items != null) {
            for (var it : items) {
                Row r = sh.createRow(rowIdx++);
                put(r, 0, it.label(), null);
                put(r, 1, String.valueOf(it.total()), null);
                put(r, 2, String.format(java.util.Locale.ROOT, "%.2f", it.percentual()), null);
            }
        }

        rowIdx++;
        return rowIdx;
    }
}