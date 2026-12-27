package com.dsg.nexusmod.mermar.dominio;

import java.util.Objects;

/**
 * Embarcação e seus valores atuais. Os valores sujeitos ao limite geral ficam
 * entre 0 e 5; em registros placeholder, 0 indica valor ainda não conferido.
 */
public record Navio(String id, TipoNavio tipo, int rigidez, int carga, int tripulacao, int canhoes,
		int manobrabilidade, boolean placeholder, Integer miniaturas) {

	public static final int VALOR_MAXIMO = 5;

	public Navio {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("id do navio é obrigatório");
		}
		Objects.requireNonNull(tipo, "tipo do navio é obrigatório");
		// Limite geral 0..5: 0 é aceito como marcador de valor ainda não conferido
		// em registros placeholder.
		validar("rigidez", rigidez);
		validar("carga", carga);
		validar("tripulação", tripulacao);
		validar("canhões", canhoes);
		validar("manobrabilidade", manobrabilidade);
		if (miniaturas != null && miniaturas < 0) {
			throw new IllegalArgumentException("Quantidade de miniaturas não pode ser negativa: " + miniaturas);
		}
	}

	/** Construtor de conveniência sem a quantidade de miniaturas. */
	public Navio(String id, TipoNavio tipo, int rigidez, int carga, int tripulacao, int canhoes,
			int manobrabilidade, boolean placeholder) {
		this(id, tipo, rigidez, carga, tripulacao, canhoes, manobrabilidade, placeholder, null);
	}

	/**
	 * Indica se os atributos transcritos formam um perfil completo (1 a
	 * {@link #VALOR_MAXIMO}) que pode ser usado provisoriamente em partida, mesmo
	 * com o selo placeholder do catálogo. O selo de conferência não é alterado.
	 */
	public boolean atributosProvisoriosAplicaveis() {
		return tipo != TipoNavio.DESCONHECIDO && rigidez > 0 && carga > 0 && tripulacao > 0 && canhoes > 0
				&& manobrabilidade > 0;
	}

	/** Valor inicial do local de impacto derivado dos atributos do navio. */
	public int valorInicial(LocalImpacto local) {
		Objects.requireNonNull(local, "local de impacto é obrigatório");
		return switch (local) {
			case CASCO, MASTROS -> rigidez;
			case CARGA -> carga;
			case TRIPULACAO -> tripulacao;
			case CANHOES -> canhoes;
		};
	}

	private static void validar(String nome, int valor) {
		if (valor < 0 || valor > VALOR_MAXIMO) {
			throw new IllegalArgumentException(
					"Valor de " + nome + " deve estar entre 0 e " + VALOR_MAXIMO + ": " + valor);
		}
	}
}
