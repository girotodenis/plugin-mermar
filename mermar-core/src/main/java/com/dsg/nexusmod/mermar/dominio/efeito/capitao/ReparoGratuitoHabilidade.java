package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/**
 * Capacidade de habilidade de capitão conceder pontos de reparo gratuitos em
 * uma ação de porto.
 */
public interface ReparoGratuitoHabilidade extends EstrategiaHabilidadeCapitao {

	/**
	 * Quantidade de pontos de reparo gratuitos aplicáveis a esta ação.
	 *
	 * @param contexto operações de habilidade no agregado
	 * @param habilidade habilidade com os parâmetros de nação e pontos
	 * @param portoId porto da ação de reparo
	 * @param pontos quantidade total de pontos a reparar
	 * @param gratuitosJaUtilizados gratuitos já consumidos na ação de porto
	 * @return pontos gratuitos aplicáveis (entre 0 e {@code pontos})
	 */
	int pontosGratuitos(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade, String portoId,
			int pontos, int gratuitosJaUtilizados);
}
