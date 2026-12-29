package com.dsg.nexusmod.mermar.dominio;

/**
 * Flag da divergência de tradução sobre o preço unitário na compra de cargas
 * (regras, seção 19). O manual principal descreve o desconto pela quantidade
 * de cartas iguais na oferta sorteada ({@link #OFERTA}); a tradução
 * alternativa usa a quantidade comprada ({@link #COMPRA}).
 */
public enum InterpretacaoPrecoCompra {
	OFERTA,
	COMPRA;

	/** Quantidade usada no cálculo do preço conforme a interpretação escolhida. */
	public int quantidadeConsiderada(int quantidadeNaOferta, int quantidadeComprada) {
		return this == OFERTA ? quantidadeNaOferta : quantidadeComprada;
	}

	/** Preço unitário resultante da interpretação escolhida (0 quando a quantidade considerada é não positiva). */
	public int precoUnitario(int quantidadeNaOferta, int quantidadeComprada) {
		return precoUnitarioPorQuantidade(quantidadeConsiderada(quantidadeNaOferta, quantidadeComprada));
	}

	/** 3 ouros com uma carta, 2 com duas e 1 com três ou mais. */
	public static int precoUnitarioPorQuantidade(int quantidade) {
		if (quantidade <= 0) {
			return 0;
		}
		if (quantidade == 1) {
			return 3;
		}
		if (quantidade == 2) {
			return 2;
		}
		return 1;
	}
}
