package com.dsg.nexusmod.mermar.rede;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonNumber;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonValue;
import com.dsg.nexusmod.mermar.aplicacao.porta.ErroJogo;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.rede.BarramentoRede.EstadoConexao;
import com.dsg.nexusmod.network.AssinaturaRede;
import com.dsg.nexusmod.network.ErroRede;
import com.dsg.nexusmod.network.EstadoConexaoRede;
import com.dsg.nexusmod.network.FalhaRedeException;
import com.dsg.nexusmod.network.MensagemRecebida;
import com.dsg.nexusmod.network.MensagemRede;
import com.dsg.nexusmod.network.OuvinteRede;
import com.dsg.nexusmod.network.ProvedorRede;
import com.dsg.nexusmod.network.SessaoRede;

/**
 * Cliente da partida do Mermar: conecta como convidado pelo provedor genérico
 * de rede ou representa o cliente local do anfitrião na mesma instância.
 * Mantém a identidade do jogo separada da sessão genérica e publica os
 * envelopes do protocolo Mermar no {@link BarramentoRede}.
 */
public final class ClientePartida implements AutoCloseable {

	private static final Logger LOG = LoggerFactory.getLogger(ClientePartida.class);

	private final String host;
	private final int porta;
	private final ConfiguracaoRede configuracao;
	private final BarramentoRede barramento;
	private final Object lock = new Object();
	private final Object envioLock = new Object();
	private final AtomicLong sequenciaComandos = new AtomicLong();

	private ProvedorRede provedor;
	private final boolean provedorProprio;
	private volatile SessaoRede sessaoProvedor;
	private volatile ServidorPartida servidorLocal;
	private volatile AssinaturaRede assinatura;
	private volatile String nome;
	private volatile String idJogador;
	private volatile String tokenReconexao;
	private volatile String partidaId = "";
	private volatile boolean fechado;
	private volatile boolean hostConectado;
	private volatile boolean autenticado;
	private final Queue<Envelope> filaAntesAutenticar = new ConcurrentLinkedQueue<>();
	private final AtomicReference<CountDownLatch> esperaBemVindo = new AtomicReference<>();

	public ClientePartida(String host, int porta, ConfiguracaoRede configuracao, BarramentoRede barramento) {
		this(null, true, host, porta, configuracao, barramento);
	}

	public ClientePartida(ProvedorRede provedor, String host, int porta, ConfiguracaoRede configuracao,
			BarramentoRede barramento) {
		this(provedor, false, host, porta, configuracao, barramento);
	}

	private ClientePartida(ProvedorRede provedor, boolean provedorProprio, String host, int porta,
			ConfiguracaoRede configuracao, BarramentoRede barramento) {
		if (host == null || host.isBlank()) {
			throw new IllegalArgumentException("endereço do anfitrião é obrigatório");
		}
		if (porta < 1 || porta > 65535) {
			throw new IllegalArgumentException("Porta inválida: " + porta);
		}
		this.host = host.trim();
		this.porta = porta;
		this.configuracao = Objects.requireNonNull(configuracao, "configuração é obrigatória");
		this.barramento = Objects.requireNonNull(barramento, "barramento é obrigatório");
		this.provedor = provedor;
		this.provedorProprio = provedorProprio;
	}

	public void conectar(String nomeInformado) throws IOException {
		conectarInterno(nomeInformado, null, null, null);
	}

	public void conectar(String nomeInformado, String senha) throws IOException {
		conectarInterno(nomeInformado, null, null, senha);
	}

	/**
	 * Conecta com uma identidade/token já existentes (usado pelo anfitrião para
	 * entrar na própria sala local). Para retornar a uma sessão já conectada use
	 * {@link #reconectar()}.
	 */
	public void conectar(String nomeInformado, String idInformado, String tokenInformado) throws IOException {
		if (idInformado == null || idInformado.isBlank() || tokenInformado == null
				|| tokenInformado.isBlank()) {
			throw new FalhaConexaoException("Identificação e token de reconexão são obrigatórios");
		}
		conectarInterno(nomeInformado, idInformado.trim(), tokenInformado, null);
	}

