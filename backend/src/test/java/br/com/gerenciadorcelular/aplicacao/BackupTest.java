package br.com.gerenciadorcelular.aplicacao;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.gerenciadorcelular.adaptadores.demonstracao.CelularDemonstracao;
import br.com.gerenciadorcelular.dominio.CaminhoCelular;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BackupTest {
  private static final CaminhoCelular CAMERA = new CaminhoCelular("/sdcard/DCIM/Camera");

  @TempDir Path pasta;
  private CelularDemonstracao celular;
  private BackupFotos backup;

  @BeforeEach
  void preparar() {
    celular = new CelularDemonstracao();
    backup = new BackupFotos(celular, pasta.resolve("backups"), List.of(CAMERA));
  }

  @Test
  void copiaSomenteOQueAindaNaoFoiSalvo() {
    assertThat(backup.executar(CelularDemonstracao.SERIAL)).isEqualTo(2);
    assertThat(backup.executar(CelularDemonstracao.SERIAL)).isZero();
  }

  @Test
  void preservaVersaoAnteriorQuandoArquivoMuda() throws Exception {
    backup.executar(CelularDemonstracao.SERIAL);
    Path alterado = Files.writeString(pasta.resolve("novo"), "conteúdo alterado");
    celular.copiarParaCelular(CelularDemonstracao.SERIAL, alterado, CAMERA.filho("foto-praia.png"));

    assertThat(backup.executar(CelularDemonstracao.SERIAL)).isEqualTo(1);
    assertThat(backup.executar(CelularDemonstracao.SERIAL)).isZero();
    try (Stream<Path> salvos = Files.list(pasta.resolve("backups/demonstracao/Camera"))) {
      assertThat(salvos).hasSize(3);
    }
  }

  @Test
  void automaticoSoCopiaDepoisDeLigado() {
    BackupAutomatico automatico = new BackupAutomatico(celular, backup, pasta.resolve("ligado"));
    automatico.verificar();
    assertThat(automatico.situacao().ultimo()).isNull();

    automatico.definir(true);
    automatico.verificar();
    assertThat(automatico.situacao().ultimo().copiados()).isEqualTo(2);
  }
}
