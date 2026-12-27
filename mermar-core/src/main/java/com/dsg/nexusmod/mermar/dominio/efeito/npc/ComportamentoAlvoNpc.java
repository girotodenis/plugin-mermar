package com.dsg.nexusmod.mermar.dominio.efeito.npc;

import com.dsg.nexusmod.mermar.dominio.Npc;

/** Capacidades de seleção, prioridade e rastreio de alvo de um NPC. */
public interface ComportamentoAlvoNpc extends EstrategiaNpc {

	boolean elegivel(ContextoNpc contexto, Npc npc, String jogadorId);

	int[] prioridade(ContextoNpc contexto, Npc npc, String jogadorId);

	int valorRastreio(ContextoNpc contexto, Npc npc, String jogadorAlvo);
}
