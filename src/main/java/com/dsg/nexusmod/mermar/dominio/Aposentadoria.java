package com.dsg.nexusmod.mermar.dominio;

/**
 * Condições de aposentadoria (seção 15.2): apenas no início do turno, em um
 * porto confirmado e antes de qualquer ação.
 */
public final class Aposentadoria {

	private Aposentadoria() {
	}

	public static boolean permitida(boolean turnoAtivo, boolean emPortoConfirmado, boolean jaAgiu,
			boolean decisaoPendente) {
		return turnoAtivo && emPortoConfirmado && !jaAgiu && !decisaoPendente;
	}

	public static boolean permitidaNoMar() {
		return false;
	}

	public static boolean permitidaAposAgir() {
		return false;
	}
}
