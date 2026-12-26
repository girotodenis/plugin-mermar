package com.dsg.nexusmod.network.provedor;

import java.io.EOFException;
import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.network.EstadoSalaRede;
import com.dsg.nexusmod.network.FalhaRedeException;
import com.dsg.nexusmod.network.JogadorRede;
import com.dsg.nexusmod.network.MensagemRede;
import com.dsg.nexusmod.network.OpcoesSala;
import com.dsg.nexusmod.network.VersaoProtocolo;
import com.dsg.nexusmod.network.rpc.JsonRede;

/**
 * Servidor genérico de uma sala: aceita conexões TCP, gerencia entrada,
 * prontidão, início e mensagens opacas com heartbeat. Nenhum tipo de jogo ou
 * regra de gameplay vive aqui.
 */
final class SalaServidorRede implements AutoCloseable {

	private static final Logger LOG = LoggerFactory.getLogger(SalaServidorRede.class);

	private final String salaId;
	private final OpcoesSala opcoes;
	private final ConfiguracaoProvedorRede config;
	private final SessaoAnfitriaRede anfitriao;
	private final ServerSocket serverSocket;
	private final ScheduledExecutorService agendador;
	private final Object lock = new Object();
	private final Map<String, MembroRede> membros = new LinkedHashMap<>();
	private final Map<String, ConexaoServidor> conexoesPorJogador = new HashMap<>();
	private final Set<ConexaoServidor> todasConexoes = new HashSet<>();
	private final Senha senha;
	private final String anfitriaoId = "J1";
	private final String tokenAnfitriao = UUID.randomUUID().toString();
	private final AtomicBoolean iniciado = new AtomicBoolean();
	private final AtomicBoolean fechado = new AtomicBoolean();
	private long proximoIndiceJogador = 2;
	private boolean iniciada;

	SalaServidorRede(String salaId, OpcoesSala opcoes, ConfiguracaoProvedorRede config,
			SessaoAnfitriaRede anfitriao) throws IOException {
		this.salaId = salaId;
		this.opcoes = opcoes;
		this.config = config;
		this.anfitriao = anfitriao;
		this.senha = Senha.de(opcoes.senha());
		membros.put(anfitriaoId, new MembroRede(anfitriaoId, opcoes.nomeAnfitriao(), true, true, true,
				tokenAnfitriao));
		ServerSocket socket = new ServerSocket();
		try {
			socket.setReuseAddress(true);
			socket.bind(new InetSocketAddress(opcoes.porta()));
		} catch (IOException | RuntimeException e) {
			try {
				socket.close();
			} catch (IOException ignored) {
			}
			throw e;
		}
		this.serverSocket = socket;
		this.agendador = Executors.newSingleThreadScheduledExecutor(roda -> {
			Thread thread = new Thread(roda, "nexusmod-network-heartbeat-servidor-" + salaId);
			thread.setDaemon(true);
			return thread;
		});
	}

	void iniciar() {
		if (fechado.get()) {
			throw new IllegalStateException("Sala já encerrada");
		}
		if (!iniciado.compareAndSet(false, true)) {
			return;
		}
		Thread.ofVirtual().name("nexusmod-network-aceitador-" + salaId).start(this::aceitarConexoes);
	}

	private void aceitarConexoes() {
		while (!fechado.get() && !serverSocket.isClosed()) {
			try {
				Socket socket = serverSocket.accept();
				socket.setTcpNoDelay(true);
				ConexaoServidor conexao = new ConexaoServidor(socket);
				synchronized (lock) {
					if (fechado.get()) {
						conexao.encerrarLocal("servidor encerrado");
						return;
					}
					todasConexoes.add(conexao);
				}
				conexao.iniciar();
			} catch (IOException e) {
				if (fechado.get() || serverSocket.isClosed()) {
					return;
				}
				LOG.warn("Falha ao aceitar conexão na sala {}: {}", salaId, e.getMessage());
			}
		}
	}

