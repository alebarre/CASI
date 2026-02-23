package br.com.casi.dtos.registro;

import br.com.casi.models.registro.OrigemRegistro;
import br.com.casi.models.registro.TipoResponsavel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record RegistroRequestDTO(
        @NotNull(message = "dataRegistro é obrigatória")
        LocalDate dataRegistro,

        @NotBlank(message = "tipo é obrigatório")
        String tipo,

        @NotBlank(message = "status é obrigatório")
        String status,

        OrigemRegistro origem,
        String responsavelNome,
        TipoResponsavel responsavelTipo,
        String texto,

        @Valid
        @Size(max = 5, message = "situacoes deve ter no máximo 5 itens")
        List<RegistroItemDTO> situacoes,

        @Valid
        @Size(max = 5, message = "acoes deve ter no máximo 5 itens")
        List<RegistroItemDTO> acoes,

        // o VBA pode ter múltiplas; limite prático pra evitar abuso
        @Size(max = 20, message = "vulnerabilidades deve ter no máximo 20 itens")
        List<String> vulnerabilidades
) {}