package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/**
 * Capacidade de habilidade de capitão alterar o limite de cartas de glória na
 * mão.
 */
public interface LimiteMaoGloriaHabilidade extends EstrategiaHabilidadeCapitao {

	/**
	 * Calcula o limite de cartas de glória na mão.
	 *
	 * @param habilidade habilidade com o parâmetro {@code limiteMao}
	 * @param limitePadrao limite geral vigente (ex.: {@code Saque.LIMITE_MAO_GLORIA})
	 * @return novo limite; {@code Integer.MAX_VALUE} representa "sem limite"
	 */
	int limiteMao(HabilidadeCapitao habilidade, int limitePadrao);
}
