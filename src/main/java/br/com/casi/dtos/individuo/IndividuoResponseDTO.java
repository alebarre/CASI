package br.com.casi.dtos.individuo;

import br.com.casi.models.individuo.Sexo;
import java.time.LocalDate;
import java.util.UUID;

public record IndividuoResponseDTO(
    UUID id,
    String codSigas,
    String nome,
    Sexo sexo,
    LocalDate dataNascimento,
    Integer idade,
    String nacao,
    String provincia,
    String municipio,
    String comuna,
    String aldeia
) {}
