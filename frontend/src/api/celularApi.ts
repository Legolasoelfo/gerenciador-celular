import type { Conexoes, Detalhes, ItemArquivo, SituacaoBackup } from './tipos';

const BASE = '/api/v1';

/** Endereço de um celular. O serial pode conter ":" quando a conexão é por Wi-Fi. */
const doCelular = (serial: string) => `${BASE}/dispositivos/${encodeURIComponent(serial)}`;

/** Faz o pedido e transforma falhas em mensagens que podem ir direto para a tela. */
async function pedir(url: string, opcoes: RequestInit = {}): Promise<Response> {
  let resposta: Response;
  try {
    resposta = await fetch(url, {
      ...opcoes,
      headers: { 'X-Gerenciador-Celular': '1', ...opcoes.headers },
    });
  } catch {
    throw new Error('O programa não está respondendo. Confira se ele continua aberto no computador.');
  }
  if (!resposta.ok) {
    const problema = await resposta.json().catch(() => null);
    throw new Error(problema?.detail ?? 'Não foi possível concluir a operação.');
  }
  return resposta;
}

const ler = async <T>(url: string, opcoes?: RequestInit): Promise<T> => (await pedir(url, opcoes)).json();

export const celularApi = {
  conexoes: () => ler<Conexoes>(`${BASE}/dispositivos`),
  detalhes: (serial: string) => ler<Detalhes>(doCelular(serial)),
  tela: async (serial: string) => (await pedir(`${doCelular(serial)}/tela`)).blob(),

  aplicativos: (serial: string) => ler<string[]>(`${doCelular(serial)}/aplicativos`),
  abrir: (serial: string, pacote: string) =>
    pedir(`${doCelular(serial)}/aplicativos/${pacote}/abrir`, { method: 'POST' }),
  encerrar: (serial: string, pacote: string) =>
    pedir(`${doCelular(serial)}/aplicativos/${pacote}/encerrar`, { method: 'POST' }),
  desinstalar: (serial: string, pacote: string) =>
    pedir(`${doCelular(serial)}/aplicativos/${pacote}`, { method: 'DELETE' }),

  arquivos: (serial: string, pasta: string) =>
    ler<ItemArquivo[]>(`${doCelular(serial)}/arquivos?${new URLSearchParams({ pasta })}`),
  enderecoArquivo: (serial: string, caminho: string) =>
    `${doCelular(serial)}/arquivos/conteudo?${new URLSearchParams({ caminho })}`,
  enviar: (serial: string, pasta: string, arquivo: File) => {
    const corpo = new FormData();
    corpo.append('pasta', pasta);
    corpo.append('arquivo', arquivo);
    return pedir(`${doCelular(serial)}/arquivos`, { method: 'POST', body: corpo });
  },

  backup: () => ler<SituacaoBackup>(`${BASE}/backup`),
  definirBackup: (ligado: boolean) =>
    ler<SituacaoBackup>(`${BASE}/backup`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ ligado }),
    }),
  executarBackup: (serial: string) =>
    ler<SituacaoBackup>(`${BASE}/backup/${encodeURIComponent(serial)}`, { method: 'POST' }),
};
