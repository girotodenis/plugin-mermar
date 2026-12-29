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
	private final Set<String> especialistasImpactoUsados = new LinkedHashSet<>();

	public Tripulacao atual() {
		return atual;
	}

	public void registrar(Tripulacao tripulacao) {
		limparEspecialistasDaRodada();
		limparEspecialistasImpactoUsados();
		historico.add(tripulacao);
		atual = tripulacao;
	}

	public void limparAtual() {
		limparEspecialistasDaRodada();
		limparEspecialistasImpactoUsados();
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

	/** Indica se o participante já usou nesta batalha o especialista de cancelamento de impacto na tripulação. */
	public boolean especialistaImpactoUsado(String participanteId) {
		return participanteId != null && especialistasImpactoUsados.contains(participanteId);
	}

	/** Marca o uso por batalha do especialista de cancelamento de impacto na tripulação. */
	public void marcarEspecialistaImpactoUsado(String participanteId) {
		if (participanteId != null) {
			especialistasImpactoUsados.add(participanteId);
		}
	}

	/** Limpa o uso por batalha dos especialistas de cancelamento de impacto na tripulação. */
	public void limparEspecialistasImpactoUsados() {
		especialistasImpactoUsados.clear();
	}
}
