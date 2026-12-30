package br.com.gerenciadorcelular.aplicacao;

/** O celular não respondeu ou recusou a operação. A mensagem pode ser mostrada à pessoa. */
public class FalhaCelularException extends RuntimeException {
  public FalhaCelularException(String mensagem) {
    super(mensagem);
  }

  public FalhaCelularException(String mensagem, Throwable causa) {
    super(mensagem, causa);
  }
}
