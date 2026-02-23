package br.com.casi.controllers.reports;

import br.com.casi.dtos.reports.AtendimentoIndividuoReportDTO;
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

    private final ReportsService service;
    private final ReportsXlsxService xlsxService;

    public ReportsController(ReportsService service, ReportsXlsxService xlsxService) {
        this.service = service;
        this.xlsxService = xlsxService;
    }

    @GetMapping("/atendimentos/individuo/{individuoId}")
    public AtendimentoIndividuoReportDTO relatorioAtendimentosIndividuo(
            @PathVariable("individuoId") UUID individuoId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return service.relatorioAtendimentosIndividuo(individuoId, from, to);
    }

    @GetMapping(
            value = "/atendimentos/individuo/{individuoId}.xlsx",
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
}