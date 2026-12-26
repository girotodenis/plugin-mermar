#!/usr/bin/env bash
# Baixa e atualiza o binário zrok2 embutido no plugin (Linux x86_64).
# Uso: scripts/atualizar-zrok.sh [versao] [sha256_do_tar.gz]
# Exemplo: scripts/atualizar-zrok.sh 2.0.12
set -euo pipefail

VERSAO="${1:-2.0.12}"
VERSAO_SEM_V="${VERSAO#v}"
VERSAO_TAG="v${VERSAO_SEM_V}"
SHA_ESPERADO="${2:-${ZROK_TAR_SHA256:-}}"
ALVO="linux_amd64"
PASTA="zrok_${VERSAO_SEM_V}_${ALVO}"
ARQUIVO="${PASTA}.tar.gz"
URL="https://github.com/openziti/zrok/releases/download/${VERSAO_TAG}/${ARQUIVO}"
LICENCA_URL="https://raw.githubusercontent.com/openziti/zrok/${VERSAO_TAG}/LICENSE"
RAIZ="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DIR="${RAIZ}/plugin-nexusmod-network/src/main/resources-bin/nexusmod-network/zrok/${VERSAO_TAG}"

TMP="$(mktemp -d)"
trap 'rm -rf "${TMP}"' EXIT

echo "Baixando ${URL}..."
curl -fsSL --retry 3 --max-time 300 -o "${TMP}/${ARQUIVO}" "${URL}"

if [[ -n "${SHA_ESPERADO}" ]]; then
	echo "Conferindo SHA-256 do arquivo baixado..."
	printf '%s  %s\n' "${SHA_ESPERADO}" "${TMP}/${ARQUIVO}" | sha256sum -c -
else
	echo "SHA-256 do arquivo baixado (não informado para conferência):"
	sha256sum "${TMP}/${ARQUIVO}"
fi

tar -xzf "${TMP}/${ARQUIVO}" -C "${TMP}" "${PASTA}/zrok2"
mkdir -p "${DIR}"
install -m 0755 "${TMP}/${PASTA}/zrok2" "${DIR}/zrok-linux-x86_64"
HASH_BINARIO="$(sha256sum "${DIR}/zrok-linux-x86_64" | cut -d' ' -f1)"
printf '%s  %s\n' "${HASH_BINARIO}" "zrok-linux-x86_64" > "${DIR}/SHA256SUMS"
curl -fsSL --retry 3 --max-time 60 -o "${DIR}/LICENSE-zrok.txt" "${LICENCA_URL}"

BINARIO_JAVA="${RAIZ}/plugin-nexusmod-network/src/main/java/com/dsg/nexusmod/network/provedor/BinarioZrok.java"
if [[ -f "${BINARIO_JAVA}" ]]; then
	sed -i -E "s/(VERSAO = \")[^\"]+(\";)/\1${VERSAO_TAG}\2/" "${BINARIO_JAVA}"
fi

echo "zrok ${VERSAO_TAG} atualizado em ${DIR}"
echo "SHA-256 do binário: ${HASH_BINARIO}"
echo "Revise também o THIRD-PARTY-NOTICES.md e rode 'mvn test'."
