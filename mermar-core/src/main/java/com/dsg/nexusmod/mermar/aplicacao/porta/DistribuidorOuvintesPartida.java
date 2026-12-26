package com.dsg.nexusmod.mermar.aplicacao.porta;

import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;
import com.dsg.nexusmod.mermar.dominio.VisaoJogador;

/**
 * Distribui atualizações de partida aos ouvintes assinados pela thread de
 * entrega injetada, preservando a ordem por assinante e descartando entregas
 * pendentes após o cancelamento. Nenhum dado é compartilhado entre
 * assinaturas: cada evento já contém apenas a visão autorizada da porta.
 */
public final class DistribuidorOuvintesPartida {

	private final Executor executor;
	private final CopyOnWriteArrayList<Inscricao> inscricoes = new CopyOnWriteArrayList<>();
	private final Consumer<RuntimeException> aoFalharEntrega;
	private final AtomicBoolean fechado = new AtomicBoolean();

	public DistribuidorOuvintesPartida(Executor executor) {
		this(executor, null);
	}

	public DistribuidorOuvintesPartida(Executor executor, Consumer<RuntimeException> aoFalharEntrega) {
		this.executor = Objects.requireNonNull(executor, "executor de entrega é obrigatório");
		this.aoFalharEntrega = aoFalharEntrega;
	}

	public Assinatura assinar(OuvintePartida ouvinte) {
		Objects.requireNonNull(ouvinte, "ouvinte é obrigatório");
		if (fechado.get()) {
			Inscricao inativa = new Inscricao(ouvinte);
			inativa.cancelar();
			return inativa;
		}
		Inscricao inscricao = new Inscricao(ouvinte);
		inscricoes.add(inscricao);
		return inscricao;
	}

	public void publicarVisao(VisaoJogador visao, SalaSnapshot sala) {
		if (visao == null) {
			return;
		}
		publicar(ouvinte -> ouvinte.aoReceberVisao(visao, sala));
	}

	public void publicarResultado(ResultadoJogo resultado) {
		if (resultado == null) {
			return;
		}
		publicar(ouvinte -> ouvinte.aoReceberResultado(resultado));
	}

	public void publicarErro(ErroJogo erro) {
		if (erro == null) {
			return;
		}
		publicar(ouvinte -> ouvinte.aoReceberErro(erro));
	}

	public void publicarConexao(EstadoConexao estado, String detalhe) {
		EstadoConexao efetivo = estado == null ? EstadoConexao.DESCONECTADO : estado;
		String texto = detalhe == null ? "" : detalhe;
		publicar(ouvinte -> ouvinte.aoMudarConexao(efetivo, texto));
	}

	public int quantidadeOuvintes() {
		return inscricoes.size();
	}

	public boolean fechado() {
		return fechado.get();
	}

	public void fechar() {
		if (!fechado.compareAndSet(false, true)) {
			return;
		}
		for (Inscricao inscricao : inscricoes) {
			inscricao.cancelar();
		}
		inscricoes.clear();
	}

	private void publicar(Consumer<OuvintePartida> entrega) {
		if (fechado.get()) {
			return;
		}
		for (Inscricao inscricao : inscricoes) {
			inscricao.enfileirar(entrega);
		}
	}

	private final class Inscricao implements Assinatura {

		private final OuvintePartida ouvinte;
		private final Queue<Consumer<OuvintePartida>> fila = new ConcurrentLinkedQueue<>();
		private final AtomicBoolean agendado = new AtomicBoolean();
		private final AtomicBoolean ativa = new AtomicBoolean(true);

		private Inscricao(OuvintePartida ouvinte) {
			this.ouvinte = ouvinte;
		}

		private void enfileirar(Consumer<OuvintePartida> entrega) {
			if (!ativa.get()) {
				return;
			}
			fila.add(entrega);
			agendar();
		}

		private void agendar() {
			if (!ativa.get() || !agendado.compareAndSet(false, true)) {
				return;
			}
			try {
				executor.execute(this::drenar);
			} catch (RuntimeException e) {
				agendado.set(false);
				if (aoFalharEntrega != null) {
					aoFalharEntrega.accept(e);
				}
			}
		}

		private void drenar() {
			agendado.set(false);
			Consumer<OuvintePartida> entrega;
			while (ativa.get() && (entrega = fila.poll()) != null) {
				try {
					entrega.accept(ouvinte);
				} catch (RuntimeException e) {
					if (aoFalharEntrega != null) {
						aoFalharEntrega.accept(e);
					}
				}
			}
			if (ativa.get() && !fila.isEmpty()) {
				agendar();
			}
		}

		@Override
		public void cancelar() {
			if (ativa.compareAndSet(true, false)) {
				fila.clear();
				inscricoes.remove(this);
			}
		}

		@Override
		public boolean ativa() {
			return ativa.get();
		}
	}
}
