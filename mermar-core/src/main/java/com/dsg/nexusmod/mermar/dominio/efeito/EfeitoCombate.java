package com.dsg.nexusmod.mermar.dominio.efeito;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;

/** Capacidade de uma estratégia de glória participar da rerrolagem em combate. */
public interface EfeitoCombate {

	boolean podeRerrolarEm(ContextoUso contexto);

	default boolean exigeAcaoAtirar() {
		return false;
	}

	default boolean repeteTodoOTeste() {
		return false;
	}
}
