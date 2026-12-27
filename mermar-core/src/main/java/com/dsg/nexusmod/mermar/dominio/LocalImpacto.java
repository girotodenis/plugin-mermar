package com.dsg.nexusmod.mermar.dominio;

/** Locais de impacto de uma embarcação. */
public enum LocalImpacto {
	/** Casco: destruído quando atinge a capacidade de rigidez. */
	CASCO,
	/** Carga: reduz a capacidade de carga do navio. */
	CARGA,
	/** Mastros: comprometem a manobrabilidade. */
	MASTROS,
	/** Tripulação: reduz os tripulantes disponíveis. */
	TRIPULACAO,
	/** Canhões: reduzem a artilharia do navio. */
	CANHOES
}
