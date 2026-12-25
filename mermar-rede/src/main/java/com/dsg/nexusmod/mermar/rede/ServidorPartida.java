package com.dsg.nexusmod.mermar.rede;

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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonValue;
import com.dsg.nexusmod.mermar.dominio.Aleatoriedade;
import com.dsg.nexusmod.mermar.dominio.Capitao;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.CategoriaNpc;
import com.dsg.nexusmod.mermar.dominio.Combate;
import com.dsg.nexusmod.mermar.dominio.ControleNpc;
import com.dsg.nexusmod.mermar.dominio.MembroSala;
import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.Sala;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.Turno;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Servidor autoritativo da sala/partida sobre {@link ServerSocket}. Aceita
 * conexões, valida identidade, mantém o estado canônico no escopo da instância
 * e envia a cada participante apenas a visão autorizada. Toda I/O ocorre fora
 * da EDT, em threads virtuais e no agendador de heartbeat.
 */
public final class ServidorPartida implements AutoCloseable {

	private static final Logger LOG = LoggerFactory.getLogger(ServidorPartida.class);

	static final String ID_JOGADOR_PASSIVO = "J2";

	private final String partidaId;
	private final String anfitriaoId;
	private final String anfitriaoToken;
	private final Sala sala;
	private final BarramentoRede barramento;
	private final ConfiguracaoRede configuracao;
	private final Catalogo catalogo;
	private final Aleatoriedade aleatoriedade;
	private final List<String> jogadoresPassivos;
	private final ModoCapitaes modoCapitaes;
	private final boolean cardDrafting;
	private final SenhaSala senhaSala;
	private final ServerSocket serverSocket;
	private final ScheduledExecutorService agendador;
	private final Object lock = new Object();
	private final Map<String, ConexaoServidor> conexoesPorJogador = new HashMap<>();
	private final Set<ConexaoServidor> todasConexoes = new HashSet<>();
	private final AtomicBoolean iniciado = new AtomicBoolean();
	private final AtomicBoolean fechado = new AtomicBoolean();
	private long proximoIndiceJogador = 2;
	private volatile Partida partida;

	public ServidorPartida(String partidaId, String nomeSala, String anfitriaoNome, int porta,
			ConfiguracaoRede configuracao, BarramentoRede barramento) throws IOException {
		this(partidaId, nomeSala, anfitriaoNome, porta, configuracao, barramento, CatalogoXml.carregar(),
				Aleatoriedade.deProducao());
	}

	public ServidorPartida(String partidaId, String nomeSala, String anfitriaoNome, int porta,
			ConfiguracaoRede configuracao, BarramentoRede barramento, Catalogo catalogo,
			Aleatoriedade aleatoriedade) throws IOException {
		this(partidaId, nomeSala, anfitriaoNome, porta, configuracao, barramento, catalogo, aleatoriedade, false);
	}

	public ServidorPartida(String partidaId, String nomeSala, String anfitriaoNome, int porta,
			ConfiguracaoRede configuracao, BarramentoRede barramento, Catalogo catalogo,
			Aleatoriedade aleatoriedade, boolean jogadorPassivo) throws IOException {
		this(partidaId, nomeSala, anfitriaoNome, porta, configuracao, barramento, catalogo, aleatoriedade,
				jogadorPassivo, ModoCapitaes.SORTEIO_DIRETO);
	}

	public ServidorPartida(String partidaId, String nomeSala, String anfitriaoNome, int porta,
			ConfiguracaoRede configuracao, BarramentoRede barramento, Catalogo catalogo,
			Aleatoriedade aleatoriedade, boolean jogadorPassivo, ModoCapitaes modoCapitaes) throws IOException {
		this(partidaId, nomeSala, anfitriaoNome, porta, configuracao, barramento, catalogo, aleatoriedade,
				jogadorPassivo, modoCapitaes, false);
	}

	public ServidorPartida(String partidaId, String nomeSala, String anfitriaoNome, int porta,
			ConfiguracaoRede configuracao, BarramentoRede barramento, Catalogo catalogo,
			Aleatoriedade aleatoriedade, boolean jogadorPassivo, ModoCapitaes modoCapitaes,
			boolean cardDrafting) throws IOException {
		this(partidaId, nomeSala, anfitriaoNome, porta, configuracao, barramento, catalogo, aleatoriedade,
				jogadorPassivo ? 1 : 0, modoCapitaes, cardDrafting);
	}

