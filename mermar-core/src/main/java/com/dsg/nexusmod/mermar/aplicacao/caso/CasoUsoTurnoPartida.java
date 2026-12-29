package com.dsg.nexusmod.mermar.aplicacao.caso;

import java.util.Objects;

import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;
import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.valor.EventoId;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;
import com.dsg.nexusmod.mermar.dominio.valor.Ouro;
import com.dsg.nexusmod.mermar.dominio.valor.PortoId;
import com.dsg.nexusmod.mermar.dominio.valor.ZonaId;

/**
 * Casos de uso de turno, movimento, rastreio e encerramento. O agregado decide
 * custo de ação, alcance de destinos, permissão de encerrar o turno e efeitos
 * de saque/perdão/ouro enterrado; os métodos aqui apenas montam as intenções.
 */
public final class CasoUsoTurnoPartida {

	private final CasoUsoComandosPartida comandos;

	public CasoUsoTurnoPartida(CasoUsoComandosPartida comandos) {
		this.comandos = Objects.requireNonNull(comandos, "comandos são obrigatórios");
	}

	/** Move para a zona sem porto. */
	public ResultadoJogo mover(String jogadorId, long sequencia, String zonaId) {
		return mover(jogadorId, sequencia, zonaId, null);
	}

	/** Move para a zona, opcionalmente aportando no porto informado. */
	public ResultadoJogo mover(String jogadorId, long sequencia, String zonaId, String portoId) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.mover(zonaId, portoId));
	}

	/** Sobrecarga tipada (D-022) de movimento. */
	public ResultadoJogo mover(JogadorId jogadorId, long sequencia, ZonaId zonaId) {
		return mover(jogadorId, sequencia, zonaId, null);
	}

	/** Sobrecarga tipada (D-022) de movimento com porto opcional. */
	public ResultadoJogo mover(JogadorId jogadorId, long sequencia, ZonaId zonaId, PortoId portoId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		Objects.requireNonNull(zonaId, "zona é obrigatória");
		return mover(jogadorId.value(), sequencia, zonaId.value(), portoId == null ? null : portoId.value());
	}

	/** Rastreia um alvo (opcional) usando a perícia de rastreio. */
	public ResultadoJogo rastrear(String jogadorId, long sequencia, String alvo) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.rastrear(alvo));
	}

	/** Investiga o rumor indicado (ação RASTREAR com flag de investigação). */
	public ResultadoJogo investigarRumor(String jogadorId, long sequencia, String rumorId) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.investigarRumor(rumorId));
	}

	/** Passa a ação do turno sem executar outra atividade. */
	public ResultadoJogo passar(String jogadorId, long sequencia) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.passar());
	}

	/** Aposenta o capitão atual. */
	public ResultadoJogo aposentar(String jogadorId, long sequencia) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.aposentar());
	}

	/** Declara a vitória; a validação da condição ocorre no agregado. */
	public ResultadoJogo declararVitoria(String jogadorId, long sequencia) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.declararVitoria());
	}

	/** Aplica saque no modo informado (ex.: {@code TUDO}/{@code SELECAO}). */
	public ResultadoJogo aplicarSaque(String jogadorId, long sequencia, String modo) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.aplicarSaque(modo));
	}

	/** Paga perdão/clemência para a nação indicada no evento ativo. */
	public ResultadoJogo pagarPerdao(String jogadorId, long sequencia, String eventoId, Nacao nacao) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.pagarPerdao(eventoId, nacao));
	}

	/** Sobrecarga tipada (D-022) de pagamento de perdão. */
	public ResultadoJogo pagarPerdao(JogadorId jogadorId, long sequencia, EventoId eventoId, Nacao nacao) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		Objects.requireNonNull(eventoId, "evento é obrigatório");
		return pagarPerdao(jogadorId.value(), sequencia, eventoId.value(), nacao);
	}

	/** Enterra quantidade positiva de ouro no porto atual. */
	public ResultadoJogo enterrarOuro(String jogadorId, long sequencia, int quantidade) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.enterrarOuro(quantidade));
	}

	/** Sobrecarga tipada (D-022) de enterro de ouro. */
	public ResultadoJogo enterrarOuro(JogadorId jogadorId, long sequencia, Ouro quantidade) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		Objects.requireNonNull(quantidade, "quantidade é obrigatória");
		return enterrarOuro(jogadorId.value(), sequencia, quantidade.value());
	}
}
