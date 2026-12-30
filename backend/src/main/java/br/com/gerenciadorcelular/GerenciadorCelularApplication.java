package br.com.gerenciadorcelular;

import br.com.gerenciadorcelular.infraestrutura.PropriedadesCelular;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(PropriedadesCelular.class)
public class GerenciadorCelularApplication {
  public static void main(String[] args) {
    SpringApplication.run(GerenciadorCelularApplication.class, args);
  }
}
