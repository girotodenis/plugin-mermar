package com.dsg.nexusmod.network;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Provedor em memória usado nos testes de contrato da API: implementa o
 * contrato sem sockets para validar ciclo de vida, correlação, eventos e
 * falhas.
 */
public final class ProvedorRedeEmMemoria implements ProvedorRede {

	/** Ganchos de simulação de queda disponíveis apenas para testes. */
	public interface SessaoTeste {

		void desconectarParaTeste();

		void reconectandoParaTeste();
	}

	private final Executor executor;
	private final Map<Integer, SalaMemoria> salas = new LinkedHashMap<>();
	private final AtomicInteger proximaPorta = new AtomicInteger(41000);
	private final AtomicInteger sequenciaSessao = new AtomicInteger();
	private volatile boolean fechado;

	public ProvedorRedeEmMemoria(Executor executor) {
		this.executor = Objects.requireNonNull(executor, "executor é obrigatório");
	}

	@Override
	public String idProvedor() {
		return "memoria";
	}

	@Override
	public Set<CapacidadeRede> capacidades() throws FalhaRedeException {
		return Set.of(CapacidadeRede.SALA_LOCAL, CapacidadeRede.PUBLICACAO_INTERNET);
	}

	@Override
	public SessaoRede criarSala(OpcoesSala opcoes) throws FalhaRedeException {
		Objects.requireNonNull(opcoes, "opções são obrigatórias");
		if (fechado) {
			throw new FalhaRedeException(FalhaRedeException.PROVEDOR_INDISPONIVEL, "Provedor fechado");
		}
		int porta = opcoes.porta() == 0 ? proximaPorta.getAndIncrement() : opcoes.porta();
		synchronized (salas) {
			if (salas.containsKey(porta)) {
				throw new FalhaRedeException(FalhaRedeException.CONEXAO_RECUSADA, "Porta já em uso: " + porta);
			}
			String salaId = "S" + sequenciaSessao.incrementAndGet();
			SalaMemoria sala = new SalaMemoria(salaId, opcoes, porta);
			SessaoMemoria host = new SessaoMemoria(this, sala, "J1", opcoes.nomeSala(), true, true,
					opcoes.senha());
			sala.host = host;
			sala.jogadores.put(host.jogadorId, host);
			host.estadoSala = sala.estado();
			salas.put(porta, sala);
			return host;
		}
	}

	@Override
	public SessaoRede entrar(OpcoesEntrada opcoes) throws FalhaRedeException {
		Objects.requireNonNull(opcoes, "opções são obrigatórias");
		if (fechado) {
			throw new FalhaRedeException(FalhaRedeException.PROVEDOR_INDISPONIVEL, "Provedor fechado");
		}
		SalaMemoria sala;
		synchronized (salas) {
			sala = salas.get(opcoes.porta());
		}
		if (sala == null) {
			throw new FalhaRedeException(FalhaRedeException.SALA_NAO_ENCONTRADA,
					"Sala não encontrada em " + opcoes.host() + ":" + opcoes.porta());
		}
		synchronized (sala) {
			if (sala.fechada) {
				throw new FalhaRedeException(FalhaRedeException.SALA_NAO_ENCONTRADA, "Sala encerrada");
			}
			if (!sala.opcoes.gameId().equals(opcoes.gameId())) {
				throw new FalhaRedeException(FalhaRedeException.JOGO_INCOMPATIVEL,
						"Jogo incompatível: esperado " + sala.opcoes.gameId() + ", recebido " + opcoes.gameId());
			}
			if (!sala.opcoes.versaoProtocolo().compativelCom(opcoes.versaoProtocolo())) {
				throw new FalhaRedeException(FalhaRedeException.VERSAO_INCOMPATIVEL,
						"Versão de protocolo incompatível: sala " + sala.opcoes.versaoProtocolo() + ", cliente "
								+ opcoes.versaoProtocolo());
			}
			if (!sala.opcoes.senha().isEmpty() && !sala.opcoes.senha().equals(opcoes.senha())) {
				throw new FalhaRedeException(FalhaRedeException.SENHA_INVALIDA, "Senha da sala inválida");
			}
			if (sala.iniciada) {
				throw new FalhaRedeException(FalhaRedeException.PARTIDA_JA_INICIADA,
						"A partida já foi iniciada; entrada não é permitida");
			}
			if (sala.jogadores.size() >= sala.opcoes.limiteMaximoJogadores()) {
				throw new FalhaRedeException(FalhaRedeException.SALA_CHEIA, "Sala cheia");
			}
			int numero = sala.proximoJogador++;
			String jogadorId = "J" + numero;
			SessaoMemoria convidado = new SessaoMemoria(this, sala, jogadorId, opcoes.nome(), false, true, "");
			sala.jogadores.put(jogadorId, convidado);
			convidado.estadoConexao = EstadoConexaoRede.CONECTADO;
			SessaoMemoria host = sala.host;
			sala.publicarAtualizacao();
			host.dispararJogadorEntrou(convidado.jogadorRede());
			return convidado;
		}
	}

