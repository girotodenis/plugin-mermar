package com.dsg.nexusmod.mermar.dominio.efeito.npc;

/** Capacidade de NPC bloquear a origem de um novo capitão. */
public interface PresencaNpc extends EstrategiaNpc {

	boolean bloqueiaOrigemCapitao(ContextoNpc contexto, String zonaId);
}
