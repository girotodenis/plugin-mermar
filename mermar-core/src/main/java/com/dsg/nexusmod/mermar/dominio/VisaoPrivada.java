package com.dsg.nexusmod.mermar.dominio;

import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Visão privada calculada exclusivamente para o destinatário: recursos do
 * próprio jogador, decisão pendente e mensagens privadas. Nunca deve ser
 * enviada a outro participante.
 */
public record VisaoPrivada(String jogadorId, ObjetoJson conteudo) {

	public VisaoPrivada {
		if (jogadorId == null || jogadorId.isBlank()) {
			throw new IllegalArgumentException("jogador da visão privada é obrigatório");
		}
		conteudo = Objects.requireNonNull(conteudo, "conteúdo da visão privada é obrigatório").copia();
		if (conteudo.getString("jogador").filter(dono -> !dono.equals(jogadorId)).isPresent()) {
			throw new IllegalArgumentException("visão privada pertence a outro jogador");
		}
	}

	public ObjetoJson paraJson() {
		return conteudo;
	}

	public ObjetoJson paraDocumento() {
		return conteudo;
	}

	public boolean autorizadaPara(String solicitanteId) {
		return jogadorId.equals(solicitanteId);
	}

	public ObjetoJson paraJogador(String solicitanteId) {
		if (!autorizadaPara(solicitanteId)) {
			throw new IllegalArgumentException("visão privada pertence a outro jogador");
		}
		return conteudo;
	}
}
