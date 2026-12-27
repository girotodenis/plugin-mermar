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

	/**
	 * Fábrica equivalente a {@code new PontosRecompensa(value)}.
	 *
	 * @param value pontos não negativos
	 * @return pontos de recompensa com o valor informado
	 * @throws IllegalArgumentException se {@code value} for negativo
	 */
	public static PontosRecompensa de(int value) {
		return new PontosRecompensa(value);
	}

	/**
	 * Soma exata de dois conjuntos de pontos.
	 *
	 * @param outro pontos a somar, obrigatórios
	 * @return novo {@code PontosRecompensa} com a soma
	 * @throws NullPointerException se {@code outro} for nulo
	 * @throws ArithmeticException se a soma estourar o intervalo de {@code int}
	 */
	public PontosRecompensa somar(PontosRecompensa outro) {
		Objects.requireNonNull(outro, "PontosRecompensa a somar é obrigatório");
		return new PontosRecompensa(Math.addExact(value, outro.value));
	}

	/**
	 * Subtração exata de dois conjuntos de pontos; o resultado não pode ser
	 * negativo.
	 *
	 * @param outro pontos a subtrair, obrigatórios
	 * @return novo {@code PontosRecompensa} com a diferença
	 * @throws NullPointerException se {@code outro} for nulo
	 * @throws IllegalArgumentException se o resultado for negativo
	 * @throws ArithmeticException se a subtração estourar o intervalo de {@code int}
	 */
	public PontosRecompensa subtrair(PontosRecompensa outro) {
		Objects.requireNonNull(outro, "PontosRecompensa a subtrair é obrigatório");
		return new PontosRecompensa(Math.subtractExact(value, outro.value));
	}

	/** Devolve os pontos como texto decimal simples. */
	@Override
	public String toString() {
		return Integer.toString(value);
	}
}
