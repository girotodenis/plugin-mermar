package com.dsg.nexusmod.network.provedor;

import java.io.EOFException;
import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.network.AssinaturaRede;
import com.dsg.nexusmod.network.EnderecoPublico;
import com.dsg.nexusmod.network.ErroRede;
import com.dsg.nexusmod.network.EstadoConexaoRede;
import com.dsg.nexusmod.network.EstadoPublicacao;
import com.dsg.nexusmod.network.EstadoSalaRede;
import com.dsg.nexusmod.network.FalhaRedeException;
import com.dsg.nexusmod.network.MensagemRecebida;
import com.dsg.nexusmod.network.MensagemRede;
import com.dsg.nexusmod.network.OpcoesEntrada;
import com.dsg.nexusmod.network.OuvinteRede;
import com.dsg.nexusmod.network.SessaoRede;
import com.dsg.nexusmod.network.rpc.JsonRede;

/** Sessão convidada: conecta-se ao anfitrião por TCP/WebSocket e troca mensagens opacas. */
final class SessaoConvidadaRede implements SessaoRede {

	private static final Logger LOG = LoggerFactory.getLogger(SessaoConvidadaRede.class);

	private final String id;
	private final OpcoesEntrada opcoes;
	private final ConfiguracaoProvedorRede config;
	private final Executor executor;
	private final Object lock = new Object();
	private final Object ouvintesLock = new Object();
	private final List<Inscricao> ouvintes = new CopyOnWriteArrayList<>();
	private final List<java.util.function.Consumer<OuvinteRede>> pendentes = new ArrayList<>();
	private final AtomicBoolean fechada = new AtomicBoolean();
	private final AtomicBoolean saiu = new AtomicBoolean();

	private volatile String idJogador;
	private volatile String tokenReconexao;
	private volatile String salaId = "";
	private volatile EstadoSalaRede sala;
	private volatile EstadoConexaoRede estado = EstadoConexaoRede.DESCONECTADO;
	private volatile CanalAtivo canal;

	SessaoConvidadaRede(String id, OpcoesEntrada opcoes, ConfiguracaoProvedorRede config, Executor executor) {
		this.id = Objects.requireNonNull(id, "id da sessão é obrigatório");
		this.opcoes = Objects.requireNonNull(opcoes, "opções são obrigatórias");
		this.config = Objects.requireNonNull(config, "configuração é obrigatória");
		this.executor = Objects.requireNonNull(executor, "executor é obrigatório");
	}

	void conectarInicial() throws FalhaRedeException {
		conectar(false);
	}

	@Override
	public String id() {
		return id;
	}

	@Override
	public String idJogador() {
		return idJogador;
	}

	@Override
	public String idSala() {
		return salaId;
	}

	@Override
	public boolean anfitriao() {
		return false;
	}

	@Override
	public boolean conectada() {
		return !fechada.get() && estado == EstadoConexaoRede.CONECTADO && canal != null;
	}

	@Override
	public EstadoConexaoRede estadoConexao() {
		return estado;
	}

	@Override
	public Optional<EstadoSalaRede> sala() {
		return Optional.ofNullable(sala);
	}

	@Override
	public List<String> enderecosLocais() {
		return List.of();
	}

	@Override
	public int portaLocal() {
		return 0;
	}

	@Override
	public AssinaturaRede assinar(OuvinteRede ouvinte) {
		Objects.requireNonNull(ouvinte, "ouvinte é obrigatório");
		Inscricao inscricao = new Inscricao(ouvinte);
		List<java.util.function.Consumer<OuvinteRede>> aEntregar;
		synchronized (ouvintesLock) {
			ouvintes.add(inscricao);
			aEntregar = new ArrayList<>(pendentes);
			pendentes.clear();
		}
		EstadoSalaRede estadoSala = sala;
		EstadoConexaoRede conexao = estado;
		executor.execute(() -> {
			if (!inscricao.ativa()) {
				return;
			}
			for (java.util.function.Consumer<OuvinteRede> acao : aEntregar) {
				try {
					acao.accept(ouvinte);
				} catch (RuntimeException ignored) {
				}
			}
			try {
				if (estadoSala != null) {
					ouvinte.aoAtualizarSala(estadoSala);
				}
				ouvinte.aoMudarConexao(conexao, "");
			} catch (RuntimeException ignored) {
			}
		});
		return inscricao;
	}

