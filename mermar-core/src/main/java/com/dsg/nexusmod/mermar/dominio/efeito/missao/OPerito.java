package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

/**
 * Missão "O perito" ({@code O_PERITO}): venda de especiarias de Curaçao em
 * Basse-Terre (P06).
 *
 * <p>Estratégia sem estado. O hook {@link #ajusteVenda} substitui o preço da
 * venda ({@code substituiPreco = true}) por {@code valor-por-carta} (padrão 9)
 * somente quando coincidem: porto local da missão (P06), mercadoria
 * {@code ESPECIARIAS} (sem diferenciar maiúsculas) e origem da carga igual ao
 * metadado {@code origem-carga} da missão (P12/Curaçao). A conclusão ocorre na
 * primeira venda elegível no agregado.</p>
 */
public enum OPerito implements EfeitoMissao {
	INSTANCIA;

	/**
	 * Substitui o preço de venda de {@code ESPECIARIAS} originadas no porto
	 * indicado em {@code origem-carga}, quando vendidas no porto local da
	 * missão.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador que vende
	 * @param missao missão com local, {@code origem-carga} e {@code valor-por-carta}
	 * @param portoId porto onde a venda ocorre
	 * @param mercadoria mercadoria vendida
	 * @param cargaId id da carga vendida
	 * @return ajuste substitutivo quando todas as condições casam; vazio caso
	 *         contrário
	 */
	@Override
	public Optional<AjusteVenda> ajusteVenda(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			String portoId, String mercadoria, String cargaId) {
		if (!portoId.equals(missao.detalhes().local())) {
			return Optional.empty();
		}
		if (!"ESPECIARIAS".equalsIgnoreCase(mercadoria)) {
			return Optional.empty();
		}
		if (!missao.metadado("origem-carga").equals(contexto.origemCarga(jogadorId, cargaId))) {
			return Optional.empty();
		}
		return Optional.of(new AjusteVenda(true, missao.parametroInteiro("valor-por-carta", 9)));
	}
}
