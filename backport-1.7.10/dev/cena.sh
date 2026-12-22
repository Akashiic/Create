#!/bin/bash
# uso: scene.sh <timeout_s> [props JVM...]  copia os jars, roda a cena e mostra o resumo
T=$1; shift
G=/home/user/work/client/game; L=/home/user/Create/backport-1.7.10/build/libs
rm -f $G/mods/create-*.jar $G/*.png
cp $L/create-1.7.10-6.0.11-1.7.10-alpha.1.jar $L/create-dev-6.0.11-1.7.10-alpha.1.jar $G/mods/
/home/user/work/client/run.sh $T -Dcreatedev.scene=true -Dcreate.officialJar=/home/user/work/createjar/create-1.21.1-6.0.10.jar "$@"
ls $G/*.png $G/crash-reports 2>/dev/null
