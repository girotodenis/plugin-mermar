package com.dsg.nexusmod.mermar.dominio;

/**
 * Ponto único de decisão do IM-11: se as vagas abertas após a troca por navio
 * menor continuam disponíveis para recrutamento. O padrão preserva a regra
 * atual (vagas abertas) até a decisão.
 */
public enum PoliticaTripulantesPerdidos {
	VAGAS_ABERTAS_PARA_RECRUTAMENTO(true),
	PERDA_BLOQUEIA_RECRUTAMENTO(false);

	public static final PoliticaTripulantesPerdidos PADRAO = VAGAS_ABERTAS_PARA_RECRUTAMENTO;

	private final boolean permitePreencherVagas;

	PoliticaTripulantesPerdidos(boolean permitePreencherVagas) {
		this.permitePreencherVagas = permitePreencherVagas;
	}

	public boolean permitePreencherVagas() {
		return permitePreencherVagas;
	}

	public int vagasDisponiveis(int capacidade, int tripulacaoAtual) {
		if (!permitePreencherVagas) {
			return 0;
		}
		return Math.max(0, capacidade - Math.max(0, tripulacaoAtual));
	}
}
