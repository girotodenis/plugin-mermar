package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;

/**
 * Capacidade opcional exposta por estratégias de GLORIA que reagem à aplicação
 * de um impacto no combate naval ou no ataque mercante (ex.: Tiro frouxo,
 * Recarga rápida, Capitão atirador).
 *
 * <p>O fluxo de impacto consulta o registro de GLORIA por esta interface para
 * descobrir quais cartas em mão podem reagir ao impacto pendente e o tipo de
 * reação oferecida. A execução da reação permanece no orquestrador.</p>
 */
public interface EfeitoReacaoImpacto {

	/** Tipo de reação a um impacto pendente. */
	enum Tipo {
		/** Cancela o impacto sem aplicar dano ao portador. */
		CANCELAR,
		/** Cancela o impacto e o reflete ao atacante. */
		REFLETIR,
		/** Repete a localização do impacto (alcance/canhão). */
		REPETIR_LOCALIZACAO,
		/** Gera impactos adicionais a partir do impacto sofrido. */
		GERAR_IMPACTOS
	}

	/**
	 * Tipos de reação que a carta oferece.
	 *
	 * @return conjunto imutável de tipos de reação
	 */
	Set<Tipo> tiposReacao();

	/**
	 * Indica se a carta pode reagir a um impacto no local e contexto informados.
	 *
	 * @param local    local do impacto pendente
	 * @param contexto contexto de uso da carta
	 * @return {@code true} quando a carta é elegível para esse impacto
	 */
	boolean podeReagirEm(LocalImpacto local, ContextoUso contexto);
}
