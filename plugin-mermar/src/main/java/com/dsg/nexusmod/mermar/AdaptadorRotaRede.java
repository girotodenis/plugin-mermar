package com.dsg.nexusmod.mermar;

import java.math.BigDecimal;
import java.util.Optional;

import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.ModeloResultado;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.aplicacao.rota.EstadoRota;
import com.dsg.nexusmod.mermar.aplicacao.rota.ResultadoRota;

/** Adapta payloads autorizados do protocolo para os tipos neutros da rota. */
final class AdaptadorRotaRede {

	private AdaptadorRotaRede() {
	}

	static EstadoRota estado(ModeloPartida modelo, String jogadorId) {
		return estado(modelo == null ? ObjetoApresentacao.empty() : modelo.documento(), jogadorId);
	}

	static EstadoRota estado(ObjetoApresentacao payload, String jogadorId) {
		ObjetoApresentacao publica = payload == null ? ObjetoApresentacao.empty()
				: payload.getObject("visaoPublica").orElse(ObjetoApresentacao.empty());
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

	static ResultadoRota resultado(ModeloResultado envelope) {
		if (envelope == null) {
			return resultado(ObjetoApresentacao.empty());
		}
		ObjetoApresentacao resultado = envelope.dados();
		String acao = resultado.getString("acao").orElse("");
		String zonaDestino = resultado.getObject("destino")
				.flatMap(destino -> destino.getString("zona")).orElse("");
		Optional<Boolean> sucesso = resultado.getBoolean("sucesso");
		boolean movimentoInterrompido = resultado.getBoolean("movimentoInterrompido").orElse(false);
		return new ResultadoRota(envelope.sequencia(), envelope.aplicado(), envelope.duplicado(), acao,
				zonaDestino, sucesso, movimentoInterrompido);
	}

	static ResultadoRota resultado(ObjetoApresentacao envelopePayload) {
		ObjetoApresentacao payload = envelopePayload == null ? ObjetoApresentacao.empty() : envelopePayload;
		long sequencia = payload.getNumber("sequencia").map(BigDecimal::longValue).orElse(0L);
		boolean aplicado = payload.getBoolean("aplicado").orElse(false);
		boolean duplicado = payload.getBoolean("duplicado").orElse(false);
		ObjetoApresentacao resultado = payload.getObject("resultado").orElse(ObjetoApresentacao.empty());
		String acao = resultado.getString("acao").orElse("");
		String zonaDestino = resultado.getObject("destino")
				.flatMap(destino -> destino.getString("zona")).orElse("");
		Optional<Boolean> sucesso = resultado.getBoolean("sucesso");
		boolean movimentoInterrompido = resultado.getBoolean("movimentoInterrompido").orElse(false);
		return new ResultadoRota(sequencia, aplicado, duplicado, acao, zonaDestino, sucesso,
				movimentoInterrompido);
	}
}
