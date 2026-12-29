package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Missão "O perito" ({@code O_PERITO}): venda de especiarias de Curaçao em
 * Basse-Terre (P06).
 *
 * <p>Estratégia sem estado. O hook {@link #ajusteVenda} substitui o preço da
 * venda ({@code substituiPreco = true}) por {@code valor-por-carta} (padrão 9)
 * somente quando coincidem: porto local da missão (P06), mercadoria
 * {@code ESPECIARIAS} (sem diferenciar maiúsculas) e origem da carga igual ao
 * metadado {@code origem-carga} da missão (P12/Curaçao). Pela decisão D-68,
 * outras cargas vendidas na mesma ação mantêm o preço normal e a demanda local
 * não altera nem pontua a venda elegível. A conclusão é automática na primeira
 * venda elegível no agregado.</p>
 */
public enum OPerito implements EfeitoMissao {
	INSTANCIA;

	private static final String NOME_PADRAO = "O perito";
	private static final String MERCADORIA = "ESPECIARIAS";
	private static final int VALOR_PADRAO = 9;
	private static final String TEXTO_INELEGIVEL = "Especiarias compradas fora de Curaçao não são elegíveis";
	private static final String TEXTO_LOCAL = "Basse-Terre (P06)";
	private static final String TEXTO_ORIGEM = "Curaçao (P12)";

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
		if (!elegivel(contexto, jogadorId, missao, portoId, mercadoria, cargaId)) {
			return Optional.empty();
		}
		return Optional.of(new AjusteVenda(true, valorPorCarta(missao)));
	}

	@Override
	public boolean possuiDetalhesPrivadosMissao() {
		return true;
	}

	@Override
	public void detalhesPrivadosMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			ObjetoJson.Builder builder) {
		int valor = valorPorCarta(missao);
		List<String> elegiveis = new ArrayList<>();
		List<String> inelegiveis = new ArrayList<>();
		for (Carga carga : contexto.cargaDe(jogadorId)) {
			if (!MERCADORIA.equalsIgnoreCase(carga.mercadoria())) {
				continue;
			}
			if (elegivel(contexto, jogadorId, missao, missao == null ? "" : missao.detalhes().local(),
					carga.mercadoria(), carga.id())) {
				elegiveis.add(carga.id());
			} else {
				inelegiveis.add(carga.id());
			}
		}
		String nome = nomeMissao(missao);
		String efeito = nome + " ativa: em " + TEXTO_LOCAL + ", cada carta de Especiarias comprada em "
				+ TEXTO_ORIGEM + " vale " + valor + " ouros na venda; a demanda local não altera nem "
				+ "pontua essa venda. A missão conclui automaticamente após a primeira venda elegível, e "
				+ "outras cargas na mesma ação vendem pelo preço normal. Especiarias de outra origem, "
				+ "outras mercadorias e vendas em outros portos não recebem o preço especial.";
		builder.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto", efeito)
				.put("substituiPrecoVenda", true)
				.put("bonusVendaPorCarta", BigDecimal.valueOf(valor))
				.put("origemVendaElegivel", TEXTO_ORIGEM)
				.put("localVendaElegivel", TEXTO_LOCAL)
				.put("cargasVendaElegiveis", ListaJson.ofStrings(elegiveis))
				.put("cargasVendaInelegiveis", ListaJson.ofStrings(inelegiveis))
				.put("motivoVendaInelegivel", TEXTO_INELEGIVEL)
				.put("opcoesConclusao", "A missão conclui automaticamente após a primeira venda "
						+ "elegível de especiarias de Curaçao em Basse-Terre.");
	}

	@Override
	public void camposReivindicacaoMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			ObjetoJson.Builder builder) {
		ObjetoJson.Builder detalhes = ObjetoJson.builder();
		detalhesPrivadosMissao(contexto, jogadorId, missao, detalhes);
		ObjetoJson objeto = detalhes.build();
		for (String chave : objeto.keys()) {
			builder.put(chave, objeto.get(chave));
		}
	}

	@Override
	public void camposConclusaoMissao(ObjetoJson.Builder builder, Missao missao) {
		builder.put("efeitoEncerradoTexto",
				nomeMissao(missao) + " encerrado: missão concluída na venda de especiarias de Curaçao em "
						+ "Basse-Terre");
	}

	private static boolean elegivel(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			String portoId, String mercadoria, String cargaId) {
		if (contexto == null || missao == null || missao.detalhes() == null || portoId == null) {
			return false;
		}
		if (!portoId.trim().equalsIgnoreCase(missao.detalhes().local())) {
			return false;
		}
		if (mercadoria == null || !MERCADORIA.equalsIgnoreCase(mercadoria.trim())) {
			return false;
		}
		String origemEsperada = missao.metadado("origem-carga");
		if (origemEsperada == null || origemEsperada.isBlank()) {
			return false;
		}
		String origem = contexto.origemCarga(jogadorId, cargaId);
		if (origem == null || origem.isBlank()) {
			return false;
		}
		return origemEsperada.trim().equalsIgnoreCase(origem.trim());
	}

	private static int valorPorCarta(Missao missao) {
		return missao == null ? VALOR_PADRAO : missao.parametroInteiro("valor-por-carta", VALOR_PADRAO);
	}

	private static String nomeMissao(Missao missao) {
		if (missao == null || missao.detalhes() == null) {
			return NOME_PADRAO;
		}
		String nome = missao.detalhes().nome();
		return nome == null || nome.isBlank() ? NOME_PADRAO : nome.trim();
	}
}
