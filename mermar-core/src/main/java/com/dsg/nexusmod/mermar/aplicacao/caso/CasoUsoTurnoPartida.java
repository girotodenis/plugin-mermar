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

/** Casos de uso de turno, movimento, rastreio e encerramento. */
public final class CasoUsoTurnoPartida {

	private final CasoUsoComandosPartida comandos;

	public CasoUsoTurnoPartida(CasoUsoComandosPartida comandos) {
		this.comandos = Objects.requireNonNull(comandos, "comandos são obrigatórios");
	}

	public ResultadoJogo mover(String jogadorId, long sequencia, String zonaId) {
		return mover(jogadorId, sequencia, zonaId, null);
	}

	public ResultadoJogo mover(String jogadorId, long sequencia, String zonaId, String portoId) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.mover(zonaId, portoId));
	}

	public ResultadoJogo mover(JogadorId jogadorId, long sequencia, ZonaId zonaId) {
		return mover(jogadorId, sequencia, zonaId, null);
	}

	public ResultadoJogo mover(JogadorId jogadorId, long sequencia, ZonaId zonaId, PortoId portoId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		Objects.requireNonNull(zonaId, "zona é obrigatória");
		return mover(jogadorId.value(), sequencia, zonaId.value(), portoId == null ? null : portoId.value());
	}

	public ResultadoJogo rastrear(String jogadorId, long sequencia, String alvo) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.rastrear(alvo));
	}

	public ResultadoJogo investigarRumor(String jogadorId, long sequencia, String rumorId) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.investigarRumor(rumorId));
	}

	public ResultadoJogo passar(String jogadorId, long sequencia) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.passar());
	}

	public ResultadoJogo aposentar(String jogadorId, long sequencia) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.aposentar());
	}

	public ResultadoJogo declararVitoria(String jogadorId, long sequencia) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.declararVitoria());
	}

	public ResultadoJogo aplicarSaque(String jogadorId, long sequencia, String modo) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.aplicarSaque(modo));
	}

	public ResultadoJogo pagarPerdao(String jogadorId, long sequencia, String eventoId, Nacao nacao) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.pagarPerdao(eventoId, nacao));
	}

	public ResultadoJogo pagarPerdao(JogadorId jogadorId, long sequencia, EventoId eventoId, Nacao nacao) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		Objects.requireNonNull(eventoId, "evento é obrigatório");
		return pagarPerdao(jogadorId.value(), sequencia, eventoId.value(), nacao);
	}

	public ResultadoJogo enterrarOuro(String jogadorId, long sequencia, int quantidade) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.enterrarOuro(quantidade));
	}

	public ResultadoJogo enterrarOuro(JogadorId jogadorId, long sequencia, Ouro quantidade) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		Objects.requireNonNull(quantidade, "quantidade é obrigatória");
		return enterrarOuro(jogadorId.value(), sequencia, quantidade.value());
	}
}
