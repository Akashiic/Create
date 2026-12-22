#!/bin/bash
# Sobe o servidor dedicado de teste com o mod, espera carregar, para e mostra o resumo.
# FICAR=20 espera mais segundos antes de parar; ENQUANTO=arquivo espera o arquivo sumir; LIMITE=200 é o tempo máximo.
# Com CREATE=1 o mundo é outro, porque os dois catálogos não têm os mesmos blocos.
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
done; sleep "${FICAR:-2}"; while [ -e "${ENQUANTO:-/nada}" ]; do sleep 1; done; echo stop; sleep 8) |
    timeout "${LIMITE:-110}" "$JAVA21" -Xmx3G @"$RAIZ/dev/java-args.txt" -Dcreate.officialJar="$DEV/create-oficial.jar" "$@" -jar forgePatches.jar nogui --world "${CREATE:+create-}world" >> run.log 2>&1
grep -anE 'Done \(|FATAL|Exception|Caused|\[Create\]|at .*com\.(akashic|simibubi)' run.log | cut -c1-240 | head -"${N:-30}"
