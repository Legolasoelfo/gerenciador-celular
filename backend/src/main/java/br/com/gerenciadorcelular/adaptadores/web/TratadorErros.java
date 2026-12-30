package br.com.gerenciadorcelular.adaptadores.web;

import br.com.gerenciadorcelular.aplicacao.FalhaCelularException;
import java.io.UncheckedIOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Devolve os erros no formato Problem Details, com {@code detail} em português. */
@RestControllerAdvice
public class TratadorErros {
  private static final Logger LOG = LoggerFactory.getLogger(TratadorErros.class);

  @ExceptionHandler(IllegalArgumentException.class)
  ProblemDetail pedidoInvalido(IllegalArgumentException erro) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, erro.getMessage());
  }

  @ExceptionHandler(ArquivoExistenteException.class)
  ProblemDetail arquivoExistente(ArquivoExistenteException erro) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, erro.getMessage());
  }

  @ExceptionHandler(FalhaCelularException.class)
  ProblemDetail falhaNoCelular(FalhaCelularException erro) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, erro.getMessage());
  }

  @ExceptionHandler(UncheckedIOException.class)
  ProblemDetail falhaNoDisco(UncheckedIOException erro) {
    LOG.error("Falha ao ler ou gravar no computador", erro);
    return ProblemDetail.forStatusAndDetail(
        HttpStatus.INTERNAL_SERVER_ERROR, "Não foi possível ler ou gravar no computador.");
  }
}
