package com.dsg.nexusmod.mermar.dominio.json;

import java.math.BigDecimal;

/**
 * Valor JSON numérico imutável baseado em {@link BigDecimal}, preservando
 * precisão e escala do número representado; nulo é proibido.
 */
public record NumeroJson(BigDecimal value) implements ValorJson {

	public NumeroJson {
		if (value == null) {
			throw new IllegalArgumentException("value não pode ser nulo");
		}
	}

	/** Devolve o valor numérico como {@link BigDecimal}. */
	@Override
	public Object toJavaObject() {
		return value;
	}
}
