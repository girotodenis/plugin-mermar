package com.dsg.nexusmod.mermar;

import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.Aleatoriedade;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.ConfiguracaoRede;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.SessaoRede;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.osgi.PluginSession;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Estado do jogo mantido enquanto o plugin está ativo. Carrega o catálogo e a
 * sessão de rede local; nenhum estado de rede é guardado em campo estático.
 */
final class MermarEstadoJogo {

	static final String CHAVE_SESSAO = "mermar.estado";

	private final long iniciadoEmEpochMs = System.currentTimeMillis();
	private final Catalogo catalogo;
	private final ConfiguracaoRede configuracaoRede;
	private final SessaoRede sessaoRede;
	private final BarramentoRede.Ouvinte ouvinteCache;
	private final Notificador notificador = new Notificador();
	private volatile PluginServices services;
	private volatile boolean partidaAtiva;
	private volatile JsonObject ultimoEstadoSala;
	private volatile JsonObject ultimoEstadoPartida;
	private volatile BarramentoRede.EstadoConexao ultimoEstadoConexao;
	private volatile String ultimoDetalheConexao = "";
	private volatile boolean telaJogoVisivel;
	private volatile boolean painelAcoesVisivel;
	private volatile AcoesPanel acoesPanelAtivo;
	private volatile Consumer<String> abridorResolucaoRumor;
	private volatile Consumer<String> abridorResolucaoGloria;
	private volatile Runnable abridorResolucaoMissao;
	private volatile Runnable abridorObterRumor;
	private volatile Runnable abridorEnterrarOuro;
	private volatile Runnable abridorMenuAcoes;
	private volatile Consumer<String> abridorMenuZona;

	MermarEstadoJogo(Catalogo catalogo) {
		this(catalogo, ConfiguracaoRede.carregar());
	}

	MermarEstadoJogo(Catalogo catalogo, ConfiguracaoRede configuracaoRede) {
		this(catalogo, configuracaoRede, new BarramentoRede(new ExecutorEdtSwing()));
	}

	MermarEstadoJogo(Catalogo catalogo, ConfiguracaoRede configuracaoRede, BarramentoRede barramento) {
		this.catalogo = Objects.requireNonNull(catalogo, "catálogo é obrigatório");
		this.configuracaoRede = Objects.requireNonNull(configuracaoRede, "configuração de rede é obrigatória");
		BarramentoRede barramentoEfetivo = Objects.requireNonNull(barramento, "barramento é obrigatório");
		this.sessaoRede = new SessaoRede(configuracaoRede, barramentoEfetivo, catalogo,
				Aleatoriedade.deProducao());
		this.ultimoEstadoConexao = barramentoEfetivo.estadoConexao();
		this.ouvinteCache = new BarramentoRede.Ouvinte() {
			@Override
			public void aoReceber(Envelope envelope) {
				if (envelope.tipo() == TipoMensagem.ESTADO_SALA) {
					ultimoEstadoSala = envelope.payload();
				} else if (envelope.tipo() == TipoMensagem.ESTADO_PARTIDA) {
					ultimoEstadoPartida = envelope.payload();
					partidaAtiva = true;
				}
			}

			@Override
			public void aoMudarEstado(BarramentoRede.EstadoConexao estado, String detalhe) {
				ultimoEstadoConexao = estado == null ? BarramentoRede.EstadoConexao.DESCONECTADO : estado;
				ultimoDetalheConexao = detalhe == null ? "" : detalhe;
			}
		};
		barramentoEfetivo.adicionarOuvinte(ouvinteCache);
	}

	static MermarEstadoJogo obter(PluginServices services) {
		Objects.requireNonNull(services, "serviços do plugin são obrigatórios");
		PluginSession session = services.scope().session();
		synchronized (session) {
			MermarEstadoJogo estado = session.get(CHAVE_SESSAO, MermarEstadoJogo.class).orElseGet(() -> {
				MermarEstadoJogo novo = new MermarEstadoJogo(CatalogoXml.carregar());
				session.put(CHAVE_SESSAO, novo);
				return novo;
			});
			estado.services = services;
			return estado;
		}
	}

