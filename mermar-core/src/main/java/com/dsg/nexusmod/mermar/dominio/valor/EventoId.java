package com.dsg.nexusmod.mermar.dominio.valor;

/**
 * Identificador tipado de evento. Rejeita valor nulo ou em branco e preserva
 * o texto original sem normalizar espaços. A igualdade é por valor do record,
 * sem comparação com {@code String}.
 */
public record EventoId(String value) {

	public EventoId {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException(
					"EventoId inválido: valor não pode ser nulo ou em branco: "
							+ (value == null ? "null" : "\"" + value + "\""));
		}
	}

	public static EventoId de(String value) {
		return new EventoId(value);
	}

	@Override
	public String toString() {
		return value;
	}
}