	@Override
	public void fechar() {
		if (fechado) {
			return;
		}
		fechado = true;
		List<SessaoMemoria> copias = new ArrayList<>();
		synchronized (salas) {
			for (SalaMemoria sala : salas.values()) {
				copias.addAll(sala.jogadores.values());
			}
			salas.clear();
		}
		for (SessaoMemoria sessao : copias) {
			sessao.estadoConexao = EstadoConexaoRede.DESCONECTADO;
			sessao.dispararConexao(EstadoConexaoRede.DESCONECTADO, "Provedor encerrado");
		}
	}

	Executor executor() {
		return executor;
	}

	private static final class SalaMemoria {

		private final String id;
		private final OpcoesSala opcoes;
		private final int porta;
		private final Map<String, SessaoMemoria> jogadores = new LinkedHashMap<>();
		private SessaoMemoria host;
		private boolean iniciada;
		private boolean fechada;
		private int proximoJogador = 2;

		private SalaMemoria(String id, OpcoesSala opcoes, int porta) {
			this.id = id;
			this.opcoes = opcoes;
			this.porta = porta;
		}

		private EstadoSalaRede estado() {
			List<JogadorRede> lista = new ArrayList<>();
			for (SessaoMemoria sessao : jogadores.values()) {
				lista.add(sessao.jogadorRede());
			}
			return new EstadoSalaRede(id, opcoes.gameId(), opcoes.versaoProtocolo(), opcoes.nomeSala(),
					host.jogadorId, iniciada, opcoes.limiteMinimoJogadores(),
					opcoes.limiteMaximoJogadores(), lista);
		}

		private void publicarAtualizacao() {
			EstadoSalaRede estado = estado();
			for (SessaoMemoria sessao : new ArrayList<>(jogadores.values())) {
				sessao.estadoSala = estado;
				sessao.dispararAtualizacao(estado);
			}
		}
	}

	private static final class SessaoMemoria implements SessaoRede, SessaoTeste {

		private final ProvedorRedeEmMemoria provedor;
		private final SalaMemoria sala;
		private final String id;
		private final String jogadorId;
		private final String nome;
		private final boolean anfitriao;
		private final String token;
		private final CopyOnWriteArrayList<Inscricao> ouvintes = new CopyOnWriteArrayList<>();
		private volatile EstadoConexaoRede estadoConexao;
		private volatile EstadoSalaRede estadoSala;
		private volatile boolean fechada;
		private volatile boolean pronto;
		private volatile boolean conectado;

		private SessaoMemoria(ProvedorRedeEmMemoria provedor, SalaMemoria sala, String jogadorId, String nome,
				boolean anfitriao, boolean conectado, String senha) {
			this.provedor = provedor;
			this.sala = sala;
			this.id = "sessao-" + provedor.sequenciaSessao.incrementAndGet();
			this.jogadorId = jogadorId;
			this.nome = nome == null || nome.isBlank() ? "Jogador" : nome.trim();
			this.anfitriao = anfitriao;
			this.conectado = conectado;
			this.token = "token-" + jogadorId;
			this.estadoConexao = conectado ? EstadoConexaoRede.CONECTADO : EstadoConexaoRede.DESCONECTADO;
			if (anfitriao) {
				this.pronto = true;
			}
		}

		private JogadorRede jogadorRede() {
			return new JogadorRede(jogadorId, nome, anfitriao, pronto, conectado && !fechada);
		}

		@Override
		public String id() {
			return id;
		}

		@Override
		public String idJogador() {
			return jogadorId;
		}

		@Override
		public String idSala() {
			return sala == null ? "" : sala.id;
		}

		@Override
		public boolean anfitriao() {
			return anfitriao;
		}

		@Override
		public boolean conectada() {
			return conectado && !fechada && estadoConexao == EstadoConexaoRede.CONECTADO;
		}

		@Override
		public EstadoConexaoRede estadoConexao() {
			return estadoConexao;
		}

		@Override
		public Optional<EstadoSalaRede> sala() {
			return Optional.ofNullable(estadoSala);
		}

		@Override
		public List<String> enderecosLocais() {
			return anfitriao ? List.of("127.0.0.1") : List.of();
		}

		@Override
		public int portaLocal() {
			return anfitriao ? sala.porta : 0;
		}

