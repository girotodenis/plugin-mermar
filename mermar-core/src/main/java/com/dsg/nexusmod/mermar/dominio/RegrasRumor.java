package com.dsg.nexusmod.mermar.dominio;

/** Regras autoritativas compartilhadas da atividade de rumor. */
public final class RegrasRumor {

	public static final int CUSTO_RUMOR = 2;

	private RegrasRumor() {
	}

	public static int custoObterRumor(boolean abandonado, boolean muitasBruxas, boolean zonaCuracao) {
		return abandonado || muitasBruxas || zonaCuracao ? 0 : CUSTO_RUMOR;
	}
}
