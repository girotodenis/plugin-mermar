package com.dsg.nexusmod.mermar.rede;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.SwingUtilities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Liga mensagens recebidas da rede ao modelo/UI. As notificações são
 * entregues no EDT via {@link SwingUtilities#invokeLater} por padrão; testes
 * podem injetar outro executor para execução determinística.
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

	private final Executor executor;
	private final CopyOnWriteArrayList<Ouvinte> ouvintes = new CopyOnWriteArrayList<>();
	private final AtomicReference<EstadoConexao> estado = new AtomicReference<>(EstadoConexao.DESCONECTADO);
	private final AtomicLong totalMensagensRecebidas = new AtomicLong();

	public BarramentoRede() {
		this(SwingUtilities::invokeLater);
	}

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
