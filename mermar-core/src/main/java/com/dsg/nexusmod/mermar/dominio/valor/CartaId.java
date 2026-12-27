package com.dsg.nexusmod.mermar.dominio.valor;

/**
 * Identificador tipado de carta. Rejeita valor nulo ou em branco e preserva
 * o texto original sem normalizar espaços. A igualdade é por valor do record,
 * sem comparação com {@code String}.
 */
public record CartaId(String value) {

	public CartaId {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException(
					"CartaId inválido: valor não pode ser nulo ou em branco: "
							+ (value == null ? "null" : "\"" + value + "\""));
		}
	}

	public static CartaId de(String value) {
		return new CartaId(value);
	}

	@Override
	public String toString() {
		return value;
	}
}
