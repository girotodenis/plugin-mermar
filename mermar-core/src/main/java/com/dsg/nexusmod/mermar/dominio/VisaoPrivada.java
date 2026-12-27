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

	/** Conteúdo privado serializável (cópia defensiva). */
	public ObjetoJson paraJson() {
		return conteudo;
	}

	/** Alias de {@link #paraJson()} para adaptadores de transporte. */
	public ObjetoJson paraDocumento() {
		return conteudo;
	}

	/** Indica se a visão pertence ao solicitante informado. */
	public boolean autorizadaPara(String solicitanteId) {
		return jogadorId.equals(solicitanteId);
	}

	/**
	 * Devolve o conteúdo somente ao próprio jogador.
	 *
	 * @throws IllegalArgumentException quando o solicitante é outro jogador
	 */
	public ObjetoJson paraJogador(String solicitanteId) {
		if (!autorizadaPara(solicitanteId)) {
			throw new IllegalArgumentException("visão privada pertence a outro jogador");
		}
		return conteudo;
	}
}
