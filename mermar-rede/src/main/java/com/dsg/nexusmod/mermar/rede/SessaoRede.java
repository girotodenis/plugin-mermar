package com.dsg.nexusmod.mermar.rede;

import java.io.IOException;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.Aleatoriedade;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Coordena a sessão de rede do plugin: cria o servidor anfitrião (com cliente
 * local via loopback), conecta como convidado, reconecta e encerra tudo no
 * escopo do plugin. Não usa estado estático.
 */
public final class SessaoRede implements AutoCloseable {

	private final ConfiguracaoRede configuracao;
	private final BarramentoRede barramento;
	private final Catalogo catalogo;
	private final Aleatoriedade aleatoriedade;
	private final ConfiguracaoPublicacao configuracaoPublicacao;
	private final TunelPublico tunelPublico;
	private final Object lock = new Object();

	private volatile ServidorPartida servidor;
	private volatile ClientePartida cliente;
	private volatile boolean anfitriao;

	public SessaoRede(ConfiguracaoRede configuracao, Executor executor) {
		this(configuracao, new BarramentoRede(executor));
	}

	public SessaoRede(ConfiguracaoRede configuracao, BarramentoRede barramento) {
		this(configuracao, barramento, CatalogoXml.carregar(), Aleatoriedade.deProducao());
	}

	public SessaoRede(ConfiguracaoRede configuracao, BarramentoRede barramento, Catalogo catalogo,
			Aleatoriedade aleatoriedade) {
		this(configuracao, barramento, catalogo, aleatoriedade, ConfiguracaoPublicacao.carregar(),
				new TunelPublico());
	}

	public SessaoRede(ConfiguracaoRede configuracao, BarramentoRede barramento, Catalogo catalogo,
			Aleatoriedade aleatoriedade, ConfiguracaoPublicacao configuracaoPublicacao, TunelPublico tunelPublico) {
		this.configuracao = Objects.requireNonNull(configuracao, "configuração é obrigatória");
		this.barramento = Objects.requireNonNull(barramento, "barramento é obrigatório");
		this.catalogo = Objects.requireNonNull(catalogo, "catálogo é obrigatório");
		this.aleatoriedade = Objects.requireNonNull(aleatoriedade, "aleatoriedade é obrigatória");
		this.configuracaoPublicacao = Objects.requireNonNull(configuracaoPublicacao,
				"configuração de publicação é obrigatória");
		this.tunelPublico = Objects.requireNonNull(tunelPublico, "túnel público é obrigatório");
	}

	public ConfiguracaoRede configuracao() {
		return configuracao;
	}

	public BarramentoRede barramento() {
		return barramento;
	}

	public SalaHospedada hospedar(String nomeSala, String nomeAnfitriao) throws IOException {
		return hospedar(nomeSala, nomeAnfitriao, configuracao.portaPadrao());
	}

	public SalaHospedada hospedar(String nomeSala, String nomeAnfitriao, int porta) throws IOException {
		return hospedar(nomeSala, nomeAnfitriao, porta, false);
	}

	public SalaHospedada hospedar(String nomeSala, String nomeAnfitriao, int porta, boolean jogadorPassivo)
			throws IOException {
		return hospedar(nomeSala, nomeAnfitriao, porta, jogadorPassivo, ModoCapitaes.SORTEIO_DIRETO);
	}

	public SalaHospedada hospedar(String nomeSala, String nomeAnfitriao, int porta, boolean jogadorPassivo,
			ModoCapitaes modoCapitaes) throws IOException {
		return hospedar(nomeSala, nomeAnfitriao, porta, jogadorPassivo, modoCapitaes, false);
	}

	public SalaHospedada hospedar(String nomeSala, String nomeAnfitriao, int porta, boolean jogadorPassivo,
			ModoCapitaes modoCapitaes, boolean cardDrafting) throws IOException {
		return hospedar(nomeSala, nomeAnfitriao, porta, jogadorPassivo ? 1 : 0, modoCapitaes, cardDrafting);
	}

	public SalaHospedada hospedar(String nomeSala, String nomeAnfitriao, int porta, String senha)
			throws IOException {
		return hospedar(nomeSala, nomeAnfitriao, porta, 0, ModoCapitaes.SORTEIO_DIRETO, false, senha);
	}

