#!/bin/bash
# Refaz a conversão do código original inteiro. Apaga mudanças feitas à mão nos arquivos de src/create/java!
# O que ainda não tem equivalente fica em build/conversao.txt.
# O que precisa ser escrito à mão vai em src/create/manual, que este script não toca.
# Uso: dev/portar-tudo.sh      (as fontes do Ponder e do Flywheel vêm do dev/ambiente.sh)
set -e
cd "$(dirname "$0")/.."
. dev/comum.sh
exigir_ambiente
rm -rf src/create/java
python3 dev/port.py --force ../src/main/java "$DEV/fontes/ponder/common/src/main/java" "$DEV/fontes/ponder/neoforge/src/main/java" \
    "$DEV/fontes/flywheel/common/src/lib/java/dev/engine_room/flywheel/lib/transform" > build/conversao.txt 2>&1
