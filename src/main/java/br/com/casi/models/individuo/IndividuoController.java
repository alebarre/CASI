package br.com.casi.models.individuo;

import br.com.casi.dtos.individuo.IndividuoRequestDTO;
import br.com.casi.dtos.individuo.IndividuoResponseDTO;
import br.com.casi.services.IndividuoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/individuos")
public class IndividuoController {

  private final IndividuoService service;

  public IndividuoController(IndividuoService service) {
    this.service = service;
  }

  @PostMapping
  public IndividuoResponseDTO create(@Valid @RequestBody IndividuoRequestDTO dto) {
    return service.create(dto);
  }

  @GetMapping("/{id}")
  public IndividuoResponseDTO get(@PathVariable UUID id) {
    return service.get(id);
  }

  @PutMapping("/{id}")
  public IndividuoResponseDTO update(@PathVariable UUID id, @Valid @RequestBody IndividuoRequestDTO dto) {
    return service.update(id, dto);
  }

  @GetMapping
  public Page<IndividuoResponseDTO> search(
      @RequestParam(required = false) String search,
      @RequestParam(required = false) String provincia,
      @RequestParam(required = false) String municipio,
      @RequestParam(required = false) String comuna,
      @RequestParam(required = false) String aldeia,
      Pageable pageable
  ) {
    return service.search(search, provincia, municipio, comuna, aldeia, pageable);
  }
}
