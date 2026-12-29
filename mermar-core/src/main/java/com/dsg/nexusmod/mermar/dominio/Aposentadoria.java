package com.dsg.nexusmod.mermar.dominio;

/**
 * Condições de aposentadoria (seção 15.2): apenas no início do turno, em um
 * porto confirmado e antes de qualquer ação.
 */
public final class Aposentadoria {

	private Aposentadoria() {
	}

	/**
	 * Avalia se a aposentadoria é permitida no estado informado: exige turno
	 * ativo, porto confirmado, nenhuma ação tomada no turno e nenhuma decisão
	 * pendente.
	 *
	 * @param turnoAtivo se é o turno do jogador
	 * @param emPortoConfirmado se o jogador está em porto confirmado
	 * @param jaAgiu se o jogador já realizou ação neste turno
	 * @param decisaoPendente se há decisão pendente aguardando resolução
	 * @return {@code true} quando a aposentadoria é permitida
	 */
	public static boolean permitida(boolean turnoAtivo, boolean emPortoConfirmado, boolean jaAgiu,
			boolean decisaoPendente) {
		return turnoAtivo && emPortoConfirmado && !jaAgiu && !decisaoPendente;
	}

	/** Aposentadoria nunca é permitida no mar (regra fixa da seção 15.2). */
	public static boolean permitidaNoMar() {
		return false;
	}

	/** Aposentadoria nunca é permitida depois de o jogador já ter agido no turno. */
	public static boolean permitidaAposAgir() {
		return false;
	}
}
