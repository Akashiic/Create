#!/bin/bash
# Abre o cliente de teste numa tela virtual. Uso: dev/cliente.sh <segundos> [opções da JVM...]
. "$(dirname "$0")/comum.sh"
exigir_ambiente
export JAVA_TOOL_OPTIONS= _JAVA_OPTIONS= LIBGL_ALWAYS_SOFTWARE=1
T=$1; shift
C=$DEV/cliente
CP=$(echo "$DEV"/pacote/.minecraft/libraries/lwjgl3ify-*-forgePatches.jar):$(sed "s#^#$C/#" "$C/cp.txt" | paste -sd:):$C/client.jar
cd "$C/game" || exit 1
timeout "$T" xvfb-run -a -s "-screen 0 1280x720x24 +extension GLX" "$JAVA21" -Xmx5G @"$RAIZ/dev/java-args.txt" \
    -Dcreate.officialJar="$DEV/create-oficial.jar" "$@" -cp "$CP" \
    com.gtnewhorizons.retrofuturabootstrap.MainStartOnFirstThread --username Dev --version 1.7.10 --gameDir . \
    --assetsDir ../assets --assetIndex 1.7.10 --uuid 0 --accessToken 0 --userProperties '{}' --userType legacy \
    --width 1280 --height 720 --tweakClass cpw.mods.fml.common.launcher.FMLTweaker > ../run.log 2>&1
echo "rc $?"
