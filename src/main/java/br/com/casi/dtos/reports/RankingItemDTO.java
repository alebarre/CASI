package br.com.casi.dtos.reports;

public record RankingItemDTO(
        String label,
        long total,
        double percentual
) {}