	@Override
	public void marcarPronto(boolean pronto) throws FalhaRedeException {
		exigirConectada();
		escrever(QuadroRede.de(opcoes.gameId(), opcoes.versaoProtocolo(), TipoQuadro.PRONTO, salaId,
				idJogador, JsonObject.builder().put("pronto", pronto).build()));
	}

	@Override
	public void iniciar() throws FalhaRedeException {
		throw new FalhaRedeException(FalhaRedeException.NAO_ANFITRIAO,
				"Somente o anfitrião pode iniciar a partida");
	}

	@Override
	public void enviar(MensagemRede mensagem) throws FalhaRedeException {
		exigirConectada();
		validarMensagem(mensagem);
		escrever(new QuadroRede(opcoes.gameId(), opcoes.versaoProtocolo(), TipoQuadro.MENSAGEM, salaId,
				idJogador, mensagem.sequencia(), mensagem.tipo(), mensagem.payload()));
	}

	@Override
	public void enviarPara(String idJogadorDestino, MensagemRede mensagem) throws FalhaRedeException {
		throw new FalhaRedeException(FalhaRedeException.NAO_ANFITRIAO,
				"Somente o anfitrião pode enviar a um jogador específico");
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

	@Override
	public void desconectar() throws FalhaRedeException {
		if (fechada.get()) {
			throw new FalhaRedeException(FalhaRedeException.NAO_CONECTADO, "Sessão encerrada");
		}
		synchronized (lock) {
			fecharCanalAtual();
			estado = EstadoConexaoRede.DESCONECTADO;
		}
		dispararConexao(EstadoConexaoRede.DESCONECTADO,
				"Desconectado; identidade " + idJogador + " preservada para reconexão");
	}

	@Override
	public void reconectar() throws FalhaRedeException {
		if (fechada.get()) {
			throw new FalhaRedeException(FalhaRedeException.NAO_CONECTADO, "Sessão encerrada");
		}
		if (idJogador == null || tokenReconexao == null) {
			throw new FalhaRedeException(FalhaRedeException.NAO_CONECTADO,
					"Não há identidade salva para reconectar");
		}
		synchronized (lock) {
			fecharCanalAtual();
		}
		conectar(true);
		saiu.set(false);
	}

	private void conectar(boolean reconexao) throws FalhaRedeException {
		estado = reconexao ? EstadoConexaoRede.RECONECTANDO : EstadoConexaoRede.CONECTANDO;
		dispararConexao(estado, (reconexao ? "Reconectando como " : "Conectando como ")
				+ (idJogador == null ? opcoes.nome() : idJogador));
		TransporteConexao transporte = null;
		try {
			transporte = TransporteConexao.abrir(opcoes.host(), opcoes.porta(), config.timeoutConexaoMs());
			transporte.definirTimeoutLeitura(config.timeoutConexaoMs());
			CanalMensagens canalNovo = new CanalMensagens(transporte.entrada(), transporte.saida(),
					transporte::close);
			JsonObject.Builder payload = JsonObject.builder().put("nome", opcoes.nome());
			if (reconexao) {
				payload.put("tokenReconexao", tokenReconexao);
				payload.put("jogadorId", idJogador);
			} else if (!opcoes.senha().isBlank()) {
				payload.put("senha", opcoes.senha());
			}
			QuadroRede entrar = new QuadroRede(opcoes.gameId(), opcoes.versaoProtocolo(), TipoQuadro.ENTRAR,
					salaId, reconexao ? idJogador : "", 0, "", JsonTexto.paraTexto(payload.build()));
			canalNovo.enviar(entrar);
			QuadroRede resposta = lerAteResposta(canalNovo);
			if (resposta.tipo() == TipoQuadro.ERRO) {
				JsonObject erro = resposta.payloadJson();
				String codigo = erro.getString("codigo").orElse(FalhaRedeException.CONEXAO_RECUSADA);
				String mensagem = erro.getString("mensagem").orElse("Entrada recusada pelo servidor");
				canalNovo.close();
				throw new FalhaRedeException(codigo, mensagem);
			}
			if (resposta.tipo() != TipoQuadro.BEM_VINDO) {
				canalNovo.close();
				throw new FalhaRedeException(FalhaRedeException.CONEXAO_RECUSADA,
						"Resposta inesperada do servidor: " + resposta.tipo());
			}
			JsonObject bemVindo = resposta.payloadJson();
			String idRecebido = bemVindo.getString("jogadorId").map(String::trim)
					.filter(texto -> !texto.isEmpty())
					.orElseThrow(() -> new FalhaRedeException(FalhaRedeException.IDENTIDADE_INVALIDA,
							"Servidor não informou a identificação do jogador"));
			String tokenRecebido = bemVindo.getString("tokenReconexao")
					.filter(texto -> !texto.isEmpty())
					.orElseThrow(() -> new FalhaRedeException(FalhaRedeException.IDENTIDADE_INVALIDA,
							"Servidor não informou o token de reconexão"));
			if (reconexao && idJogador != null && !idJogador.equals(idRecebido)) {
				canalNovo.close();
				throw new FalhaRedeException(FalhaRedeException.IDENTIDADE_INVALIDA,
						"Servidor devolveu identidade diferente na reconexão");
			}
			EstadoSalaRede salaRecebida = bemVindo.getObject("sala").map(JsonRede::estadoDe).orElse(null);
			idJogador = idRecebido;
			tokenReconexao = tokenRecebido;
			if (salaRecebida != null) {
				sala = salaRecebida;
				salaId = salaRecebida.id();
			}
			transporte.definirTimeoutLeitura(0);
			Heartbeat heartbeat = new Heartbeat(config.intervaloHeartbeatMs(), config.timeoutInatividadeMs(),
					System::currentTimeMillis);
			CanalAtivo ativo = new CanalAtivo(canalNovo, heartbeat, transporte);
			synchronized (lock) {
				canal = ativo;
				estado = EstadoConexaoRede.CONECTADO;
			}
			ativo.heartbeat.iniciar(new Heartbeat.Monitor() {
				@Override
				public void enviarPing() {
					SessaoConvidadaRede.this.enviarPing(ativo);
				}

				@Override
				public void aoExpirar() {
					tratarQueda(ativo, "Tempo limite sem resposta (heartbeat)", FalhaRedeException.TEMPO_ESGOTADO);
				}
			});
			dispararConexao(EstadoConexaoRede.CONECTADO,
					(reconexao ? "Reconectado como " : "Conectado como ") + idJogador);
			Thread.ofVirtual().name("nexusmod-network-leitor-cliente-" + idJogador).start(() -> lerLoop(ativo));
			if (salaRecebida != null) {
				dispararAtualizacao(salaRecebida);
			}
		} catch (FalhaRedeException e) {
			fecharSilencioso(transporte);
			estado = EstadoConexaoRede.ERRO;
			dispararConexao(EstadoConexaoRede.ERRO, e.getMessage());
			throw e;
		} catch (IOException e) {
			fecharSilencioso(transporte);
			estado = EstadoConexaoRede.ERRO;
			String codigo = e instanceof SocketTimeoutException ? FalhaRedeException.TEMPO_ESGOTADO
					: FalhaRedeException.CONEXAO_RECUSADA;
			String mensagem = "Falha ao conectar a " + enderecoExibicao() + ": " + mensagemErro(e);
			dispararConexao(EstadoConexaoRede.ERRO, mensagem);
			throw new FalhaRedeException(codigo, mensagem, e);
		} catch (RuntimeException e) {
			fecharSilencioso(transporte);
			estado = EstadoConexaoRede.ERRO;
			String mensagem = "Falha ao conectar a " + enderecoExibicao() + ": " + mensagemErro(e);
			dispararConexao(EstadoConexaoRede.ERRO, mensagem);
			throw new FalhaRedeException(FalhaRedeException.CONEXAO_RECUSADA, mensagem, e);
		}
	}

	private QuadroRede lerAteResposta(CanalMensagens canalNovo) throws IOException {
		while (true) {
			QuadroRede quadro = canalNovo.receber();
			if (quadro.tipo() == TipoQuadro.PING) {
				canalNovo.enviar(new QuadroRede(opcoes.gameId(), opcoes.versaoProtocolo(), TipoQuadro.PONG,
						salaId, "", 0, "", quadro.payload()));
				continue;
			}
			if (quadro.tipo() == TipoQuadro.PONG) {
				continue;
			}
			return quadro;
		}
	}

	private void lerLoop(CanalAtivo ativo) {
		try {
			while (!fechada.get() && canal == ativo) {
				QuadroRede quadro = ativo.canal.receber();
				ativo.heartbeat.registrarAtividade();
				switch (quadro.tipo()) {
				case PING -> responderPong(ativo, quadro);
				case PONG -> {
				}
				case ESTADO_SALA -> {
					EstadoSalaRede estadoSala = JsonRede.estadoDe(quadro.payloadJson());
					sala = estadoSala;
					salaId = estadoSala.id();
					dispararAtualizacao(estadoSala);
				}
				case MENSAGEM -> {
					MensagemRede mensagem = new MensagemRede(opcoes.gameId(), opcoes.versaoProtocolo(),
							quadro.mensagemTipo(), quadro.payload(), quadro.sequencia());
					MensagemRecebida recebida = new MensagemRecebida(quadro.jogador(), mensagem);
					disparar(ouvinte -> ouvinte.aoReceberMensagem(recebida));
				}
				case ERRO -> {
					JsonObject erroJson = quadro.payloadJson();
					ErroRede erro = new ErroRede(erroJson.getString("codigo").orElse("ERRO"),
							erroJson.getString("mensagem").orElse(""));
					disparar(ouvinte -> ouvinte.aoFalhar(erro));
				}
				case SAIR -> tratarQueda(ativo, "Anfitrião encerrou a sala", FalhaRedeException.CONEXAO_RECUSADA);
				default -> {
				}
				}
			}
		} catch (EOFException e) {
			tratarQueda(ativo, "Servidor encerrou a conexão", FalhaRedeException.CONEXAO_RECUSADA);
		} catch (ProtocoloException e) {
			tratarQueda(ativo, "Quadro inválido do servidor: " + e.getMessage(),
					FalhaRedeException.PAYLOAD_INVALIDO);
		} catch (IOException e) {
			tratarQueda(ativo, "Conexão perdida: " + e.getMessage(), FalhaRedeException.CONEXAO_RECUSADA);
		}
	}

	private void tratarQueda(CanalAtivo ativo, String motivo, String codigo) {
		synchronized (lock) {
			if (canal != ativo) {
				return;
			}
			canal = null;
			ativo.fechar();
			estado = EstadoConexaoRede.DESCONECTADO;
		}
		dispararConexao(EstadoConexaoRede.DESCONECTADO, motivo);
		ErroRede erro = new ErroRede(codigo, motivo);
		disparar(ouvinte -> ouvinte.aoFalhar(erro));
	}

	private void enviarPing(CanalAtivo ativo) {
		if (!ativo.ativa() || canal != ativo) {
			return;
		}
		try {
			ativo.canal.enviar(new QuadroRede(opcoes.gameId(), opcoes.versaoProtocolo(), TipoQuadro.PING, salaId,
					idJogador == null ? "" : idJogador, 0, "",
					JsonTexto.paraTexto(JsonObject.builder()
							.put("enviadoEm", java.math.BigDecimal.valueOf(System.currentTimeMillis()))
							.build())));
		} catch (IOException e) {
			tratarQueda(ativo, "Falha ao enviar ping: " + e.getMessage(), FalhaRedeException.CONEXAO_RECUSADA);
		}
	}

	private void responderPong(CanalAtivo ativo, QuadroRede quadro) {
		try {
			ativo.canal.enviar(new QuadroRede(opcoes.gameId(), opcoes.versaoProtocolo(), TipoQuadro.PONG, salaId,
					idJogador == null ? "" : idJogador, 0, "", quadro.payload()));
		} catch (IOException e) {
			tratarQueda(ativo, "Falha ao responder ping: " + e.getMessage(),
					FalhaRedeException.CONEXAO_RECUSADA);
		}
	}

	private void escrever(QuadroRede quadro) throws FalhaRedeException {
		CanalAtivo ativo = canal;
		if (ativo == null) {
			throw new FalhaRedeException(FalhaRedeException.NAO_CONECTADO, "Cliente não está conectado");
		}
		try {
			ativo.canal.enviar(quadro);
		} catch (IOException e) {
			tratarQueda(ativo, "Falha ao enviar mensagem: " + e.getMessage(),
					FalhaRedeException.CONEXAO_RECUSADA);
			throw new FalhaRedeException(FalhaRedeException.CONEXAO_RECUSADA,
					"Falha ao enviar mensagem: " + e.getMessage(), e);
		}
	}

	@Override
	public void sair() throws FalhaRedeException {
		if (fechada.get() || !saiu.compareAndSet(false, true)) {
			return;
		}
		CanalAtivo ativo;
		synchronized (lock) {
			ativo = canal;
			canal = null;
		}
		if (ativo != null) {
			try {
				ativo.canal.enviar(new QuadroRede(opcoes.gameId(), opcoes.versaoProtocolo(), TipoQuadro.SAIR,
						salaId, idJogador == null ? "" : idJogador, 0, "", "{}"));
			} catch (IOException e) {
				LOG.debug("Falha ao enviar SAIR: {}", e.getMessage());
			}
			ativo.fechar();
		}
		estado = EstadoConexaoRede.DESCONECTADO;
		dispararConexao(EstadoConexaoRede.DESCONECTADO, "Conexão encerrada");
	}

	@Override
	public void fechar() {
		if (fechada.get()) {
			return;
		}
		if (!saiu.get()) {
			try {
				sair();
			} catch (FalhaRedeException ignored) {
			}
		}
		if (!fechada.compareAndSet(false, true)) {
			return;
		}
		synchronized (lock) {
			CanalAtivo ativo = canal;
			canal = null;
			if (ativo != null) {
				ativo.fechar();
			}
		}
		estado = EstadoConexaoRede.DESCONECTADO;
		for (Inscricao inscricao : ouvintes) {
			inscricao.cancelar();
		}
	}

	@Override
	public CompletableFuture<EnderecoPublico> publicar(String token) {
		return CompletableFuture.failedFuture(new FalhaRedeException(FalhaRedeException.NAO_ANFITRIAO,
				"Apenas o anfitrião com sala ativa pode publicar"));
	}

	@Override
	public EstadoPublicacao estadoPublicacao() {
		return EstadoPublicacao.PARADO;
	}

	private void exigirConectada() throws FalhaRedeException {
		if (!conectada()) {
			throw new FalhaRedeException(FalhaRedeException.NAO_CONECTADO, "Sessão não está conectada");
		}
	}

	private void fecharCanalAtual() {
		CanalAtivo anterior;
		synchronized (lock) {
			anterior = canal;
			canal = null;
		}
		if (anterior != null) {
			anterior.fechar();
		}
	}

	private void dispararAtualizacao(EstadoSalaRede estadoSala) {
		disparar(ouvinte -> ouvinte.aoAtualizarSala(estadoSala));
	}

	private void dispararConexao(EstadoConexaoRede novoEstado, String detalhe) {
		disparar(ouvinte -> ouvinte.aoMudarConexao(novoEstado, detalhe));
	}

	private void disparar(java.util.function.Consumer<OuvinteRede> acao) {
		List<Inscricao> ativos;
		synchronized (ouvintesLock) {
			if (ouvintes.isEmpty()) {
				pendentes.add(acao);
				return;
			}
			ativos = new ArrayList<>(ouvintes);
		}
		executor.execute(() -> {
			for (Inscricao inscricao : ativos) {
				if (!inscricao.ativa()) {
					continue;
				}
				try {
					acao.accept(inscricao.ouvinte);
				} catch (RuntimeException ignored) {
				}
			}
		});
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
		return TransporteConexao.ehUrlWebSocket(opcoes.host()) ? opcoes.host()
				: opcoes.host() + ":" + opcoes.porta();
	}

	private static String mensagemErro(Exception e) {
		String mensagem = e.getMessage();
		return mensagem == null || mensagem.isBlank() ? e.getClass().getSimpleName() : mensagem;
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
