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
	public record Gasto(int ouroABordoRestante, int ouroEnterradoRestante, int usadoABordo, int usadoEnterrado) {

		public int totalUsado() {
			return usadoABordo + usadoEnterrado;
		}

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

	public static boolean podeEnterrar(boolean noPortoOrigem) {
		return noPortoOrigem;
	}

	public static boolean podeEnterrar(String portoAtual, String portoOrigem) {
		return PoliticaOuroEnterrado.PADRAO.permiteEnterro(portoAtual, portoOrigem);
	}

	public static boolean podeUsarOuroEnterrado(String portoAtual, String portoOrigem) {
		return podeUsarOuroEnterrado(portoAtual, portoOrigem, TipoGastoOuro.OUTRO);
	}

	public static boolean podeUsarOuroEnterrado(String portoAtual, String portoOrigem, TipoGastoOuro tipo) {
		return PoliticaOuroEnterrado.PADRAO.permiteGasto(portoAtual, portoOrigem, tipo);
	}

	/**
	 * Gasta até {@code custo} ouros. O ouro enterrado só pode ser usado quando
	 * o jogador está no próprio porto de origem.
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

	public static Gasto gastar(int ouroABordo, int ouroEnterrado, int custo, boolean podeUsarEnterrado) {
		return gastar(ouroABordo, ouroEnterrado, custo, podeUsarEnterrado, false);
	}

	public static Gasto gastar(int ouroABordo, int ouroEnterrado, int custo) {
		return gastar(ouroABordo, ouroEnterrado, custo, false, false);
	}
}
