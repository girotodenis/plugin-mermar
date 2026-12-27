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
 *
 * <p>Não decide regra nem possui estado mutável: delega
 * {@link Partida#aplicarComandoTipado(String, long, ComandoJogo)} sob o monitor
 * do agregado, que valida jogador, ordem/unicidade de sequência, idempotência
 * (duplicado) e encerramento. Sucessivos casos de uso de área reutilizam esta
 * classe como porta única de execução.</p>
 */
public final class CasoUsoComandosPartida {

	private final Partida partida;

	public CasoUsoComandosPartida(Partida partida) {
		this.partida = Objects.requireNonNull(partida, "partida é obrigatória");
	}

	/** Agregado subjacente compartilhado pelos casos de uso da área. */
	public Partida partida() {
		return partida;
	}

	/**
	 * Aplica a intenção tipada na fronteira do agregado.
	 *
	 * @param jogadorId identidade que envia o comando
	 * @param sequencia sequência monotônica do jogador (deve ser maior que zero)
	 * @param intencao intenção tipada (não nula)
	 * @return resultado tipado, incluindo sinalização de duplicado/rejeição
	 * @throws com.dsg.nexusmod.mermar.dominio.RegraJogoException em violação de
	 *         identidade, sequência ou regra fatal
	 */
	public ResultadoJogo executar(String jogadorId, long sequencia, IntencaoJogo intencao) {
		Objects.requireNonNull(intencao, "intenção é obrigatória");
		return ResultadoJogo.de(partida.aplicarComandoTipado(jogadorId, sequencia, intencao.tipada()));
	}

	/** Sobrecarga tipada (D-022) de execução de intenção. */
	public ResultadoJogo executar(JogadorId jogadorId, long sequencia, IntencaoJogo intencao) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return executar(jogadorId.value(), sequencia, intencao);
	}

	/** Executa ação legada pelo nome, sem campos adicionais. */
	public ResultadoJogo executar(String jogadorId, long sequencia, String acao) {
		return executar(jogadorId, sequencia, IntencaoJogo.de(ComandoJogo.deAcao(acao)));
	}
}
