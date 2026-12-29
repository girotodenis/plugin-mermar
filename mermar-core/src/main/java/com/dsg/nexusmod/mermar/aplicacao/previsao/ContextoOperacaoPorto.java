package com.dsg.nexusmod.mermar.aplicacao.previsao;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Entrada neutra para prever disponibilidade das operações de porto a partir
 * da visão já autorizada. Nulos viram vazios/zero; capacidade e quantidade de
 * carga nunca são negativas. É somente leitura e não altera o jogo.
 */
public record ContextoOperacaoPorto(boolean conectado, boolean encerrada, String meuId,
		String jogadorAtivo, int acoesRestantes, boolean acaoPortoAberta, String aguardando,
		boolean decisaoPendente, boolean emPorto, String portoId, Set<String> atividadesUtilizadas,
		boolean compraEmAndamento, boolean vendasBloqueadas, int ouro, int capacidade, int cargaCount) {

	public ContextoOperacaoPorto {
		meuId = meuId == null ? "" : meuId;
		jogadorAtivo = jogadorAtivo == null ? "" : jogadorAtivo;
		aguardando = aguardando == null ? "" : aguardando;
		portoId = portoId == null ? "" : portoId;
		atividadesUtilizadas = atividadesUtilizadas == null ? Set.of()
				: Set.copyOf(new LinkedHashSet<>(atividadesUtilizadas));
		capacidade = Math.max(0, capacidade);
		cargaCount = Math.max(0, cargaCount);
	}

	/** Compara a atividade sem diferenciar caixa após trim; nulo nunca está usado. */
	public boolean atividadeUsada(String atividade) {
		if (atividade == null) {
			return false;
		}
		String alvo = atividade.trim().toUpperCase(Locale.ROOT);
		return atividadesUtilizadas.stream().anyMatch(chave -> chave.equalsIgnoreCase(alvo));
	}

	/** Espaço livre no porão (nunca negativo). */
	public int espacoLivreNoPorao() {
		return Math.max(0, capacidade - cargaCount);
	}

	/**
	 * Indica se é o turno do jogador no porto: partida em andamento, jogador
	 * ativo igual a {@code meuId}, com ações restantes (ou ação de porto já
	 * aberta), sem espera de outro jogador e sem decisão pendente.
	 */
	public boolean meuTurnoNoPorto() {
		return !encerrada && !meuId.isBlank() && meuId.equals(jogadorAtivo)
				&& (acoesRestantes > 0 || acaoPortoAberta) && aguardando.isBlank() && !decisaoPendente;
	}
}
