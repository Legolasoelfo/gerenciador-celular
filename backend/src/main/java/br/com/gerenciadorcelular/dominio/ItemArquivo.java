package br.com.gerenciadorcelular.dominio;

/** Arquivo ou pasta do celular. {@code modificadoEm} está em segundos desde 1970. */
public record ItemArquivo(String nome, String caminho, boolean pasta, long tamanho, long modificadoEm) {}
