package com.dsg.nexusmod.mermar.dominio;

import java.util.Locale;
import java.util.Objects;

/**
 * Borda impressa no mapa e a zona vizinha alcançada ao atravessá-la. A borda é
 * normalizada em maiúsculas e a zona vizinha recebe {@code trim}.
 */
public record AdjacenciaMapa(String borda, DirecaoMapa direcao, String zonaVizinha) {

	public AdjacenciaMapa {
		if (borda == null || borda.isBlank()) {
			throw new IllegalArgumentException("borda da adjacência é obrigatória");
		}
		Objects.requireNonNull(direcao, "direção da adjacência é obrigatória");
		if (zonaVizinha == null || zonaVizinha.isBlank()) {
			throw new IllegalArgumentException("zona vizinha da adjacência é obrigatória");
		}
		borda = borda.trim().toUpperCase(Locale.ROOT);
		zonaVizinha = zonaVizinha.trim();
	}
}
