#!/bin/bash
# Sobe o servidor dedicado e um cliente que entra nele, usa os itens e sai. Rode antes: ./gradlew assemble reobfDevJar
. "$(dirname "$0")/comum.sh"
O="-Dcreatedev.join=true -Dcreatedev.stubs=true"
FICAR=${FICAR:-32} "$RAIZ/dev/servidor.sh" $O > /dev/null 2>&1 &
sleep 6
"$RAIZ/dev/cena.sh" -Dcreatedev.scene=false $O > /dev/null 2>&1
wait
grep -ahE 'CREATEDEV (FALHA|prova|servidor|cliente)' "$DEV/servidor/run.log" "$DEV/cliente/run.log"
