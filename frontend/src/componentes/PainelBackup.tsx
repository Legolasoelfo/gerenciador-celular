import { celularApi } from '../api/celularApi';
import { useAcao, useConsulta } from '../util/useConsulta';
import { Aviso } from './Aviso';

export function PainelBackup({ serial }: { serial: string }) {
  const { dados, setDados, erro } = useConsulta(celularApi.backup, 10_000);
  const { ocupado, aviso, executar } = useAcao();

  const alternar = (ligado: boolean) => executar(async () => setDados(await celularApi.definirBackup(ligado)));

  const copiarAgora = () =>
    executar(async () => {
      const situacao = await celularApi.executarBackup(serial);
      setDados(situacao);
      const copiados = situacao.ultimo?.copiados ?? 0;
      if (copiados === 0) return 'Todas as fotos já estavam salvas.';
      return copiados === 1 ? '1 foto copiada.' : `${copiados} fotos copiadas.`;
    });

  return (
    <section>
      <div className="barra">
        <h2>Backup de fotos</h2>
        <button className="botao" onClick={copiarAgora} disabled={ocupado}>
          {ocupado ? 'Copiando…' : 'Copiar agora'}
        </button>
      </div>
      {aviso && <Aviso {...aviso} />}
      {erro && <Aviso texto={erro} falha />}
      {dados && (
        <>
          <label className="opcao">
            <input
              type="checkbox"
              checked={dados.ligado}
              disabled={ocupado}
              onChange={(evento) => alternar(evento.target.checked)}
            />
            <span>
              <strong>Copiar fotos novas automaticamente</strong>
              <small>Enquanto o celular estiver conectado, a pasta da câmera é verificada a cada minuto.</small>
            </span>
          </label>
          <p>
            As cópias ficam em <code>{dados.destino}</code>. Nada é apagado do celular.
          </p>
          {dados.ultimo && !dados.ultimo.erro && (
            <p>Última verificação em {new Date(dados.ultimo.quando).toLocaleString('pt-BR')}.</p>
          )}
          {dados.ultimo?.erro && <Aviso texto={`O último backup falhou. ${dados.ultimo.erro}`} falha />}
        </>
      )}
    </section>
  );
}
