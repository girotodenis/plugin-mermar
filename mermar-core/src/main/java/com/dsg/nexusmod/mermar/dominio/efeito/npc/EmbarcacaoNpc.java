package com.dsg.nexusmod.mermar.dominio.efeito.npc;

import com.dsg.nexusmod.mermar.dominio.EntradaNpc;
import com.dsg.nexusmod.mermar.dominio.Npc;

/**
 * Capacidade de NPC ter a embarcação ajustada pela entrada e pela guerra.
 *
 * <p>Na entrada de um NPC naval, a nação em guerra entra como Man-o-War e as
 * demais como fragata; a atualização também é aplicada aos NPCs ativos e às
 * pilhas quando a guerra começa ou termina.</p>
 */
public interface EmbarcacaoNpc extends EstrategiaNpc {

	/**
	 * Indica se a nação do NPC está em guerra no momento da entrada.
	 *
	 * @param contexto operações de NPC no agregado
	 * @param entrada dados da carta que insere o NPC
	 * @return {@code true} quando a nação da entrada está em guerra
	 */
	boolean emGuerraNaEntrada(ContextoNpc contexto, EntradaNpc entrada);

	/**
	 * Atualiza a embarcação do NPC conforme o estado atual de guerra da nação.
	 *
	 * @param contexto operações de NPC no agregado
	 * @param npc NPC a atualizar
	 */
	void atualizarEmbarcacao(ContextoNpc contexto, Npc npc);
}