	private void processar(ConexaoServidor conexao, QuadroRede quadro) {
		try {
			if (!opcoes.gameId().equals(quadro.jogo())) {
				throw new FalhaRedeException(FalhaRedeException.JOGO_INCOMPATIVEL,
						"Jogo incompatível: esperado " + opcoes.gameId() + ", recebido " + quadro.jogo());
			}
			if (!opcoes.versaoProtocolo().compativelCom(quadro.versao())) {
				throw new FalhaRedeException(FalhaRedeException.VERSAO_INCOMPATIVEL,
						"Versão de protocolo incompatível: sala " + opcoes.versaoProtocolo() + ", cliente "
								+ quadro.versao());
			}
			String autenticado = conexao.membroId;
			if (autenticado != null && !quadro.jogador().isEmpty() && !autenticado.equals(quadro.jogador())) {
				throw new FalhaRedeException(FalhaRedeException.IDENTIDADE_INVALIDA,
						"Identidade do quadro não corresponde à conexão autenticada");
			}
			switch (quadro.tipo()) {
			case PING -> responderPing(conexao, quadro);
			case PONG -> {
			}
			case ENTRAR -> tratarEntrar(conexao, quadro);
			case PRONTO -> tratarPronto(conexao, quadro);
			case INICIAR -> throw new FalhaRedeException(FalhaRedeException.NAO_ANFITRIAO,
					"Somente o anfitrião pode iniciar a partida");
			case MENSAGEM -> tratarMensagem(conexao, quadro);
			case SAIR -> tratarSair(conexao);
			default -> throw new FalhaRedeException(FalhaRedeException.PAYLOAD_INVALIDO,
					"Tipo de quadro não aceito pelo servidor: " + quadro.tipo());
			}
		} catch (FalhaRedeException e) {
			enviarErro(conexao, e.codigo(), e.getMessage());
			if (quadro.tipo() == TipoQuadro.ENTRAR) {
				conexao.encerrarLocal("entrada recusada: " + e.codigo());
			}
		} catch (RuntimeException e) {
			LOG.warn("Quadro inválido na sala {}: {}", salaId, e.getMessage());
			enviarErro(conexao, FalhaRedeException.PAYLOAD_INVALIDO, "Quadro inválido: " + e.getMessage());
			if (quadro.tipo() == TipoQuadro.ENTRAR) {
				conexao.encerrarLocal("entrada inválida");
			}
		}
	}

	private void responderPing(ConexaoServidor conexao, QuadroRede quadro) {
		enviar(conexao, new QuadroRede(quadro.jogo(), quadro.versao(), TipoQuadro.PONG, salaId,
				conexao.membroId == null ? "" : conexao.membroId, 0, "", quadro.payload()));
	}

