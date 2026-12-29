package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/**
 * Capacidade de habilidade de capitão oferecer a compra de uma carta de carga
 * extra em porto elegível.
 *
 * <p>O agregado apresenta a oferta extra antes da compra de mercadorias no
 * porto e debita {@link #custo} ouros ao escolher a carta.</p>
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

	/**
	 * Custo em ouros da carta de carga extra.
	 *
	 * @param habilidade habilidade com o parâmetro {@code custo}
	 * @return custo não negativo (padrão 1)
	 */
	int custo(HabilidadeCapitao habilidade);
}
