#!/bin/bash
# Fotografa uma cena no 1.21.1 de verdade, para comparar com o port: dev/original.sh cena.mcfunction foto.png [segundos]
# O chão do mundo fica em y=-60. Exemplo de cena: dev/original/brilho.mcfunction
set -e
export JAVA_TOOL_OPTIONS= _JAVA_OPTIONS= LIBGL_ALWAYS_SOFTWARE=1
AQUI=$(cd "$(dirname "$0")" && pwd)
CENA=$(realpath "$1") FOTO=$(realpath "$2") T=${3:-45} CASA=~/create-dev/ref121
mkdir -p "$CASA/game"
[ -f "$CASA/client.jar" ] || python3 "$AQUI/original/baixar.py"
python3 "$AQUI/original/mundo.py" "$CENA"
cd "$CASA/game"
export CASA FOTO T
xvfb-run -a -s "-screen 0 1280x720x24 +extension GLX" bash -c '
/usr/lib/jvm/java-21-openjdk-amd64/bin/java -Xmx2G -cp "$(cat ../cp.txt):$CASA/client.jar" net.minecraft.client.main.Main \
    --version 1.21.1 --username Ref --accessToken 0 --gameDir . --assetsDir ../assets --assetIndex 17 \
    --width 1280 --height 720 --quickPlaySingleplayer ref > ../run.log 2>&1 &
sleep "$T"; import -window root "$FOTO"; kill $!; sleep 1'
