package br.com.gerenciadorcelular.adaptadores.web;

import br.com.gerenciadorcelular.aplicacao.porta.CelularGateway;
import br.com.gerenciadorcelular.dominio.CaminhoCelular;
import br.com.gerenciadorcelular.dominio.ItemArquivo;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** Navegação e troca de arquivos com a memória do celular. */
@RestController
@RequestMapping("/api/v1/dispositivos/{serial}/arquivos")
public class ArquivoController {
  private final CelularGateway celular;

  public ArquivoController(CelularGateway celular) {
    this.celular = celular;
  }

  @GetMapping
  List<ItemArquivo> listar(@PathVariable String serial, @RequestParam(defaultValue = CaminhoCelular.RAIZ) String pasta) {
    return celular.listarArquivos(serial, new CaminhoCelular(pasta));
  }

  /** Passa por um arquivo temporário para não carregar vídeos grandes na memória. */
  @GetMapping("/conteudo")
  void baixar(@PathVariable String serial, @RequestParam String caminho, HttpServletResponse resposta)
      throws IOException {
    CaminhoCelular origem = new CaminhoCelular(caminho);
    Path temporario = Files.createTempFile("celular-", ".tmp");
    try {
      celular.copiarDoCelular(serial, origem, temporario);
      resposta.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
      resposta.setContentLengthLong(Files.size(temporario));
      resposta.setHeader(HttpHeaders.CONTENT_DISPOSITION,
          ContentDisposition.attachment().filename(origem.nome(), StandardCharsets.UTF_8).build().toString());
      Files.copy(temporario, resposta.getOutputStream());
    } finally {
      Files.deleteIfExists(temporario);
    }
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  void enviar(@PathVariable String serial, @RequestParam String pasta, @RequestParam MultipartFile arquivo)
      throws IOException {
    CaminhoCelular destino = new CaminhoCelular(pasta);
    CaminhoCelular novo = destino.filho(arquivo.getOriginalFilename());
    // A memória do Android não diferencia maiúsculas de minúsculas nos nomes.
    if (celular.listarArquivos(serial, destino).stream().anyMatch(item -> item.nome().equalsIgnoreCase(novo.nome()))) {
      throw new ArquivoExistenteException(novo.nome());
    }
    Path temporario = Files.createTempFile("celular-", ".tmp");
    try {
      arquivo.transferTo(temporario);
      celular.copiarParaCelular(serial, temporario, novo);
    } finally {
      Files.deleteIfExists(temporario);
    }
  }
}
