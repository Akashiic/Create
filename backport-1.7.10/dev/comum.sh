# Caminhos usados pelos outros scripts.
RAIZ=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)
DEV=${CREATE_DEV:-$HOME/create-dev}
JAVA21=${JAVA21:-/usr/lib/jvm/java-21-openjdk-amd64/bin/java}

copiar_mod() { # pasta de mods
    rm -f "$1"/create-*.jar
    find "$RAIZ/build/libs" -name 'create-*.jar' ! -name '*-dev.jar' -exec cp {} "$1/" \;
}

exigir_ambiente() {
    [ -d "$DEV/pacote" ] || { echo "Falta o ambiente em $DEV: rode dev/ambiente.sh" >&2; exit 1; }
}
