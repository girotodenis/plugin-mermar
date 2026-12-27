package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/**
 * Capacidade de habilidade de capitão alterar o custo de compra de uma
 * modificação de embarcação.
 */
public interface CustoModificacaoHabilidade extends EstrategiaHabilidadeCapitao {

	/**
	 * Custo substituto da modificação no estaleiro.
	 *
	 * @param habilidade habilidade com o parâmetro {@code custo}
	 * @return custo final não negativo
	 */
	int custoModificacao(HabilidadeCapitao habilidade);
}
