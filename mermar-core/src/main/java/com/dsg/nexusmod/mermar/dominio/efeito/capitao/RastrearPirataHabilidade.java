package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/**
 * Capacidade de habilidade de capitão repetir os dados bem-sucedidos ao
 * rastrear um alvo pirata.
 */
public interface RastrearPirataHabilidade extends EstrategiaHabilidadeCapitao {

	/**
	 * Indica se a repetição de sucessos se aplica ao rastreio informado.
	 *
	 * @param contexto operações de habilidade no agregado
	 * @param habilidade habilidade com o parâmetro opcional {@code pericia}
	 * @param alvoId id do alvo rastreado
	 * @param sucessos quantidade de sucessos obtidos no teste
	 * @return {@code true} quando o alvo é pirata, há ao menos um sucesso e o
	 *         parâmetro {@code pericia} aceita {@code RASTREAR} (ou ausente)
	 */
	boolean aplica(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade, String alvoId, int sucessos);
}
