package com.dsg.nexusmod.mermar.dominio;

/**
 * Modo de distribuição inicial de capitães escolhido pela configuração global
 * do anfitrião.
 */
public enum ModoCapitaes {
	/** Comportamento padrão: 1 capitão aleatório por jogador. */
	SORTEIO_DIRETO,
	/** Capitães divididos em lotes iguais; cada jogador escolhe do próprio lote. */
	LOTE_ESCOLHA;

	public static ModoCapitaes deConfiguracao(String valor) {
		return "true".equalsIgnoreCase(valor == null ? "" : valor.trim()) ? LOTE_ESCOLHA : SORTEIO_DIRETO;
	}
}
