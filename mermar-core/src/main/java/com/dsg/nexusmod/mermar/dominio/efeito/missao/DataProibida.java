package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

/**
 * Missão "Data proibida" ({@code DATA_PROIBIDA}): conclusão em ataque
 * mercante (P05).
 *
 * <p>Estratégia sem estado. Enquanto a missão está ativa, suspende a
 * recompensa da ação de ataque mercante e a glória de saque por limiar
 * ({@code >= 12} ouros) nesse ataque; o sucesso no ataque conclui a missão
 * pagando os 5 ouros do catálogo, e a falha não conclui. A reivindicação em
 * P05 testa Influência.</p>
 */
public enum DataProibida implements EfeitoMissao {
	INSTANCIA;

	/**
	 * Suspende a recompensa da ação de ataque mercante enquanto a missão está
	 * ativa.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador dono da missão
	 * @param missao missão ativa
	 * @return sempre {@code true}
	 */
	@Override
	public boolean suspendeRecompensaAcaoAtaqueMercante(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao) {
		return true;
	}

	/**
	 * Suspende a concessão de glória de saque no ataque mercante enquanto a
	 * missão está ativa.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador dono da missão
	 * @param missao missão ativa
	 * @return sempre {@code true}
	 */
	@Override
	public boolean suspendeGloriaSaqueAtaqueMercante(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao) {
		return true;
	}
}