	private void conectarInterno(String nomeInformado, String idInformado, String tokenInformado, String senha)
			throws IOException {
		if (nomeInformado == null || nomeInformado.isBlank()) {
			throw new FalhaConexaoException("Nome do jogador é obrigatório");
		}
		String nomeLimpo = nomeInformado.trim();
		synchronized (lock) {
			if (sessaoProvedor != null || servidorLocal != null) {
				throw new IllegalStateException("Cliente já está conectado");
			}
			if (idJogador != null || tokenReconexao != null) {
				throw new IllegalStateException("Cliente já possui identidade; use reconectar()");
			}
			fechado = false;
			nome = nomeLimpo;
		}
		if (idInformado != null) {
			ServidorPartida local = RegistroHostLocal.buscar(porta);
			if (local != null && local.anfitriaoId().equals(idInformado)) {
				conectarLocal(local, nomeLimpo, idInformado, tokenInformado);
				return;
			}
			throw new FalhaConexaoException("Identificação ou token de reconexão inválido",
					RegraJogoException.IDENTIDADE_INVALIDA);
		}
		conectarConvidado(nomeLimpo, senha);
	}

	private void conectarLocal(ServidorPartida servidor, String nomeLimpo, String idInformado,
			String tokenInformado) throws IOException {
		barramento.publicarEstado(EstadoConexao.CONECTANDO,
				"Conectando a " + enderecoExibicao() + "...");
		try {
			idJogador = idInformado;
			tokenReconexao = tokenInformado;
			partidaId = servidor.partidaId();
			servidorLocal = servidor;
			hostConectado = true;
			servidor.conectarClienteLocal(this, nomeLimpo, idInformado, tokenInformado);
			barramento.publicarEstado(EstadoConexao.CONECTADO,
					"Conectado a " + enderecoExibicao() + " como " + nome + " (" + idJogador + ")");
		} catch (FalhaConexaoException e) {
			hostConectado = false;
			servidorLocal = null;
			barramento.publicarEstado(EstadoConexao.ERRO, ProtocoloJogo.detalheErro(e));
			throw e;
		}
	}

	private void conectarConvidado(String nomeLimpo, String senha) throws IOException {
		barramento.publicarEstado(EstadoConexao.CONECTANDO,
				"Conectando a " + enderecoExibicao() + "...");
		ProvedorRede provedorAtual = provedor;
		try {
			if (provedorAtual == null) {
				provedorAtual = ProvedorRedePadrao.novo();
				provedor = provedorAtual;
			}
			SessaoRede sessao = provedorAtual.entrar(
					ProtocoloJogo.opcoesEntrada(host, porta, nomeLimpo, senha == null ? "" : senha));
			sessaoProvedor = sessao;
			autenticado = false;
			CountDownLatch espera = new CountDownLatch(1);
			esperaBemVindo.set(espera);
			assinatura = sessao.assinar(criarOuvinteProvedor());
			if (!espera.await(configuracao.timeoutConexaoMs(), TimeUnit.MILLISECONDS)) {
				fecharSessaoProvedor();
				FalhaConexaoException falha = new FalhaConexaoException(
						"Tempo esgotado aguardando aceite do anfitrião em " + enderecoExibicao(),
						CodigosErro.CONEXAO_RECUSADA);
				barramento.publicarEstado(EstadoConexao.ERRO, ProtocoloJogo.detalheErro(falha));
				throw falha;
			}
			if (!fechado) {
				barramento.publicarEstado(EstadoConexao.CONECTADO,
						"Conectado a " + enderecoExibicao() + " como " + nome + " (" + idJogador + ")");
			}
		} catch (FalhaRedeException e) {
			FalhaConexaoException falha = ProtocoloJogo.falhaConexao(e);
			barramento.publicarEstado(EstadoConexao.ERRO, ProtocoloJogo.detalheErro(falha));
			throw falha;
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			fecharSessaoProvedor();
			FalhaConexaoException falha = new FalhaConexaoException("Conexão interrompida", e);
			barramento.publicarEstado(EstadoConexao.ERRO, ProtocoloJogo.detalheErro(falha));
			throw falha;
		}
	}

