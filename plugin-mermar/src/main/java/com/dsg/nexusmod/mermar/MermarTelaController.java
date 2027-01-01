package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.controller.UiHost;
import com.dsg.nexusmod.mermar.apresentacao.DecisaoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.TextoApresentacao;
import com.dsg.nexusmod.mermar.aplicacao.fluxo.AcaoFluxo;
import com.dsg.nexusmod.mermar.aplicacao.fluxo.CoordenadorFluxoJogo;
import com.dsg.nexusmod.mermar.aplicacao.fluxo.ContextoTelasFluxo;
import com.dsg.nexusmod.mermar.aplicacao.fluxo.EfeitoFluxo;
import com.dsg.nexusmod.mermar.aplicacao.fluxo.EstadoFluxoJogo;
import com.dsg.nexusmod.mermar.aplicacao.fluxo.EtapaFluxo;
import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.ModeloResultado;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.controlador.OuvinteTelaPartida;
import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.Assinatura;
import com.dsg.nexusmod.mermar.aplicacao.porta.ErroJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.EstadoConexao;
import com.dsg.nexusmod.mermar.aplicacao.fluxo.VisaoFluxo;
import com.dsg.nexusmod.mermar.aplicacao.rota.CoordenadorRotaMovimento;
import com.dsg.nexusmod.mermar.aplicacao.rota.EstadoRota;
import com.dsg.nexusmod.mermar.aplicacao.rota.EventoRota;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.aplicacao.previsao.PrevisaoMissao;
import com.dsg.nexusmod.mermar.aplicacao.previsao.PrevisaoRumor;
import com.dsg.nexusmod.ui.lifecycle.OnChange;
import com.dsg.nexusmod.ui.lifecycle.OnDispose;
import com.dsg.nexusmod.ui.lifecycle.OnHide;
import com.dsg.nexusmod.ui.lifecycle.OnInit;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

public class MermarTelaController implements ControllerContent<JPanel> {

	private static final Logger log = LoggerFactory.getLogger(MermarTelaController.class);
	private static final String STATUS_PADRAO = "Mermar — tabuleiro e catálogos consolidados";
	private static final String STATUS_SEM_PARTIDA = "Sem partida iniciada — abra 'Sala em rede' no menu Mermar para criar ou entrar em uma sala.";
	private static final int LARGURA_PAINEL_ACOES = 600;

	private final JPanel panel = new JPanel(new BorderLayout());
	private final JPanel telaCompleta = new JPanel(new BorderLayout());
	private SuperficieTabuleiro superficie;
	private JComponent componenteTabuleiro;
	private TabuleiroPanel tabuleiro;
	private final MermarAcoesController acoesController;
	private final JSplitPane painelJogo;
	private final JLabel statusLabel = new JLabel(STATUS_SEM_PARTIDA);
	private final MermarEstadoJogo estado;
	private final FabricaTabuleiroJogo.Dependencias dependenciasTabuleiro;
	private final ExecutorService executorCarregamento;
	private volatile boolean descartado;
	private TelaComercioPorto telaComercio;
	private TelaAtaqueMercante telaAtaque;
	private TelaCombate telaCombate;
	private TelaRelatorioMissao telaRelatorio;
	private TelaRecrutamentoTripulacao telaRecrutamento;
	private TelaResolucaoRumor telaResolucaoRumor;
	private TelaResolucaoGloria telaResolucaoGloria;
	private TelaResolucaoMissao telaResolucaoMissao;
	private TelaResumoInicioTurno telaResumoInicioTurno;
	private TelaFeedbackEvento telaFeedbackEvento;
	private TelaSelecaoCapitaes telaSelecaoCapitaes;
	private TelaDraft telaDraft;
	private TelaSelecaoEvento telaSelecaoEvento;
	private TelaFimDeJogo telaFimDeJogo;
	private TelaRolagemDados telaRolagemDados;
	private Component telaAnteriorRolagemDados;
	private long ultimaSequenciaRolagemDados;
	private String ultimoTesteRolagemDados = "";
	private transient Assinatura assinaturaPartida;
	private final CoordenadorFluxoJogo fluxoJogo = new CoordenadorFluxoJogo();
	private String decisaoReativaApresentada = "";
	private final CoordenadorRotaMovimento rotaMovimento = new CoordenadorRotaMovimento(
			new AgendadorEdtSwing(), CoordenadorRotaMovimento.TIMEOUT_PADRAO_MS,
			this::tratarEventosRota);

	public MermarTelaController() {
		this(new MermarEstadoJogo(CatalogoXml.carregar()));
	}

	MermarTelaController(MermarEstadoJogo estado) {
		this(estado, FabricaTabuleiroJogo.dependenciasPadrao());
	}

	MermarTelaController(MermarEstadoJogo estado, FabricaTabuleiroJogo.Dependencias dependencias) {
		this(estado, dependencias, FabricaTabuleiroJogo.criarExecutorCarregamento());
	}

