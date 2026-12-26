package com.dsg.nexusmod.network.provedor;

import java.math.BigDecimal;
import java.util.Objects;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonValue;
import com.dsg.nexusmod.network.VersaoProtocolo;

/**
 * Quadro do protocolo genérico do provedor: identifica jogo/versão da sala,
 * o tipo de quadro e um payload textual opaco. O payload de jogo nunca é
 * interpretado aqui.
 */
record QuadroRede(String jogo, VersaoProtocolo versao, TipoQuadro tipo, String sala, String jogador,
		long sequencia, String mensagemTipo, String payload) {

	QuadroRede {
		jogo = jogo == null ? "" : jogo.trim();
		Objects.requireNonNull(versao, "versão do protocolo é obrigatória");
		Objects.requireNonNull(tipo, "tipo de quadro é obrigatório");
		sala = sala == null ? "" : sala;
		jogador = jogador == null ? "" : jogador;
		if (sequencia < 0) {
			throw new IllegalArgumentException("sequência não pode ser negativa: " + sequencia);
		}
		mensagemTipo = mensagemTipo == null ? "" : mensagemTipo;
		payload = payload == null ? "" : payload;
	}

	static QuadroRede de(String jogo, VersaoProtocolo versao, TipoQuadro tipo, String sala, String jogador,
			JsonObject payloadJson) {
		return new QuadroRede(jogo, versao, tipo, sala, jogador, 0, "", JsonTexto.paraTexto(payloadJson));
	}

	JsonObject payloadJson() {
		JsonValue valor = JsonTexto.ler(payload);
		if (valor instanceof JsonObject objeto) {
			return objeto;
		}
		throw new IllegalArgumentException("Payload de quadro deve ser objeto JSON");
	}

	JsonObject paraJson() {
		return JsonObject.builder()
				.put("jogo", jogo)
				.put("versao", versao.formato())
				.put("tipo", tipo.name())
				.put("sala", sala)
				.put("jogador", jogador)
				.put("sequencia", BigDecimal.valueOf(sequencia))
				.put("mensagemTipo", mensagemTipo)
				.put("payload", payload)
				.build();
	}

	static QuadroRede deJson(JsonObject json) {
		Objects.requireNonNull(json, "objeto do quadro é obrigatório");
		String tipoTexto = json.getString("tipo")
				.orElseThrow(() -> new IllegalArgumentException("campo 'tipo' ausente"));
		TipoQuadro tipo;
		try {
			tipo = TipoQuadro.valueOf(tipoTexto);
		} catch (IllegalArgumentException e) {
			throw new IllegalArgumentException("tipo de quadro desconhecido: " + tipoTexto);
		}
		String jogo = json.getString("jogo").orElse("");
		String versaoTexto = json.getString("versao")
				.orElseThrow(() -> new IllegalArgumentException("campo 'versao' ausente"));
		VersaoProtocolo versao = VersaoProtocolo.de(versaoTexto);
		String sala = json.getString("sala").orElse("");
		String jogador = json.getString("jogador").orElse("");
		long sequencia = json.getNumber("sequencia").map(BigDecimal::longValue).orElse(0L);
		String mensagemTipo = json.getString("mensagemTipo").orElse("");
		String payload = json.getString("payload").orElse("");
		return new QuadroRede(jogo, versao, tipo, sala, jogador, sequencia, mensagemTipo, payload);
	}
}
