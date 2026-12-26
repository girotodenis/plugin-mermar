package com.dsg.nexusmod.network.provedor;

import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongSupplier;

/**
 * Monitor de conexão com ping/pong. Cada ciclo envia um ping e verifica se o
 * último sinal recebido excedeu o timeout de inatividade. Os objetos de rede
 * criam um Heartbeat por conexão, sem estado estático.
 */
public final class Heartbeat implements AutoCloseable {

	public interface Monitor {

		void enviarPing();

		void aoExpirar();
	}

	private final long intervaloMs;
	private final long timeoutMs;
	private final LongSupplier relogioMs;
	private final ScheduledExecutorService agendador;
	private final boolean agendadorProprio;
	private final AtomicLong ultimoSinalMs;
	private final AtomicBoolean expirado = new AtomicBoolean();
	private final AtomicBoolean fechado = new AtomicBoolean();
	private volatile Monitor monitor;
	private ScheduledFuture<?> tarefa;

	public Heartbeat(long intervaloMs, long timeoutMs, LongSupplier relogioMs) {
		this(intervaloMs, timeoutMs, relogioMs, null);
	}

	Heartbeat(long intervaloMs, long timeoutMs, LongSupplier relogioMs, ScheduledExecutorService agendadorCompartilhado) {
		if (intervaloMs <= 0 || timeoutMs <= 0) {
			throw new IllegalArgumentException("Intervalos de heartbeat devem ser positivos");
		}
		if (intervaloMs >= timeoutMs) {
			throw new IllegalArgumentException("Intervalo de heartbeat deve ser menor que o timeout");
		}
		this.intervaloMs = intervaloMs;
		this.timeoutMs = timeoutMs;
		this.relogioMs = Objects.requireNonNull(relogioMs, "relógio é obrigatório");
		if (agendadorCompartilhado == null) {
			this.agendador = Executors.newSingleThreadScheduledExecutor(roda -> {
				Thread thread = new Thread(roda, "nexusmod-network-heartbeat");
				thread.setDaemon(true);
				return thread;
			});
			this.agendadorProprio = true;
		} else {
			this.agendador = agendadorCompartilhado;
			this.agendadorProprio = false;
		}
		this.ultimoSinalMs = new AtomicLong(relogioMs.getAsLong());
	}

	public synchronized void iniciar(Monitor novoMonitor) {
		this.monitor = Objects.requireNonNull(novoMonitor, "monitor é obrigatório");
		if (fechado.get() || tarefa != null) {
			return;
		}
		tarefa = agendador.scheduleAtFixedRate(this::executarCiclo, intervaloMs, intervaloMs, TimeUnit.MILLISECONDS);
	}

	public void registrarAtividade() {
		if (!expirado.get() && !fechado.get()) {
			ultimoSinalMs.set(relogioMs.getAsLong());
		}
	}

	void executarCiclo() {
		if (expirado.get() || fechado.get()) {
			return;
		}
		Monitor atual = monitor;
		if (atual == null) {
			return;
		}
		long agora = relogioMs.getAsLong();
		if (agora - ultimoSinalMs.get() > timeoutMs) {
			if (expirado.compareAndSet(false, true)) {
				atual.aoExpirar();
			}
			return;
		}
		try {
			atual.enviarPing();
		} catch (RuntimeException e) {
			if (expirado.compareAndSet(false, true)) {
				atual.aoExpirar();
			}
		}
	}

	public boolean expirou() {
		return expirado.get();
	}

	public long intervaloMs() {
		return intervaloMs;
	}

	public long timeoutMs() {
		return timeoutMs;
	}

	@Override
	public void close() {
		if (!fechado.compareAndSet(false, true)) {
			return;
		}
		ScheduledFuture<?> atual = tarefa;
		if (atual != null) {
			atual.cancel(false);
		}
		if (agendadorProprio) {
			agendador.shutdownNow();
		}
	}
}
