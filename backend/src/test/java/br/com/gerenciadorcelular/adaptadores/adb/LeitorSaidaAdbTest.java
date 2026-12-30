package br.com.gerenciadorcelular.adaptadores.adb;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.gerenciadorcelular.dominio.DetalhesDispositivo.Armazenamento;
import br.com.gerenciadorcelular.dominio.DetalhesDispositivo.Bateria;
import br.com.gerenciadorcelular.dominio.Dispositivo;
import br.com.gerenciadorcelular.dominio.Dispositivo.Estado;
import br.com.gerenciadorcelular.dominio.ItemArquivo;
import br.com.gerenciadorcelular.dominio.PacoteAndroid;
import org.junit.jupiter.api.Test;

class LeitorSaidaAdbTest {
  @Test
  void leDispositivosECadaEstado() {
    String saida = """
        List of devices attached
        R58M123ABC             device usb:1-2 product:a52 model:SM_A525M device:a52q transport_id:1
        192.168.0.10:5555      offline transport_id:2
        ZY22ABC                unauthorized usb:1-3 transport_id:3

        """;
    assertThat(LeitorSaidaAdb.dispositivos(saida)).containsExactly(
        new Dispositivo("R58M123ABC", "SM A525M", Estado.PRONTO),
        new Dispositivo("192.168.0.10:5555", "Celular Android", Estado.INDISPONIVEL),
        new Dispositivo("ZY22ABC", "Celular Android", Estado.AGUARDANDO_AUTORIZACAO));
  }

  @Test
  void leBateria() {
    String saida = "Current Battery Service state:\n  AC powered: true\n  status: 2\n  level: 85\n  temperature: 291\n";
    assertThat(LeitorSaidaAdb.bateria(saida)).isEqualTo(new Bateria(85, true, 29.1));
  }

  @Test
  void leArmazenamentoEmBytes() {
    String saida = "Filesystem 1K-blocks Used Available Use% Mounted on\n/dev/fuse 1000 400 600 40% /storage/emulated\n";
    assertThat(LeitorSaidaAdb.armazenamento(saida)).isEqualTo(new Armazenamento(1_024_000, 409_600));
    assertThat(LeitorSaidaAdb.armazenamento("")).isEqualTo(new Armazenamento(0, 0));
  }

  @Test
  void leAplicativosEmOrdem() {
    assertThat(LeitorSaidaAdb.aplicativos("package:com.zeta.app\r\npackage:com.alfa.app\r\n"))
        .extracting(PacoteAndroid::valor).containsExactly("com.alfa.app", "com.zeta.app");
  }

  @Test
  void leArquivosComPastasPrimeiro() {
    String saida = "regular file|42|1700000000|/sdcard//nota | final.txt\ndirectory|4096|1700000001|/sdcard/DCIM\n";
    assertThat(LeitorSaidaAdb.arquivos(saida)).containsExactly(
        new ItemArquivo("DCIM", "/sdcard/DCIM", true, 4096, 1700000001),
        new ItemArquivo("nota | final.txt", "/sdcard/nota | final.txt", false, 42, 1700000000));
  }

  @Test
  void protegeAspasNoComandoDoCelular() {
    assertThat(CelularAdb.entreAspas("/sdcard/a'; reboot; '")).isEqualTo("'/sdcard/a'\\''; reboot; '\\'''");
  }
}
