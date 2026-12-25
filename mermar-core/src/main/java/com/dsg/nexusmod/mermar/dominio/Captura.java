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

	public static boolean podeReivindicar(boolean vitoriaPorAbordagem, boolean cascoDestruido) {
		return vitoriaPorAbordagem && !cascoDestruido;
	}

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

	public static int tripulacaoTransferida(int tripulacaoAtualVencedor, Navio capturado) {
		Objects.requireNonNull(capturado, "navio capturado é obrigatório");
		return Math.min(Math.max(0, tripulacaoAtualVencedor), capturado.tripulacao());
	}

	public static int capacidadeCarga(Navio navio, Map<LocalImpacto, Integer> danosNavio) {
		Objects.requireNonNull(navio, "navio é obrigatório");
		int danoCarga = danosNavio == null ? 0 : danosNavio.getOrDefault(LocalImpacto.CARGA, 0);
		return Math.max(0, navio.carga() - danoCarga);
	}
}
