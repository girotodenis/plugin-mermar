package com.dsg.nexusmod.mermar.rede;

import java.io.EOFException;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonNumber;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonValue;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.rede.BarramentoRede.EstadoConexao;

/**
 * Cliente da partida em rede local ou por WebSocket (URL pública zrok). Conecta-se ao anfitrião, troca jogador e
 * token de reconexão, lê/escreve envelopes com framing e permite reconectar
 * com a mesma identidade. I/O e heartbeat rodam fora da EDT.
 */
public final class ClientePartida implements AutoCloseable {

	private static final Logger LOG = LoggerFactory.getLogger(ClientePartida.class);

	private record Handshake(CanalAtivo ativo, Envelope bemVindo, String idJogador, String tokenReconexao) {
	}

	private final String host;
	private final int porta;
	private final ConfiguracaoRede configuracao;
	private final BarramentoRede barramento;
	private final Object lock = new Object();
	private final AtomicLong sequenciaComandos = new AtomicLong();

	private volatile String nome;
	private volatile String idJogador;
	private volatile String tokenReconexao;
	private volatile String partidaId = "";
	private volatile CanalAtivo canal;
	private volatile boolean fechado;

	public ClientePartida(String host, int porta, ConfiguracaoRede configuracao, BarramentoRede barramento) {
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
	}

	public void conectar(String nomeInformado) throws IOException {
		conectarInterno(nomeInformado, null, null, null);
	}

	public void conectar(String nomeInformado, String senha) throws IOException {
		conectarInterno(nomeInformado, null, null, senha);
	}

	/**
	 * Conecta com uma identidade/token já existentes (usado pelo anfitrião para
	 * entrar na própria sala via loopback). Para retornar a uma sessão já
	 * conectada use {@link #reconectar()}.
	 */
	public void conectar(String nomeInformado, String idInformado, String tokenInformado) throws IOException {
		if (idInformado == null || idInformado.isBlank() || tokenInformado == null || tokenInformado.isBlank()) {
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
			if (canal != null) {
				throw new IllegalStateException("Cliente já está conectado");
			}
			if (idJogador != null || tokenReconexao != null) {
				throw new IllegalStateException("Cliente já possui identidade; use reconectar()");
			}
			fechado = false;
			nome = nomeLimpo;
		}
		barramento.publicarEstado(EstadoConexao.CONECTANDO, "Conectando a " + enderecoExibicao() + "...");
		try {
			Handshake handshake = executarHandshake(nomeLimpo, idInformado, tokenInformado, senha);
			synchronized (lock) {
				instalar(handshake);
			}
			barramento.publicarEstado(EstadoConexao.CONECTADO,
					"Conectado a " + enderecoExibicao() + " como " + nome + " (" + idJogador + ")");
		} catch (IOException e) {
			barramento.publicarEstado(EstadoConexao.ERRO, detalheErro(e));
			throw e;
		}
	}

	public void reconectar() throws IOException {
		String nomeAtual;
		String idAtual;
		String tokenAtual;
		synchronized (lock) {
			if (idJogador == null || tokenReconexao == null) {
				throw new FalhaConexaoException("Não há identidade salva para reconectar");
			}
			fecharCanalAtual();
			fechado = false;
			nomeAtual = nome;
			idAtual = idJogador;
			tokenAtual = tokenReconexao;
		}
		barramento.publicarEstado(EstadoConexao.RECONECTANDO,
				"Reconectando como " + nomeAtual + " (" + idAtual + ") em " + enderecoExibicao() + "...");
		try {
			Handshake handshake = executarHandshake(nomeAtual, idAtual, tokenAtual, null);
			synchronized (lock) {
				instalar(handshake);
			}
			barramento.publicarEstado(EstadoConexao.CONECTADO,
					"Reconectado a " + enderecoExibicao() + " como " + nomeAtual + " (" + idAtual + ")");
		} catch (IOException e) {
			barramento.publicarEstado(EstadoConexao.ERRO, "Falha ao reconectar: " + e.getMessage());
			throw e;
		}
	}

