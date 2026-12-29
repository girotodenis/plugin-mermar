package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.TipoModificacao;

/**
 * Capacidade opcional exposta por estratégias de GLORIA que reagem à aplicação
 * de um impacto no combate naval ou no ataque mercante (ex.: Tiro frouxo,
 * Capitão atirador). Impactos adicionais gerados pelo atacante após causar
 * impactos de canhão (ex.: Recarga rápida) usam {@link EfeitoRecargaRapida}.
 *
 * <p>O fluxo de impacto do combate naval consulta o registro de GLORIA por esta
 * interface, quando o impacto de um jogador está prestes a ser aplicado, para
 * descobrir quais cartas em mão podem reagir ao local que está sendo resolvido e
 * o tipo de reação oferecida. A execução (cancelar/refletir o impacto, consumir
 * a carta, registrar resolução/evento) permanece no orquestrador.</p>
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

	/**
	 * Modificações do atacante que impedem esta reação (ex.: Canhões giratórios
	 * impedem Tiro frouxo). O orquestrador consulta as modificações do atacante
	 * antes de oferecer a reação; vazio por padrão.
	 *
	 * @return conjunto imutável de modificações que bloqueiam a reação
	 */
	default Set<TipoModificacao> modificacoesAtacanteImpeditivas() {
		return Set.of();
	}

	/**
	 * Indica se a carta pode reagir a impactos gerados por Puas, que não são
	 * dano de canhão. Falso por padrão; o orquestrador só abre a janela reativa
	 * para impacto de Puas quando alguma capacidade do alvo aceita Puas.
	 *
	 * @return {@code true} quando a carta aceita reagir a impacto de Puas
	 */
	default boolean reageAPuas() {
		return false;
	}
}
