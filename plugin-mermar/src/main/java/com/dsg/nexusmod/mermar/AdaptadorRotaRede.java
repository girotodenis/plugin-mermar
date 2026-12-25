package com.dsg.nexusmod.mermar;

import java.math.BigDecimal;
import java.util.Optional;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.aplicacao.rota.EstadoRota;
import com.dsg.nexusmod.mermar.aplicacao.rota.ResultadoRota;

/** Adapta payloads autorizados do protocolo para os tipos neutros da rota. */
final class AdaptadorRotaRede {

	private AdaptadorRotaRede() {
	}

	static EstadoRota estado(JsonObject payload, String jogadorId) {
		JsonObject publica = payload == null ? JsonObject.empty()
				: payload.getObject("visaoPublica").orElse(JsonObject.empty());
		String zonaAtual = publica.getObject("posicoes")
				.flatMap(posicoes -> posicoes.getObject(jogadorId))
				.flatMap(posicao -> posicao.getString("zona"))
				.orElse("");
		boolean emCombate = publica.getBoolean("emCombate").orElse(false);
		String estado = publica.getString("estado").orElse("");
		String aguardandoJogador = publica.getString("aguardandoJogador").orElse("");
		String aguardandoDecisaoDe = publica.getString("aguardandoDecisaoDe").orElse("");
		String jogadorAtivo = publica.getString("jogadorAtivo").orElse("");
		int acoesRestantes = publica.getNumber("acoesRestantes")
				.map(BigDecimal::intValue).orElse(0);
		return new EstadoRota(zonaAtual, emCombate, "ENCERRADA".equalsIgnoreCase(estado),
				aguardandoJogador, aguardandoDecisaoDe, jogadorAtivo, acoesRestantes);
	}

	static ResultadoRota resultado(JsonObject envelopePayload) {
		JsonObject payload = envelopePayload == null ? JsonObject.empty() : envelopePayload;
		long sequencia = payload.getNumber("sequencia").map(BigDecimal::longValue).orElse(0L);
		boolean aplicado = payload.getBoolean("aplicado").orElse(false);
		boolean duplicado = payload.getBoolean("duplicado").orElse(false);
		JsonObject resultado = payload.getObject("resultado").orElse(JsonObject.empty());
		String acao = resultado.getString("acao").orElse("");
		String zonaDestino = resultado.getObject("destino")
				.flatMap(destino -> destino.getString("zona")).orElse("");
		Optional<Boolean> sucesso = resultado.getBoolean("sucesso");
		boolean movimentoInterrompido = resultado.getBoolean("movimentoInterrompido").orElse(false);
		return new ResultadoRota(sequencia, aplicado, duplicado, acao, zonaDestino, sucesso,
				movimentoInterrompido);
	}
}
