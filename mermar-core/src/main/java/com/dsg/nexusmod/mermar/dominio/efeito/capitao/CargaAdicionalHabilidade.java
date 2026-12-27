package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/**
 * Capacidade de habilidade de capitão ampliar a capacidade de carga do navio.
 *
 * <p>O agregado soma o valor retornado à capacidade base no cálculo de
 * {@code capacidadeDeCarga}; o parâmetro {@code cargaAdicional} do catálogo é
 * lido pela implementação com padrão seguro e nunca retorna valor negativo.</p>
 */
public interface CargaAdicionalHabilidade extends EstrategiaHabilidadeCapitao {

	/**
	 * Quantidade de cartas de carga adicionais concedidas pela habilidade.
	 *
	 * @param habilidade habilidade do capitão com o parâmetro {@code cargaAdicional}
	 * @return espaços adicionais de carga (0 ou mais)
	 */
	int cargaAdicional(HabilidadeCapitao habilidade);
}