	private void tratarEntrar(ConexaoServidor conexao, QuadroRede quadro) throws FalhaRedeException {
		if (conexao.membroId != null) {
			throw new FalhaRedeException(FalhaRedeException.IDENTIDADE_INVALIDA, "Conexão já autenticada");
		}
		JsonObject payload = quadro.payloadJson();
		String nome = payload.getString("nome").map(String::trim).orElse("");
		String token = payload.getString("tokenReconexao").map(String::trim).orElse("");
		String idInformado = payload.getString("jogadorId").map(String::trim).orElse("");
		if (!token.isEmpty()) {
			if (idInformado.isEmpty()) {
				idInformado = quadro.jogador().trim();
			}
			if (idInformado.isEmpty()) {
				throw new FalhaRedeException(FalhaRedeException.IDENTIDADE_INVALIDA,
						"Reconexão exige a identificação e o token do jogador");
			}
			MembroRede membro;
			ConexaoServidor anterior;
			synchronized (lock) {
				if (fechado.get()) {
					throw new FalhaRedeException(FalhaRedeException.SALA_NAO_ENCONTRADA, "Sala encerrada");
				}
				membro = membros.get(idInformado);
				if (membro == null || !membro.token.equals(token)) {
					throw new FalhaRedeException(FalhaRedeException.IDENTIDADE_INVALIDA,
							"Identificação ou token de reconexão inválido");
				}
				membro.conectado = true;
				anterior = conexoesPorJogador.put(membro.id, conexao);
				conexao.membroId = membro.id;
				if (anterior != null && anterior != conexao) {
					anterior.membroId = null;
				}
			}
			if (anterior != null && anterior != conexao) {
				anterior.encerrarLocal("conexão substituída");
			}
			EstadoSalaRede estado = estado();
			enviarBemVindo(conexao, membro, estado);
			difundirEstadoSala(estado);
			anfitriao.receberJogadorEntrou(membro.jogador());
			anfitriao.receberAtualizacao(estado);
			return;
		}
		String senhaInformada = payload.getString("senha").orElse("");
		if (senha != null && !senha.confere(senhaInformada)) {
			throw new FalhaRedeException(FalhaRedeException.SENHA_INVALIDA, "Senha da sala inválida");
		}
		if (nome.isEmpty()) {
			throw new FalhaRedeException(FalhaRedeException.PAYLOAD_INVALIDO, "Nome do jogador é obrigatório");
		}
		MembroRede novo;
		synchronized (lock) {
			if (fechado.get()) {
				throw new FalhaRedeException(FalhaRedeException.SALA_NAO_ENCONTRADA, "Sala encerrada");
			}
			if (iniciada) {
				throw new FalhaRedeException(FalhaRedeException.PARTIDA_JA_INICIADA,
						"A partida já foi iniciada; entrada de novo jogador não é permitida");
			}
			if (membros.size() >= opcoes.limiteMaximoJogadores()) {
				throw new FalhaRedeException(FalhaRedeException.SALA_CHEIA,
						"Sala cheia: máximo de " + opcoes.limiteMaximoJogadores() + " participantes");
			}
			String id = "J" + proximoIndiceJogador++;
			novo = new MembroRede(id, nome, false, false, true, UUID.randomUUID().toString());
			membros.put(id, novo);
			conexoesPorJogador.put(id, conexao);
			conexao.membroId = id;
		}
		EstadoSalaRede estado = estado();
		enviarBemVindo(conexao, novo, estado);
		difundirEstadoSala(estado);
		anfitriao.receberJogadorEntrou(novo.jogador());
		anfitriao.receberAtualizacao(estado);
	}

	private void enviarBemVindo(ConexaoServidor conexao, MembroRede membro, EstadoSalaRede estado) {
		JsonObject payload = JsonObject.builder()
				.put("jogadorId", membro.id)
				.put("tokenReconexao", membro.token)
				.put("sala", JsonRede.estadoParaJson(estado))
				.build();
		enviar(conexao, new QuadroRede(opcoes.gameId(), opcoes.versaoProtocolo(), TipoQuadro.BEM_VINDO, salaId,
				membro.id, 0, "", JsonTexto.paraTexto(payload)));
	}

	private void tratarPronto(ConexaoServidor conexao, QuadroRede quadro) throws FalhaRedeException {
		String membroId = exigirAutenticado(conexao);
		boolean pronto = quadro.payloadJson().getBoolean("pronto").orElseThrow(
				() -> new FalhaRedeException(FalhaRedeException.PAYLOAD_INVALIDO,
						"Campo 'pronto' booleano é obrigatório"));
		EstadoSalaRede estado;
		synchronized (lock) {
			if (iniciada) {
				throw new FalhaRedeException(FalhaRedeException.PARTIDA_JA_INICIADA,
						"Não é possível alterar a prontidão após o início da partida");
			}
			MembroRede membro = membros.get(membroId);
			if (membro == null) {
				throw new FalhaRedeException(FalhaRedeException.IDENTIDADE_INVALIDA,
						"Jogador não pertence à sala: " + membroId);
			}
			membro.pronto = pronto;
			estado = estado();
		}
		difundirEstadoSala(estado);
		anfitriao.receberAtualizacao(estado);
	}

