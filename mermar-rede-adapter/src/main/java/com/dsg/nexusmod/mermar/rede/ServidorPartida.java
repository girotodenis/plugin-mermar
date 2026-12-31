package com.dsg.nexusmod.mermar.rede;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;
import com.dsg.nexusmod.mermar.aplicacao.PoliticaJogadorAutomatico;
import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.aplicacao.ServicoPartida;
import com.dsg.nexusmod.mermar.dominio.Aleatoriedade;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.ControleNpc;
import com.dsg.nexusmod.mermar.dominio.MembroSala;
import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.Sala;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;
import com.dsg.nexusmod.mermar.dominio.VisaoJogador;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;
import com.dsg.nexusmod.network.AssinaturaRede;
import com.dsg.nexusmod.network.CapacidadeRede;
import com.dsg.nexusmod.network.EnderecoPublico;
import com.dsg.nexusmod.network.EstadoConexaoRede;
import com.dsg.nexusmod.network.EstadoPublicacao;
import com.dsg.nexusmod.network.EstadoSalaRede;
import com.dsg.nexusmod.network.FalhaRedeException;
import com.dsg.nexusmod.network.JogadorRede;
import com.dsg.nexusmod.network.MensagemRecebida;
import com.dsg.nexusmod.network.MensagemRede;
import com.dsg.nexusmod.network.OpcoesSala;
import com.dsg.nexusmod.network.OuvinteRede;
import com.dsg.nexusmod.network.ProvedorRede;
import com.dsg.nexusmod.network.SessaoRede;

