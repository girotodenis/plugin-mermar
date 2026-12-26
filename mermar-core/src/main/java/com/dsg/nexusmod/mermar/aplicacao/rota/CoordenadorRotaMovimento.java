package com.dsg.nexusmod.mermar.aplicacao.rota;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.EstadoConexao;
import com.dsg.nexusmod.mermar.dominio.Partida;

/**
 * Coordena a rota de movimento por etapas, sem temporizador Swing nem JSON:
 * envia um trecho por vez quando o trecho anterior é confirmado pelo resultado
 * e pelo estado autorizado, correlaciona respostas por sequência (em qualquer
 * ordem em relação ao estado), interrompe em erro/timeout/desconexão ou evento
 * de jogo e sinaliza quando a animação da view pode concluir. O servidor valida
 * cada comando de movimento; aqui só se decide a cadência dos envios.
 */
public final class CoordenadorRotaMovimento {

	public static final long TIMEOUT_PADRAO_MS = 20_000L;

	private final Agendador agendador;
	private final long timeoutMs;
	private final Consumer<List<EventoRota>> aoEventoAssincrono;

	private String jogadorId = "";
	private List<String> zonas = List.of();
	private int indice;
	private long sequenciaAtual;
	private ResultadoRota resultadoAtual;
	private EstadoRota estadoAtual;
	private boolean aguardandoAnimacao;
	private boolean ativa;
	private long idRota;
	private long geracaoTimeout;
	private Agendamento agendamentoTimeout = Agendamento.nenhum();

	public CoordenadorRotaMovimento(Agendador agendador) {
		this(agendador, TIMEOUT_PADRAO_MS);
	}

	public CoordenadorRotaMovimento(Agendador agendador, long timeoutMs) {
		this(agendador, timeoutMs, null);
	}

	/**
	 * @param aoEventoAssincrono recebe eventos produzidos fora de uma chamada
	 *        síncrona (por exemplo, o timeout do agendador); pode ser nulo em
	 *        testes que chamam {@link #aoTempoEsgotado(long)} diretamente.
	 */
	public CoordenadorRotaMovimento(Agendador agendador, long timeoutMs,
			Consumer<List<EventoRota>> aoEventoAssincrono) {
		this.agendador = Objects.requireNonNull(agendador, "agendador é obrigatório");
		if (timeoutMs <= 0) {
			throw new IllegalArgumentException("Timeout da rota deve ser positivo: " + timeoutMs);
		}
		this.timeoutMs = timeoutMs;
		this.aoEventoAssincrono = aoEventoAssincrono;
	}

	public synchronized List<EventoRota> iniciar(String jogadorId, List<String> zonas) {
		if (ativa) {
			return List.of();
		}
		if (jogadorId == null || jogadorId.isBlank()) {
			throw new IllegalArgumentException("Jogador da rota é obrigatório");
		}
		if (zonas == null || zonas.isEmpty() || zonas.stream().anyMatch(zona -> zona == null || zona.isBlank())) {
			throw new IllegalArgumentException("Rota de movimento exige zonas não vazias");
		}
		this.jogadorId = jogadorId;
		this.zonas = List.copyOf(zonas);
		this.indice = 0;
		this.sequenciaAtual = 0;
		this.resultadoAtual = null;
		this.estadoAtual = null;
		this.aguardandoAnimacao = false;
		this.ativa = true;
		this.idRota++;
		agendarTimeout();
		return List.of(new EventoRota.EnviarTrecho(0, this.zonas.get(0),
				IntencaoJogo.mover(this.zonas.get(0))));
	}

	public synchronized List<EventoRota> registrarSequencia(long sequencia) {
		if (!ativa || sequencia <= 0) {
			return List.of();
		}
		sequenciaAtual = sequencia;
		return avancar();
	}

	public synchronized List<EventoRota> aoReceberResultado(ResultadoRota resultado) {
		if (!ativa || resultado == null) {
			return List.of();
		}
		if (!resultado.acao().isBlank() && !Partida.ACAO_MOVER.equals(resultado.acao())) {
			return List.of();
		}
		String zonaEsperada = zonas.get(indice);
		if (!resultado.zonaDestino().isBlank() && !zonaEsperada.equals(resultado.zonaDestino())) {
			return List.of();
		}
		if (sequenciaAtual > 0 && resultado.sequencia() != sequenciaAtual) {
			return List.of();
		}
		if (sequenciaAtual == 0 && resultadoAtual != null
				&& resultadoAtual.sequencia() != resultado.sequencia()) {
			resultadoAtual = null;
		}
		resultadoAtual = resultado;
		return avancar();
	}

	public synchronized List<EventoRota> aoReceberEstado(EstadoRota estado) {
		if (!ativa || estado == null) {
			return List.of();
		}
		estadoAtual = estado;
		return avancar();
	}

	/** A view sinalizou que a animação do trecho atual está em andamento. */
	public synchronized void aguardarAnimacao() {
		if (ativa) {
			aguardandoAnimacao = true;
		}
	}

	/** A view sinalizou explicitamente a conclusão da animação. */
	public synchronized List<EventoRota> aoTerminarAnimacao() {
		if (!ativa) {
			return List.of();
		}
		aguardandoAnimacao = false;
		return avancar();
	}

	public synchronized List<EventoRota> aoReceberErro(String mensagem) {
		if (!ativa) {
			return List.of();
		}
		return finalizarComInterrupcao(
				mensagem == null || mensagem.isBlank() ? "Movimento recusado." : mensagem,
				EventoRota.TipoInterrupcao.FALHA);
	}

