package com.dsg.nexusmod.mermar.dominio;

/** Tipos de embarcação do jogo base, com preços da tabela 8.3 do estaleiro. */
public enum TipoNavio {
	ESCUNA("Escuna", true, 10, 5),
	CARAVELA("Caravela", true, 10, 5),
	FRAGATA("Fragata", false, 35, 10),
	GALEAO("Galeão", false, 35, 10),
	MAN_O_WAR("Man-o-War", false, 0, 0),
	DESCONHECIDO("Desconhecido", false, 0, 0);

	private final String rotulo;
	private final boolean escolhaInicial;
	private final int precoCompra;
	private final int precoVenda;

	TipoNavio(String rotulo, boolean escolhaInicial, int precoCompra, int precoVenda) {
		this.rotulo = rotulo;
		this.escolhaInicial = escolhaInicial;
		this.precoCompra = precoCompra;
		this.precoVenda = precoVenda;
	}

	/** Rótulo em português do tipo de embarcação. */
	public String rotulo() {
		return rotulo;
	}

	/** Indica se o tipo pode ser escolhido no início da partida (escuna/caravela). */
	public boolean escolhaInicial() {
		return escolhaInicial;
	}

	/** Preço de compra da embarcação no estaleiro (tabela 8.3; 0 quando não se aplica). */
	public int precoCompra() {
		return precoCompra;
	}

	/** Preço de venda da embarcação no estaleiro (tabela 8.3; 0 quando não vendável). */
	public int precoVenda() {
		return precoVenda;
	}

	/** Indica se a embarcação pode ser comprada (preço de compra positivo). */
	public boolean podeComprar() {
		return precoCompra > 0;
	}

	/** Indica se a embarcação pode ser vendida (preço de venda positivo). */
	public boolean podeVender() {
		return precoVenda > 0;
	}
}