		@Override
		public AssinaturaRede assinar(OuvinteRede ouvinte) {
			Objects.requireNonNull(ouvinte, "ouvinte é obrigatório");
			Inscricao inscricao = new Inscricao(ouvinte);
			ouvintes.add(inscricao);
			EstadoSalaRede atual = estadoSala;
			EstadoConexaoRede estado = estadoConexao;
			provedor.executor.execute(() -> {
				if (!inscricao.ativa()) {
					return;
				}
				if (atual != null) {
					if (anfitriao) {
						ouvinte.aoCriarSala(atual);
					} else {
						ouvinte.aoAtualizarSala(atual);
					}
				}
				ouvinte.aoMudarConexao(estado, "");
			});
			return inscricao;
		}

		@Override
		public void marcarPronto(boolean novoPronto) throws FalhaRedeException {
			exigirConectada();
			synchronized (sala) {
				if (sala.iniciada) {
					throw new FalhaRedeException(FalhaRedeException.PARTIDA_JA_INICIADA,
							"Não é possível alterar a prontidão após o início");
				}
				pronto = novoPronto;
				sala.publicarAtualizacao();
			}
		}

		@Override
		public void iniciar() throws FalhaRedeException {
			exigirConectada();
			if (!anfitriao) {
				throw new FalhaRedeException(FalhaRedeException.NAO_ANFITRIAO,
						"Somente o anfitrião pode iniciar a partida");
			}
			synchronized (sala) {
				if (sala.iniciada) {
					throw new FalhaRedeException(FalhaRedeException.PARTIDA_JA_INICIADA, "Partida já iniciada");
				}
				sala.iniciada = true;
				sala.publicarAtualizacao();
			}
		}

		@Override
		public void enviar(MensagemRede mensagem) throws FalhaRedeException {
			exigirConectada();
			validarMensagem(mensagem);
			if (anfitriao) {
				synchronized (sala) {
					for (SessaoMemoria sessao : new ArrayList<>(sala.jogadores.values())) {
						if (sessao != this && sessao.conectada()) {
							sessao.dispararMensagem(new MensagemRecebida(jogadorId, mensagem));
						}
					}
				}
				return;
			}
			SessaoMemoria host = sala.host;
			host.dispararMensagem(new MensagemRecebida(jogadorId, mensagem));
		}

		@Override
		public void enviarPara(String idJogadorDestino, MensagemRede mensagem) throws FalhaRedeException {
			exigirConectada();
			if (!anfitriao) {
				throw new FalhaRedeException(FalhaRedeException.NAO_ANFITRIAO,
						"Somente o anfitrião pode enviar a um jogador específico");
			}
			validarMensagem(mensagem);
			SessaoMemoria destino;
			synchronized (sala) {
				destino = sala.jogadores.get(idJogadorDestino);
			}
			if (destino == null) {
				throw new FalhaRedeException(FalhaRedeException.IDENTIDADE_INVALIDA,
						"Jogador desconhecido na sala: " + idJogadorDestino);
			}
			destino.dispararMensagem(new MensagemRecebida(jogadorId, mensagem));
		}

		private void validarMensagem(MensagemRede mensagem) throws FalhaRedeException {
			if (mensagem == null) {
				throw new FalhaRedeException(FalhaRedeException.PAYLOAD_INVALIDO, "Mensagem ausente");
			}
			if (!sala.opcoes.gameId().equals(mensagem.gameId())) {
				throw new FalhaRedeException(FalhaRedeException.JOGO_INCOMPATIVEL,
						"Mensagem de outro jogo: " + mensagem.gameId());
			}
			if (!sala.opcoes.versaoProtocolo().compativelCom(mensagem.versaoProtocolo())) {
				throw new FalhaRedeException(FalhaRedeException.VERSAO_INCOMPATIVEL,
						"Mensagem com versão incompatível: " + mensagem.versaoProtocolo());
			}
		}

		@Override
		public void desconectar() throws FalhaRedeException {
			if (fechada) {
				throw new FalhaRedeException(FalhaRedeException.CONEXAO_RECUSADA, "Sessão encerrada");
			}
			synchronized (sala) {
				conectado = false;
				estadoConexao = EstadoConexaoRede.DESCONECTADO;
				sala.publicarAtualizacao();
			}
			dispararConexao(EstadoConexaoRede.DESCONECTADO, "Desconectado; identidade preservada");
		}

		@Override
		public void reconectar() throws FalhaRedeException {
			if (fechada) {
				throw new FalhaRedeException(FalhaRedeException.CONEXAO_RECUSADA, "Sessão encerrada");
			}
			if (anfitriao) {
				synchronized (sala) {
					conectado = true;
					estadoConexao = EstadoConexaoRede.CONECTADO;
					sala.publicarAtualizacao();
				}
				dispararConexao(EstadoConexaoRede.CONECTADO, "Sessão do anfitrião ativa");
				return;
			}
			synchronized (sala) {
				if (!sala.jogadores.containsKey(jogadorId)) {
					throw new FalhaRedeException(FalhaRedeException.IDENTIDADE_INVALIDA,
							"Identidade não pertence mais à sala");
				}
				estadoConexao = EstadoConexaoRede.CONECTADO;
				conectado = true;
				sala.publicarAtualizacao();
				dispararConexao(EstadoConexaoRede.CONECTADO, "Reconectado como " + jogadorId);
			}
		}

