package com.dsg.nexusmod.mermar.dominio.valor;

/**
 * Identificador tipado de capitão. Rejeita valor nulo ou em branco e preserva
 * o texto original sem normalizar espaços. A igualdade é por valor do record,
 * sem comparação com {@code String}.
 */
public record CapitaoId(String value) {

	public CapitaoId {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException(
					"CapitaoId inválido: valor não pode ser nulo ou em branco: "
							+ (value == null ? "null" : "\"" + value + "\""));
		}
	}

	public static CapitaoId de(String value) {
		return new CapitaoId(value);
	}

	@Override
	public String toString() {
		return value;
	}
}
