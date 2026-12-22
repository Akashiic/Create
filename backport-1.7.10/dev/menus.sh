#!/bin/bash
# Entra com o cliente no servidor dedicado, mexe em um baú do port e mostra o que os dois lados viram.
# Rode antes: ./gradlew assemble reobfDevJar. Fotos: $CREATE_DEV/cliente/game/screenshots/remoto-*.png
. "$(dirname "$0")/comum.sh"
exigir_ambiente
FICAR=40 "$RAIZ/dev/servidor.sh" -Dcreatedev.menus=true > /dev/null 2>&1 &
sleep 5
copiar_mod "$DEV/cliente/game/mods"
rm -f "$DEV"/cliente/game/screenshots/remoto-*.png
"$RAIZ/dev/cliente.sh" 90 -Dcreatedev.menus=true
wait
grep -ahE 'CREATEDEV|Exception|at .*com\.akashic' "$DEV/servidor/run.log" "$DEV/cliente/run.log" | grep -v 'Failed to parse\|Error loading class' | cut -c1-200 | head -"${N:-40}"
