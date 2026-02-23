package br.com.casi.services;

import br.com.casi.dtos.registro.RegistroItemDTO;
import br.com.casi.dtos.registro.RegistroRequestDTO;
import br.com.casi.dtos.registro.RegistroResponseDTO;
import br.com.casi.exceptions.EntityNotFoundException;
import br.com.casi.exceptions.FieldErrorException;
import br.com.casi.mappers.RegistroMapper;
import br.com.casi.models.individuo.Individuo;
import br.com.casi.models.registro.Registro;
import br.com.casi.repositories.RegistroRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class RegistroService {

  private final RegistroRepository repo;
  private final IndividuoService individuoService;

  public RegistroService(RegistroRepository repo, IndividuoService individuoService) {
    this.repo = repo;
    this.individuoService = individuoService;
  }

  @Transactional
  public RegistroResponseDTO create(UUID individuoId, RegistroRequestDTO dto) {
    validar(dto);

    Individuo individuo = individuoService.getOrThrow(individuoId);

    Registro r = new Registro();
    r.setIndividuo(individuo);
    RegistroMapper.apply(r, dto);

    return RegistroMapper.toResponse(repo.save(r));
  }

  @Transactional(readOnly = true)
  public Registro getOrThrow(UUID id) {
    return repo.findById(id).orElseThrow(() -> new EntityNotFoundException("Registro não encontrado."));
  }

  @Transactional(readOnly = true)
  public RegistroResponseDTO get(UUID id) {
    return RegistroMapper.toResponse(getOrThrow(id));
  }

  @Transactional
  public RegistroResponseDTO update(UUID id, RegistroRequestDTO dto) {
    validar(dto);

    Registro r = getOrThrow(id);
    RegistroMapper.apply(r, dto);
    return RegistroMapper.toResponse(repo.save(r));
  }

  // Escolhe o repository certo dependendo de from/to
  @Transactional(readOnly = true)
  public Page<RegistroResponseDTO> search(UUID individuoId, LocalDate from, LocalDate to, String tipo, String status, Pageable pageable) {

    String t = emptyToNull(tipo);
    String s = emptyToNull(status);

    if (from == null && to == null) {
      return repo.searchBase(individuoId, pageable).map(RegistroMapper::toResponse);
    }

    // Se só vier um lado, fecha o intervalo com o próprio valor (ou define default)
    LocalDate f = (from != null) ? from : LocalDate.of(1900, 1, 1);
    LocalDate tt = (to != null) ? to : LocalDate.of(3000, 12, 31);

    if (t == null && s == null) {
      return repo.searchPeriodo(individuoId, f, tt, pageable).map(RegistroMapper::toResponse);
    }

    return repo.searchPeriodoComTipoStatus(individuoId, f, tt, t, s, pageable).map(RegistroMapper::toResponse);
  }

  private static void validar(RegistroRequestDTO dto) {
    Map<String, String> errors = new LinkedHashMap<>();
    validarSlots("situacoes", dto.situacoes(), errors);
    validarSlots("acoes", dto.acoes(), errors);

    if (!errors.isEmpty()) {
      throw new FieldErrorException("Erro de validação do registro.", errors);
    }
  }

  private static void validarSlots(String field, List<RegistroItemDTO> itens, Map<String, String> errors) {
    if (itens == null || itens.isEmpty()) return;

    if (itens.size() > 5) {
      errors.put(field, "Deve ter no máximo 5 itens.");
      return;
    }

    Set<Integer> ordens = new HashSet<>();
    for (RegistroItemDTO it : itens) {
      int o = it.ordem();

      if (o < 1 || o > 5) {
        errors.put(field, "Ordem deve estar entre 1 e 5.");
        return;
      }
      if (!ordens.add(o)) {
        errors.put(field, "Não pode repetir a mesma ordem.");
        return;
      }
      if (it.descricao() == null || it.descricao().isBlank()) {
        errors.put(field, "Descrição é obrigatória.");
        return;
      }
    }

    // Sem buracos: se tem 1..max, tem que conter todos
    int max = ordens.stream().max(Integer::compareTo).orElse(1);
    for (int i = 1; i <= max; i++) {
      if (!ordens.contains(i)) {
        errors.put(field, "Ordens devem ser contínuas a partir de 1 (sem buracos).");
        return;
      }
    }
  }

  private static String emptyToNull(String s) {
    return (s == null || s.isBlank()) ? null : s.trim();
  }
}