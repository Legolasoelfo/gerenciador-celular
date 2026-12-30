package br.com.gerenciadorcelular.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ValidacaoTest {
  @ParameterizedTest
  @ValueSource(strings = {"/data", "/sdcardx", "/sdcard/../data", "/sdcard/..", "/sdcard/a\nb", ""})
  void recusaCaminhosForaDaMemoriaCompartilhada(String caminho) {
    assertThatIllegalArgumentException().isThrownBy(() -> new CaminhoCelular(caminho));
  }

  @Test
  void aceitaNomesComPontosEEspacos() {
    assertThat(new CaminhoCelular("/sdcard/Minhas fotos/a..b.jpg").nome()).isEqualTo("a..b.jpg");
    assertThat(new CaminhoCelular("/sdcard/").valor()).isEqualTo("/sdcard");
  }

  @ParameterizedTest
  @ValueSource(strings = {"../x", "a/b", "a\\b", "..", ".", " "})
  void recusaNomeQueSaiDaPasta(String nome) {
    CaminhoCelular pasta = new CaminhoCelular("/sdcard/Download");
    assertThatIllegalArgumentException().isThrownBy(() -> pasta.filho(nome));
  }

  @ParameterizedTest
  @ValueSource(strings = {"com.app; reboot", "-k", "app", "com.app$(id)", ""})
  void recusaPacoteComComando(String pacote) {
    assertThatIllegalArgumentException().isThrownBy(() -> new PacoteAndroid(pacote));
  }
}
