package com.dsg.nexusmod.mermar.dominio;

/**
 * Condições de transição entre a rodada naval e o combate de tripulação
 * (seção 13.4): impactos devidos são aplicados antes; se o abordador afundar,
 * morre; se perder a última tripulação, a batalha naval continua; danos aos
 * mastros após vencer a manobra não desfazem a abordagem por si sós.
 */
public final class Abordagem {

	private Abordagem() {
	}

	public static boolean abordadorSobreviveAosTiros(boolean cascoDestruido) {
		return !cascoDestruido;
	}

	public static boolean abordadorPerdeuTripulacao(int tripulacaoAtual) {
		return tripulacaoAtual <= 0;
	}

	public static boolean batalhaNavalContinua(boolean cascoDestruido, int tripulacaoAbordador) {
		return !cascoDestruido && tripulacaoAbordador <= 0;
	}

	public static boolean podeIniciarCombateTripulacao(boolean cascoDestruido, int tripulacaoAbordador) {
		return !cascoDestruido && tripulacaoAbordador > 0;
	}

	/** Tripulação destruída impede a escolha de abordagem e perde o combate automaticamente. */
	public static boolean tripulacaoDestruidaPerdeAutomaticamente(int tripulacaoAtual) {
		return tripulacaoAtual <= 0;
	}

	/** Danos aos mastros depois de vencer a manobra não cancelam a abordagem. */
	public static boolean mastrosDestruidosCancelamAbordagem() {
		return false;
	}
}
