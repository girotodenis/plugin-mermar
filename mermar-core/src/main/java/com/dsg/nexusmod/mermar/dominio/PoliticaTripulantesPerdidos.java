package com.dsg.nexusmod.mermar.dominio;

/**
 * Ponto único de decisão do IM-11: se as vagas abertas após a troca por navio
 * menor continuam disponíveis para recrutamento. O padrão preserva a regra
 * atual (vagas abertas) até a decisão.
 */
public enum PoliticaTripulantesPerdidos {
	/** Vagas abertas após a troca permanecem disponíveis para recrutamento. */
	VAGAS_ABERTAS_PARA_RECRUTAMENTO(true),
	/** A perda de tripulação bloqueia novo recrutamento (regra pendente). */
	PERDA_BLOQUEIA_RECRUTAMENTO(false);

	public static final PoliticaTripulantesPerdidos PADRAO = VAGAS_ABERTAS_PARA_RECRUTAMENTO;

	private final boolean permitePreencherVagas;

	PoliticaTripulantesPerdidos(boolean permitePreencherVagas) {
		this.permitePreencherVagas = permitePreencherVagas;
	}

	/** Indica se vagas abertas podem ser preenchidas por recrutamento. */
	public boolean permitePreencherVagas() {
		return permitePreencherVagas;
	}

	/** Vagas disponíveis (capacidade - tripulação atual, saturando em 0); 0 se o recrutamento está bloqueado. */
	public int vagasDisponiveis(int capacidade, int tripulacaoAtual) {
		if (!permitePreencherVagas) {
			return 0;
		}
		return Math.max(0, capacidade - Math.max(0, tripulacaoAtual));
	}
}
