import { useCallback, useEffect, useState } from 'react';
import { celularApi } from '../api/celularApi';
import type { Dispositivo } from '../api/tipos';
import { formatarTamanho } from '../util/formato';
import { useAcao, useConsulta } from '../util/useConsulta';
import { Aviso } from './Aviso';

/** O celular sobre a bancada, com a tela capturada dentro da moldura e as medidas do aparelho. */
export function Bancada({ dispositivo }: { dispositivo: Dispositivo }) {
  const { serial } = dispositivo;
  const { dados, erro } = useConsulta(useCallback(() => celularApi.detalhes(serial), [serial]), 15_000);
  const [imagem, setImagem] = useState<string | null>(null);
  const { ocupado, aviso, executar } = useAcao();

  // Libera a memória da captura anterior quando ela é trocada ou a tela é fechada.
  useEffect(() => () => {
    if (imagem) URL.revokeObjectURL(imagem);
  }, [imagem]);

  const capturar = () =>
    executar(async () => setImagem(URL.createObjectURL(await celularApi.tela(serial))));

  const memoria = dados?.armazenamento;
  const usado = memoria && memoria.total > 0 ? Math.round((memoria.usado / memoria.total) * 100) : 0;

  return (
    <div className="aparelho">
      <div className="moldura">
        {imagem ? (
          <img src={imagem} alt={`Tela atual do ${dispositivo.modelo}`} />
        ) : (
          <p>Capture a tela para vê-la aqui.</p>
        )}
      </div>
      <div className="acoes-tela">
        <button className="botao botao-destaque" onClick={capturar} disabled={ocupado}>
          {ocupado ? 'Capturando…' : 'Capturar tela'}
        </button>
        {imagem && (
          <a className="botao botao-manta" href={imagem} download="tela-do-celular.png">
            Salvar imagem
          </a>
        )}
      </div>
      {aviso && <Aviso {...aviso} />}
      {erro && <Aviso texto={erro} falha />}
      {dados && memoria && (
        <dl className="medidas">
          <div>
            <dt>Aparelho</dt>
            <dd>{dados.fabricante}, Android {dados.versaoAndroid}</dd>
          </div>
          <div>
            <dt>Bateria</dt>
            <dd>
              {dados.bateria.nivel}%{dados.bateria.carregando && ', carregando'}
              <meter min={0} max={100} value={dados.bateria.nivel} aria-label="Nível da bateria" />
            </dd>
          </div>
          <div>
            <dt>Memória usada</dt>
            <dd>
              {formatarTamanho(memoria.usado)} de {formatarTamanho(memoria.total)}
              <meter min={0} max={100} value={usado} aria-label="Memória usada" />
            </dd>
          </div>
          <div>
            <dt>Temperatura</dt>
            <dd>{dados.bateria.temperatura.toLocaleString('pt-BR')} °C</dd>
          </div>
        </dl>
      )}
    </div>
  );
}
