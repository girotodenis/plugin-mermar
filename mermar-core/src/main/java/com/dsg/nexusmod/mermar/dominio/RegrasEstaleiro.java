package com.dsg.nexusmod.mermar.dominio;

/**
 * Regras autoritativas do estaleiro e da taverna compartilhadas entre o
 * agregado (validação final) e as previsões das telas.
 */
public final class RegrasEstaleiro {

	public static final int CUSTO_REPARO_POR_PONTO = 2;
	public static final int CUSTO_MODIFICACAO_PADRAO = 3;
	public static final int CUSTO_COMPRA_ARMA_PADRAO = 3;
	public static final int VALOR_VENDA_ARMA = 1;
	public static final int CUSTO_RECRUTAMENTO_POR_TRIPULANTE = 2;

	private RegrasEstaleiro() {
	}

	public static int custoReparo(int pontos, int pontosGratuitosDisponiveis) {
		return custoReparo(pontos, pontosGratuitosDisponiveis, CUSTO_REPARO_POR_PONTO);
	}

	public static int custoReparo(int pontos, int pontosGratuitosDisponiveis, int custoPorPonto) {
		int total = Math.max(0, pontos);
		int gratuitos = Math.min(total, Math.max(0, pontosGratuitosDisponiveis));
		return (total - gratuitos) * Math.max(0, custoPorPonto);
	}

	public static int valorVendaNavio(TipoNavio atual, int modificacoes, int danoTotal) {
		if (atual == null || !atual.podeVender()) {
			return 0;
		}
		return PoliticaTrocaNavio.PADRAO.valorVendaNavio(atual.precoVenda(), Math.max(0, modificacoes),
				Math.max(0, danoTotal));
	}

	public static int custoCompraNavio(int valorCompra, int valorVenda, int custoTransferencia) {
		return valorCompra - valorVenda + Math.max(0, custoTransferencia);
	}

	public static int custoNavioPrevisto(TipoNavio tipo, int valorVendaAtual) {
		if (tipo == null) {
			return 0;
		}
		return Math.max(0, tipo.precoCompra() - Math.max(0, valorVendaAtual));
	}

	public static int custoModificacao(int parametro) {
		return Math.max(0, parametro);
	}

	public static int custoReativarCasco(int parametro) {
		return Math.max(0, parametro);
	}

	public static int custoCompraArma(boolean desconto) {
		return desconto ? 1 : CUSTO_COMPRA_ARMA_PADRAO;
	}

	public static int custoRecrutamento(int tripulantes) {
		return Math.max(0, tripulantes) * CUSTO_RECRUTAMENTO_POR_TRIPULANTE;
	}

	public static int limiteModificacoes() {
		return TipoModificacao.LIMITE_POR_EMBARCACAO;
	}
}
