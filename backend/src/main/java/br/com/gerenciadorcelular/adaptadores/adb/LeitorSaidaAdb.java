package br.com.gerenciadorcelular.adaptadores.adb;

import br.com.gerenciadorcelular.dominio.DetalhesDispositivo.Armazenamento;
import br.com.gerenciadorcelular.dominio.DetalhesDispositivo.Bateria;
import br.com.gerenciadorcelular.dominio.Dispositivo;
import br.com.gerenciadorcelular.dominio.Dispositivo.Estado;
import br.com.gerenciadorcelular.dominio.ItemArquivo;
import br.com.gerenciadorcelular.dominio.PacoteAndroid;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Traduz os textos do adb para o domínio. Só funções puras, fáceis de testar sem um celular. */
final class LeitorSaidaAdb {
  private static final Pattern DISPOSITIVO = Pattern.compile(
      "^(\\S+)\\s+(device|unauthorized|authorizing|offline|recovery|sideload|bootloader|no permissions)\\b(.*)$");
  private static final Pattern MODELO = Pattern.compile("\\bmodel:(\\S+)");
  private static final Pattern ARQUIVO = Pattern.compile("^([^|]+)\\|(\\d+)\\|(\\d+)\\|(/.+)$");

  /** Códigos de BatteryManager no Android: 2 é carregando e 5 é carga completa na tomada. */
  private static final List<String> CARREGANDO = List.of("2", "5");

  private LeitorSaidaAdb() {}

  /** Lê a saída de {@code adb devices -l}. */
  static List<Dispositivo> dispositivos(String saida) {
    return saida.lines()
        .map(DISPOSITIVO::matcher)
        .filter(Matcher::matches)
        .map(linha -> {
          Matcher modelo = MODELO.matcher(linha.group(3));
          String nome = modelo.find() ? modelo.group(1).replace('_', ' ') : "Celular Android";
          return new Dispositivo(linha.group(1), nome, estado(linha.group(2)));
        })
        .toList();
  }

  private static Estado estado(String texto) {
    return switch (texto) {
      case "device" -> Estado.PRONTO;
      case "unauthorized", "authorizing" -> Estado.AGUARDANDO_AUTORIZACAO;
      default -> Estado.INDISPONIVEL;
    };
  }

  /** Lê a saída de {@code dumpsys battery}. A temperatura vem em décimos de grau. */
  static Bateria bateria(String saida) {
    int nivel = campo(saida, "level").map(Integer::parseInt).orElse(0);
    boolean carregando = campo(saida, "status").map(CARREGANDO::contains).orElse(false);
    double temperatura = campo(saida, "temperature").map(Integer::parseInt).orElse(0) / 10.0;
    return new Bateria(nivel, carregando, temperatura);
  }

  private static Optional<String> campo(String saida, String nome) {
    Matcher linha = Pattern.compile("(?m)^\\s*" + nome + ": (-?\\d+)\\s*$").matcher(saida);
    return linha.find() ? Optional.of(linha.group(1)) : Optional.empty();
  }

  /** Lê a saída de {@code df -k}, cuja última linha traz total e usado em blocos de 1 KB. */
  static Armazenamento armazenamento(String saida) {
    List<String> linhas = saida.lines().filter(linha -> !linha.isBlank()).toList();
    if (linhas.size() < 2) {
      return new Armazenamento(0, 0);
    }
    String[] colunas = linhas.get(linhas.size() - 1).strip().split("\\s+");
    if (colunas.length < 3 || !colunas[1].matches("\\d+") || !colunas[2].matches("\\d+")) {
      return new Armazenamento(0, 0);
    }
    return new Armazenamento(Long.parseLong(colunas[1]) * 1024, Long.parseLong(colunas[2]) * 1024);
  }

  /** Lê a saída de {@code pm list packages}. */
  static List<PacoteAndroid> aplicativos(String saida) {
    return saida.lines()
        .map(String::strip)
        .filter(linha -> linha.startsWith("package:"))
        .map(linha -> new PacoteAndroid(linha.substring("package:".length())))
        .sorted(Comparator.comparing(PacoteAndroid::valor))
        .toList();
  }

  /** Lê linhas no formato {@code tipo|tamanho|modificação|caminho}, com as pastas primeiro. */
  static List<ItemArquivo> arquivos(String saida) {
    return saida.lines()
        .map(ARQUIVO::matcher)
        .filter(Matcher::matches)
        .map(linha -> {
          String caminho = linha.group(4).replaceAll("/{2,}", "/");
          return new ItemArquivo(
              caminho.substring(caminho.lastIndexOf('/') + 1),
              caminho,
              linha.group(1).equals("directory"),
              Long.parseLong(linha.group(2)),
              Long.parseLong(linha.group(3)));
        })
        .sorted(Comparator.comparing(ItemArquivo::pasta).reversed()
            .thenComparing(ItemArquivo::nome, String.CASE_INSENSITIVE_ORDER))
        .toList();
  }
}
