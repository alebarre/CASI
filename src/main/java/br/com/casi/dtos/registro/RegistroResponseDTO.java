package br.com.casi.dtos.registro;

import br.com.casi.models.registro.OrigemRegistro;
import br.com.casi.models.registro.TipoResponsavel;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record RegistroResponseDTO(
    UUID id,
    UUID individuoId,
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
