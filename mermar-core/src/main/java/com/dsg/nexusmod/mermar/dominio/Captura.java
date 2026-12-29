package com.dsg.nexusmod.mermar.dominio;

import java.util.Map;
import java.util.Objects;

/**
 * Regras de captura de navio após vitória em combate de tripulação (seção
 * 14.3): o vencedor abandona sua embarcação e reivindica a do adversário,
 * limitando carga e tripulação e sem transferir modificações.
 */
public final class Captura {

	private Captura() {
	}

	/**
	 * O navio adversário só pode ser reivindicado quando a vitória veio de
	 * abordagem (combate de tripulação) e o navio capturado não teve o casco
	 * destruído.
	 *
	 * @param vitoriaPorAbordagem se o vencedor venceu por abordagem
	 * @param cascoDestruido se o casco do navio capturado foi destruído
	 * @return {@code true} quando a captura é permitida
	 */
	public static boolean podeReivindicar(boolean vitoriaPorAbordagem, boolean cascoDestruido) {
		return vitoriaPorAbordagem && !cascoDestruido;
	}

	/** Modificações nunca são transferidas para o navio capturado (regra fixa da seção 14.3). */
	public static boolean modificacoesTransferem() {
		return false;
	}

	/** O jogador nunca controla dois navios: a captura substitui a embarcação atual. */
	public static Navio novoNavioDoVencedor(String vencedorId, Navio capturado) {
		Objects.requireNonNull(vencedorId, "vencedor é obrigatório");
		Objects.requireNonNull(capturado, "navio capturado é obrigatório");
		if (vencedorId.isBlank()) {
			throw new IllegalArgumentException("vencedor é obrigatório");
		}
		return new Navio("NAVIO-" + vencedorId, capturado.tipo(), capturado.rigidez(), capturado.carga(),
				capturado.tripulacao(), capturado.canhoes(), capturado.manobrabilidade(), capturado.placeholder(),
				capturado.miniaturas());
	}

	/**
	 * Tripulação transferida ao navio capturado: limitada ao valor atual do
	 * vencedor (nunca negativo) e à capacidade de tripulação do navio capturado.
	 *
	 * @param tripulacaoAtualVencedor tripulação restante do vencedor
	 * @param navio navio capturado
	 * @return quantidade de tripulantes transferida
	 */
	public static int tripulacaoTransferida(int tripulacaoAtualVencedor, Navio capturado) {
		Objects.requireNonNull(capturado, "navio capturado é obrigatório");
		return Math.min(Math.max(0, tripulacaoAtualVencedor), capturado.tripulacao());
	}

	/**
	 * Capacidade de carga útil do navio capturado, descontando o dano acumulado
	 * no local de impacto {@link LocalImpacto#CARGA} (saturado em zero).
	 *
	 * @param navio navio em análise
	 * @param danosNavio danos por local de impacto, ou {@code null}
	 * @return capacidade de carga não negativa
	 */
	public static int capacidadeCarga(Navio navio, Map<LocalImpacto, Integer> danosNavio) {
		Objects.requireNonNull(navio, "navio é obrigatório");
		int danoCarga = danosNavio == null ? 0 : danosNavio.getOrDefault(LocalImpacto.CARGA, 0);
		return Math.max(0, navio.carga() - danoCarga);
	}
}
