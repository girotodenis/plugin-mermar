package com.dsg.nexusmod.mermar.dominio.json;

import java.math.BigDecimal;

public record NumeroJson(BigDecimal value) implements ValorJson {

	public NumeroJson {
		if (value == null) {
			throw new IllegalArgumentException("value não pode ser nulo");
		}
	}

	@Override
	public Object toJavaObject() {
		return value;
	}
}
