# Caminhos usados pelos outros scripts.
RAIZ=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)
DEV=${CREATE_DEV:-$HOME/create-dev}
JAVA21=${JAVA21:-/usr/lib/jvm/java-21-openjdk-amd64/bin/java}

copiar_mod() { # pasta de mods
    rm -f "$1"/create-*.jar
    # Com CREATE=1 vai o jar com o Create de verdade; sem ele, o da camada, com os blocos de amostra do mod de teste.
    local fora='create-completo-*'
    [ -n "$CREATE" ] && fora='create-1.7.10-*'
    find "$RAIZ/build/libs" -name 'create-*.jar' ! -name '*-dev.jar' ! -name "$fora" -exec cp {} "$1/" \;
}

exigir_ambiente() {
    [ -d "$DEV/pacote" ] || { echo "Falta o ambiente em $DEV: rode dev/ambiente.sh" >&2; exit 1; }
}
