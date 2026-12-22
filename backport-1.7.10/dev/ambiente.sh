#!/bin/bash
# Prepara tudo o que não está no repositório: fontes do Ponder e do Flywheel, o jar oficial do Create, os mods do
# pacote TEOF e um cliente e um servidor 1.7.10 de teste. Pode ser rodado de novo; só baixa o que falta.
#
# Uso: dev/ambiente.sh [teof.zip]     (sem o zip, baixa 1 GB do GitHub)
# Pasta: $CREATE_DEV, ou ~/create-dev.
set -euo pipefail
AQUI=$(cd "$(dirname "$0")" && pwd)
. "$AQUI/comum.sh"
mkdir -p "$DEV"/{fontes,pacote,cliente/game/mods,servidor/mods}

falta=()
for p in openjdk-8-jdk-headless openjdk-17-jdk-headless openjdk-21-jdk xvfb libgl1-mesa-dri libegl1 libegl-mesa0; do
    dpkg -s "$p" >/dev/null 2>&1 || falta+=("$p")
done
if [ ${#falta[@]} -gt 0 ]; then apt-get update -qq || true; apt-get install -y -qq "${falta[@]}" >/dev/null; fi

baixar() { # url destino [sha1]
    [ -s "$2" ] || { mkdir -p "$(dirname "$2")"; curl -fsSL --retry 4 -o "$2.parte" "$1"; mv "$2.parte" "$2"; }
    [ -z "${3:-}" ] || echo "$3  $2" | sha1sum -c --quiet
}
clonar() { # pasta url commit
    [ -d "$DEV/fontes/$1/.git" ] || git clone -q --filter=blob:none "$2" "$DEV/fontes/$1"
    git -C "$DEV/fontes/$1" checkout -q "$3"
}
clonar ponder https://github.com/Creators-of-Create/ponder 43a97d70d04de90896d42939a4306aab88c3a185
clonar flywheel https://github.com/Engine-Room/flywheel b6181168d8669210eb22ab094b000dae244da704
baixar https://cdn.modrinth.com/data/LNytGWDc/versions/UjX6dr61/create-1.21.1-6.0.10.jar "$DEV/create-oficial.jar"

if [ ! -d "$DEV/pacote/.minecraft/patches" ]; then
    zip=${1:-$DEV/teof.zip}
    baixar https://github.com/Akashiic/Technic-Forbidden/releases/download/TEOF-7.6/TEOF-7.6-MANUAL.zip "$zip"
    python3 -I "$AQUI/ambiente.py" extrair "$zip" "$DEV/pacote"
fi
baixar https://launcher.mojang.com/v1/objects/e80d9b3bf5085002218d4be59e668bac718abbc6/client.jar \
    "$DEV/cliente/client.jar" e80d9b3bf5085002218d4be59e668bac718abbc6
baixar https://launcher.mojang.com/v1/objects/952438ac4e01b4d115c5fc38f891710c4941df29/server.jar \
    "$DEV/servidor/minecraft_server.1.7.10.jar" 952438ac4e01b4d115c5fc38f891710c4941df29
baixar https://maven.minecraftforge.net/net/minecraftforge/forge/1.7.10-10.13.4.1614-1.7.10/forge-1.7.10-10.13.4.1614-1.7.10-universal.jar \
    "$DEV/servidor/forge-1.7.10-10.13.4.1614-1.7.10-universal.jar"
python3 -I "$AQUI/ambiente.py" bibliotecas "$DEV"

cp "$DEV"/pacote/.minecraft/libraries/lwjgl3ify-*-forgePatches.jar "$DEV/servidor/forgePatches.jar"
echo eula=true > "$DEV/servidor/eula.txt"
[ -f "$DEV/servidor/server.properties" ] || printf 'online-mode=false\nlevel-type=FLAT\n' > "$DEV/servidor/server.properties"
# O mínimo do pacote: as dependências do port e os mods que mexem no que ele usa.
for m in +unimixins NeoStates chunkapi endlessids etfuturum falsepatternlib gtnhlib hodgepodge lwjgl3ify angelica archaicfix; do
    jar=("$DEV"/pacote/.minecraft/mods/"$m"-*.jar)
    cp --update=none "${jar[0]}" "$DEV/cliente/game/mods/"
    case $m in angelica | archaicfix) ;; *) cp --update=none "${jar[0]}" "$DEV/servidor/mods/" ;; esac
done
echo "Ambiente pronto em $DEV"
