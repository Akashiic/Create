#!/bin/sh
# Refaz a conversão do código original inteiro. Apaga mudanças feitas à mão nos arquivos de src/create/java!
# Uso: dev/portar-tudo.sh <pasta do Ponder> <pasta do Flywheel>
set -e
cd "$(dirname "$0")/.."
python3 dev/port.py --force ../src/main/java "$1/common/src/main/java" "$1/neoforge/src/main/java" \
    "$2/common/src/lib/java/dev/engine_room/flywheel/lib/transform" > /dev/null
