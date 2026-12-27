package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/**
 * Capacidade de habilidade de capitão permitir enterrar e recuperar ouro
 * enterrado em portos adicionais além do porto de origem.
 */
public interface PortosOuroEnterradoHabilidade extends EstrategiaHabilidadeCapitao {

	/**
	 * Portos extras habilitados para ouro enterrado.
	 *
	 * @param contexto operações de habilidade no agregado
	 * @param habilidade habilidade com o parâmetro {@code portos}
	 * @return conjunto de ids de porto resolvidos; vazio quando o parâmetro
	 *         está ausente ou nenhum nome é reconhecido
	 */
	Set<String> portosAdicionais(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade);
}
