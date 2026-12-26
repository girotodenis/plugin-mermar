package com.dsg.nexusmod.mermar.rede;

import java.math.BigDecimal;
import java.util.Objects;

import com.dsg.nexusmod.json.JsonNull;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonValue;

/**
 * Envelope JSON do protocolo: tipo, partida, jogador, sequência e payload.
 * A sequência é o número de mensagem do jogador; comandos usam sequências
 * crescentes a partir de 1 para garantir aplicação única na reconexão.
 */
public record Envelope(TipoMensagem tipo, String partida, String jogador, long sequencia, JsonObject payload) {

	public Envelope {
		Objects.requireNonNull(tipo, "tipo é obrigatório");
		partida = partida == null ? "" : partida;
		jogador = jogador == null ? "" : jogador;
		if (sequencia < 0) {
			throw new IllegalArgumentException("sequência não pode ser negativa: " + sequencia);
		}
		payload = payload == null ? JsonObject.empty() : payload;
	}

	public static Envelope de(TipoMensagem tipo, String partida, String jogador, long sequencia, JsonObject payload) {
		return new Envelope(tipo, partida, jogador, sequencia, payload);
	}

	public JsonObject paraJson() {
		return JsonObject.builder()
				.put("tipo", tipo.name())
				.put("partida", partida)
				.put("jogador", jogador)
				.put("sequencia", BigDecimal.valueOf(sequencia))
				.put("payload", payload)
				.build();
	}

	public static Envelope deJson(JsonObject json) {
		Objects.requireNonNull(json, "objeto do envelope é obrigatório");
		String tipoTexto = json.getString("tipo")
				.orElseThrow(() -> new IllegalArgumentException("campo 'tipo' ausente"));
		TipoMensagem tipo;
		try {
			tipo = TipoMensagem.valueOf(tipoTexto);
		} catch (IllegalArgumentException e) {
			throw new IllegalArgumentException("tipo de mensagem desconhecido: " + tipoTexto);
		}
		String partida = json.getString("partida").orElse("");
		String jogador = json.getString("jogador").orElse("");
		BigDecimal numeroSequencia = json.getNumber("sequencia").orElse(BigDecimal.ZERO);
		long sequencia;
		try {
			sequencia = numeroSequencia.longValueExact();
		} catch (ArithmeticException e) {
			throw new IllegalArgumentException("campo 'sequencia' deve ser inteiro", e);
		}
		if (sequencia < 0) {
			throw new IllegalArgumentException("campo 'sequencia' não pode ser negativo");
		}
		JsonValue valorPayload = json.get("payload");
		JsonObject payload;
		if (valorPayload == null || valorPayload instanceof JsonNull) {
			payload = JsonObject.empty();
		} else if (valorPayload instanceof JsonObject objeto) {
			payload = objeto;
		} else {
			throw new IllegalArgumentException("campo 'payload' deve ser objeto JSON");
		}
		return new Envelope(tipo, partida, jogador, sequencia, payload);
	}
}
