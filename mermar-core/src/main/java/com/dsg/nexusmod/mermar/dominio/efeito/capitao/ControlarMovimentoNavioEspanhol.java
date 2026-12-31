package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.CategoriaNpc;
import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Npc;

/**
 * Habilidade do capitão Gaspar de Rivera
 * ({@code CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL}): permite escolher a direção ou
 * cancelar o movimento de um navio espanhol.
 *
 * <p>Pré-condições: o alvo deve ser NPC da categoria {@code NAVAL} da nação
 * {@code ESPANHA}; o parâmetro {@code navio}, quando presente, deve ser
 * {@code ESPANHOL}; e o dono da habilidade não pode ter recompensa espanhola
 * positiva ({@code recompensaDe(..., ESPANHA) <= 0}). Aplica-se a qualquer
 * ativação/movimento de NPC espanhol pelo agregado. Estratégia sem estado.</p>
 */
public enum ControlarMovimentoNavioEspanhol implements ControlarNavioEspanholHabilidade {
	INSTANCIA;

	/**
	 * Indica se o jogador pode controlar o movimento do NPC informado.
	 *
	 * @param contexto operações de habilidade no agregado
	 * @param jogadorId jogador com a habilidade
	 * @param habilidade habilidade com o parâmetro opcional {@code navio}
	 * @param npc NPC candidato ao controle
	 * @return {@code true} quando todas as pré-condições de categoria, nação,
	 *         parâmetro e recompensa são atendidas
	 */
	@Override
	public boolean podeControlar(ContextoHabilidadeCapitao contexto, String jogadorId,
			HabilidadeCapitao habilidade, Npc npc) {
		if (npc == null || npc.categoria() != CategoriaNpc.NAVAL || npc.nacao() != Nacao.ESPANHA) {
			return false;
		}
		String navio = habilidade.parametro("navio");
		if (navio != null && !navio.isBlank() && !"ESPANHOL".equalsIgnoreCase(navio.trim())) {
			return false;
		}
		return contexto.recompensaDe(jogadorId, Nacao.ESPANHA) <= 0;
	}
}
