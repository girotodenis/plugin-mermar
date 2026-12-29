package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/**
 * Capacidade de habilidade de capitão atuar no combate naval com limite de
 * usos por batalha.
 *
 * <p>O agregado usa este limite ao abrir as decisões de combate e controla o
 * consumo por batalha; a estratégia apenas lê o parâmetro {@code usos}.</p>
 */
public interface EfeitoCombateHabilidade extends EstrategiaHabilidadeCapitao {

	/**
	 * Quantidade máxima de usos da habilidade por batalha.
	 *
	 * @param habilidade habilidade com o parâmetro {@code usos}
	 * @return número de usos, no mínimo 1
	 */
	int usosPorBatalha(HabilidadeCapitao habilidade);
}
