package com.dsg.nexusmod.mermar.aplicacao.previsao;

import com.dsg.nexusmod.mermar.dominio.RegrasEstaleiro;
import com.dsg.nexusmod.mermar.dominio.TipoModificacao;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;

/**
 * Previsões do estaleiro/taberna reutilizando {@link RegrasEstaleiro}; a
 * compra/reparo final continua validada pelo agregado.
 */
public final class PrevisaoEstaleiro {

	private PrevisaoEstaleiro() {
	}

	public static int custoReparoPorPonto() {
		return RegrasEstaleiro.CUSTO_REPARO_POR_PONTO;
	}

	public static int custoReparo(int pontos, int pontosGratuitosDisponiveis) {
		return RegrasEstaleiro.custoReparo(pontos, pontosGratuitosDisponiveis);
	}

	public static int valorVendaNavioAtual(TipoNavio atual, int modificacoes, int danoTotal) {
		return RegrasEstaleiro.valorVendaNavio(atual, modificacoes, danoTotal);
	}

	public static int custoNavio(TipoNavio tipo, int valorVendaAtual) {
		return RegrasEstaleiro.custoNavioPrevisto(tipo, valorVendaAtual);
	}

	public static int custoModificacaoPadrao() {
		return RegrasEstaleiro.CUSTO_MODIFICACAO_PADRAO;
	}

	public static int custoModificacao(int custoPadrao) {
		return RegrasEstaleiro.custoModificacao(custoPadrao);
	}

	public static int custoCompraArma() {
		return RegrasEstaleiro.CUSTO_COMPRA_ARMA_PADRAO;
	}

	public static int valorVendaArma() {
		return RegrasEstaleiro.VALOR_VENDA_ARMA;
	}

	public static int limiteModificacoes() {
		return RegrasEstaleiro.limiteModificacoes();
	}

	public static int custoRecrutamentoPorTripulante() {
		return RegrasEstaleiro.CUSTO_RECRUTAMENTO_POR_TRIPULANTE;
	}

		/**
	 * Prevê compra de embarcação: rejeita tipo nulo, não comprável
	 * ({@link TipoNavio#podeComprar()}) ou igual à embarcação atual.
	 */
	public static Disponibilidade comprarNavio(TipoNavio tipo, TipoNavio atual) {
		if (tipo == null) {
			return Disponibilidade.bloqueado("NAVIO_INVALIDO", "Embarcação inválida.");
		}
		if (!tipo.podeComprar()) {
			return Disponibilidade.bloqueado("NAVIO_NAO_COMPRAVEL",
					"A embarcação " + tipo.rotulo() + " não pode ser comprada no estaleiro.");
		}
		if (atual != null && tipo == atual) {
			return Disponibilidade.bloqueado("NAVIO_ATUAL", "Esta já é a sua embarcação atual.");
		}
		return Disponibilidade.ok();
	}

	/**
	 * Prevê compra de modificação: verifica duplicidade, disponibilidade
	 * revelada pelo porto, limite de atributo e limite total de modificações.
	 */
	public static Disponibilidade modificar(boolean modificacaoDoPortoRevelada, TipoModificacao doPorto,
			TipoModificacao tipo, boolean jaPossui, boolean noLimiteDeAtributo, int modificacoesEfetivas) {
		if (tipo == null) {
			return Disponibilidade.bloqueado("MODIFICACAO_INVALIDA", "Modificação inválida.");
		}
		if (jaPossui) {
			return Disponibilidade.bloqueado("MODIFICACAO_DUPLICADA",
					"O navio já possui a modificação " + tipo.rotulo() + ".");
		}
		if (!modificacaoDoPortoRevelada || doPorto != tipo) {
			return Disponibilidade.bloqueado("MODIFICACAO_INDISPONIVEL",
					"A modificação " + tipo.rotulo() + " não está disponível neste porto.");
		}
		if (noLimiteDeAtributo) {
			return Disponibilidade.bloqueado("LIMITE_ATRIBUTO",
					"Limite máximo atingido para o atributo afetado por " + tipo.rotulo() + ".");
		}
		if (modificacoesEfetivas >= limiteModificacoes()) {
			return Disponibilidade.bloqueado("LIMITE_MODIFICACOES",
					"Limite de " + limiteModificacoes() + " modificações por embarcação.");
		}
		return Disponibilidade.ok();
	}
}
