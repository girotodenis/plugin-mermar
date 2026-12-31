package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.Nacao;

/**
 * Habilidade do capitão Nicolas Jaurés
 * ({@code CARGA_ADICIONAL_PORTO_FRANCES_E_OURO_EXTRA_ACUCAR}): ao abrir a
 * compra em porto francês, a oferta mostra uma carta de carga adicional do
 * baralho (comprada pelas regras e preços normais) e concede 1 ouro extra por
 * carta de açúcar vendida.
 *
 * <p>Elegibilidade do porto: usa {@code nacao} da habilidade (padrão
 * {@code FRANCA}); como em {@code ParametrosHabilidadeCapitao.portoDaNacao},
 * porto nulo/em branco é aceito como sem restrição, mas um porto informado
 * precisa existir e pertencer à nação. {@code ouroExtraPorAcucar} padrão 1,
 * nunca negativo. Estratégia sem estado.</p>
 */
public enum CargaAdicionalPortoFrancesEOuroExtraAcucar implements CargaExtraGratuitaPortoHabilidade {
	INSTANCIA;

	/**
	 * Indica se o porto pertence à nação configurada (padrão {@code FRANCA}).
	 *
	 * @param contexto operações de habilidade no agregado
	 * @param habilidade habilidade com o parâmetro opcional {@code nacao}
	 * @param portoId porto da ação; nulo/em branco retorna {@code true}
	 * @return {@code true} quando o porto existe e pertence à nação esperada
	 */
	@Override
	public boolean portoElegivel(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade,
			String portoId) {
		return ParametrosHabilidadeCapitao.portoDaNacao(contexto, habilidade, portoId, Nacao.FRANCA);
	}

	/**
	 * Ouro extra por carta de açúcar: {@code ouroExtraPorAcucar} (padrão 1),
	 * limitado a zero quando negativo.
	 *
	 * @param habilidade habilidade com o parâmetro {@code ouroExtraPorAcucar}
	 * @return valor extra por carta
	 */
	@Override
	public int ouroExtraPorAcucar(HabilidadeCapitao habilidade) {
		return Math.max(0, habilidade.parametroInteiro("ouroExtraPorAcucar", 1));
	}
}
