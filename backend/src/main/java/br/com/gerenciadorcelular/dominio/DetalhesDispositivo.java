package br.com.gerenciadorcelular.dominio;

/** Resumo do aparelho. O armazenamento é informado em bytes. */
public record DetalhesDispositivo(
    String fabricante, String modelo, String versaoAndroid, Bateria bateria, Armazenamento armazenamento) {

  public record Bateria(int nivel, boolean carregando, double temperatura) {}

  public record Armazenamento(long total, long usado) {}
}
