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

	/**
	 * Fábrica equivalente a {@code new EventoId(value)}.
	 *
	 * @param value texto do identificador, não nulo e não em branco
	 * @return identificador tipado com o texto informado
	 * @throws IllegalArgumentException se {@code value} for nulo ou em branco
	 */
	public static EventoId de(String value) {
		return new EventoId(value);
	}

	/** Devolve o texto original do identificador, sem normalização. */
	@Override
	public String toString() {
		return value;
	}
}
