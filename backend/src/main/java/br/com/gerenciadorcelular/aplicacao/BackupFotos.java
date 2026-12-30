package br.com.gerenciadorcelular.aplicacao;

import br.com.gerenciadorcelular.aplicacao.porta.CelularGateway;
import br.com.gerenciadorcelular.dominio.CaminhoCelular;
import br.com.gerenciadorcelular.dominio.ItemArquivo;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

/** Copia para o computador as fotos que ainda não foram salvas. Nunca apaga nem substitui uma cópia existente. */
public class BackupFotos {
  private final CelularGateway celular;
  private final Path destino;
  private final List<CaminhoCelular> pastas;

  public BackupFotos(CelularGateway celular, Path destino, List<CaminhoCelular> pastas) {
    this.celular = celular;
    this.destino = destino;
    this.pastas = List.copyOf(pastas);
  }

  /** Devolve quantos arquivos novos foram copiados. Só um backup roda por vez. */
  public synchronized int executar(String serial) {
    int copiados = 0;
    for (CaminhoCelular pasta : pastas) {
      Path pastaLocal = destino.resolve(nomeSeguro(serial)).resolve(nomeSeguro(pasta.nome()));
      for (ItemArquivo item : celular.listarArquivos(serial, pasta)) {
        if (!item.pasta() && copiarSeNovo(serial, item, pastaLocal)) {
          copiados++;
        }
      }
    }
    return copiados;
  }

  public Path destino() {
    return destino;
  }

  private boolean copiarSeNovo(String serial, ItemArquivo item, Path pastaLocal) {
    try {
      Path local = pastaLocal.resolve(item.nome());
      if (jaCopiado(local, item)) {
        return false;
      }
      if (Files.exists(local)) {
        // O arquivo mudou no celular: guarda a nova versão ao lado, sem perder a anterior.
        local = pastaLocal.resolve(item.modificadoEm() + "_" + item.nome());
        if (jaCopiado(local, item)) {
          return false;
        }
      }
      Files.createDirectories(pastaLocal);
      // Copia com nome provisório para que uma queda do cabo não deixe uma foto pela metade como se estivesse pronta.
      Path provisorio = Files.createTempFile(pastaLocal, ".copiando-", ".tmp");
      try {
        celular.copiarDoCelular(serial, new CaminhoCelular(item.caminho()), provisorio);
        Files.move(provisorio, local, StandardCopyOption.REPLACE_EXISTING);
      } finally {
        Files.deleteIfExists(provisorio);
      }
      return true;
    } catch (IOException erro) {
      throw new UncheckedIOException("Não foi possível gravar o backup em " + pastaLocal, erro);
    }
  }

  private static boolean jaCopiado(Path local, ItemArquivo item) throws IOException {
    return Files.exists(local) && Files.size(local) == item.tamanho();
  }

  /** O serial de conexões por Wi-Fi contém ":" e outros símbolos que não servem para nome de pasta. */
  private static String nomeSeguro(String texto) {
    return texto.replaceAll("[^A-Za-z0-9_-]", "_");
  }
}