	private void tratarMensagem(ConexaoServidor conexao, QuadroRede quadro) throws FalhaRedeException {
		String membroId = exigirAutenticado(conexao);
		if (quadro.mensagemTipo().isBlank()) {
			throw new FalhaRedeException(FalhaRedeException.PAYLOAD_INVALIDO, "Tipo da mensagem é obrigatório");
		}
		MensagemRede mensagem = new MensagemRede(opcoes.gameId(), opcoes.versaoProtocolo(),
				quadro.mensagemTipo(), quadro.payload(), quadro.sequencia());
		anfitriao.receberMensagem(membroId, mensagem);
	}

	private void tratarSair(ConexaoServidor conexao) {
		String membroId = conexao.membroId;
		EstadoSalaRede estado;
		JogadorRede removido = null;
		boolean atualizar;
		synchronized (lock) {
			if (membroId == null) {
				return;
			}
			conexao.membroId = null;
			conexoesPorJogador.remove(membroId, conexao);
			MembroRede membro = membros.get(membroId);
			if (!iniciada) {
				membros.remove(membroId);
				removido = membro == null ? null
						: new JogadorRede(membro.id, membro.nome, membro.anfitriao, membro.pronto, false);
			} else if (membro != null) {
				membro.conectado = false;
			}
			estado = estado();
			atualizar = true;
		}
		if (atualizar) {
			difundirEstadoSala(estado);
			if (removido != null) {
				anfitriao.receberJogadorSaiu(removido);
			}
			anfitriao.receberAtualizacao(estado);
		}
		conexao.encerrarLocal("cliente saiu");
	}

	private String exigirAutenticado(ConexaoServidor conexao) throws FalhaRedeException {
		String id = conexao.membroId;
		if (id == null) {
			throw new FalhaRedeException(FalhaRedeException.IDENTIDADE_INVALIDA,
					"Conexão ainda não foi autenticada na sala");
		}
		return id;
	}

	private void enviarErro(ConexaoServidor conexao, String codigo, String mensagem) {
		JsonObject payload = JsonObject.builder()
				.put("codigo", codigo == null ? FalhaRedeException.ERRO_INTERNO : codigo)
				.put("mensagem", mensagem == null ? "Erro na sala" : mensagem)
				.build();
		enviar(conexao, new QuadroRede(opcoes.gameId(), opcoes.versaoProtocolo(), TipoQuadro.ERRO, salaId,
				conexao.membroId == null ? "" : conexao.membroId, 0, "", JsonTexto.paraTexto(payload)));
	}

	private boolean enviar(ConexaoServidor conexao, QuadroRede quadro) {
		if (!conexao.ativa.get()) {
			return false;
		}
		try {
			conexao.canal.enviar(quadro);
			return true;
		} catch (IOException e) {
			conexao.encerrarLocal("falha ao enviar: " + e.getMessage());
			return false;
		}
	}

	private void difundirEstadoSala(EstadoSalaRede estado) {
		QuadroRede quadro = new QuadroRede(opcoes.gameId(), opcoes.versaoProtocolo(), TipoQuadro.ESTADO_SALA,
				salaId, "", 0, "", JsonTexto.paraTexto(JsonRede.estadoParaJson(estado)));
		List<ConexaoServidor> destinos;
		synchronized (lock) {
			destinos = new ArrayList<>(conexoesPorJogador.values());
		}
		for (ConexaoServidor conexao : destinos) {
			enviar(conexao, quadro);
		}
	}

