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

	public String rotulo() {
		return rotulo;
	}

	public boolean escolhaInicial() {
		return escolhaInicial;
	}

	public int precoCompra() {
		return precoCompra;
	}

	public int precoVenda() {
		return precoVenda;
	}

	public boolean podeComprar() {
		return precoCompra > 0;
	}

	public boolean podeVender() {
		return precoVenda > 0;
	}
}
