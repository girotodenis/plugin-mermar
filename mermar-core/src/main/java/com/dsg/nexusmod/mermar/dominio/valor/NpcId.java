package com.dsg.nexusmod.mermar.dominio.valor;

/**
 * Identificador tipado de NPC. Rejeita valor nulo ou em branco e preserva
 * o texto original sem normalizar espaços. A igualdade é por valor do record,
 * sem comparação com {@code String}.
 */
public record NpcId(String value) {

	public NpcId {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException(
					"NpcId inválido: valor não pode ser nulo ou em branco: "
							+ (value == null ? "null" : "\"" + value + "\""));
		}
	}

	/**
	 * Fábrica equivalente a {@code new NpcId(value)}.
	 *
	 * @param value texto do identificador, não nulo e não em branco
	 * @return identificador tipado com o texto informado
	 * @throws IllegalArgumentException se {@code value} for nulo ou em branco
	 */
	public static NpcId de(String value) {
		return new NpcId(value);
	}

	/** Devolve o texto original do identificador, sem normalização. */
	@Override
	public String toString() {
		return value;
	}
}
