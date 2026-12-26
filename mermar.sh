#!/usr/bin/env bash
set -euo pipefail

# Builda o plugin-mermar, deixa o NexusMod com somente o plugin-mermar
# instalado/atualizado e inicia a aplicação montada no repositório do host.
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
NEXUSMOD_HOME="${NEXUSMOD_HOME:-$ROOT_DIR/../NexusMod}"
APP_HOME="$NEXUSMOD_HOME/dist/target/NexusMod-app"
APP_JAR="$APP_HOME/bin/nexusmod-bootstrap-0.0.1.jar"
PLUGINS_DIR="$APP_HOME/plugins"

cd "$ROOT_DIR"

if ! command -v mvn >/dev/null 2>&1; then
  echo "ERRO: Maven (mvn) não encontrado no PATH." >&2
  exit 1
fi

if [ ! -d "$NEXUSMOD_HOME" ]; then
  echo "ERRO: repositório NexusMod não encontrado em $NEXUSMOD_HOME." >&2
  echo "Defina NEXUSMOD_HOME com o caminho do repositório NexusMod." >&2
  exit 1
fi

echo "==> Buildando o plugin-mermar..."
mvn -B -DskipTests clean package

PLUGIN_JAR="$(find "$ROOT_DIR/plugin-mermar/target" -maxdepth 1 -type f \
  -name 'plugin-mermar-*.jar' ! -name '*-sources.jar' ! -name '*-javadoc.jar' -print -quit)"
if [ -z "$PLUGIN_JAR" ] || [ ! -f "$PLUGIN_JAR" ]; then
  echo "ERRO: JAR do plugin-mermar não encontrado em plugin-mermar/target/." >&2
  exit 1
fi

if [ ! -d "$APP_HOME" ] || [ ! -f "$APP_JAR" ]; then
  echo "==> Aplicação NexusMod não montada; executando o build do host..."
  mvn -B -f "$NEXUSMOD_HOME/pom.xml" clean install -DskipTests
fi

PROVIDER_JAR="$(find "$ROOT_DIR/plugin-nexusmod-network/target" -maxdepth 1 -type f \
  -name 'plugin-nexusmod-network-*.jar' ! -name '*-sources.jar' ! -name '*-javadoc.jar' -print -quit)"
if [ -z "$PROVIDER_JAR" ] || [ ! -f "$PROVIDER_JAR" ]; then
  echo "ERRO: JAR do provedor nexusmod-network não encontrado em plugin-nexusmod-network/target/." >&2
  exit 1
fi

echo "==> Removendo plugins instalados e copiando plugin-mermar + provedor de rede..."
mkdir -p "$PLUGINS_DIR"
find "$PLUGINS_DIR" -maxdepth 1 -type f -name '*.jar' -delete
cp -f "$PLUGIN_JAR" "$PLUGINS_DIR/"
cp -f "$PROVIDER_JAR" "$PLUGINS_DIR/"

LIB_DIR="$APP_HOME/lib"
mkdir -p "$LIB_DIR"
NET_API_JAR="$(find "$ROOT_DIR/nexusmod-network-api/target" -maxdepth 1 -type f \
  -name 'nexusmod-network-api-*.jar' ! -name '*-sources.jar' ! -name '*-javadoc.jar' -print -quit)"
NET_RPC_JAR="$(find "$ROOT_DIR/nexusmod-network-rpc/target" -maxdepth 1 -type f \
  -name 'nexusmod-network-rpc-*.jar' ! -name '*-sources.jar' ! -name '*-javadoc.jar' -print -quit)"
if [ -n "$NET_API_JAR" ] && [ -f "$NET_API_JAR" ]; then
  cp -f "$NET_API_JAR" "$LIB_DIR/"
fi
if [ -n "$NET_RPC_JAR" ] && [ -f "$NET_RPC_JAR" ]; then
  cp -f "$NET_RPC_JAR" "$LIB_DIR/"
fi

echo "==> Plugin instalado: $PLUGINS_DIR/$(basename "$PLUGIN_JAR")"
echo "==> Provedor instalado: $PLUGINS_DIR/$(basename "$PROVIDER_JAR")"
echo "==> Iniciando NexusMod..."
exec "$NEXUSMOD_HOME/dist/executar.sh" "$@"
