package com.dsg.nexusmod.mermar.apresentacao;

import java.math.BigDecimal;

/**
 * Número neutro de um modelo de apresentação, baseado em {@link BigDecimal}
 * para preservar precisão e escala do documento de origem.
 *
 * @param value valor numérico obrigatório
 */
public record NumeroApresentacao(BigDecimal value) implements ValorApresentacao {

	/**
	 * Garante que o número seja informado.
	 *
	 * @throws IllegalArgumentException se {@code value} for {@code null}
	 */
	public NumeroApresentacao {
		if (value == null) {
			throw new IllegalArgumentException("valor numérico é obrigatório");
		}
	}

	/**
	 * @return o valor numérico como {@link BigDecimal}
	 */
	@Override
	public Object toJavaObject() {
		return value;
	}
}