	private OuvinteRede criarOuvinteProvedor() {
		return new OuvinteRede() {
			@Override
			public void aoReceberMensagem(MensagemRecebida recebida) {
				Envelope envelope;
				try {
					envelope = ProtocoloJogo.deMensagem(recebida.mensagem());
				} catch (RuntimeException e) {
					barramento.publicar(ProtocoloJogo.envelopeErro(partidaId, idJogador,
							CodigosErro.MENSAGEM_INVALIDA, "Mensagem inválida do servidor: " + e.getMessage()));
					return;
				}
				receberEnvelopeJogo(envelope);
			}

			@Override
			public void aoMudarConexao(EstadoConexaoRede estado, String detalhe) {
				barramento.publicarEstado(ServidorPartida.traduzirEstado(estado), detalhe);
			}

			@Override
			public void aoFalhar(ErroRede erro) {
				SessaoRede sessao = sessaoProvedor;
				if (sessao != null && sessao.conectada()) {
					barramento.publicar(ProtocoloJogo.envelopeErro(partidaId, idJogador, erro));
				} else {
					LOG.debug("Conexão de rede encerrada: {}", erro.mensagem());
				}
			}
		};
	}

	private void receberEnvelopeJogo(Envelope envelope) {
		if (envelope.tipo() == TipoMensagem.BEM_VINDO && !autenticado) {
			try {
				String idRecebido = envelope.payload().getString("jogadorId").map(String::trim)
						.filter(texto -> !texto.isEmpty())
						.orElseThrow(() -> new FalhaConexaoException(
								"Servidor não informou a identificação do jogador"));
				String tokenRecebido = envelope.payload().getString("tokenReconexao")
						.filter(texto -> !texto.isEmpty())
						.orElseThrow(() -> new FalhaConexaoException(
								"Servidor não informou o token de reconexão"));
				if (idJogador != null && !idJogador.equals(idRecebido)) {
					throw new FalhaConexaoException("Servidor devolveu identidade diferente na reconexão",
							RegraJogoException.IDENTIDADE_INVALIDA);
				}
				idJogador = idRecebido;
				tokenReconexao = tokenRecebido;
				String partidaRecebida = envelope.payload().getString("partida").orElse("");
				if (!partidaRecebida.isEmpty()) {
					partidaId = partidaRecebida;
				}
				sincronizarSequenciaAutorizada(envelope.payload());
				autenticado = true;
			} catch (FalhaConexaoException e) {
				barramento.publicarEstado(EstadoConexao.ERRO, ProtocoloJogo.detalheErro(e));
				barramento.publicar(ProtocoloJogo.envelopeErro(partidaId, idJogador, e.codigo(),
						e.getMessage()));
				CountDownLatch espera = esperaBemVindo.get();
				if (espera != null) {
					espera.countDown();
				}
				return;
			}
			barramento.publicar(envelope);
			CountDownLatch espera = esperaBemVindo.getAndSet(null);
			if (espera != null) {
				espera.countDown();
			}
			Envelope pendente;
			while ((pendente = filaAntesAutenticar.poll()) != null) {
				barramento.publicar(pendente);
			}
			return;
		}
		if (!autenticado) {
			filaAntesAutenticar.add(envelope);
			return;
		}
		barramento.publicar(envelope);
		if (envelope.tipo() == TipoMensagem.BEM_VINDO) {
			CountDownLatch espera = esperaBemVindo.getAndSet(null);
			if (espera != null) {
				espera.countDown();
			}
		}
	}

	void receberEnvelopeLocal(Envelope envelope) {
		if (fechado) {
			return;
		}
		if (envelope.tipo() == TipoMensagem.BEM_VINDO) {
			sincronizarSequenciaAutorizada(envelope.payload());
		}
		barramento.publicar(envelope);
	}

	/**
	 * Adota a última sequência aceita pelo anfitrião: o servidor é a fonte
	 * autoritativa e, ao restaurar a identidade (conexão inicial ou reconexão),
	 * o contador local volta a coincidir com o diário do host mesmo que algum
	 * comando tenha se perdido durante a desconexão.
	 */
	private void sincronizarSequenciaAutorizada(JsonObject payload) {
		long ultima = payload.getNumber("ultimaSequencia").map(BigDecimal::longValue).orElse(-1L);
		if (ultima >= 0) {
			sequenciaComandos.set(ultima);
		}
	}

