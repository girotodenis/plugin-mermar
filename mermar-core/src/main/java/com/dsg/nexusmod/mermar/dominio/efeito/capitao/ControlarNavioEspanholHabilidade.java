package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.Npc;

/** Capacidade de habilidade de capitão controlar o movimento de navio espanhol. */
public interface ControlarNavioEspanholHabilidade extends EstrategiaHabilidadeCapitao {

	boolean podeControlar(ContextoHabilidadeCapitao contexto, String jogadorId, HabilidadeCapitao habilidade,
			Npc npc);
}
