package com.dsg.nexusmod.mermar.dominio.valor;

/**
 * Identificador tipado de jogador. Rejeita valor nulo ou em branco e preserva
 * o texto original sem normalizar espaços. A igualdade é por valor do record,
 * sem comparação com {@code String}.
 */
public record JogadorId(String value) {

	public JogadorId {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException(
					"JogadorId inválido: valor não pode ser nulo ou em branco: "
							+ (value == null ? "null" : "\"" + value + "\""));
		}
	}

	public static JogadorId de(String value) {
		return new JogadorId(value);
	}

	@Override
	public String toString() {
		return value;
	}
}
