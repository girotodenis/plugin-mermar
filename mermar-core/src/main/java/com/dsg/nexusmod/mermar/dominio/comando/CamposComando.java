package com.dsg.nexusmod.mermar.dominio.comando;

import java.math.BigDecimal;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.valor.Ouro;

/**
 * Leitura tolerante de campos de comando para VOs. Ausência, texto em branco
 * ou número que não represente um valor válido produzem {@link Optional#empty()}
 * sem lançar exceção; a validação autoritativa continua no agregado.
 */
final class CamposComando {

	private CamposComando() {
	}

	static Optional<String> id(ObjetoJson documento, String campo) {
		return documento.getString(campo).filter(valor -> !valor.isBlank());
	}

	static Optional<Ouro> ouro(Optional<BigDecimal> valor) {
		if (valor.isEmpty()) {
			return Optional.empty();
		}
		BigDecimal numero = valor.get();
		if (numero.signum() < 0) {
			return Optional.empty();
		}
		try {
			return Optional.of(Ouro.de(numero.intValueExact()));
		} catch (ArithmeticException erro) {
			return Optional.empty();
		}
	}
}