	public void reconectar() throws IOException {
		if (servidorLocal != null) {
			reconectarLocal();
			return;
		}
		String nomeAtual;
		String idAtual;
		String tokenAtual;
		SessaoRede sessao;
		synchronized (lock) {
			if (idJogador == null || tokenReconexao == null) {
				throw new FalhaConexaoException("Não há identidade salva para reconectar");
			}
			sessao = sessaoProvedor;
			if (sessao == null) {
				throw new FalhaConexaoException("Não há sessão ativa para reconectar");
			}
			fechado = false;
			autenticado = false;
			nomeAtual = nome;
			idAtual = idJogador;
			tokenAtual = tokenReconexao;
		}
		barramento.publicarEstado(EstadoConexao.RECONECTANDO,
				"Reconectando como " + nomeAtual + " (" + idAtual + ") em " + enderecoExibicao() + "...");
		CountDownLatch espera = new CountDownLatch(1);
		esperaBemVindo.set(espera);
		try {
			sessao.reconectar();
			if (!espera.await(configuracao.timeoutConexaoMs(), TimeUnit.MILLISECONDS)) {
				FalhaConexaoException falha = new FalhaConexaoException(
						"Tempo esgotado aguardando restauração da identidade " + idAtual,
						CodigosErro.CONEXAO_RECUSADA);
				barramento.publicarEstado(EstadoConexao.ERRO, ProtocoloJogo.detalheErro(falha));
				throw falha;
			}
			barramento.publicarEstado(EstadoConexao.CONECTADO,
					"Reconectado a " + enderecoExibicao() + " como " + nomeAtual + " (" + idAtual + ")");
		} catch (FalhaRedeException e) {
			FalhaConexaoException falha = ProtocoloJogo.falhaConexao(e);
			barramento.publicarEstado(EstadoConexao.ERRO, "Falha ao reconectar: " + falha.getMessage());
			throw falha;
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			FalhaConexaoException falha = new FalhaConexaoException("Reconexão interrompida", e);
			barramento.publicarEstado(EstadoConexao.ERRO, "Falha ao reconectar: " + falha.getMessage());
			throw falha;
		}
	}

	private void reconectarLocal() throws IOException {
		ServidorPartida servidor = servidorLocal;
		if (servidor == null) {
			throw new FalhaConexaoException("Não há sessão ativa para reconectar");
		}
		if (idJogador == null || tokenReconexao == null) {
			throw new FalhaConexaoException("Não há identidade salva para reconectar");
		}
		fechado = false;
		barramento.publicarEstado(EstadoConexao.RECONECTANDO,
				"Reconectando como " + nome + " (" + idJogador + ") em " + enderecoExibicao() + "...");
		try {
			hostConectado = true;
			servidor.reconectarClienteLocal(this, idJogador, tokenReconexao);
			barramento.publicarEstado(EstadoConexao.CONECTADO,
					"Reconectado a " + enderecoExibicao() + " como " + nome + " (" + idJogador + ")");
		} catch (FalhaConexaoException e) {
			hostConectado = false;
			barramento.publicarEstado(EstadoConexao.ERRO, "Falha ao reconectar: " + e.getMessage());
			throw e;
		}
	}

	/**
	 * Encerra a conexão atual preservando a identidade e o token para uma
	 * reconexão posterior. Não sai da sala.
	 */
	public void desconectar() {
		if (servidorLocal != null) {
			ServidorPartida servidor = servidorLocal;
			hostConectado = false;
			servidor.desconectarClienteLocal(this);
			barramento.publicarEstado(EstadoConexao.DESCONECTADO,
					"Desconectado; identidade " + idJogador + " preservada para reconexão");
			return;
		}
		SessaoRede sessao = sessaoProvedor;
		if (sessao != null) {
			try {
				sessao.desconectar();
			} catch (FalhaRedeException e) {
				barramento.publicarEstado(EstadoConexao.DESCONECTADO,
						"Desconectado; identidade " + idJogador + " preservada para reconexão");
			}
		} else {
			barramento.publicarEstado(EstadoConexao.DESCONECTADO, "Sem conexão ativa");
		}
	}

	public void sair() throws IOException {
		if (servidorLocal != null) {
			desconectar();
			fecharRecursosLocais();
			return;
		}
		SessaoRede sessao = sessaoProvedor;
		if (sessao != null) {
			try {
				sessao.sair();
			} catch (FalhaRedeException e) {
				throw ProtocoloJogo.falhaConexao(e);
			}
		}
		fechado = true;
	}

	/**
	 * Encerra definitivamente o cliente, liberando conexão e assinatura.
	 */
	public void fechar() {
		if (servidorLocal != null) {
			ServidorPartida servidor = servidorLocal;
			hostConectado = false;
			servidor.desconectarClienteLocal(this);
			fecharRecursosLocais();
			return;
		}
		synchronized (lock) {
			fechado = true;
		}
		fecharRecursosProvedor();
	}

