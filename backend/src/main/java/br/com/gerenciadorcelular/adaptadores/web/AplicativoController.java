package br.com.gerenciadorcelular.adaptadores.web;

import br.com.gerenciadorcelular.aplicacao.porta.CelularGateway;
import br.com.gerenciadorcelular.dominio.PacoteAndroid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Aplicativos instalados pela pessoa. */
@RestController
@RequestMapping("/api/v1/dispositivos/{serial}/aplicativos")
public class AplicativoController {
  private final CelularGateway celular;

  public AplicativoController(CelularGateway celular) {
    this.celular = celular;
  }

  @GetMapping
  List<String> listar(@PathVariable String serial) {
    return celular.listarAplicativos(serial).stream().map(PacoteAndroid::valor).toList();
  }

  @PostMapping("/{pacote}/abrir")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void abrir(@PathVariable String serial, @PathVariable String pacote) {
    celular.abrirAplicativo(serial, new PacoteAndroid(pacote));
  }

  @PostMapping("/{pacote}/encerrar")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void encerrar(@PathVariable String serial, @PathVariable String pacote) {
    celular.encerrarAplicativo(serial, new PacoteAndroid(pacote));
  }

  @DeleteMapping("/{pacote}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void desinstalar(@PathVariable String serial, @PathVariable String pacote) {
    celular.desinstalarAplicativo(serial, new PacoteAndroid(pacote));
  }
}