	/**
	 * Encerra a conexão atual preservando a identidade e o token para uma
	 * reconexão posterior. Não envia SAIR ao servidor.
	 */
	public void desconectar() {
		boolean tinhaCanal;
		synchronized (lock) {
			tinhaCanal = canal != null;
			fecharCanalAtual();
		}
		if (tinhaCanal) {
			barramento.publicarEstado(EstadoConexao.DESCONECTADO,
					"Desconectado; identidade " + idJogador + " preservada para reconexão");
		} else {
			barramento.publicarEstado(EstadoConexao.DESCONECTADO, "Sem conexão ativa");
		}
	}

	public void sair() throws IOException {
		CanalAtivo ativo;
		String id;
		synchronized (lock) {
			ativo = canal;
			id = idJogador == null ? "" : idJogador;
		}
		if (ativo != null) {
			try {
				ativo.canal.enviar(new Envelope(TipoMensagem.SAIR, partidaId, id, 0, JsonObject.empty()));
			} catch (IOException e) {
				LOG.debug("Falha ao enviar SAIR: {}", e.getMessage());
			}
		}
		fechar();
	}

	/**
	 * Encerra definitivamente o cliente, liberando socket, leitor e heartbeat.
	 */
	public void fechar() {
		boolean tinhaCanal;
		synchronized (lock) {
			fechado = true;
			tinhaCanal = canal != null;
			fecharCanalAtual();
		}
		if (tinhaCanal) {
			barramento.publicarEstado(EstadoConexao.DESCONECTADO, "Conexão encerrada");
		}
	}

	private void fecharCanalAtual() {
		CanalAtivo anterior = canal;
		canal = null;
		if (anterior != null) {
			anterior.fechar();
		}
	}

	private Handshake executarHandshake(String nomeInformado, String idInformado, String tokenInformado,
			String senha) throws IOException {
		TransporteConexao transporte = null;
		try {
			transporte = TransporteConexao.abrir(host, porta, configuracao.timeoutConexaoMs());
			transporte.definirTimeoutLeitura(configuracao.timeoutConexaoMs());
			CanalMensagens canalNovo = new CanalMensagens(transporte.entrada(), transporte.saida(), transporte::close);
			JsonObject.Builder payload = JsonObject.builder().put("nome", nomeInformado == null ? "" : nomeInformado);
			if (tokenInformado != null && !tokenInformado.isEmpty()) {
				payload.put("tokenReconexao", tokenInformado);
			} else if (senha != null && !senha.isBlank()) {
				payload.put("senha", senha.trim());
			}
			Envelope entrar = new Envelope(TipoMensagem.ENTRAR, partidaId,
					idInformado == null ? "" : idInformado, 0, payload.build());
			canalNovo.enviar(entrar);
			Envelope resposta = canalNovo.receber();
			if (resposta.tipo() == TipoMensagem.ERRO) {
				String codigo = resposta.payload().getString("codigo").orElse(CodigosErro.CONEXAO_RECUSADA);
				String mensagem = resposta.payload().getString("mensagem")
						.orElse("Entrada recusada pelo servidor");
				canalNovo.close();
				throw new FalhaConexaoException(mensagem, codigo);
			}
			if (resposta.tipo() != TipoMensagem.BEM_VINDO) {
				canalNovo.close();
				throw new FalhaConexaoException("Resposta inesperada do servidor: " + resposta.tipo());
			}
			String idRecebido = resposta.payload().getString("jogadorId").map(String::trim)
					.filter(texto -> !texto.isEmpty())
					.orElseThrow(() -> {
						canalNovo.close();
						return new FalhaConexaoException("Servidor não informou a identificação do jogador");
					});
			String tokenRecebido = resposta.payload().getString("tokenReconexao").filter(texto -> !texto.isEmpty())
					.orElseThrow(() -> {
						canalNovo.close();
						return new FalhaConexaoException("Servidor não informou o token de reconexão");
					});
			if (idInformado != null && !idInformado.equals(idRecebido)) {
				canalNovo.close();
				throw new FalhaConexaoException("Servidor devolveu identidade diferente na reconexão");
			}
			transporte.definirTimeoutLeitura(0);
			Heartbeat heartbeat = new Heartbeat(configuracao.intervaloHeartbeatMs(),
					configuracao.timeoutInatividadeMs(), System::currentTimeMillis);
			CanalAtivo ativo = new CanalAtivo(canalNovo, heartbeat, transporte);
			return new Handshake(ativo, resposta, idRecebido, tokenRecebido);
		} catch (FalhaConexaoException e) {
			fecharSilencioso(transporte);
			throw e;
		} catch (IOException e) {
			fecharSilencioso(transporte);
			throw new FalhaConexaoException(
					"Falha ao conectar a " + enderecoExibicao() + ": " + mensagemErro(e), e);
		} catch (RuntimeException e) {
			fecharSilencioso(transporte);
			throw new FalhaConexaoException(
					"Falha ao conectar a " + enderecoExibicao() + ": " + mensagemErro(e), e);
		}
	}

