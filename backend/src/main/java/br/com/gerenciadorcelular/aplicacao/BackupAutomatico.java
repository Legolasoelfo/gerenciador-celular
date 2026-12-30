package br.com.gerenciadorcelular.aplicacao;

import br.com.gerenciadorcelular.aplicacao.porta.CelularGateway;
import br.com.gerenciadorcelular.dominio.Dispositivo;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

/** Faz o backup dos celulares conectados em intervalos regulares, quando a pessoa liga essa opção. */
public class BackupAutomatico {
  private static final Logger LOG = LoggerFactory.getLogger(BackupAutomatico.class);

  private final CelularGateway celular;
  private final BackupFotos backup;
  /** A existência deste arquivo indica que a opção está ligada, mesmo depois de reiniciar o programa. */
  private final Path marcador;
  private volatile Resultado ultimo;

  public BackupAutomatico(CelularGateway celular, BackupFotos backup, Path marcador) {
    this.celular = celular;
    this.backup = backup;
    this.marcador = marcador;
  }

  public record Resultado(Instant quando, int copiados, String erro) {}

  public record Situacao(boolean ligado, String destino, Resultado ultimo) {}

  public Situacao situacao() {
    return new Situacao(Files.exists(marcador), backup.destino().toString(), ultimo);
  }

  public Situacao definir(boolean ligado) {
    try {
      if (ligado) {
        Files.createDirectories(marcador.getParent());
        Files.writeString(marcador, "ligado");
      } else {
        Files.deleteIfExists(marcador);
      }
      return situacao();
    } catch (IOException erro) {
      throw new UncheckedIOException("Não foi possível salvar a opção de backup.", erro);
    }
  }

  /** Backup pedido na tela: o erro volta para quem pediu. */
  public Situacao executarAgora(String serial) {
    ultimo = new Resultado(Instant.now(), backup.executar(serial), null);
    return situacao();
  }

  @Scheduled(fixedDelayString = "${celular.backup.intervalo}")
  void verificar() {
    if (!Files.exists(marcador)) {
      return;
    }
    try {
      for (Dispositivo dispositivo : celular.listarDispositivos()) {
        if (dispositivo.estado() == Dispositivo.Estado.PRONTO) {
          executarAgora(dispositivo.serial());
        }
      }
    } catch (RuntimeException erro) {
      // Sem ninguém esperando a resposta, o erro fica registrado para aparecer na tela.
      LOG.warn("Backup automático não concluído", erro);
      ultimo = new Resultado(Instant.now(), 0, erro.getMessage());
    }
  }
}
