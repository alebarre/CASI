package br.com.casi.controllers.importacao;

import br.com.casi.dtos.importacao.ImportResultDTO;
import br.com.casi.services.importacao.ImportService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/import")
public class ImportController {

  private final ImportService service;

  public ImportController(ImportService service) {
    this.service = service;
  }

  @PostMapping("/aportes")
  public ImportResultDTO importAportes(@RequestParam("file") MultipartFile file) throws IOException {
    return service.importAportes(file);
  }

  @PostMapping("/cadastros")
  public ImportResultDTO importCadastros(@RequestParam("file") MultipartFile file) throws IOException {
    return service.importCadastros(file);
  }

  @PostMapping("/registros")
  public ImportResultDTO importRegistros(@RequestParam("file") MultipartFile file) throws IOException {
    return service.importRegistros(file);
  }
}
