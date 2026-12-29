package com.dsg.nexusmod.mermar.aplicacao.caso;

import java.util.List;
import java.util.Objects;

import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.dominio.Combate;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;

/**
 * Casos de uso de combate: declarações pela decisão pendente e início de combates.
 * Declarações passam pela resolução de decisão (com sequência); os métodos de
 * início invocam diretamente a máquina autoritativa do agregado para casos
 * internos/automáticos, não sendo comandos de jogador.
 */
public final class CasoUsoCombatePartida {

	private final CasoUsoComandosPartida comandos;
	private final CasoUsoDecisaoPartida decisoes;

	public CasoUsoCombatePartida(CasoUsoComandosPartida comandos, CasoUsoDecisaoPartida decisoes) {
		this.comandos = Objects.requireNonNull(comandos, "comandos são obrigatórios");
		this.decisoes = Objects.requireNonNull(decisoes, "decisões são obrigatórias");
	}

	/** Declara ação de combate resolvendo a decisão pendente correspondente. */
	public ResultadoJogo declararCombate(String jogadorId, long sequencia, String decisaoId, String opcao) {
		return decisoes.resolverDecisao(jogadorId, sequencia, decisaoId, opcao);
	}

	/** Declaração de combate com índices de dados selecionados. */
	public ResultadoJogo declararCombate(String jogadorId, long sequencia, String decisaoId, String opcao,
			List<Integer> dados) {
		return decisoes.resolverDecisao(jogadorId, sequencia, decisaoId, opcao, dados);
	}

	/** Inicia combate naval entre dois participantes (jogadores ou NPC) na autoridade. */
	public Combate iniciarCombateNaval(String agressorId, String defensorId) {
		return comandos.partida().iniciarCombateNaval(agressorId, defensorId);
	}

	/** Sobrecarga tipada (D-022); delega à fachada String. */
	public Combate iniciarCombateNaval(JogadorId agressorId, JogadorId defensorId) {
		Objects.requireNonNull(agressorId, "agressor é obrigatório");
		Objects.requireNonNull(defensorId, "defensor é obrigatório");
		return iniciarCombateNaval(agressorId.value(), defensorId.value());
	}

	/** Inicia combate (entrada genérica que seleciona a modalidade no agregado). */
	public Combate iniciarCombate(String agressorId, String defensorId) {
		return comandos.partida().iniciarCombate(agressorId, defensorId);
	}

	/** Sobrecarga tipada (D-022); delega à fachada String. */
	public Combate iniciarCombate(JogadorId agressorId, JogadorId defensorId) {
		Objects.requireNonNull(agressorId, "agressor é obrigatório");
		Objects.requireNonNull(defensorId, "defensor é obrigatório");
		return iniciarCombate(agressorId.value(), defensorId.value());
	}
}
