package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.Nacao;

/**
 * Habilidade do capitão Percival Whitewood
 * ({@code COMPRAR_CARGA_EXTRA_PORTO_INGLES}): ao abrir a compra em porto
 * inglês, a oferta mostra uma carta de carga adicional do baralho, comprada
 * pelas regras e preços normais.
 *
 * <p>Elegibilidade do porto via {@code ParametrosHabilidadeCapitao.portoDaNacao}
 * com padrão {@code INGLATERRA}: porto nulo/em branco é aceito sem restrição;
 * caso informado, precisa existir e pertencer à nação (ou ao {@code nacao} da
 * habilidade). Estratégia sem estado.</p>
 */
public enum ComprarCargaExtraPortoIngles implements CompraCargaExtraPortoHabilidade {
	INSTANCIA;

	/**
	 * Indica se o porto pertence à nação configurada (padrão
	 * {@code INGLATERRA}).
	 *
	 * @param contexto operações de habilidade no agregado
	 * @param habilidade habilidade com o parâmetro opcional {@code nacao}
	 * @param portoId porto da ação; nulo/em branco retorna {@code true}
	 * @return {@code true} quando o porto existe e pertence à nação esperada
	 */
	@Override
	public boolean portoElegivel(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade,
			String portoId) {
		return ParametrosHabilidadeCapitao.portoDaNacao(contexto, habilidade, portoId, Nacao.INGLATERRA);
	}
}
