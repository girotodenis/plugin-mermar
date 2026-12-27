package com.dsg.nexusmod.mermar.aplicacao.porta;

import java.util.Objects;

/**
 * Erro tipado de protocolo/regra entregue por uma porta de partida. Código
 * nulo/vazio vira {@code "ERRO"}; mensagem nula vira texto vazio.
 */
public record ErroJogo(String codigo, String mensagem) {

	public ErroJogo {
		codigo = codigo == null || codigo.isBlank() ? "ERRO" : codigo;
		mensagem = mensagem == null ? "" : mensagem;
	}

	/**
	 * Converte uma exceção em erro neutro: preserva código/mensagem de
	 * {@code RegraJogoException} e, para as demais, usa {@code "ERRO"} e a
	 * mensagem ou o nome simples da classe.
	 */
	public static ErroJogo de(Throwable erro) {
		Objects.requireNonNull(erro, "erro é obrigatório");
		if (erro instanceof com.dsg.nexusmod.mermar.dominio.RegraJogoException regra) {
			return new ErroJogo(regra.codigo(), regra.getMessage());
		}
		String mensagem = erro.getMessage();
		return new ErroJogo("ERRO", mensagem == null || mensagem.isBlank()
				? erro.getClass().getSimpleName() : mensagem);
	}
}
