#!/usr/bin/env bash
# Prepara o que faltar, inicia o programa e abre a tela no navegador.
set -euo pipefail
cd "$(dirname "$0")"

PORTA="${PORTA:-8090}"
export PORTA
# "localhost" também pode levar ao endereço IPv6 ::1, onde outro programa poderia atender.
ENDERECO="http://127.0.0.1:$PORTA"
PROGRAMA="backend/target/gerenciador-celular.jar"

exigir() {
  command -v "$1" >/dev/null || { echo "Falta instalar: $1" >&2; exit 1; }
}

# Se já estiver aberto, só mostra a tela.
if curl -fs "$ENDERECO/api/v1/dispositivos" >/dev/null 2>&1; then
  xdg-open "$ENDERECO" >/dev/null 2>&1 || true
  exit 0
fi

exigir java
# Recompila quando o código é mais novo do que o programa pronto.
if [[ ! -f "$PROGRAMA" || -n "$(find frontend/src backend/src/main/java backend/pom.xml -newer "$PROGRAMA" -print -quit)" ]]; then
  exigir npm
  exigir mvn
  echo "Preparando o programa. Na primeira vez isso leva alguns minutos."
  (cd frontend && npm ci --silent && npm run build --silent)
  (cd backend && mvn -q -B package -DskipTests)
fi

# Espera o servidor responder antes de abrir o navegador.
(
  for _ in $(seq 60); do
    if curl -fs "$ENDERECO/api/v1/dispositivos" >/dev/null 2>&1; then
      xdg-open "$ENDERECO" >/dev/null 2>&1 || true
      break
    fi
    sleep 1
  done
) &

echo "Gerenciador de Celular em $ENDERECO (Ctrl+C para fechar)"
exec java -jar "$PROGRAMA"
