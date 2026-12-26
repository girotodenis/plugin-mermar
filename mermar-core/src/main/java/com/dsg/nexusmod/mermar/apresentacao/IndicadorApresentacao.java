package com.dsg.nexusmod.mermar.apresentacao;

public record IndicadorApresentacao(boolean value) implements ValorApresentacao {

	@Override
	public Object toJavaObject() {
		return value;
	}
}
