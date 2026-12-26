package com.dsg.nexusmod.mermar.aplicacao.porta;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;
import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.aplicacao.ServicoPartida;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;
import com.dsg.nexusmod.mermar.dominio.VisaoJogador;

/**
 * Adaptador local da porta de partida para testes e uso independente. Aplica
 * as mesmas intenções pelo {@link ServicoPartida} autoritativo (não simula um
 * cliente sobre cópia); a sequência é controlada como no cliente de rede e os
 * ouvintes recebem apenas a visão do jogador informado. Não deve ser exposto a
 * um cliente remoto como se fosse autoridade do servidor.
 */
public final class AdaptadorPartidaLocal implements PortaPartida {

	private final ServicoPartida servico;
	private final String jogadorId;
	private final DistribuidorOuvintesPartida distribuidor;
	private final AtomicLong sequencia = new AtomicLong();
	private final AtomicBoolean fechada = new AtomicBoolean();
	private final Object lock = new Object();
	private volatile VisaoJogador ultimaVisao;

	public AdaptadorPartidaLocal(Partida partida, String jogadorId, Executor executor) {
		this(ServicoPartida.de(partida), jogadorId, executor);
	}

	public AdaptadorPartidaLocal(ServicoPartida servico, String jogadorId, Executor executor) {
		this.servico = Objects.requireNonNull(servico, "serviço é obrigatório");
		if (jogadorId == null || jogadorId.isBlank()) {
			throw new IllegalArgumentException("jogador autenticado é obrigatório");
		}
		this.jogadorId = jogadorId;
		this.distribuidor = new DistribuidorOuvintesPartida(
				Objects.requireNonNull(executor, "executor de entrega é obrigatório"));
		this.ultimaVisao = servico.visaoPara(jogadorId);
	}

	@Override
	public String jogadorId() {
		return jogadorId;
	}

	@Override
	public Optional<VisaoJogador> visao() {
		return Optional.ofNullable(ultimaVisao);
	}

	@Override
	public Optional<SalaSnapshot> sala() {
		return Optional.empty();
	}

	@Override
	public ResultadoJogo executar(IntencaoJogo intencao) {
		Objects.requireNonNull(intencao, "intenção é obrigatória");
		if (fechada.get()) {
			throw new FalhaPortaException(FalhaPortaException.FECHADA, "Porta local já encerrada");
		}
		synchronized (lock) {
			if (fechada.get()) {
				throw new FalhaPortaException(FalhaPortaException.FECHADA, "Porta local já encerrada");
			}
			long numero = sequencia.incrementAndGet();
			ResultadoJogo resultado;
			try {
				resultado = servico.executar(jogadorId, numero, intencao);
			} catch (RegraJogoException e) {
				distribuidor.publicarErro(new ErroJogo(e.codigo(), e.getMessage()));
				throw e;
			}
			distribuidor.publicarResultado(resultado);
			if (resultado.aplicado()) {
				VisaoJogador atual = servico.visaoPara(jogadorId);
				ultimaVisao = atual;
				distribuidor.publicarVisao(atual, null);
			}
			return resultado;
		}
	}

	@Override
	public Assinatura assinar(OuvintePartida ouvinte) {
		return distribuidor.assinar(ouvinte);
	}

	@Override
	public boolean fechada() {
		return fechada.get();
	}

	@Override
	public void close() {
		if (fechada.compareAndSet(false, true)) {
			distribuidor.fechar();
		}
	}

	/** Notifica os assinantes do estado de conexão lógico (útil em testes locais). */
	public void publicarConexao(EstadoConexao estado, String detalhe) {
		distribuidor.publicarConexao(estado, detalhe);
	}

	public long proximaSequencia() {
		return sequencia.get() + 1;
	}
}
