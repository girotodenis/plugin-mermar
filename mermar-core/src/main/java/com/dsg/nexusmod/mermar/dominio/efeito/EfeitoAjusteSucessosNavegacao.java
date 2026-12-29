package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;

/**
 * Capacidade opcional exposta por estratégias de GLORIA que ajustam os
 * sucessos de uma disputa de Navegação depois que alguém declarou fuga
 * (ex.: Rajada de vento).
 *
 * <p>Depois dos testes de Navegação (com rerrolagens de cartas, especialista
 * e ganchos) e antes da resolução da rodada, o orquestrador consulta o
 * registro de GLORIA por esta interface para descobrir se o dono da carta em
 * mão pode ajustar os sucessos da disputa. A capacidade é sem estado; a
 * aplicação do ajuste, o consumo da carta e o registro de resolução/evento
 * permanecem no orquestrador.</p>
 */
public interface EfeitoAjusteSucessosNavegacao {

	/** Tipo de ajuste de sucessos oferecido pela carta. */
	enum TipoAjuste {
		/** Adiciona 1 sucesso ao teste de Navegação do dono da carta. */
		ADICIONAR_SUCESSO_PROPRIO,
		/** Remove 1 sucesso do teste de Navegação do oponente. */
		REMOVER_SUCESSO_OPONENTE
	}

	/**
	 * Tipos de ajuste que a carta oferece.
	 *
	 * @return conjunto imutável de tipos de ajuste
	 */
	Set<TipoAjuste> tiposAjuste();

	/**
	 * Indica se a carta pode ajustar os sucessos da disputa no contexto
	 * informado.
	 *
	 * @param contexto contexto de uso da carta de glória
	 * @return {@code true} quando a carta é elegível nesse contexto
	 */
	boolean podeAjustarEm(ContextoUso contexto);
}
