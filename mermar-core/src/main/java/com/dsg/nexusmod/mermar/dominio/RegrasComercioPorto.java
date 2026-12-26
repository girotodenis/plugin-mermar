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

	public static int precoVendaBase(boolean casaDemanda) {
		return casaDemanda ? PRECO_VENDA_DEMANDA : PRECO_VENDA_BASE;
	}

	public static int precoUnitarioCompra(InterpretacaoPrecoCompra interpretacao, int quantidadeNaOferta,
			int quantidadeComprada) {
		InterpretacaoPrecoCompra efetiva = interpretacao == null ? InterpretacaoPrecoCompra.OFERTA : interpretacao;
		return efetiva.precoUnitario(quantidadeNaOferta, quantidadeComprada);
	}
}
