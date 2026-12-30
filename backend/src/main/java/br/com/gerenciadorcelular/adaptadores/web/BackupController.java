package br.com.gerenciadorcelular.adaptadores.web;

import br.com.gerenciadorcelular.aplicacao.BackupAutomatico;
import br.com.gerenciadorcelular.aplicacao.BackupAutomatico.Situacao;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Backup de fotos, manual ou automático. */
@RestController
@RequestMapping("/api/v1/backup")
public class BackupController {
  private final BackupAutomatico backup;

  public BackupController(BackupAutomatico backup) {
    this.backup = backup;
  }

  public record Opcao(boolean ligado) {}

  @GetMapping
  Situacao situacao() {
    return backup.situacao();
  }

  @PutMapping
  Situacao definir(@RequestBody Opcao opcao) {
    return backup.definir(opcao.ligado());
  }

  @PostMapping("/{serial}")
  Situacao executar(@PathVariable String serial) {
    return backup.executarAgora(serial);
  }
}