	/**
	 * Publica o estado do plugin na sessão sem substituir um estado já criado
	 * pelos providers durante o carregamento das extensões. Se já houver estado
	 * na sessão, ele é mantido (evitando divergência de sessões/barramentos) e o
	 * candidato é encerrado.
	 */
	static MermarEstadoJogo publicarNaSessao(PluginServices services, MermarEstadoJogo candidato) {
		Objects.requireNonNull(services, "serviços do plugin são obrigatórios");
		PluginSession session = services.scope().session();
		synchronized (session) {
			if (session.isClosed()) {
				return candidato;
			}
			MermarEstadoJogo existente = session.get(CHAVE_SESSAO, MermarEstadoJogo.class).orElse(null);
			if (existente != null) {
				if (candidato != null && existente != candidato) {
					candidato.encerrar();
				}
				existente.services = services;
				return existente;
			}
			if (candidato != null) {
				candidato.services = services;
				session.put(CHAVE_SESSAO, candidato);
				return candidato;
			}
			MermarEstadoJogo novo = new MermarEstadoJogo(CatalogoXml.carregar());
			novo.services = services;
			session.put(CHAVE_SESSAO, novo);
			return novo;
		}
	}

	long iniciadoEmEpochMs() {
		return iniciadoEmEpochMs;
	}

	Catalogo catalogo() {
		return catalogo;
	}

	ConfiguracaoRede configuracaoRede() {
		return configuracaoRede;
	}

	SessaoRede rede() {
		return sessaoRede;
	}

	/** Modo de capitães lido da configuração global do anfitrião no momento da chamada. */
	ModoCapitaes modoCapitaes() {
		PluginServices atuais = services;
		if (atuais == null) {
			return ModoCapitaes.LOTE_ESCOLHA;
		}
		try {
			com.dsg.nexusmod.ui.SettingsService settings = atuais.settings();
			if (settings == null) {
				return ModoCapitaes.LOTE_ESCOLHA;
			}
			return ModoCapitaes.deConfiguracao(settings.get(MermarSettingsContributor.ID,
					MermarSettingsContributor.CHAVE_MODO_CAPITAES, "true"));
		} catch (RuntimeException e) {
			return ModoCapitaes.LOTE_ESCOLHA;
		}
	}

	int quantidadeJogadoresTeste() {
		PluginServices atuais = services;
		if (atuais == null) {
			return 0;
		}
		com.dsg.nexusmod.ui.SettingsService settings = atuais.settings();
		if (settings == null) {
			return 0;
		}
		String valor = settings.get(MermarSettingsContributor.ID,
				MermarSettingsContributor.CHAVE_QUANTIDADE_JOGADORES_TESTE, "0");
		if (valor == null) {
			throw new IllegalArgumentException("Quantidade de jogadores de teste deve ser um número entre 0 e 4");
		}
		int quantidade;
		try {
			quantidade = Integer.parseInt(valor.trim());
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Quantidade de jogadores de teste deve ser um número entre 0 e 4", e);
		}
		if (quantidade < 0 || quantidade > 4) {
			throw new IllegalArgumentException("Quantidade de jogadores de teste deve estar entre 0 e 4");
		}
		return quantidade;
	}

	boolean cardDrafting() {
		PluginServices atuais = services;
		if (atuais == null) {
			return false;
		}
		try {
			com.dsg.nexusmod.ui.SettingsService settings = atuais.settings();
			return settings != null && Boolean.parseBoolean(settings.get(MermarSettingsContributor.ID,
					MermarSettingsContributor.CHAVE_CARD_DRAFTING, "false"));
		} catch (RuntimeException e) {
			return false;
		}
	}

	boolean draftCapitaesAtivo() {
		return modoCapitaes() == ModoCapitaes.LOTE_ESCOLHA && cardDrafting();
	}

	boolean conteudoCompleto() {
		return !catalogo.contemPlaceholders();
	}

	boolean partidaAtiva() {
		return partidaAtiva;
	}

	void definirPartidaAtiva(boolean ativa) {
		this.partidaAtiva = ativa;
	}

	JsonObject ultimoEstadoSala() {
		return ultimoEstadoSala;
	}

	JsonObject ultimoEstadoPartida() {
		return ultimoEstadoPartida;
	}

	BarramentoRede.EstadoConexao ultimoEstadoConexao() {
		return ultimoEstadoConexao;
	}

	Notificador notificador() {
		return notificador;
	}

	String ultimoDetalheConexao() {
		return ultimoDetalheConexao;
	}

