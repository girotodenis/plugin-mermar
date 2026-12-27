package com.dsg.nexusmod.mermar.dominio;

import java.util.Locale;

/** Categoria de navio NPC: naval (por nação) ou pirata (por embarcação). */
public enum CategoriaNpc {
	NAVAL, PIRATA;

	/**
	 * Converte um texto (case-insensitive) para a categoria correspondente.
	 *
	 * @param texto nome da categoria
	 * @return a categoria correspondente
	 * @throws IllegalArgumentException quando o texto é vazio ou não corresponde a uma categoria
	 */
	public static CategoriaNpc de(String texto) {
		if (texto == null || texto.isBlank()) {
			throw new IllegalArgumentException("Categoria de NPC é obrigatória");
		}
		return CategoriaNpc.valueOf(texto.trim().toUpperCase(Locale.ROOT));
	}
}
