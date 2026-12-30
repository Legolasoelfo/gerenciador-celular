package br.com.gerenciadorcelular.infraestrutura;

import br.com.gerenciadorcelular.adaptadores.adb.CelularAdb;
import br.com.gerenciadorcelular.adaptadores.adb.ExecutorAdb;
import br.com.gerenciadorcelular.adaptadores.demonstracao.CelularDemonstracao;
import br.com.gerenciadorcelular.aplicacao.BackupAutomatico;
import br.com.gerenciadorcelular.aplicacao.BackupFotos;
import br.com.gerenciadorcelular.aplicacao.porta.CelularGateway;
import br.com.gerenciadorcelular.dominio.CaminhoCelular;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Monta as peças do programa e escolhe entre o celular real e o de demonstração. */
@Configuration
public class ConfiguracaoCelular {
  private static final Logger LOG = LoggerFactory.getLogger(ConfiguracaoCelular.class);

  @Bean
  CelularGateway celularGateway(PropriedadesCelular opcoes) {
    if (opcoes.modo() == PropriedadesCelular.Modo.DEMONSTRACAO) {
      return new CelularDemonstracao();
    }
    ExecutorAdb adb = new ExecutorAdb(opcoes.adb());
    if (adb.disponivel()) {
      return new CelularAdb(adb);
    }
    if (opcoes.modo() == PropriedadesCelular.Modo.ADB) {
      throw new IllegalStateException("O adb não foi encontrado. Instale-o ou informe ADB_CAMINHO.");
    }
    LOG.warn("adb não encontrado: iniciando em modo demonstração, com dados fictícios.");
    return new CelularDemonstracao();
  }

  @Bean
  BackupFotos backupFotos(CelularGateway celular, PropriedadesCelular opcoes) {
    return new BackupFotos(celular, opcoes.dados().resolve("backups"),
        opcoes.backup().pastas().stream().map(CaminhoCelular::new).toList());
  }

  @Bean
  BackupAutomatico backupAutomatico(CelularGateway celular, BackupFotos backup, PropriedadesCelular opcoes) {
    return new BackupAutomatico(celular, backup, opcoes.dados().resolve("backup-automatico"));
  }
}
