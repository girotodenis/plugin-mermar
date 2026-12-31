package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/**
 * Capacidade de habilidade de capitão acrescentar uma carta de carga à oferta
 * de compra do porto e somar ouro extra por açúcar.
 *
 * <p>O agregado amplia em uma carta a oferta de compra (do baralho de carga,
 * com compra pelas regras e preços normais) quando {@link #portoElegivel} é
 * verdadeiro e soma {@link #ouroExtraPorAcucar} ao valor de venda de cada
 * carta de açúcar.</p>
 */
public interface CargaExtraGratuitaPortoHabilidade extends EstrategiaHabilidadeCapitao {

	/**
	 * Indica se o porto informado é elegível para a carga extra gratuita.
	 *
	 * @param contexto operações de habilidade no agregado
	 * @param habilidade habilidade com o parâmetro opcional {@code nacao}
	 * @param portoId porto de destino; nulo ou em branco é aceito pela
	 *        implementação como ausência de restrição
	 * @return {@code true} quando o porto existe e pertence à nação esperada
	 */
	boolean portoElegivel(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade, String portoId);

	/**
	 * Ouro adicional por carta de açúcar vendida.
	 *
	 * @param habilidade habilidade com o parâmetro {@code ouroExtraPorAcucar}
	 * @return valor extra (0 ou mais)
	 */
	int ouroExtraPorAcucar(HabilidadeCapitao habilidade);
}
