package com.dsg.nexusmod.mermar.dominio;

import java.util.Locale;

/** Momento previsto para aplicação do efeito de uma carta de evento. */
public enum MomentoEvento {
	/** Aplica-se imediatamente ao resolver a carta. */
	IMEDIATO,
	/** Aplica-se durante os turnos seguintes. */
	DURANTE_TURNOS,
	/** Aplica-se ao final da rodada. */
	FIM_DA_RODADA;

	/**
	 * Converte o texto para o momento de evento correspondente (case-insensitive).
	 *
	 * @throws IllegalArgumentException quando o texto é vazio ou desconhecido
	 */
	public static MomentoEvento de(String texto) {
		if (texto == null || texto.isBlank()) {
			throw new IllegalArgumentException("Momento do evento é obrigatório");
		}
		return MomentoEvento.valueOf(texto.trim().toUpperCase(Locale.ROOT));
	}
}
