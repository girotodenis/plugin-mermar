package com.dsg.nexusmod.mermar.dominio.valor;

/**
 * Identificador tipado de porto. Rejeita valor nulo ou em branco e preserva
 * o texto original sem normalizar espaços. A igualdade é por valor do record,
 * sem comparação com {@code String}.
 */
public record PortoId(String value) {

	public PortoId {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException(
					"PortoId inválido: valor não pode ser nulo ou em branco: "
							+ (value == null ? "null" : "\"" + value + "\""));
		}
	}

	public static PortoId de(String value) {
		return new PortoId(value);
	}

	@Override
	public String toString() {
		return value;
	}
}
