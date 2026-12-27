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

	/**
	 * Indica se o abordador continua apto após os tiros devidos da transição:
	 * apenas a destruição do casco o elimina.
	 *
	 * @param cascoDestruido indica se o casco do abordador foi destruído
	 * @return {@code true} quando o casco permanece intacto
	 */
	public static boolean abordadorSobreviveAosTiros(boolean cascoDestruido) {
		return !cascoDestruido;
	}

	/**
	 * Verifica se o abordador ficou sem tripulação (limite inferior 0).
	 *
	 * @param tripulacaoAtual tripulação restante do abordador
	 * @return {@code true} quando a tripulação é zero ou negativa
	 */
	public static boolean abordadorPerdeuTripulacao(int tripulacaoAtual) {
		return tripulacaoAtual <= 0;
	}

	/**
	 * A batalha naval prossegue quando o abordador não afundou e perdeu toda a
	 * tripulação (a abordagem não pode acontecer, mas o navio ainda luta).
	 *
	 * @param cascoDestruido indica se o casco do abordador foi destruído
	 * @param tripulacaoAbordador tripulação restante do abordador
	 * @return {@code true} quando a batalha naval deve continuar
	 */
	public static boolean batalhaNavalContinua(boolean cascoDestruido, int tripulacaoAbordador) {
		return !cascoDestruido && tripulacaoAbordador <= 0;
	}

	/**
	 * Só inicia o combate de tripulação quando o abordador sobreviveu aos tiros e
	 * ainda possui ao menos um tripulante.
	 *
	 * @param cascoDestruido indica se o casco do abordador foi destruído
	 * @param tripulacaoAbordador tripulação restante do abordador
	 * @return {@code true} quando o combate de tripulação pode começar
	 */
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
