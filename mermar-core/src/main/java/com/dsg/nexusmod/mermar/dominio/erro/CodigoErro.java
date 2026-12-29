package com.dsg.nexusmod.mermar.dominio.erro;

import com.dsg.nexusmod.mermar.dominio.RegraJogoException;

/**
 * Códigos de erro de domínio já migrados para {@link ErroDominio}. Cada
 * constante reutiliza o valor textual da constante homônima de
 * {@link RegraJogoException}, portanto o código entregue aos consumidores não
 * muda. Apenas os códigos efetivamente migrados entram aqui; os demais seguem
 * usando as constantes de {@link RegraJogoException}.
 */
public enum CodigoErro {

	PARTIDA_JA_INICIADA(RegraJogoException.PARTIDA_JA_INICIADA),
	SALA_CHEIA(RegraJogoException.SALA_CHEIA),
	NAO_ANFITRIAO(RegraJogoException.NAO_ANFITRIAO),
	INICIO_INVALIDO(RegraJogoException.INICIO_INVALIDO),
	JOGADOR_DESCONHECIDO(RegraJogoException.JOGADOR_DESCONHECIDO),
	IDENTIDADE_INVALIDA(RegraJogoException.IDENTIDADE_INVALIDA),
	NOME_INVALIDO(RegraJogoException.NOME_INVALIDO),
	JOGADOR_DUPLICADO(RegraJogoException.JOGADOR_DUPLICADO),
	FORA_DE_ORDEM(RegraJogoException.FORA_DE_ORDEM),
	COMANDO_INVALIDO(RegraJogoException.COMANDO_INVALIDO),
	PARTIDA_ENCERRADA(RegraJogoException.PARTIDA_ENCERRADA),
	OURO_INSUFICIENTE(RegraJogoException.OURO_INSUFICIENTE),
	CARTA_NAO_POSSIDA(RegraJogoException.CARTA_NAO_POSSIDA);

	private final String codigo;

	CodigoErro(String codigo) {
		this.codigo = codigo;
	}

	/**
	 * Código textual estável entregue aos consumidores; reutiliza o valor da
	 * constante homônima de {@link RegraJogoException}.
	 *
	 * @return código textual do erro de domínio
	 */
	public String codigo() {
		return codigo;
	}
}
