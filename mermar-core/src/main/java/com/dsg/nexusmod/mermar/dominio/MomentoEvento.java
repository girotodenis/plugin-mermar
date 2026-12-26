package com.dsg.nexusmod.mermar.dominio;

import java.util.Locale;

/** Momento previsto para aplicação do efeito de uma carta de evento. */
public enum MomentoEvento {
	IMEDIATO, DURANTE_TURNOS, FIM_DA_RODADA;

	public static MomentoEvento de(String texto) {
		if (texto == null || texto.isBlank()) {
			throw new IllegalArgumentException("Momento do evento é obrigatório");
		}
		return MomentoEvento.valueOf(texto.trim().toUpperCase(Locale.ROOT));
	}
}
