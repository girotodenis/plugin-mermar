package com.dsg.nexusmod.mermar.dominio.json;

public record BooleanoJson(boolean value) implements ValorJson {

	@Override
	public Object toJavaObject() {
		return value;
	}
}
