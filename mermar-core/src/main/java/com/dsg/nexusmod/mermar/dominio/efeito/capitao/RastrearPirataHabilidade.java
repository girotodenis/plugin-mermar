package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/**
 * Capacidade de habilidade de capitão obrigar um NPC pirata a repetir os dados
 * bem-sucedidos do próprio teste de Rastrear.
 */
public interface RastrearPirataHabilidade extends EstrategiaHabilidadeCapitao {

	/**
	 * Indica se a repetição de sucessos se aplica ao teste de Rastrear do NPC
	 * pirata informado.
	 *
	 * @param contexto operações de habilidade no agregado
	 * @param habilidade habilidade com o parâmetro opcional {@code pericia}
	 * @param alvoId id do NPC pirata que realizou o teste de Rastrear
	 * @param sucessos quantidade de sucessos obtidos no teste do pirata
	 * @return {@code true} quando o NPC é pirata, há ao menos um sucesso e o
	 *         parâmetro {@code pericia} aceita {@code RASTREAR} (ou ausente)
	 */
	boolean aplica(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade, String alvoId, int sucessos);
}
