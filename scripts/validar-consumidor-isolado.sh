#!/usr/bin/env bash
set -euo pipefail

# Valida o consumidor independente usando o JAR do núcleo publicado no
# repositório Maven local. O plugin, o host e o transporte de rede ficam fora
# do classpath do consumidor.
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

if ! command -v mvn >/dev/null 2>&1; then
  echo "ERRO: Maven (mvn) não encontrado no PATH." >&2
  exit 1
fi

echo "==> Instalando o artefato do núcleo no repositório Maven local..."
mvn -B -q -pl mermar-core -am install -DskipTests

JAR="$HOME/.m2/repository/com/dsg/nexusmod/mermar-core/0.0.7/mermar-core-0.0.7.jar"
if [ ! -f "$JAR" ]; then
  echo "ERRO: JAR do núcleo não encontrado em $JAR." >&2
  exit 1
fi
echo "==> JAR do núcleo: $JAR"
sha256sum "$JAR"

echo "==> Resolvendo o classpath declarado do consumidor..."
mvn -B -q -f consumidor-teste/pom.xml dependency:build-classpath \
  -Dmdep.outputFile=target/classpath-consumidor.txt -Dmdep.includeScope=test
echo "==> Classpath do consumidor (sem plugin/host):"
tr ':' '\n' < consumidor-teste/target/classpath-consumidor.txt

echo "==> Executando o teste isolado do consumidor..."
mvn -B -f consumidor-teste/pom.xml clean test
