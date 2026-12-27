package com.dsg.nexusmod.mermar.dominio.combate;

import java.util.List;

import com.dsg.nexusmod.mermar.dominio.Dado;
import com.dsg.nexusmod.mermar.dominio.TestePericia;

/**
 * Porta de efeitos externos usados pelo fluxo de tripulação/abordagem:
 * tripulação/Liderança dos participantes, dados, registro de testes e
 * eventos, aplicação da tripulação resultante e cartas de glória elegíveis para
 * a janela de rerrolagem de Liderança.
 */
public interface AmbienteCombateTripulacao {

	int tripulacaoAtual(String participanteId);

	int lideranca(String participanteId);

	List<TestePericia.Modificador> modificadoresLideranca(String participanteId);

	String proximoTesteId();

	Dado dado();

	void registrarTestePericia(TestePericia teste);

	void registrarEventoCombate(String atorId, String acao, String detalhe);

	void aplicarTripulacaoAoParticipante(String participanteId, int tripulacaoFinal);

	/**
	 * Indica se o participante é um jogador que pode possuir cartas de glória.
	 * Participantes genéricos/NPC retornam {@code false} por padrão.
	 *
	 * @param participanteId participante do combate de tripulação
	 * @return {@code true} quando o participante é jogador
	 */
	default boolean ehJogador(String participanteId) {
		return false;
	}

	/**
	 * Lista as cartas em mão do jogador elegíveis para repetir dados de
	 * Liderança no combate de tripulação (ex.: Rerrolar combate de tripulação).
	 * Vazio por padrão.
	 *
	 * @param jogadorId jogador dono da mão
	 * @return identificadores das cartas elegíveis
	 */
	default List<String> cartasGloriaRerrolarLideranca(String jogadorId) {
		return List.of();
	}

	/**
	 * Indica se o participante possui especialista com capacidade de repetir 1
	 * dado próprio de Liderança no combate de tripulação (ex.: Mestre das armas).
	 * O uso por rodada é controlado pela máquina em {@code EstadoCombateTripulacao}.
	 * Falso por padrão.
	 *
	 * @param participanteId participante do combate de tripulação
	 * @return {@code true} quando há especialista elegível
	 */
	default boolean podeRerrolarLiderancaEspecialista(String participanteId) {
		return false;
	}
}
