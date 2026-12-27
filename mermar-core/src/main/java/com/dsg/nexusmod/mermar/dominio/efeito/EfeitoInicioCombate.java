package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;

/**
 * Capacidade opcional exposta por estratégias de GLORIA que atuam no início do
 * combate (antes da primeira rodada naval ou antes do combate de tripulação).
 *
 * <p>A máquina de combate consulta o registro de GLORIA por esta interface
 * para decidir quais cartas em mão podem ser oferecidas no momento informado.
 * A capacidade é sem estado: o estado da proteção/efeito ativo fica no estado
 * do combate e é limpo ao finalizá-lo.</p>
 */
public interface EfeitoInicioCombate {

	/** Momento do combate em que a capacidade é oferecida. */
	enum Momento {
		/** Antes da declaração da primeira rodada do combate naval. */
		ANTES_PRIMEIRA_RODADA_NAVAL,
		/** Antes do combate de tripulação/abordagem no mar. */
		ANTES_COMBATE_TRIPULACAO
	}

	/** Tipo de proteção que a capacidade pode conceder na primeira rodada. */
	enum Protecao {
		/** Bloqueia armas de longo alcance disparadas contra o portador. */
		ARMAS_LONGO_ALCANCE,
		/** Bloqueia uma ação de combate declarada pelo oponente. */
		ACAO_COMBATE,
		/** Permite ignorar um ícone livre no ataque mercante. */
		ICONE_LIVRE
	}

	/**
	 * Indica se a capacidade pode ser oferecida no momento e contexto informados.
	 *
	 * @param momento  momento do combate
	 * @param contexto contexto de uso da carta
	 * @return {@code true} quando a carta pode ser usada nesse início de combate
	 */
	boolean atuaEm(Momento momento, ContextoUso contexto);

	/**
	 * Proteções declaradas por esta capacidade no início do combate.
	 *
	 * @return conjunto de proteções concedidas (vazio por padrão)
	 */
	default Set<Protecao> protecoes() {
		return Set.of();
	}

	/**
	 * Indica se a proteção concedida por esta capacidade bloqueia armas de longo
	 * alcance contra o portador enquanto ativa.
	 *
	 * @return {@code true} quando a proteção lista {@link Protecao#ARMAS_LONGO_ALCANCE}
	 */
	default boolean bloqueiaArmasLongoAlcance() {
		return false;
	}

	/**
	 * Indica se a capacidade atua sobre impactos do local informado no início do
	 * combate (ex.: impacto em tripulação na abordagem).
	 *
	 * @param local local de impacto pretendido
	 * @return {@code true} quando a capacidade gera ou protege esse local
	 */
	default boolean atuaSobreLocal(LocalImpacto local) {
		return false;
	}
}
