package br.com.casi.services;

import br.com.casi.repositories.LocalidadeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LocalidadeService {
  private final LocalidadeRepository repo;

  public LocalidadeService(LocalidadeRepository repo) {
    this.repo = repo;
  }

  @Transactional(readOnly = true)
  public List<String> provincias() { return repo.provincias(); }

  @Transactional(readOnly = true)
  public List<String> municipios(String provincia) { return repo.municipios(provincia); }

  @Transactional(readOnly = true)
  public List<String> comunas(String provincia, String municipio) { return repo.comunas(provincia, municipio); }

  @Transactional(readOnly = true)
  public List<String> aldeias(String provincia, String municipio, String comuna) { return repo.aldeias(provincia, municipio, comuna); }
}