	public SalaHospedada hospedar(String nomeSala, String nomeAnfitriao, int porta, boolean jogadorPassivo,
			ModoCapitaes modoCapitaes, boolean cardDrafting, String senha) throws IOException {
		return hospedar(nomeSala, nomeAnfitriao, porta, jogadorPassivo ? 1 : 0, modoCapitaes, cardDrafting, senha);
	}

	public SalaHospedada hospedar(String nomeSala, String nomeAnfitriao, int porta, int jogadoresTeste,
			ModoCapitaes modoCapitaes, boolean cardDrafting) throws IOException {
		return hospedar(nomeSala, nomeAnfitriao, porta, jogadoresTeste, modoCapitaes, cardDrafting, null);
	}

	public SalaHospedada hospedar(String nomeSala, String nomeAnfitriao, int porta, int jogadoresTeste,
			ModoCapitaes modoCapitaes, boolean cardDrafting, String senha) throws IOException {
		if (nomeSala == null || nomeSala.isBlank()) {
			throw new FalhaConexaoException("Nome da sala é obrigatório");
		}
		if (nomeAnfitriao == null || nomeAnfitriao.isBlank()) {
			throw new FalhaConexaoException("Nome do anfitrião é obrigatório");
		}
		if (porta < 1 || porta > 65535) {
			throw new FalhaConexaoException("Porta inválida: " + porta);
		}
		if (jogadoresTeste < 0 || jogadoresTeste > 4
				|| jogadoresTeste + 1 > configuracao.limiteMaximoJogadores()) {
			throw new FalhaConexaoException("Quantidade de jogadores de teste inválida para o limite da sala (0 a 4)");
		}
		synchronized (lock) {
			fecharSessaoAtual();
			String partidaId = "M-" + UUID.randomUUID().toString().substring(0, 8);
			ServidorPartida novo = new ServidorPartida(partidaId, nomeSala.trim(), nomeAnfitriao.trim(), porta,
					configuracao, barramento, catalogo, aleatoriedade, jogadoresTeste,
					modoCapitaes == null ? ModoCapitaes.SORTEIO_DIRETO : modoCapitaes,
					cardDrafting, senha);
			ClientePartida novoCliente = null;
			try {
				novo.iniciar();
				novoCliente = new ClientePartida("127.0.0.1", novo.portaLocal(), configuracao, barramento);
				novoCliente.conectar(nomeAnfitriao.trim(), novo.anfitriaoId(), novo.anfitriaoToken());
				servidor = novo;
				cliente = novoCliente;
				anfitriao = true;
				return new SalaHospedada(partidaId, nomeSala.trim(), novo.enderecosLocais(), novo.portaLocal(),
						configuracao.limiteMinimoJogadores(), configuracao.limiteMaximoJogadores(),
						configuracao.intervaloConfirmado());
			} catch (IOException | RuntimeException e) {
				if (novoCliente != null) {
					novoCliente.fechar();
				}
				novo.close();
				throw e;
			}
		}
	}

	public void entrar(String host, int porta, String nome) throws IOException {
		entrar(host, porta, nome, null);
	}

	public void entrar(String host, int porta, String nome, String senha) throws IOException {
		if (host == null || host.isBlank()) {
			throw new FalhaConexaoException("Endereço do anfitrião é obrigatório");
		}
		if (nome == null || nome.isBlank()) {
			throw new FalhaConexaoException("Nome do jogador é obrigatório");
		}
		synchronized (lock) {
			fecharSessaoAtual();
			ClientePartida novo = new ClientePartida(host.trim(), porta, configuracao, barramento);
			try {
				novo.conectar(nome.trim(), senha);
			} catch (IOException | RuntimeException e) {
				novo.fechar();
				throw e;
			}
			cliente = novo;
			servidor = null;
			anfitriao = false;
		}
	}

	public void reconectar() throws IOException {
		ClientePartida atual = cliente;
		if (atual == null) {
			throw new FalhaConexaoException("Não há sessão para reconectar");
		}
		atual.reconectar();
	}

	public void marcarPronto(boolean pronto) throws IOException {
		requireCliente().marcarPronto(pronto);
	}

	public void iniciarPartida() throws IOException {
		requireCliente().iniciarPartida();
	}

	public Envelope enviarComando(JsonObject comando) throws IOException {
		return requireCliente().enviarComando(comando);
	}

