package br.com.casi.dtos.reports;

import br.com.casi.dtos.registro.RegistroItemDTO;
import br.com.casi.models.registro.OrigemRegistro;
import br.com.casi.models.registro.TipoResponsavel;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record AtendimentoReportItemDTO(
        UUID registroId,
        LocalDate dataRegistro,
        String tipo,
        String status,
        OrigemRegistro origem,
        String responsavelNome,
        TipoResponsavel responsavelTipo,
        String texto,
        List<RegistroItemDTO> situacoes,
        List<RegistroItemDTO> acoes,
        List<String> vulnerabilidades
) {}