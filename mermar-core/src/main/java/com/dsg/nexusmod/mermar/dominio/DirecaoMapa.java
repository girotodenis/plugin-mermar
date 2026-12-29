package com.dsg.nexusmod.mermar.dominio;

import java.util.Locale;

/** Direções/bordas do mapa, incluindo as diagonais formadas por duas bordas. */
public enum DirecaoMapa {
	NORTE("N"), NORDESTE("NE"), LESTE("L"), SUDESTE("SE"),
	SUL("S"), SUDOESTE("SO"), OESTE("O"), NOROESTE("NO");

	private final String letra;

	DirecaoMapa(String letra) {
		this.letra = letra;
	}

	public String letra() {
		return letra;
	}

	/** Direção oposta, usada na validação de simetria das adjacências. */
	public DirecaoMapa oposta() {
		return values()[(ordinal() + 4) % values().length];
	}

	/**
	 * Converte texto (sigla, nome ou alternativas {@code E}/{@code W}, sem
	 * diferenciar maiúsculas) em direção/borda do mapa.
	 *
	 * @param texto direção textual
	 * @return a direção correspondente
	 * @throws IllegalArgumentException quando o texto é vazio ou inválido
	 */
	public static DirecaoMapa de(String texto) {
		if (texto == null || texto.isBlank()) {
			throw new IllegalArgumentException("Direção do mapa é obrigatória");
		}
		String normalizado = texto.trim().toUpperCase(Locale.ROOT);
		return switch (normalizado) {
			case "N", "NORTE" -> NORTE;
			case "NE", "NORDESTE" -> NORDESTE;
			case "L", "LESTE", "E", "ESTE" -> LESTE;
			case "SE", "SUDESTE" -> SUDESTE;
			case "S", "SUL" -> SUL;
			case "SO", "SUDOESTE" -> SUDOESTE;
			case "O", "OESTE", "W" -> OESTE;
			case "NO", "NOROESTE" -> NOROESTE;
			default -> throw new IllegalArgumentException("Direção do mapa inválida: " + texto);
		};
	}
}