	private MembroRede membro(String id) throws FalhaRedeException {
		synchronized (lock) {
			MembroRede membro = membros.get(id);
			if (membro == null) {
				throw new FalhaRedeException(FalhaRedeException.IDENTIDADE_INVALIDA,
						"Jogador desconhecido na sala: " + id);
			}
			return membro;
		}
	}

	EstadoSalaRede estado() {
		synchronized (lock) {
			List<JogadorRede> jogadores = new ArrayList<>(membros.size());
			for (MembroRede membro : membros.values()) {
				jogadores.add(membro.jogador());
			}
			return new EstadoSalaRede(salaId, opcoes.gameId(), opcoes.versaoProtocolo(), opcoes.nomeSala(),
					anfitriaoId, iniciada, opcoes.limiteMinimoJogadores(), opcoes.limiteMaximoJogadores(),
					jogadores);
		}
	}

	void marcarProntoAnfitriao(boolean pronto) throws FalhaRedeException {
		EstadoSalaRede estado;
		synchronized (lock) {
			if (fechado.get()) {
				throw new FalhaRedeException(FalhaRedeException.SALA_NAO_ENCONTRADA, "Sala encerrada");
			}
			if (iniciada) {
				throw new FalhaRedeException(FalhaRedeException.PARTIDA_JA_INICIADA,
						"Não é possível alterar a prontidão após o início da partida");
			}
			membros.get(anfitriaoId).pronto = pronto;
			estado = estado();
		}
		difundirEstadoSala(estado);
		anfitriao.receberAtualizacao(estado);
	}

	void iniciarPartidaAnfitriao() throws FalhaRedeException {
		EstadoSalaRede estado;
		synchronized (lock) {
			if (fechado.get()) {
				throw new FalhaRedeException(FalhaRedeException.SALA_NAO_ENCONTRADA, "Sala encerrada");
			}
			if (iniciada) {
				throw new FalhaRedeException(FalhaRedeException.PARTIDA_JA_INICIADA, "A partida já foi iniciada");
			}
			iniciada = true;
			estado = estado();
		}
		difundirEstadoSala(estado);
		anfitriao.receberAtualizacao(estado);
	}

	void enviarDoAnfitriao(MensagemRede mensagem) throws FalhaRedeException {
		validarMensagem(mensagem);
		QuadroRede quadro = quadroMensagem(anfitriaoId, mensagem);
		List<ConexaoServidor> destinos;
		synchronized (lock) {
			destinos = new ArrayList<>(conexoesPorJogador.values());
		}
		for (ConexaoServidor conexao : destinos) {
			if (conexao.membroId != null) {
				enviar(conexao, quadro);
			}
		}
	}

	void enviarDoAnfitriaoPara(String membroDestino, MensagemRede mensagem) throws FalhaRedeException {
		validarMensagem(mensagem);
		ConexaoServidor conexao;
		synchronized (lock) {
			membro(membroDestino);
			conexao = conexoesPorJogador.get(membroDestino);
		}
		if (conexao == null || !conexao.ativa.get()) {
			throw new FalhaRedeException(FalhaRedeException.NAO_CONECTADO,
					"Jogador não está conectado: " + membroDestino);
		}
		if (!enviar(conexao, quadroMensagem(anfitriaoId, mensagem))) {
			throw new FalhaRedeException(FalhaRedeException.NAO_CONECTADO,
					"Falha ao enviar para " + membroDestino);
		}
	}

	private QuadroRede quadroMensagem(String remetente, MensagemRede mensagem) {
		return new QuadroRede(opcoes.gameId(), opcoes.versaoProtocolo(), TipoQuadro.MENSAGEM, salaId, remetente,
				mensagem.sequencia(), mensagem.tipo(), mensagem.payload());
	}

