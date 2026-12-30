package br.com.gerenciadorcelular.adaptadores.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Impede que um site aberto no navegador comande o celular pela API local.
 *
 * <p>Conferir o nome do servidor barra domínios externos apontados para este computador. O cabeçalho próprio barra
 * formulários de outros sites, que não conseguem enviá-lo sem permissão.
 */
@Component
public class FiltroAcessoLocal extends OncePerRequestFilter {
  static final String CABECALHO = "X-Gerenciador-Celular";
  private static final Set<String> SERVIDORES = Set.of("localhost", "127.0.0.1");

  @Override
  protected void doFilterInternal(HttpServletRequest pedido, HttpServletResponse resposta, FilterChain cadeia)
      throws ServletException, IOException {
    boolean somenteLeitura = pedido.getMethod().equals("GET") || pedido.getMethod().equals("HEAD");
    if (!SERVIDORES.contains(pedido.getServerName())
        || (!somenteLeitura && pedido.getHeader(CABECALHO) == null)) {
      resposta.sendError(HttpServletResponse.SC_FORBIDDEN);
      return;
    }
    cadeia.doFilter(pedido, resposta);
  }
}
