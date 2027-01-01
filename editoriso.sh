#!/usr/bin/env bash
set -euo pipefail

# Abre o editor visual de desenvolvimento do layout isométrico em uma janela separada.
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT_DIR"

if ! command -v mvn >/dev/null 2>&1; then
  echo "ERRO: Maven (mvn) não encontrado no PATH." >&2
  exit 1
fi

echo "==> Compilando o plugin-mermar..."
mvn -q -DskipTests -pl plugin-mermar -am package dependency:build-classpath \
  -Dmdep.outputFile=target/editoriso-classpath.txt \
  -Dmdep.includeScope=compile

if [ ! -f "$ROOT_DIR/plugin-mermar/target/editoriso-classpath.txt" ]; then
  echo "ERRO: não foi possível resolver o classpath do editor isométrico." >&2
  exit 1
fi

CP="$ROOT_DIR/plugin-mermar/target/classes:$ROOT_DIR/mermar-apresentacao-isometrica/target/classes:$(cat "$ROOT_DIR/plugin-mermar/target/editoriso-classpath.txt")"
JAVA_BIN="${JAVA_HOME:+$JAVA_HOME/bin/}java"

echo "==> Abrindo editor do layout isométrico..."
exec "$JAVA_BIN" --enable-native-access=ALL-UNNAMED -cp "$CP" \
  com.dsg.nexusmod.mermar.EditorIsometricoMermar "$@"
