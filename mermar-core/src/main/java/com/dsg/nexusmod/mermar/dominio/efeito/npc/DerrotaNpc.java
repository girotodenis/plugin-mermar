package com.dsg.nexusmod.mermar.dominio.efeito.npc;

import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.Saque;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;

/** Capacidades de desfecho por derrotar um NPC: prêmio, recompensa e saque. */
public interface DerrotaNpc extends EstrategiaNpc {

	void aoDerrotar(ContextoNpc contexto, String vencedorId, Npc npc);

	Saque.Oportunidade criarOportunidadeSaque(ContextoNpc contexto, String vencedorId, Npc npc);

	int premioDerrota(TipoNavio embarcacao);
}
