package com.dsg.nexusmod.mermar.apresentacao;

public record AusenteApresentacao() implements ValorApresentacao {

	public static final AusenteApresentacao INSTANCE = new AusenteApresentacao();

	@Override
	public Object toJavaObject() {
		return null;
	}
}