	private void validarMensagem(MensagemRede mensagem) throws FalhaRedeException {
		if (mensagem == null) {
			throw new FalhaRedeException(FalhaRedeException.PAYLOAD_INVALIDO, "Mensagem ausente");
		}
		if (!opcoes.gameId().equals(mensagem.gameId())) {
			throw new FalhaRedeException(FalhaRedeException.JOGO_INCOMPATIVEL,
					"Mensagem de outro jogo: " + mensagem.gameId());
		}
		if (!opcoes.versaoProtocolo().compativelCom(mensagem.versaoProtocolo())) {
			throw new FalhaRedeException(FalhaRedeException.VERSAO_INCOMPATIVEL,
					"Mensagem com versão incompatível: " + mensagem.versaoProtocolo());
		}
	}

	private void encerrarConexao(ConexaoServidor conexao) {
		if (!conexao.ativa.compareAndSet(true, false)) {
			return;
		}
		conexao.fecharRecursos();
		EstadoSalaRede estado = null;
		boolean atualizar = false;
		synchronized (lock) {
			todasConexoes.remove(conexao);
			String membroId = conexao.membroId;
			if (!fechado.get() && membroId != null && conexoesPorJogador.get(membroId) == conexao) {
				conexoesPorJogador.remove(membroId);
				MembroRede membro = membros.get(membroId);
				if (membro != null && membro.conectado) {
					membro.conectado = false;
					atualizar = true;
				}
			}
			if (atualizar) {
				estado = estado();
			}
		}
		if (atualizar) {
			difundirEstadoSala(estado);
			anfitriao.receberAtualizacao(estado);
		}
	}

	String salaId() {
		return salaId;
	}

	String anfitriaoId() {
		return anfitriaoId;
	}

	int portaLocal() {
		return serverSocket.getLocalPort();
	}

	List<String> enderecosLocais() {
		return listarEnderecosIpv4Locais();
	}

	static List<String> listarEnderecosIpv4Locais() {
		LinkedHashSet<String> enderecos = new LinkedHashSet<>();
		try {
			Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
			if (interfaces != null) {
				while (interfaces.hasMoreElements()) {
					NetworkInterface rede = interfaces.nextElement();
					if (!rede.isUp() || rede.isLoopback()) {
						continue;
					}
					Enumeration<InetAddress> enderecosInterface = rede.getInetAddresses();
					while (enderecosInterface.hasMoreElements()) {
						InetAddress endereco = enderecosInterface.nextElement();
						if (endereco instanceof Inet4Address && !endereco.isLoopbackAddress()) {
							enderecos.add(endereco.getHostAddress());
						}
					}
				}
			}
		} catch (SocketException e) {
			LOG.debug("Não foi possível enumerar interfaces de rede: {}", e.getMessage());
		}
		if (enderecos.isEmpty()) {
			enderecos.add("127.0.0.1");
		}
		return List.copyOf(enderecos);
	}

	@Override
	public void close() {
		if (!fechado.compareAndSet(false, true)) {
			return;
		}
		try {
			serverSocket.close();
		} catch (IOException e) {
			LOG.debug("Falha ao fechar ServerSocket: {}", e.getMessage());
		}
		List<ConexaoServidor> copia;
		synchronized (lock) {
			copia = new ArrayList<>(todasConexoes);
			conexoesPorJogador.clear();
			todasConexoes.clear();
			membros.clear();
		}
		for (ConexaoServidor conexao : copia) {
			conexao.membroId = null;
			conexao.fecharRecursos();
			conexao.ativa.set(false);
		}
		agendador.shutdownNow();
	}

	private final class ConexaoServidor {

		private final CanalMensagens canal;
		private final Heartbeat heartbeat;
		private final AtomicBoolean ativa = new AtomicBoolean(true);
		private volatile String membroId;

		private ConexaoServidor(Socket socket) throws IOException {
			this.canal = new CanalMensagens(socket.getInputStream(), socket.getOutputStream(), () -> {
				try {
					socket.close();
				} catch (IOException ignored) {
				}
			});
			this.heartbeat = new Heartbeat(config.intervaloHeartbeatMs(), config.timeoutInatividadeMs(),
					System::currentTimeMillis, agendador);
		}

