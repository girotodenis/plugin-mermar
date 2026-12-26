package com.dsg.nexusmod.mermar.dominio;

import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Visão autorizada da preparação para um participante: a parte pública da
 * mesa e a parte privada somente do próprio jogador.
 */
public record VisaoPreparacao(String jogadorId, ObjetoJson publica, ObjetoJson privada) {

	public VisaoPreparacao {
		if (jogadorId == null || jogadorId.isBlank()) {
			throw new IllegalArgumentException("jogador da visão de preparação é obrigatório");
		}
		publica = Objects.requireNonNull(publica, "visão pública é obrigatória").copia();
		privada = Objects.requireNonNull(privada, "visão privada é obrigatória").copia();
	}

	public boolean autorizadaPara(String solicitanteId) {
		return jogadorId.equals(solicitanteId);
	}

	public ObjetoJson privadaParaJogador(String solicitanteId) {
		if (!autorizadaPara(solicitanteId)) {
			throw new IllegalArgumentException("visão de preparação pertence a outro jogador");
		}
		return privada;
	}

	public ObjetoJson paraJson() {
		return ObjetoJson.builder()
				.put("publica", publica)
				.put("privada", privada)
				.build();
	}
}
