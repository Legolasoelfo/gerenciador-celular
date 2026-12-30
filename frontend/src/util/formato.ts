const UNIDADES = ['B', 'KB', 'MB', 'GB', 'TB'];

/** Mostra um tamanho em bytes na maior unidade que dê um número de 1 para cima. */
export function formatarTamanho(bytes: number): string {
  let valor = bytes;
  let unidade = 0;
  while (valor >= 1024 && unidade < UNIDADES.length - 1) {
    valor /= 1024;
    unidade++;
  }
  return `${valor.toLocaleString('pt-BR', { maximumFractionDigits: 1 })} ${UNIDADES[unidade]}`;
}

/** Nome curto de um app: a última parte de "br.com.exemplo.agenda" vira "Agenda". */
export function nomeCurto(pacote: string): string {
  const ultima = pacote.slice(pacote.lastIndexOf('.') + 1);
  return ultima.charAt(0).toUpperCase() + ultima.slice(1);
}

/** Divide "/sdcard/DCIM" em etapas clicáveis, começando pela memória do celular. */
export function etapasDoCaminho(caminho: string): { nome: string; caminho: string }[] {
  const partes = caminho.split('/').filter(Boolean);
  return partes.map((nome, indice) => ({
    nome: indice === 0 ? 'Memória do celular' : nome,
    caminho: '/' + partes.slice(0, indice + 1).join('/'),
  }));
}