	MermarTelaController(MermarEstadoJogo estado, FabricaTabuleiroJogo.Dependencias dependencias,
			ExecutorService executorCarregamento) {
		this.estado = estado;
		this.dependenciasTabuleiro = dependencias == null ? FabricaTabuleiroJogo.dependenciasPadrao()
				: dependencias;
		this.executorCarregamento = Objects.requireNonNull(executorCarregamento,
				"executor de carregamento é obrigatório");
		boolean carregarIsometrico = estado.tabuleiroIsometricoAtivo();
		AcoesPanel acoesExistentes = estado.acoesPanel();
		acoesController = acoesExistentes == null
				? new MermarAcoesController(estado)
				: new MermarAcoesController(estado, acoesExistentes);
		FabricaTabuleiroJogo.Resultado criado = FabricaTabuleiroJogo.classico(
				estado.barraAcoesJogadorAtiva());
		superficie = criado.superficie();
		componenteTabuleiro = criado.componente();
		tabuleiro = criado.classico();
		ligarFalhaPaintIsometrico();
		panel.add(componenteTabuleiro, BorderLayout.CENTER);
		JPanel painelAcoes = acoesController.getPanel();
		Dimension tamanhoTabuleiro = componenteTabuleiro.getPreferredSize();
		painelAcoes.setPreferredSize(new Dimension(LARGURA_PAINEL_ACOES, tamanhoTabuleiro.height));
		painelAcoes.setMinimumSize(new Dimension(LARGURA_PAINEL_ACOES, 0));
		painelJogo = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panel, painelAcoes);
		painelJogo.setResizeWeight(1.0);
		painelJogo.setContinuousLayout(true);
		painelJogo.setOneTouchExpandable(false);
		painelJogo.setDividerSize(0);
		painelJogo.setBorder(null);
		telaCompleta.add(painelJogo, BorderLayout.CENTER);
		statusLabel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
		JPanel rodape = new JPanel(new BorderLayout());
		rodape.add(statusLabel, BorderLayout.CENTER);
		telaCompleta.add(rodape, BorderLayout.SOUTH);
		configurarOuvintesSuperficie();
		if (carregarIsometrico) {
			agendarCarregamentoIsometrico();
		}
	}

	private void agendarCarregamentoIsometrico() {
		if (descartado) {
			return;
		}
		try {
			executorCarregamento.execute(() -> {
				if (descartado) {
					return;
				}
				FabricaTabuleiroJogo.PreparacaoIsometrica preparacao;
				try {
					preparacao = FabricaTabuleiroJogo.prepararIsometrico(estado.catalogo(),
							dependenciasTabuleiro);
				} catch (RuntimeException e) {
					log.warn("Falha ao carregar o tabuleiro isométrico; mantendo o tabuleiro clássico", e);
					return;
				}
				if (descartado) {
					return;
				}
				FabricaTabuleiroJogo.PreparacaoIsometrica preparacaoFinal = preparacao;
				SwingUtilities.invokeLater(() -> instalarIsometricoCarregado(preparacaoFinal));
			});
		} catch (RejectedExecutionException e) {
			log.warn("Carregamento do tabuleiro isométrico não pôde ser agendado; mantendo o clássico", e);
		}
	}

	private void instalarIsometricoCarregado(FabricaTabuleiroJogo.PreparacaoIsometrica preparacao) {
		if (descartado) {
			return;
		}
		if (!SwingUtilities.isEventDispatchThread()) {
			SwingUtilities.invokeLater(() -> instalarIsometricoCarregado(preparacao));
			return;
		}
		if (!(superficie instanceof TabuleiroPanel)) {
			return;
		}
		FabricaTabuleiroJogo.Resultado criado;
		try {
			criado = FabricaTabuleiroJogo.montarIsometrico(preparacao, estado.catalogo(),
					dependenciasTabuleiro, estado.barraAcoesJogadorAtiva());
		} catch (RuntimeException e) {
			log.warn("Falha ao instalar o tabuleiro isométrico; mantendo o tabuleiro clássico", e);
			return;
		}
		boolean estavaVisivel = componenteTabuleiro.getParent() == panel;
		JComponent anterior = componenteTabuleiro;
		encerrarSuperficie(superficie);
		superficie = criado.superficie();
		componenteTabuleiro = criado.componente();
		tabuleiro = criado.classico();
		ligarFalhaPaintIsometrico();
		configurarOuvintesSuperficie();
		estado.definirAbridorMenuAcoes(superficie::abrirMenuAcoes);
		estado.definirAbridorMenuZona(superficie::abrirMenuZona);
		if (estavaVisivel) {
			panel.remove(anterior);
			panel.add(componenteTabuleiro, BorderLayout.CENTER);
		}
		superficie.iniciarAnimacao();
		aplicarEstadoCache();
		panel.revalidate();
		panel.repaint();
	}

	private void ligarFalhaPaintIsometrico() {
		if (superficie instanceof SuperficieTabuleiroIsometrica isometrica) {
			isometrica.definirAoFalharPaint(this::substituirPorClassicoAposFalhaPaint);
		}
	}

	void substituirPorClassicoAposFalhaPaint(RuntimeException erro) {
		if (!(superficie instanceof SuperficieTabuleiroIsometrica)) {
			return;
		}
		if (!SwingUtilities.isEventDispatchThread()) {
			SwingUtilities.invokeLater(() -> substituirPorClassicoAposFalhaPaint(erro));
			return;
		}
		boolean estavaVisivel = componenteTabuleiro.getParent() == panel;
		JComponent anterior = componenteTabuleiro;
		encerrarSuperficie(superficie);
		FabricaTabuleiroJogo.Resultado classico = FabricaTabuleiroJogo.classico(
				estado.barraAcoesJogadorAtiva());
		superficie = classico.superficie();
		componenteTabuleiro = classico.componente();
		tabuleiro = classico.classico();
		ligarFalhaPaintIsometrico();
		configurarOuvintesSuperficie();
		estado.definirAbridorMenuAcoes(superficie::abrirMenuAcoes);
		estado.definirAbridorMenuZona(superficie::abrirMenuZona);
		if (estavaVisivel) {
			panel.remove(anterior);
			panel.add(componenteTabuleiro, BorderLayout.CENTER);
		}
		superficie.iniciarAnimacao();
		aplicarEstadoCache();
		panel.revalidate();
		panel.repaint();
	}

	private void encerrarSuperficie(SuperficieTabuleiro anterior) {
		if (anterior == null) {
			return;
		}
		try {
			anterior.fecharMenuAcoes();
			anterior.fecharMenuZona();
		} catch (RuntimeException e) {
			log.debug("Falha ao fechar menus da superfície anterior do tabuleiro", e);
		}
		try {
			anterior.pararAnimacao();
			anterior.liberarRecursos();
		} catch (RuntimeException e) {
			log.debug("Falha ao liberar recursos da superfície anterior do tabuleiro", e);
		}
	}

	private void configurarOuvintesSuperficie() {
		superficie.definirOuvinteFocoAjuda(foco -> acoesController.acoesPanel().definirFocoAjudaMenu(foco));
		superficie.definirOuvinteMenuAcoes(new MenuAcoesFlutuante.Ouvinte() {
			@Override
			public void aoMover(MenuAcoesFlutuante.OpcaoMover destino) {
				executarMoverMenu(destino);
			}

			@Override
			public void aoRastrear() {
				executarRastrearMenu(null);
			}

			@Override
			public void aoRastrear(String alvo) {
				executarRastrearMenu(alvo);
			}

			@Override
			public void aoPorto(String atividade) {
				executarPortoMenu(atividade);
			}

			@Override
			public void aoPortoMissao(String missaoId) {
				executarReivindicarMissaoMenu(missaoId);
			}

			@Override
			public void aoAtracar(String zona, String porto) {
				executarAtracarMenu(zona, porto);
			}

			@Override
			public void aoDesatracar(String zona) {
				executarDesatracarMenu(zona);
			}

			@Override
			public void aoPassar() {
				executarPassarMenu();
			}

			@Override
			public void aoDeclararVitoria() {
				executarDeclararVitoriaMenu();
			}

			@Override
			public void aoResolverRumor() {
				abrirTelaResolucaoRumor();
			}

			@Override
			public void aoResolverMissao() {
				abrirTelaResolucaoMissao();
			}

			@Override
			public void aoResolverDecisao(String decisaoId, String opcao) {
				executarResolverDecisaoMenu(decisaoId, opcao);
			}
		});
	}

	@Override
	public JPanel getPanel() {
		return telaCompleta;
	}

	TabuleiroPanel tabuleiro() {
		return tabuleiro;
	}

	SuperficieTabuleiro superficieTabuleiro() {
		return superficie;
	}

	JComponent componenteTabuleiro() {
		return componenteTabuleiro;
	}

	JSplitPane painelJogo() {
		return painelJogo;
	}

	JLabel statusLabel() {
		return statusLabel;
	}

	private <T extends Notificavel> T comNotificador(T tela) {
		tela.definirNotificador(estado.notificador());
		return tela;
	}

	private void mostrarAvisoStatus(String texto) {
		statusLabel.setText(texto);
		estado.notificador().erro(texto);
	}

	@OnInit
	public void onInit(UiHost host) {
		estado.notificador().conectar(host);
		if (telaComercio != null || telaAtaque != null || telaCombate != null
				|| telaRelatorio != null || telaRecrutamento != null || telaResolucaoRumor != null
				|| telaResolucaoMissao != null || telaResolucaoGloria != null || telaResumoInicioTurno != null
				|| telaFeedbackEvento != null
				|| telaSelecaoCapitaes != null || telaSelecaoEvento != null) {
			voltarAoTabuleiro();
		}
		estado.definirAbridorResolucaoRumor(acao -> abrirTelaResolucaoRumor());
		estado.definirAbridorResolucaoGloria(this::abrirTelaResolucaoGloria);
		estado.definirAbridorResolucaoMissao(this::resolverMissaoPelaCarta);
		estado.definirAbridorObterRumor(this::abrirTelaObterRumor);
		estado.definirAbridorEnterrarOuro(this::abrirTelaEnterrarOuro);
		estado.definirAbridorMenuAcoes(superficie::abrirMenuAcoes);
		estado.definirAbridorMenuZona(superficie::abrirMenuZona);
		estado.definirTelaJogoVisivel(true);
		superficie.iniciarAnimacao();
		iniciarOuvinte();
		aplicarEstadoCache();
		acoesController.onInit();
		definirTelaAjuda(telaAjudaAtual());
		log.debug("Tela Mermar iniciada; tabuleiro e painel de ações integrados");
	}

	@OnChange
	public void onChange(UiHost host) {
		estado.notificador().conectar(host);
		if (telaComercio != null || telaAtaque != null || telaCombate != null
				|| telaRelatorio != null || telaRecrutamento != null || telaResolucaoRumor != null
				|| telaResolucaoMissao != null || telaResolucaoGloria != null || telaResumoInicioTurno != null
				|| telaFeedbackEvento != null
				|| telaSelecaoCapitaes != null || telaSelecaoEvento != null) {
			voltarAoTabuleiro();
		}
		estado.definirAbridorResolucaoRumor(acao -> abrirTelaResolucaoRumor());
		estado.definirAbridorResolucaoGloria(this::abrirTelaResolucaoGloria);
		estado.definirAbridorResolucaoMissao(this::resolverMissaoPelaCarta);
		estado.definirAbridorObterRumor(this::abrirTelaObterRumor);
		estado.definirAbridorEnterrarOuro(this::abrirTelaEnterrarOuro);
		estado.definirAbridorMenuAcoes(superficie::abrirMenuAcoes);
		estado.definirAbridorMenuZona(superficie::abrirMenuZona);
		estado.definirTelaJogoVisivel(true);
		superficie.iniciarAnimacao();
		iniciarOuvinte();
		aplicarEstadoCache();
		acoesController.onChange();
		definirTelaAjuda(telaAjudaAtual());
	}

	void atualizarVisaoPartida(ModeloPartida payload) {
		if (payload == null) {
			return;
		}
		String meuId = payload.jogadorId();
		if (meuId == null || meuId.isBlank()) {
			meuId = estado.controladorSala().meuId() == null ? "" : estado.controladorSala().meuId();
		}
		superficie.atualizarVisao(payload.publica(), meuId, payload.nomesJogadores(),
				payload.atividadesPortoUtilizadas(), payload.privada());
		String jogador = meuId;
		if (rotaMovimento.ativa()) {
			EstadoRota estadoRota = AdaptadorRotaRede.estado(payload, rotaMovimento.jogadorId());
			if (superficie.animandoMovimento()) {
				rotaMovimento.aguardarAnimacao();
				tratarEventosRota(rotaMovimento.aoReceberEstado(estadoRota));
				superficie.aoTerminarMovimento(() -> {
					tratarEventosRota(rotaMovimento.aoTerminarAnimacao());
					apresentarVisaoPartida(payload, jogador);
				});
				return;
			}
			tratarEventosRota(rotaMovimento.aoReceberEstado(estadoRota));
		}
		apresentarVisaoPartida(payload, meuId);
	}

	private void apresentarVisaoPartida(ModeloPartida payload, String meuId) {
		ContextoTelasFluxo contexto = ContextoTelasFluxo.builder()
				.selecaoEventoAberta(telaSelecaoEvento != null)
				.draftAberto(telaDraft != null)
				.selecaoCapitaesAberta(telaSelecaoCapitaes != null)
				.combateAberto(telaCombate != null)
				.ataqueAberto(telaAtaque != null)
				.resumoAberto(telaResumoInicioTurno != null)
				.feedbackAberto(telaFeedbackEvento != null)
				.comercioAberto(telaComercio != null)
				.relatorioAberto(telaRelatorio != null)
				.recrutamentoAberto(telaRecrutamento != null)
				.resolucaoRumorAberta(telaResolucaoRumor != null)
				.resolucaoMissaoAberta(telaResolucaoMissao != null)
				.gloriaAberta(telaResolucaoGloria != null)
				.build();
		VisaoFluxo visaoFluxo = AdaptadorVisaoFluxo.converter(payload.documento(), meuId);
		EstadoFluxoJogo estadoFluxo = fluxoJogo.avaliar(visaoFluxo, contexto);
		aplicarEstadoFluxo(estadoFluxo, payload);
		definirTelaAjuda(telaAjudaAtual());
		apresentarDecisaoReativa(payload);
	}

	private void apresentarDecisaoReativa(ModeloPartida payload) {
		if (payload == null) {
			return;
		}
		DecisaoApresentacao decisao = payload.decisaoPendente();
		if (decisao == null || decisao.id().isBlank()) {
			decisaoReativaApresentada = "";
			return;
		}
		String id = decisao.id();
		boolean reparoGloria = id.startsWith(Partida.DECISAO_GLORIA_REPARO);
		boolean interrogarGloria = id.startsWith(Partida.DECISAO_GLORIA_INTERROGAR);
		boolean diarioGloria = id.startsWith(Partida.DECISAO_GLORIA_DIARIO);
		boolean vitimaGloria = id.startsWith(Partida.DECISAO_GLORIA_VITIMA);
		boolean reacaoTesteGloria = id.startsWith(Partida.DECISAO_GLORIA_REACAO_TESTE);
		boolean reacaoAcaoPortoGloria = id.startsWith(Partida.DECISAO_GLORIA_REACAO_ACAO_PORTO);
		boolean contrabandoVendaGloria = id.startsWith(Partida.DECISAO_GLORIA_CONTRABANDO_VENDA);
		boolean motimGloria = id.startsWith(Partida.DECISAO_GLORIA_MOTIM);
		boolean navioHistoriaGloria = id.startsWith(Partida.DECISAO_GLORIA_NAVIO_HISTORIA);
		boolean decisaoCombateMissao = id.startsWith(Partida.DECISAO_MISSAO_COMBATE_TRIPULACAO_ALMIRANTE)
				|| id.startsWith(Partida.DECISAO_COMBATE_TRIPULACAO_MISSAO);
		boolean decisaoSaidaPortoMissao = id.startsWith(Partida.DECISAO_MISSAO_SAIDA_PORTO);
		boolean decisaoConcluirVendaMissao = id.startsWith(Partida.DECISAO_MISSAO_CONCLUIR_VENDA);
		boolean posBatalhaGloria = reparoGloria || interrogarGloria || diarioGloria || vitimaGloria;
		if (posBatalhaGloria || reacaoTesteGloria || reacaoAcaoPortoGloria || contrabandoVendaGloria
				|| motimGloria || decisaoCombateMissao) {
			if (telaCombate != null || telaAtaque != null) {
				return;
			}
		} else if (!navioHistoriaGloria
				&& (telaResolucaoGloria != null || telaCombate != null || telaAtaque != null
						|| telaSelecaoCapitaes != null || telaSelecaoEvento != null || telaDraft != null
						|| telaFeedbackEvento != null || telaResumoInicioTurno != null
						|| telaComercio != null || telaRelatorio != null || telaRecrutamento != null
						|| telaResolucaoRumor != null || telaResolucaoMissao != null)) {
			return;
		}
		boolean reativa = posBatalhaGloria || reacaoTesteGloria || reacaoAcaoPortoGloria
				|| contrabandoVendaGloria || motimGloria || navioHistoriaGloria || decisaoCombateMissao
				|| decisaoSaidaPortoMissao || decisaoConcluirVendaMissao
				|| id.startsWith(Partida.DECISAO_GLORIA_FUGA_ENCONTRO)
				|| id.startsWith(Partida.DECISAO_GLORIA_SUBORNO)
				|| id.startsWith(Partida.DECISAO_GLORIA_ELE_FOI_POR_ALI)
				|| id.startsWith(Partida.DECISAO_ESPECIALISTA_REACAO_RASTREIO)
				|| id.startsWith("GLORIA_REATIVA_")
				|| id.startsWith("GLORIA_EFEITO_") || id.startsWith("GLORIA_ESCOLHA_NPC_");
		if (!reativa || id.equals(decisaoReativaApresentada)) {
			return;
		}
		decisaoReativaApresentada = id;
		if (GraphicsEnvironment.isHeadless()) {
			log.debug("Diálogo de decisão reativa não aberto em ambiente headless: {}", id);
			return;
		}
		SwingUtilities.invokeLater(() -> abrirDialogoDecisaoReativa(decisao));
	}

	private void abrirDialogoDecisaoReativa(DecisaoApresentacao decisao) {
		DecisaoApresentacao atual = estado.ultimoEstadoPartida() == null ? null
				: estado.ultimoEstadoPartida().decisaoPendente();
		if (atual == null || !decisao.id().equals(atual.id())) {
			return;
		}
		Window owner = SwingUtilities.getWindowAncestor(panel);
		if (decisao.id().startsWith("GLORIA_ESCOLHA_NPC_")) {
			DialogoEscolhaNpc dialogo = new DialogoEscolhaNpc(owner, estado);
			dialogo.setVisible(true);
		} else {
			DialogoDecisaoGloria dialogo = new DialogoDecisaoGloria(owner, estado);
			dialogo.setVisible(true);
		}
	}

	private void aplicarEstadoFluxo(EstadoFluxoJogo estadoFluxo, ModeloPartida payload) {
		if (estadoFluxo.contemEfeito(EfeitoFluxo.FECHAR_SELECAO_EVENTO)) {
			fecharTelaSelecaoEvento();
		}
		if (estadoFluxo.contemEfeito(EfeitoFluxo.FECHAR_FEEDBACK_EVENTO)) {
			fecharTelaFeedbackEvento();
		}
		EtapaFluxo etapa = estadoFluxo.etapa();
		AcaoFluxo acao = estadoFluxo.acao();
		if (etapa == EtapaFluxo.ENCERRADA) {
			if (telaFimDeJogo == null) {
				abrirTelaFimDeJogo(payload);
			} else {
				telaFimDeJogo.atualizar(payload);
			}
			return;
		}
		if (etapa == EtapaFluxo.SELECAO_EVENTO) {
			if (acao == AcaoFluxo.ABRIR) {
				abrirTelaSelecaoEvento(payload);
			} else if (telaSelecaoEvento != null) {
				telaSelecaoEvento.atualizar(payload);
			}
			return;
		}
		if (etapa == EtapaFluxo.RESOLUCAO_GLORIA) {
			if (telaResolucaoGloria != null) {
				telaResolucaoGloria.atualizar(payload);
			}
			return;
		}
		statusLabel.setText(STATUS_PADRAO);
		if (estadoFluxo.contemEfeito(EfeitoFluxo.FECHAR_DRAFT)) {
			fecharTelaDraft();
		}
		if (etapa == EtapaFluxo.DRAFT) {
			if (acao == AcaoFluxo.ABRIR) {
				abrirTelaDraft(payload);
			} else if (telaDraft != null) {
				telaDraft.atualizar(payload);
			}
			return;
		}
		if (estadoFluxo.contemEfeito(EfeitoFluxo.FECHAR_SELECAO_CAPITAES)) {
			fecharTelaSelecaoCapitaes();
		}
		if (etapa == EtapaFluxo.SELECAO_CAPITAES) {
			if (acao == AcaoFluxo.ABRIR) {
				abrirTelaSelecaoCapitaes(payload);
			} else if (telaSelecaoCapitaes != null) {
				telaSelecaoCapitaes.atualizar(payload);
			}
			return;
		}
		if (etapa == EtapaFluxo.COMBATE) {
			if (acao == AcaoFluxo.ABRIR) {
				abrirTelaCombate(payload);
			} else if (telaCombate != null) {
				telaCombate.atualizar(payload);
				statusLabel.setText(telaCombate.statusRodape());
			}
			return;
		}
		if (etapa == EtapaFluxo.ATAQUE_MERCANTE) {
			if (acao == AcaoFluxo.ABRIR) {
				abrirTelaAtaqueMercante(payload);
			} else if (telaAtaque != null) {
				telaAtaque.atualizar(payload);
			}
			return;
		}
		if (etapa == EtapaFluxo.FEEDBACK_EVENTO) {
			if (acao == AcaoFluxo.ABRIR) {
				abrirTelaFeedbackEvento(payload);
			} else if (telaFeedbackEvento != null) {
				telaFeedbackEvento.atualizar(payload);
			}
			return;
		}
		if (etapa == EtapaFluxo.RESUMO_INICIO_TURNO) {
			if (acao == AcaoFluxo.ABRIR) {
				abrirTelaResumoInicioTurno(payload);
			}
		}
	}

	void abrirTelaSelecaoEvento(ModeloPartida payload) {
		fecharTelasDedicadas();
		telaSelecaoEvento = comNotificador(new TelaSelecaoEvento(this::enviarEvento,
				this::fecharTelaSelecaoEvento));
		superficie.pararAnimacao();
		if (componenteTabuleiro.getParent() == panel) {
			panel.remove(componenteTabuleiro);
		}
		panel.add(telaSelecaoEvento, BorderLayout.CENTER);
		telaSelecaoEvento.iniciar(payload != null ? payload : estado.ultimoEstadoPartida());
		panel.revalidate();
		panel.repaint();
		statusLabel.setText(telaSelecaoEvento.statusRodape());
		definirTelaAjuda(AjudaContextual.Tela.SELECAO_EVENTO);
	}

	void fecharTelaSelecaoEvento() {
		TelaSelecaoEvento tela = telaSelecaoEvento;
		telaSelecaoEvento = null;
		if (tela == null) {
			return;
		}
		panel.remove(tela);
		if (componenteTabuleiro.getParent() != panel) {
			panel.add(componenteTabuleiro, BorderLayout.CENTER);
			superficie.iniciarAnimacao();
		}
		statusLabel.setText(estado.ultimoEstadoPartida() == null ? STATUS_SEM_PARTIDA : STATUS_PADRAO);
		panel.revalidate();
		panel.repaint();
		definirTelaAjuda(telaAjudaAtual());
	}

	void abrirTelaDraft(ModeloPartida payload) {
		fecharTelaResumoInicioTurno();
		descartarTelaCombate();
		if (telaSelecaoCapitaes != null) {
			telaSelecaoCapitaes.desativar();
			panel.remove(telaSelecaoCapitaes);
			telaSelecaoCapitaes = null;
		}
		if (telaDraft != null) {
			telaDraft.desativar();
			panel.remove(telaDraft);
		}
		telaDraft = comNotificador(new TelaDraft(estado.catalogo(), this::enviarEvento,
				estado.controlador(), this::fecharTelaDraft));
		superficie.pararAnimacao();
		if (componenteTabuleiro.getParent() == panel) {
			panel.remove(componenteTabuleiro);
		}
		panel.add(telaDraft, BorderLayout.CENTER);
		telaDraft.iniciar(payload != null ? payload : estado.ultimoEstadoPartida());
		panel.revalidate();
		panel.repaint();
		statusLabel.setText(telaDraft.statusRodape());
		definirTelaAjuda(AjudaContextual.Tela.DRAFT);
	}

	void fecharTelaDraft() {
		TelaDraft tela = telaDraft;
		telaDraft = null;
		if (tela == null) {
			return;
		}
		tela.desativar();
		panel.remove(tela);
		if (componenteTabuleiro.getParent() != panel) {
			panel.add(componenteTabuleiro, BorderLayout.CENTER);
			superficie.iniciarAnimacao();
		}
		statusLabel.setText(estado.ultimoEstadoPartida() == null ? STATUS_SEM_PARTIDA : STATUS_PADRAO);
		panel.revalidate();
		panel.repaint();
		definirTelaAjuda(AjudaContextual.Tela.TABULEIRO);
	}

	void abrirTelaSelecaoCapitaes(ModeloPartida payload) {
		fecharTelaResumoInicioTurno();
		descartarTelaCombate();
		if (telaComercio != null) {
			telaComercio.desativar();
			panel.remove(telaComercio);
			telaComercio = null;
		}
		if (telaAtaque != null) {
			telaAtaque.desativar();
			panel.remove(telaAtaque);
			telaAtaque = null;
		}
		if (telaRelatorio != null) {
			telaRelatorio.desativar();
			panel.remove(telaRelatorio);
			telaRelatorio = null;
		}
		if (telaRecrutamento != null) {
			telaRecrutamento.desativar();
			panel.remove(telaRecrutamento);
			telaRecrutamento = null;
		}
		if (telaResolucaoRumor != null) {
			telaResolucaoRumor.desativar();
			panel.remove(telaResolucaoRumor);
			telaResolucaoRumor = null;
		}
		if (telaResolucaoMissao != null) {
			telaResolucaoMissao.desativar();
			panel.remove(telaResolucaoMissao);
			telaResolucaoMissao = null;
		}
		if (telaSelecaoCapitaes != null) {
			telaSelecaoCapitaes.desativar();
			panel.remove(telaSelecaoCapitaes);
		}
		telaSelecaoCapitaes = comNotificador(new TelaSelecaoCapitaes(estado.catalogo(),
				this::enviarEvento, estado.controlador(), this::fecharTelaSelecaoCapitaes));
		superficie.pararAnimacao();
		if (componenteTabuleiro.getParent() == panel) {
			panel.remove(componenteTabuleiro);
		}
		panel.add(telaSelecaoCapitaes, BorderLayout.CENTER);
		telaSelecaoCapitaes.iniciar(payload != null ? payload : estado.ultimoEstadoPartida());
		panel.revalidate();
		panel.repaint();
		statusLabel.setText(telaSelecaoCapitaes.statusRodape());
		definirTelaAjuda(AjudaContextual.Tela.SELECAO_CAPITAES);
	}

	void fecharTelaSelecaoCapitaes() {
		TelaSelecaoCapitaes tela = telaSelecaoCapitaes;
		telaSelecaoCapitaes = null;
		if (tela == null) {
			return;
		}
		tela.desativar();
		panel.remove(tela);
		if (componenteTabuleiro.getParent() != panel) {
			panel.add(componenteTabuleiro, BorderLayout.CENTER);
			superficie.iniciarAnimacao();
		}
		statusLabel.setText(estado.ultimoEstadoPartida() == null ? STATUS_SEM_PARTIDA : STATUS_PADRAO);
		panel.revalidate();
		panel.repaint();
		definirTelaAjuda(AjudaContextual.Tela.TABULEIRO);
	}

	void abrirTelaResumoInicioTurno(ModeloPartida payload) {
		if (telaResumoInicioTurno != null) {
			telaResumoInicioTurno.desativar();
			panel.remove(telaResumoInicioTurno);
		}
		fecharTelasDedicadasExcetoResumo();
		telaResumoInicioTurno = new TelaResumoInicioTurno(estado.catalogo(),
				this::confirmarResumoInicioTurno, estado.controlador());
		superficie.pararAnimacao();
		if (componenteTabuleiro.getParent() == panel) {
			panel.remove(componenteTabuleiro);
		}
		panel.add(telaResumoInicioTurno, BorderLayout.CENTER);
		telaResumoInicioTurno.iniciar(payload != null ? payload : estado.ultimoEstadoPartida());
		panel.revalidate();
		panel.repaint();
		statusLabel.setText(telaResumoInicioTurno.statusRodape());
		definirTelaAjuda(AjudaContextual.Tela.RESUMO_TURNO);
	}

	void abrirTelaFeedbackEvento(ModeloPartida payload) {
		fecharTelasDedicadas();
		telaFeedbackEvento = new TelaFeedbackEvento(this::confirmarFeedbackEvento);
		superficie.pararAnimacao();
		if (componenteTabuleiro.getParent() == panel) {
			panel.remove(componenteTabuleiro);
		}
		panel.add(telaFeedbackEvento, BorderLayout.CENTER);
		telaFeedbackEvento.iniciar(payload != null ? payload : estado.ultimoEstadoPartida());
		panel.revalidate();
		panel.repaint();
		statusLabel.setText(telaFeedbackEvento.statusRodape());
		definirTelaAjuda(AjudaContextual.Tela.FEEDBACK_EVENTO);
	}

	void confirmarFeedbackEvento() {
		TelaFeedbackEvento tela = telaFeedbackEvento;
		if (tela == null) {
			return;
		}
		String feedbackId = tela.feedbackId();
		enviarConfirmacaoFeedback(feedbackId);
		voltarAoTabuleiro();
	}

	private void enviarConfirmacaoFeedback(String feedbackId) {
		EventoJogo evento = new EventoJogo.ConfirmarFeedback(feedbackId);
		AcoesPanel acoes = estado.acoesPanel();
		if (acoes != null) {
			try {
				acoes.enviarComandoDireto(evento);
			} catch (Exception e) {
				log.debug("Falha ao enviar confirmação do feedback", e);
			}
			return;
		}
		enviarEventoMenu(evento);
	}

	private void fecharTelaFeedbackEvento() {
		if (telaFeedbackEvento == null) {
			return;
		}
		telaFeedbackEvento.desativar();
		panel.remove(telaFeedbackEvento);
		telaFeedbackEvento = null;
	}

	private void fecharTelasDedicadasExcetoResumo() {
		if (telaFeedbackEvento != null) {
			telaFeedbackEvento.desativar();
			panel.remove(telaFeedbackEvento);
			telaFeedbackEvento = null;
		}
		if (telaResolucaoGloria != null) {
			telaResolucaoGloria.desativar();
			panel.remove(telaResolucaoGloria);
			telaResolucaoGloria = null;
		}
		if (telaComercio != null) {
			telaComercio.desativar();
			panel.remove(telaComercio);
			telaComercio = null;
		}
		if (telaAtaque != null) {
			telaAtaque.desativar();
			panel.remove(telaAtaque);
			telaAtaque = null;
		}
		descartarTelaCombate();
		if (telaRelatorio != null) {
			telaRelatorio.desativar();
			panel.remove(telaRelatorio);
			telaRelatorio = null;
		}
		if (telaRecrutamento != null) {
			telaRecrutamento.desativar();
			panel.remove(telaRecrutamento);
			telaRecrutamento = null;
		}
		if (telaResolucaoRumor != null) {
			telaResolucaoRumor.desativar();
			panel.remove(telaResolucaoRumor);
			telaResolucaoRumor = null;
		}
		if (telaResolucaoMissao != null) {
			telaResolucaoMissao.desativar();
			panel.remove(telaResolucaoMissao);
			telaResolucaoMissao = null;
		}
		if (telaSelecaoCapitaes != null) {
			telaSelecaoCapitaes.desativar();
			panel.remove(telaSelecaoCapitaes);
			telaSelecaoCapitaes = null;
		}
		if (telaSelecaoEvento != null) {
			panel.remove(telaSelecaoEvento);
			telaSelecaoEvento = null;
		}
	}

	void confirmarResumoInicioTurno() {
		TelaResumoInicioTurno tela = telaResumoInicioTurno;
		if (tela == null) {
			return;
		}
		String resumoId = tela.resumoId();
		if (!resumoId.isBlank()) {
			fluxoJogo.marcarResumoMostrado(resumoId);
		}
		enviarConfirmacaoResumo(resumoId);
		voltarAoTabuleiro();
	}

	private void enviarConfirmacaoResumo(String resumoId) {
		EventoJogo evento = new EventoJogo.ConfirmarResumo(resumoId);
		AcoesPanel acoes = estado.acoesPanel();
		if (acoes != null) {
			try {
				acoes.enviarComandoDireto(evento);
			} catch (Exception e) {
				log.debug("Falha ao enviar confirmação do resumo", e);
			}
			return;
		}
		enviarEventoMenu(evento);
	}

	private void fecharTelaResumoInicioTurno() {
		if (telaResumoInicioTurno == null) {
			return;
		}
		telaResumoInicioTurno.desativar();
		panel.remove(telaResumoInicioTurno);
		telaResumoInicioTurno = null;
	}


	void abrirTelaCombate(ModeloPartida payload) {
		fecharTelaResumoInicioTurno();
		descartarTelaCombate();
		if (telaAtaque != null) {
			telaAtaque.desativar();
			panel.remove(telaAtaque);
			telaAtaque = null;
		}
		if (telaComercio != null) {
			telaComercio.desativar();
			panel.remove(telaComercio);
			telaComercio = null;
		}
		if (telaRelatorio != null) {
			telaRelatorio.desativar();
			panel.remove(telaRelatorio);
			telaRelatorio = null;
		}
		if (telaRecrutamento != null) {
			telaRecrutamento.desativar();
			panel.remove(telaRecrutamento);
			telaRecrutamento = null;
		}
		if (telaResolucaoRumor != null) {
			telaResolucaoRumor.desativar();
			panel.remove(telaResolucaoRumor);
			telaResolucaoRumor = null;
		}
		if (telaResolucaoMissao != null) {
			telaResolucaoMissao.desativar();
			panel.remove(telaResolucaoMissao);
			telaResolucaoMissao = null;
		}
		telaCombate = comNotificador(new TelaCombate(estado.catalogo(), this::enviarEvento,
				estado.controlador(), this::fecharTelaCombate));
		superficie.pararAnimacao();
		if (componenteTabuleiro.getParent() == panel) {
			panel.remove(componenteTabuleiro);
		}
		panel.add(telaCombate, BorderLayout.CENTER);
		telaCombate.iniciar(payload != null ? payload : estado.ultimoEstadoPartida());
		statusLabel.setText(telaCombate.statusRodape());
		panel.revalidate();
		panel.repaint();
		definirTelaAjuda(AjudaContextual.Tela.COMBATE);
	}

	private void fecharTelaCombate() {
		TelaCombate tela = telaCombate;
		if (tela != null) {
			if (tela.emResultado()) {
				ObjetoApresentacao publica = estado.ultimoEstadoPartida() == null ? ObjetoApresentacao.empty()
						: estado.ultimoEstadoPartida().publica();
				ObjetoApresentacao combate = publica.getObject("combate").orElse(ObjetoApresentacao.empty());
				String assinatura = CoordenadorFluxoJogo.assinaturaResultadoCombate(
						tela.numeroCombate(), combate.getString("agressor").orElse(""),
						combate.getString("defensor").orElse(""),
						combate.getString("desfecho").orElse(""));
				fluxoJogo.ocultarCombate(tela.numeroCombate(), tela.decisaoIdAtual(), true, assinatura);
			} else {
				fluxoJogo.ocultarCombate(tela.numeroCombate(), tela.decisaoIdAtual(), false, "");
			}
		}
		voltarAoTabuleiro();
		ModeloPartida ultimo = estado.ultimoEstadoPartida();
		if (ultimo != null) {
			atualizarVisaoPartida(ultimo);
		}
	}

	private void descartarTelaCombate() {
		if (telaCombate != null) {
			telaCombate.desativar();
			panel.remove(telaCombate);
			telaCombate = null;
		}
	}

	void abrirTelaAtaqueMercante(ModeloPartida payload) {
		fecharTelaResumoInicioTurno();
		if (telaAtaque != null) {
			telaAtaque.desativar();
			panel.remove(telaAtaque);
		}
		descartarTelaCombate();
		if (telaRelatorio != null) {
			telaRelatorio.desativar();
			panel.remove(telaRelatorio);
			telaRelatorio = null;
		}
		if (telaRecrutamento != null) {
			telaRecrutamento.desativar();
			panel.remove(telaRecrutamento);
			telaRecrutamento = null;
		}
		if (telaResolucaoRumor != null) {
			telaResolucaoRumor.desativar();
			panel.remove(telaResolucaoRumor);
			telaResolucaoRumor = null;
		}
		if (telaResolucaoMissao != null) {
			telaResolucaoMissao.desativar();
			panel.remove(telaResolucaoMissao);
			telaResolucaoMissao = null;
		}
		telaAtaque = comNotificador(new TelaAtaqueMercante(estado.catalogo(),
				this::enviarEvento, estado.controlador(), this::voltarAoTabuleiro));
		superficie.pararAnimacao();
		if (componenteTabuleiro.getParent() == panel) {
			panel.remove(componenteTabuleiro);
		}
		panel.add(telaAtaque, BorderLayout.CENTER);
		statusLabel.setText("Ataque mercante em andamento — resolva a decisão ou desista para voltar ao tabuleiro.");
		telaAtaque.iniciar(payload != null ? payload : estado.ultimoEstadoPartida());
		panel.revalidate();
		panel.repaint();
		definirTelaAjuda(AjudaContextual.Tela.ATAQUE_MERCANTE);
	}


	private void aplicarEstadoCache() {
		ModeloPartida partida = estado.ultimoEstadoPartida();
		if (partida != null) {
			atualizarVisaoPartida(partida);
		} else {
			superficie.limparVisao();
			statusLabel.setText(STATUS_SEM_PARTIDA);
		}
	}

	private void definirTelaAjuda(AjudaContextual.Tela tela) {
		AcoesPanel acoes = estado.acoesPanel();
		if (acoes != null) {
			acoes.definirTelaAtiva(tela);
		}
	}

	private AjudaContextual.Tela telaAjudaAtual() {
		if (telaSelecaoEvento != null) {
			return AjudaContextual.Tela.SELECAO_EVENTO;
		}
		if (telaDraft != null) {
			return AjudaContextual.Tela.DRAFT;
		}
		if (telaSelecaoCapitaes != null) {
			return AjudaContextual.Tela.SELECAO_CAPITAES;
		}
		if (telaResumoInicioTurno != null) {
			return AjudaContextual.Tela.RESUMO_TURNO;
		}
		if (telaFeedbackEvento != null) {
			return AjudaContextual.Tela.FEEDBACK_EVENTO;
		}
		if (telaCombate != null) {
			return AjudaContextual.Tela.COMBATE;
		}
		if (telaAtaque != null) {
			return AjudaContextual.Tela.ATAQUE_MERCANTE;
		}
		if (telaRelatorio != null) {
			return AjudaContextual.Tela.RELATORIO_MISSAO;
		}
		if (telaRecrutamento != null) {
			return AjudaContextual.Tela.RECRUTAMENTO;
		}
		if (telaResolucaoRumor != null) {
			return AjudaContextual.Tela.RESOLUCAO_RUMOR;
		}
		if (telaResolucaoMissao != null) {
			return AjudaContextual.Tela.RESOLUCAO_MISSAO;
		}
		if (telaComercio instanceof TelaCompraMercadoria) {
			return AjudaContextual.Tela.COMPRA;
		}
		if (telaComercio instanceof TelaVendaMercadoria) {
			return AjudaContextual.Tela.VENDA;
		}
		if (telaComercio instanceof TelaEstaleiro) {
			return AjudaContextual.Tela.ESTALEIRO;
		}
		if (telaComercio instanceof TelaObterRumor) {
			return AjudaContextual.Tela.OBTER_RUMOR;
		}
		if (telaComercio instanceof TelaEnterrarOuro) {
			return AjudaContextual.Tela.ENTERRAR_OURO;
		}
		return AjudaContextual.Tela.TABULEIRO;
	}

	private void abrirRolagemDadosSeNecessario(ModeloResultado resultado) {
		if (resultado == null || !resultado.aplicado() || resultado.duplicado()
				|| !estado.rolagemDadosAnimacao()) {
			return;
		}
		ObjetoApresentacao teste = buscarTeste(resultado.dados());
		if (teste == null || teste.isEmpty() || !teste.getArray("dados").isPresent()) {
			return;
		}
		if (telaRolagemDados != null) {
			telaRolagemDados.configurarResultado(teste, contextoTeste(resultado.dados()));
			return;
		}
		String testeId = teste.getString("id").orElse("");
		if (!testeId.isBlank() && testeId.equals(ultimoTesteRolagemDados)) {
			return;
		}
		if (resultado.sequencia() > 0 && resultado.sequencia() == ultimaSequenciaRolagemDados) {
			return;
		}
		ultimoTesteRolagemDados = testeId;
		ultimaSequenciaRolagemDados = resultado.sequencia();
		SwingUtilities.invokeLater(() -> mostrarTelaRolagemDados(teste, contextoTeste(resultado.dados())));
	}

	private void mostrarTelaRolagemDados(ObjetoApresentacao teste, String contexto) {
		if (telaRolagemDados != null) {
			telaRolagemDados.configurarResultado(teste, contexto);
			return;
		}
		telaAnteriorRolagemDados = panel.getComponentCount() > 0 ? panel.getComponent(0) : componenteTabuleiro;
		panel.removeAll();
		telaRolagemDados = new TelaRolagemDados(teste, contexto);
		telaRolagemDados.aoContinuar(this::fecharTelaRolagemDados);
		panel.add(telaRolagemDados, BorderLayout.CENTER);
		panel.revalidate();
		panel.repaint();
		statusLabel.setText("Aguardando a rolagem dos dados.");
	}

	void fecharTelaRolagemDados() {
		if (telaRolagemDados == null) {
			return;
		}
		panel.remove(telaRolagemDados);
		telaRolagemDados = null;
		Component anterior = telaAnteriorRolagemDados;
		telaAnteriorRolagemDados = null;
		if (anterior != null && anterior != componenteTabuleiro && anterior.getParent() == panel) {
			panel.remove(anterior);
		}
		if (anterior != null && anterior != componenteTabuleiro
				&& !(anterior instanceof SuperficieTabuleiro) && anterior.getParent() == null) {
			panel.add(anterior, BorderLayout.CENTER);
		} else if (componenteTabuleiro.getParent() != panel) {
			panel.add(componenteTabuleiro, BorderLayout.CENTER);
		}
		panel.revalidate();
		panel.repaint();
		statusLabel.setText(STATUS_PADRAO);
	}

	private static ObjetoApresentacao buscarTeste(ObjetoApresentacao dados) {
		if (dados == null || dados.isEmpty()) {
			return null;
		}
		for (String chave : List.of("teste", "testeAgressor", "testeDefensor", "testeRastrear",
				"testeInfluencia", "testeAtaque", "testeAporte", "testeNavioFantasma",
				"testeAgressorNavegacao", "testeDefensorNavegacao")) {
			ObjetoApresentacao candidato = dados.getObject(chave).orElse(null);
			if (ehTesteComDados(candidato)) {
				return candidato;
			}
		}
		if (ehTesteComDados(dados)) {
			return dados;
		}
		return null;
	}

	private static boolean ehTesteComDados(ObjetoApresentacao candidato) {
		return candidato != null && !candidato.isEmpty()
				&& candidato.getArray("dados").isPresent()
				&& !candidato.getArray("dados").orElse(ListaApresentacao.empty()).isEmpty();
	}

	private static String contextoTeste(ObjetoApresentacao dados) {
		if (dados == null) {
			return "Teste com dados";
		}
		String atividade = dados.getString("atividade").orElse("");
		String operacao = dados.getString("operacao").orElse("");
		String acao = dados.getString("acao").orElse("");
		if (!atividade.isBlank()) {
			return formatarContexto(atividade);
		}
		if (!operacao.isBlank()) {
			return formatarContexto(operacao);
		}
		if (!acao.isBlank()) {
			return formatarContexto(acao);
		}
		return "Teste com dados";
	}

	private static String formatarContexto(String contexto) {
		String normalizado = contexto.replace('_', ' ').trim();
		if (normalizado.isBlank()) {
			return "Teste com dados";
		}
		normalizado = normalizado.toLowerCase(Locale.ROOT);
		return Character.toUpperCase(normalizado.charAt(0)) + normalizado.substring(1);
	}

	private void iniciarOuvinte() {
		if (assinaturaPartida != null) {
			return;
		}
		assinaturaPartida = estado.controlador().assinar(new OuvinteTelaPartida() {
			@Override
			public void aoAtualizarPartida(ModeloPartida modelo) {
				atualizarVisaoPartida(modelo);
			}

			@Override
			public void aoReceberResultado(ModeloResultado resultado) {
				if (rotaMovimento.ativa()) {
					tratarEventosRota(rotaMovimento.aoReceberResultado(
							AdaptadorRotaRede.resultado(resultado)));
				}
				abrirRolagemDadosSeNecessario(resultado);
			}

			@Override
			public void aoReceberErro(ErroJogo erro) {
				if (rotaMovimento.ativa() && erro != null) {
					tratarEventosRota(rotaMovimento.aoReceberErro(
							erro.mensagem().isBlank() ? "Movimento recusado." : erro.mensagem()));
				}
			}

			@Override
			public void aoMudarConexao(EstadoConexao conexao, String detalhe) {
				if (rotaMovimento.ativa() && conexao != EstadoConexao.CONECTADO) {
					tratarEventosRota(rotaMovimento.aoMudarConexao(conexao, detalhe));
				}
			}
		});
	}

	private void pararOuvinte() {
		if (assinaturaPartida != null) {
			assinaturaPartida.cancelar();
			assinaturaPartida = null;
		}
	}

	private void executarMoverMenu(MenuAcoesFlutuante.OpcaoMover destino) {
		if (destino == null || rotaMovimento.ativa()) {
			return;
		}
		String origem = superficie.contextoMenuAtual().zona();
		if (!superficie.modoTeste()) {
			if (GraphicsEnvironment.isHeadless()) {
				mostrarAvisoStatus("Não é possível confirmar o movimento sem interface gráfica.");
				return;
			}
			int confirmacao = JOptionPane.showConfirmDialog(panel,
					"Mover para " + destino.rotulo() + "?\nCusto: até " + destino.rota().size()
							+ (destino.rota().size() == 1 ? " ação." : " ações."),
					"Confirmar movimento", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
			if (confirmacao != JOptionPane.YES_OPTION) {
				return;
			}
		}
		MenuAcoesFlutuante.Contexto contexto = superficie.contextoMenuAtual();
		if (!contexto.podeConsumirAcao() || contexto.emPorto() || !origem.equals(contexto.zona())
				|| !rotaDisponivel(contexto.destinos(), destino.rota(), 0)) {
			mostrarAvisoStatus("A rota não está mais disponível. Escolha o destino novamente.");
			return;
		}
		String meuId = estado.controladorSala().meuId();
		if (!estado.controladorSala().ativa() || meuId == null || meuId.isBlank()) {
			mostrarAvisoStatus("Sem conexão ativa para mover o navio.");
			return;
		}
		List<EventoRota> eventos = rotaMovimento.iniciar(meuId, destino.rota());
		superficie.definirMovimentoEmAndamento(true);
		tratarEventosRota(eventos);
	}

	private static boolean rotaDisponivel(List<MenuAcoesFlutuante.OpcaoMover> opcoes, List<String> rota,
			int indice) {
		if (indice >= rota.size()) {
			return false;
		}
		for (MenuAcoesFlutuante.OpcaoMover opcao : opcoes) {
			if (opcao.zona().equals(rota.get(indice))) {
				return indice == rota.size() - 1 || rotaDisponivel(opcao.proximas(), rota, indice + 1);
			}
		}
		return false;
	}

	private void tratarEventosRota(List<EventoRota> eventos) {
		if (eventos == null || eventos.isEmpty()) {
			return;
		}
		for (EventoRota evento : eventos) {
			if (evento instanceof EventoRota.EnviarTrecho trecho) {
				enviarComandoRota(trecho);
			} else if (evento instanceof EventoRota.RotaConcluida) {
				superficie.definirMovimentoEmAndamento(false);
			} else if (evento instanceof EventoRota.RotaInterrompida interrupcao) {
				superficie.definirMovimentoEmAndamento(false);
				if (interrupcao.tipo() == EventoRota.TipoInterrupcao.AVISO) {
					statusLabel.setText(interrupcao.motivo());
					estado.notificador().aviso(interrupcao.motivo());
				} else {
					mostrarAvisoStatus(interrupcao.motivo());
				}
			}
		}
	}

	private void enviarComandoRota(EventoRota.EnviarTrecho trecho) {
		long idRota = rotaMovimento.idRota();
		Thread.ofVirtual().name("mermar-rota").start(() -> {
			try {
				long sequencia = estado.controlador().enviarIntencao(trecho.intencao());
				SwingUtilities.invokeLater(() -> {
					if (rotaMovimento.ativa() && rotaMovimento.idRota() == idRota
							&& rotaMovimento.indiceAtual() == trecho.indice()) {
						tratarEventosRota(rotaMovimento.registrarSequencia(sequencia));
					}
				});
			} catch (java.io.IOException e) {
				SwingUtilities.invokeLater(() -> {
					if (rotaMovimento.ativa() && rotaMovimento.idRota() == idRota
							&& rotaMovimento.indiceAtual() == trecho.indice()) {
						tratarEventosRota(rotaMovimento.aoFalhaEnvio(
								"Falha ao enviar movimento: " + e.getMessage()));
					}
				});
			}
		});
	}

	private void cancelarRota() {
		rotaMovimento.cancelar();
		superficie.definirMovimentoEmAndamento(false);
	}

	private void executarRastrearMenu(String alvo) {
		AcoesPanel acoes = estado.acoesPanel();
		if (acoes != null) {
			acoes.acionarRastrearMenu(alvo);
			return;
		}
		enviarEventoMenu(new EventoJogo.Rastrear(alvo));
	}

	private void executarAtracarMenu(String zona, String porto) {
		if (zona == null || zona.isBlank() || porto == null || porto.isBlank()) {
			return;
		}
		AcoesPanel acoes = estado.acoesPanel();
		if (acoes != null) {
			acoes.acionarAtracarMenu(zona, porto);
			return;
		}
		enviarEventoMenu(new EventoJogo.Mover(zona, porto));
	}

	private void executarDesatracarMenu(String zona) {
		if (zona == null || zona.isBlank()) {
			return;
		}
		AcoesPanel acoes = estado.acoesPanel();
		if (acoes != null) {
			acoes.acionarDesatracarMenu(zona);
			return;
		}
		enviarEventoMenu(new EventoJogo.Mover(zona, null));
	}

	private void executarResolverDecisaoMenu(String decisaoId, String opcao) {
		if (decisaoId == null || decisaoId.isBlank() || opcao == null || opcao.isBlank()) {
			return;
		}
		AcoesPanel acoes = estado.acoesPanel();
		if (acoes != null) {
			acoes.acionarResolverDecisaoMenu(decisaoId, opcao);
			return;
		}
		enviarEventoMenu(new EventoJogo.ResolverDecisao(decisaoId, opcao));
	}

	private void executarPassarMenu() {
		AcoesPanel acoes = estado.acoesPanel();
		if (acoes != null) {
			acoes.acionarPassarMenu();
			return;
		}
		enviarEventoMenu(new EventoJogo.Passar());
	}

	private void executarDeclararVitoriaMenu() {
		AcoesPanel acoes = estado.acoesPanel();
		if (acoes != null) {
			acoes.acionarDeclararVitoriaMenu();
			return;
		}
		enviarEventoMenu(new EventoJogo.DeclararVitoria());
	}

	private void executarPortoMenu(String atividade) {
		String normalizada = atividade == null ? "" : atividade.trim().toUpperCase(Locale.ROOT);
		if (AcaoPorto.ATIVIDADE_COMPRAR.equals(normalizada)) {
			abrirTelaCompra();
			return;
		}
		if (AcaoPorto.ATIVIDADE_VENDER.equals(normalizada)) {
			abrirTelaVenda();
			return;
		}
		if (AcaoPorto.ATIVIDADE_ESTALEIRO.equals(normalizada)) {
			abrirTelaEstaleiro();
			return;
		}
		if (AcaoPorto.ATIVIDADE_RECRUTAR.equals(normalizada)) {
			abrirTelaRecrutamento();
			return;
		}
		if (AcaoPorto.ATIVIDADE_RUMOR.equals(normalizada)) {
			abrirTelaObterRumor();
			return;
		}
		if (AcaoPorto.ATIVIDADE_MISSAO.equals(normalizada)) {
			executarReivindicarMissaoMenu(null);
			return;
		}
		if (AcaoPorto.ATIVIDADE_ENTERRAR_OURO.equals(normalizada)) {
			abrirTelaEnterrarOuro();
			return;
		}
		abrirModalAcaoPorto(atividade);
	}

	void executarReivindicarMissaoMenu(String missaoId) {
		String id = missaoId == null ? "" : missaoId.trim();
		if (id.isBlank()) {
			List<MenuAcoesFlutuante.OpcaoMissao> missoes = superficie.contextoMenuAtual().missoesPorto();
			if (missoes.size() != 1) {
				return;
			}
			id = missoes.get(0).id();
		}
		abrirTelaRelatorioMissao(id);
		AcoesPanel acoes = estado.acoesPanel();
		if (acoes != null) {
			acoes.acionarReivindicarMissaoMenu(id);
			return;
		}
		enviarEventoMenu(new EventoJogo.Missao("REIVINDICAR", id));
	}

	void abrirTelaRelatorioMissao(String missaoId) {
		if (missaoId == null || missaoId.isBlank()) {
			return;
		}
		fecharTelaResumoInicioTurno();
		if (telaRelatorio != null) {
			telaRelatorio.desativar();
			panel.remove(telaRelatorio);
		}
		if (telaComercio != null) {
			telaComercio.desativar();
			panel.remove(telaComercio);
			telaComercio = null;
		}
		if (telaAtaque != null) {
			telaAtaque.desativar();
			panel.remove(telaAtaque);
			telaAtaque = null;
		}
		if (telaRecrutamento != null) {
			telaRecrutamento.desativar();
			panel.remove(telaRecrutamento);
			telaRecrutamento = null;
		}
		if (telaResolucaoRumor != null) {
			telaResolucaoRumor.desativar();
			panel.remove(telaResolucaoRumor);
			telaResolucaoRumor = null;
		}
		if (telaResolucaoMissao != null) {
			telaResolucaoMissao.desativar();
			panel.remove(telaResolucaoMissao);
			telaResolucaoMissao = null;
		}
		telaRelatorio = comNotificador(new TelaRelatorioMissao(estado.catalogo(),
				this::enviarEvento, estado.controlador(), this::voltarAoTabuleiro,
				missaoId));
		superficie.pararAnimacao();
		if (componenteTabuleiro.getParent() == panel) {
			panel.remove(componenteTabuleiro);
		}
		panel.add(telaRelatorio, BorderLayout.CENTER);
		telaRelatorio.iniciar(estado.ultimoEstadoPartida());
		panel.revalidate();
		panel.repaint();
		statusLabel.setText(telaRelatorio.statusRodape());
		definirTelaAjuda(AjudaContextual.Tela.RELATORIO_MISSAO);
	}

	void abrirTelaResolucaoRumor() {
		ModeloPartida payload = estado.ultimoEstadoPartida();
		ObjetoApresentacao rumor = payload == null ? null
				: payload.privada().getObject("recursos")
						.flatMap(recursos -> recursos.getObject("rumor")).orElse(null);
		abrirTelaResolucaoRumor(rumor);
	}

	void abrirTelaResolucaoGloria(String cartaId) {
		if (cartaId == null || cartaId.isBlank()) {
			return;
		}
		voltarAoTabuleiro();
		telaResolucaoGloria = comNotificador(new TelaResolucaoGloria(estado.catalogo(), cartaId,
				this::enviarEvento, estado.controlador(), this::voltarAoTabuleiro));
		superficie.pararAnimacao();
		panel.remove(componenteTabuleiro);
		panel.add(telaResolucaoGloria, BorderLayout.CENTER);
		telaResolucaoGloria.iniciar(estado.ultimoEstadoPartida());
		panel.revalidate();
		panel.repaint();
	}

	void abrirTelaResolucaoRumor(ObjetoApresentacao rumor) {
		if (rumor == null || rumor.isEmpty()) {
			return;
		}
		fecharTelaResumoInicioTurno();
		if (telaResolucaoRumor != null) {
			telaResolucaoRumor.desativar();
			panel.remove(telaResolucaoRumor);
		}
		if (telaResolucaoMissao != null) {
			telaResolucaoMissao.desativar();
			panel.remove(telaResolucaoMissao);
			telaResolucaoMissao = null;
		}
		if (telaComercio != null) {
			telaComercio.desativar();
			panel.remove(telaComercio);
			telaComercio = null;
		}
		if (telaAtaque != null) {
			telaAtaque.desativar();
			panel.remove(telaAtaque);
			telaAtaque = null;
		}
		descartarTelaCombate();
		if (telaRelatorio != null) {
			telaRelatorio.desativar();
			panel.remove(telaRelatorio);
			telaRelatorio = null;
		}
		if (telaRecrutamento != null) {
			telaRecrutamento.desativar();
			panel.remove(telaRecrutamento);
			telaRecrutamento = null;
		}
		telaResolucaoRumor = comNotificador(new TelaResolucaoRumor(estado.catalogo(),
				this::enviarEvento, estado.controlador(), this::voltarAoTabuleiro));
		superficie.pararAnimacao();
		if (componenteTabuleiro.getParent() == panel) {
			panel.remove(componenteTabuleiro);
		}
		panel.add(telaResolucaoRumor, BorderLayout.CENTER);
		telaResolucaoRumor.iniciar(estado.ultimoEstadoPartida(), rumor);
		panel.revalidate();
		panel.repaint();
		statusLabel.setText(telaResolucaoRumor.statusRodape());
		definirTelaAjuda(AjudaContextual.Tela.RESOLUCAO_RUMOR);
		enviarComandoResolverRumor(rumor);
	}

	private void enviarComandoResolverRumor(ObjetoApresentacao rumor) {
		String acao = rumor.getString("acao").orElse("").trim().toUpperCase(Locale.ROOT);
		String rumorId = rumor.getString("id").orElse("");
		AcoesPanel acoes = estado.acoesPanel();
		if (acoes != null) {
			acoes.acionarResolverRumorMenu(acao, rumorId);
			return;
		}
		if (PrevisaoRumor.investigaRastreando(acao)) {
			enviarEventoMenu(new EventoJogo.InvestigarRumor(rumorId));
		} else {
			enviarEventoMenu(new EventoJogo.Rumor(PrevisaoRumor.operacaoInvestigacaoRumor(acao)));
		}
	}

	private void resolverMissaoPelaCarta() {
		if (componenteTabuleiro.getParent() != panel) {
			mostrarAvisoStatus("Volte ao mapa antes de executar a ação da missão.");
			return;
		}
		MenuAcoesFlutuante.Contexto contexto = superficie.contextoMenuAtual();
		if (!contexto.podeResolverMissaoNoPorto()) {
			String motivo = contexto.motivoResolverMissao();
			mostrarAvisoStatus(motivo.isBlank() ? "A ação da missão exige estar em um porto válido." : motivo);
			return;
		}
		abrirTelaResolucaoMissao();
	}

	void abrirTelaResolucaoMissao() {
		ModeloPartida payload = estado.ultimoEstadoPartida();
		ObjetoApresentacao missao = payload == null ? null
				: payload.privada().getObject("recursos")
						.flatMap(recursos -> recursos.getObject("missao")).orElse(null);
		abrirTelaResolucaoMissao(missao);
	}

	void abrirTelaResolucaoMissao(ObjetoApresentacao missao) {
		if (missao == null || missao.isEmpty()) {
			return;
		}
		fecharTelaResumoInicioTurno();
		if (telaResolucaoMissao != null) {
			telaResolucaoMissao.desativar();
			panel.remove(telaResolucaoMissao);
		}
		if (telaComercio != null) {
			telaComercio.desativar();
			panel.remove(telaComercio);
			telaComercio = null;
		}
		if (telaAtaque != null) {
			telaAtaque.desativar();
			panel.remove(telaAtaque);
			telaAtaque = null;
		}
		descartarTelaCombate();
		if (telaRelatorio != null) {
			telaRelatorio.desativar();
			panel.remove(telaRelatorio);
			telaRelatorio = null;
		}
		if (telaRecrutamento != null) {
			telaRecrutamento.desativar();
			panel.remove(telaRecrutamento);
			telaRecrutamento = null;
		}
		if (telaResolucaoRumor != null) {
			telaResolucaoRumor.desativar();
			panel.remove(telaResolucaoRumor);
			telaResolucaoRumor = null;
		}
		telaResolucaoMissao = comNotificador(new TelaResolucaoMissao(estado.catalogo(),
				this::enviarEvento, estado.controlador(), this::voltarAoTabuleiro));
		superficie.pararAnimacao();
		if (componenteTabuleiro.getParent() == panel) {
			panel.remove(componenteTabuleiro);
		}
		panel.add(telaResolucaoMissao, BorderLayout.CENTER);
		telaResolucaoMissao.iniciar(estado.ultimoEstadoPartida(), missao);
		panel.revalidate();
		panel.repaint();
		statusLabel.setText(telaResolucaoMissao.statusRodape());
		definirTelaAjuda(AjudaContextual.Tela.RESOLUCAO_MISSAO);
		enviarComandoResolverMissao(missao);
	}

	private void enviarComandoResolverMissao(ObjetoApresentacao missao) {
		String conclusao = missao.getString("conclusao").orElse("").trim().toUpperCase(Locale.ROOT);
		String missaoId = missao.getString("id").orElse("");
		int postos = missao.getNumber("postosEstabelecidos").map(BigDecimal::intValue).orElse(0);
		int necessarios = missao.getNumber("postosNecessarios").map(BigDecimal::intValue).orElse(0);
		String operacao = PrevisaoMissao.operacaoPorto(conclusao, postos, necessarios);
		AcoesPanel acoes = estado.acoesPanel();
		if (acoes != null) {
			acoes.acionarResolverMissaoMenu(conclusao, missaoId, operacao);
			return;
		}
		if (PrevisaoMissao.usaRastrearNoMar(conclusao)) {
			enviarEventoMenu(new EventoJogo.Rastrear(null));
		} else {
			enviarEventoMenu(new EventoJogo.Missao(operacao, missaoId));
		}
	}

	void abrirTelaRecrutamento() {
		fecharTelaResumoInicioTurno();
		if (telaRecrutamento != null) {
			telaRecrutamento.desativar();
			panel.remove(telaRecrutamento);
		}
		if (telaRelatorio != null) {
			telaRelatorio.desativar();
			panel.remove(telaRelatorio);
			telaRelatorio = null;
		}
		if (telaComercio != null) {
			telaComercio.desativar();
			panel.remove(telaComercio);
			telaComercio = null;
		}
		if (telaAtaque != null) {
			telaAtaque.desativar();
			panel.remove(telaAtaque);
			telaAtaque = null;
		}
		descartarTelaCombate();
		if (telaResolucaoRumor != null) {
			telaResolucaoRumor.desativar();
			panel.remove(telaResolucaoRumor);
			telaResolucaoRumor = null;
		}
		if (telaResolucaoMissao != null) {
			telaResolucaoMissao.desativar();
			panel.remove(telaResolucaoMissao);
			telaResolucaoMissao = null;
		}
		telaRecrutamento = comNotificador(new TelaRecrutamentoTripulacao(estado.catalogo(),
				enviadorTela(), estado.controlador(), this::voltarAoTabuleiro));
		superficie.pararAnimacao();
		if (componenteTabuleiro.getParent() == panel) {
			panel.remove(componenteTabuleiro);
		}
		panel.add(telaRecrutamento, BorderLayout.CENTER);
		telaRecrutamento.iniciar(estado.ultimoEstadoPartida());
		panel.revalidate();
		panel.repaint();
		statusLabel.setText(telaRecrutamento.statusRodape());
		definirTelaAjuda(AjudaContextual.Tela.RECRUTAMENTO);
	}

	private TelaRecrutamentoTripulacao.Enviador enviadorTela() {
		AcoesPanel acoes = estado.acoesPanel();
		if (acoes != null) {
			return acoes::enviarComandoDireto;
		}
		return this::enviarEvento;
	}

	void abrirTelaCompra() {
		mostrarTelaComercio(comNotificador(new TelaCompraMercadoria(estado.catalogo(),
				this::enviarEvento, estado.controlador(), this::voltarAoTabuleiro)));
		definirTelaAjuda(AjudaContextual.Tela.COMPRA);
	}

	void abrirTelaVenda() {
		ModeloPartida partidaAtual = estado.ultimoEstadoPartida();
		if (partidaAtual == null || !TelaVendaMercadoria.temMercadoriaParaVender(partidaAtual.documento())) {
			mostrarAvisoStatus("Porão vazio — não há mercadorias para vender neste porto.");
			return;
		}
		mostrarTelaComercio(comNotificador(new TelaVendaMercadoria(estado.catalogo(),
				this::enviarEvento, estado.controlador(), this::voltarAoTabuleiro)));
		definirTelaAjuda(AjudaContextual.Tela.VENDA);
	}

	void abrirTelaEstaleiro() {
		mostrarTelaComercio(comNotificador(new TelaEstaleiro(estado.catalogo(),
				this::enviarEvento, estado.controlador(), this::voltarAoTabuleiro)));
		definirTelaAjuda(AjudaContextual.Tela.ESTALEIRO);
	}

	void abrirTelaObterRumor() {
		mostrarTelaComercio(comNotificador(new TelaObterRumor(estado.catalogo(), enviadorTela(),
				estado.controlador(), this::voltarAoTabuleiro)));
		definirTelaAjuda(AjudaContextual.Tela.OBTER_RUMOR);
	}

	void abrirTelaEnterrarOuro() {
		mostrarTelaComercio(comNotificador(new TelaEnterrarOuro(estado.catalogo(), enviadorTela(),
				estado.controlador(), this::voltarAoTabuleiro)));
		definirTelaAjuda(AjudaContextual.Tela.ENTERRAR_OURO);
	}

	private void mostrarTelaComercio(TelaComercioPorto tela) {
		if (tela == null) {
			return;
		}
		fecharTelaResumoInicioTurno();
		if (telaComercio != null) {
			telaComercio.desativar();
			panel.remove(telaComercio);
		}
		if (telaAtaque != null) {
			telaAtaque.desativar();
			panel.remove(telaAtaque);
			telaAtaque = null;
		}
		descartarTelaCombate();
		if (telaRelatorio != null) {
			telaRelatorio.desativar();
			panel.remove(telaRelatorio);
			telaRelatorio = null;
		}
		if (telaRecrutamento != null) {
			telaRecrutamento.desativar();
			panel.remove(telaRecrutamento);
			telaRecrutamento = null;
		}
		if (telaResolucaoRumor != null) {
			telaResolucaoRumor.desativar();
			panel.remove(telaResolucaoRumor);
			telaResolucaoRumor = null;
		}
		if (telaResolucaoMissao != null) {
			telaResolucaoMissao.desativar();
			panel.remove(telaResolucaoMissao);
			telaResolucaoMissao = null;
		}
		telaComercio = tela;
		superficie.pararAnimacao();
		if (componenteTabuleiro.getParent() == panel) {
			panel.remove(componenteTabuleiro);
		}
		panel.add(telaComercio, BorderLayout.CENTER);
		telaComercio.iniciar(estado.ultimoEstadoPartida());
		panel.revalidate();
		panel.repaint();
		statusLabel.setText(telaComercio.statusRodape());
	}

	private void abrirTelaFimDeJogo(ModeloPartida payload) {
		fecharTelasDedicadas();
		if (telaFimDeJogo != null) {
			panel.remove(telaFimDeJogo);
		}
		telaFimDeJogo = new TelaFimDeJogo(this::voltarAoTabuleiro);
		telaFimDeJogo.atualizar(payload);
		superficie.pararAnimacao();
		if (componenteTabuleiro.getParent() == panel) {
			panel.remove(componenteTabuleiro);
		}
		panel.add(telaFimDeJogo, BorderLayout.CENTER);
		panel.revalidate();
		panel.repaint();
		statusLabel.setText("Fim de jogo");
	}

	void voltarAoTabuleiro() {
		if (telaRolagemDados != null) {
			panel.remove(telaRolagemDados);
			telaRolagemDados = null;
		}
		if (telaAnteriorRolagemDados != null) {
			if (telaAnteriorRolagemDados.getParent() == panel) {
				panel.remove(telaAnteriorRolagemDados);
			}
			telaAnteriorRolagemDados = null;
		}
		if (telaFimDeJogo != null) {
			panel.remove(telaFimDeJogo);
			telaFimDeJogo = null;
		}
		if (telaResolucaoGloria != null) {
			telaResolucaoGloria.desativar();
			panel.remove(telaResolucaoGloria);
			telaResolucaoGloria = null;
		}
		TelaComercioPorto comercio = telaComercio;
		telaComercio = null;
		TelaAtaqueMercante ataque = telaAtaque;
		telaAtaque = null;
		TelaCombate combate = telaCombate;
		telaCombate = null;
		TelaRelatorioMissao relatorio = telaRelatorio;
		telaRelatorio = null;
		TelaRecrutamentoTripulacao recrutamento = telaRecrutamento;
		telaRecrutamento = null;
		TelaResolucaoRumor resolucaoRumor = telaResolucaoRumor;
		telaResolucaoRumor = null;
		TelaResolucaoMissao resolucaoMissao = telaResolucaoMissao;
		telaResolucaoMissao = null;
		TelaResumoInicioTurno resumo = telaResumoInicioTurno;
		telaResumoInicioTurno = null;
		if (resumo != null) {
			resumo.desativar();
			panel.remove(resumo);
		}
		TelaFeedbackEvento feedback = telaFeedbackEvento;
		telaFeedbackEvento = null;
		if (feedback != null) {
			feedback.desativar();
			panel.remove(feedback);
		}
		TelaSelecaoCapitaes selecaoCapitaes = telaSelecaoCapitaes;
		telaSelecaoCapitaes = null;
		if (selecaoCapitaes != null) {
			selecaoCapitaes.desativar();
			panel.remove(selecaoCapitaes);
		}
		TelaDraft draft = telaDraft;
		telaDraft = null;
		if (draft != null) {
			draft.desativar();
			panel.remove(draft);
		}
		TelaSelecaoEvento selecaoEvento = telaSelecaoEvento;
		telaSelecaoEvento = null;
		if (selecaoEvento != null) {
			panel.remove(selecaoEvento);
		}
		if (resolucaoMissao != null) {
			resolucaoMissao.desativar();
			panel.remove(resolucaoMissao);
		}
		if (resolucaoRumor != null) {
			resolucaoRumor.desativar();
			panel.remove(resolucaoRumor);
		}
		if (recrutamento != null) {
			recrutamento.desativar();
			panel.remove(recrutamento);
		}
		if (relatorio != null) {
			relatorio.desativar();
			panel.remove(relatorio);
		}
		if (ataque != null) {
			String id = ataque.decisaoIdAtual();
			if (!id.isBlank()) {
				fluxoJogo.ocultarAtaqueMercante(id);
			}
			ataque.desativar();
			panel.remove(ataque);
		}
		if (combate != null) {
			combate.desativar();
			panel.remove(combate);
		}
		if (comercio != null) {
			comercio.desativar();
			panel.remove(comercio);
		}
		if (componenteTabuleiro.getParent() != panel) {
			panel.add(componenteTabuleiro, BorderLayout.CENTER);
		}
		superficie.iniciarAnimacao();
		statusLabel.setText(estado.ultimoEstadoPartida() == null ? STATUS_SEM_PARTIDA : STATUS_PADRAO);
		panel.revalidate();
		panel.repaint();
		definirTelaAjuda(AjudaContextual.Tela.TABULEIRO);
		apresentarDecisaoReativa(estado.ultimoEstadoPartida());
	}

	private void fecharTelasDedicadas() {
		if (telaResolucaoGloria != null) {
			telaResolucaoGloria.desativar();
			panel.remove(telaResolucaoGloria);
			telaResolucaoGloria = null;
		}
		if (telaComercio != null) {
			telaComercio.desativar();
			panel.remove(telaComercio);
			telaComercio = null;
		}
		if (telaAtaque != null) {
			telaAtaque.desativar();
			panel.remove(telaAtaque);
			telaAtaque = null;
		}
		descartarTelaCombate();
		if (telaRelatorio != null) {
			telaRelatorio.desativar();
			panel.remove(telaRelatorio);
			telaRelatorio = null;
		}
		if (telaRecrutamento != null) {
			telaRecrutamento.desativar();
			panel.remove(telaRecrutamento);
			telaRecrutamento = null;
		}
		if (telaResolucaoRumor != null) {
			telaResolucaoRumor.desativar();
			panel.remove(telaResolucaoRumor);
			telaResolucaoRumor = null;
		}
		if (telaResolucaoMissao != null) {
			telaResolucaoMissao.desativar();
			panel.remove(telaResolucaoMissao);
			telaResolucaoMissao = null;
		}
		if (telaResumoInicioTurno != null) {
			telaResumoInicioTurno.desativar();
			panel.remove(telaResumoInicioTurno);
			telaResumoInicioTurno = null;
		}
		if (telaFeedbackEvento != null) {
			telaFeedbackEvento.desativar();
			panel.remove(telaFeedbackEvento);
			telaFeedbackEvento = null;
		}
		if (telaSelecaoCapitaes != null) {
			telaSelecaoCapitaes.desativar();
			panel.remove(telaSelecaoCapitaes);
			telaSelecaoCapitaes = null;
		}
		if (telaSelecaoEvento != null) {
			panel.remove(telaSelecaoEvento);
			telaSelecaoEvento = null;
		}
		if (telaComercio == null && telaAtaque == null && telaCombate == null
				&& telaRelatorio == null && telaRecrutamento == null
				&& telaResolucaoRumor == null && telaResolucaoMissao == null
				&& telaResumoInicioTurno == null && telaFeedbackEvento == null
				&& telaSelecaoCapitaes == null
				&& componenteTabuleiro.getParent() != panel) {
			panel.add(componenteTabuleiro, BorderLayout.CENTER);
		}
		panel.revalidate();
		panel.repaint();
		definirTelaAjuda(AjudaContextual.Tela.TABULEIRO);
	}

	TelaComercioPorto telaComercio() {
		return telaComercio;
	}

	TelaAtaqueMercante telaAtaque() {
		return telaAtaque;
	}

	TelaCombate telaCombate() {
		return telaCombate;
	}

	TelaRelatorioMissao telaRelatorio() {
		return telaRelatorio;
	}

	TelaRecrutamentoTripulacao telaRecrutamento() {
		return telaRecrutamento;
	}

	TelaResolucaoRumor telaRumor() {
		return telaResolucaoRumor;
	}

	TelaResolucaoMissao telaMissao() {
		return telaResolucaoMissao;
	}

	TelaResumoInicioTurno telaResumo() {
		return telaResumoInicioTurno;
	}

	TelaFeedbackEvento telaFeedbackEvento() {
		return telaFeedbackEvento;
	}

	TelaRolagemDados telaRolagemDados() {
		return telaRolagemDados;
	}

	TelaSelecaoCapitaes telaSelecaoCapitaes() {
		return telaSelecaoCapitaes;
	}

	TelaDraft telaDraft() {
		return telaDraft;
	}

	TelaSelecaoEvento telaSelecaoEvento() {
		return telaSelecaoEvento;
	}

	void abrirModalAcaoPorto(String atividade) {
		if (GraphicsEnvironment.isHeadless()) {
			log.debug("Modal de ação de porto não aberta em ambiente headless: {}", atividade);
			return;
		}
		Window owner = SwingUtilities.getWindowAncestor(panel);
		DialogoAcaoPorto dialogo = new DialogoAcaoPorto(owner, estado.catalogo(), estado, atividade);
		dialogo.painel().definirNotificador(estado.notificador());
		dialogo.setVisible(true);
	}

	private void enviarEvento(EventoJogo evento) throws java.io.IOException {
		if (evento == null) {
			return;
		}
		estado.controlador().despachar(evento);
	}

	private void enviarEventoMenu(EventoJogo evento) {
		try {
			enviarEvento(evento);
		} catch (java.io.IOException e) {
			log.debug("Falha ao enviar comando do menu flutuante", e);
		}
	}

	@OnHide
	public void onHide() {
		cancelarRota();
		estado.definirTelaJogoVisivel(false);
		estado.definirAbridorResolucaoRumor(null);
		estado.definirAbridorResolucaoGloria(null);
		estado.definirAbridorResolucaoMissao(null);
		estado.definirAbridorObterRumor(null);
		fecharTelasDedicadas();
		superficie.fecharMenuAcoes();
		superficie.fecharMenuZona();
		superficie.pararAnimacao();
		pararOuvinte();
		acoesController.onHide();
		log.debug("Tela Mermar oculta; animação do tabuleiro parada");
	}

	@OnDispose
	public void onDispose() {
		descartado = true;
		executorCarregamento.shutdownNow();
		cancelarRota();
		estado.definirTelaJogoVisivel(false);
		estado.definirAbridorResolucaoRumor(null);
		estado.definirAbridorResolucaoGloria(null);
		estado.definirAbridorResolucaoMissao(null);
		estado.definirAbridorObterRumor(null);
		fecharTelasDedicadas();
		superficie.fecharMenuAcoes();
		superficie.fecharMenuZona();
		pararOuvinte();
		superficie.pararAnimacao();
		superficie.liberarRecursos();
		acoesController.onDispose();
		log.debug("Tela Mermar descartada; recursos do tabuleiro liberados");
	}
}
