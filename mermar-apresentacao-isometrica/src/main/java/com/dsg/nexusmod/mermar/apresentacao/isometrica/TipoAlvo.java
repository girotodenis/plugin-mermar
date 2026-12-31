package com.dsg.nexusmod.mermar.apresentacao.isometrica;

/**
 * Tipo de alvo retornado pelo hit-test isométrico. A prioridade de seleção é
 * {@code NAVIO/NPC > PORTO > ZONA}: entidades (navios e NPCs) compartilham a
 * prioridade mais alta e são desempatadas por proximidade da âncora
 * renderizada e depois por id estável.
 */
public enum TipoAlvo {
	/** Navio de jogador. */
	NAVIO,
	/** Embarcação NPC (pirata, naval, mercante etc.). */
	NPC,
	/** Porto canônico {@code P01..P16}. */
	PORTO,
	/** Zona do mapa {@code Z01..Z17}. */
	ZONA;

	/**
	 * Prioridade numérica do tipo: menor valor = maior prioridade.
	 *
	 * @return 0 para {@code NAVIO}/{@code NPC}, 1 para {@code PORTO} e 2 para {@code ZONA}
	 */
	public int prioridade() {
		return switch (this) {
			case NAVIO, NPC -> 0;
			case PORTO -> 1;
			case ZONA -> 2;
		};
	}

	/** Indica se o tipo representa uma entidade animável (navio ou NPC). */
	public boolean ehEntidade() {
		return this == NAVIO || this == NPC;
	}
}
