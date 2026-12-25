package com.dsg.nexusmod.mermar.apresentacao;

import java.math.BigDecimal;

public record NumeroApresentacao(BigDecimal value) implements ValorApresentacao {

	public NumeroApresentacao {
		if (value == null) {
			throw new IllegalArgumentException("valor numérico é obrigatório");
		}
	}

	@Override
	public Object toJavaObject() {
		return value;
	}
}
