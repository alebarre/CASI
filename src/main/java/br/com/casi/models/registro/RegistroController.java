package br.com.casi.models.registro;

import br.com.casi.dtos.registro.RegistroRequestDTO;
import br.com.casi.dtos.registro.RegistroResponseDTO;
import br.com.casi.services.RegistroService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
public class RegistroController {

  private final RegistroService service;

  public RegistroController(RegistroService service) {
    this.service = service;
  }

  @PostMapping("/api/individuos/{individuoId}/registros")
  public RegistroResponseDTO create(@PathVariable("individuoId") UUID individuoId,
                                    @Valid @RequestBody RegistroRequestDTO dto) {
    return service.create(individuoId, dto);
  }

  @GetMapping("/api/registros/{id}")
  public RegistroResponseDTO get(@PathVariable UUID id) {
    return service.get(id);
  }

  @PutMapping("/api/registros/{id}")
  public RegistroResponseDTO update(@PathVariable UUID id, @Valid @RequestBody RegistroRequestDTO dto) {
    return service.update(id, dto);
  }

  @GetMapping("/api/registros")
  public Page<RegistroResponseDTO> search(
      @RequestParam(required = false) UUID individuoId,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
      @RequestParam(required = false) String tipo,
      @RequestParam(required = false) String status,
      Pageable pageable
  ) {
    return service.search(individuoId, from, to, tipo, status, pageable);
  }
}
