package com.dsg.nexusmod.mermar.aplicacao.caso;

import java.util.Objects;

import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;
import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.dominio.ComandoJogo;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;

/**
 * Executor autoritativo de intenções: único ponto dos casos de uso que entrega
 * o comando tipado à fronteira de {@link Partida}, preservando a validação de
 * identidade/sequência e o despacho pelos handlers da Fase 10.
 */
public final class CasoUsoComandosPartida {

	private final Partida partida;

	public CasoUsoComandosPartida(Partida partida) {
		this.partida = Objects.requireNonNull(partida, "partida é obrigatória");
	}

	public Partida partida() {
		return partida;
	}

	public ResultadoJogo executar(String jogadorId, long sequencia, IntencaoJogo intencao) {
		Objects.requireNonNull(intencao, "intenção é obrigatória");
		return ResultadoJogo.de(partida.aplicarComandoTipado(jogadorId, sequencia, intencao.tipada()));
	}

	public ResultadoJogo executar(JogadorId jogadorId, long sequencia, IntencaoJogo intencao) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return executar(jogadorId.value(), sequencia, intencao);
	}

	public ResultadoJogo executar(String jogadorId, long sequencia, String acao) {
		return executar(jogadorId, sequencia, IntencaoJogo.de(ComandoJogo.deAcao(acao)));
	}
}
