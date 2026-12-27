package com.dsg.nexusmod.mermar.dominio.combate;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.Tripulacao;

/**
 * Holder mutável do estado de execução do combate de tripulação/abordagem
 * extraído de {@code Partida}: combate atual (exposto na visão pública),
 * histórico e uso por rodada dos especialistas de repetição de Liderança (ex.:
 * Mestre das armas). Uso interno de {@code Partida}, sempre sob o lock do
 * agregado.
 */
public final class EstadoCombateTripulacao {

	private Tripulacao atual;
	private final List<Tripulacao> historico = new ArrayList<>();
	private final Set<String> especialistasRerrolaramNaRodada = new LinkedHashSet<>();

	public Tripulacao atual() {
		return atual;
	}

	public void registrar(Tripulacao tripulacao) {
		limparEspecialistasDaRodada();
		historico.add(tripulacao);
		atual = tripulacao;
	}

	public void limparAtual() {
		limparEspecialistasDaRodada();
		atual = null;
	}

	public List<Tripulacao> historico() {
		return List.copyOf(historico);
	}

	/** Indica se o participante já usou o especialista de Liderança nesta rodada. */
	public boolean especialistaRerrolouNaRodada(String participanteId) {
		return participanteId != null && especialistasRerrolaramNaRodada.contains(participanteId);
	}

	/** Marca o uso por rodada do especialista de Liderança do participante. */
	public void marcarEspecialistaRerrolouNaRodada(String participanteId) {
		if (participanteId != null) {
			especialistasRerrolaramNaRodada.add(participanteId);
		}
	}

	/** Limpa o uso por rodada dos especialistas de Liderança. */
	public void limparEspecialistasDaRodada() {
		especialistasRerrolaramNaRodada.clear();
	}
}
