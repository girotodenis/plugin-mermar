package com.dsg.nexusmod.mermar.aplicacao.porta;

/** Identificador de assinatura de atualizações; cancelar é idempotente. */
public interface Assinatura {

	/** Cancela a assinatura, descartando eventos pendentes; idempotente. */
	void cancelar();

	/** Indica se a assinatura ainda recebe eventos. */
	boolean ativa();
}
