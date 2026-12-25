package com.dsg.nexusmod.mermar.aplicacao.rota;

import java.util.Optional;

/** Resultado tipado de um comando de movimento da rota. */
public record ResultadoRota(long sequencia, boolean aplicado, boolean duplicado, String acao,
		String zonaDestino, Optional<Boolean> sucesso, boolean movimentoInterrompido) {

	public ResultadoRota {
		acao = acao == null ? "" : acao;
		zonaDestino = zonaDestino == null ? "" : zonaDestino;
		sucesso = sucesso == null ? Optional.empty() : sucesso;
	}
}
