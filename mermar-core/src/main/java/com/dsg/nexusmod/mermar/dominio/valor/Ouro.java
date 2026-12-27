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

	public static Ouro de(int value) {
		return new Ouro(value);
	}

	public Ouro somar(Ouro outro) {
		Objects.requireNonNull(outro, "Ouro a somar é obrigatório");
		return new Ouro(Math.addExact(value, outro.value));
	}

	public Ouro subtrair(Ouro outro) {
		Objects.requireNonNull(outro, "Ouro a subtrair é obrigatório");
		return new Ouro(Math.subtractExact(value, outro.value));
	}

	@Override
	public String toString() {
		return Integer.toString(value);
	}
}
