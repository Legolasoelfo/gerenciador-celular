import { useCallback, useState } from 'react';
import { celularApi } from '../api/celularApi';
import { nomeCurto } from '../util/formato';
import { useAcao, useConsulta } from '../util/useConsulta';
import { Aviso } from './Aviso';

export function PainelAplicativos({ serial }: { serial: string }) {
  const { dados, erro, recarregar } = useConsulta(useCallback(() => celularApi.aplicativos(serial), [serial]));
  const { ocupado, aviso, executar } = useAcao();
  const [busca, setBusca] = useState('');

  const encontrados = dados?.filter((pacote) => pacote.toLowerCase().includes(busca.trim().toLowerCase()));

  const desinstalar = (pacote: string) => {
    if (!window.confirm(`Desinstalar ${pacote}? Os dados do aplicativo serão apagados do celular.`)) return;
    void executar(async () => {
      await celularApi.desinstalar(serial, pacote);
      await recarregar();
      return `${nomeCurto(pacote)} desinstalado.`;
    });
  };

  return (
    <section>
      <div className="barra">
        <h2>Aplicativos</h2>
        <input
          type="search"
          placeholder="Buscar aplicativo"
          aria-label="Buscar aplicativo"
          value={busca}
          onChange={(evento) => setBusca(evento.target.value)}
        />
      </div>
      {aviso && <Aviso {...aviso} />}
      {erro && <Aviso texto={erro} falha />}
      {!dados && !erro && <p>Carregando aplicativos…</p>}
      {encontrados?.length === 0 && <p>Nenhum aplicativo encontrado.</p>}
      <ul className="lista">
        {encontrados?.map((pacote) => (
          <li key={pacote}>
            <div className="lista-nome">
              <strong>{nomeCurto(pacote)}</strong>
              <small>{pacote}</small>
            </div>
            <button
              className="botao"
              disabled={ocupado}
              onClick={() => executar(async () => {
                await celularApi.abrir(serial, pacote);
                return `${nomeCurto(pacote)} aberto no celular.`;
              })}
            >
              Abrir
            </button>
            <button
              className="botao"
              disabled={ocupado}
              onClick={() => executar(async () => {
                await celularApi.encerrar(serial, pacote);
                return `${nomeCurto(pacote)} encerrado.`;
              })}
            >
              Encerrar
            </button>
            <button className="botao botao-perigo" disabled={ocupado} onClick={() => desinstalar(pacote)}>
              Desinstalar
            </button>
          </li>
        ))}
      </ul>
    </section>
  );
}
