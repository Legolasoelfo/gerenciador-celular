import { expect, it } from 'vitest';
import { etapasDoCaminho, formatarTamanho, nomeCurto } from './formato';

it('escolhe a unidade do tamanho', () => {
  expect(formatarTamanho(0)).toBe('0 B');
  expect(formatarTamanho(1536)).toBe('1,5 KB');
  expect(formatarTamanho(128 * 1024 ** 3)).toBe('128 GB');
});

it('mostra o nome curto do aplicativo', () => {
  expect(nomeCurto('br.com.exemplo.agenda')).toBe('Agenda');
});

it('divide o caminho em etapas', () => {
  expect(etapasDoCaminho('/sdcard/DCIM')).toEqual([
    { nome: 'Memória do celular', caminho: '/sdcard' },
    { nome: 'DCIM', caminho: '/sdcard/DCIM' },
  ]);
});