	public ServidorPartida(String partidaId, String nomeSala, String anfitriaoNome, int porta,
			ConfiguracaoRede configuracao, BarramentoRede barramento, Catalogo catalogo,
			Aleatoriedade aleatoriedade, int quantidadeJogadoresTeste, ModoCapitaes modoCapitaes,
			boolean cardDrafting) throws IOException {
		this(partidaId, nomeSala, anfitriaoNome, porta, configuracao, barramento, catalogo, aleatoriedade,
				quantidadeJogadoresTeste, modoCapitaes, cardDrafting, null);
	}

	public ServidorPartida(String partidaId, String nomeSala, String anfitriaoNome, int porta,
			ConfiguracaoRede configuracao, BarramentoRede barramento, Catalogo catalogo,
			Aleatoriedade aleatoriedade, int quantidadeJogadoresTeste, ModoCapitaes modoCapitaes,
			boolean cardDrafting, String senhaSala) throws IOException {
		if (partidaId == null || partidaId.isBlank()) {
			throw new IllegalArgumentException("id da partida é obrigatório");
		}
		if (porta < 0 || porta > 65535) {
			throw new IllegalArgumentException("Porta inválida: " + porta);
		}
		this.partidaId = partidaId;
		this.configuracao = Objects.requireNonNull(configuracao, "configuração é obrigatória");
		this.barramento = Objects.requireNonNull(barramento, "barramento é obrigatório");
		this.catalogo = Objects.requireNonNull(catalogo, "catálogo é obrigatório");
		this.aleatoriedade = Objects.requireNonNull(aleatoriedade, "aleatoriedade é obrigatória");
		this.modoCapitaes = modoCapitaes == null ? ModoCapitaes.SORTEIO_DIRETO : modoCapitaes;
		this.cardDrafting = cardDrafting;
		this.senhaSala = SenhaSala.de(senhaSala);
		this.anfitriaoId = "J1";
		this.anfitriaoToken = UUID.randomUUID().toString();
		this.sala = new Sala(partidaId, nomeSala, anfitriaoId, anfitriaoNome, anfitriaoToken,
				configuracao.limiteMinimoJogadores(), configuracao.limiteMaximoJogadores(),
				configuracao.intervaloConfirmado());
		if (quantidadeJogadoresTeste < 0 || quantidadeJogadoresTeste > 4
				|| quantidadeJogadoresTeste + 1 > configuracao.limiteMaximoJogadores()) {
			throw new IllegalArgumentException("Quantidade de jogadores de teste inválida para o limite da sala (0 a 4)");
		}
		List<String> idsAutomaticos = new ArrayList<>();
		for (int i = 0; i < quantidadeJogadoresTeste; i++) {
			int numero = i + 2;
			String jogadorId = "J" + numero;
			sala.entrarAutomatico("Jogador " + numero + " (automático)", jogadorId, UUID.randomUUID().toString());
			idsAutomaticos.add(jogadorId);
		}
		this.jogadoresPassivos = List.copyOf(idsAutomaticos);
		this.proximoIndiceJogador = quantidadeJogadoresTeste + 2L;
		ServerSocket socket = new ServerSocket();
		try {
			socket.setReuseAddress(true);
			socket.bind(new InetSocketAddress(porta));
		} catch (IOException | RuntimeException e) {
			try {
				socket.close();
			} catch (IOException ignored) {
			}
			throw e;
		}
		this.serverSocket = socket;
		this.agendador = Executors.newSingleThreadScheduledExecutor(roda -> {
			Thread thread = new Thread(roda, "mermar-heartbeat-servidor-" + partidaId);
			thread.setDaemon(true);
			return thread;
		});
	}

