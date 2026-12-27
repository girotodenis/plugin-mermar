package com.dsg.nexusmod.mermar.aplicacao.porta;

/**
 * Capacidade de ciclo de vida da porta de partida. Fechar é idempotente e
 * impede novas assinaturas e execuções.
 */
public interface PortaCicloVidaPartida extends AutoCloseable {

	/** Indica se a porta já foi fechada. */
	boolean fechada();

	/** Encerra a porta e libera assinaturas; idempotente. */
	@Override
	void close();

	/** Alias em português de {@link #close()}. */
	default void fechar() {
		close();
	}
}
