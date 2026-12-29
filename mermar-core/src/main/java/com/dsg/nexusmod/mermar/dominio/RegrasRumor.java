package com.dsg.nexusmod.mermar.dominio;

/** Regras autoritativas compartilhadas da atividade de rumor. */
public final class RegrasRumor {

	public static final int CUSTO_RUMOR = 2;

	private RegrasRumor() {
	}

	/**
	 * Custo da atividade de rumor: 0 nas condições especiais (abandonado, muitas
	 * bruxas ou zona Curaçao); caso contrário, {@link #CUSTO_RUMOR}.
	 */
	public static int custoObterRumor(boolean abandonado, boolean muitasBruxas, boolean zonaCuracao) {
		return abandonado || muitasBruxas || zonaCuracao ? 0 : CUSTO_RUMOR;
	}
}
