package com.dsg.nexusmod.mermar.rede;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Executor;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;
import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.Assinatura;
import com.dsg.nexusmod.mermar.aplicacao.porta.DistribuidorOuvintesPartida;
import com.dsg.nexusmod.mermar.aplicacao.porta.ErroJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.EstadoConexao;
import com.dsg.nexusmod.mermar.aplicacao.porta.FalhaPortaException;
import com.dsg.nexusmod.mermar.aplicacao.porta.OuvintePartida;
import com.dsg.nexusmod.mermar.aplicacao.porta.PortaPartida;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;
import com.dsg.nexusmod.mermar.dominio.VisaoJogador;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Adaptador remoto da porta de partida sobre o protocolo existente. Não mantém
 * cópia autoritativa: apenas envia intenções pela conexão autenticada e expõe
 * a visão/resultados autorizados recebidos do servidor para o próprio jogador.
 * Envelopes destinados a outra identidade são descartados.
 */
public final class AdaptadorPartidaRemota implements PortaPartida {

	public static final long TIMEOUT_PADRAO_MS = 10_000L;

	private final ClientePartida cliente;
	private final BarramentoRede barramento;
	private final DistribuidorOuvintesPartida distribuidor;
	private final BarramentoRede.Ouvinte ouvinte;
	private final long timeoutMs;
	private final Object execucaoLock = new Object();
	private final Object estadoLock = new Object();

	private volatile VisaoJogador ultimaVisao;
	private volatile SalaSnapshot ultimaSala;
	private volatile boolean fechada;

	private long sequenciaPendente;
	private boolean enviando;
	private ResultadoJogo resultadoPendente;
	private ErroJogo erroPendente;
	private String falhaConexaoPendente;

	public AdaptadorPartidaRemota(ClientePartida cliente, BarramentoRede barramento, Executor entrega) {
		this(cliente, barramento, entrega, TIMEOUT_PADRAO_MS);
	}