	public void iniciar() {
		if (fechado.get()) {
			throw new IllegalStateException("Servidor já encerrado");
		}
		if (!iniciado.compareAndSet(false, true)) {
			return;
		}
		Thread.ofVirtual().name("mermar-aceitador-" + partidaId).start(this::aceitarConexoes);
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
				LOG.warn("Falha ao aceitar conexão na sala {}: {}", partidaId, e.getMessage());
			}
		}
	}

	private void processar(ConexaoServidor conexao, Envelope envelope) {
		synchronized (lock) {
			if (fechado.get() || !conexao.ativa.get()) {
				return;
			}
			try {
				validarEnvelope(conexao, envelope);
				switch (envelope.tipo()) {
				case PING -> responderPing(conexao, envelope);
				case PONG -> {
				}
				case ENTRAR -> tratarEntrar(conexao, envelope);
				case PRONTO -> tratarPronto(conexao, envelope);
				case INICIAR -> tratarIniciar(conexao);
				case COMANDO -> tratarComando(conexao, envelope);
				case SAIR -> tratarSair(conexao);
				default -> throw new RegraJogoException(CodigosErro.MENSAGEM_INVALIDA,
						"Tipo de mensagem não aceito pelo servidor: " + envelope.tipo());
				}
			} catch (RegraJogoException e) {
				enviarErro(conexao, e.codigo(), e.getMessage());
				if (envelope.tipo() == TipoMensagem.ENTRAR) {
					conexao.encerrarLocal("entrada recusada: " + e.codigo());
				}
			} catch (RuntimeException e) {
				LOG.warn("Mensagem inválida na sala {}: {}", partidaId, e.getMessage());
				enviarErro(conexao, CodigosErro.MENSAGEM_INVALIDA, "Mensagem inválida: " + e.getMessage());
				if (envelope.tipo() == TipoMensagem.ENTRAR) {
					conexao.encerrarLocal("entrada inválida");
				}
			}
		}
	}

	private void validarEnvelope(ConexaoServidor conexao, Envelope envelope) {
		if (!envelope.partida().isEmpty() && !partidaId.equals(envelope.partida())) {
			throw new RegraJogoException(CodigosErro.PARTIDA_DESCONHECIDA,
					"Partida desconhecida: " + envelope.partida());
		}
		if (conexao.jogadorId != null && !envelope.jogador().isEmpty()
				&& !envelope.jogador().equals(conexao.jogadorId)) {
			throw new RegraJogoException(RegraJogoException.IDENTIDADE_INVALIDA,
					"Identidade do envelope não corresponde à conexão autenticada");
		}
	}

	private void responderPing(ConexaoServidor conexao, Envelope envelope) {
		JsonObject.Builder payload = JsonObject.builder();
		JsonValue enviadoEm = envelope.payload().get("enviadoEm");
		if (enviadoEm != null) {
			payload.put("enviadoEm", enviadoEm);
		}
		enviar(conexao, new Envelope(TipoMensagem.PONG, partidaId,
				conexao.jogadorId == null ? "" : conexao.jogadorId, 0, payload.build()));
	}

	private void tratarEntrar(ConexaoServidor conexao, Envelope envelope) {
		if (conexao.jogadorId != null) {
			throw new RegraJogoException(RegraJogoException.IDENTIDADE_INVALIDA, "Conexão já autenticada");
		}
		String nome = envelope.payload().getString("nome").map(String::trim).orElse("");
		String token = envelope.payload().getString("tokenReconexao").map(String::trim).orElse("");
		if (!token.isEmpty()) {
			String id = envelope.jogador().trim();
			if (id.isEmpty()) {
				id = envelope.payload().getString("jogadorId").map(String::trim).orElse("");
			}
			if (id.isEmpty()) {
				throw new RegraJogoException(RegraJogoException.IDENTIDADE_INVALIDA,
						"Reconexão exige a identificação e o token do jogador");
			}
			MembroSala membro = sala.reconectar(id, token);
			vincular(conexao, membro.id());
			enviarBemVindo(conexao, membro);
			publicarSala();
			if (partida != null) {
				enviarEstadoPartidaPara(membro.id(), conexao);
			}
			return;
		}
		if (senhaSala != null && !senhaSala.confere(envelope.payload().getString("senha").orElse(""))) {
			throw new RegraJogoException(RegraJogoException.SENHA_INVALIDA, "Senha da sala inválida");
		}
		if (sala.estaIniciada()) {
			throw new RegraJogoException(RegraJogoException.PARTIDA_JA_INICIADA,
					"A partida já foi iniciada; entrada de novo jogador não é permitida");
		}
		String novoId = "J" + proximoIndiceJogador;
		String novoToken = UUID.randomUUID().toString();
		MembroSala membro = sala.entrarNovo(nome, novoId, novoToken);
		proximoIndiceJogador++;
		vincular(conexao, membro.id());
		enviarBemVindo(conexao, membro);
		publicarSala();
	}

	private void vincular(ConexaoServidor conexao, String jogadorId) {
		conexao.jogadorId = jogadorId;
		ConexaoServidor anterior = conexoesPorJogador.put(jogadorId, conexao);
		sala.definirConectado(jogadorId, true);
		if (anterior != null && anterior != conexao) {
			anterior.jogadorId = null;
			anterior.encerrarLocal("conexão substituída");
		}
		atualizarControlesNpc(jogadorId, true);
	}

	private void atualizarControlesNpc(String jogadorId, boolean conectado) {
		Partida atual = partida;
		if (atual == null || jogadorId == null) {
			return;
		}
		for (ControleNpc controle : atual.controlesNpc()) {
			if (!jogadorId.equals(controle.controladorId())) {
				continue;
			}
			if (conectado) {
				atual.reconectarControladorNpc(controle.npcId());
			} else {
				atual.marcarControladorNpcDesconectado(controle.npcId());
			}
		}
	}

	private void enviarBemVindo(ConexaoServidor conexao, MembroSala membro) {
		JsonObject payload = JsonObject.builder()
				.put("jogadorId", membro.id())
				.put("nome", membro.nome())
				.put("tokenReconexao", membro.tokenReconexao())
				.put("anfitriao", membro.anfitriao())
				.put("partida", partidaId)
				.put("sala", AdaptadorProtocoloJson.paraHost(sala.snapshot()))
				.build();
		enviar(conexao, new Envelope(TipoMensagem.BEM_VINDO, partidaId, membro.id(), 0, payload));
	}

	private void tratarPronto(ConexaoServidor conexao, Envelope envelope) {
		String jogadorId = exigirAutenticado(conexao);
		boolean pronto = envelope.payload().getBoolean("pronto")
				.orElseThrow(() -> new RegraJogoException(CodigosErro.MENSAGEM_INVALIDA,
						"Campo 'pronto' booleano é obrigatório"));
		sala.definirPronto(jogadorId, pronto);
		publicarSala();
	}

	private void tratarIniciar(ConexaoServidor conexao) {
		String jogadorId = exigirAutenticado(conexao);
		sala.validarInicio(jogadorId);
		if (partida == null) {
			Preparacao preparacao = new Preparacao(catalogo, sala.idsParticipantes(), aleatoriedade,
					modoCapitaes, cardDrafting);
			Partida nova = new Partida(partidaId, sala.idsParticipantes(), preparacao);
			nova.definirModoTeste(!jogadoresPassivos.isEmpty());
			partida = nova;
		}
		sala.iniciar(jogadorId);
		publicarSala();
		processarJogadorPassivo();
		publicarEstadoPartida();
	}

	private void tratarComando(ConexaoServidor conexao, Envelope envelope) {
		String jogadorId = exigirAutenticado(conexao);
		Partida atual = partida;
		if (atual == null) {
			throw new RegraJogoException(CodigosErro.PARTIDA_NAO_INICIADA, "A partida ainda não foi iniciada");
		}
		if (envelope.sequencia() < 1) {
			throw new RegraJogoException(CodigosErro.COMANDO_INVALIDO,
					"Comando exige número de sequência maior que zero");
		}
		Partida.ResultadoComando resultado = atual.aplicarComando(jogadorId, envelope.sequencia(),
				AdaptadorProtocoloJson.paraComando(envelope.payload()));
		enviar(conexao, new Envelope(TipoMensagem.RESULTADO_COMANDO, partidaId, jogadorId, 0,
				AdaptadorProtocoloJson.paraHost(resultado)));
		if (resultado.aplicado()) {
			processarJogadorPassivo();
			publicarEstadoPartida();
		}
	}

	/**
	 * Avança os jogadores automáticos do modo teste enquanto precisam agir:
	 * escolhem a embarcação na preparação, resolvem decisões e navegam evitando
	 * zonas com piratas.
	 */
	void processarJogadorPassivo() {
		if (jogadoresPassivos.isEmpty()) {
			return;
		}
		Partida atual = partida;
		if (atual == null) {
			return;
		}
		for (int passo = 0; passo < 64 && !atual.encerrada(); passo++) {
			String jogadorId = null;
			JsonObject comando = null;
			for (String candidato : jogadoresPassivos) {
				comando = proximoComandoJogadorPassivo(atual, candidato);
				if (comando != null) {
					jogadorId = candidato;
					break;
				}
			}
			if (comando == null) {
				return;
			}
			long sequencia = atual.ultimaSequencia(jogadorId) + 1;
			try {
				Partida.ResultadoComando resultado = atual.aplicarComando(jogadorId, sequencia, AdaptadorProtocoloJson.paraComando(comando));
				if (!resultado.aplicado()) {
					LOG.warn("Comando automático não aplicado para {} na partida {}", jogadorId, partidaId);
					return;
				}
			} catch (RegraJogoException e) {
				LOG.warn("Jogador automático {} não conseguiu executar {} na partida {}: {}", jogadorId, comando,
						partidaId, e.getMessage());
				return;
			}
		}
		if (!atual.encerrada()) {
			LOG.warn("Limite de comandos automáticos atingido na partida {}", partidaId);
		}
	}

	JsonObject proximoComandoJogadorPassivo(Partida atual, String jogadorId) {
		Preparacao preparacao = atual.preparacao();
		if (preparacao != null && preparacao.draftAtivo()) {
			if (preparacao.draftPendentePara(jogadorId)) {
				Capitao carta = preparacao.primeiraCartaDraft(jogadorId).orElseThrow(
						() -> new IllegalStateException("Mão de draft vazia para jogador automático " + jogadorId));
				return JsonObject.builder()
						.put("acao", Preparacao.ACAO_ESCOLHER_CAPITAO_DRAFT)
						.put("capitao", carta.id())
						.build();
			}
			return null;
		}
		if (preparacao != null && !preparacao.revelada()
				&& preparacao.aguardandoEscolha(jogadorId)) {
			JsonObject.Builder comando = JsonObject.builder()
					.put("acao", Preparacao.ACAO_ESCOLHER_NAVIO)
					.put("navio", TipoNavio.ESCUNA.name());
			if (preparacao.modo() == ModoCapitaes.LOTE_ESCOLHA) {
				List<Capitao> lote = preparacao.loteDe(jogadorId);
				if (lote.isEmpty()) {
					return null;
				}
				comando.put("capitao", lote.get(0).id());
			}
			return comando.build();
		}
		if (preparacao != null && preparacao.modo() == ModoCapitaes.LOTE_ESCOLHA
				&& atual.capitaoEmSucessao(jogadorId)
				&& atual.capitaoSucessor(jogadorId).isEmpty()) {
			List<Capitao> disponiveis = preparacao.capitaesDisponiveisSucessao(jogadorId);
			if (disponiveis.isEmpty()) {
				return null;
			}
			return JsonObject.builder()
					.put("acao", Partida.ACAO_ESCOLHER_SUCESSOR)
					.put("capitao", disponiveis.get(0).id())
					.put("navio", TipoNavio.ESCUNA.name())
					.build();
		}
		Partida.DecisaoPendente decisao = atual.decisaoPendente();
		if (decisao != null) {
			if (!jogadorId.equals(decisao.jogadorId())) {
				return null;
			}
			JsonObject.Builder comando = JsonObject.builder()
					.put("acao", Partida.ACAO_RESOLVER_DECISAO)
					.put("decisaoId", decisao.id());
			if (!decisao.opcoes().isEmpty()) {
				boolean declaraCombate = decisao.id().startsWith("COMBATE_DECLARACAO_")
						&& atual.combateAtual().filter(combate -> !combate.encerrado()
								&& jogadorId.equals(combate.proximoDeclarante())).isPresent();
				String opcao = declaraCombate && decisao.opcoes().contains(Combate.Acao.FUGIR.name())
						? Combate.Acao.FUGIR.name() : decisao.opcoes().get(0);
				comando.put("opcao", opcao);
			}
			return comando.build();
		}
		Turno turno = atual.turnoAtual();
		if (turno != null && jogadorId.equals(turno.jogadorId()) && turno.possuiAcoes()) {
			Set<String> zonasPiratas = new HashSet<>();
			atual.npcs().stream().filter(npc -> npc.categoria() == CategoriaNpc.PIRATA)
					.forEach(npc -> zonasPiratas.add(npc.zonaId()));
			List<PosicaoNavio> destinos = atual.destinosMovimento(jogadorId).stream()
					.filter(destino -> destino.emPorto() || !zonasPiratas.contains(destino.zonaId()))
					.toList();
			if (!destinos.isEmpty()) {
				PosicaoNavio destino = destinos.get(aleatoriedade.proximoInt(destinos.size()));
				return JsonObject.builder().put("acao", Partida.ACAO_MOVER)
						.put("zona", destino.zonaId()).put("porto", destino.portoId()).build();
			}
			return JsonObject.builder().put("acao", Partida.ACAO_PASSAR).build();
		}
		return null;
	}

	private void tratarSair(ConexaoServidor conexao) {
		String jogadorId = conexao.jogadorId;
		if (jogadorId != null) {
			conexoesPorJogador.remove(jogadorId, conexao);
			conexao.jogadorId = null;
			sala.removerOuDesconectar(jogadorId);
			atualizarControlesNpc(jogadorId, false);
			publicarSala();
		}
		conexao.encerrarLocal("cliente saiu");
	}

	private String exigirAutenticado(ConexaoServidor conexao) {
		if (conexao.jogadorId == null) {
			throw new RegraJogoException(RegraJogoException.IDENTIDADE_INVALIDA,
					"Conexão ainda não foi autenticada na sala");
		}
		return conexao.jogadorId;
	}

	private void publicarSala() {
		Envelope envelope = new Envelope(TipoMensagem.ESTADO_SALA, partidaId, "", 0, AdaptadorProtocoloJson.paraHost(sala.snapshot()));
		for (ConexaoServidor conexao : new ArrayList<>(conexoesPorJogador.values())) {
			enviar(conexao, envelope);
		}
	}

	/**
	 * Reenvia a visão autorizada de cada participante conectado. Cada envelope
	 * contém apenas a visão do destinatário.
	 */
	public void publicarEstadoPartida() {
		synchronized (lock) {
			if (fechado.get() || partida == null) {
				return;
			}
			for (String jogadorId : new ArrayList<>(conexoesPorJogador.keySet())) {
				enviarEstadoPartidaPara(jogadorId);
			}
		}
	}

	private void enviarEstadoPartidaPara(String jogadorId) {
		ConexaoServidor conexao = conexoesPorJogador.get(jogadorId);
		if (conexao != null) {
			enviarEstadoPartidaPara(jogadorId, conexao);
		}
	}

	private void enviarEstadoPartidaPara(String jogadorId, ConexaoServidor conexao) {
		Partida atual = partida;
		if (atual == null) {
			return;
		}
		JsonObject visao = AdaptadorProtocoloJson.paraHost(atual.visaoPara(jogadorId));
		JsonObject.Builder payload = JsonObject.builder();
		for (String chave : visao.keys()) {
			payload.put(chave, visao.get(chave));
		}
		payload.put("sala", AdaptadorProtocoloJson.paraHost(sala.snapshot()));
		enviar(conexao, new Envelope(TipoMensagem.ESTADO_PARTIDA, partidaId, jogadorId, 0, payload.build()));
	}

	private void enviarErro(ConexaoServidor conexao, String codigo, String mensagem) {
		JsonObject payload = JsonObject.builder()
				.put("codigo", codigo == null ? CodigosErro.MENSAGEM_INVALIDA : codigo)
				.put("mensagem", mensagem == null ? "Erro na sala" : mensagem)
				.build();
		enviar(conexao, new Envelope(TipoMensagem.ERRO, partidaId,
				conexao.jogadorId == null ? "" : conexao.jogadorId, 0, payload));
	}

	private boolean enviar(ConexaoServidor conexao, Envelope envelope) {
		if (!conexao.ativa.get()) {
			return false;
		}
		try {
			conexao.canal.enviar(envelope);
			return true;
		} catch (IOException e) {
			conexao.encerrarLocal("falha ao enviar: " + e.getMessage());
			return false;
		}
	}

	private void encerrarConexao(ConexaoServidor conexao) {
		if (!conexao.ativa.compareAndSet(true, false)) {
			return;
		}
		conexao.fecharRecursos();
		synchronized (lock) {
			todasConexoes.remove(conexao);
			String jogadorId = conexao.jogadorId;
			if (!fechado.get() && jogadorId != null && conexoesPorJogador.get(jogadorId) == conexao) {
				conexoesPorJogador.remove(jogadorId);
				try {
					sala.definirConectado(jogadorId, false);
				} catch (RegraJogoException ignored) {
				}
				atualizarControlesNpc(jogadorId, false);
				publicarSala();
			}
		}
	}

	public String partidaId() {
		return partidaId;
	}

	public String anfitriaoId() {
		return anfitriaoId;
	}

	public String anfitriaoToken() {
		return anfitriaoToken;
	}

	public int portaLocal() {
		return serverSocket.getLocalPort();
	}

	public Sala sala() {
		return sala;
	}

	public SalaSnapshot salaSnapshot() {
		return sala.snapshot();
	}

	public Partida partida() {
		return partida;
	}

	public ConfiguracaoRede configuracao() {
		return configuracao;
	}

	public boolean estaIniciado() {
		return iniciado.get();
	}

	public boolean estaFechado() {
		return fechado.get();
	}

	public void definirDecisaoPendente(String idDecisao, String jogadorId, String descricao, List<String> opcoes) {
		synchronized (lock) {
			Partida atual = partida;
			if (atual == null) {
				throw new IllegalStateException("A partida ainda não foi iniciada");
			}
			atual.definirDecisaoPendente(idDecisao, jogadorId, descricao, opcoes);
			publicarEstadoPartida();
		}
	}

	public List<String> enderecosLocais() {
		return listarEnderecosIpv4Locais();
	}

	public static List<String> listarEnderecosIpv4Locais() {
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

	private static final class SenhaSala {

		private static final int SALT_BYTES = 16;

		private final byte[] salt;
		private final byte[] hash;

		private SenhaSala(byte[] salt, byte[] hash) {
			this.salt = salt;
			this.hash = hash;
		}

		private static SenhaSala de(String senha) {
			String limpa = senha == null ? "" : senha.trim();
			if (limpa.isEmpty()) {
				return null;
			}
			byte[] salt = new byte[SALT_BYTES];
			new SecureRandom().nextBytes(salt);
			return new SenhaSala(salt, calcular(salt, limpa));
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

	private final class ConexaoServidor {

		private final CanalMensagens canal;
		private final AtomicBoolean ativa = new AtomicBoolean(true);
		private final Heartbeat heartbeat;
		private volatile String jogadorId;

		private ConexaoServidor(Socket socket) throws IOException {
			this.canal = new CanalMensagens(socket);
			this.heartbeat = new Heartbeat(configuracao.intervaloHeartbeatMs(), configuracao.timeoutInatividadeMs(),
					System::currentTimeMillis, agendador);
		}

		private void iniciar() {
			heartbeat.iniciar(new Heartbeat.Monitor() {
				@Override
				public void enviarPing() {
					if (!ativa.get()) {
						return;
					}
					try {
						canal.enviar(new Envelope(TipoMensagem.PING, partidaId,
								jogadorId == null ? "" : jogadorId, 0,
								JsonObject.builder().put("enviadoEm",
										java.math.BigDecimal.valueOf(System.currentTimeMillis())).build()));
					} catch (IOException e) {
						encerrarLocal("falha ao enviar ping");
					}
				}

				@Override
				public void aoExpirar() {
					encerrarLocal("tempo limite sem resposta (heartbeat)");
				}
			});
			Thread.ofVirtual().name("mermar-leitor-" + partidaId).start(this::lerMensagens);
		}

		private void lerMensagens() {
			try {
				while (ativa.get() && !fechado.get()) {
					Envelope envelope = canal.receber();
					heartbeat.registrarAtividade();
					barramento.publicar(envelope);
					processar(this, envelope);
				}
			} catch (EOFException e) {
				// desconexão normal do cliente
			} catch (ProtocoloException e) {
				if (ativa.get()) {
					synchronized (lock) {
						enviarErro(this, CodigosErro.MENSAGEM_INVALIDA, "Mensagem inválida: " + e.getMessage());
					}
				}
			} catch (IOException e) {
				if (ativa.get() && !fechado.get()) {
					LOG.debug("Conexão da sala {} encerrada: {}", partidaId, e.getMessage());
				}
			} finally {
				encerrarLocal("conexão encerrada");
			}
		}

		private void encerrarLocal(String motivo) {
			if (motivo != null) {
				LOG.debug("Encerrando conexão da sala {}: {}", partidaId, motivo);
			}
			encerrarConexao(this);
		}

		private void fecharRecursos() {
			heartbeat.close();
			canal.close();
		}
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
		}
		for (ConexaoServidor conexao : copia) {
			conexao.jogadorId = null;
			conexao.fecharRecursos();
			conexao.ativa.set(false);
		}
		agendador.shutdownNow();
	}
}
