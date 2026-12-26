package com.dsg.nexusmod.mermar.rede;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Liga mensagens recebidas da rede a ouvintes neutros em tecnologia. O
 * executor de entrega é sempre injetado pela borda; o adaptador de
 * apresentação do plugin fornece o executor Swing/EDT, e testes podem usar um
 * executor determinístico.
 */
public final class BarramentoRede {

	private static final Logger LOG = LoggerFactory.getLogger(BarramentoRede.class);

	public enum EstadoConexao {
		DESCONECTADO, CONECTANDO, CONECTADO, RECONECTANDO, ERRO
	}

	public interface Ouvinte {

		void aoReceber(Envelope envelope);

		default void aoMudarEstado(EstadoConexao estado, String detalhe) {
		}
	}

	/** Assinatura cancelável de ouvinte; cancelar é idempotente. */
	public interface Assinatura extends AutoCloseable {

		void cancelar();

		boolean ativa();

		@Override
		default void close() {
			cancelar();
		}
	}

	private final Executor executor;
	private final CopyOnWriteArrayList<Ouvinte> ouvintes = new CopyOnWriteArrayList<>();
	private final AtomicReference<EstadoConexao> estado = new AtomicReference<>(EstadoConexao.DESCONECTADO);
	private final AtomicLong totalMensagensRecebidas = new AtomicLong();

	public BarramentoRede(Executor executor) {
		this.executor = Objects.requireNonNull(executor, "executor é obrigatório");
	}

	public void adicionarOuvinte(Ouvinte ouvinte) {
		if (ouvinte != null) {
			ouvintes.addIfAbsent(ouvinte);
		}
	}

	public void removerOuvinte(Ouvinte ouvinte) {
		if (ouvinte != null) {
			ouvintes.remove(ouvinte);
		}
	}

	public Assinatura assinar(Ouvinte ouvinte) {
		adicionarOuvinte(ouvinte);
		return new Assinatura() {
			private final java.util.concurrent.atomic.AtomicBoolean ativa =
					new java.util.concurrent.atomic.AtomicBoolean(ouvinte != null);

			@Override
			public void cancelar() {
				if (ativa.compareAndSet(true, false)) {
					removerOuvinte(ouvinte);
				}
			}

			@Override
			public boolean ativa() {
				return ativa.get();
			}
		};
	}

	public int quantidadeOuvintes() {
		return ouvintes.size();
	}

	public void publicar(Envelope envelope) {
		if (envelope == null) {
			return;
		}
		totalMensagensRecebidas.incrementAndGet();
		executar(() -> {
			for (Ouvinte ouvinte : ouvintes) {
				try {
					ouvinte.aoReceber(envelope);
				} catch (RuntimeException e) {
					LOG.warn("Falha em ouvinte do barramento ao processar {}", envelope.tipo(), e);
				}
			}
		});
	}

	public void publicarEstado(EstadoConexao novoEstado, String detalhe) {
		EstadoConexao estadoEfetivo = novoEstado == null ? EstadoConexao.DESCONECTADO : novoEstado;
		estado.set(estadoEfetivo);
		String texto = detalhe == null ? "" : detalhe;
		executar(() -> {
			for (Ouvinte ouvinte : ouvintes) {
				try {
					ouvinte.aoMudarEstado(estadoEfetivo, texto);
				} catch (RuntimeException e) {
					LOG.warn("Falha em ouvinte do barramento ao notificar estado {}", estadoEfetivo, e);
				}
			}
		});
	}

	public EstadoConexao estadoConexao() {
		return estado.get();
	}

	public long totalMensagensRecebidas() {
		return totalMensagensRecebidas.get();
	}

	private void executar(Runnable acao) {
		executor.execute(() -> {
			try {
				acao.run();
			} catch (RuntimeException e) {
				LOG.warn("Falha ao entregar notificação do barramento", e);
			}
		});
	}
}
