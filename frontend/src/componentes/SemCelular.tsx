import type { Dispositivo } from '../api/tipos';

/** Orienta a pessoa enquanto nenhum celular está pronto para uso. */
export function SemCelular({ dispositivo }: { dispositivo?: Dispositivo }) {
  if (dispositivo?.estado === 'AGUARDANDO_AUTORIZACAO') {
    return (
      <section className="orientacao">
        <h2>Autorize este computador no celular</h2>
        <p>Desbloqueie o aparelho e toque em Permitir no aviso de depuração USB. Esta tela avança sozinha.</p>
      </section>
    );
  }
  if (dispositivo) {
    return (
      <section className="orientacao">
        <h2>O celular não está respondendo</h2>
        <p>Desconecte o cabo, conecte de novo e deixe o aparelho desbloqueado.</p>
      </section>
    );
  }
  return (
    <section className="orientacao">
      <h2>Conecte um celular Android</h2>
      <ol>
        <li>Em Configurações, Sobre o telefone, toque sete vezes em Número da versão.</li>
        <li>Em Opções do desenvolvedor, ligue a Depuração USB.</li>
        <li>Conecte o cabo USB e aceite o aviso na tela do celular.</li>
      </ol>
      <p>O aparelho aparece aqui assim que for reconhecido.</p>
    </section>
  );
}
