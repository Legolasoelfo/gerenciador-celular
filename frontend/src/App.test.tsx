import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import { afterEach, expect, it, vi } from 'vitest';
import { App } from './App';

const responder = (corpo: unknown) => new Response(JSON.stringify(corpo), { status: 200 });

/** Simula a API com um celular no estado pedido e registra os pedidos feitos. */
function simularApi(estado: string) {
  const buscar = vi.fn(async (url: string, _opcoes?: RequestInit) => {
    if (url.endsWith('/dispositivos')) {
      return responder({ demonstracao: false, dispositivos: [{ serial: 'A1', modelo: 'Moto G', estado }] });
    }
    if (url.endsWith('/aplicativos')) return responder(['com.exemplo.agenda', 'com.exemplo.banco']);
    if (url.endsWith('/A1')) {
      return responder({
        fabricante: 'Motorola', modelo: 'Moto G', versaoAndroid: '14',
        bateria: { nivel: 50, carregando: false, temperatura: 30 },
        armazenamento: { total: 100, usado: 40 },
      });
    }
    return new Response(null, { status: 204 });
  });
  vi.stubGlobal('fetch', buscar);
  return buscar;
}

afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
  vi.restoreAllMocks();
});

it('orienta a autorizar o computador', async () => {
  simularApi('AGUARDANDO_AUTORIZACAO');
  render(<App />);
  expect(await screen.findByText('Autorize este computador no celular')).toBeTruthy();
});

it('filtra os aplicativos pela busca', async () => {
  simularApi('PRONTO');
  render(<App />);
  await screen.findByText('Agenda');
  fireEvent.change(screen.getByLabelText('Buscar aplicativo'), { target: { value: 'banco' } });
  expect(screen.queryByText('Agenda')).toBeNull();
  expect(screen.getByText('Banco')).toBeTruthy();
});

it('só desinstala depois da confirmação', async () => {
  const buscar = simularApi('PRONTO');
  const confirmar = vi.spyOn(window, 'confirm').mockReturnValue(false);
  render(<App />);
  await screen.findByText('Agenda');
  const remocoes = () => buscar.mock.calls.filter(([, opcoes]) => opcoes?.method === 'DELETE');

  fireEvent.click(screen.getAllByText('Desinstalar')[0]);
  expect(remocoes()).toHaveLength(0);

  confirmar.mockReturnValue(true);
  fireEvent.click(screen.getAllByText('Desinstalar')[0]);
  await screen.findByText('Agenda desinstalado.');
  expect(remocoes()).toHaveLength(1);
});
