package br.com.gerenciadorcelular.aplicacao.porta;

import br.com.gerenciadorcelular.dominio.CaminhoCelular;
import br.com.gerenciadorcelular.dominio.DetalhesDispositivo;
import br.com.gerenciadorcelular.dominio.Dispositivo;
import br.com.gerenciadorcelular.dominio.ItemArquivo;
import br.com.gerenciadorcelular.dominio.PacoteAndroid;
import java.nio.file.Path;
import java.util.List;

/** Tudo o que o programa sabe pedir a um celular. O resto do código não conhece o adb, só esta porta. */
public interface CelularGateway {
  /** Verdadeiro quando os dados são fictícios, para a tela avisar. */
  boolean demonstracao();

  List<Dispositivo> listarDispositivos();

  DetalhesDispositivo detalhar(String serial);

  /** Lista só os aplicativos instalados pela pessoa, sem os do sistema. */
  List<PacoteAndroid> listarAplicativos(String serial);

  void abrirAplicativo(String serial, PacoteAndroid pacote);

  void encerrarAplicativo(String serial, PacoteAndroid pacote);

  void desinstalarAplicativo(String serial, PacoteAndroid pacote);

  List<ItemArquivo> listarArquivos(String serial, CaminhoCelular pasta);

  void copiarDoCelular(String serial, CaminhoCelular origem, Path destino);

  void copiarParaCelular(String serial, Path origem, CaminhoCelular destino);

  /** Captura a tela em PNG. */
  byte[] capturarTela(String serial);
}
