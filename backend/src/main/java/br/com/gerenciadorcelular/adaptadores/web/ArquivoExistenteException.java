package br.com.gerenciadorcelular.adaptadores.web;

/** O envio substituiria um arquivo que já está no celular. */
class ArquivoExistenteException extends RuntimeException {
  ArquivoExistenteException(String nome) {
    super("Já existe um arquivo chamado \"" + nome + "\" nesta pasta.");
  }
}