	private void fecharRecursosLocais() {
		servidorLocal = null;
		fechado = true;
		barramento.publicarEstado(EstadoConexao.DESCONECTADO, "Conexão encerrada");
	}

	private void fecharRecursosProvedor() {
		fechado = true;
		AssinaturaRede atual = assinatura;
		assinatura = null;
		if (atual != null) {
			atual.cancelar();
		}
		SessaoRede sessao = sessaoProvedor;
		sessaoProvedor = null;
		if (sessao != null) {
			try {
				sessao.fechar();
			} catch (RuntimeException ignored) {
			}
		}
		if (provedorProprio && provedor != null) {
			provedor.fechar();
		}
		barramento.publicarEstado(EstadoConexao.DESCONECTADO, "Conexão encerrada");
	}

	private void fecharSessaoProvedor() {
		SessaoRede sessao = sessaoProvedor;
		if (sessao != null) {
			try {
				sessao.fechar();
			} catch (RuntimeException ignored) {
			}
		}
	}

	private void publicarErroEnvelope(String codigo, String mensagem) {
		barramento.publicar(ProtocoloJogo.envelopeErro(partidaId, idJogador, codigo, mensagem));
	}

	private SessaoRede exigirSessaoConectada() throws FalhaConexaoException {
		if (servidorLocal != null) {
			if (!hostConectado) {
				throw new FalhaConexaoException("Cliente não está conectado");
			}
			return null;
		}
		SessaoRede sessao = sessaoProvedor;
		if (sessao == null || !sessao.conectada()) {
			throw new FalhaConexaoException("Cliente não está conectado");
		}
		return sessao;
	}

	public void marcarPronto(boolean pronto) throws IOException {
		if (servidorLocal != null) {
			if (!hostConectado) {
				throw new FalhaConexaoException("Cliente não está conectado");
			}
			try {
				servidorLocal.marcarProntoAnfitriao(pronto);
			} catch (FalhaConexaoException e) {
				if (RegraJogoException.PARTIDA_JA_INICIADA.equals(e.codigo())
						|| RegraJogoException.IDENTIDADE_INVALIDA.equals(e.codigo())) {
					publicarErroEnvelope(e.codigo(), e.getMessage());
					return;
				}
				throw e;
			}
			return;
		}
		SessaoRede sessao = exigirSessaoConectada();
		try {
			sessao.marcarPronto(pronto);
		} catch (FalhaRedeException e) {
			FalhaConexaoException falha = ProtocoloJogo.falhaConexao(e);
			if (RegraJogoException.PARTIDA_JA_INICIADA.equals(falha.codigo())) {
				publicarErroEnvelope(falha.codigo(), falha.getMessage());
				return;
			}
			throw falha;
		}
	}

	public void iniciarPartida() throws IOException {
		if (servidorLocal != null) {
			if (!hostConectado) {
				throw new FalhaConexaoException("Cliente não está conectado");
			}
			try {
				servidorLocal.iniciarPartidaAnfitriao();
			} catch (FalhaConexaoException e) {
				if (CodigosErro.CONEXAO_RECUSADA.equals(e.codigo())
						&& !(e.getCause() instanceof FalhaRedeException)) {
					throw e;
				}
				publicarErroEnvelope(e.codigo(), e.getMessage());
			}
			return;
		}
		SessaoRede sessao = exigirSessaoConectada();
		try {
			sessao.iniciar();
		} catch (FalhaRedeException e) {
			FalhaConexaoException falha = ProtocoloJogo.falhaConexao(e);
			publicarErroEnvelope(falha.codigo(), falha.getMessage());
		}
	}

	public Envelope enviarComando(JsonObject comando) throws IOException {
		return enviarEnvelope(comando);
	}

