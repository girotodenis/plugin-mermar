package com.dsg.nexusmod.mermar.dominio.valor;

import java.util.Objects;

/**
 * Quantidade de ouro não negativa, coerente com o domínio (o saldo é sempre
 * limitado a zero). O VO é imutável; operações retornam novos valores. A
 * igualdade é por valor do record, sem comparação com {@code int} ou
 * {@code String}.
 */
public record Ouro(int value) {

	public Ouro {
		if (value < 0) {
			throw new IllegalArgumentException("Ouro inválido: " + value + " (não pode ser negativo)");
		}
	}

	/**
	 * Fábrica equivalente a {@code new Ouro(value)}.
	 *
	 * @param value quantidade de ouro, não negativa
	 * @return valor de ouro com a quantidade informada
	 * @throws IllegalArgumentException se {@code value} for negativo
	 */
	public static Ouro de(int value) {
		return new Ouro(value);
	}

	/**
	 * Soma exata de dois valores de ouro.
	 *
	 * @param outro outro valor de ouro, obrigatório
	 * @return novo {@code Ouro} com a soma
	 * @throws NullPointerException se {@code outro} for nulo
	 * @throws ArithmeticException se a soma estourar o intervalo de {@code int}
	 */
	public Ouro somar(Ouro outro) {
		Objects.requireNonNull(outro, "Ouro a somar é obrigatório");
		return new Ouro(Math.addExact(value, outro.value));
	}

	/**
	 * Subtração exata de dois valores de ouro; o resultado não pode ser negativo
	 * (o saldo é sempre limitado a zero).
	 *
	 * @param outro valor a subtrair, obrigatório
	 * @return novo {@code Ouro} com a diferença
	 * @throws NullPointerException se {@code outro} for nulo
	 * @throws IllegalArgumentException se o resultado for negativo
	 * @throws ArithmeticException se a subtração estourar o intervalo de {@code int}
	 */
	public Ouro subtrair(Ouro outro) {
		Objects.requireNonNull(outro, "Ouro a subtrair é obrigatório");
		return new Ouro(Math.subtractExact(value, outro.value));
	}

	/** Devolve a quantidade numérica como texto decimal simples. */
	@Override
	public String toString() {
		return Integer.toString(value);
	}
}