	void limparCache() {
		ultimoEstadoSala = null;
		ultimoEstadoPartida = null;
		ultimoEstadoConexao = BarramentoRede.EstadoConexao.DESCONECTADO;
		ultimoDetalheConexao = "";
		partidaAtiva = false;
	}

	boolean telaJogoVisivel() {
		return telaJogoVisivel;
	}

	void definirTelaJogoVisivel(boolean visivel) {
		this.telaJogoVisivel = visivel;
	}

	boolean painelAcoesVisivel() {
		return painelAcoesVisivel;
	}

	void definirPainelAcoesVisivel(boolean visivel) {
		this.painelAcoesVisivel = visivel;
	}

	void registrarAcoesPanel(AcoesPanel painel) {
		this.acoesPanelAtivo = painel;
	}

	void removerAcoesPanel(AcoesPanel painel) {
		if (this.acoesPanelAtivo == painel) {
			this.acoesPanelAtivo = null;
		}
	}

	AcoesPanel acoesPanel() {
		return acoesPanelAtivo;
	}

	/** Registra quem abre a tela de resolução de rumor (a tela de jogo). */
	void definirAbridorResolucaoRumor(Consumer<String> abridor) {
		this.abridorResolucaoRumor = abridor;
	}

	/** Solicita a abertura da tela de resolução de rumor para a ação informada. */
	void solicitarResolucaoRumor(String acaoRumor) {
		Consumer<String> abridor = abridorResolucaoRumor;
		if (abridor != null) {
			abridor.accept(acaoRumor == null ? "" : acaoRumor.trim().toUpperCase(Locale.ROOT));
		}
	}

	void definirAbridorResolucaoGloria(Consumer<String> abridor) {
		this.abridorResolucaoGloria = abridor;
	}

	void solicitarResolucaoGloria(String cartaId) {
		Consumer<String> abridor = abridorResolucaoGloria;
		if (abridor != null) {
			abridor.accept(cartaId);
		}
	}

	void definirAbridorResolucaoMissao(Runnable abridor) {
		abridorResolucaoMissao = abridor;
	}

	void solicitarResolucaoMissao() {
		Runnable abridor = abridorResolucaoMissao;
		if (abridor != null) {
			abridor.run();
		}
	}

	/** Registra quem abre o menu flutuante de ações (a tela de jogo). */
	void definirAbridorMenuAcoes(Runnable abridor) {
		this.abridorMenuAcoes = abridor;
	}

	/** Solicita a abertura do menu flutuante de ações pelo atalho do painel lateral. */
	void solicitarAbrirMenuAcoes() {
		Runnable abridor = abridorMenuAcoes;
		if (abridor != null) {
			abridor.run();
		}
	}

	/** Registra quem abre o menu flutuante de uma zona (a tela de jogo). */
	void definirAbridorMenuZona(Consumer<String> abridor) {
		this.abridorMenuZona = abridor;
	}

	/** Solicita a abertura do menu flutuante da zona pelo card de zona atual. */
	void solicitarAbrirMenuZona(String zonaId) {
		Consumer<String> abridor = abridorMenuZona;
		if (abridor != null) {
			abridor.accept(zonaId == null ? "" : zonaId.trim());
		}
	}

	/** Registra quem abre a tela de obter rumor (a tela de jogo). */
	void definirAbridorObterRumor(Runnable abridor) {
		this.abridorObterRumor = abridor;
	}

	/** Solicita a abertura da tela de obter rumor. */
	void solicitarObterRumor() {
		Runnable abridor = abridorObterRumor;
		if (abridor != null) {
			abridor.run();
		}
	}

	/** Registra quem abre a tela de enterrar ouro (a tela de jogo). */
	void definirAbridorEnterrarOuro(Runnable abridor) {
		this.abridorEnterrarOuro = abridor;
	}

	/** Solicita a abertura da tela de enterrar ouro. */
	void solicitarEnterrarOuro() {
		Runnable abridor = abridorEnterrarOuro;
		if (abridor != null) {
			abridor.run();
		}
	}

	void encerrar() {
		acoesPanelAtivo = null;
		abridorResolucaoRumor = null;
		abridorObterRumor = null;
		abridorEnterrarOuro = null;
		abridorMenuAcoes = null;
		abridorMenuZona = null;
		sessaoRede.barramento().removerOuvinte(ouvinteCache);
		limparCache();
		definirTelaJogoVisivel(false);
		definirPainelAcoesVisivel(false);
		sessaoRede.close();
	}
}
