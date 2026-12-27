package com.dsg.nexusmod.mermar.dominio.valor;

import java.util.Objects;

/**
 * Pontos de recompensa não negativos. O limite de 5 níveis por nação é regra
 * do tabuleiro/agregado, não deste valor; entradas acima do limite continuam
 * sendo limitadas pelo agregado. A igualdade é por valor do record, sem
 * comparação com {@code int} ou {@code String}.
 */
public record PontosRecompensa(int value) {

	public PontosRecompensa {
		if (value < 0) {
			throw new IllegalArgumentException(
					"PontosRecompensa inválido: " + value + " (não pode ser negativo)");
		}
	}

	public static PontosRecompensa de(int value) {
		return new PontosRecompensa(value);
	}

	public PontosRecompensa somar(PontosRecompensa outro) {
		Objects.requireNonNull(outro, "PontosRecompensa a somar é obrigatório");
		return new PontosRecompensa(Math.addExact(value, outro.value));
	}

	public PontosRecompensa subtrair(PontosRecompensa outro) {
		Objects.requireNonNull(outro, "PontosRecompensa a subtrair é obrigatório");
		return new PontosRecompensa(Math.subtractExact(value, outro.value));
	}

	@Override
	public String toString() {
		return Integer.toString(value);
	}
}
