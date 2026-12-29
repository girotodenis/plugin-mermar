package com.dsg.nexusmod.mermar.dominio;

import java.util.List;
import java.util.Objects;

/** Esqueleto de zona marítima para o catálogo do tabuleiro da fase 05. */
public record ZonaMaritima(String id, String nome, List<String> adjacentes, boolean possuiPorto,
		boolean placeholder) {

	public ZonaMaritima {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("id da zona é obrigatório");
		}
		if (nome == null || nome.isBlank()) {
			throw new IllegalArgumentException("nome da zona é obrigatório");
		}
		Objects.requireNonNull(adjacentes, "zonas adjacentes são obrigatórias");
		adjacentes = List.copyOf(adjacentes);
		for (String adjacente : adjacentes) {
			if (adjacente == null || adjacente.isBlank()) {
				throw new IllegalArgumentException("zona adjacente inválida");
			}
		}
	}

	/** Indica se a zona é diretamente adjacente à zona informada. */
	public boolean adjacenteA(String outroId) {
		return adjacentes.contains(outroId);
	}
}
