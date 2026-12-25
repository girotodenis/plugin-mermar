#!/usr/bin/env bash
# Baixa e atualiza o binário bore embutido no plugin (Linux x86_64, musl).
# Uso: scripts/atualizar-bore.sh [versao] [sha256_do_tar.gz]
# Exemplo: scripts/atualizar-bore.sh 0.6.0
set -euo pipefail

VERSAO="${1:-0.6.0}"
VERSAO_TAG="v${VERSAO#v}"
SHA_ESPERADO="${2:-${BORE_TAR_SHA256:-}}"
ALVO="x86_64-unknown-linux-musl"
ARQUIVO="bore-${VERSAO_TAG}-${ALVO}.tar.gz"
URL="https://github.com/ekzhang/bore/releases/download/${VERSAO_TAG}/${ARQUIVO}"
LICENCA_URL="https://raw.githubusercontent.com/ekzhang/bore/${VERSAO_TAG}/LICENSE"
RAIZ="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DIR="${RAIZ}/mermar-rede/src/main/resources-bin/mermar/bore/${VERSAO_TAG}"

TMP="$(mktemp -d)"
trap 'rm -rf "${TMP}"' EXIT

echo "Baixando ${URL}..."
curl -fsSL --retry 3 --max-time 120 -o "${TMP}/${ARQUIVO}" "${URL}"

if [[ -n "${SHA_ESPERADO}" ]]; then
	echo "Conferindo SHA-256 do arquivo baixado..."
	printf '%s  %s\n' "${SHA_ESPERADO}" "${TMP}/${ARQUIVO}" | sha256sum -c -
else
	echo "SHA-256 do arquivo baixado (não informado para conferência):"
	sha256sum "${TMP}/${ARQUIVO}"
fi

tar -xzf "${TMP}/${ARQUIVO}" -C "${TMP}" bore
mkdir -p "${DIR}"
install -m 0755 "${TMP}/bore" "${DIR}/bore-linux-x86_64"
HASH_BINARIO="$(sha256sum "${DIR}/bore-linux-x86_64" | cut -d' ' -f1)"
printf '%s  %s\n' "${HASH_BINARIO}" "bore-linux-x86_64" > "${DIR}/SHA256SUMS"
curl -fsSL --retry 3 --max-time 60 -o "${DIR}/LICENSE-bore.txt" "${LICENCA_URL}"

BINARIO_JAVA="${RAIZ}/mermar-rede/src/main/java/com/dsg/nexusmod/mermar/rede/BinarioBore.java"
if [[ -f "${BINARIO_JAVA}" ]]; then
	sed -i -E "s/(VERSAO = \")[^\"]+(\";)/\1${VERSAO_TAG}\2/" "${BINARIO_JAVA}"
fi

echo "bore ${VERSAO_TAG} atualizado em ${DIR}"
echo "SHA-256 do binário: ${HASH_BINARIO}"
echo "Revise também o THIRD-PARTY-NOTICES.md e rode 'mvn test'."
