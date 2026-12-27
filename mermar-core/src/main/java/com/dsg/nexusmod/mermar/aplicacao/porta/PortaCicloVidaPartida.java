package com.dsg.nexusmod.mermar.aplicacao.porta;

/**
 * Capacidade de ciclo de vida da porta de partida. Fechar é idempotente e
 * impede novas assinaturas e execuções.
 */
public interface PortaCicloVidaPartida extends AutoCloseable {

	boolean fechada();

	@Override
	void close();

	default void fechar() {
		close();
	}
}