/**
 * Servidor autoritativo da sala/partida do Mermar sobre o provedor genérico
 * de rede. Mantém o estado canônico no escopo da instância, valida as regras
 * do jogo e envia a cada participante apenas a visão autorizada. O cliente
 * local do anfitrião é atendido pela ponte local, sem segundo socket.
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
	private final PoliticaJogadorAutomatico politicaJogadorPassivo;
	private final List<String> jogadoresPassivos;
	private final ModoCapitaes modoCapitaes;
	private final boolean cardDrafting;
	private int metaGloria = 10;
	private boolean rebaralharEventos;
	private final ProvedorRede provedor;
	private final boolean provedorProprio;
	private final SessaoRede sessaoProvedor;
	private final AssinaturaRede assinaturaProvedor;
	private final Object lock = new Object();
	private final Map<String, String> mermarPorProvedor = new HashMap<>();
	private final Map<String, String> provedorPorMermar = new HashMap<>();
	private final Map<String, String> tokenMermarPorMermar = new HashMap<>();
	private final AtomicBoolean iniciado = new AtomicBoolean();
	private final AtomicBoolean fechado = new AtomicBoolean();
	private long proximoIndiceJogador;
	private volatile Partida partida;
	private volatile ServicoPartida servico;
	private volatile ClientePartida clienteLocal;

	public ServidorPartida(String partidaId, String nomeSala, String anfitriaoNome, int porta,
			ConfiguracaoRede configuracao, BarramentoRede barramento) throws IOException {
		this(partidaId, nomeSala, anfitriaoNome, porta, configuracao, barramento, CatalogoXml.carregar(),
				Aleatoriedade.deProducao());
	}

	public ServidorPartida(String partidaId, String nomeSala, String anfitriaoNome, int porta,
			ConfiguracaoRede configuracao, BarramentoRede barramento, Catalogo catalogo,
			Aleatoriedade aleatoriedade) throws IOException {
		this(partidaId, nomeSala, anfitriaoNome, porta, configuracao, barramento, catalogo, aleatoriedade, 0,
				ModoCapitaes.SORTEIO_DIRETO, false, null);
	}

	public ServidorPartida(String partidaId, String nomeSala, String anfitriaoNome, int porta,
			ConfiguracaoRede configuracao, BarramentoRede barramento, Catalogo catalogo,
			Aleatoriedade aleatoriedade, boolean jogadorPassivo) throws IOException {
		this(partidaId, nomeSala, anfitriaoNome, porta, configuracao, barramento, catalogo, aleatoriedade,
				jogadorPassivo ? 1 : 0, ModoCapitaes.SORTEIO_DIRETO, false, null);
	}

	public ServidorPartida(String partidaId, String nomeSala, String anfitriaoNome, int porta,
			ConfiguracaoRede configuracao, BarramentoRede barramento, Catalogo catalogo,
			Aleatoriedade aleatoriedade, boolean jogadorPassivo, ModoCapitaes modoCapitaes) throws IOException {
		this(partidaId, nomeSala, anfitriaoNome, porta, configuracao, barramento, catalogo, aleatoriedade,
				jogadorPassivo ? 1 : 0, modoCapitaes, false, null);
	}

	public ServidorPartida(String partidaId, String nomeSala, String anfitriaoNome, int porta,
			ConfiguracaoRede configuracao, BarramentoRede barramento, Catalogo catalogo,
			Aleatoriedade aleatoriedade, boolean jogadorPassivo, ModoCapitaes modoCapitaes,
			boolean cardDrafting) throws IOException {
		this(partidaId, nomeSala, anfitriaoNome, porta, configuracao, barramento, catalogo, aleatoriedade,
				jogadorPassivo ? 1 : 0, modoCapitaes, cardDrafting, null);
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
		this(criarProvedorPadrao(), true, partidaId, nomeSala, anfitriaoNome, porta, configuracao, barramento,
				catalogo, aleatoriedade, quantidadeJogadoresTeste, modoCapitaes, cardDrafting, senhaSala);
	}

	public ServidorPartida(ProvedorRede provedor, String partidaId, String nomeSala, String anfitriaoNome,
			int porta, ConfiguracaoRede configuracao, BarramentoRede barramento, Catalogo catalogo,
			Aleatoriedade aleatoriedade, int quantidadeJogadoresTeste, ModoCapitaes modoCapitaes,
			boolean cardDrafting, String senhaSala) throws IOException {
		this(provedor, false, partidaId, nomeSala, anfitriaoNome, porta, configuracao, barramento, catalogo,
				aleatoriedade, quantidadeJogadoresTeste, modoCapitaes, cardDrafting, senhaSala);
	}

	public ServidorPartida(ProvedorRede provedor, String partidaId, String nomeSala, String anfitriaoNome,
			int porta, ConfiguracaoRede configuracao, BarramentoRede barramento, Catalogo catalogo,
			Aleatoriedade aleatoriedade, int quantidadeJogadoresTeste, ModoCapitaes modoCapitaes,
			boolean cardDrafting, int metaGloria, boolean rebaralharEventos, String senhaSala)
			throws IOException {
		this(provedor, false, partidaId, nomeSala, anfitriaoNome, porta, configuracao, barramento, catalogo,
				aleatoriedade, quantidadeJogadoresTeste, modoCapitaes, cardDrafting, senhaSala);
		this.metaGloria = metaGloria > 0 ? metaGloria : 10;
		this.rebaralharEventos = rebaralharEventos;
	}

	private ServidorPartida(ProvedorRede provedor, boolean provedorProprio, String partidaId, String nomeSala,
			String anfitriaoNome, int porta, ConfiguracaoRede configuracao, BarramentoRede barramento,
			Catalogo catalogo, Aleatoriedade aleatoriedade, int quantidadeJogadoresTeste,
			ModoCapitaes modoCapitaes, boolean cardDrafting, String senhaSala) throws IOException {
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
		this.provedor = Objects.requireNonNull(provedor, "provedor de rede é obrigatório");
		this.provedorProprio = provedorProprio;
		this.politicaJogadorPassivo = new PoliticaJogadorAutomatico(aleatoriedade);
		this.modoCapitaes = modoCapitaes == null ? ModoCapitaes.SORTEIO_DIRETO : modoCapitaes;
		this.cardDrafting = cardDrafting;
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
		int limiteMaximoProvedor = Math.max(1, configuracao.limiteMaximoJogadores() - quantidadeJogadoresTeste);
		SessaoRede sessao = null;
		try {
			OpcoesSala opcoes = ProtocoloJogo.opcoesSala(nomeSala, anfitriaoNome, porta, senhaSala, 1,
					limiteMaximoProvedor, Map.of());
			sessao = provedor.criarSala(opcoes);
			this.sessaoProvedor = sessao;
			this.assinaturaProvedor = sessao.assinar(criarOuvinteProvedor());
			RegistroHostLocal.registrar(sessao.portaLocal(), this);
		} catch (FalhaRedeException e) {
			if (sessao != null) {
				sessao.fechar();
			}
			if (provedorProprio) {
				provedor.fechar();
			}
			throw ProtocoloJogo.falhaConexao(e);
		} catch (RuntimeException e) {
			if (provedorProprio) {
				provedor.fechar();
			}
			throw e;
		}
	}

	private static ProvedorRede criarProvedorPadrao() throws IOException {
		try {
			return ProvedorRedePadrao.novo();
		} catch (FalhaRedeException e) {
			throw new FalhaConexaoException(e.getMessage(), ProtocoloJogo.codigoMermar(e.codigo()), e);
		}
	}

	private OuvinteRede criarOuvinteProvedor() {
		return new OuvinteRede() {
			@Override
			public void aoAtualizarSala(EstadoSalaRede estado) {
				sincronizarSalaProvedor(estado);
			}

			@Override
			public void aoJogadorEntrou(JogadorRede jogador) {
				tratarJogadorEntrou(jogador);
			}

			@Override
			public void aoJogadorSaiu(JogadorRede jogador) {
				tratarJogadorSaiu(jogador);
			}

			@Override
			public void aoReceberMensagem(MensagemRecebida mensagem) {
				tratarMensagemProvedor(mensagem);
			}

			@Override
			public void aoMudarConexao(EstadoConexaoRede estado, String detalhe) {
				barramento.publicarEstado(traduzirEstado(estado), detalhe);
			}

			@Override
			public void aoFalhar(com.dsg.nexusmod.network.ErroRede erro) {
				barramento.publicarEstado(BarramentoRede.EstadoConexao.ERRO,
						ProtocoloJogo.codigoMermar(erro.codigo()) + " " + erro.mensagem());
			}
		};
	}

	static BarramentoRede.EstadoConexao traduzirEstado(EstadoConexaoRede estado) {
		if (estado == null) {
			return BarramentoRede.EstadoConexao.DESCONECTADO;
		}
		return switch (estado) {
		case CONECTANDO -> BarramentoRede.EstadoConexao.CONECTANDO;
		case CONECTADO -> BarramentoRede.EstadoConexao.CONECTADO;
		case RECONECTANDO -> BarramentoRede.EstadoConexao.RECONECTANDO;
		case ERRO -> BarramentoRede.EstadoConexao.ERRO;
		default -> BarramentoRede.EstadoConexao.DESCONECTADO;
		};
	}

	public void iniciar() {
		if (fechado.get()) {
			throw new IllegalStateException("Servidor já encerrado");
		}
		iniciado.compareAndSet(false, true);
	}

	private void tratarJogadorEntrou(JogadorRede jogador) {
		String mermarId;
		boolean reconexao;
		synchronized (lock) {
			if (fechado.get()) {
				return;
			}
			String existente = mermarPorProvedor.get(jogador.id());
			if (existente != null) {
				mermarId = existente;
				reconexao = true;
				String token = tokenMermarPorMermar.get(mermarId);
				try {
					sala.reconectar(mermarId, token);
				} catch (RegraJogoException e) {
					enviarErroProvedor(jogador.id(), mermarId, e.codigo(), e.getMessage());
					return;
				}
				atualizarControlesNpc(mermarId, true);
			} else {
				mermarId = "J" + proximoIndiceJogador;
				String token = UUID.randomUUID().toString();
				try {
					sala.entrarNovo(jogador.nome(), mermarId, token);
				} catch (RegraJogoException e) {
					enviarErroProvedor(jogador.id(), mermarId, e.codigo(), e.getMessage());
					return;
				}
				proximoIndiceJogador++;
				mermarPorProvedor.put(jogador.id(), mermarId);
				provedorPorMermar.put(mermarId, jogador.id());
				tokenMermarPorMermar.put(mermarId, token);
				reconexao = false;
			}
		}
		enviarBemVindo(jogador.id(), mermarId);
		if (reconexao && partida != null) {
			enviarEstadoPartidaPara(mermarId);
		}
		publicarSala();
	}

	private void tratarJogadorSaiu(JogadorRede jogador) {
		String mermarId;
		synchronized (lock) {
			mermarId = mermarPorProvedor.remove(jogador.id());
			if (mermarId == null) {
				return;
			}
			provedorPorMermar.remove(mermarId);
			tokenMermarPorMermar.remove(mermarId);
			try {
				sala.removerOuDesconectar(mermarId);
			} catch (RegraJogoException ignored) {
			}
			atualizarControlesNpc(mermarId, false);
		}
		publicarSala();
	}

	private void sincronizarSalaProvedor(EstadoSalaRede estado) {
		if (estado == null) {
			return;
		}
		boolean mudou = false;
		List<String[]> reconectados = new ArrayList<>();
		synchronized (lock) {
			if (fechado.get()) {
				return;
			}
			for (JogadorRede jogador : estado.jogadores()) {
				if (jogador.anfitriao()) {
					continue;
				}
				String mermarId = mermarPorProvedor.get(jogador.id());
				if (mermarId == null) {
					continue;
				}
				MembroSala membro = sala.membro(mermarId);
				if (membro == null) {
					continue;
				}
				if (membro.conectado() != jogador.conectado()) {
					sala.definirConectado(mermarId, jogador.conectado());
					atualizarControlesNpc(mermarId, jogador.conectado());
					mudou = true;
					if (jogador.conectado()) {
						reconectados.add(new String[] { jogador.id(), mermarId });
					}
				}
				membro = sala.membro(mermarId);
				if (membro != null && !sala.estaIniciada() && membro.pronto() != jogador.pronto()) {
					sala.definirPronto(mermarId, jogador.pronto());
					mudou = true;
				}
			}
		}
		for (String[] par : reconectados) {
			enviarBemVindo(par[0], par[1]);
			if (partida != null) {
				enviarEstadoPartidaPara(par[1]);
			}
		}
		if (mudou) {
			publicarSala();
		}
	}

	private void tratarMensagemProvedor(MensagemRecebida recebida) {
		String mermarId;
		synchronized (lock) {
			mermarId = mermarPorProvedor.get(recebida.remetenteId());
		}
		if (mermarId == null) {
			return;
		}
		Envelope envelope;
		try {
			envelope = ProtocoloJogo.deMensagem(recebida.mensagem());
		} catch (RuntimeException e) {
			enviarErroProvedor(recebida.remetenteId(), mermarId, CodigosErro.MENSAGEM_INVALIDA,
					"Mensagem inválida: " + e.getMessage());
			return;
		}
		processarEnvelopeJogo(mermarId, envelope);
	}

	private void processarEnvelopeJogo(String mermarId, Envelope envelope) {
		synchronized (lock) {
			if (fechado.get()) {
				return;
			}
			try {
				if (!envelope.partida().isEmpty() && !partidaId.equals(envelope.partida())) {
					throw new RegraJogoException(CodigosErro.PARTIDA_DESCONHECIDA,
							"Partida desconhecida: " + envelope.partida());
				}
				if (!envelope.jogador().isEmpty() && !envelope.jogador().equals(mermarId)) {
					throw new RegraJogoException(RegraJogoException.IDENTIDADE_INVALIDA,
							"Identidade do envelope não corresponde à conexão autenticada");
				}
				if (envelope.tipo() != TipoMensagem.COMANDO) {
					throw new RegraJogoException(CodigosErro.MENSAGEM_INVALIDA,
							"Tipo de mensagem não aceito pelo servidor: " + envelope.tipo());
				}
				tratarComando(mermarId, envelope);
			} catch (RegraJogoException e) {
				enviarParaJogador(mermarId,
						ProtocoloJogo.envelopeErro(partidaId, mermarId, e.codigo(), e.getMessage()));
			} catch (RuntimeException e) {
				LOG.warn("Mensagem inválida na sala {}: {}", partidaId, e.getMessage());
				enviarParaJogador(mermarId, ProtocoloJogo.envelopeErro(partidaId, mermarId,
						CodigosErro.MENSAGEM_INVALIDA, "Mensagem inválida: " + e.getMessage()));
			}
		}
	}

	private void tratarComando(String jogadorId, Envelope envelope) {
		Partida atual = partida;
		if (atual == null) {
			throw new RegraJogoException(CodigosErro.PARTIDA_NAO_INICIADA, "A partida ainda não foi iniciada");
		}
		if (envelope.sequencia() < 1) {
			throw new RegraJogoException(CodigosErro.COMANDO_INVALIDO,
					"Comando exige número de sequência maior que zero");
		}
		ServicoPartida servicoAtual = servico;
		ResultadoJogo resultado = (servicoAtual == null ? ServicoPartida.de(atual) : servicoAtual)
				.executar(jogadorId, envelope.sequencia(),
						IntencaoJogo.de(AdaptadorProtocoloJson.paraComando(envelope.payload())));
		enviarParaJogador(jogadorId, new Envelope(TipoMensagem.RESULTADO_COMANDO, partidaId, jogadorId, 0,
				AdaptadorProtocoloJson.paraHost(resultado.paraDominio())));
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
		ServicoPartida servicoAtual = servico;
		if (atual == null || servicoAtual == null) {
			return;
		}
		politicaJogadorPassivo.processar(jogadoresPassivos, servicoAtual, (jogadorId, mensagem) -> {
			if (jogadorId == null || jogadorId.isBlank()) {
				LOG.warn("{} na partida {}", mensagem, partidaId);
			} else if (mensagem.startsWith("comando automático não aplicado")) {
				LOG.warn("Comando automático não aplicado para {} na partida {}", jogadorId, partidaId);
			} else {
				LOG.warn("Jogador automático {} não conseguiu executar na partida {}: {}", jogadorId, partidaId,
						mensagem);
			}
		});
	}

	JsonObject proximoComandoJogadorPassivo(Partida atual, String jogadorId) {
		return politicaJogadorPassivo.proximoComando(atual, jogadorId)
				.map(intencao -> AdaptadorProtocoloJson.paraHost(intencao.documento()))
				.orElse(null);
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

	private void enviarBemVindo(String providerJogadorId, String mermarId) {
		MembroSala membro;
		synchronized (lock) {
			membro = sala.membro(mermarId);
		}
		if (membro == null) {
			return;
		}
		JsonObject payload = JsonObject.builder()
				.put("jogadorId", membro.id())
				.put("nome", membro.nome())
				.put("tokenReconexao", membro.tokenReconexao())
				.put("anfitriao", membro.anfitriao())
				.put("partida", partidaId)
				.put("ultimaSequencia", BigDecimal.valueOf(ultimaSequencia(membro.id())))
				.put("sala", AdaptadorProtocoloJson.paraHost(sala.snapshot()))
				.build();
		Envelope envelope = new Envelope(TipoMensagem.BEM_VINDO, partidaId, membro.id(), 0, payload);
		enviarParaProvedor(providerJogadorId, envelope);
	}

	/** Última sequência aceita do jogador no diário autoritativo (0 antes de comandos). */
	private long ultimaSequencia(String jogadorId) {
		Partida atual = partida;
		return atual == null || jogadorId == null ? 0L : atual.ultimaSequencia(jogadorId);
	}

	private void enviarErroProvedor(String providerJogadorId, String mermarId, String codigo, String mensagem) {
		enviarParaProvedor(providerJogadorId,
				ProtocoloJogo.envelopeErro(partidaId, mermarId, codigo, mensagem));
	}

	private void enviarParaProvedor(String providerJogadorId, Envelope envelope) {
		if (providerJogadorId == null || providerJogadorId.isBlank()) {
			return;
		}
		try {
			sessaoProvedor.enviarPara(providerJogadorId, ProtocoloJogo.paraMensagem(envelope));
		} catch (FalhaRedeException e) {
			LOG.debug("Falha ao enviar para jogador {} na sala {}: {}", providerJogadorId, partidaId,
					e.getMessage());
		}
	}

	private void enviarParaJogador(String mermarId, Envelope envelope) {
		if (mermarId == null || mermarId.isBlank()) {
			return;
		}
		if (anfitriaoId.equals(mermarId)) {
			ClientePartida local = clienteLocal;
			if (local != null && local.conectado()) {
				local.receberEnvelopeLocal(envelope);
			}
			return;
		}
		String providerId;
		synchronized (lock) {
			providerId = provedorPorMermar.get(mermarId);
		}
		enviarParaProvedor(providerId, envelope);
	}

	private void publicarSala() {
		Envelope envelope = new Envelope(TipoMensagem.ESTADO_SALA, partidaId, "", 0,
				AdaptadorProtocoloJson.paraHost(sala.snapshot()));
		ClientePartida local = clienteLocal;
		if (local != null && local.conectado()) {
			local.receberEnvelopeLocal(envelope);
		}
		List<String> destinos;
		synchronized (lock) {
			destinos = new ArrayList<>(provedorPorMermar.values());
		}
		for (String providerId : destinos) {
			enviarParaProvedor(providerId, envelope);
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
			if (clienteLocal != null && clienteLocal.conectado()) {
				enviarEstadoPartidaPara(anfitriaoId);
			}
			for (String mermarId : new ArrayList<>(provedorPorMermar.keySet())) {
				MembroSala membro = sala.membro(mermarId);
				if (membro != null && membro.conectado()) {
					enviarEstadoPartidaPara(mermarId);
				}
			}
		}
	}

	private void enviarEstadoPartidaPara(String jogadorId) {
		Partida atual = partida;
		if (atual == null) {
			return;
		}
		ServicoPartida servicoAtual = servico;
		VisaoJogador visaoAutorizada = (servicoAtual == null ? ServicoPartida.de(atual) : servicoAtual)
				.visaoPara(jogadorId);
		JsonObject visao = AdaptadorProtocoloJson.paraHost(visaoAutorizada);
		JsonObject.Builder payload = JsonObject.builder();
		for (String chave : visao.keys()) {
			payload.put(chave, visao.get(chave));
		}
		payload.put("sala", AdaptadorProtocoloJson.paraHost(sala.snapshot()));
		enviarParaJogador(jogadorId,
				new Envelope(TipoMensagem.ESTADO_PARTIDA, partidaId, jogadorId, 0, payload.build()));
	}

	void conectarClienteLocal(ClientePartida cliente, String nome, String idInformado, String tokenInformado)
			throws IOException {
		validarIdentidadeAnfitriao(idInformado, tokenInformado);
		synchronized (lock) {
			if (fechado.get()) {
				throw new FalhaConexaoException("Sala encerrada");
			}
			MembroSala membro = sala.reconectar(anfitriaoId, tokenInformado);
			clienteLocal = cliente;
			enviarParaJogadorLocal(cliente, mensagemBemVindo(membro));
			publicarSala();
			if (partida != null) {
				enviarEstadoPartidaPara(anfitriaoId);
			}
		}
	}

	void reconectarClienteLocal(ClientePartida cliente, String idInformado, String tokenInformado)
			throws IOException {
		validarIdentidadeAnfitriao(idInformado, tokenInformado);
		synchronized (lock) {
			if (fechado.get()) {
				throw new FalhaConexaoException("Sala encerrada");
			}
			MembroSala membro = sala.reconectar(anfitriaoId, tokenInformado);
			clienteLocal = cliente;
			atualizarControlesNpc(anfitriaoId, true);
			enviarParaJogadorLocal(cliente, mensagemBemVindo(membro));
			publicarSala();
			if (partida != null) {
				enviarEstadoPartidaPara(anfitriaoId);
			}
		}
	}

	void desconectarClienteLocal(ClientePartida cliente) {
		boolean mudou = false;
		synchronized (lock) {
			if (clienteLocal == cliente) {
				clienteLocal = null;
			}
			if (!fechado.get() && sala.membro(anfitriaoId) != null
					&& sala.membro(anfitriaoId).conectado()) {
				sala.definirConectado(anfitriaoId, false);
				atualizarControlesNpc(anfitriaoId, false);
				mudou = true;
			}
		}
		if (mudou) {
			publicarSala();
		}
	}

	private void validarIdentidadeAnfitriao(String idInformado, String tokenInformado) throws IOException {
		if (idInformado == null || idInformado.isBlank() || tokenInformado == null
				|| tokenInformado.isBlank()) {
			throw new FalhaConexaoException("Identificação e token de reconexão são obrigatórios");
		}
		if (!anfitriaoId.equals(idInformado.trim()) || !anfitriaoToken.equals(tokenInformado)) {
			throw new FalhaConexaoException("Identificação ou token de reconexão inválido",
					RegraJogoException.IDENTIDADE_INVALIDA);
		}
	}

	private Envelope mensagemBemVindo(MembroSala membro) {
		JsonObject payload = JsonObject.builder()
				.put("jogadorId", membro.id())
				.put("nome", membro.nome())
				.put("tokenReconexao", membro.tokenReconexao())
				.put("anfitriao", membro.anfitriao())
				.put("partida", partidaId)
				.put("ultimaSequencia", BigDecimal.valueOf(ultimaSequencia(membro.id())))
				.put("sala", AdaptadorProtocoloJson.paraHost(sala.snapshot()))
				.build();
		return new Envelope(TipoMensagem.BEM_VINDO, partidaId, membro.id(), 0, payload);
	}

	private void enviarParaJogadorLocal(ClientePartida cliente, Envelope envelope) {
		if (cliente != null && cliente.conectado()) {
			cliente.receberEnvelopeLocal(envelope);
		}
	}

	void processarEnvelopeLocal(Envelope envelope) {
		processarEnvelopeJogo(anfitriaoId, envelope);
	}

	void marcarProntoAnfitriao(boolean pronto) throws FalhaConexaoException {
		synchronized (lock) {
			if (fechado.get()) {
				throw new FalhaConexaoException("Sala encerrada");
			}
			try {
				sala.definirPronto(anfitriaoId, pronto);
			} catch (RegraJogoException e) {
				throw new FalhaConexaoException(e.getMessage(), e.codigo(), e);
			}
		}
		try {
			sessaoProvedor.marcarPronto(pronto);
		} catch (FalhaRedeException e) {
			throw ProtocoloJogo.falhaConexao(e);
		}
		publicarSala();
	}

	void iniciarPartidaAnfitriao() throws FalhaConexaoException {
		synchronized (lock) {
			if (fechado.get()) {
				throw new FalhaConexaoException("Sala encerrada");
			}
			try {
				sala.validarInicio(anfitriaoId);
			} catch (RegraJogoException e) {
				throw new FalhaConexaoException(e.getMessage(), e.codigo(), e);
			}
		}
		try {
			sessaoProvedor.iniciar();
		} catch (FalhaRedeException e) {
			throw ProtocoloJogo.falhaConexao(e);
		}
		iniciarJogoLocal();
	}

	private void iniciarJogoLocal() {
		boolean iniciou = false;
		synchronized (lock) {
			if (!sala.estaIniciada()) {
				sala.iniciar(anfitriaoId);
				ServicoPartida novo = ServicoPartida.novo(partidaId, sala.idsParticipantes(), catalogo,
						aleatoriedade, modoCapitaes, cardDrafting);
				novo.partida().definirModoTeste(!jogadoresPassivos.isEmpty());
				novo.partida().definirMetaVitoria(metaGloria);
				novo.partida().definirRebaralharEventosAoEsgotar(rebaralharEventos);
				servico = novo;
				partida = novo.partida();
				iniciou = true;
			}
		}
		if (iniciou) {
			publicarSala();
			processarJogadorPassivo();
			publicarEstadoPartida();
		}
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

	public CompletableFuture<EnderecoPublico> publicarSala(String token) throws FalhaConexaoException {
		synchronized (lock) {
			if (fechado.get()) {
				throw new FalhaConexaoException("Sala encerrada");
			}
		}
		try {
			return sessaoProvedor.publicar(token);
		} catch (RuntimeException e) {
			throw new FalhaConexaoException("Falha ao publicar a sala: " + e.getMessage(), e);
		}
	}

	public void pararPublicacao() {
		sessaoProvedor.pararPublicacao();
	}

	public EnderecoPublico enderecoPublico() {
		return sessaoProvedor.enderecoPublico();
	}

	public EstadoPublicacao estadoPublicacao() {
		return sessaoProvedor.estadoPublicacao();
	}

	public boolean publicacaoHabilitada() {
		try {
			return provedor.capacidades().contains(CapacidadeRede.PUBLICACAO_INTERNET);
		} catch (FalhaRedeException e) {
			return false;
		}
	}

	static String mensagemNaoHabilitado() {
		return "zrok não está habilitado";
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
		return sessaoProvedor.portaLocal();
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

	public ServicoPartida servico() {
		return servico;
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

	@Override
	public void close() {
		if (!fechado.compareAndSet(false, true)) {
			return;
		}
		RegistroHostLocal.remover(portaLocal(), this);
		try {
			assinaturaProvedor.cancelar();
		} catch (RuntimeException ignored) {
		}
		try {
			sessaoProvedor.fechar();
		} catch (RuntimeException ignored) {
		}
		if (provedorProprio) {
			provedor.fechar();
		}
		synchronized (lock) {
			mermarPorProvedor.clear();
			provedorPorMermar.clear();
			tokenMermarPorMermar.clear();
		}
	}
}
