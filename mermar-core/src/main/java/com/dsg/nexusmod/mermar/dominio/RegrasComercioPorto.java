package com.dsg.nexusmod.mermar.dominio;

/**
 * Regras autoritativas compartilhadas de comércio no porto. Usadas pelo
 * agregado na validação final e pelas previsões das telas, evitando fórmulas
 * duplicadas.
 */
public final class RegrasComercioPorto {

	public static final int PRECO_VENDA_BASE = 3;
	public static final int PRECO_VENDA_DEMANDA = 6;

	private RegrasComercioPorto() {
	}

	/** Preço de venda unitário: 6 quando casa com a demanda do porto, senão 3. */
	public static int precoVendaBase(boolean casaDemanda) {
		return casaDemanda ? PRECO_VENDA_DEMANDA : PRECO_VENDA_BASE;
	}

	/**
	 * Preço unitário de compra conforme a interpretação em vigor (padrão
	 * {@link InterpretacaoPrecoCompra#COMPRA} quando {@code null}).
	 */
	public static int precoUnitarioCompra(InterpretacaoPrecoCompra interpretacao, int quantidadeNaOferta,
			int quantidadeComprada) {
		InterpretacaoPrecoCompra efetiva = interpretacao == null ? InterpretacaoPrecoCompra.COMPRA : interpretacao;
		return efetiva.precoUnitario(quantidadeNaOferta, quantidadeComprada);
	}
}
