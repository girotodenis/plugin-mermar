package com.dsg.nexusmod.mermar.dominio;

/**
 * Regras de sucessão de capitão (seção 15): morte e aposentadoria preparam
 * novo capitão, navio, carta inicial e ouro conforme o ouro enterrado.
 */
public final class Sucessao {

	public enum Motivo {
		MORTE, APOSENTADORIA
	}

	/**
	 * Regra do ouro inicial na sucessão: até 9 enterrados, o jogador recebe 10
	 * ouros a bordo (pegando o enterrado e recebendo a diferença); com 10 ou
	 * mais enterrados, não recebe os 10 iniciais.
	 */
	public record OuroInicial(int ouroABordo, int ouroEnterradoRestante) {
	}

	public static final int OURO_INICIAL = 10;

	private Sucessao() {
	}

	public static OuroInicial ouroInicial(int ouroEnterrado) {
		int enterrado = Math.max(0, ouroEnterrado);
		if (enterrado < OURO_INICIAL) {
			return new OuroInicial(OURO_INICIAL, 0);
		}
		return new OuroInicial(0, enterrado);
	}

	/** Se houver NPC pirata na zona de origem do capitão sorteado, pode-se sortear outro. */
	public static boolean podeSortearOutroPorNpcPirata() {
		return true;
	}
}
