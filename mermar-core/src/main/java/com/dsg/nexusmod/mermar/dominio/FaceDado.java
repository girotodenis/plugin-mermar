package com.dsg.nexusmod.mermar.dominio;

/** Faces de um dado de seis lados: quatro números e duas caveiras de sucesso. */
public enum FaceDado {
	UM(1),
	DOIS(2),
	TRES(3),
	QUATRO(4),
	SUCESSO_1(0),
	SUCESSO_2(0);

	private final int valorNumerico;

	FaceDado(int valorNumerico) {
		this.valorNumerico = valorNumerico;
	}

	/** Indica se a face é uma caveira (sucesso). */
	public boolean sucesso() {
		return valorNumerico == 0;
	}

	/** Valor numérico da face (1..4) ou 0 para faces de sucesso. */
	public int valorNumerico() {
		return valorNumerico;
	}

	/**
	 * Retorna a face pelo índice na ordem declarada (0..5).
	 *
	 * @throws IllegalArgumentException quando o índice está fora do intervalo
	 */
	public static FaceDado deIndice(int indice) {
		FaceDado[] faces = values();
		if (indice < 0 || indice >= faces.length) {
			throw new IllegalArgumentException("Índice de face inválido: " + indice);
		}
		return faces[indice];
	}
}
