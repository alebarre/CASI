package br.com.casi.dtos.registro;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record RegistroItemDTO(
        @Min(value = 1, message = "ordem deve ser entre 1 e 5")
        @Max(value = 5, message = "ordem deve ser entre 1 e 5")
        int ordem,

        @NotBlank(message = "descricao é obrigatória")
        String descricao,

        String area
) {}