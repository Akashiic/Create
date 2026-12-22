#!/bin/bash
# Toca os sons do port no cliente de teste com o OpenAL gravando num arquivo e mede o que saiu em cada ouvido.
# Rode antes: ./gradlew assemble reobfDevJar. Gravação: $CREATE_DEV/cliente/som.wav; registro: $CREATE_DEV/cliente/run.log
. "$(dirname "$0")/comum.sh"
exigir_ambiente
C=$DEV/cliente
copiar_mod "$C/game/mods"
rm -f "$C/run.log" "$C/som.wav"
printf '[general]\ndrivers = wave\nchannels = stereo\nfrequency = 44100\nsample-type = int16\n[wave]\nfile = %s\n' "$C/som.wav" > "$C/alsoft.conf"
export ALSOFT_CONF="$C/alsoft.conf" ALSOFT_DRIVERS=wave
"$RAIZ/dev/cliente.sh" "${T:-110}" -Dcreatedev.sounds=true -Dcreatedev.recording="$C/som.wav" \
    -Dorg.lwjgl.openal.libname="${OPENAL:-/usr/lib/x86_64-linux-gnu/libopenal.so.1}" "$@"
grep -anE 'CREATEDEV sem|CREATEDEV sons|CREATEDEV troca|FATAL|Exception|Caused by|InvalidInj|Unable to play' "$C/run.log" | sed 's/.*CREATEDEV //' | cut -c1-200 | head -"${N:-60}"
python3 -I "$RAIZ/dev/medir-som.py" "$C/run.log" "$C/som.wav"
