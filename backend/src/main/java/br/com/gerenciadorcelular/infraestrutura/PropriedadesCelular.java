package br.com.gerenciadorcelular.infraestrutura;

import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Opções da seção {@code celular} do application.yml. */
@ConfigurationProperties("celular")
public record PropriedadesCelular(Modo modo, String adb, Path dados, Backup backup) {
  public enum Modo { AUTOMATICO, ADB, DEMONSTRACAO }

  public record Backup(Duration intervalo, List<String> pastas) {}
}
