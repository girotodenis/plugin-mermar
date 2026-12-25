package com.dsg.nexusmod.mermar.apresentacao;

public record TextoApresentacao(String value) implements ValorApresentacao {

	public TextoApresentacao {
		value = value == null ? "" : value;
	}

	@Override
	public Object toJavaObject() {
		return value;
	}
}
