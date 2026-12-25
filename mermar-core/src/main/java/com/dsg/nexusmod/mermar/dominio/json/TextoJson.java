package com.dsg.nexusmod.mermar.dominio.json;

public record TextoJson(String value) implements ValorJson {

	public TextoJson {
		if (value == null) {
			throw new IllegalArgumentException("value não pode ser nulo");
		}
	}

	@Override
	public Object toJavaObject() {
		return value;
	}
}
