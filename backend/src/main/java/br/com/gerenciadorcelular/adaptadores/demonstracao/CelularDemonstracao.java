package br.com.gerenciadorcelular.adaptadores.demonstracao;

import br.com.gerenciadorcelular.aplicacao.FalhaCelularException;
import br.com.gerenciadorcelular.aplicacao.porta.CelularGateway;
import br.com.gerenciadorcelular.dominio.CaminhoCelular;
import br.com.gerenciadorcelular.dominio.DetalhesDispositivo;
import br.com.gerenciadorcelular.dominio.DetalhesDispositivo.Armazenamento;
import br.com.gerenciadorcelular.dominio.DetalhesDispositivo.Bateria;
import br.com.gerenciadorcelular.dominio.Dispositivo;
import br.com.gerenciadorcelular.dominio.ItemArquivo;
import br.com.gerenciadorcelular.dominio.PacoteAndroid;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import javax.imageio.ImageIO;

/** Celular fictício, guardado na memória, para conhecer o programa sem um aparelho. */
public class CelularDemonstracao implements CelularGateway {
  public static final String SERIAL = "demonstracao";
  private static final long GIGABYTE = 1024L * 1024 * 1024;

  private final Set<String> aplicativos = new TreeSet<>(Set.of(
      "br.com.exemplo.agenda", "br.com.exemplo.banco", "br.com.exemplo.musica", "br.com.exemplo.notas"));
  /** Caminho e conteúdo de cada arquivo. As pastas são deduzidas dos caminhos. */
  private final Map<String, byte[]> arquivos = new ConcurrentSkipListMap<>();
  private final long criadoEm = Instant.now().getEpochSecond();

  public CelularDemonstracao() {
    arquivos.put("/sdcard/DCIM/Camera/foto-praia.png", desenharTela(new Color(0x1B7F9E), new Color(0xF2C879)));
    arquivos.put("/sdcard/DCIM/Camera/foto-serra.png", desenharTela(new Color(0x2F5D50), new Color(0xA7C4A0)));
    arquivos.put("/sdcard/Download/lista-de-compras.txt", "Arroz\nFeijão\nCafé\n".getBytes(StandardCharsets.UTF_8));
    arquivos.put("/sdcard/Documents/anotacoes.txt", "Arquivo de demonstração.\n".getBytes(StandardCharsets.UTF_8));
  }

  @Override
  public boolean demonstracao() {
    return true;
  }

  @Override
  public List<Dispositivo> listarDispositivos() {
    return List.of(new Dispositivo(SERIAL, "Celular de demonstração", Dispositivo.Estado.PRONTO));
  }

  @Override
  public DetalhesDispositivo detalhar(String serial) {
    conferir(serial);
    return new DetalhesDispositivo("Exemplo", "Celular de demonstração", "15",
        new Bateria(78, true, 29.5), new Armazenamento(128 * GIGABYTE, 74 * GIGABYTE));
  }

  @Override
  public synchronized List<PacoteAndroid> listarAplicativos(String serial) {
    conferir(serial);
    return aplicativos.stream().map(PacoteAndroid::new).toList();
  }

  @Override
  public void abrirAplicativo(String serial, PacoteAndroid pacote) {
    conferirAplicativo(serial, pacote);
  }

  @Override
  public void encerrarAplicativo(String serial, PacoteAndroid pacote) {
    conferirAplicativo(serial, pacote);
  }

  @Override
  public synchronized void desinstalarAplicativo(String serial, PacoteAndroid pacote) {
    conferirAplicativo(serial, pacote);
    aplicativos.remove(pacote.valor());
  }

  @Override
  public List<ItemArquivo> listarArquivos(String serial, CaminhoCelular pasta) {
    conferir(serial);
    String prefixo = pasta.valor() + "/";
    Stream<ItemArquivo> pastas = arquivos.keySet().stream()
        .filter(caminho -> caminho.startsWith(prefixo) && caminho.indexOf('/', prefixo.length()) > 0)
        .map(caminho -> caminho.substring(prefixo.length(), caminho.indexOf('/', prefixo.length())))
        .distinct()
        .map(nome -> new ItemArquivo(nome, prefixo + nome, true, 0, criadoEm));
    Stream<ItemArquivo> soltos = arquivos.entrySet().stream()
        .filter(item -> item.getKey().startsWith(prefixo) && item.getKey().indexOf('/', prefixo.length()) < 0)
        .map(item -> new ItemArquivo(item.getKey().substring(prefixo.length()), item.getKey(), false,
            item.getValue().length, criadoEm));
    return Stream.concat(pastas, soltos).toList();
  }

  @Override
  public void copiarDoCelular(String serial, CaminhoCelular origem, Path destino) {
    conferir(serial);
    byte[] conteudo = arquivos.get(origem.valor());
    if (conteudo == null) {
      throw new FalhaCelularException("Arquivo não encontrado no celular.");
    }
    try {
      Files.write(destino, conteudo);
    } catch (IOException erro) {
      throw new UncheckedIOException(erro);
    }
  }

  @Override
  public void copiarParaCelular(String serial, Path origem, CaminhoCelular destino) {
    conferir(serial);
    try {
      arquivos.put(destino.valor(), Files.readAllBytes(origem));
    } catch (IOException erro) {
      throw new UncheckedIOException(erro);
    }
  }

  @Override
  public byte[] capturarTela(String serial) {
    conferir(serial);
    return desenharTela(new Color(0x173B45), new Color(0x6FA79A));
  }

  private static void conferir(String serial) {
    if (!SERIAL.equals(serial)) {
      throw new FalhaCelularException("Celular não encontrado.");
    }
  }

  private synchronized void conferirAplicativo(String serial, PacoteAndroid pacote) {
    conferir(serial);
    if (!aplicativos.contains(pacote.valor())) {
      throw new FalhaCelularException("Aplicativo não encontrado.");
    }
  }

  /** Desenha só formas, sem texto, para funcionar em computadores sem fontes instaladas. */
  private static byte[] desenharTela(Color topo, Color base) {
    BufferedImage imagem = new BufferedImage(360, 720, BufferedImage.TYPE_INT_RGB);
    Graphics2D pincel = imagem.createGraphics();
    pincel.setPaint(new GradientPaint(0, 0, topo, 0, 720, base));
    pincel.fillRect(0, 0, 360, 720);
    pincel.setColor(new Color(255, 255, 255, 90));
    for (int icone = 0; icone < 12; icone++) {
      pincel.fillRoundRect(32 + (icone % 4) * 78, 400 + (icone / 4) * 90, 58, 58, 18, 18);
    }
    pincel.dispose();
    try (ByteArrayOutputStream saida = new ByteArrayOutputStream()) {
      ImageIO.write(imagem, "png", saida);
      return saida.toByteArray();
    } catch (IOException erro) {
      throw new UncheckedIOException(erro);
    }
  }
}
