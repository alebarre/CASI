package br.com.casi.models.localidade;

import br.com.casi.services.LocalidadeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/localidades")
public class LocalidadeController {

  private final LocalidadeService service;

  public LocalidadeController(LocalidadeService service) {
    this.service = service;
  }

  @GetMapping("/provincias")
  public List<String> provincias() { return service.provincias(); }

  @GetMapping("/municipios")
  public List<String> municipios(@RequestParam String provincia) { return service.municipios(provincia); }

  @GetMapping("/comunas")
  public List<String> comunas(@RequestParam String provincia, @RequestParam String municipio) { return service.comunas(provincia, municipio); }

  @GetMapping("/aldeias")
  public List<String> aldeias(@RequestParam String provincia, @RequestParam String municipio, @RequestParam(required = false) String comuna) {
    return service.aldeias(provincia, municipio, comuna);
  }
}
