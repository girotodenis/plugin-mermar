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

	/** Custo de reparo usando o custo padrão de 2 ouros por ponto. */
	public static int custoReparo(int pontos, int pontosGratuitosDisponiveis) {
		return custoReparo(pontos, pontosGratuitosDisponiveis, CUSTO_REPARO_POR_PONTO);
	}

	/**
	 * Custo de reparo: apenas os pontos excedentes aos gratuitos disponíveis são
	 * cobrados; pontos gratuitos usados são limitados ao total (saturação em 0).
	 */
	public static int custoReparo(int pontos, int pontosGratuitosDisponiveis, int custoPorPonto) {
		int total = Math.max(0, pontos);
		int gratuitos = Math.min(total, Math.max(0, pontosGratuitosDisponiveis));
		return (total - gratuitos) * Math.max(0, custoPorPonto);
	}

	/** Valor de venda do navio atual (0 quando o tipo não pode ser vendido). */
	public static int valorVendaNavio(TipoNavio atual, int modificacoes, int danoTotal) {
		if (atual == null || !atual.podeVender()) {
			return 0;
		}
		return PoliticaTrocaNavio.PADRAO.valorVendaNavio(atual.precoVenda(), Math.max(0, modificacoes),
				Math.max(0, danoTotal));
	}

	/** Custo líquido da troca de navio: valor de compra menos valor da venda mais custo de transferência. */
	public static int custoCompraNavio(int valorCompra, int valorVenda, int custoTransferencia) {
		return valorCompra - valorVenda + Math.max(0, custoTransferencia);
	}

	/** Custo previsto de compra de um tipo de navio, descontando o valor de venda atual (satura em 0). */
	public static int custoNavioPrevisto(TipoNavio tipo, int valorVendaAtual) {
		if (tipo == null) {
			return 0;
		}
		return Math.max(0, tipo.precoCompra() - Math.max(0, valorVendaAtual));
	}

	/** Custo de modificação a partir do parâmetro do catálogo (não negativo). */
	public static int custoModificacao(int parametro) {
		return Math.max(0, parametro);
	}

	/** Custo de reativar casco a partir do parâmetro do catálogo (não negativo). */
	public static int custoReativarCasco(int parametro) {
		return Math.max(0, parametro);
	}

	/** Custo de compra de arma especial: 1 ouro com desconto, 3 sem desconto. */
	public static int custoCompraArma(boolean desconto) {
		return desconto ? 1 : CUSTO_COMPRA_ARMA_PADRAO;
	}

	/** Custo de recrutamento: 2 ouros por tripulante. */
	public static int custoRecrutamento(int tripulantes) {
		return Math.max(0, tripulantes) * CUSTO_RECRUTAMENTO_POR_TRIPULANTE;
	}

	/** Limite de modificações por embarcação, conforme {@link TipoModificacao#LIMITE_POR_EMBARCACAO}. */
	public static int limiteModificacoes() {
		return TipoModificacao.LIMITE_POR_EMBARCACAO;
	}
}
