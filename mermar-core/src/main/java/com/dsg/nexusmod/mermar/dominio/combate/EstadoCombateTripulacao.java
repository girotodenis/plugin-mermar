package com.dsg.nexusmod.mermar.dominio.combate;

import java.util.ArrayList;
import java.util.List;

import com.dsg.nexusmod.mermar.dominio.Tripulacao;

/**
 * Holder mutável do estado de execução do combate de tripulação/abordagem
 * extraído de {@code Partida}: combate atual (exposto na visão pública) e
 * histórico. Uso interno de {@code Partida}, sempre sob o lock do agregado.
 */
public final class EstadoCombateTripulacao {

	private Tripulacao atual;
	private final List<Tripulacao> historico = new ArrayList<>();

	public Tripulacao atual() {
		return atual;
	}

	public void registrar(Tripulacao tripulacao) {
		historico.add(tripulacao);
		atual = tripulacao;
	}

	public void limparAtual() {
		atual = null;
	}

	public List<Tripulacao> historico() {
		return List.copyOf(historico);
	}
}
