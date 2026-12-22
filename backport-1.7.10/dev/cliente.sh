#!/bin/bash
# uso: run.sh <timeout_s> [props JVM...]
export JAVA_TOOL_OPTIONS= _JAVA_OPTIONS= LIBGL_ALWAYS_SOFTWARE=1
cd /home/user/work/client; T=$1; shift
FP=/home/user/teof/x/.minecraft/libraries/lwjgl3ify-3.1.2-forgePatches.jar
CP="$FP:$(tr ":" "\n" < cp.txt | sed "s#^#$PWD/#" | paste -sd:):$PWD/client.jar"
cd game; timeout $T xvfb-run -a -s "-screen 0 1280x720x24 +extension GLX" /usr/lib/jvm/java-21-openjdk-amd64/bin/java -Xmx5G @../args.txt "$@" -cp "$CP" com.gtnewhorizons.retrofuturabootstrap.MainStartOnFirstThread --username Dev --version 1.7.10 --gameDir . --assetsDir ../assets --assetIndex 1.7.10 --uuid 0 --accessToken 0 --userProperties '{}' --userType legacy --width 1280 --height 720 --tweakClass cpw.mods.fml.common.launcher.FMLTweaker > ../run.log 2>&1; echo rc $?
