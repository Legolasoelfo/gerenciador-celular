package br.com.gerenciadorcelular.adaptadores.adb;

import br.com.gerenciadorcelular.aplicacao.FalhaCelularException;
import br.com.gerenciadorcelular.aplicacao.porta.CelularGateway;
import br.com.gerenciadorcelular.dominio.CaminhoCelular;
import br.com.gerenciadorcelular.dominio.DetalhesDispositivo;
import br.com.gerenciadorcelular.dominio.Dispositivo;
import br.com.gerenciadorcelular.dominio.ItemArquivo;
import br.com.gerenciadorcelular.dominio.PacoteAndroid;
import java.nio.file.Path;
import java.util.List;

/** Controla celulares reais por meio do adb, a ferramenta oficial do Android. */
public class CelularAdb implements CelularGateway {
  private final ExecutorAdb adb;

  public CelularAdb(ExecutorAdb adb) {
    this.adb = adb;
  }

  @Override
  public boolean demonstracao() {
    return false;
  }

  @Override
  public List<Dispositivo> listarDispositivos() {
    return LeitorSaidaAdb.dispositivos(adb.texto("devices", "-l"));
  }

  @Override
  public DetalhesDispositivo detalhar(String serial) {
    return new DetalhesDispositivo(
        shell(serial, "getprop ro.product.manufacturer").strip(),
        shell(serial, "getprop ro.product.model").strip(),
        shell(serial, "getprop ro.build.version.release").strip(),
        LeitorSaidaAdb.bateria(shell(serial, "dumpsys battery")),
        LeitorSaidaAdb.armazenamento(shell(serial, "df -k " + CaminhoCelular.RAIZ)));
  }

  @Override
  public List<PacoteAndroid> listarAplicativos(String serial) {
    return LeitorSaidaAdb.aplicativos(shell(serial, "pm list packages -3"));
  }

  @Override
  public void abrirAplicativo(String serial, PacoteAndroid pacote) {
    // O monkey com um único evento abre a tela inicial do app sem precisar saber o nome dela.
    shell(serial, "monkey -p " + pacote.valor() + " -c android.intent.category.LAUNCHER 1");
  }

  @Override
  public void encerrarAplicativo(String serial, PacoteAndroid pacote) {
    shell(serial, "am force-stop " + pacote.valor());
  }

  @Override
  public void desinstalarAplicativo(String serial, PacoteAndroid pacote) {
    String resposta = adb.texto("-s", serial, "uninstall", pacote.valor());
    // Algumas versões do adb terminam sem erro mesmo quando a remoção é negada.
    if (!resposta.contains("Success")) {
      throw new FalhaCelularException("Não foi possível desinstalar: " + resposta.strip());
    }
  }

  @Override
  public List<ItemArquivo> listarArquivos(String serial, CaminhoCelular pasta) {
    // A barra final faz o find entrar em /sdcard, que é um atalho para outra pasta.
    String alvo = entreAspas(pasta.valor() + "/");
    return LeitorSaidaAdb.arquivos(shell(serial,
        "find " + alvo + " -mindepth 1 -maxdepth 1 -exec stat -c '%F|%s|%Y|%n' {} +"));
  }

  @Override
  public void copiarDoCelular(String serial, CaminhoCelular origem, Path destino) {
    adb.copiar("-s", serial, "pull", origem.valor(), destino.toString());
  }

  @Override
  public void copiarParaCelular(String serial, Path origem, CaminhoCelular destino) {
    adb.copiar("-s", serial, "push", origem.toString(), destino.valor());
  }

  @Override
  public byte[] capturarTela(String serial) {
    return adb.bytes("-s", serial, "exec-out", "screencap", "-p");
  }

  private String shell(String serial, String comando) {
    return adb.texto("-s", serial, "shell", comando);
  }

  /** O comando é interpretado pelo shell do celular; as aspas impedem que um nome de pasta vire comando. */
  static String entreAspas(String texto) {
    return "'" + texto.replace("'", "'\\''") + "'";
  }
}
