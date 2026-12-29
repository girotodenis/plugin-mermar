package com.dsg.nexusmod.mermar.dominio.efeito.npc;

import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.Saque;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;

/**
 * Capacidades de desfecho por derrotar um NPC: prêmio, recompensa e saque.
 *
 * <p>O agregado chama {@link #aoDerrotar} logo após a derrota (antes do
 * saque) e, quando a vitória foi por abordagem, monta a oportunidade com
 * {@link #criarOportunidadeSaque}. {@link #premioDerrota} é usado para o
 * prêmio em ouro de NPCs piratas.</p>
 */
public interface DerrotaNpc extends EstrategiaNpc {

	/**
	 * Aplica os efeitos imediatos da derrota do NPC (ex.: recompensa da nação
	 * naval ou prêmio de pirata).
	 *
	 * @param contexto operações de NPC no agregado
	 * @param vencedorId jogador vencedor
	 * @param npc NPC derrotado
	 */
	void aoDerrotar(ContextoNpc contexto, String vencedorId, Npc npc);

	/**
	 * Monta a oportunidade de saque após vitória por abordagem sobre o NPC.
	 *
	 * <p>Pode ter efeitos colaterais no baralho de carga (compra/descarte de
	 * cartas) conforme a categoria do NPC.</p>
	 *
	 * @param contexto operações de NPC no agregado
	 * @param vencedorId jogador vencedor
	 * @param npc NPC derrotado
	 * @return oportunidade de saque ou {@code null} quando não há saque
	 */
	Saque.Oportunidade criarOportunidadeSaque(ContextoNpc contexto, String vencedorId, Npc npc);

	/**
	 * Prêmio em ouros por derrotar um NPC pirata com a embarcação informada.
	 *
	 * @param embarcacao tipo de embarcação do NPC derrotado
	 * @return valor do prêmio (0 quando não aplicável)
	 */
	int premioDerrota(TipoNavio embarcacao);
}
