package com.dsg.nexusmod.mermar.dominio.valor;

/**
 * Identificador tipado de zona. Rejeita valor nulo ou em branco e preserva
 * o texto original sem normalizar espaços. A igualdade é por valor do record,
 * sem comparação com {@code String}.
 */
public record ZonaId(String value) {

	public ZonaId {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException(
					"ZonaId inválido: valor não pode ser nulo ou em branco: "
							+ (value == null ? "null" : "\"" + value + "\""));
		}
	}

	public static ZonaId de(String value) {
		return new ZonaId(value);
	}

	@Override
	public String toString() {
		return value;
	}
}
