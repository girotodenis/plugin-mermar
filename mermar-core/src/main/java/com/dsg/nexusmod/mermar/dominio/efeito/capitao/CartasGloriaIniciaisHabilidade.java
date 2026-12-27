package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/**
 * Capacidade de habilidade de capitão definir a quantidade de cartas de glória
 * iniciais na preparação.
 */
public interface CartasGloriaIniciaisHabilidade extends EstrategiaHabilidadeCapitao {

	/**
	 * Quantidade de cartas de glória distribuídas inicialmente ao capitão.
	 *
	 * @param habilidade habilidade com o parâmetro {@code cartasGloriaIniciais}
	 * @return quantidade inicial (mínimo 1 pela implementação)
	 */
	int cartasGloriaIniciais(HabilidadeCapitao habilidade);
}