		@Override
		public void sair() throws FalhaRedeException {
			if (fechada) {
				return;
			}
			synchronized (sala) {
				sala.jogadores.remove(jogadorId);
				if (anfitriao) {
					sala.fechada = true;
					List<SessaoMemoria> restantes = new ArrayList<>(sala.jogadores.values());
					sala.jogadores.clear();
					for (SessaoMemoria convidado : restantes) {
						convidado.fechada = true;
						convidado.conectado = false;
						convidado.estadoConexao = EstadoConexaoRede.DESCONECTADO;
						convidado.dispararConexao(EstadoConexaoRede.DESCONECTADO, "Sala encerrada");
					}
				} else {
					sala.host.dispararJogadorSaiu(jogadorRede());
					sala.publicarAtualizacao();
				}
			}
			fechada = true;
			conectado = false;
			estadoConexao = EstadoConexaoRede.DESCONECTADO;
		}

		@Override
		public void fechar() {
			if (fechada) {
				return;
			}
			try {
				sair();
			} catch (FalhaRedeException ignored) {
				fechada = true;
				conectado = false;
				estadoConexao = EstadoConexaoRede.DESCONECTADO;
			}
		}

		@Override
		public CompletableFuture<EnderecoPublico> publicar(String token) {
			if (!anfitriao || fechada) {
				return CompletableFuture.failedFuture(
						new FalhaRedeException(FalhaRedeException.NAO_ANFITRIAO,
								"Apenas o anfitrião com sala ativa pode publicar"));
			}
			return CompletableFuture.completedFuture(
					new EnderecoPublico("publico.localhost", 443, "https://publico.localhost/sala/" + sala.id));
		}

		@Override
		public void desconectarParaTeste() {
			synchronized (sala) {
				conectado = false;
				estadoConexao = EstadoConexaoRede.DESCONECTADO;
				sala.publicarAtualizacao();
			}
			dispararConexao(EstadoConexaoRede.DESCONECTADO, "Conexão perdida");
		}

		@Override
		public void reconectandoParaTeste() {
			estadoConexao = EstadoConexaoRede.RECONECTANDO;
			dispararConexao(EstadoConexaoRede.RECONECTANDO, "Reconectando");
		}

		private void exigirConectada() throws FalhaRedeException {
			if (!conectada()) {
				throw new FalhaRedeException(FalhaRedeException.NAO_CONECTADO, "Sessão não está conectada");
			}
		}

		private void dispararAtualizacao(EstadoSalaRede estado) {
			disparar(ouvinte -> ouvinte.aoAtualizarSala(estado));
		}

		private void dispararJogadorEntrou(JogadorRede jogador) {
			disparar(ouvinte -> ouvinte.aoJogadorEntrou(jogador));
		}

		private void dispararJogadorSaiu(JogadorRede jogador) {
			disparar(ouvinte -> ouvinte.aoJogadorSaiu(jogador));
		}

		private void dispararConexao(EstadoConexaoRede estado, String detalhe) {
			disparar(ouvinte -> ouvinte.aoMudarConexao(estado, detalhe));
		}

		private void dispararMensagem(MensagemRecebida mensagem) {
			disparar(ouvinte -> ouvinte.aoReceberMensagem(mensagem));
		}

		private void disparar(java.util.function.Consumer<OuvinteRede> acao) {
			provedor.executor.execute(() -> {
				for (Inscricao inscricao : ouvintes) {
					if (!inscricao.ativa()) {
						continue;
					}
					try {
						acao.accept(inscricao.ouvinte);
					} catch (RuntimeException e) {
						for (Inscricao outro : ouvintes) {
							if (outro != inscricao && outro.ativa()) {
								try {
									outro.ouvinte.aoFalhar(new ErroRede(FalhaRedeException.ERRO_INTERNO,
											"Ouvinte falhou: " + e.getMessage()));
								} catch (RuntimeException ignored) {
								}
							}
						}
					}
				}
			});
		}
	}

	private static final class Inscricao implements AssinaturaRede {

		private final OuvinteRede ouvinte;
		private final AtomicBoolean ativa = new AtomicBoolean(true);

		private Inscricao(OuvinteRede ouvinte) {
			this.ouvinte = ouvinte;
		}

		@Override
		public void cancelar() {
			ativa.set(false);
		}

		@Override
		public boolean ativa() {
			return ativa.get();
		}
	}
}