	private void instalar(Handshake handshake) {
		CanalAtivo ativo = handshake.ativo();
		Envelope bemVindo = handshake.bemVindo();
		idJogador = handshake.idJogador();
		tokenReconexao = handshake.tokenReconexao();
		if (!bemVindo.partida().isEmpty()) {
			partidaId = bemVindo.partida();
		}
		canal = ativo;
		ativo.heartbeat.iniciar(new Heartbeat.Monitor() {
			@Override
			public void enviarPing() {
				ClientePartida.this.enviarPing(ativo);
			}

			@Override
			public void aoExpirar() {
				ClientePartida.this.tratarQueda(ativo, "Tempo limite sem resposta (heartbeat)");
			}
		});
		barramento.publicar(bemVindo);
		Thread.ofVirtual().name("mermar-leitor-cliente-" + idJogador).start(() -> lerLoop(ativo));
	}

	private void lerLoop(CanalAtivo ativo) {
		try {
			while (!fechado && canal == ativo) {
				Envelope envelope = ativo.canal.receber();
				ativo.heartbeat.registrarAtividade();
				if (envelope.tipo() == TipoMensagem.PING) {
					responderPong(ativo, envelope);
					continue;
				}
				if (envelope.tipo() == TipoMensagem.PONG) {
					continue;
				}
				barramento.publicar(envelope);
			}
		} catch (EOFException e) {
			tratarQueda(ativo, "Servidor encerrou a conexão");
		} catch (ProtocoloException e) {
			tratarQueda(ativo, "Mensagem inválida do servidor: " + e.getMessage());
		} catch (IOException e) {
			tratarQueda(ativo, "Conexão perdida: " + e.getMessage());
		}
	}

	private void tratarQueda(CanalAtivo ativo, String motivo) {
		synchronized (lock) {
			if (canal != ativo) {
				return;
			}
			canal = null;
			ativo.fechar();
		}
		barramento.publicarEstado(EstadoConexao.DESCONECTADO, motivo);
	}

	private void enviarPing(CanalAtivo ativo) {
		if (!ativo.ativa() || canal != ativo) {
			return;
		}
		try {
			ativo.canal.enviar(new Envelope(TipoMensagem.PING, partidaId,
					idJogador == null ? "" : idJogador, 0,
					JsonObject.builder().put("enviadoEm",
							java.math.BigDecimal.valueOf(System.currentTimeMillis())).build()));
		} catch (IOException e) {
			tratarQueda(ativo, "Falha ao enviar ping: " + e.getMessage());
		}
	}

	private void responderPong(CanalAtivo ativo, Envelope envelope) {
		JsonObject.Builder payload = JsonObject.builder();
		JsonValue enviadoEm = envelope.payload().get("enviadoEm");
		if (enviadoEm != null) {
			payload.put("enviadoEm", enviadoEm);
		}
		try {
			ativo.canal.enviar(new Envelope(TipoMensagem.PONG, partidaId,
					idJogador == null ? "" : idJogador, 0, payload.build()));
		} catch (IOException e) {
			tratarQueda(ativo, "Falha ao responder ping: " + e.getMessage());
		}
	}

