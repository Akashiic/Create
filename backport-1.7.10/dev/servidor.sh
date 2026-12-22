#!/bin/bash
# Sobe o servidor dedicado de teste com o mod, espera carregar, para e mostra o resumo.
# Uso: dev/servidor.sh [opções da JVM...]        registro: $CREATE_DEV/servidor/run.log
. "$(dirname "$0")/comum.sh"
exigir_ambiente
cd "$DEV/servidor" || exit 1
copiar_mod mods
export JAVA_TOOL_OPTIONS= _JAVA_OPTIONS=
: > run.log
# A entrada fica aberta até o "stop", que fecha o servidor salvando o mundo.
(for _ in $(seq 85); do
    sleep 1
    grep -qaE 'Done \(|Crash Report|forced into state AVAILABLE|fml confirm' run.log && break
done; sleep "${FICAR:-2}"; echo stop; sleep 8) |
    timeout 110 "$JAVA21" -Xmx3G @"$RAIZ/dev/java-args.txt" "$@" -jar forgePatches.jar nogui >> run.log 2>&1
grep -anE 'Done \(|FATAL|Exception|Caused|\[Create\]|at .*com\.(akashic|simibubi)' run.log | cut -c1-240 | head -"${N:-30}"
