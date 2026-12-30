package br.com.gerenciadorcelular.adaptadores.web;

import br.com.gerenciadorcelular.aplicacao.porta.CelularGateway;
import br.com.gerenciadorcelular.dominio.DetalhesDispositivo;
import br.com.gerenciadorcelular.dominio.Dispositivo;
import java.util.List;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Celulares conectados, resumo do aparelho e captura de tela. */
@RestController
@RequestMapping("/api/v1/dispositivos")
public class DispositivoController {
  private final CelularGateway celular;

  public DispositivoController(CelularGateway celular) {
    this.celular = celular;
  }

  public record Conexoes(boolean demonstracao, List<Dispositivo> dispositivos) {}

  @GetMapping
  Conexoes listar() {
    return new Conexoes(celular.demonstracao(), celular.listarDispositivos());
  }

  @GetMapping("/{serial}")
  DetalhesDispositivo detalhar(@PathVariable String serial) {
    return celular.detalhar(serial);
  }

  @GetMapping("/{serial}/tela")
  ResponseEntity<byte[]> tela(@PathVariable String serial) {
    return ResponseEntity.ok()
        .contentType(MediaType.IMAGE_PNG)
        .cacheControl(CacheControl.noStore())
        .body(celular.capturarTela(serial));
  }
}
