package com.dsg.nexusmod.mermar.dominio;

/**
 * Ponto único de decisão do IM-10: excedente de tripulação na troca de navio e
 * exceções de valor de venda. O padrão mantém a tabela 8.3 e o limite pela
 * capacidade do novo navio até a decisão.
 */
public enum PoliticaTrocaNavio {
	/** Usa a tabela 8.3 e limita a tripulação pela capacidade do novo navio. */
	PADRAO_TABELA_8_3(true),
	/** Exige regra específica para excedente e valor de venda (pendente). */
	EXIGIR_REGRA_DE_EXCEDENTE_E_VALOR(false);

	public static final PoliticaTrocaNavio PADRAO = PADRAO_TABELA_8_3;

	private final boolean resolveAutomaticamente;

	PoliticaTrocaNavio(boolean resolveAutomaticamente) {
		this.resolveAutomaticamente = resolveAutomaticamente;
	}

	/** Indica se a política resolve automaticamente tripulação e valor de venda. */
	public boolean resolveAutomaticamente() {
		return resolveAutomaticamente;
	}

	/**
	 * Tripulação transferida na troca: limitada à tripulação atual e à capacidade
	 * do novo navio (nunca negativa).
	 *
	 * @throws IllegalStateException quando a política ainda não define o excedente
	 */
	public int tripulacaoTransferida(int tripulacaoAtual, int capacidadeNovoNavio) {
		if (!resolveAutomaticamente) {
			throw new IllegalStateException(
					"Regra do excedente de tripulação na troca de navio pendente de decisão (IM-10)");
		}
		return Math.min(Math.max(0, tripulacaoAtual), Math.max(0, capacidadeNovoNavio));
	}

	/**
	 * Valor de venda do navio: preço base + modificações - dano total, saturando
	 * em zero.
	 *
	 * @throws IllegalStateException quando a política ainda não define o valor
	 */
	public int valorVendaNavio(int precoBase, int modificacoes, int danoTotal) {
		if (!resolveAutomaticamente) {
			throw new IllegalStateException(
					"Exceções de valor de venda de navio pendentes de decisão (IM-10)");
		}
		return Math.max(0, precoBase + modificacoes - danoTotal);
	}
}
