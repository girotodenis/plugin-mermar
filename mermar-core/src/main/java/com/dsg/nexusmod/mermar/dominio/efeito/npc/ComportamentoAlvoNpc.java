package com.dsg.nexusmod.mermar.dominio.efeito.npc;

import com.dsg.nexusmod.mermar.dominio.Npc;

/**
 * Capacidades de seleção, prioridade e rastreio de alvo de um NPC.
 *
 * <p>Usadas na ativação do NPC, na lista de hostis na zona e no rastreio de
 * NPCs pelo jogador.</p>
 */
public interface ComportamentoAlvoNpc extends EstrategiaNpc {

	/**
	 * Indica se o NPC considera o jogador um alvo elegível (hostil/perseguível)
	 * nas regras de ativação e rastreio.
	 *
	 * @param contexto operações de NPC no agregado
	 * @param npc NPC avaliado
	 * @param jogadorId jogador candidato
	 * @return {@code true} quando o jogador pode ser alvo do NPC
	 */
	boolean elegivel(ContextoNpc contexto, Npc npc, String jogadorId);

	/**
	 * Vetor de critérios de prioridade do jogador como alvo do NPC. O agregado
	 * compara os vetores lexicograficamente em ordem decrescente e resolve
	 * empates por aleatoriedade.
	 *
	 * @param contexto operações de NPC no agregado
	 * @param npc NPC que escolhe o alvo
	 * @param jogadorId jogador candidato
	 * @return vetor de critérios (não nulo)
	 */
	int[] prioridade(ContextoNpc contexto, Npc npc, String jogadorId);

	/**
	 * Valor usado pelo NPC no teste de Rastrear para encontrar o jogador.
	 *
	 * @param contexto operações de NPC no agregado
	 * @param npc NPC que rastreia
	 * @param jogadorAlvo jogador rastreado
	 * @return valor de rastreio do NPC
	 */
	int valorRastreio(ContextoNpc contexto, Npc npc, String jogadorAlvo);
}