	public AdaptadorPartidaRemota(ClientePartida cliente, BarramentoRede barramento, Executor entrega,
			long timeoutMs) {
		this.cliente = Objects.requireNonNull(cliente, "cliente é obrigatório");
		this.barramento = Objects.requireNonNull(barramento, "barramento é obrigatório");
		if (timeoutMs <= 0) {
			throw new IllegalArgumentException("Timeout da porta deve ser positivo: " + timeoutMs);
		}
		String id = cliente.idJogador();
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("Cliente precisa estar autenticado antes de criar a porta remota");
		}
		this.timeoutMs = timeoutMs;
		this.distribuidor = new DistribuidorOuvintesPartida(
				Objects.requireNonNull(entrega, "executor de entrega é obrigatório"));
		this.ouvinte = new BarramentoRede.Ouvinte() {
			@Override
			public void aoReceber(Envelope envelope) {
				processarEnvelope(envelope);
			}

			@Override
			public void aoMudarEstado(BarramentoRede.EstadoConexao estado, String detalhe) {
				AdaptadorPartidaRemota.this.aoMudarEstado(estado, detalhe);
			}
		};
		this.barramento.adicionarOuvinte(ouvinte);
	}

	@Override
	public String jogadorId() {
		return cliente.idJogador();
	}

	@Override
	public Optional<VisaoJogador> visao() {
		return Optional.ofNullable(ultimaVisao);
	}

	@Override
	public Optional<SalaSnapshot> sala() {
		return Optional.ofNullable(ultimaSala);
	}

	@Override
	public ResultadoJogo executar(IntencaoJogo intencao) {
		Objects.requireNonNull(intencao, "intenção é obrigatória");
		if (fechada) {
			throw new FalhaPortaException(FalhaPortaException.FECHADA, "Porta remota já encerrada");
		}
		synchronized (execucaoLock) {
			if (fechada) {
				throw new FalhaPortaException(FalhaPortaException.FECHADA, "Porta remota já encerrada");
			}
			if (!cliente.conectado()) {
				throw new FalhaPortaException(FalhaPortaException.SEM_CONEXAO, "Cliente não está conectado");
			}
			synchronized (estadoLock) {
				sequenciaPendente = 0;
				enviando = true;
				resultadoPendente = null;
				erroPendente = null;
				falhaConexaoPendente = null;
			}
			Envelope enviado;
			try {
				enviado = cliente.enviarComando(AdaptadorProtocoloJson.paraHost(intencao.documento()));
			} catch (IOException e) {
				synchronized (estadoLock) {
					enviando = false;
				}
				throw new FalhaPortaException(FalhaPortaException.SEM_CONEXAO,
						"Falha ao enviar comando: " + e.getMessage(), e);
			}
			long sequencia = enviado.sequencia();
			long prazo = System.nanoTime() + java.util.concurrent.TimeUnit.MILLISECONDS.toNanos(timeoutMs);
			synchronized (estadoLock) {
				enviando = false;
				sequenciaPendente = sequencia;
				if (resultadoPendente != null && resultadoPendente.sequencia() != sequencia) {
					resultadoPendente = null;
				}
				while (!fechada && resultadoPendente == null && erroPendente == null
						&& falhaConexaoPendente == null) {
					long restante = prazo - System.nanoTime();
					if (restante <= 0) {
						break;
					}
					try {
						estadoLock.wait(Math.max(1L, java.util.concurrent.TimeUnit.NANOSECONDS.toMillis(restante)));
					} catch (InterruptedException e) {
						Thread.currentThread().interrupt();
						throw new FalhaPortaException(FalhaPortaException.TEMPO_ESGOTADO,
								"Execução interrompida aguardando resposta", e);
					}
				}
				ResultadoJogo resultado = resultadoPendente;
				ErroJogo erro = erroPendente;
				String falha = falhaConexaoPendente;
				sequenciaPendente = 0;
				resultadoPendente = null;
				erroPendente = null;
				falhaConexaoPendente = null;
				if (fechada) {
					throw new FalhaPortaException(FalhaPortaException.FECHADA, "Porta remota encerrada");
				}
				if (resultado != null) {
					return resultado;
				}
				if (erro != null) {
					throw new RegraJogoException(erro.codigo(), erro.mensagem());
				}
				if (falha != null) {
					throw new FalhaPortaException(FalhaPortaException.SEM_CONEXAO, falha);
				}
				throw new FalhaPortaException(FalhaPortaException.TEMPO_ESGOTADO,
						"Tempo esgotado aguardando resultado do comando " + sequencia);
			}
		}
	}

	private void processarEnvelope(Envelope envelope) {
		if (envelope == null || fechada) {
			return;
		}
		String id = cliente.idJogador();
		if (id == null || id.isBlank()) {
			return;
		}
		String destinatario = envelope.jogador();
		TipoMensagem tipo = envelope.tipo();
		if (tipo == TipoMensagem.ESTADO_PARTIDA || tipo == TipoMensagem.RESULTADO_COMANDO) {
			if (!id.equals(destinatario)) {
				// Snapshot/resultado de comando só podem ser entregues ao destinatário autenticado.
				return;
			}
		} else if (destinatario != null && !destinatario.isBlank() && !destinatario.equals(id)) {
			return;
		}
		try {
			switch (tipo) {
			case ESTADO_PARTIDA -> tratarEstadoPartida(envelope.payload(), id);
			case RESULTADO_COMANDO -> tratarResultado(envelope.payload());
			case ESTADO_SALA -> tratarSala(envelope.payload());
			case ERRO -> tratarErro(envelope.payload());
			default -> {
			}
			}
		} catch (RuntimeException e) {
			distribuidor.publicarErro(new ErroJogo(FalhaPortaException.PROTOCOLO,
					"Mensagem inválida do servidor: " + e.getMessage()));
		}
	}

	private void tratarEstadoPartida(JsonObject payload, String id) {
		ObjetoJson nucleo = AdaptadorProtocoloJson.paraNucleo(payload);
		ObjetoJson salaJson = nucleo.getObject("sala").orElse(null);
		SalaSnapshot sala = salaJson == null ? null : SalaSnapshot.deJson(salaJson);
		VisaoJogador visao = VisaoJogador.deDocumento(id, nucleo);
		if (!id.equals(visao.jogadorId())) {
			throw new IllegalArgumentException("visão autorizada pertence a outro jogador");
		}
		ultimaVisao = visao;
		if (sala != null) {
			ultimaSala = sala;
		}
		distribuidor.publicarVisao(visao, sala != null ? sala : ultimaSala);
	}

	private void tratarResultado(JsonObject payload) {
		long sequencia = payload.getNumber("sequencia").map(BigDecimal::longValue).orElse(0L);
		boolean aplicado = payload.getBoolean("aplicado").orElse(false);
		boolean duplicado = payload.getBoolean("duplicado").orElse(false);
		ObjetoJson resultado = AdaptadorProtocoloJson.paraNucleo(
				payload.getObject("resultado").orElse(JsonObject.empty()));
		ResultadoJogo resposta = new ResultadoJogo(aplicado, duplicado, sequencia, resultado);
		synchronized (estadoLock) {
			if (sequenciaPendente > 0) {
				if (sequencia == sequenciaPendente) {
					resultadoPendente = resposta;
					estadoLock.notifyAll();
				}
			} else if (enviando) {
				resultadoPendente = resposta;
			}
		}
		distribuidor.publicarResultado(resposta);
	}

	private void tratarSala(JsonObject payload) {
		SalaSnapshot sala = SalaSnapshot.deJson(AdaptadorProtocoloJson.paraNucleo(payload));
		ultimaSala = sala;
	}

	private void tratarErro(JsonObject payload) {
		ErroJogo erro = new ErroJogo(payload.getString("codigo").orElse("ERRO"),
				payload.getString("mensagem").orElse(""));
		synchronized (estadoLock) {
			if (sequenciaPendente > 0 || enviando) {
				erroPendente = erro;
				if (sequenciaPendente > 0) {
					estadoLock.notifyAll();
				}
			}
		}
		distribuidor.publicarErro(erro);
	}

	private void aoMudarEstado(BarramentoRede.EstadoConexao estado, String detalhe) {
		EstadoConexao traduzido = traduzirEstado(estado);
		if (traduzido != EstadoConexao.CONECTADO) {
			synchronized (estadoLock) {
				if (sequenciaPendente > 0 || enviando) {
						falhaConexaoPendente = "Conexão indisponível: " + (detalhe == null ? "" : detalhe);
					estadoLock.notifyAll();
				}
			}
		}
		distribuidor.publicarConexao(traduzido, detalhe);
	}

	public static EstadoConexao traduzirEstado(BarramentoRede.EstadoConexao estado) {
		if (estado == null) {
			return EstadoConexao.DESCONECTADO;
		}
		return switch (estado) {
			case CONECTANDO -> EstadoConexao.CONECTANDO;
			case CONECTADO -> EstadoConexao.CONECTADO;
			case RECONECTANDO -> EstadoConexao.RECONECTANDO;
			case ERRO -> EstadoConexao.ERRO;
			default -> EstadoConexao.DESCONECTADO;
		};
	}

	@Override
	public Assinatura assinar(OuvintePartida ouvinte) {
		return distribuidor.assinar(ouvinte);
	}

	@Override
	public boolean fechada() {
		return fechada;
	}

	@Override
	public void close() {
		if (fechada) {
			return;
		}
		fechada = true;
		barramento.removerOuvinte(ouvinte);
		distribuidor.fechar();
		synchronized (estadoLock) {
			resultadoPendente = null;
			erroPendente = null;
			falhaConexaoPendente = FalhaPortaException.FECHADA;
			estadoLock.notifyAll();
		}
	}
}
