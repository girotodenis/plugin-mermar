package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/**
 * Capacidade de habilidade de capitão acrescentar uma carta de carga à oferta
 * de compra em porto elegível.
 *
 * <p>O agregado amplia em uma carta a oferta de compra do porto (do baralho de
 * carga, com compra pelas regras e preços normais).</p>
 */
public interface CompraCargaExtraPortoHabilidade extends EstrategiaHabilidadeCapitao {

	/**
	 * Indica se o porto informado é elegível para a compra da carga extra.
	 *
	 * @param contexto operações de habilidade no agregado
	 * @param habilidade habilidade com o parâmetro opcional {@code nacao}
	 * @param portoId porto da ação; nulo ou em branco é aceito pela
	 *        implementação como ausência de restrição
	 * @return {@code true} quando o porto existe e pertence à nação esperada
	 */
	boolean portoElegivel(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade, String portoId);
}
