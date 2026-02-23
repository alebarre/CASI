package br.com.casi.mappers;

import br.com.casi.dtos.individuo.IndividuoRequestDTO;
import br.com.casi.dtos.individuo.IndividuoResponseDTO;
import br.com.casi.models.individuo.Individuo;

import java.time.LocalDate;

public final class IndividuoMapper {
  private IndividuoMapper() {}

  public static Individuo toEntity(IndividuoRequestDTO dto) {
    Individuo i = new Individuo();
    apply(i, dto);
    return i;
  }

  public static void apply(Individuo i, IndividuoRequestDTO dto) {
    i.setCodSigas(dto.codSigas().trim());
    i.setNome(dto.nome().trim());
    i.setSexo(dto.sexo());
    i.setDataNascimento(dto.dataNascimento());
    i.setNacao((dto.nacao() == null || dto.nacao().isBlank()) ? "Angola" : dto.nacao().trim());
    i.setProvincia(blankToNull(dto.provincia()));
    i.setMunicipio(dto.municipio().trim());
    i.setComuna(blankToNull(dto.comuna()));
    i.setAldeia(blankToNull(dto.aldeia()));
  }

  public static IndividuoResponseDTO toResponse(Individuo i) {
    Integer idade = null;
    LocalDate dn = i.getDataNascimento();
    if (dn != null) idade = LocalDate.now().getYear() - dn.getYear(); // paridade com VBA
    return new IndividuoResponseDTO(
        i.getId(), i.getCodSigas(), i.getNome(), i.getSexo(), i.getDataNascimento(),
        idade, i.getNacao(), i.getProvincia(), i.getMunicipio(), i.getComuna(), i.getAldeia()
    );
  }

  private static String blankToNull(String s) {
    return (s == null || s.isBlank()) ? null : s.trim();
  }
}
