package com.dsg.nexusmod.mermar.dominio.efeito.npc;

import com.dsg.nexusmod.mermar.dominio.EntradaNpc;
import com.dsg.nexusmod.mermar.dominio.Npc;

/** Capacidade de NPC ter a embarcação ajustada pela entrada e pela guerra. */
public interface EmbarcacaoNpc extends EstrategiaNpc {

	boolean emGuerraNaEntrada(ContextoNpc contexto, EntradaNpc entrada);

	void atualizarEmbarcacao(ContextoNpc contexto, Npc npc);
}