		private void iniciar() {
			heartbeat.iniciar(new Heartbeat.Monitor() {
				@Override
				public void enviarPing() {
					if (!ativa.get()) {
						return;
					}
					QuadroRede ping = new QuadroRede(opcoes.gameId(), opcoes.versaoProtocolo(), TipoQuadro.PING,
							salaId, membroId == null ? "" : membroId, 0, "",
							JsonTexto.paraTexto(JsonObject.builder()
									.put("enviadoEm", java.math.BigDecimal
											.valueOf(System.currentTimeMillis()))
									.build()));
					enviar(ConexaoServidor.this, ping);
				}

				@Override
				public void aoExpirar() {
					encerrarLocal("tempo limite sem resposta (heartbeat)");
				}
			});
			Thread.ofVirtual().name("nexusmod-network-leitor-" + salaId).start(this::lerQuadros);
		}

		private void lerQuadros() {
			try {
				while (ativa.get() && !fechado.get()) {
					QuadroRede quadro = canal.receber();
					heartbeat.registrarAtividade();
					processar(this, quadro);
				}
			} catch (EOFException e) {
				// desconexão normal do cliente
			} catch (ProtocoloException e) {
				if (ativa.get()) {
					enviarErro(this, FalhaRedeException.PAYLOAD_INVALIDO, "Quadro inválido: " + e.getMessage());
				}
			} catch (IOException e) {
				if (ativa.get() && !fechado.get()) {
					LOG.debug("Conexão da sala {} encerrada: {}", salaId, e.getMessage());
				}
			} finally {
				encerrarLocal("conexão encerrada");
			}
		}

		private void encerrarLocal(String motivo) {
			if (motivo != null && LOG.isDebugEnabled()) {
				LOG.debug("Encerrando conexão da sala {}: {}", salaId, motivo);
			}
			encerrarConexao(this);
		}

		private void fecharRecursos() {
			heartbeat.close();
			canal.close();
		}
	}

	private static final class MembroRede {

		private final String id;
		private final String nome;
		private final boolean anfitriao;
		private final String token;
		private boolean pronto;
		private boolean conectado;

		private MembroRede(String id, String nome, boolean anfitriao, boolean pronto, boolean conectado,
				String token) {
			this.id = id;
			this.nome = nome;
			this.anfitriao = anfitriao;
			this.pronto = pronto;
			this.conectado = conectado;
			this.token = token;
		}

		private JogadorRede jogador() {
			return new JogadorRede(id, nome, anfitriao, pronto, conectado);
		}
	}

	private static final class Senha {

		private static final int SALT_BYTES = 16;

		private final byte[] salt;
		private final byte[] hash;

		private Senha(byte[] salt, byte[] hash) {
			this.salt = salt;
			this.hash = hash;
		}

		private static Senha de(String senha) {
			String limpa = senha == null ? "" : senha.trim();
			if (limpa.isEmpty()) {
				return null;
			}
			byte[] salt = new byte[SALT_BYTES];
			new SecureRandom().nextBytes(salt);
			return new Senha(salt, calcular(salt, limpa));
		}

		private boolean confere(String informada) {
			String limpa = informada == null ? "" : informada.trim();
			if (limpa.isEmpty()) {
				return false;
			}
			return MessageDigest.isEqual(hash, calcular(salt, limpa));
		}

		private static byte[] calcular(byte[] salt, String senha) {
			MessageDigest digest = novoDigest();
			digest.update(salt);
			digest.update(senha.getBytes(StandardCharsets.UTF_8));
			return digest.digest();
		}

		private static MessageDigest novoDigest() {
			try {
				return MessageDigest.getInstance("SHA-256");
			} catch (NoSuchAlgorithmException e) {
				throw new IllegalStateException("SHA-256 indisponível", e);
			}
		}
	}
}
