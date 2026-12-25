package com.dsg.nexusmod.mermar.dominio;

import java.util.Objects;

import com.dsg.nexusmod.json.JsonObject;

/** Visão pública da partida: idêntica para todos os participantes. */
public record VisaoPublica(JsonObject conteudo) {

	public VisaoPublica {
		Objects.requireNonNull(conteudo, "conteúdo da visão pública é obrigatório");
	}

	public JsonObject paraJson() {
		return conteudo;
	}
}
