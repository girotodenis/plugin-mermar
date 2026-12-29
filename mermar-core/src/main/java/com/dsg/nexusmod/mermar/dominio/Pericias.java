package com.dsg.nexusmod.mermar.dominio;

import java.util.Objects;

/**
 * Valores das quatro perícias de um capitão. Cada valor fica entre 0 e 5,
 * sendo 0 o marcador de valor ainda não conferido em registros placeholder.
 */
public record Pericias(int navegacao, int rastrear, int lideranca, int influencia) {

	public static final int VALOR_MAXIMO = 5;

	public Pericias {
		validar("navegação", navegacao);
		validar("rastrear", rastrear);
		validar("liderança", lideranca);
		validar("influência", influencia);
	}

	/** Perícias compradas com todos os valores 0 (não conferidos). */
	public static Pericias desconhecidas() {
		return new Pericias(0, 0, 0, 0);
	}

	/** Valor da perícia informada. */
	public int valor(Pericia pericia) {
		Objects.requireNonNull(pericia, "perícia é obrigatória");
		return switch (pericia) {
			case NAVEGACAO -> navegacao;
			case RASTREAR -> rastrear;
			case LIDERANCA -> lideranca;
			case INFLUENCIA -> influencia;
		};
	}

	private static void validar(String nome, int valor) {
		if (valor < 0 || valor > VALOR_MAXIMO) {
			throw new IllegalArgumentException(
					"Valor de " + nome + " deve estar entre 0 e " + VALOR_MAXIMO + ": " + valor);
		}
	}
}
