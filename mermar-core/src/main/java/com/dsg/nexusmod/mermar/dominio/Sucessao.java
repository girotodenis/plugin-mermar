package com.dsg.nexusmod.mermar.dominio;

/**
 * Regras de sucessão de capitão (seção 15): morte e aposentadoria preparam
 * novo capitão, navio, carta inicial e ouro conforme o ouro enterrado.
 */
public final class Sucessao {

	/** Causa do sucessão que prepara o novo capitão. */
	public enum Motivo {
		/** Morte do capitão em combate ou evento. */
		MORTE,
		/** Aposentadoria voluntária no início do turno. */
		APOSENTADORIA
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

	/**
	 * Calcula o ouro inicial do novo capitão conforme o ouro enterrado: com menos
	 * de 10 enterrados, o jogador recebe 10 ouros a bordo (consumindo o
	 * enterrado); com 10 ou mais, recebe apenas o enterrado restante e nenhum
	 * ouro a bordo.
	 */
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
