#!/usr/bin/env bash
# Liga ou desliga a abertura automática ao entrar no Linux. Uso: ./iniciar-com-o-computador.sh [ligar|desligar]
set -euo pipefail
PASTA="$(cd "$(dirname "$0")" && pwd)"
ATALHO="${XDG_CONFIG_HOME:-$HOME/.config}/autostart/gerenciador-celular.desktop"

case "${1:-ligar}" in
  ligar)
    mkdir -p "$(dirname "$ATALHO")"
    cat > "$ATALHO" <<ATALHO_FIM
[Desktop Entry]
Type=Application
Name=Gerenciador de Celular
Exec="$PASTA/iniciar.sh"
ATALHO_FIM
    echo "O programa vai abrir ao entrar no computador."
    ;;
  desligar)
    rm -f "$ATALHO"
    echo "Abertura automática desligada."
    ;;
  *)
    echo "Uso: $0 [ligar|desligar]" >&2
    exit 1
    ;;
esac