	private CanalAtivo canalAtual() throws FalhaConexaoException {
		CanalAtivo atual = canal;
		if (atual == null) {
			throw new FalhaConexaoException("Cliente não está conectado");
		}
		return atual;
	}

	private void escrever(CanalAtivo ativo, Envelope envelope) throws IOException {
		try {
			ativo.canal.enviar(envelope);
		} catch (IOException e) {
			tratarQueda(ativo, "Falha ao enviar mensagem: " + e.getMessage());
			throw new FalhaConexaoException("Falha ao enviar mensagem: " + e.getMessage(), e);
		}
	}

	public void marcarPronto(boolean pronto) throws IOException {
		CanalAtivo ativo = canalAtual();
		escrever(ativo, new Envelope(TipoMensagem.PRONTO, partidaId, idJogador, 0,
				JsonObject.builder().put("pronto", pronto).build()));
	}

	public void iniciarPartida() throws IOException {
		CanalAtivo ativo = canalAtual();
		escrever(ativo, new Envelope(TipoMensagem.INICIAR, partidaId, idJogador, 0, JsonObject.empty()));
	}

	public Envelope enviarComando(JsonObject comando) throws IOException {
		CanalAtivo ativo = canalAtual();
		long sequencia = sequenciaComandos.incrementAndGet();
		Envelope envelope = new Envelope(TipoMensagem.COMANDO, partidaId, idJogador, sequencia, comando);
		escrever(ativo, envelope);
		return envelope;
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
				.put("quantidade", java.math.BigDecimal.valueOf(quantidade))
				.build());
	}

	public Envelope declararVitoria() throws IOException {
		return enviarComando(JsonObject.builder()
				.put("acao", com.dsg.nexusmod.mermar.dominio.Partida.ACAO_DECLARAR_VITORIA)
				.build());
	}

	public Envelope aplicarSaque(String modo) throws IOException {
		String modoLimpo = modo == null || modo.isBlank() ? "TUDO" : modo.trim().toUpperCase(java.util.Locale.ROOT);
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
		CanalAtivo ativo = canalAtual();
		escrever(ativo, envelope);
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
		return canal != null;
	}

	public boolean estaFechado() {
		return fechado;
	}

	private static void fecharSilencioso(TransporteConexao transporte) {
		if (transporte == null) {
			return;
		}
		try {
			transporte.close();
		} catch (RuntimeException ignored) {
		}
	}

	private String enderecoExibicao() {
		return TransporteConexao.ehUrlWebSocket(host) ? host : host + ":" + porta;
	}

	private static String mensagemErro(Exception e) {
		String mensagem = e.getMessage();
		return mensagem == null || mensagem.isBlank() ? e.getClass().getSimpleName() : mensagem;
	}

	private static String detalheErro(IOException e) {
		String mensagem = mensagemErro(e);
		if (e instanceof FalhaConexaoException falha && falha.codigo() != null && !falha.codigo().isBlank()
				&& !CodigosErro.CONEXAO_RECUSADA.equals(falha.codigo())) {
			return mensagem + " [" + falha.codigo() + "]";
		}
		return mensagem;
	}

	private final class CanalAtivo {

		private final CanalMensagens canal;
		private final Heartbeat heartbeat;
		private final TransporteConexao transporte;

		private CanalAtivo(CanalMensagens canal, Heartbeat heartbeat, TransporteConexao transporte) {
			this.canal = canal;
			this.heartbeat = heartbeat;
			this.transporte = transporte;
		}

		private boolean ativa() {
			return transporte.aberto() && heartbeat != null && !heartbeat.expirou();
		}

		private void fechar() {
			heartbeat.close();
			canal.close();
		}
	}

	@Override
	public void close() {
		fechar();
	}
}
