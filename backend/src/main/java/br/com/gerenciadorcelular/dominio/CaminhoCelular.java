package br.com.gerenciadorcelular.dominio;

import java.util.Arrays;

/** Caminho dentro da memória compartilhada (/sdcard). Impede o acesso a qualquer outra área do aparelho. */
public record CaminhoCelular(String valor) {
  public static final String RAIZ = "/sdcard";

  public CaminhoCelular {
    if (valor == null || !(valor.equals(RAIZ) || valor.startsWith(RAIZ + "/"))) {
      throw new IllegalArgumentException("O caminho precisa estar dentro de " + RAIZ + ".");
    }
    if (valor.chars().anyMatch(Character::isISOControl) || Arrays.asList(valor.split("/")).contains("..")) {
      throw new IllegalArgumentException("Caminho inválido.");
    }
    if (valor.endsWith("/")) {
      valor = valor.replaceAll("/+$", "");
    }
  }

  /** Caminho de um arquivo desta pasta. O nome não pode apontar para outra pasta. */
  public CaminhoCelular filho(String nome) {
    if (nome == null || nome.isBlank() || nome.equals(".") || nome.contains("/") || nome.contains("\\")) {
      throw new IllegalArgumentException("Nome de arquivo inválido.");
    }
    return new CaminhoCelular(valor + "/" + nome);
  }

  public String nome() {
    return valor.substring(valor.lastIndexOf('/') + 1);
  }
}