	public Envelope escolherNavio(TipoNavio navio) throws IOException {
		return requireCliente().escolherNavio(navio);
	}

	public Envelope mover(String zona, String porto) throws IOException {
		return requireCliente().mover(zona, porto);
	}

	public Envelope rastrear(String alvo) throws IOException {
		return requireCliente().rastrear(alvo);
	}

	public Envelope rastrearInvestigandoRumor() throws IOException {
		return requireCliente().rastrearInvestigandoRumor();
	}

	public Envelope usarCartaGloria(String cartaId) throws IOException {
		return requireCliente().usarCartaGloria(cartaId);
	}

	public Envelope acaoPorto() throws IOException {
		return requireCliente().acaoPorto();
	}

	public Envelope acaoPorto(JsonObject parametros) throws IOException {
		return requireCliente().acaoPorto(parametros);
	}

	public Envelope passar() throws IOException {
		return requireCliente().passar();
	}

	public Envelope resolverDecisao(String decisaoId, String opcao) throws IOException {
		return requireCliente().resolverDecisao(decisaoId, opcao);
	}

	public Envelope aplicarSaque(String modo) throws IOException {
		return requireCliente().aplicarSaque(modo);
	}

	public Envelope declararVitoria() throws IOException {
		return requireCliente().declararVitoria();
	}

	public void reenviar(Envelope envelope) throws IOException {
		requireCliente().reenviar(envelope);
	}

	public CompletableFuture<EnderecoPublico> publicarSala() throws FalhaConexaoException {
		return publicarSala(null);
	}

	public CompletableFuture<EnderecoPublico> publicarSala(String tokenZrok) throws FalhaConexaoException {
		synchronized (lock) {
			ServidorPartida servidorAtual = servidor;
			if (!anfitriao || servidorAtual == null || cliente == null) {
				throw new FalhaConexaoException("Apenas o anfitrião com sala ativa pode publicar para internet");
			}
			if (!configuracaoPublicacao.habilitada()) {
				throw new FalhaConexaoException("Publicação para internet está desabilitada na configuração");
			}
			ConfiguracaoPublicacao configuracaoEfetiva = tokenZrok == null || tokenZrok.isBlank()
					? configuracaoPublicacao
					: configuracaoPublicacao.comToken(tokenZrok);
			return tunelPublico.publicar(servidorAtual.portaLocal(), configuracaoEfetiva);
		}
	}

	public void pararPublicacao() {
		tunelPublico.parar();
	}

	public EnderecoPublico enderecoPublico() {
		return tunelPublico.endereco();
	}

	public TunelPublico.Estado estadoPublicacao() {
		return tunelPublico.estado();
	}

	public ConfiguracaoPublicacao configuracaoPublicacao() {
		return configuracaoPublicacao;
	}

	public void sair() throws IOException {
		synchronized (lock) {
			pararPublicacao();
			ClientePartida clienteAtual = cliente;
			ServidorPartida servidorAtual = servidor;
			cliente = null;
			servidor = null;
			anfitriao = false;
			IOException falha = null;
			if (clienteAtual != null) {
				try {
					clienteAtual.sair();
				} catch (IOException e) {
					falha = e;
					clienteAtual.fechar();
				}
			}
			if (servidorAtual != null) {
				servidorAtual.close();
			}
			if (falha != null) {
				throw falha;
			}
		}
	}

	private ClientePartida requireCliente() throws FalhaConexaoException {
		ClientePartida atual = cliente;
		if (atual == null) {
			throw new FalhaConexaoException("Não há conexão ativa com uma sala");
		}
		return atual;
	}

	private void fecharSessaoAtual() {
		pararPublicacao();
		ClientePartida clienteAtual = cliente;
		ServidorPartida servidorAtual = servidor;
		cliente = null;
		servidor = null;
		anfitriao = false;
		if (clienteAtual != null) {
			clienteAtual.fechar();
		}
		if (servidorAtual != null) {
			servidorAtual.close();
		}
	}

	public ServidorPartida servidor() {
		return servidor;
	}

	public ClientePartida cliente() {
		return cliente;
	}

	public boolean anfitriao() {
		return anfitriao;
	}

	public boolean ativa() {
		ClientePartida atual = cliente;
		return atual != null && atual.conectado();
	}

	@Override
	public void close() {
		synchronized (lock) {
			fecharSessaoAtual();
		}
	}
}
