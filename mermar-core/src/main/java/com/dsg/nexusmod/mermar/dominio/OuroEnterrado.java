package com.dsg.nexusmod.mermar.dominio;

/**
 * Regras do ouro enterrado (seção 16): depósito no porto de origem, gasto de
 * ouro a bordo ou enterrado nesse porto e pontuação secreta por grupos de 10,
 * limitada a cinco pontos na meta padrão de 10.
 */
public final class OuroEnterrado {

	public static final int OURO_POR_PONTO = 10;
	public static final int PONTOS_POR_GRUPO = OURO_POR_PONTO;
	public static final int LIMITE_PONTOS_SECRETOS = 5;
	public static final int MAX_PONTOS_SECRETOS = LIMITE_PONTOS_SECRETOS;
	public static final int META_PADRAO = 10;

	/** Resultado de um gasto que pode consumir ouro a bordo e/ou enterrado. */
	/**
	 * Resultado de um gasto que pode consumir ouro a bordo e/ou enterrado.
	 *
	 * @param ouroABordoRestante ouro a bordo após o gasto
	 * @param ouroEnterradoRestante ouro enterrado após o gasto
	 * @param usadoABordo ouro a bordo efetivamente consumido
	 * @param usadoEnterrado ouro enterrado efetivamente consumido
	 */
	public record Gasto(int ouroABordoRestante, int ouroEnterradoRestante, int usadoABordo, int usadoEnterrado) {

		/** Total consumido (a bordo + enterrado). */
		public int totalUsado() {
			return usadoABordo + usadoEnterrado;
		}

		/** Indica se o gasto consumiu ouro enterrado. */
		public boolean usouOuroEnterrado() {
			return usadoEnterrado > 0;
		}
	}

	private OuroEnterrado() {
	}

	/** Cada grupo completo de 10 ouros enterrados vale 1 ponto secreto, até 5. */
	public static int pontosSecretos(int ouroEnterrado) {
		int enterrado = Math.max(0, ouroEnterrado);
		return Math.min(LIMITE_PONTOS_SECRETOS, enterrado / PONTOS_POR_GRUPO);
	}

	/** Alias descritivo para o cálculo de pontuação secreta. */
	public static int pontosSecretosPorOuro(int ouroEnterrado) {
		return pontosSecretos(ouroEnterrado);
	}

	/** Só é possível enterrar ouro quando o jogador está no próprio porto de origem. */
	public static boolean podeEnterrar(boolean noPortoOrigem) {
		return noPortoOrigem;
	}

	/** Delega a decisão de enterro à política padrão de ouro enterrado. */
	public static boolean podeEnterrar(String portoAtual, String portoOrigem) {
		return PoliticaOuroEnterrado.PADRAO.permiteEnterro(portoAtual, portoOrigem);
	}

	/** Consulta o uso de ouro enterrado para gasto genérico ({@link TipoGastoOuro#OUTRO}). */
	public static boolean podeUsarOuroEnterrado(String portoAtual, String portoOrigem) {
		return podeUsarOuroEnterrado(portoAtual, portoOrigem, TipoGastoOuro.OUTRO);
	}

	/** Delega a decisão de gasto com ouro enterrado à política padrão, considerando o tipo de gasto. */
	public static boolean podeUsarOuroEnterrado(String portoAtual, String portoOrigem, TipoGastoOuro tipo) {
		return PoliticaOuroEnterrado.PADRAO.permiteGasto(portoAtual, portoOrigem, tipo);
	}

	/**
	 * Gasta até {@code custo} ouros. O ouro enterrado só pode ser usado quando
	 * o jogador está no próprio porto de origem. Com {@code preferirEnterrado}
	 * consome primeiro o ouro enterrado; caso contrário, consome primeiro o ouro
	 * a bordo e recorre ao enterrado apenas para o restante.
	 *
	 * @throws IllegalArgumentException quando há valores negativos ou ouro insuficiente
	 */
	public static Gasto gastar(int ouroABordo, int ouroEnterrado, int custo, boolean podeUsarEnterrado,
			boolean preferirEnterrado) {
		if (ouroABordo < 0 || ouroEnterrado < 0 || custo < 0) {
			throw new IllegalArgumentException("Valores de gasto não podem ser negativos");
		}
		int aBordo = ouroABordo;
		int enterrado = ouroEnterrado;
		int disponivel = aBordo + (podeUsarEnterrado ? enterrado : 0);
		if (custo > disponivel) {
			throw new IllegalArgumentException("Ouro insuficiente: custo " + custo + ", disponível " + disponivel);
		}
		int usadoABordo = 0;
		int usadoEnterrado = 0;
		if (preferirEnterrado && podeUsarEnterrado) {
			usadoEnterrado = Math.min(custo, enterrado);
			enterrado -= usadoEnterrado;
			int restante = custo - usadoEnterrado;
			usadoABordo = Math.min(restante, aBordo);
			aBordo -= usadoABordo;
		} else {
			usadoABordo = Math.min(custo, aBordo);
			aBordo -= usadoABordo;
			int restante = custo - usadoABordo;
			if (podeUsarEnterrado) {
				usadoEnterrado = Math.min(restante, enterrado);
				enterrado -= usadoEnterrado;
			}
		}
		if (usadoABordo + usadoEnterrado != custo) {
			throw new IllegalArgumentException("Ouro insuficiente para o gasto de " + custo);
		}
		return new Gasto(aBordo, enterrado, usadoABordo, usadoEnterrado);
	}

	/** Gasta priorizando o ouro a bordo (sem preferência por enterrado). */
	public static Gasto gastar(int ouroABordo, int ouroEnterrado, int custo, boolean podeUsarEnterrado) {
		return gastar(ouroABordo, ouroEnterrado, custo, podeUsarEnterrado, false);
	}

	/** Gasta usando apenas o ouro a bordo (ouro enterrado indisponível). */
	public static Gasto gastar(int ouroABordo, int ouroEnterrado, int custo) {
		return gastar(ouroABordo, ouroEnterrado, custo, false, false);
	}
}
