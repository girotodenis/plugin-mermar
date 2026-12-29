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
 * Missão "Contratador de navio" ({@code CONTRATADOR_DE_NAVIO}): bonificação
 * da venda de madeira em Old Providence (P03).
 *
 * <p>Estratégia sem estado. O hook {@link #ajusteVenda} adiciona
 * {@code bonus-por-carta} (padrão 0) ao preço base — {@code substituiPreco =
 * false} — somente quando a venda ocorre no porto local da missão, a mercadoria
 * é {@code MADEIRA} (sem diferenciar maiúsculas) e a carga foi comprada em
 * outro porto. Madeira comprada em Old Providence (ou sem origem registrada)
 * não é elegível: não recebe bônus nem oferece conclusão. A demanda do porto
 * (atual ou trocada) não altera o bônus nem a elegibilidade. A cada venda
 * elegível, {@link #ofertaConclusaoVenda} devolve a decisão tipada de concluir
 * a missão agora ou continuar vendendo (D-67).</p>
 */
public enum ContratadorDeNavio implements EfeitoMissao {
	INSTANCIA;

	/** Opção que conclui a missão na venda elegível. */
	public static final String OPCAO_CONCLUIR = "CONCLUIR_MISSAO";

	/** Opção que mantém a missão ativa para as próximas vendas. */
	public static final String OPCAO_CONTINUAR = "CONTINUAR_VENDENDO";

	private static final String NOME_PADRAO = "Contratador de navio";
	private static final String MADEIRA = "MADEIRA";

	/**
	 * Ajusta a venda de {@code MADEIRA} elegível no porto local da missão,
	 * somando {@code bonus-por-carta} (padrão 0) ao preço base. Madeira comprada
	 * no próprio porto da missão (ou sem origem registrada) não recebe ajuste.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador que vende
	 * @param missao missão com o porto local e o parâmetro {@code bonus-por-carta}
	 * @param portoId porto onde a venda ocorre
	 * @param mercadoria mercadoria vendida
	 * @param cargaId id da carga vendida
	 * @return ajuste aditivo quando porto, mercadoria e origem são elegíveis;
	 *         vazio caso contrário
	 */
	@Override
	public Optional<AjusteVenda> ajusteVenda(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			String portoId, String mercadoria, String cargaId) {
		if (!portoId.equals(missao.detalhes().local())) {
			return Optional.empty();
		}
		if (!MADEIRA.equalsIgnoreCase(mercadoria)) {
			return Optional.empty();
		}
		if (!elegivel(contexto, jogadorId, missao, cargaId)) {
			return Optional.empty();
		}
		return Optional.of(new AjusteVenda(false, missao.parametroInteiro("bonus-por-carta", 0)));
	}

	/**
	 * Oferece a decisão tipada de conclusão após uma venda de madeira elegível
	 * em Old Providence (D-67): o jogador escolhe concluir a missão agora ou
	 * continuar vendendo.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador que vendeu
	 * @param missao missão em andamento
	 * @param portoId porto da venda
	 * @param bonusVenda bônus total concedido na venda
	 * @return oferta de decisão quando a missão está ativa no porto e o bônus é
	 *         positivo; vazio caso contrário
	 */
	@Override
	public Optional<OfertaConclusaoVenda> ofertaConclusaoVenda(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao, String portoId, int bonusVenda) {
		if (missao == null || !missao.reivindicadaPor(jogadorId)) {
			return Optional.empty();
		}
		if (portoId == null || !portoId.equals(missao.detalhes().local()) || bonusVenda <= 0) {
			return Optional.empty();
		}
		String nome = nomeMissao(missao);
		int recompensa = missao.detalhes().recompensaOuro();
		String descricao = nome + ": a venda de madeira elegível em Old Providence concedeu +"
				+ bonusVenda + " ouros de bônus. Concluir a missão agora"
				+ (recompensa > 0 ? " paga " + recompensa + " ouros e a encerra."
						: " encerra a missão.")
				+ " Continuar vendendo mantém a missão ativa e permite concluir em outra venda.";
		return Optional.of(new OfertaConclusaoVenda(descricao,
				List.of(OPCAO_CONCLUIR, OPCAO_CONTINUAR), OPCAO_CONCLUIR));
	}

	@Override
	public boolean possuiDetalhesPrivadosMissao() {
		return true;
	}

	@Override
	public void detalhesPrivadosMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			ObjetoJson.Builder builder) {
		int bonus = missao == null ? 0 : missao.parametroInteiro("bonus-por-carta", 0);
		List<String> elegiveis = new ArrayList<>();
		List<String> inelegiveis = new ArrayList<>();
		for (Carga carga : contexto.cargaDe(jogadorId)) {
			if (!MADEIRA.equalsIgnoreCase(carga.mercadoria())) {
				continue;
			}
			if (elegivel(contexto, jogadorId, missao, carga.id())) {
				elegiveis.add(carga.id());
			} else {
				inelegiveis.add(carga.id());
			}
		}
		String nome = nomeMissao(missao);
		String efeito = nome + " ativa: em Old Providence (P03), cada carta de Madeira comprada em outro "
				+ "porto recebe +" + bonus + " ouros extras na venda; a demanda do porto (atual ou "
				+ "trocada) não altera o bônus nem a elegibilidade. Cada venda de madeira elegível "
				+ "oferece a decisão de concluir a missão agora ou continuar vendendo. Madeira comprada "
				+ "em Old Providence não é elegível (sem +" + bonus + " e sem conclusão).";
		builder.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto", efeito)
				.put("bonusVendaPorCarta", BigDecimal.valueOf(bonus))
				.put("cargasVendaElegiveis", ListaJson.ofStrings(elegiveis))
				.put("cargasVendaInelegiveis", ListaJson.ofStrings(inelegiveis))
				.put("motivoVendaInelegivel", "Madeira comprada em Old Providence não é elegível")
				.put("opcoesConclusao", "Cada venda de madeira elegível em Old Providence oferece a "
						+ "escolha: concluir a missão agora ou continuar vendendo.");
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
				nomeMissao(missao) + " encerrado: missão concluída na venda de madeira em Old Providence");
	}

	private static boolean elegivel(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			String cargaId) {
		if (contexto == null || missao == null || missao.detalhes() == null) {
			return false;
		}
		String origem = contexto.origemCarga(jogadorId, cargaId);
		if (origem == null || origem.isBlank()) {
			return false;
		}
		return !origem.trim().equalsIgnoreCase(missao.detalhes().local());
	}

	private static String nomeMissao(Missao missao) {
		if (missao == null || missao.detalhes() == null) {
			return NOME_PADRAO;
		}
		String nome = missao.detalhes().nome();
		return nome == null || nome.isBlank() ? NOME_PADRAO : nome.trim();
	}
}
