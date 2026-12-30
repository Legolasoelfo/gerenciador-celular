package br.com.gerenciadorcelular.dominio;

/** Celular visto pelo computador. Só aceita comandos quando está {@link Estado#PRONTO}. */
public record Dispositivo(String serial, String modelo, Estado estado) {
  public enum Estado {
    PRONTO,
    /** Falta aceitar o aviso de depuração USB na tela do celular. */
    AGUARDANDO_AUTORIZACAO,
    INDISPONIVEL
  }
}
