package com.dsg.nexusmod.mermar.apresentacao;

/**
 * Texto neutro de um modelo de apresentação.
 *
 * @param value conteúdo textual; {@code null} é normalizado para string vazia
 */
public record TextoApresentacao(String value) implements ValorApresentacao {

	public TextoApresentacao {
		value = value == null ? "" : value;
	}

	/**
	 * @return o conteúdo textual, nunca {@code null}
	 */
	@Override
	public Object toJavaObject() {
		return value;
	}
}
