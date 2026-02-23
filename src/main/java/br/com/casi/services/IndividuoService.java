package br.com.casi.services;

import br.com.casi.dtos.individuo.IndividuoRequestDTO;
import br.com.casi.dtos.individuo.IndividuoResponseDTO;
import br.com.casi.exceptions.EntityNotFoundException;
import br.com.casi.exceptions.FieldErrorException;
import br.com.casi.mappers.IndividuoMapper;
import br.com.casi.models.individuo.Individuo;
import br.com.casi.repositories.IndividuoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
public class IndividuoService {

  private final IndividuoRepository repo;

  public IndividuoService(IndividuoRepository repo) {
    this.repo = repo;
  }

  @Transactional
  public IndividuoResponseDTO create(IndividuoRequestDTO dto) {
    if (repo.existsByCodSigasIgnoreCase(dto.codSigas())) {
      throw new FieldErrorException("Já existe cadastro com esse Cod SIGAS.", Map.of("codSigas", "Cod SIGAS já cadastrado"));
    }
    Individuo i = repo.save(IndividuoMapper.toEntity(dto));
    return IndividuoMapper.toResponse(i);
  }

  @Transactional(readOnly = true)
  public Individuo getOrThrow(UUID id) {
    return repo.findById(id).orElseThrow(() -> new EntityNotFoundException("Indivíduo não encontrado."));
  }

  @Transactional(readOnly = true)
  public IndividuoResponseDTO get(UUID id) {
    return IndividuoMapper.toResponse(getOrThrow(id));
  }

  @Transactional
  public IndividuoResponseDTO update(UUID id, IndividuoRequestDTO dto) {
    Individuo i = getOrThrow(id);
    String incomingCod = dto.codSigas().trim();
    if (!i.getCodSigas().equalsIgnoreCase(incomingCod) && repo.existsByCodSigasIgnoreCase(incomingCod)) {
      throw new FieldErrorException("Já existe cadastro com esse Cod SIGAS.", Map.of("codSigas", "Cod SIGAS já cadastrado"));
    }
    IndividuoMapper.apply(i, dto);
    return IndividuoMapper.toResponse(repo.save(i));
  }

  @Transactional(readOnly = true)
  public Page<IndividuoResponseDTO> search(String search, String provincia, String municipio, String comuna, String aldeia, Pageable pageable) {

    String s = emptyToNull(search);
    String p = emptyToNull(provincia);
    String m = emptyToNull(municipio);
    String c = emptyToNull(comuna);
    String a = emptyToNull(aldeia);

    Page<Individuo> page;
    if (s == null) {
      page = repo.searchSemTexto(p, m, c, a, pageable);
    } else {
      page = repo.searchComTexto(s, p, m, c, a, pageable);
    }

    return page.map(IndividuoMapper::toResponse);
  }

  private static String emptyToNull(String s) {
    return (s == null || s.isBlank()) ? null : s.trim();
  }
}
