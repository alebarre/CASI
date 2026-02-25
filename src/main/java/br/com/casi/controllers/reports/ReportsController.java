package br.com.casi.controllers.reports;

import br.com.casi.dtos.reports.AtendimentoIndividuoReportDTO;
import br.com.casi.dtos.reports.RelatorioGeralDTO;
import br.com.casi.services.reports.ReportsPdfService;
import br.com.casi.services.reports.ReportsService;
import br.com.casi.services.reports.ReportsXlsxService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/reports")
public class ReportsController {

    // regex simples para UUID padrão
    private static final String UUID_RE = "[0-9a-fA-F\\-]{36}";

    private final ReportsService service;
    private final ReportsXlsxService xlsxService;
    private final ReportsPdfService pdfService;

    public ReportsController(ReportsService service, ReportsXlsxService xlsxService, ReportsPdfService pdfService) {
        this.service = service;
        this.xlsxService = xlsxService;
        this.pdfService = pdfService;
    }

    // -------------------------
    // Individual: JSON
    // -------------------------
    @GetMapping("/atendimentos/individuo/{individuoId:" + UUID_RE + "}")
    public AtendimentoIndividuoReportDTO relatorioAtendimentosIndividuo(
            @PathVariable("individuoId") UUID individuoId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return service.relatorioAtendimentosIndividuo(individuoId, from, to);
    }

    // -------------------------
    // Individual: XLSX
    // -------------------------
    @GetMapping(
            value = "/atendimentos/individuo/{individuoId:" + UUID_RE + "}.xlsx",
            produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    )
    public ResponseEntity<byte[]> relatorioAtendimentosIndividuoXlsx(
            @PathVariable("individuoId") UUID individuoId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) throws IOException {

        AtendimentoIndividuoReportDTO report = service.relatorioAtendimentosIndividuo(individuoId, from, to);
        byte[] bytes = xlsxService.buildAtendimentosIndividuoXlsx(report);

        String filename = "atendimentos_individuo_" + report.individuo().codSigas() + "_" + report.from() + "_a_" + report.to() + ".xlsx";
        String encoded = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encoded)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(bytes);
    }

    // -------------------------
    // Individual: PDF
    // -------------------------
    @GetMapping(value = "/atendimentos/individuo/{individuoId:" + UUID_RE + "}.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> relatorioAtendimentosIndividuoPdf(
            @PathVariable("individuoId") UUID individuoId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        AtendimentoIndividuoReportDTO report = service.relatorioAtendimentosIndividuo(individuoId, from, to);
        byte[] bytes = pdfService.buildAtendimentosIndividuoPdf(report);

        String filename = "atendimentos_individuo_" + report.individuo().codSigas() + "_" + report.from() + "_a_" + report.to() + ".pdf";
        String encoded = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(bytes);
    }

    // -------------------------
    // Geral: JSON
    // -------------------------
    @GetMapping("/geral")
    public RelatorioGeralDTO relatorioGeral(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return service.relatorioGeral(from, to);
    }

    // -------------------------
    // Geral: XLSX
    // -------------------------
    @GetMapping(
            value = "/geral.xlsx",
            produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    )
    public ResponseEntity<byte[]> relatorioGeralXlsx(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) throws IOException {

        var report = service.relatorioGeral(from, to);
        byte[] bytes = xlsxService.buildRelatorioGeralXlsx(report);

        String filename = "relatorio_geral_" + report.header().from() + "_a_" + report.header().to() + ".xlsx";
        String encoded = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encoded)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(bytes);
    }

    // -------------------------
    // Geral: PDF
    // -------------------------
    @GetMapping(value = "/geral.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> relatorioGeralPdf(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        var report = service.relatorioGeral(from, to);
        byte[] bytes = pdfService.buildRelatorioGeralPdf(report);

        String filename = "relatorio_geral_" + report.header().from() + "_a_" + report.header().to() + ".pdf";
        String encoded = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encoded)
                .contentType(MediaType.APPLICATION_PDF)
                .body(bytes);
    }
}