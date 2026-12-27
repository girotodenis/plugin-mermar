package com.dsg.nexusmod.mermar.dominio;

import java.util.Locale;

/** Direções cardeais do tabuleiro, com alternativa no sentido horário. */
public enum Direcao {
	NORTE('N'),
	LESTE('L'),
	SUL('S'),
	OESTE('O');

	private final char letra;

	Direcao(char letra) {
		this.letra = letra;
	}

	public char letra() {
		return letra;
	}

	/** Próxima direção no sentido horário (N → L → S → O → N). */
	public Direcao horaria() {
		return values()[(ordinal() + 1) % values().length];
	}

	/**
	 * Converte texto (letra ou nome, case-insensitive; aceita {@code E}/{@code W})
	 * na direção correspondente.
	 *
	 * @param texto direção textual
	 * @return a direção correspondente
	 * @throws IllegalArgumentException quando o texto é vazio ou inválido
	 */
	public static Direcao de(String texto) {
		if (texto == null || texto.isBlank()) {
			throw new IllegalArgumentException("Direção é obrigatória");
		}
		String normalizado = texto.trim().toUpperCase(Locale.ROOT);
		return switch (normalizado) {
			case "N", "NORTE" -> NORTE;
			case "L", "LESTE", "E" -> LESTE;
			case "S", "SUL" -> SUL;
			case "O", "OESTE", "W" -> OESTE;
			default -> throw new IllegalArgumentException("Direção inválida: " + texto);
		};
	}
}
