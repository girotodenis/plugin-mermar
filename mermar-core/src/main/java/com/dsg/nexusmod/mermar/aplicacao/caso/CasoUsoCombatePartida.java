package com.dsg.nexusmod.mermar.aplicacao.caso;

import java.util.List;
import java.util.Objects;

import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.dominio.Combate;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;

/** Casos de uso de combate: declarações pela decisão pendente e início de combates. */
public final class CasoUsoCombatePartida {

	private final CasoUsoComandosPartida comandos;
	private final CasoUsoDecisaoPartida decisoes;

	public CasoUsoCombatePartida(CasoUsoComandosPartida comandos, CasoUsoDecisaoPartida decisoes) {
		this.comandos = Objects.requireNonNull(comandos, "comandos são obrigatórios");
		this.decisoes = Objects.requireNonNull(decisoes, "decisões são obrigatórias");
	}

	public ResultadoJogo declararCombate(String jogadorId, long sequencia, String decisaoId, String opcao) {
		return decisoes.resolverDecisao(jogadorId, sequencia, decisaoId, opcao);
	}

	public ResultadoJogo declararCombate(String jogadorId, long sequencia, String decisaoId, String opcao,
			List<Integer> dados) {
		return decisoes.resolverDecisao(jogadorId, sequencia, decisaoId, opcao, dados);
	}

	public Combate iniciarCombateNaval(String agressorId, String defensorId) {
		return comandos.partida().iniciarCombateNaval(agressorId, defensorId);
	}

	public Combate iniciarCombateNaval(JogadorId agressorId, JogadorId defensorId) {
		Objects.requireNonNull(agressorId, "agressor é obrigatório");
		Objects.requireNonNull(defensorId, "defensor é obrigatório");
		return iniciarCombateNaval(agressorId.value(), defensorId.value());
	}

	public Combate iniciarCombate(String agressorId, String defensorId) {
		return comandos.partida().iniciarCombate(agressorId, defensorId);
	}

	public Combate iniciarCombate(JogadorId agressorId, JogadorId defensorId) {
		Objects.requireNonNull(agressorId, "agressor é obrigatório");
		Objects.requireNonNull(defensorId, "defensor é obrigatório");
		return iniciarCombate(agressorId.value(), defensorId.value());
	}
}