	public synchronized List<EventoRota> aoFalhaEnvio(String mensagem) {
		if (!ativa) {
			return List.of();
		}
		return finalizarComInterrupcao(mensagem == null || mensagem.isBlank()
				? "Falha ao enviar movimento." : mensagem, EventoRota.TipoInterrupcao.FALHA);
	}

	public synchronized List<EventoRota> aoMudarConexao(EstadoConexao estado, String detalhe) {
		if (!ativa || estado == null || estado == EstadoConexao.CONECTADO) {
			return List.of();
		}
		return finalizarComInterrupcao("Movimento interrompido: conexão indisponível. "
				+ (detalhe == null ? "" : detalhe), EventoRota.TipoInterrupcao.FALHA);
	}

	/** Chamado pelo agendamento do timeout; geração evita disparo obsoleto. */
	public synchronized List<EventoRota> aoTempoEsgotado(long geracao) {
		if (!ativa || geracao != geracaoTimeout) {
			return List.of();
		}
		return finalizarComInterrupcao(
				"Tempo esgotado aguardando o movimento. Confira a posição antes de tentar novamente.",
				EventoRota.TipoInterrupcao.FALHA);
	}

	/** Sinaliza reconexão; rotas anteriores são interrompidas e novas podem iniciar. */
	public synchronized void aoReconectar() {
		if (ativa) {
			cancelarTimeout();
			ativa = false;
			limparPendencia();
		}
	}

	public synchronized void cancelar() {
		if (!ativa) {
			return;
		}
		cancelarTimeout();
		ativa = false;
		limparPendencia();
	}

	public synchronized boolean ativa() {
		return ativa;
	}

	public synchronized long idRota() {
		return idRota;
	}

	public synchronized int indiceAtual() {
		return indice;
	}

	public synchronized String zonaAtualEsperada() {
		return ativa && indice < zonas.size() ? zonas.get(indice) : "";
	}

	public synchronized List<String> zonas() {
		return zonas;
	}

	public synchronized String jogadorId() {
		return jogadorId;
	}

	public synchronized long sequenciaAtual() {
		return sequenciaAtual;
	}

	public synchronized boolean aguardandoAnimacao() {
		return aguardandoAnimacao;
	}

	private List<EventoRota> avancar() {
		if (!ativa || sequenciaAtual <= 0 || resultadoAtual == null || estadoAtual == null
				|| aguardandoAnimacao) {
			return List.of();
		}
		if (resultadoAtual.sequencia() != sequenciaAtual) {
			resultadoAtual = null;
			return List.of();
		}
		String zonaEsperada = zonas.get(indice);
		if (!resultadoAtual.aplicado() || Boolean.FALSE.equals(resultadoAtual.sucesso().orElse(true))
				|| !zonaEsperada.equals(estadoAtual.zonaAtual())) {
			return finalizarComInterrupcao(
					"Movimento interrompido: o navio não alcançou " + zonaEsperada + ".",
					EventoRota.TipoInterrupcao.FALHA);
		}
		int indiceConfirmado = indice;
		indice++;
		List<EventoRota> eventos = new java.util.ArrayList<>();
		eventos.add(new EventoRota.TrechoConfirmado(indiceConfirmado, zonaEsperada));
		if (indice >= zonas.size()) {
			cancelarTimeout();
			ativa = false;
			limparPendencia();
			eventos.add(new EventoRota.RotaConcluida(List.copyOf(zonas)));
			return List.copyOf(eventos);
		}
		boolean interrompido = resultadoAtual.movimentoInterrompido()
				|| estadoAtual.emCombate()
				|| !estadoAtual.aguardandoJogador().isBlank()
				|| !estadoAtual.aguardandoDecisaoDe().isBlank()
				|| !jogadorId.equals(estadoAtual.jogadorAtivo())
				|| estadoAtual.acoesRestantes() <= 0
				|| estadoAtual.encerrada();
		if (interrompido) {
			String zonaAtual = estadoAtual.zonaAtual();
			int acoes = indice;
			cancelarTimeout();
			ativa = false;
			limparPendencia();
			eventos.add(new EventoRota.RotaInterrompida(
					"Rota interrompida em " + zonaAtual + " após " + acoes + " ação(ões).",
					EventoRota.TipoInterrupcao.AVISO, zonaAtual, acoes));
			return List.copyOf(eventos);
		}
		limparPendencia();
		agendarTimeout();
		eventos.add(new EventoRota.EnviarTrecho(indice, zonas.get(indice),
				IntencaoJogo.mover(zonas.get(indice))));
		return List.copyOf(eventos);
	}

	private List<EventoRota> finalizarComInterrupcao(String motivo, EventoRota.TipoInterrupcao tipo) {
		String zona = estadoAtual == null ? "" : estadoAtual.zonaAtual();
		int trechos = indice;
		cancelarTimeout();
		ativa = false;
		limparPendencia();
		return List.of(new EventoRota.RotaInterrompida(motivo, tipo, zona, trechos));
	}

	private void limparPendencia() {
		sequenciaAtual = 0;
		resultadoAtual = null;
		estadoAtual = null;
		aguardandoAnimacao = false;
	}

	private void agendarTimeout() {
		cancelarTimeout();
		long geracao = ++geracaoTimeout;
		agendamentoTimeout = agendador.agendar(timeoutMs, () -> {
			List<EventoRota> eventos = aoTempoEsgotado(geracao);
			if (!eventos.isEmpty() && aoEventoAssincrono != null) {
				aoEventoAssincrono.accept(eventos);
			}
		});
		if (agendamentoTimeout == null) {
			agendamentoTimeout = Agendamento.nenhum();
		}
	}

	private void cancelarTimeout() {
		geracaoTimeout++;
		agendamentoTimeout.cancelar();
		agendamentoTimeout = Agendamento.nenhum();
	}
}
