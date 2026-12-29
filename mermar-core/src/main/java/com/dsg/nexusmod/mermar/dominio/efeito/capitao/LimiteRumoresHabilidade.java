package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/**
 * Capacidade de habilidade de capitão alterar o limite de rumores secretos
 * mantidos pelo jogador.
 */
public interface LimiteRumoresHabilidade extends EstrategiaHabilidadeCapitao {

	/**
	 * Novo limite de rumores secretos.
	 *
	 * @param habilidade habilidade com o parâmetro {@code limiteRumores}
	 * @return limite no mínimo 1
	 */
	int limiteRumores(HabilidadeCapitao habilidade);
}
