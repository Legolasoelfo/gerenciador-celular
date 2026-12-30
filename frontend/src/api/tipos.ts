// Espelha os registros devolvidos pelo backend.

export type Estado = 'PRONTO' | 'AGUARDANDO_AUTORIZACAO' | 'INDISPONIVEL';

export interface Dispositivo {
  serial: string;
  modelo: string;
  estado: Estado;
}

export interface Conexoes {
  demonstracao: boolean;
  dispositivos: Dispositivo[];
}

export interface Detalhes {
  fabricante: string;
  modelo: string;
  versaoAndroid: string;
  bateria: { nivel: number; carregando: boolean; temperatura: number };
  armazenamento: { total: number; usado: number };
}

export interface ItemArquivo {
  nome: string;
  caminho: string;
  pasta: boolean;
  tamanho: number;
  modificadoEm: number;
}

export interface SituacaoBackup {
  ligado: boolean;
  destino: string;
  ultimo: { quando: string; copiados: number; erro: string | null } | null;
}
