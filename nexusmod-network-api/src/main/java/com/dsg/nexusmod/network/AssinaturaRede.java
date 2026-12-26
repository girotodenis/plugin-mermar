package com.dsg.nexusmod.network;

/** Assinatura cancelável de ouvinte de eventos de rede. Cancelar é idempotente. */
public interface AssinaturaRede extends AutoCloseable {

	void cancelar();

	boolean ativa();

	@Override
	default void close() {
		cancelar();
	}
}
