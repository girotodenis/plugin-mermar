package com.dsg.nexusmod.mermar.dominio.json;

/**
 * Valor JSON nulo explícito; usado quando uma chave existe no documento ou
 * posição na lista com valor ausente. Prefira o singleton {@link #INSTANCE}.
 */
public record NuloJson() implements ValorJson {

	public static final NuloJson INSTANCE = new NuloJson();

	/** Representa o nulo como {@code null} Java. */
	@Override
	public Object toJavaObject() {
		return null;
	}
}
