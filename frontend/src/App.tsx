import { useState } from 'react';
import { celularApi } from './api/celularApi';
import { Aviso } from './componentes/Aviso';
import { Bancada } from './componentes/Bancada';
import { PainelAplicativos } from './componentes/PainelAplicativos';
import { PainelArquivos } from './componentes/PainelArquivos';
import { PainelBackup } from './componentes/PainelBackup';
import { SemCelular } from './componentes/SemCelular';
import { useConsulta } from './util/useConsulta';

const PAINEIS = [
  { nome: 'Aplicativos', Painel: PainelAplicativos },
  { nome: 'Arquivos', Painel: PainelArquivos },
  { nome: 'Backup', Painel: PainelBackup },
];

export function App() {
  // A repetição da consulta é o que faz um celular aparecer sozinho ao ser conectado.
  const { dados, erro } = useConsulta(celularApi.conexoes, 3_000);
  const [escolhido, setEscolhido] = useState<string | null>(null);
  const [aba, setAba] = useState(0);

  const dispositivos = dados?.dispositivos ?? [];
  const atual =
    dispositivos.find(({ serial }) => serial === escolhido) ??
    dispositivos.find(({ estado }) => estado === 'PRONTO') ??
    dispositivos[0];
  const pronto = atual?.estado === 'PRONTO';
  const { Painel } = PAINEIS[aba];

  return (
    <div className="programa">
      <aside className="manta">
        <h1>Gerenciador de Celular</h1>
        {dispositivos.length > 1 && (
          <label className="seletor">
            Celular
            <select value={atual?.serial} onChange={(evento) => setEscolhido(evento.target.value)}>
              {dispositivos.map(({ serial, modelo }) => (
                <option key={serial} value={serial}>{modelo} ({serial})</option>
              ))}
            </select>
          </label>
        )}
        {pronto ? (
          <>
            <p className="modelo">{atual.modelo}</p>
            <Bancada key={atual.serial} dispositivo={atual} />
          </>
        ) : (
          <div className="moldura moldura-vazia"><p>Nenhum celular pronto</p></div>
        )}
      </aside>
      <main>
        {dados?.demonstracao && (
          <p className="faixa">
            Modo demonstração: os dados são fictícios. Para usar seu celular, instale o adb e abra o programa de novo.
          </p>
        )}
        {erro && <Aviso texto={erro} falha />}
        {pronto && (
          <>
            <nav className="abas" aria-label="Ferramentas">
              {PAINEIS.map(({ nome }, indice) => (
                <button key={nome} onClick={() => setAba(indice)} aria-current={indice === aba ? 'page' : undefined}>
                  {nome}
                </button>
              ))}
            </nav>
            <Painel key={atual.serial} serial={atual.serial} />
          </>
        )}
        {dados && !pronto && <SemCelular dispositivo={atual} />}
      </main>
    </div>
  );
}
