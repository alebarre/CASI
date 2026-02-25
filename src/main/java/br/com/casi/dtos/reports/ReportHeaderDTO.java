package br.com.casi.dtos.reports;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public record ReportHeaderDTO(
        String titulo,
        String descricao,
        List<String> comoLer,
        LocalDate from,
        LocalDate to,
        OffsetDateTime geradoEm,
        String fonte
) {}