	private Envelope enviarEnvelope(JsonObject comando) throws IOException {
		if (servidorLocal != null) {
			synchronized (envioLock) {
				if (!hostConectado) {
					throw new FalhaConexaoException("Cliente não está conectado");
				}
				long sequencia = sequenciaComandos.incrementAndGet();
				Envelope envelope = new Envelope(TipoMensagem.COMANDO, partidaId, idJogador, sequencia, comando);
				try {
					servidorLocal.processarEnvelopeLocal(envelope);
				} catch (RuntimeException e) {
					sequenciaComandos.set(sequencia - 1);
					throw e;
				}
				return envelope;
			}
		}
		synchronized (envioLock) {
			SessaoRede sessao = exigirSessaoConectada();
			long sequencia = sequenciaComandos.incrementAndGet();
			Envelope envelope = new Envelope(TipoMensagem.COMANDO, partidaId, idJogador, sequencia, comando);
			try {
				sessao.enviar(ProtocoloJogo.paraMensagem(envelope));
			} catch (FalhaRedeException e) {
				// Um comando que não saiu do cliente não pode deixar buraco na
				// numeração: o anfitrião exige sequências contínuas por jogador.
				sequenciaComandos.set(sequencia - 1);
				throw ProtocoloJogo.falhaConexao(e);
			}
			return envelope;
		}
	}

	public Envelope escolherNavio(TipoNavio navio) throws IOException {
		Objects.requireNonNull(navio, "embarcação é obrigatória");
		if (!navio.escolhaInicial()) {
			throw new IllegalArgumentException("Escolha inicial deve ser escuna ou caravela");
		}
		return enviarComando(JsonObject.builder()
				.put("acao", Preparacao.ACAO_ESCOLHER_NAVIO)
				.put("navio", navio.name())
				.build());
	}

	/** Escolha inicial no modo de capitães em lote: capitão do próprio lote + embarcação. */
	public Envelope escolherCapitaoInicial(String capitaoId, TipoNavio navio) throws IOException {
		if (capitaoId == null || capitaoId.isBlank()) {
			throw new IllegalArgumentException("Capitão é obrigatório");
		}
		Objects.requireNonNull(navio, "embarcação é obrigatória");
		if (!navio.escolhaInicial()) {
			throw new IllegalArgumentException("Escolha inicial deve ser escuna ou caravela");
		}
		return enviarComando(JsonObject.builder()
				.put("acao", Preparacao.ACAO_ESCOLHER_NAVIO)
				.put("capitao", capitaoId.trim())
				.put("navio", navio.name())
				.build());
	}

	/** Escolha do capitão sucessor (modo em lote) e da embarcação. */
	public Envelope escolherSucessor(String capitaoId, TipoNavio navio) throws IOException {
		if (capitaoId == null || capitaoId.isBlank()) {
			throw new IllegalArgumentException("Capitão é obrigatório");
		}
		Objects.requireNonNull(navio, "embarcação é obrigatória");
		if (!navio.escolhaInicial()) {
			throw new IllegalArgumentException("Navio de sucessão deve ser escuna ou caravela");
		}
		return enviarComando(JsonObject.builder()
				.put("acao", com.dsg.nexusmod.mermar.dominio.Partida.ACAO_ESCOLHER_SUCESSOR)
				.put("capitao", capitaoId.trim())
				.put("navio", navio.name())
				.build());
	}

	public Envelope mover(String zona, String porto) throws IOException {
		if (zona == null || zona.isBlank()) {
			throw new IllegalArgumentException("Zona de destino é obrigatória");
		}
		JsonObject.Builder comando = JsonObject.builder()
				.put("acao", com.dsg.nexusmod.mermar.dominio.Partida.ACAO_MOVER)
				.put("zona", zona.trim());
		if (porto != null && !porto.isBlank()) {
			comando.put("porto", porto.trim());
		}
		return enviarComando(comando.build());
	}

	public Envelope rastrear(String alvo) throws IOException {
		JsonObject.Builder comando = JsonObject.builder()
				.put("acao", com.dsg.nexusmod.mermar.dominio.Partida.ACAO_RASTREAR);
		if (alvo != null && !alvo.isBlank()) {
			comando.put("alvo", alvo.trim());
		}
		return enviarComando(comando.build());
	}

	public Envelope rastrearInvestigandoRumor() throws IOException {
		return enviarComando(JsonObject.builder()
				.put("acao", com.dsg.nexusmod.mermar.dominio.Partida.ACAO_RASTREAR)
				.put("investigarRumor", true)
				.build());
	}

	public Envelope usarCartaGloria(String cartaId) throws IOException {
		if (cartaId == null || cartaId.isBlank()) {
			throw new IllegalArgumentException("Carta de glória é obrigatória");
		}
		return enviarComando(JsonObject.builder()
				.put("acao", com.dsg.nexusmod.mermar.dominio.Partida.ACAO_USAR_CARTA_GLORIA)
				.put("carta", cartaId.trim())
				.build());
	}

