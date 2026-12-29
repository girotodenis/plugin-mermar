package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.Npc;

/**
 * Capacidade de habilidade de capitão controlar o movimento de um navio
 * espanhol.
 */
public interface ControlarNavioEspanholHabilidade extends EstrategiaHabilidadeCapitao {

	/**
	 * Indica se o capitão pode controlar o movimento do NPC informado.
	 *
	 * @param contexto operações de habilidade no agregado
	 * @param jogadorId jogador com a habilidade
	 * @param habilidade habilidade com o parâmetro opcional {@code navio}
	 * @param npc NPC que se moverá
	 * @return {@code true} quando o NPC é naval espanhol, o parâmetro
	 *         {@code navio} aceita {@code ESPANHOL} (ou ausente) e o jogador
	 *         não possui recompensa espanhola
	 */
	boolean podeControlar(ContextoHabilidadeCapitao contexto, String jogadorId, HabilidadeCapitao habilidade,
			Npc npc);
}
