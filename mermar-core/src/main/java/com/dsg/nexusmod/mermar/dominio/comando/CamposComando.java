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

	/**
	 * Lê um campo de identificador textual, ignorando ausência e texto em branco.
	 *
	 * @param documento documento JSON do comando
	 * @param campo nome do campo
	 * @return texto não vazio do campo, ou vazio
	 */
	static Optional<String> id(ObjetoJson documento, String campo) {
		return documento.getString(campo).filter(valor -> !valor.isBlank());
	}

	/**
	 * Converte um número opcional para {@link Ouro}, rejeitando (como vazio)
	 * valores negativos, fracionários ou fora do intervalo de {@code int}.
	 *
	 * @param valor número lido do documento, opcional
	 * @return valor de ouro válido, ou vazio
	 */
	static Optional<Ouro> ouro(Optional<BigDecimal> valor) {
		if (valor.isEmpty()) {
			return Optional.empty();
		}
		BigDecimal numero = valor.get();
		if (numero.signum() < 0) {
			return Optional.empty();
		}
		try {
			// intValueExact rejeita frações e estouro de int; o agregado valida saldo.
			return Optional.of(Ouro.de(numero.intValueExact()));
		} catch (ArithmeticException erro) {
			return Optional.empty();
		}
	}
}
