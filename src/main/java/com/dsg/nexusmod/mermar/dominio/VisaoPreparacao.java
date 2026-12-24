package com.dsg.nexusmod.mermar.dominio;

import java.util.Objects;

import com.dsg.nexusmod.json.JsonObject;

/**
 * Visão autorizada da preparação para um participante: a parte pública da
 * mesa e a parte privada somente do próprio jogador.
 */
public record VisaoPreparacao(JsonObject publica, JsonObject privada) {

	public VisaoPreparacao {
		Objects.requireNonNull(publica, "visão pública é obrigatória");
		Objects.requireNonNull(privada, "visão privada é obrigatória");
	}

	public JsonObject paraJson() {
		return JsonObject.builder()
				.put("publica", publica)
				.put("privada", privada)
				.build();
	}
}
