package com.dsg.nexusmod.mermar.dominio.efeito.npc;

import com.dsg.nexusmod.mermar.dominio.Npc;

/** Capacidades de encontro por rastreio de um NPC na mesma zona do jogador. */
public interface EncontroRastreioNpc extends EstrategiaNpc {

	boolean podeRastrear(ContextoNpc contexto, Npc npc, String jogadorId);

	boolean coresFalsasAplicavel(ContextoNpc contexto, Npc npc, String jogadorId);

	boolean exigeDoisSucessos(ContextoNpc contexto, Npc npc, String jogadorId);

	boolean permiteRerrolagemBasseTerre(ContextoNpc contexto, Npc npc, String jogadorId);

	boolean consumirNobresEspanhois(ContextoNpc contexto, Npc npc, String jogadorId);
}
