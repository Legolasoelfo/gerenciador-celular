package br.com.gerenciadorcelular.dominio;

import java.util.regex.Pattern;

/** Identificador de um aplicativo, como {@code com.exemplo.app}. O formato restrito evita injeção de comandos. */
public record PacoteAndroid(String valor) {
  private static final Pattern FORMATO = Pattern.compile("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+");

  public PacoteAndroid {
    if (valor == null || !FORMATO.matcher(valor).matches()) {
      throw new IllegalArgumentException("Identificador de aplicativo inválido.");
    }
  }
}
