package br.com.gerenciadorcelular.adaptadores.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {"celular.modo=demonstracao", "celular.dados=target/dados-teste"})
@AutoConfigureMockMvc
class ApiTest {
  private static final String BASE = "/api/v1/dispositivos/demonstracao";

  @Autowired MockMvc api;

  @Test
  void listaCelularEAvisaQueEDemonstracao() throws Exception {
    api.perform(get("/api/v1/dispositivos"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.demonstracao").value(true))
        .andExpect(jsonPath("$.dispositivos[0].estado").value("PRONTO"));
  }

  @Test
  void recusaComandoVindoDeOutroSite() throws Exception {
    api.perform(delete(BASE + "/aplicativos/br.com.exemplo.banco")).andExpect(status().isForbidden());
    api.perform(get("http://site-externo.com/api/v1/dispositivos")).andExpect(status().isForbidden());
  }

  @Test
  void desinstalaAplicativo() throws Exception {
    api.perform(delete(BASE + "/aplicativos/br.com.exemplo.notas").header(FiltroAcessoLocal.CABECALHO, "1"))
        .andExpect(status().isNoContent());
    api.perform(get(BASE + "/aplicativos")).andExpect(jsonPath("$.length()").value(3));
  }

  @Test
  void enviaBaixaENaoSubstituiArquivo() throws Exception {
    MockMultipartFile arquivo = new MockMultipartFile("arquivo", "ola.txt", "text/plain", "olá".getBytes("UTF-8"));
    var envio = multipart(BASE + "/arquivos").file(arquivo).param("pasta", "/sdcard/Download")
        .header(FiltroAcessoLocal.CABECALHO, "1");
    api.perform(envio).andExpect(status().isCreated());
    api.perform(envio).andExpect(status().isConflict());
    api.perform(get(BASE + "/arquivos/conteudo").param("caminho", "/sdcard/Download/ola.txt"))
        .andExpect(content().bytes("olá".getBytes("UTF-8")));
  }

  @Test
  void explicaErroDeCaminho() throws Exception {
    api.perform(get(BASE + "/arquivos").param("pasta", "/data"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.detail").value("O caminho precisa estar dentro de /sdcard."));
  }
}
