package com.dsg.nexusmod.mermar.aplicacao.caso;

import java.util.List;
import java.util.Objects;

import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;
import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.dominio.valor.DecisaoId;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;

/**
 * Casos de uso de resolução de decisões pendentes e confirmação de resumo.
 * Delegam ao executor autoritativo, que valida se a decisão pertence ao
 * jogador, se está ainda pendente e se a opção/dados são aceitos.
 */
public final class CasoUsoDecisaoPartida {

	private final CasoUsoComandosPartida comandos;

	public CasoUsoDecisaoPartida(CasoUsoComandosPartida comandos) {
		this.comandos = Objects.requireNonNull(comandos, "comandos são obrigatórios");
	}

	/** Confirma o resumo de início de turno exibido ao jogador. */
	public ResultadoJogo confirmarResumo(String jogadorId, long sequencia, String resumoId) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.confirmarResumo(resumoId));
	}

	/** Resolve a decisão pendente sem dados de rolagem/seleção. */
	public ResultadoJogo resolverDecisao(String jogadorId, long sequencia, String decisaoId, String opcao) {
		return resolverDecisao(jogadorId, sequencia, decisaoId, opcao, List.of());
	}

	/** Resolve a decisão pendente informando opção e índices de dados escolhidos. */
	public ResultadoJogo resolverDecisao(String jogadorId, long sequencia, String decisaoId, String opcao,
			List<Integer> dados) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.resolverDecisao(decisaoId, opcao, dados));
	}

	public ResultadoJogo resolverDecisao(JogadorId jogadorId, long sequencia, DecisaoId decisaoId, String opcao) {
		return resolverDecisao(jogadorId, sequencia, decisaoId, opcao, List.of());
	}

	public ResultadoJogo resolverDecisao(JogadorId jogadorId, long sequencia, DecisaoId decisaoId, String opcao,
			List<Integer> dados) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		Objects.requireNonNull(decisaoId, "decisão é obrigatória");
		return resolverDecisao(jogadorId.value(), sequencia, decisaoId.value(), opcao, dados);
	}
}
