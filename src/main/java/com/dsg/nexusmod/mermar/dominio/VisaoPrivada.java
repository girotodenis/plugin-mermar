package com.dsg.nexusmod.mermar.dominio;

import java.util.Objects;

import com.dsg.nexusmod.json.JsonObject;

/**
 * Visão privada calculada exclusivamente para o destinatário: recursos do
 * próprio jogador, decisão pendente e mensagens privadas. Nunca deve ser
 * enviada a outro participante.
 */
public record VisaoPrivada(String jogadorId, JsonObject conteudo) {

	public VisaoPrivada {
		if (jogadorId == null || jogadorId.isBlank()) {
			throw new IllegalArgumentException("jogador da visão privada é obrigatório");
		}
		Objects.requireNonNull(conteudo, "conteúdo da visão privada é obrigatório");
	}

	public JsonObject paraJson() {
		return conteudo;
	}
}
