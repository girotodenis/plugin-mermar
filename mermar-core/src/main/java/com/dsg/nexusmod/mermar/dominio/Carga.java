package com.dsg.nexusmod.mermar.dominio;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonString;
import com.dsg.nexusmod.json.JsonValue;

/**
 * Carta de carga na posse de um jogador, identificada pelo id da carta e pela
 * mercadoria correspondente. A classificação de mercadorias do catálogo
 * oficial ainda está pendente (seção 19); quando vazia, a carga não casa com
 * nenhuma demanda.
 */
public record Carga(String id, String mercadoria) {

	public Carga {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("id da carga é obrigatório");
		}
		mercadoria = mercadoria == null ? "" : mercadoria.trim();
	}

	public JsonObject paraJson() {
		return JsonObject.builder()
				.put("id", id)
				.put("mercadoria", mercadoria)
				.build();
	}

	public static Carga deJson(JsonValue valor) {
		if (valor instanceof JsonObject objeto) {
			String id = objeto.getString("id").map(String::trim).orElse("");
			return new Carga(id, objeto.getString("mercadoria").orElse(""));
		}
		if (valor instanceof JsonString texto) {
			return new Carga(texto.value(), "");
		}
		throw new IllegalArgumentException("Registro de carga inválido: " + valor);
	}
}
