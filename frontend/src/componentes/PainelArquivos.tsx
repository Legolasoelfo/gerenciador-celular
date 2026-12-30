import { useCallback, useState, type ChangeEvent } from 'react';
import { celularApi } from '../api/celularApi';
import { etapasDoCaminho, formatarTamanho } from '../util/formato';
import { useAcao, useConsulta } from '../util/useConsulta';
import { Aviso } from './Aviso';

export function PainelArquivos({ serial }: { serial: string }) {
  const [pasta, setPasta] = useState('/sdcard');
  const { dados, erro, recarregar } = useConsulta(
    useCallback(() => celularApi.arquivos(serial, pasta), [serial, pasta]),
  );
  const { ocupado, aviso, executar } = useAcao();
  const etapas = etapasDoCaminho(pasta);

  const enviar = (evento: ChangeEvent<HTMLInputElement>) => {
    const campo = evento.target;
    const arquivo = campo.files?.[0];
    if (!arquivo) return;
    void executar(async () => {
      try {
        await celularApi.enviar(serial, pasta, arquivo);
        await recarregar();
        return `${arquivo.name} enviado para o celular.`;
      } finally {
        // Limpa o campo para permitir escolher o mesmo arquivo outra vez.
        campo.value = '';
      }
    });
  };

  return (
    <section>
      <div className="barra">
        <h2>Arquivos</h2>
        <label className={ocupado ? 'botao botao-inativo' : 'botao'}>
          {ocupado ? 'Enviando…' : 'Enviar arquivo'}
          <input type="file" className="so-leitor" onChange={enviar} disabled={ocupado} />
        </label>
      </div>
      <nav className="trilha" aria-label="Pasta atual">
        {etapas.map((etapa, indice) => (
          <button
            key={etapa.caminho}
            onClick={() => setPasta(etapa.caminho)}
            aria-current={indice === etapas.length - 1 ? 'page' : undefined}
          >
            {etapa.nome}
          </button>
        ))}
      </nav>
      {aviso && <Aviso {...aviso} />}
      {erro && <Aviso texto={erro} falha />}
      {!dados && !erro && <p>Carregando arquivos…</p>}
      {dados?.length === 0 && <p>Esta pasta está vazia.</p>}
      <ul className="lista">
        {dados?.map((item) => (
          <li key={item.caminho}>
            <div className="lista-nome">
              <strong>{item.nome}</strong>
              <small>
                {item.pasta
                  ? 'Pasta'
                  : `${formatarTamanho(item.tamanho)}, ${new Date(item.modificadoEm * 1000).toLocaleDateString('pt-BR')}`}
              </small>
            </div>
            {item.pasta ? (
              <button className="botao" onClick={() => setPasta(item.caminho)} aria-label={`Abrir ${item.nome}`}>
                Abrir
              </button>
            ) : (
              <a className="botao" href={celularApi.enderecoArquivo(serial, item.caminho)} download={item.nome}>
                Baixar
              </a>
            )}
          </li>
        ))}
      </ul>
    </section>
  );
}
