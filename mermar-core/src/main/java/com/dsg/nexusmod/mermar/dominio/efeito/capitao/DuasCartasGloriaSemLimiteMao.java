package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/**
 * Habilidade da capitã Dominique de Richery
 * ({@code DUAS_CARTAS_GLORIA_SEM_LIMITE_MAO}): começa com duas cartas de
 * glória ({@code cartasGloriaIniciais}, padrão 2, mínimo 1) e não está sujeita
 * ao limite normal de cartas de glória na mão.
 *
 * <p>Regras do limite: {@code limiteMao} ausente ou {@code sem-limite} (ou
 * valor não numérico) devolve {@code Integer.MAX_VALUE}; um número devolve o
 * maior entre o limite padrão e o valor configurado. Estratégia sem estado.</p>
 */
public enum DuasCartasGloriaSemLimiteMao
		implements LimiteMaoGloriaHabilidade, CartasGloriaIniciaisHabilidade {
	INSTANCIA;

	/**
	 * Interpreta o parâmetro {@code limiteMao}: ausente/{@code sem-limite} ou
	 * inválido significa sem limite ({@code Integer.MAX_VALUE}); numérico
	 * nunca reduz o limite padrão.
	 *
	 * @param habilidade habilidade com o parâmetro {@code limiteMao}
	 * @param limitePadrao limite geral vigente
	 * @return limite efetivo de cartas de glória na mão
	 */
	@Override
	public int limiteMao(HabilidadeCapitao habilidade, int limitePadrao) {
		String limite = habilidade.parametro("limiteMao");
		if (limite == null || limite.equalsIgnoreCase("sem-limite")) {
			return Integer.MAX_VALUE;
		}
		try {
			return Math.max(limitePadrao, Integer.parseInt(limite.trim()));
		} catch (NumberFormatException e) {
			return Integer.MAX_VALUE;
		}
	}

	/**
	 * Quantidade inicial de cartas de glória: {@code cartasGloriaIniciais}
	 * (padrão 2), no mínimo 1.
	 *
	 * @param habilidade habilidade com o parâmetro {@code cartasGloriaIniciais}
	 * @return quantidade inicial de cartas
	 */
	@Override
	public int cartasGloriaIniciais(HabilidadeCapitao habilidade) {
		return Math.max(1, habilidade.parametroInteiro("cartasGloriaIniciais", 2));
	}
}