	public Envelope acaoPorto() throws IOException {
		return acaoPorto(null);
	}

	public Envelope acaoPorto(JsonObject parametros) throws IOException {
		JsonObject.Builder comando = JsonObject.builder()
				.put("acao", com.dsg.nexusmod.mermar.dominio.Partida.ACAO_PORTO);
		if (parametros != null) {
			for (String chave : parametros.keys()) {
				comando.put(chave, parametros.get(chave));
			}
		}
		return enviarComando(comando.build());
	}

	public Envelope passar() throws IOException {
		return enviarComando(JsonObject.builder()
				.put("acao", com.dsg.nexusmod.mermar.dominio.Partida.ACAO_PASSAR)
				.build());
	}

	public Envelope enterrarOuro(int quantidade) throws IOException {
		if (quantidade <= 0) {
			throw new IllegalArgumentException("Quantidade a enterrar deve ser positiva");
		}
		return enviarComando(JsonObject.builder()
				.put("acao", com.dsg.nexusmod.mermar.dominio.Partida.ACAO_PORTO)
				.put("atividade", com.dsg.nexusmod.mermar.dominio.AcaoPorto.ATIVIDADE_ENTERRAR_OURO)
				.put("quantidade", BigDecimal.valueOf(quantidade))
				.build());
	}

	public Envelope declararVitoria() throws IOException {
		return enviarComando(JsonObject.builder()
				.put("acao", com.dsg.nexusmod.mermar.dominio.Partida.ACAO_DECLARAR_VITORIA)
				.build());
	}

	public Envelope aplicarSaque(String modo) throws IOException {
		String modoLimpo = modo == null || modo.isBlank() ? "TUDO"
				: modo.trim().toUpperCase(java.util.Locale.ROOT);
		return enviarComando(JsonObject.builder()
				.put("acao", com.dsg.nexusmod.mermar.dominio.Partida.ACAO_APLICAR_SAQUE)
				.put("modo", modoLimpo)
				.build());
	}

	public Envelope resolverDecisao(String decisaoId, String opcao) throws IOException {
		return resolverDecisao(decisaoId, opcao, null);
	}

	public Envelope resolverDecisao(String decisaoId, String opcao, List<Integer> dados) throws IOException {
		if (decisaoId == null || decisaoId.isBlank()) {
			throw new IllegalArgumentException("Identificação da decisão é obrigatória");
		}
		JsonObject.Builder comando = JsonObject.builder()
				.put("acao", com.dsg.nexusmod.mermar.dominio.Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisaoId.trim());
		if (opcao != null && !opcao.isBlank()) {
			comando.put("opcao", opcao.trim());
		}
		if (dados != null && !dados.isEmpty()) {
			List<JsonValue> valores = new ArrayList<>(dados.size());
			for (Integer indice : dados) {
				if (indice == null || indice < 0) {
					throw new IllegalArgumentException("Índice de dado inválido para seleção: " + indice);
				}
				valores.add(new JsonNumber(BigDecimal.valueOf(indice)));
			}
			comando.put("dados", JsonArray.of(valores.toArray(JsonValue[]::new)));
		}
		return enviarComando(comando.build());
	}

	public void reenviar(Envelope envelope) throws IOException {
		if (servidorLocal != null) {
			if (!hostConectado) {
				throw new FalhaConexaoException("Cliente não está conectado");
			}
			servidorLocal.processarEnvelopeLocal(envelope);
			return;
		}
		SessaoRede sessao = exigirSessaoConectada();
		try {
			sessao.enviar(ProtocoloJogo.paraMensagem(envelope));
		} catch (FalhaRedeException e) {
			throw ProtocoloJogo.falhaConexao(e);
		}
	}

	public String host() {
		return host;
	}

	public int porta() {
		return porta;
	}

	public String nome() {
		return nome;
	}

	public String idJogador() {
		return idJogador;
	}

	public String tokenReconexao() {
		return tokenReconexao;
	}

	public String partidaId() {
		return partidaId;
	}

	public boolean conectado() {
		if (servidorLocal != null) {
			return hostConectado && !fechado;
		}
		SessaoRede sessao = sessaoProvedor;
		return sessao != null && sessao.conectada() && autenticado && !fechado;
	}

	public boolean estaFechado() {
		return fechado;
	}

	private String enderecoExibicao() {
		return host + ":" + porta;
	}

	@Override
	public void close() {
		fechar();
	}
}
