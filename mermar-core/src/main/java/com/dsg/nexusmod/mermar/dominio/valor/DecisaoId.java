package com.dsg.nexusmod.mermar.dominio.valor;

/**
 * Identificador tipado de decisão. Rejeita valor nulo ou em branco e preserva
 * o texto original sem normalizar espaços. A igualdade é por valor do record,
 * sem comparação com {@code String}.
 */
public record DecisaoId(String value) {

	public DecisaoId {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException(
					"DecisaoId inválido: valor não pode ser nulo ou em branco: "
							+ (value == null ? "null" : "\"" + value + "\""));
		}
	}

	public static DecisaoId de(String value) {
		return new DecisaoId(value);
	}

	@Override
	public String toString() {
		return value;
	}
}
