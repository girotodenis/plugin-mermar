package com.dsg.nexusmod.mermar.aplicacao.caso;

import java.util.Objects;

import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;
import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.valor.CapitaoId;
import com.dsg.nexusmod.mermar.dominio.valor.EventoId;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;

/**
 * Casos de uso de preparação, draft de capitães e sucessão. Cada operação
 * apenas monta a intenção correspondente e delega ao executor autoritativo,
 * que valida se o jogador está aguardando escolha e se a emissão é permitida.
 */
public final class CasoUsoPreparacaoPartida {

	private final CasoUsoComandosPartida comandos;

	public CasoUsoPreparacaoPartida(CasoUsoComandosPartida comandos) {
		this.comandos = Objects.requireNonNull(comandos, "comandos são obrigatórios");
	}

	/** Escolha de embarcação sem capitão explícito (modo secreto/lote). */
	public ResultadoJogo escolherNavio(String jogadorId, long sequencia, TipoNavio navio) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.escolherNavio(navio));
	}

	public ResultadoJogo escolherNavio(JogadorId jogadorId, long sequencia, TipoNavio navio) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return escolherNavio(jogadorId.value(), sequencia, navio);
	}

	/** Escolha de embarcação com capitão do lote (modo {@code LOTE_ESCOLHA}). */
	public ResultadoJogo escolherNavio(String jogadorId, long sequencia, String capitaoId, TipoNavio navio) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.escolherNavio(capitaoId, navio));
	}

	public ResultadoJogo escolherNavio(JogadorId jogadorId, long sequencia, CapitaoId capitaoId,
			TipoNavio navio) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		Objects.requireNonNull(capitaoId, "capitão é obrigatório");
		return escolherNavio(jogadorId.value(), sequencia, capitaoId.value(), navio);
	}

	/** Seleciona capitão da mão atual do Card Drafting. */
	public ResultadoJogo escolherCapitaoDraft(String jogadorId, long sequencia, String capitaoId) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.escolherCapitaoDraft(capitaoId));
	}

	public ResultadoJogo escolherCapitaoDraft(JogadorId jogadorId, long sequencia, CapitaoId capitaoId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		Objects.requireNonNull(capitaoId, "capitão é obrigatório");
		return escolherCapitaoDraft(jogadorId.value(), sequencia, capitaoId.value());
	}

	/** Escolha de capitão e embarcação quando o capitão atual precisa ser sucedido. */
	public ResultadoJogo escolherSucessor(String jogadorId, long sequencia, String capitaoId, TipoNavio navio) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.escolherSucessor(capitaoId, navio));
	}

	public ResultadoJogo escolherSucessor(JogadorId jogadorId, long sequencia, CapitaoId capitaoId,
			TipoNavio navio) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		Objects.requireNonNull(capitaoId, "capitão é obrigatório");
		return escolherSucessor(jogadorId.value(), sequencia, capitaoId.value(), navio);
	}

	/** Escolhe o evento da rodada entre as opções sorteadas. */
	public ResultadoJogo escolherEvento(String jogadorId, long sequencia, String eventoId) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.escolherEvento(eventoId));
	}

	public ResultadoJogo escolherEvento(JogadorId jogadorId, long sequencia, EventoId eventoId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		Objects.requireNonNull(eventoId, "evento é obrigatório");
		return escolherEvento(jogadorId.value(), sequencia, eventoId.value());
	}
}
