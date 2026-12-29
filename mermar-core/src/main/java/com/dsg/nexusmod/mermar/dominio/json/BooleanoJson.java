package com.dsg.nexusmod.mermar.dominio.json;

/** Valor JSON booleano imutável. */
public record BooleanoJson(boolean value) implements ValorJson {

	/** Devolve o valor booleano em caixa. */
	@Override
	public Object toJavaObject() {
		return value;
	}
}
