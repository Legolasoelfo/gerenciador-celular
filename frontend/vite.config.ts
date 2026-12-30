import react from '@vitejs/plugin-react';
import { defineConfig } from 'vitest/config';

export default defineConfig({
  plugins: [react()],
  server: { proxy: { '/api': 'http://127.0.0.1:8090' } },
  // O build vai para dentro do backend, que entrega a tela e a API no mesmo endereço.
  build: { outDir: '../backend/src/main/resources/static', emptyOutDir: true },
  test: { environment: 'jsdom', globals: true },
});
