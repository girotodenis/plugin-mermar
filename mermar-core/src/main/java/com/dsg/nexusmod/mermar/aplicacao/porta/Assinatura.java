package com.dsg.nexusmod.mermar.aplicacao.porta;

/** Identificador de assinatura de atualizações; cancelar é idempotente. */
public interface Assinatura {

	void cancelar();

	boolean ativa();
}
