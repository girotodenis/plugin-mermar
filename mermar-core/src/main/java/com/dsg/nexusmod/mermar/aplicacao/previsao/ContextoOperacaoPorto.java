package com.dsg.nexusmod.mermar.aplicacao.previsao;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Entrada neutra para prever disponibilidade das operações de porto a partir
 * da visão já autorizada.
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

	public boolean atividadeUsada(String atividade) {
		if (atividade == null) {
			return false;
		}
		String alvo = atividade.trim().toUpperCase(Locale.ROOT);
		return atividadesUtilizadas.stream().anyMatch(chave -> chave.equalsIgnoreCase(alvo));
	}

	public int espacoLivreNoPorao() {
		return Math.max(0, capacidade - cargaCount);
	}

	public boolean meuTurnoNoPorto() {
		return !encerrada && !meuId.isBlank() && meuId.equals(jogadorAtivo)
				&& (acoesRestantes > 0 || acaoPortoAberta) && aguardando.isBlank() && !decisaoPendente;
	}
}
