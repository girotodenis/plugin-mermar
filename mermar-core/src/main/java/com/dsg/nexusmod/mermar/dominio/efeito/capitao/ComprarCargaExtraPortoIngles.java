package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.Nacao;

/**
 * Habilidade do capitão Percival Whitewood
 * ({@code COMPRAR_CARGA_EXTRA_PORTO_INGLES}): permite comprar uma carta de
 * carga extra em portos ingleses por {@code custo} (padrão 1 ouro).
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

	/**
	 * Custo da carta de carga extra: {@code custo} (padrão 1), limitado a zero
	 * quando negativo.
	 *
	 * @param habilidade habilidade com o parâmetro {@code custo}
	 * @return custo em ouros
	 */
	@Override
	public int custo(HabilidadeCapitao habilidade) {
		return Math.max(0, habilidade.parametroInteiro("custo", 1));
	}
}
