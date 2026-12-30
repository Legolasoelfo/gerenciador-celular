/** Resultado de uma ação ou erro de carregamento, anunciado também por leitores de tela. */
export function Aviso({ texto, falha = false }: { texto: string; falha?: boolean }) {
  return (
    <p className={falha ? 'aviso aviso-falha' : 'aviso'} role={falha ? 'alert' : 'status'}>
      {texto}
    </p>
  );
}
