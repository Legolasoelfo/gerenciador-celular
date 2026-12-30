import { useCallback, useEffect, useRef, useState } from 'react';

const mensagemDe = (falha: unknown) => (falha instanceof Error ? falha.message : 'Erro inesperado.');

/**
 * Busca dados ao abrir a tela e, se houver intervalo, repete a busca.
 * A função `buscar` precisa ser estável (useCallback), pois uma nova função refaz a busca.
 */
export function useConsulta<T>(buscar: () => Promise<T>, intervalo?: number) {
  const [dados, setDados] = useState<T | null>(null);
  const [erro, setErro] = useState<string | null>(null);
  // Numera os pedidos para ignorar uma resposta antiga que chegue depois de uma mais nova.
  const pedidoAtual = useRef(0);

  const recarregar = useCallback(async () => {
    const pedido = ++pedidoAtual.current;
    try {
      const resposta = await buscar();
      if (pedido === pedidoAtual.current) {
        setDados(resposta);
        setErro(null);
      }
    } catch (falha) {
      if (pedido === pedidoAtual.current) setErro(mensagemDe(falha));
    }
  }, [buscar]);

  useEffect(() => {
    let ativo = true;
    let espera: ReturnType<typeof setTimeout> | undefined;
    setDados(null);
    // A próxima busca só é marcada quando a anterior termina, para não acumular pedidos.
    const repetir = async () => {
      await recarregar();
      if (ativo && intervalo) espera = setTimeout(repetir, intervalo);
    };
    void repetir();
    return () => {
      ativo = false;
      pedidoAtual.current++;
      clearTimeout(espera);
    };
  }, [recarregar, intervalo]);

  return { dados, setDados, erro, recarregar };
}

/** Controla uma ação da pessoa: bloqueia cliques repetidos e guarda a mensagem do resultado. */
export function useAcao() {
  const [ocupado, setOcupado] = useState(false);
  const [aviso, setAviso] = useState<{ texto: string; falha: boolean } | null>(null);

  const executar = useCallback(async (acao: () => Promise<string | void>) => {
    setOcupado(true);
    setAviso(null);
    try {
      const texto = await acao();
      if (texto) setAviso({ texto, falha: false });
    } catch (falha) {
      setAviso({ texto: mensagemDe(falha), falha: true });
    } finally {
      setOcupado(false);
    }
  }, []);

  return { ocupado, aviso, executar };
}
