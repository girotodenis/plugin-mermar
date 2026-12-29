package com.dsg.nexusmod.mermar.dominio.json;

/**
 * Valor JSON textual imutável; nulo é proibido (use {@link NuloJson} para o
 * nulo explícito).
 */
public record TextoJson(String value) implements ValorJson {

	public TextoJson {
		if (value == null) {
			throw new IllegalArgumentException("value não pode ser nulo");
		}
	}

	/** Devolve o próprio texto do valor. */
	@Override
	public Object toJavaObject() {
		return value;
	}
}
