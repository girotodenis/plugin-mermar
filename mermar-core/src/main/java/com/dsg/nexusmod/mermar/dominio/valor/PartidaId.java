package com.dsg.nexusmod.mermar.dominio.valor;

/**
 * Identificador tipado de partida. Rejeita valor nulo ou em branco e preserva
 * o texto original sem normalizar espaços. A igualdade é por valor do record,
 * sem comparação com {@code String}.
 */
public record PartidaId(String value) {

	public PartidaId {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException(
					"PartidaId inválido: valor não pode ser nulo ou em branco: "
							+ (value == null ? "null" : "\"" + value + "\""));
		}
	}

	public static PartidaId de(String value) {
		return new PartidaId(value);
	}

	@Override
	public String toString() {
		return value;
	}
}
