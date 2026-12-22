#!/bin/bash
# Monta uma cena no cliente de teste, fotografa e mostra o que deu errado. Rode antes: ./gradlew assemble reobfDevJar
# SEGUNDOS=200 muda o limite de tempo. Conferência dos eventos: SEGUNDOS=240 dev/cena.sh -Dcreatedev.events=true
# CENA escolhe outra cena: particles (painel com todas as partículas), riding (montar, andar, sair e voltar ao mundo),
# parrot (o papagaio do Ponder; com -Dcreatedev.modernJar=<jar 1.21.1> não precisa baixar as texturas),
# pose (os braços de quem mira com as duas mãos e o rastro do teleporte),
# reach (o alcance da mão e os efeitos), glow (o contorno do brilho).
# Uso: [CENA=particles] dev/cena.sh [-Dcreatedev.blocks=shaft,cogwheel...] [outras opções da JVM]
# Fotos: $CREATE_DEV/cliente/game/screenshots; registro: $CREATE_DEV/cliente/run.log
. "$(dirname "$0")/comum.sh"
exigir_ambiente
C=$DEV/cliente
copiar_mod "$C/game/mods"
rm -f "$C"/game/screenshots/*.png "$C/run.log"
"$RAIZ/dev/cliente.sh" "${SEGUNDOS:=110}" "-Dcreatedev.${CENA:-scene}=true" "$@" > "$C/cena.out" 2>&1 &
for _ in $(seq "$SEGUNDOS"); do
    sleep 1
    grep -q '^rc' "$C/cena.out" && break
    if grep -qaE 'Game crashed|requires mods|ReportedException' "$C/run.log" 2>/dev/null; then
        sleep 4
        pkill -f -- "-Dcreatedev.${CENA:-scene}=true"
        break
    fi
done
wait
cat "$C/cena.out"
ls "$C"/game/screenshots/*.png 2>/dev/null
grep -anE 'FATAL|Exception|Caused by|CREATEDEV|\[Create\]|InvalidInj|at .*com\.(akashic|simibubi)' "$C/run.log" |
    grep -v 'Arquivo não encontrado' | cut -c1-240 | head -"${N:-40}"
