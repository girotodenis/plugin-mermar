package com.dsg.nexusmod.mermar.dominio.efeito;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Resultado da aplicação de um efeito de GLORIA.
 *
 * @param escolhaPendente indica que o efeito abriu uma decisão e aguarda
 * continuação via {@link com.dsg.nexusmod.mermar.dominio.efeito.gloria.EfeitoGloria#aplicarEscolha}
 * @param detalhe mensagem de texto do efeito
 * @param extra dados estruturados extras anexados ao registro de resolução
 * (pode ser nulo/vazio conforme o efeito)
 */
public record ResultadoEfeitoGloria(boolean escolhaPendente, String detalhe, ObjetoJson extra) {
}
