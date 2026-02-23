package br.com.casi.dtos.individuo;

import br.com.casi.models.individuo.Sexo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record IndividuoRequestDTO(
    @NotBlank String codSigas,
    @NotBlank String nome,
    @NotNull Sexo sexo,
    @NotNull LocalDate dataNascimento,
    String nacao,
    String provincia,
    @NotBlank String municipio,
    String comuna,
    String aldeia
) {}
