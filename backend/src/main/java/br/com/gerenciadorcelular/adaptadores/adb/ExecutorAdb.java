package br.com.gerenciadorcelular.adaptadores.adb;

import br.com.gerenciadorcelular.aplicacao.FalhaCelularException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/** Executa o programa adb e devolve a saída. Não passa pelo shell do computador. */
public class ExecutorAdb {
  private static final Duration LIMITE_COMANDO = Duration.ofSeconds(30);
  private static final Duration LIMITE_COPIA = Duration.ofMinutes(30);

  private final String programa;

  public ExecutorAdb(String programa) {
    this.programa = programa;
  }

  /** Confere se o adb existe e deixa o serviço dele no ar. */
  public boolean disponivel() {
    try {
      // A saída é descartada porque o serviço em segundo plano poderia herdar o canal e travar a leitura.
      Process processo = new ProcessBuilder(programa, "start-server")
          .redirectOutput(ProcessBuilder.Redirect.DISCARD)
          .redirectError(ProcessBuilder.Redirect.DISCARD)
          .start();
      if (!processo.waitFor(LIMITE_COMANDO.toSeconds(), TimeUnit.SECONDS)) {
        processo.destroyForcibly();
        return false;
      }
      return processo.exitValue() == 0;
    } catch (IOException erro) {
      return false;
    } catch (InterruptedException erro) {
      Thread.currentThread().interrupt();
      return false;
    }
  }

  public String texto(String... argumentos) {
    return new String(executar(LIMITE_COMANDO, argumentos), StandardCharsets.UTF_8);
  }

  public byte[] bytes(String... argumentos) {
    return executar(LIMITE_COMANDO, argumentos);
  }

  /** Transferência de arquivo, que pode demorar bem mais do que um comando comum. */
  public void copiar(String... argumentos) {
    executar(LIMITE_COPIA, argumentos);
  }

  private byte[] executar(Duration limite, String... argumentos) {
    List<String> comando = new ArrayList<>();
    comando.add(programa);
    comando.addAll(List.of(argumentos));
    Process processo = null;
    try {
      processo = new ProcessBuilder(comando).start();
      // As duas saídas são lidas ao mesmo tempo: se uma enchesse sem leitura, o adb ficaria parado.
      CompletableFuture<byte[]> saida = lerEmParalelo(processo.getInputStream());
      CompletableFuture<byte[]> erros = lerEmParalelo(processo.getErrorStream());
      if (!processo.waitFor(limite.toSeconds(), TimeUnit.SECONDS)) {
        throw new FalhaCelularException("O celular demorou demais para responder.");
      }
      if (processo.exitValue() != 0) {
        String motivo = new String(erros.join(), StandardCharsets.UTF_8).strip();
        if (motivo.isEmpty()) {
          motivo = new String(saida.join(), StandardCharsets.UTF_8).strip();
        }
        throw new FalhaCelularException("O celular recusou a operação: " + motivo);
      }
      return saida.join();
    } catch (IOException erro) {
      throw new FalhaCelularException("Não foi possível executar o adb.", erro);
    } catch (InterruptedException erro) {
      Thread.currentThread().interrupt();
      throw new FalhaCelularException("A operação foi interrompida.", erro);
    } finally {
      if (processo != null) {
        processo.destroyForcibly();
      }
    }
  }

  private static CompletableFuture<byte[]> lerEmParalelo(InputStream canal) {
    return CompletableFuture.supplyAsync(() -> {
      try (canal) {
        return canal.readAllBytes();
      } catch (IOException erro) {
        throw new UncheckedIOException(erro);
      }
    }, tarefa -> {
      Thread leitor = new Thread(tarefa, "leitor-adb");
      leitor.setDaemon(true);
      leitor.start();
    });
  }
}
