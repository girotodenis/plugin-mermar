package com.dsg.nexusmod.mermar.dominio.json;

public record NuloJson() implements ValorJson {

	public static final NuloJson INSTANCE = new NuloJson();

	@Override
	public Object toJavaObject() {
		return null;
	}
}
