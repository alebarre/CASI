package br.com.casi.dtos.reports;

import java.util.List;

public record RelatorioGeralDTO(
        ReportHeaderDTO header,
        long totalRegistros,
        long individuosUnicos,
        List<RankingItemDTO> porTipo,
        List<RankingItemDTO> porStatus,
        List<RankingItemDTO> vulnerabilidadesTop,
        List<RankingItemDTO> porProvinciaTop,
        List<RankingItemDTO> porMunicipioTop,
        List<SerieMensalDTO> serieMensal
) {}