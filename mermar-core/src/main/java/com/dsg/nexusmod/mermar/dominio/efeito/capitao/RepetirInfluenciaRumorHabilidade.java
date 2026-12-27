package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/**
 * Capacidade de habilidade de capitão repetir dados de Influência na obtenção
 * de rumores.
 */
public interface RepetirInfluenciaRumorHabilidade extends EstrategiaHabilidadeCapitao {

	/**
	 * Indica se a repetição se aplica à perícia configurada na habilidade.
	 *
	 * @param habilidade habilidade com o parâmetro opcional {@code pericia}
	 * @return {@code true} quando o parâmetro está ausente, em branco ou é
	 *         {@code INFLUENCIA}
	 */
	boolean aplica(HabilidadeCapitao habilidade);
}
