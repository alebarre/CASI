package br.com.casi.dtos.reports;

import br.com.casi.dtos.individuo.IndividuoResponseDTO; // ajuste se seu pacote de individuo dto for br.com.casi.dtos.individuo
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record AtendimentoIndividuoReportDTO(
        IndividuoResponseDTO individuo,
        LocalDate from,
        LocalDate to,
        int totalRegistros,
        Map<String, Long> porTipo,
        Map<String, Long> porStatus,
        Map<String, Long> vulnerabilidadesTop,
        List<AtendimentoReportItemDTO> registros
) {}