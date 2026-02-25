package br.com.casi.dtos.reports;

public record SerieMensalDTO(
        String anoMes,   // YYYY-MM
        long total
) {}