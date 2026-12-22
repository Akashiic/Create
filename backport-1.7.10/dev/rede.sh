#!/bin/bash
# Sobe o servidor dedicado, liga nele um cliente e mostra as conferências dos pacotes e da configuração.
# Uso: dev/rede.sh [opções da JVM do cliente...]
. "$(dirname "$0")/comum.sh"
exigir_ambiente
rm -f "$DEV/servidor/run.log"
aberto=$(mktemp)
trap 'rm -f "$aberto"' EXIT
ENQUANTO=$aberto LIMITE=280 N=5 "$RAIZ/dev/servidor.sh" -Dfml.queryResult=confirm -Dcreatedev.network=true > "$DEV/servidor/rede.out" 2>&1 &
servidor=$!
until grep -qaE 'Done \(|Crash Report|forced into state AVAILABLE' "$DEV/servidor/run.log" 2>/dev/null || ! kill -0 $servidor 2>/dev/null; do
    sleep 1
done
mkdir -p "$DEV/cliente/game/mods"
copiar_mod "$DEV/cliente/game/mods"
"$RAIZ/dev/cliente.sh" 200 -Dcreatedev.network=true "$@"
rm -f "$aberto"
wait $servidor
grep -ahoE 'CREATEDEV evento.*' "$DEV/cliente/run.log"
