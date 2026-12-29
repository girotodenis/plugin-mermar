package com.dsg.nexusmod.mermar.dominio.efeito.modificacao;

import java.util.Map;

import com.dsg.nexusmod.mermar.dominio.Navio;

final class RegrasModificacao {

	private RegrasModificacao() {
	}

	static int incrementar(int valor) {
		return Math.min(Navio.VALOR_MAXIMO, valor + 1);
	}

	static int parametroInteiro(Map<String, String> parametros, String chave, int padrao) {
		if (parametros == null || chave == null) {
			return padrao;
		}
		String valor = parametros.get(chave);
		if (valor == null || valor.isBlank()) {
			return padrao;
		}
		try {
			return Integer.parseInt(valor.trim());
		} catch (NumberFormatException e) {
			return padrao;
		}
	}
}
