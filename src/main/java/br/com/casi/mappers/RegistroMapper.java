package br.com.casi.mappers;

import br.com.casi.dtos.registro.RegistroItemDTO;
import br.com.casi.dtos.registro.RegistroRequestDTO;
import br.com.casi.dtos.registro.RegistroResponseDTO;
import br.com.casi.models.registro.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class RegistroMapper {
  private RegistroMapper() {}

  public static void apply(Registro r, RegistroRequestDTO dto) {
    r.setDataRegistro(dto.dataRegistro());
    r.setTipo(dto.tipo().trim());
    r.setStatus(dto.status().trim());
    r.setOrigem(dto.origem() == null ? OrigemRegistro.UNKNOWN : dto.origem());
    r.setResponsavelNome(blankToNull(dto.responsavelNome()));
    r.setResponsavelTipo(dto.responsavelTipo());
    r.setTexto(blankToNull(dto.texto()));

    r.getSituacoes().clear();
    if (dto.situacoes() != null) {
      for (RegistroItemDTO it : dto.situacoes()) {
        RegistroSituacao s = new RegistroSituacao();
        s.setOrdem(it.ordem());
        s.setDescricao(it.descricao().trim());
        s.setArea(blankToNull(it.area()));
        r.addSituacao(s);
      }
    }

    r.getAcoes().clear();
    if (dto.acoes() != null) {
      for (RegistroItemDTO it : dto.acoes()) {
        RegistroAcao a = new RegistroAcao();
        a.setOrdem(it.ordem());
        a.setDescricao(it.descricao().trim());
        a.setArea(blankToNull(it.area()));
        r.addAcao(a);
      }
    }

    r.getVulnerabilidades().clear();
    if (dto.vulnerabilidades() != null) {
      for (String v : dto.vulnerabilidades()) {
        if (v == null || v.isBlank()) continue;
        RegistroVulnerabilidade rv = new RegistroVulnerabilidade();
        rv.setVulnerabilidade(v.trim());
        r.addVulnerabilidade(rv);
      }
    }
  }

  public static RegistroResponseDTO toResponse(Registro r) {
    List<RegistroItemDTO> situacoes = new ArrayList<>();
    for (RegistroSituacao s : r.getSituacoes()) {
      situacoes.add(new RegistroItemDTO(s.getOrdem(), s.getDescricao(), s.getArea()));
    }
    List<RegistroItemDTO> acoes = new ArrayList<>();
    for (RegistroAcao a : r.getAcoes()) {
      acoes.add(new RegistroItemDTO(a.getOrdem(), a.getDescricao(), a.getArea()));
    }
    List<String> vuls = new ArrayList<>();
    for (RegistroVulnerabilidade v : r.getVulnerabilidades()) {
      vuls.add(v.getVulnerabilidade());
    }
    UUID individuoId = r.getIndividuo() != null ? r.getIndividuo().getId() : null;

    return new RegistroResponseDTO(
        r.getId(),
        individuoId,
        r.getDataRegistro(),
        r.getTipo(),
        r.getStatus(),
        r.getOrigem(),
        r.getResponsavelNome(),
        r.getResponsavelTipo(),
        r.getTexto(),
        situacoes,
        acoes,
        vuls
    );
  }

  private static String blankToNull(String s) {
    return (s == null || s.isBlank()) ? null : s.trim();
  }
}
