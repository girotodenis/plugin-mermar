package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.BiPredicate;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.Scrollable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonNumber;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonString;
import com.dsg.nexusmod.json.JsonValue;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.DetalhesCarta;
import com.dsg.nexusmod.mermar.dominio.Especialista;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.SessaoRede;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Painel de ações jogáveis: envia comandos autorizados ao servidor da sala e
 * exibe o retorno. Fluxos de turno, porto, decisões pendentes e saque ficam em
 * abas separadas para caber na janela principal sem ocultar o tabuleiro.
 */
final class AcoesPanel extends JPanel implements Notificavel {

	private static final long serialVersionUID = 1L;

	@FunctionalInterface
	interface Enviador {
		void enviar(JsonObject comando) throws IOException;
	}

	private record Opcao(String id, String rotulo, String mercadoria) implements TokensCarga.ItemCarga {

		Opcao(String id, String rotulo) {
			this(id, rotulo, "");
		}

		@Override
		public String toString() {
			return rotulo;
		}
	}

	private final transient Enviador enviador;
	private final Catalogo catalogo;
	private final Color corNormal;
	private final CartasJogadorPanel cartasJogador;
	private transient Notificador notificador = new Notificador();

	private final JLabel feedbackLabel = new JLabel("Ações de jogo aparecem aqui quando a partida começar.");
	private final JLabel turnoLabel = new JLabel("Aguardando início da partida.");
	private final JTabbedPane abasPrincipais = new AbasMermar();
	private final JTabbedPane abas = new AbasMermar();
	private final InformacoesPanel informacoesPanel;
	private final DemandasPanel demandasPanel;
	private final AjudaPanel ajudaPanel = new AjudaPanel();
	private AjudaContextual.Tela telaAtiva = AjudaContextual.Tela.TABULEIRO;
	private AjudaContextual.FocoMenu focoAjudaMenu = AjudaContextual.FocoMenu.nenhum();
	private final JPanel areaInferior = new JPanel();

	private final JComboBox<Opcao> zonaCombo = new JComboBox<>();
	private final JComboBox<Opcao> portoCombo = new JComboBox<>();
	private final JButton moverButton = new JButton("Mover");
	private final JComboBox<Opcao> alvoCombo = new JComboBox<>();
	private final JButton rastrearButton = new JButton("Rastrear");
	private final JButton investigarRumorMarButton = new JButton("Investigar rumor (mar)");
	private final JButton passarButton = new JButton("Passar");
	private final JButton declararButton = new JButton("Declarar vitória");
	private final JButton aposentarButton = new JButton("Aposentar");
	private final JComboBox<Opcao> gloriaCombo = new JComboBox<>();
	private final JButton usarGloriaButton = new JButton("Usar carta");
	private final JTextField ouroField = new JTextField("10", 4);
	private final JButton enterrarButton = new JButton("Enterrar ouro");

	private final JLabel decisaoStatusLabel = new JLabel("Nenhuma decisão pendente.");
	private final JTextArea decisaoDescricaoArea = new JTextArea(2, 40);
	private final JComboBox<Opcao> decisaoOpcoesCombo = new JComboBox<>();
	private final DefaultListModel<Opcao> decisaoDadosModel = new DefaultListModel<>();
	private final JList<Opcao> decisaoDadosList = new JList<>(decisaoDadosModel);
	private final JButton responderDecisaoButton = new JButton("Responder decisão");

	private final JLabel portoStatusLabel = new JLabel("Ação de porto não iniciada.");
	private final JButton abrirPortoButton = new JButton("Abrir ação de porto");
	private final JTabbedPane portoAbas = new AbasMermar();
	private final DefaultListModel<Opcao> cargoModel = new DefaultListModel<>();
	private final JList<Opcao> cargoList = new JList<>(cargoModel);
	private final JButton venderButton = new JButton("Vender selecionadas");
	private final DefaultListModel<Opcao> ofertaModel = new DefaultListModel<>();
	private final JList<Opcao> ofertaList = new JList<>(ofertaModel);
	private final JButton consultarButton = new JButton("Consultar oferta");
	private final JButton comprarButton = new JButton("Comprar selecionadas");
	private final JComboBox<String> servicoCombo = new JComboBox<>(new String[] {
			AcaoPorto.SERVICO_COMPRAR_NAVIO, AcaoPorto.SERVICO_REPARAR,
			AcaoPorto.SERVICO_MODIFICACAO, AcaoPorto.SERVICO_REATIVAR_CASCO,
			AcaoPorto.SERVICO_ARMA_ESPECIAL });
	private final JComboBox<Opcao> navioCombo = new JComboBox<>();
	private final JComboBox<Opcao> localCombo = new JComboBox<>();
	private final JTextField pontosField = new JTextField(4);
	private final JComboBox<Opcao> armaCombo = new JComboBox<>();
	private final JComboBox<String> operacaoArmaCombo = new JComboBox<>(new String[] { "COMPRAR", "VENDER" });
	private final JButton estaleiroButton = new JButton("Executar estaleiro");
	private final JTextField tripulantesField = new JTextField(4);
	private final JButton recrutarButton = new JButton("Recrutar");
	private final JComboBox<Opcao> missaoCombo = new JComboBox<>();
	private final JComboBox<String> operacaoMissaoCombo = new JComboBox<>(new String[] { "REIVINDICAR" });
	private final JButton missaoButton = new JButton("Executar missão");
	private final JButton rumorButton = new JButton("Obter rumor");
	private final JButton investigarRumorPortoButton = new JButton("Investigar rumor (porto)");
	private final JComboBox<Opcao> especialistaCombo = new JComboBox<>();
	private final JButton especialistaButton = new JButton("Contratar especialista");
	private final JTextField enterrarQtdField = new JTextField("10", 4);

	private final JTextArea saqueInfoArea = new JTextArea(3, 40);
	private final JButton saquearTudoButton = new JButton("Saquear tudo");
	private final JButton capturarNavioButton = new JButton("Capturar navio");
	private final JButton ignorarSaqueButton = new JButton("Ignorar saque");
	private final JTextField saqueOuroField = new JTextField("0", 5);
	private final DefaultListModel<Opcao> saqueCargasModel = new DefaultListModel<>();
	private final JList<Opcao> saqueCargasList = new JList<>(saqueCargasModel);
	private final DefaultListModel<Opcao> saqueCartasModel = new DefaultListModel<>();
	private final JList<Opcao> saqueCartasList = new JList<>(saqueCartasModel);
	private final DefaultListModel<Opcao> saqueArmasModel = new DefaultListModel<>();
	private final JList<Opcao> saqueArmasList = new JList<>(saqueArmasModel);
	private final DefaultListModel<Opcao> saqueEspecialistasModel = new DefaultListModel<>();
	private final JList<Opcao> saqueEspecialistasList = new JList<>(saqueEspecialistasModel);
	private final JCheckBox saqueRumorCheck = new JCheckBox("Rumor");
	private final JCheckBox saqueCapturarCheck = new JCheckBox("Capturar navio");
	private final JButton aplicarSelecaoSaqueButton = new JButton("Aplicar seleção");

	private JsonObject payload = JsonObject.empty();
	private JsonObject publica = JsonObject.empty();
	private JsonObject privada = JsonObject.empty();
	private String meuId = "";
	private boolean meuTurno;
	private int acoesRestantes;
	private boolean modoTeste;
	private boolean sessaoPortoAtiva;
	private boolean encerrada;
	private boolean portoAberto;
	private boolean decisaoMinha;
	private boolean saqueDisponivel;
	private boolean escolhaNavioPendente;
	private boolean preparacaoRevelada;
	private String ultimaZonaSelecionada = "";
	private boolean atualizando;
	private Consumer<String> aoResolverRumor;
	private Consumer<String> aoResolverGloria;
	private Runnable aoObterRumor;
	private Runnable aoEnterrarOuro;
	private boolean perdaoEmEnvio;
	private String eventoPerdaoEmEnvio = "";
	private BiPredicate<String, Integer> confirmarPerdao = (nacao, custo) -> JOptionPane.showConfirmDialog(this,
			"Pagar " + custo + " ouros para remover a recompensa da "
					+ RecompensasPublicas.rotuloNacao(nacao) + "?\nEsta oportunidade só pode ser usada uma vez.",
			"Confirmar perdão", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;

	void definirConfirmacaoPerdao(BiPredicate<String, Integer> confirmacao) {
		this.confirmarPerdao = java.util.Objects.requireNonNull(confirmacao);
	}

	@Override
	public void definirNotificador(Notificador notificador) {
		this.notificador = notificador == null ? new Notificador() : notificador;
	}

	void definirAoResolverRumor(Consumer<String> callback) {
		this.aoResolverRumor = callback;
	}

	void definirAoResolverGloria(Consumer<String> callback) {
		this.aoResolverGloria = callback;
	}

	void definirAoResolverMissao(Runnable callback) {
		cartasJogador.definirAoResolverMissao(callback);
	}

	void definirAoObterRumor(Runnable callback) {
		this.aoObterRumor = callback;
	}

	void definirAoEnterrarOuro(Runnable callback) {
		this.aoEnterrarOuro = callback;
	}

	AcoesPanel(SessaoRede sessao) {
		this(sessao, CatalogoXml.carregar());
	}

	AcoesPanel(SessaoRede sessao, Catalogo catalogo) {
		this(sessao == null ? null : comando -> sessao.enviarComando(comando), catalogo);
	}

	AcoesPanel(Enviador enviador) {
		this(enviador, CatalogoXml.carregar());
	}

	AcoesPanel(Enviador enviador, Catalogo catalogo) {
		this.enviador = enviador;
		this.catalogo = catalogo == null ? CatalogoXml.carregar() : catalogo;
		this.informacoesPanel = new InformacoesPanel(this.catalogo);
		this.demandasPanel = new DemandasPanel(this.catalogo);
		this.cartasJogador = new CartasJogadorPanel(this.catalogo, this::enviarEscolhaNavio);
		this.cartasJogador.definirAoPagarPerdao(this::confirmarPerdao);
		this.cartasJogador.definirAoEnviarTeste(comando -> enviar(comando, "Adicionar carta (modo teste)"));
		setLayout(new BorderLayout(4, 4));
		setOpaque(false);
		setBorder(BorderFactory.createEmptyBorder(2, 8, 6, 8));
		feedbackLabel.setForeground(EstiloComercioPorto.CREME);
		feedbackLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11f));
		corNormal = feedbackLabel.getForeground();
		feedbackLabel.setBorder(BorderFactory.createEmptyBorder(0, 2, 2, 2));
		JPanel topo = new JPanel();
		topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
		topo.setOpaque(false);
		cartasJogador.setAlignmentX(Component.LEFT_ALIGNMENT);
		topo.add(cartasJogador);
		topo.add(Box.createVerticalStrut(4));
		feedbackLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		topo.add(feedbackLabel);
		add(topo, BorderLayout.NORTH);
		zonaCombo.setName("zonaCombo");
		portoCombo.setName("portoCombo");
		alvoCombo.setName("alvoCombo");
		gloriaCombo.setName("gloriaCombo");
		decisaoOpcoesCombo.setName("decisaoOpcoesCombo");
		decisaoDadosList.setName("decisaoDadosList");
		armaCombo.setName("armaCombo");
		operacaoArmaCombo.setName("operacaoArmaCombo");
		servicoCombo.setName("servicoCombo");
		especialistaCombo.setName("especialistaCombo");
		cargoList.setName("cargoList");
		ofertaList.setName("ofertaList");
		cargoList.setCellRenderer(TokensCarga.criarRenderer());
		ofertaList.setCellRenderer(TokensCarga.criarRenderer());
		missaoCombo.setName("missaoCombo");
		operacaoMissaoCombo.setName("operacaoMissaoCombo");
		saqueOuroField.setName("saqueOuroField");
		saqueCargasList.setName("saqueCargasList");
		saqueCartasList.setName("saqueCartasList");
		saqueArmasList.setName("saqueArmasList");
		saqueEspecialistasList.setName("saqueEspecialistasList");
		saqueRumorCheck.setName("saqueRumorCheck");
		saqueCapturarCheck.setName("saqueCapturarCheck");

		abas.addTab("Turno", rolagemAba(criarAbaTurno()));
		abas.addTab("Porto", rolagemAba(criarAbaPorto()));
		abas.addTab("Decisão", rolagemAba(criarAbaDecisao()));
		abas.addTab("Saque", rolagemAba(criarAbaSaque()));
		areaInferior.setOpaque(false);
		areaInferior.setLayout(new BoxLayout(areaInferior, BoxLayout.Y_AXIS));
		JPanel painelZona = criarPainelZona();
		painelZona.setAlignmentX(Component.LEFT_ALIGNMENT);
		areaInferior.add(painelZona);
		JPanel painelAcoes = criarPainelAcoes();
		painelAcoes.setAlignmentX(Component.LEFT_ALIGNMENT);
		painelAcoes.setVisible(false);
		areaInferior.add(painelAcoes);
		JPanel abaJogador = new PainelJogador();
		abaJogador.add(topo, BorderLayout.NORTH);
		abaJogador.add(areaInferior, BorderLayout.CENTER);
		abasPrincipais.addTab("Jogador", rolagemAba(abaJogador));
		abasPrincipais.addTab("Partida", rolagemAba(informacoesPanel));
		abasPrincipais.addTab("Demanda", rolagemAba(demandasPanel));
		abasPrincipais.addTab("Ajuda", rolagemAba(ajudaPanel));
		abasPrincipais.addChangeListener(evento -> {
			if (!atualizando) {
				atualizarAjuda();
			}
		});
		portoAbas.addChangeListener(evento -> {
			if (!atualizando) {
				atualizarAjuda();
			}
		});
		aplicarTemaControles(abas);
		JPanel conteudo = new JPanel(new BorderLayout(0, 2));
		conteudo.setOpaque(false);
		conteudo.add(new PlacaTitulo("AÇÕES DA PARTIDA"), BorderLayout.NORTH);
		conteudo.add(abasPrincipais, BorderLayout.CENTER);
		add(conteudo, BorderLayout.CENTER);
		conectarEventos();
		atualizarArmas();
		habilitarControles();
		atualizarAjuda();
	}

	private JPanel criarPainelZona() {
		JPanel painelZona = new JPanel(new BorderLayout());
		painelZona.setOpaque(false);
		JComponent cartaoZona = cartasJogador.cartaoZona();
		painelZona.add(cartaoZona, BorderLayout.NORTH);
		return painelZona;
	}

	private JPanel criarPainelAcoes() {
		JPanel barra = new JPanel(new BorderLayout());
		barra.setOpaque(false);
		JLabel titulo = new JLabel("Ações da partida");
		titulo.setFont(EstiloComercioPorto.fonte(Font.BOLD, 12f));
		titulo.setForeground(EstiloComercioPorto.OURO_CLARO);
		barra.add(titulo, BorderLayout.WEST);
		JPanel painelAcoes = new JPanel(new BorderLayout(0, 4));
		painelAcoes.setOpaque(false);
		painelAcoes.add(barra, BorderLayout.NORTH);
		painelAcoes.add(abas, BorderLayout.CENTER);
		return painelAcoes;
	}

	void definirAbrirMenuAcoes(Runnable callback) {
		cartasJogador.definirAoAbrirMenuAcoes(callback);
	}

	void definirAbrirMenuZona(Consumer<String> callback) {
		cartasJogador.definirAoAbrirMenuZona(callback);
	}

	String zonaIdAtual() {
		return cartasJogador.zonaIdAtual();
	}

	void definirTelaAtiva(AjudaContextual.Tela tela) {
		AjudaContextual.Tela normalizada = tela == null ? AjudaContextual.Tela.TABULEIRO : tela;
		if (normalizada == telaAtiva) {
			return;
		}
		telaAtiva = normalizada;
		atualizarAjuda();
	}

	AjudaPanel ajudaPanel() {
		return ajudaPanel;
	}

	void definirFocoAjudaMenu(AjudaContextual.FocoMenu foco) {
		AjudaContextual.FocoMenu normalizado = foco == null ? AjudaContextual.FocoMenu.nenhum() : foco;
		if (normalizado.equals(focoAjudaMenu)) {
			return;
		}
		focoAjudaMenu = normalizado;
		atualizarAjuda();
	}

	private void atualizarAjuda() {
		AjudaContextual.Contexto contexto = contextoAjuda();
		ajudaPanel.atualizar(focoAjudaMenu.vazio()
				? AjudaContextual.para(contexto)
				: AjudaContextual.paraFocoMenu(focoAjudaMenu, contexto));
	}

	private AjudaContextual.Contexto contextoAjuda() {
		JsonObject preparacao = payload.getObject("preparacao").orElse(JsonObject.empty());
		JsonObject prepPublica = preparacao.getObject("publica").orElse(JsonObject.empty());
		JsonObject prepPrivada = preparacao.getObject("privada").orElse(JsonObject.empty());
		boolean modoLote = "LOTE_ESCOLHA".equals(prepPublica.getString("modoCapitaes").orElse(""));
		String decisaoPreparacao = prepPrivada.getObject("decisaoPendente")
				.flatMap(decisao -> decisao.getString("id")).orElse("");
		boolean escolhaCapitaoPendente = !preparacaoRevelada && modoLote
				&& Preparacao.ID_DECISAO_ESCOLHER_CAPITAO_NAVIO.equals(decisaoPreparacao);
		boolean sucessaoPendente = privada.getObject("sucessaoPendente")
				.flatMap(sucessao -> sucessao.getBoolean("escolhaPendente")).orElse(false);
		boolean turnoAtivo = !encerrada && !meuId.isBlank()
				&& meuId.equals(publica.getString("jogadorAtivo").orElse(""));
		JsonObject posicao = publica.getObject("posicoes")
				.flatMap(posicoes -> posicoes.getObject(meuId)).orElse(null);
		String zona = posicao == null ? "" : posicao.getString("zona").orElse("");
		String porto = posicao == null ? "" : posicao.getString("porto").orElse("");
		JsonObject portoDados = privada.getObject("porto").orElse(null);
		if (porto.isBlank() && portoDados != null) {
			porto = portoDados.getString("porto").orElse("");
		}
		List<String> atividades = new ArrayList<>();
		if (portoDados != null) {
			for (JsonValue valor : portoDados.getArray("atividadesUtilizadas").orElse(JsonArray.empty()).values()) {
				String texto = String.valueOf(valor.toJavaObject());
				if (texto != null && !texto.isBlank() && !"null".equals(texto)) {
					atividades.add(texto);
				}
			}
		}
		JsonObject decisao = payload.getObject("decisaoPendente")
				.orElseGet(() -> privada.getObject("decisaoPendente").orElse(JsonObject.empty()));
		AjudaContextual.EstadoPreparacao estadoPreparacao = new AjudaContextual.EstadoPreparacao(
				!preparacao.isEmpty(), preparacaoRevelada, modoLote, escolhaCapitaoPendente,
				escolhaNavioPendente, sucessaoPendente);
		AjudaContextual.EstadoPorto estadoPorto = new AjudaContextual.EstadoPorto(
				emPorto(), portoAberto, portoAberto ? portoAbas.getSelectedIndex() : -1,
				publica.getBoolean("acaoPortoUtilizada").orElse(false),
				portoDados != null && portoDados.getBoolean("vendasBloqueadas").orElse(false),
				portoDados != null && portoDados.getBoolean("compraEmAndamento").orElse(false),
				atividades, zona, porto);
		return new AjudaContextual.Contexto(
				enviador == null, meuId.isBlank() || payload.isEmpty(), encerrada, telaAtiva,
				estadoPreparacao, decisaoMinha, decisao.getString("id").orElse(""),
				decisao.getString("descricao").orElse(""), saqueDisponivel,
				payload.getString("aguardandoJogador").orElse(""), meuTurno, turnoAtivo, acoesRestantes,
				estadoPorto, publica.getString("jogadorAtivo").orElse(""));
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = EstiloComercioPorto.preparar(g);
		EstiloComercioPorto.pintarFundoMadeira(g2, getWidth(), getHeight());
		g2.dispose();
	}

	private static final class PlacaTitulo extends JComponent {

		private static final long serialVersionUID = 1L;
		private final String texto;

		PlacaTitulo(String texto) {
			this.texto = texto;
			setOpaque(false);
			setPreferredSize(new Dimension(240, 46));
			setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
			setAlignmentX(Component.LEFT_ALIGNMENT);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			EstiloComercioPorto.pintarPlacaTitulo(g2, getWidth() / 2, 2, texto, 17f);
			g2.dispose();
		}
	}

	private static void aplicarTemaControles(Component raiz) {
		if (raiz instanceof JComponent componente) {
			aplicarEstiloControle(componente);
		}
		if (raiz instanceof java.awt.Container container) {
			for (Component filho : container.getComponents()) {
				aplicarTemaControles(filho);
			}
		}
	}

	private static void aplicarEstiloControle(JComponent componente) {
		if (componente instanceof JLabel label) {
			label.setForeground(EstiloComercioPorto.CREME);
		} else if (componente instanceof JButton botao) {
			botao.setFont(EstiloComercioPorto.fonte(Font.BOLD, 11f));
			botao.setForeground(EstiloComercioPorto.CREME);
			botao.setBackground(new Color(0x3A2416));
			botao.setOpaque(true);
			botao.setFocusPainted(false);
			botao.setBorder(BorderFactory.createCompoundBorder(
					BorderFactory.createLineBorder(EstiloComercioPorto.OURO_ESCURO, 1, true),
					BorderFactory.createEmptyBorder(4, 10, 4, 10)));
		} else if (componente instanceof JTextField campo) {
			campo.setBackground(new Color(0x2A1A0F));
			campo.setForeground(EstiloComercioPorto.CREME);
			campo.setCaretColor(EstiloComercioPorto.CREME);
			campo.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 11f));
		} else if (componente instanceof JTextArea area) {
			area.setForeground(EstiloComercioPorto.CREME);
			area.setCaretColor(EstiloComercioPorto.CREME);
		} else if (componente instanceof JComboBox<?> combo) {
			combo.setBackground(new Color(0x2A1A0F));
			combo.setForeground(EstiloComercioPorto.CREME);
			combo.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 11f));
		} else if (componente instanceof JCheckBox caixa) {
			caixa.setForeground(EstiloComercioPorto.CREME);
			caixa.setOpaque(false);
		} else if (componente instanceof JList<?> lista) {
			lista.setBackground(new Color(0x2A1A0F));
			lista.setForeground(EstiloComercioPorto.CREME);
			lista.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 11f));
		}
	}

	private static final class PainelAba extends JPanel implements Scrollable {

		private static final long serialVersionUID = 1L;

		PainelAba() {
			setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
			setOpaque(false);
		}

		@Override
		public Dimension getPreferredScrollableViewportSize() {
			return getPreferredSize();
		}

		@Override
		public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
			return 16;
		}

		@Override
		public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
			return 64;
		}

		@Override
		public boolean getScrollableTracksViewportWidth() {
			return true;
		}

		@Override
		public boolean getScrollableTracksViewportHeight() {
			return false;
		}
	}

	private static JPanel painelVertical() {
		return new PainelAba();
	}

	private static final class PainelJogador extends JPanel implements Scrollable {

		private static final long serialVersionUID = 1L;

		PainelJogador() {
			super(new BorderLayout(4, 4));
			setOpaque(false);
		}

		@Override
		public Dimension getPreferredScrollableViewportSize() {
			return getPreferredSize();
		}

		@Override
		public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
			return 16;
		}

		@Override
		public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
			return 64;
		}

		@Override
		public boolean getScrollableTracksViewportWidth() {
			return true;
		}

		@Override
		public boolean getScrollableTracksViewportHeight() {
			return false;
		}
	}

	private static void adicionarCampo(JPanel pai, String rotulo, JComponent controle) {
		JLabel label = new JLabel(rotulo);
		label.setAlignmentX(Component.LEFT_ALIGNMENT);
		pai.add(label);
		controle.setAlignmentX(Component.LEFT_ALIGNMENT);
		if (controle instanceof JComboBox<?> || controle instanceof JTextField) {
			controle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
		}
		pai.add(controle);
		pai.add(Box.createVerticalStrut(4));
	}

	private static void adicionarVertical(JPanel pai, Component... componentes) {
		for (Component componente : componentes) {
			if (componente instanceof JComponent jc) {
				jc.setAlignmentX(Component.LEFT_ALIGNMENT);
			}
			pai.add(componente);
			pai.add(Box.createVerticalStrut(4));
		}
	}

	private static JScrollPane rolagemAba(Component conteudo) {
		JScrollPane rolagem = new JScrollPane(conteudo);
		rolagem.setBorder(null);
		rolagem.setOpaque(false);
		rolagem.getViewport().setOpaque(false);
		rolagem.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		rolagem.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		rolagem.getVerticalScrollBar().setUnitIncrement(16);
		return rolagem;
	}

	private JPanel criarAbaTurno() {
		JPanel painel = painelVertical();
		adicionarVertical(painel, turnoLabel);

		zonaCombo.setPreferredSize(new Dimension(180, 26));
		adicionarCampo(painel, "Mover para zona:", zonaCombo);
		portoCombo.setPreferredSize(new Dimension(180, 26));
		adicionarCampo(painel, "Porto:", portoCombo);
		adicionarVertical(painel, moverButton);

		alvoCombo.setPreferredSize(new Dimension(180, 26));
		alvoCombo.setToolTipText("Alvos elegíveis na zona atual: jogador no mar, NPC ou ficha de mercador");
		adicionarCampo(painel, "Rastrear alvo:", alvoCombo);
		adicionarVertical(painel, rastrearButton, investigarRumorMarButton);

		passarButton.setToolTipText("Disponível após usar todas as ações (exceto no modo teste)");
		adicionarVertical(painel, passarButton, declararButton, aposentarButton);

		gloriaCombo.setPreferredSize(new Dimension(180, 26));
		adicionarCampo(painel, "Carta de glória:", gloriaCombo);
		adicionarVertical(painel, usarGloriaButton);

		ouroField.setPreferredSize(new Dimension(120, 26));
		adicionarCampo(painel, "Ouro a enterrar:", ouroField);
		adicionarVertical(painel, enterrarButton);
		return painel;
	}

	private JPanel criarAbaDecisao() {
		JPanel painel = painelVertical();
		decisaoDescricaoArea.setEditable(false);
		decisaoDescricaoArea.setLineWrap(true);
		decisaoDescricaoArea.setWrapStyleWord(true);
		decisaoDescricaoArea.setOpaque(false);
		decisaoDescricaoArea.setBorder(null);
		adicionarVertical(painel, decisaoStatusLabel);

		JScrollPane rolagem = new JScrollPane(decisaoDescricaoArea);
		rolagem.setPreferredSize(new Dimension(240, 70));
		rolagem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
		rolagem.setBorder(null);
		adicionarCampo(painel, "Descrição:", rolagem);

		decisaoOpcoesCombo.setPreferredSize(new Dimension(180, 26));
		adicionarCampo(painel, "Opção:", decisaoOpcoesCombo);
		adicionarVertical(painel, responderDecisaoButton);

		decisaoDadosList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
		decisaoDadosList.setVisibleRowCount(3);
		JScrollPane rolagemDados = new JScrollPane(decisaoDadosList);
		rolagemDados.setPreferredSize(new Dimension(240, 70));
		rolagemDados.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
		adicionarCampo(painel, "Dados a repetir (vazio = todos):", rolagemDados);
		return painel;
	}

	private JPanel criarAbaPorto() {
		JPanel painel = painelVertical();
		adicionarVertical(painel, portoStatusLabel, abrirPortoButton);

		JPanel vender = painelVertical();
		cargoList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
		cargoList.setVisibleRowCount(4);
		adicionarCampo(vender, "Carga:", criarListaSaque(cargoList, new Dimension(240, 80)));
		adicionarVertical(vender, venderButton);
		portoAbas.addTab("Vender", rolagemAba(vender));

		JPanel comprar = painelVertical();
		ofertaList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
		ofertaList.setVisibleRowCount(4);
		adicionarCampo(comprar, "Oferta:", criarListaSaque(ofertaList, new Dimension(240, 80)));
		adicionarVertical(comprar, consultarButton, comprarButton);
		portoAbas.addTab("Comprar", rolagemAba(comprar));

		JPanel estaleiro = painelVertical();
		servicoCombo.setPreferredSize(new Dimension(180, 26));
		adicionarCampo(estaleiro, "Serviço:", servicoCombo);
		navioCombo.setPreferredSize(new Dimension(180, 26));
		adicionarCampo(estaleiro, "Navio:", navioCombo);
		localCombo.setPreferredSize(new Dimension(180, 26));
		adicionarCampo(estaleiro, "Local:", localCombo);
		pontosField.setPreferredSize(new Dimension(120, 26));
		adicionarCampo(estaleiro, "Pontos:", pontosField);
		armaCombo.setPreferredSize(new Dimension(180, 26));
		adicionarCampo(estaleiro, "Arma:", armaCombo);
		operacaoArmaCombo.setPreferredSize(new Dimension(180, 26));
		adicionarCampo(estaleiro, "Operação da arma:", operacaoArmaCombo);
		adicionarVertical(estaleiro, estaleiroButton);
		portoAbas.addTab("Estaleiro", rolagemAba(estaleiro));

		JPanel tripulacao = painelVertical();
		tripulantesField.setPreferredSize(new Dimension(120, 26));
		adicionarCampo(tripulacao, "Tripulantes a recrutar:", tripulantesField);
		adicionarVertical(tripulacao, recrutarButton);
		missaoCombo.setPreferredSize(new Dimension(180, 26));
		adicionarCampo(tripulacao, "Missão:", missaoCombo);
		operacaoMissaoCombo.setPreferredSize(new Dimension(180, 26));
		adicionarCampo(tripulacao, "Operação da missão:", operacaoMissaoCombo);
		adicionarVertical(tripulacao, missaoButton, rumorButton, investigarRumorPortoButton);
		portoAbas.addTab("Tripulação/Missão/Rumor", rolagemAba(tripulacao));

		portoAbas.addTab("Especialista/Ouro", rolagemAba(combinacaoEspecialistaOuro()));
		portoAbas.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
		painel.add(portoAbas);
		return painel;
	}

	private JPanel combinacaoEspecialistaOuro() {
		JPanel painel = painelVertical();
		especialistaCombo.setPreferredSize(new Dimension(180, 26));
		adicionarCampo(painel, "Especialista:", especialistaCombo);
		adicionarVertical(painel, especialistaButton);
		enterrarQtdField.setPreferredSize(new Dimension(120, 26));
		adicionarCampo(painel, "Ouro a enterrar no porto de origem:", enterrarQtdField);
		JButton enterrarPortoButton = new JButton("Enterrar no porto");
		enterrarPortoButton.addActionListener(evento -> enviarEnterroPorto());
		adicionarVertical(painel, enterrarPortoButton);
		return painel;
	}

	private JPanel criarAbaSaque() {
		JPanel painel = painelVertical();
		saqueInfoArea.setEditable(false);
		saqueInfoArea.setLineWrap(true);
		saqueInfoArea.setWrapStyleWord(true);
		saqueInfoArea.setOpaque(false);
		saqueInfoArea.setBorder(null);
		JScrollPane rolagem = new JScrollPane(saqueInfoArea);
		rolagem.setPreferredSize(new Dimension(240, 70));
		rolagem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
		rolagem.setBorder(null);
		adicionarVertical(painel, rolagem, saquearTudoButton, capturarNavioButton, ignorarSaqueButton);
		adicionarSelecaoSaque(painel);
		return painel;
	}

	private void adicionarSelecaoSaque(JPanel painel) {
		saqueOuroField.setPreferredSize(new Dimension(120, 26));
		adicionarCampo(painel, "Ouro a saquear:", saqueOuroField);
		adicionarVertical(painel, saqueRumorCheck, saqueCapturarCheck, aplicarSelecaoSaqueButton);
		adicionarCampo(painel, "Cargas:", criarListaSaque(saqueCargasList, new Dimension(240, 64)));
		adicionarCampo(painel, "Cartas:", criarListaSaque(saqueCartasList, new Dimension(240, 64)));
		adicionarCampo(painel, "Armas:", criarListaSaque(saqueArmasList, new Dimension(240, 64)));
		adicionarCampo(painel, "Especialistas:", criarListaSaque(saqueEspecialistasList, new Dimension(240, 64)));
	}

	private static JScrollPane criarListaSaque(JList<Opcao> lista, Dimension dimensao) {
		lista.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
		lista.setVisibleRowCount(3);
		JScrollPane rolagem = new JScrollPane(lista);
		rolagem.setPreferredSize(dimensao);
		rolagem.setMaximumSize(new Dimension(Integer.MAX_VALUE, dimensao.height));
		return rolagem;
	}

	private void conectarEventos() {
		zonaCombo.addActionListener(evento -> {
			if (!atualizando) {
				atualizarPortosDaZona(null);
			}
		});
		moverButton.addActionListener(evento -> enviarMovimento());
		rastrearButton.addActionListener(evento -> enviarRastreio(false));
		investigarRumorMarButton.addActionListener(evento -> resolverRumor("RASTREAR"));
		passarButton.addActionListener(evento -> enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_PASSAR).build(), "Passar turno"));
		declararButton.addActionListener(evento -> enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_DECLARAR_VITORIA).build(), "Declarar vitória"));
		aposentarButton.addActionListener(evento -> enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_APOSENTAR).build(), "Aposentar capitão"));
		usarGloriaButton.addActionListener(evento -> enviarUsoGloria());
		enterrarButton.addActionListener(evento -> enviarEnterro(ouroField, "Enterrar ouro"));
		responderDecisaoButton.addActionListener(evento -> enviarDecisao());
		abrirPortoButton.addActionListener(evento -> enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO).build(), "Abrir ação de porto"));
		venderButton.addActionListener(evento -> enviarVenda());
		consultarButton.addActionListener(evento -> enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR).build(), "Consultar oferta"));
		comprarButton.addActionListener(evento -> enviarCompra());
		operacaoArmaCombo.addActionListener(evento -> {
			if (!atualizando) {
				atualizarArmas();
			}
		});
		estaleiroButton.addActionListener(evento -> enviarEstaleiro());
		recrutarButton.addActionListener(evento -> enviarRecrutamento());
		missaoButton.addActionListener(evento -> enviarMissao());
		rumorButton.addActionListener(evento -> obterRumor());
		investigarRumorPortoButton.addActionListener(evento -> resolverRumor("PORTO"));
		especialistaButton.addActionListener(evento -> enviarEspecialista());
		saquearTudoButton.addActionListener(evento -> enviarSaque("TUDO"));
		capturarNavioButton.addActionListener(evento -> enviarSaque("CAPTURAR"));
		ignorarSaqueButton.addActionListener(evento -> enviarSaque("NENHUM"));
		aplicarSelecaoSaqueButton.addActionListener(evento -> enviarSelecaoSaque());
		for (TipoNavio tipo : TipoNavio.values()) {
			if (tipo.podeComprar()) {
				navioCombo.addItem(new Opcao(tipo.name(), tipo.rotulo()));
			}
		}
		for (LocalImpacto local : LocalImpacto.values()) {
			if (local != LocalImpacto.TRIPULACAO) {
				localCombo.addItem(new Opcao(local.name(), local.name()));
			}
		}
	}

	void aoReceber(Envelope envelope) {
		if (envelope == null) {
			return;
		}
		if (envelope.tipo() == TipoMensagem.RESULTADO_COMANDO) {
			JsonObject payloadEnvelope = envelope.payload();
			boolean aplicado = payloadEnvelope.getBoolean("aplicado").orElse(false);
			boolean duplicado = payloadEnvelope.getBoolean("duplicado").orElse(false);
			String detalhe = payloadEnvelope.getObject("resultado")
					.flatMap(resultado -> resultado.getString("detalhe")).orElse("");
			if (duplicado) {
				mostrarFeedback("Comando já aplicado anteriormente (duplicado ignorado).", corNormal);
			} else if (aplicado) {
				mostrarFeedback(detalhe.isBlank() ? "Comando aplicado." : detalhe, corNormal);
			} else {
				mostrarFeedback("Comando não aplicado.", EstiloComercioPorto.VERMELHO_ERRO);
			}
		} else if (envelope.tipo() == TipoMensagem.ERRO) {
			perdaoEmEnvio = false;
			eventoPerdaoEmEnvio = "";
			cartasJogador.definirPerdaoEmEnvio(false);
			String codigo = envelope.payload().getString("codigo").orElse("ERRO");
			String mensagem = envelope.payload().getString("mensagem").orElse("Falha no comando");
			mostrarFeedback(codigo + ": " + mensagem, EstiloComercioPorto.VERMELHO_ERRO);
		}
	}

	void atualizar(JsonObject payloadRecebido) {
		payload = payloadRecebido == null ? JsonObject.empty() : payloadRecebido;
		publica = payload.getObject("visaoPublica").orElse(JsonObject.empty());
		privada = payload.getObject("visaoPrivada").orElse(JsonObject.empty());
		JsonObject clemencia = privada.getObject("clemencia").orElse(JsonObject.empty());
		if (perdaoEmEnvio && (clemencia.getBoolean("usado").orElse(false)
				|| !eventoPerdaoEmEnvio.equals(clemencia.getString("evento").orElse("")))) {
			perdaoEmEnvio = false;
			eventoPerdaoEmEnvio = "";
			cartasJogador.definirPerdaoEmEnvio(false);
		}
		meuId = privada.getString("jogador").orElse("");
		encerrada = "ENCERRADA".equals(publica.getString("estado").orElse(""));
		String jogadorAtivo = publica.getString("jogadorAtivo").orElse("");
		acoesRestantes = publica.getNumber("acoesRestantes").map(BigDecimal::intValue).orElse(0);
		modoTeste = publica.getBoolean("modoTeste").orElse(false);
		boolean ehMeuTurno = !encerrada && !meuId.isBlank() && meuId.equals(jogadorAtivo);
		sessaoPortoAtiva = ehMeuTurno && emPorto() && privada.getObject("porto")
				.flatMap(porto -> porto.getString("porto"))
				.filter(id -> !id.isBlank()).isPresent();
		meuTurno = ehMeuTurno && (acoesRestantes > 0 || sessaoPortoAtiva);
		int rodada = publica.getNumber("rodada").map(BigDecimal::intValue).orElse(0);
		turnoLabel.setText(encerrada ? "Partida encerrada."
				: "Rodada " + rodada + " | Jogador ativo: " + (jogadorAtivo.isBlank() ? "-" : jogadorAtivo)
						+ " | Ações restantes: " + acoesRestantes + (meuTurno ? " | SUA VEZ" : ""));
		if (feedbackLabel.getText().startsWith("Ações de jogo aparecem")) {
			if (encerrada) {
				mostrarFeedback("Partida encerrada.", corNormal);
			} else if (meuTurno) {
				mostrarFeedback("Sua vez: escolha uma ação pelo menu flutuante do navio.", corNormal);
			} else {
				mostrarFeedback("Aguardando o jogador ativo.", corNormal);
			}
		}
		atualizando = true;
		try {
			atualizarMapa();
			atualizarRecursos();
			atualizarDecisao();
			atualizarPorto();
			atualizarSaque();
			atualizarBarco();
			cartasJogador.atualizar(publica, privada, payload, meuId);
			informacoesPanel.atualizar(publica, privada, payload);
			demandasPanel.atualizar(payload);
		} finally {
			atualizando = false;
		}
		habilitarControles();
		atualizarAjuda();
	}

	private void atualizarBarco() {
		JsonObject preparacao = payload.getObject("preparacao").orElse(JsonObject.empty());
		JsonObject publicaPreparacao = preparacao.getObject("publica").orElse(JsonObject.empty());
		JsonObject privadaPreparacao = preparacao.getObject("privada").orElse(JsonObject.empty());
		preparacaoRevelada = publicaPreparacao.getBoolean("revelada").orElse(false);
		boolean modoLote = "LOTE_ESCOLHA".equals(publicaPreparacao.getString("modoCapitaes").orElse(""));
		escolhaNavioPendente = !preparacaoRevelada && !modoLote
				&& privadaPreparacao.getObject("decisaoPendente").isPresent();
	}

	void atualizarEstadoConexao(BarramentoRede.EstadoConexao estado, String detalhe) {
		if (estado != BarramentoRede.EstadoConexao.CONECTADO && perdaoEmEnvio) {
			perdaoEmEnvio = false;
			eventoPerdaoEmEnvio = "";
			cartasJogador.definirPerdaoEmEnvio(false);
		}
		habilitarControles();
	}

	private void atualizarMapa() {
		JsonArray zonas = publica.getArray("zonas").orElse(null);
		if (zonas != null && zonaCombo.getItemCount() == 0) {
			for (JsonValue valor : zonas.values()) {
				if (valor instanceof JsonObject zona) {
					String id = zona.getString("id").orElse("");
					if (!id.isBlank()) {
						zonaCombo.addItem(new Opcao(id, id));
					}
				}
			}
		}
		JsonObject posicao = publica.getObject("posicoes")
				.flatMap(posicoes -> posicoes.getObject(meuId)).orElse(null);
		String zonaAtual = posicao == null ? "" : posicao.getString("zona").orElse("");
		String portoAtual = posicao == null ? "" : posicao.getString("porto").orElse("");
		if (!zonaAtual.isBlank() && !zonaAtual.equals(ultimaZonaSelecionada)) {
			selecionarPorId(zonaCombo, zonaAtual);
			ultimaZonaSelecionada = zonaAtual;
		}
		if (zonaCombo.getSelectedItem() != null) {
			atualizarPortosDaZona(portoAtual);
		}
		atualizarAlvos();
	}

	private void atualizarAlvos() {
		String selecionado = alvoCombo.getSelectedItem() instanceof Opcao opcao ? opcao.id() : "";
		alvoCombo.removeAllItems();
		alvoCombo.addItem(new Opcao("", "Sem alvo (só testar Rastrear)"));
		JsonObject posicoes = publica.getObject("posicoes").orElse(JsonObject.empty());
		JsonObject minhaPosicao = posicoes.getObject(meuId).orElse(null);
		String zonaAtual = minhaPosicao == null ? "" : minhaPosicao.getString("zona").orElse("");
		if (!zonaAtual.isBlank()) {
			for (String jogador : posicoes.keys()) {
				if (jogador.equals(meuId)) {
					continue;
				}
				JsonObject posicao = posicoes.getObject(jogador).orElse(null);
				if (posicao != null && "MAR".equals(posicao.getString("local").orElse(""))
						&& zonaAtual.equals(posicao.getString("zona").orElse(""))) {
					alvoCombo.addItem(new Opcao(jogador, "Jogador " + jogador + " (mar " + zonaAtual + ")"));
				}
			}
			JsonArray npcs = publica.getArray("npcs").orElse(JsonArray.empty());
			for (JsonValue valor : npcs.values()) {
				if (valor instanceof JsonObject npc
						&& zonaAtual.equals(npc.getString("zona").orElse(""))) {
					String id = npc.getString("id").orElse("");
					if (!id.isBlank()) {
						String rotulo = "NPC " + id + " — " + npc.getString("capitao").orElse("?")
								+ (npc.getString("embarcacaoRotulo").isPresent()
										? " (" + npc.getString("embarcacaoRotulo").orElse("") + ")" : "");
						alvoCombo.addItem(new Opcao(id, rotulo));
					}
				}
			}
			JsonArray mercadores = publica.getArray("mercadoresPorZona").orElse(JsonArray.empty());
			for (JsonValue valor : mercadores.values()) {
				if (valor instanceof JsonObject mercador
						&& zonaAtual.equals(mercador.getString("zona").orElse(""))
						&& mercador.getBoolean("presente").orElse(false)) {
					String id = "MERCADOR-" + zonaAtual;
					alvoCombo.addItem(new Opcao(id, "Ficha de mercador (" + zonaAtual + ")"));
				}
			}
		}
		selecionarPorId(alvoCombo, selecionado);
	}

	private void atualizarArmas() {
		String selecionado = armaCombo.getSelectedItem() instanceof Opcao opcao ? opcao.id() : "";
		armaCombo.removeAllItems();
		String operacao = String.valueOf(operacaoArmaCombo.getSelectedItem());
		if ("VENDER".equals(operacao)) {
			JsonArray armas = privada.getObject("recursos")
					.flatMap(recursos -> recursos.getArray("armasEspeciais"))
					.orElse(JsonArray.empty());
			for (JsonValue valor : armas.values()) {
				String id = valor instanceof JsonObject objeto ? objeto.getString("id").orElse("")
						: valor instanceof JsonString texto ? texto.value() : "";
				if (!id.isBlank()) {
					armaCombo.addItem(new Opcao(id, id + " (possuída)"));
				}
			}
		} else {
			for (Carta carta : catalogo.cartas(TipoCarta.ARMA_ESPECIAL)) {
				armaCombo.addItem(new Opcao(carta.id(), CartasCatalogo.rotuloArmaEspecial(carta)));
			}
		}
		selecionarPorId(armaCombo, selecionado);
	}

	private void atualizarEspecialistas() {
		String selecionado = especialistaCombo.getSelectedItem() instanceof Opcao opcao ? opcao.id() : "";
		especialistaCombo.removeAllItems();
		String portoAtual = portoAberto
				? privada.getObject("porto").flatMap(porto -> porto.getString("porto")).orElse("")
				: "";
		for (Carta carta : catalogo.cartas(TipoCarta.GLORIA)) {
			DetalhesCarta detalhes = carta.detalhes();
			if (detalhes.especialista() == null) {
				continue;
			}
			if (!portoAtual.isBlank() && !detalhes.local().isBlank()
					&& !portoAtual.equals(detalhes.local())) {
				continue;
			}
			String nome = detalhes.nome().isBlank() ? detalhes.especialista().name() : detalhes.nome();
			String rotulo = nome + (detalhes.local().isBlank() ? "" : " (" + detalhes.local() + ")")
					+ (carta.placeholder() || detalhes.placeholder() ? " [placeholder]" : "");
			if (Especialista.efeitoProvisorioAplicavel(detalhes)) {
				rotulo += " — contratação provisória";
			}
			especialistaCombo.addItem(new Opcao(carta.id(), rotulo));
		}
		selecionarPorId(especialistaCombo, selecionado);
	}

	private void atualizarPortosDaZona(String portoPreferido) {
		Opcao zona = (Opcao) zonaCombo.getSelectedItem();
		String zonaId = zona == null ? "" : zona.id();
		String selecionadoAtual = portoCombo.getSelectedItem() instanceof Opcao opcao ? opcao.id() : "";
		atualizando = true;
		try {
			portoCombo.removeAllItems();
			portoCombo.addItem(new Opcao("", "Mar (sem porto)"));
			JsonArray portos = publica.getArray("portos").orElse(null);
			if (portos != null) {
				for (JsonValue valor : portos.values()) {
					if (valor instanceof JsonObject porto) {
						String id = porto.getString("id").orElse("");
						String portoZona = porto.getString("zona").orElse("");
						if (!id.isBlank() && zonaId.equals(portoZona)) {
							portoCombo.addItem(new Opcao(id, id + " (" + portoZona + ")"));
						}
					}
				}
			}
			String alvo = portoPreferido != null ? portoPreferido : selecionadoAtual;
			selecionarPorId(portoCombo, alvo);
		} finally {
			atualizando = false;
		}
	}

	private void atualizarRecursos() {
		JsonObject recursos = privada.getObject("recursos").orElse(JsonObject.empty());
		gloriaCombo.removeAllItems();
		JsonArray cartas = recursos.getArray("cartas")
				.orElseGet(() -> recursos.getArray("cartasGloria").orElse(JsonArray.empty()));
		for (JsonValue valor : cartas.values()) {
			if (valor instanceof JsonObject carta) {
				String id = carta.getString("id").orElse("");
				String texto = carta.getString("texto").orElse("");
				if (!id.isBlank()) {
					String rotulo = id + (texto.isBlank() ? "" : " — " + resumir(texto, 45));
					if (carta.getBoolean("dadosProvisorios").orElse(false)) {
						rotulo += carta.getBoolean("efeitoImplementado").orElse(false)
								? " [provisório]"
								: " [bloqueado]";
					} else if (carta.getString("motivoPlaceholder").filter(motivo -> !motivo.isBlank()).isPresent()) {
						rotulo += " [bloqueado]";
					}
					gloriaCombo.addItem(new Opcao(id, rotulo));
				}
			} else if (valor instanceof JsonString texto && !texto.value().isBlank()) {
				gloriaCombo.addItem(new Opcao(texto.value(), texto.value()));
			}
		}
		cargoModel.clear();
		JsonArray cargas = recursos.getArray("carga").orElse(JsonArray.empty());
		for (JsonValue valor : cargas.values()) {
			if (valor instanceof JsonObject carga) {
				String id = carga.getString("id").orElse("");
				String mercadoria = carga.getString("mercadoria").orElse("");
				if (!id.isBlank()) {
					String rotulo = mercadoria.isBlank() ? id : TokensCarga.nome(mercadoria);
					cargoModel.addElement(new Opcao(id, rotulo, mercadoria));
				}
			} else if (valor instanceof JsonString texto && !texto.value().isBlank()) {
				cargoModel.addElement(new Opcao(texto.value(), texto.value()));
			}
		}
		missaoCombo.removeAllItems();
		JsonArray missoes = publica.getArray("missoes").orElse(JsonArray.empty());
		for (JsonValue valor : missoes.values()) {
			if (valor instanceof JsonObject missao) {
				String id = missao.getString("id").orElse("");
				String status = missao.getString("status").orElse("");
				String texto = missao.getString("texto").orElse("");
				String situacao = missao.getBoolean("dadosProvisorios").orElse(false)
						? " · provisória"
						: " · sem dados";
				if (!id.isBlank()) {
					missaoCombo.addItem(new Opcao(id, id + " [" + status + situacao + "] "
							+ resumir(texto, 30)));
				}
			}
		}
		atualizarArmas();
	}

	private void atualizarDecisao() {
		JsonObject decisao = payload.getObject("decisaoPendente")
				.orElseGet(() -> privada.getObject("decisaoPendente").orElse(null));
		String aguardando = payload.getString("aguardandoJogador").orElse("");
		boolean decisaoEmTela = decisao != null
				&& Partida.ID_DECISAO_SUCESSAO_LOTE.equals(decisao.getString("id").orElse(""));
		decisaoMinha = decisao != null && !encerrada && !decisaoEmTela;
		decisaoDadosModel.clear();
		decisaoDadosList.clearSelection();
		if (decisaoMinha) {
			decisaoStatusLabel.setText("Sua decisão pendente:");
			decisaoDescricaoArea.setText(decisao.getString("descricao").orElse("Escolha uma opção"));
			decisaoOpcoesCombo.removeAllItems();
			String decisaoId = decisao.getString("id").orElse("");
			JsonArray opcoes = decisao.getArray("opcoes").orElse(JsonArray.empty());
			for (JsonValue valor : opcoes.values()) {
				String opcao = String.valueOf(valor.toJavaObject());
				decisaoOpcoesCombo.addItem(new Opcao(opcao, rotuloOpcaoDecisao(decisaoId, opcao)));
			}
			JsonArray dados = decisao.getArray("dadosSelecionaveis").orElse(JsonArray.empty());
			for (JsonValue valor : dados.values()) {
				Integer indice = indiceDe(valor);
				if (indice != null) {
					decisaoDadosModel.addElement(new Opcao(String.valueOf(indice), "Dado " + (indice + 1)));
				}
			}
			selecionarAba(2);
			selecionarAbaPrincipal(0);
		} else if (decisaoEmTela) {
			decisaoStatusLabel.setText("Escolha o sucessor na tela de seleção de capitão e embarcação.");
			decisaoDescricaoArea.setText("");
			decisaoOpcoesCombo.removeAllItems();
			selecionarAba(2);
		} else if (!aguardando.isBlank()) {
			decisaoStatusLabel.setText("Aguardando decisão de " + aguardando + " (sem avançar automaticamente).");
			decisaoDescricaoArea.setText("");
			decisaoOpcoesCombo.removeAllItems();
			selecionarAba(2);
		} else {
			decisaoStatusLabel.setText("Nenhuma decisão pendente.");
			decisaoDescricaoArea.setText("");
			decisaoOpcoesCombo.removeAllItems();
		}
	}

	private String rotuloOpcaoDecisao(String decisaoId, String opcao) {
		if (decisaoId != null && decisaoId.startsWith("GLORIA_EFEITO_")) {
			return opcao == null ? "" : opcao.replace("->", " → ");
		}
		if (decisaoId == null || !decisaoId.startsWith("MERCANTE_CARGA_")) {
			return opcao;
		}
		if (Partida.OPCAO_ADICIONAR_CARGA.equals(opcao)) {
			return "Adicionar carta de carga";
		}
		if (Partida.OPCAO_PARAR.equals(opcao)) {
			return "Parar e resolver ataque";
		}
		String prefixo;
		String acao;
		if (opcao.startsWith(Partida.OPCAO_DESCARTAR_CARGA)) {
			prefixo = Partida.OPCAO_DESCARTAR_CARGA;
			acao = "Descartar ";
		} else if (opcao.startsWith(Partida.OPCAO_TROCAR_CARGA)) {
			prefixo = Partida.OPCAO_TROCAR_CARGA;
			acao = "Trocar ";
		} else {
			return opcao;
		}
		String idCarta = opcao.substring(prefixo.length());
		String resumo = resumoCartaRevelada(idCarta);
		return acao + (resumo.isBlank() ? idCarta : resumo);
	}

	private String resumoCartaRevelada(String idCarta) {
		JsonObject ataque = publica.getObject("ataqueMercante").orElse(null);
		if (ataque == null) {
			return "";
		}
		for (JsonValue valor : ataque.getArray("cartas").orElse(JsonArray.empty()).values()) {
			if (!(valor instanceof JsonObject carta)
					|| !idCarta.equals(carta.getString("id").orElse(""))) {
				continue;
			}
			List<String> partes = new ArrayList<>();
			String mercadoria = carta.getString("mercadoria").orElse("");
			int saque = carta.getNumber("saqueOuro").map(BigDecimal::intValue).orElse(0);
			int fuga = carta.getNumber("fuga").map(BigDecimal::intValue).orElse(0);
			partes.add("saque " + saque);
			if (fuga > 0) {
				partes.add("fuga " + fuga);
			}
			JsonObject impactos = carta.getObject("impactos").orElse(JsonObject.empty());
			for (String local : impactos.keys()) {
				int quantidade = impactos.getNumber(local).map(BigDecimal::intValue).orElse(0);
				if (quantidade > 0) {
					partes.add(local + " " + quantidade);
				}
			}
			String nome = mercadoria.isBlank() ? idCarta
					: idCarta + " (" + TokensCarga.nome(mercadoria) + ")";
			return nome + " — " + String.join(", ", partes);
		}
		return "";
	}

	private static Integer indiceDe(JsonValue valor) {
		try {
			if (valor instanceof JsonNumber numero) {
				return numero.value().intValueExact();
			}
			if (valor instanceof JsonString texto) {
				return Integer.parseInt(texto.value().trim());
			}
		} catch (RuntimeException e) {
			return null;
		}
		return null;
	}

	private void atualizarPorto() {
		JsonObject porto = privada.getObject("porto").orElse(null);
		portoAberto = porto != null;
		ofertaModel.clear();
		if (portoAberto) {
			String portoId = porto.getString("porto").orElse("");
			StringBuilder status = new StringBuilder("Ação de porto em ").append(portoId);
			JsonArray usadas = porto.getArray("atividadesUtilizadas").orElse(JsonArray.empty());
			if (!usadas.values().isEmpty()) {
				List<String> nomes = new ArrayList<>();
				for (JsonValue valor : usadas.values()) {
					nomes.add(String.valueOf(valor.toJavaObject()));
				}
				status.append(" | usadas: ").append(String.join(", ", nomes));
			}
			if (porto.getBoolean("vendasBloqueadas").orElse(false)) {
				status.append(" | vendas bloqueadas");
			}
			if (porto.getBoolean("compraEmAndamento").orElse(false)) {
				status.append(" | consulta de compra aberta");
			}
			portoStatusLabel.setText(status.toString());
			JsonArray oferta = porto.getArray("oferta").orElse(JsonArray.empty());
			for (JsonValue valor : oferta.values()) {
				if (valor instanceof JsonObject item) {
					String id = item.getString("id").orElse("");
					String mercadoria = item.getString("mercadoria").orElse("");
					int quantidade = item.getNumber("quantidadeNaOferta").map(BigDecimal::intValue).orElse(1);
					if (!id.isBlank()) {
						String nome = mercadoria.isBlank() ? "Carga ?" : TokensCarga.nome(mercadoria);
						ofertaModel.addElement(new Opcao(id, nome + " ×" + quantidade, mercadoria));
					}
				}
			}
			if (porto.getBoolean("compraEmAndamento").orElse(false)) {
				portoAbas.setSelectedIndex(1);
			}
			selecionarAba(1);
		} else {
			portoStatusLabel.setText("Ação de porto não iniciada. Entre em um porto e abra a ação para negociar.");
		}
		atualizarEspecialistas();
	}

	private void atualizarSaque() {
		boolean estavaDisponivel = saqueDisponivel;
		JsonObject saque = privada.getObject("saquePendente").orElse(null);
		saqueDisponivel = saque != null && !encerrada;
		if (saqueDisponivel) {
			int ouroDisponivel = saque.getNumber("ouroDisponivel").map(BigDecimal::intValue).orElse(0);
			saqueOuroField.setToolTipText("Máximo disponível: " + ouroDisponivel);
			if (!estavaDisponivel) {
				saqueOuroField.setText("0");
				saqueRumorCheck.setSelected(false);
				saqueCapturarCheck.setSelected(false);
			}
			preencherSaque(saqueCargasModel, saqueCargasList, saque.getArray("cargas").orElse(JsonArray.empty()));
			preencherSaque(saqueCartasModel, saqueCartasList,
					saque.getArray("cartasGloria").orElse(JsonArray.empty()));
			preencherSaque(saqueArmasModel, saqueArmasList, saque.getArray("armas").orElse(JsonArray.empty()));
			preencherSaque(saqueEspecialistasModel, saqueEspecialistasList,
					saque.getArray("especialistas").orElse(JsonArray.empty()));
			saqueRumorCheck.setText("Rumor"
					+ (saque.getString("rumor").filter(texto -> !texto.isBlank()).isPresent() ? " disponível" : ""));
			saqueCapturarCheck.setEnabled(saque.getBoolean("podeCapturarNavio").orElse(false));
			StringBuilder texto = new StringBuilder();
			stringAppend(texto, "Alvo: ", saque.getString("alvo").orElse(""));
			stringAppend(texto, " | tipo: ", saque.getString("tipoAlvo").orElse(""));
			texto.append(" | ouro: ").append(ouroDisponivel);
			texto.append(" | cargas: ").append(contar(saque.getArray("cargas").orElse(JsonArray.empty())));
			texto.append(" | cartas: ").append(contar(saque.getArray("cartasGloria").orElse(JsonArray.empty())));
			texto.append(" | armas: ").append(contar(saque.getArray("armas").orElse(JsonArray.empty())));
			texto.append(" | especialistas: ").append(contar(saque.getArray("especialistas").orElse(JsonArray.empty())));
			texto.append(" | navio: ").append(saque.getBoolean("podeCapturarNavio").orElse(false)
					? "capturável" : "não capturável");
			saqueInfoArea.setText(texto.toString());
			selecionarAba(3);
		} else {
			saqueCargasModel.clear();
			saqueCartasModel.clear();
			saqueArmasModel.clear();
			saqueEspecialistasModel.clear();
			saqueOuroField.setText("0");
			saqueRumorCheck.setSelected(false);
			saqueCapturarCheck.setSelected(false);
			saqueInfoArea.setText("Nenhum saque pendente.");
		}
	}

	private static void preencherSaque(DefaultListModel<Opcao> modelo, JList<Opcao> lista, JsonArray itens) {
		List<String> selecionados = idsSelecionados(lista);
		modelo.clear();
		for (JsonValue valor : itens.values()) {
			String id = "";
			String rotulo = "";
			if (valor instanceof JsonObject objeto) {
				id = objeto.getString("id").orElse("");
				String mercadoria = objeto.getString("mercadoria").orElse(objeto.getString("texto").orElse(""));
				rotulo = id + (mercadoria.isBlank() ? "" : " (" + mercadoria + ")");
			} else if (valor instanceof JsonString texto && !texto.value().isBlank()) {
				id = texto.value();
				rotulo = id;
			}
			if (!id.isBlank()) {
				modelo.addElement(new Opcao(id, rotulo));
			}
		}
		if (!selecionados.isEmpty()) {
			List<Integer> indices = new ArrayList<>();
			for (int i = 0; i < modelo.getSize(); i++) {
				if (selecionados.contains(modelo.getElementAt(i).id())) {
					indices.add(i);
				}
			}
			lista.setSelectedIndices(indices.stream().mapToInt(Integer::intValue).toArray());
		}
	}

	private static void stringAppend(StringBuilder sb, String prefixo, String valor) {
		if (valor != null && !valor.isBlank()) {
			sb.append(prefixo).append(valor);
		}
	}

	private static int contar(JsonArray array) {
		return array == null ? 0 : array.values().size();
	}

	private void selecionarAba(int indice) {
		if (indice >= 0 && indice < abas.getTabCount()) {
			abas.setSelectedIndex(indice);
		}
	}

	private void selecionarAbaPrincipal(int indice) {
		if (indice >= 0 && indice < abasPrincipais.getTabCount()) {
			abasPrincipais.setSelectedIndex(indice);
		}
	}

	private boolean podeAgirAgora() {
		boolean emPartida = enviador != null && !meuId.isBlank() && !encerrada;
		return emPartida && meuTurno && !decisaoMinha
				&& payload.getString("aguardandoJogador").orElse("").isBlank();
	}

	private boolean modoTesteOuSemAcoes() {
		return modoTeste || acoesRestantes == 0;
	}

	private void habilitarControles() {
		boolean clientePronto = enviador != null;
		boolean emPartida = clientePronto && !meuId.isBlank() && !encerrada;
		boolean podeAgir = podeAgirAgora();
		boolean podeConsumirAcao = podeAgir && acoesRestantes > 0;
		moverButton.setEnabled(podeConsumirAcao);
		rastrearButton.setEnabled(podeConsumirAcao && !emPorto());
		investigarRumorMarButton.setEnabled(podeConsumirAcao && !emPorto()
				&& motivoResolverRumor("RASTREAR").isBlank());
		passarButton.setEnabled(podeAgir && modoTesteOuSemAcoes());
		aposentarButton.setEnabled(podeConsumirAcao);
		usarGloriaButton.setEnabled(podeConsumirAcao && gloriaCombo.getSelectedItem() != null);
		enterrarButton.setEnabled(podeAgir);
		declararButton.setEnabled(emPartida && !decisaoMinha
				&& payload.getString("aguardandoJogador").orElse("").isBlank());
		zonaCombo.setEnabled(podeConsumirAcao);
		portoCombo.setEnabled(podeConsumirAcao);
		alvoCombo.setEnabled(podeConsumirAcao && !emPorto());
		responderDecisaoButton.setEnabled(decisaoMinha && emPartida);
		decisaoOpcoesCombo.setEnabled(decisaoMinha);
		decisaoDadosList.setEnabled(decisaoMinha && decisaoDadosModel.getSize() > 0);
		abrirPortoButton.setEnabled(podeAgir && !portoAberto && emPorto()
				&& !publica.getBoolean("acaoPortoUtilizada").orElse(false));
		portoAbas.setEnabled(podeAgir && portoAberto);
		venderButton.setEnabled(podeAgir && portoAberto);
		consultarButton.setEnabled(podeAgir && portoAberto
				&& !privada.getObject("porto").flatMap(p -> p.getBoolean("compraEmAndamento")).orElse(false));
		comprarButton.setEnabled(podeAgir && portoAberto && ofertaModel.getSize() > 0);
		estaleiroButton.setEnabled(podeAgir && portoAberto);
		armaCombo.setEnabled(podeAgir && portoAberto);
		recrutarButton.setEnabled(podeAgir && portoAberto);
		missaoButton.setEnabled(podeAgir && portoAberto);
		rumorButton.setEnabled(podeAgir && portoAberto);
		investigarRumorPortoButton.setEnabled(podeAgir && portoAberto
				&& motivoResolverRumor("PORTO").isBlank());
		especialistaCombo.setEnabled(podeAgir && portoAberto);
		especialistaButton.setEnabled(podeAgir && portoAberto
				&& especialistaCombo.getSelectedItem() != null);
		saquearTudoButton.setEnabled(saqueDisponivel && emPartida);
		capturarNavioButton.setEnabled(saqueDisponivel && emPartida);
		ignorarSaqueButton.setEnabled(saqueDisponivel && emPartida);
		JsonObject saque = privada.getObject("saquePendente").orElse(null);
		boolean saqueEditavel = saqueDisponivel && emPartida;
		saqueOuroField.setEnabled(saqueEditavel);
		saqueCargasList.setEnabled(saqueEditavel);
		saqueCartasList.setEnabled(saqueEditavel);
		saqueArmasList.setEnabled(saqueEditavel);
		saqueEspecialistasList.setEnabled(saqueEditavel);
		saqueRumorCheck.setEnabled(saqueEditavel && saque != null
				&& saque.getString("rumor").filter(texto -> !texto.isBlank()).isPresent());
		saqueCapturarCheck.setEnabled(saqueEditavel && saque != null
				&& saque.getBoolean("podeCapturarNavio").orElse(false));
		aplicarSelecaoSaqueButton.setEnabled(saqueEditavel);
	}

	private boolean emPorto() {
		JsonObject posicao = publica.getObject("posicoes")
				.flatMap(posicoes -> posicoes.getObject(meuId)).orElse(null);
		return posicao != null && "PORTO".equals(posicao.getString("local").orElse(""));
	}

	private String motivoResolverRumor(String acaoEsperada) {
		JsonObject rumor = privada.getObject("recursos")
				.flatMap(recursos -> recursos.getObject("rumor")).orElse(null);
		if (rumor == null) {
			return "Sem rumor ativo";
		}
		String acao = rumor.getString("acao").orElse("");
		if (!acaoEsperada.equalsIgnoreCase(acao)) {
			return "Ação incompatível com o rumor";
		}
		if (!rumor.getBoolean("dadosProvisorios").orElse(true)) {
			String motivo = rumor.getString("motivoPlaceholder").orElse("");
			return motivo.isBlank() ? "Rumor sem dados estruturados (placeholder)"
					: "Rumor placeholder: " + motivo;
		}
		JsonObject posicao = publica.getObject("posicoes")
				.flatMap(posicoes -> posicoes.getObject(meuId)).orElse(null);
		if ("PORTO".equalsIgnoreCase(acaoEsperada)) {
			if (!emPorto()) {
				return "Indisponível fora do porto";
			}
			String porto = posicao == null ? "" : posicao.getString("porto").orElse("");
			if (porto.isBlank()) {
				porto = privada.getObject("porto").flatMap(dados -> dados.getString("porto")).orElse("");
			}
			String local = rumor.getString("local").orElse("");
			if (!local.isBlank() && !local.equals(porto)) {
				return "Rumor de outro porto";
			}
			if (atividadePortoUtilizada(AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR)) {
				return "Já investigou um rumor neste turno";
			}
			return "";
		}
		if (emPorto()) {
			return "Indisponível enquanto atracado no porto";
		}
		String zona = posicao == null ? "" : posicao.getString("zona").orElse("");
		String local = rumor.getString("local").orElse("");
		if (!local.isBlank() && !local.equals(zona)) {
			return "Rumor de outra zona";
		}
		return "";
	}

	private boolean atividadePortoUtilizada(String chave) {
		JsonObject porto = privada.getObject("porto").orElse(null);
		if (porto == null) {
			return false;
		}
		for (JsonValue valor : porto.getArray("atividadesUtilizadas").orElse(JsonArray.empty()).values()) {
			if (chave.equalsIgnoreCase(String.valueOf(valor.toJavaObject()))) {
				return true;
			}
		}
		return false;
	}

	private void resolverRumor(String acaoRumor) {
		if (aoResolverRumor != null) {
			aoResolverRumor.accept(acaoRumor);
			return;
		}
		if ("RASTREAR".equals(acaoRumor)) {
			enviarRastreio(true);
		} else {
			enviarAtividadeRumor("INVESTIGAR");
		}
	}

	private void enviarMovimento() {
		Opcao zona = (Opcao) zonaCombo.getSelectedItem();
		if (zona == null || zona.id().isBlank()) {
			mostrarFeedback("Selecione a zona de destino.", EstiloComercioPorto.VERMELHO_ERRO);
			return;
		}
		JsonObject.Builder comando = JsonObject.builder()
				.put("acao", Partida.ACAO_MOVER)
				.put("zona", zona.id());
		if (portoCombo.getSelectedItem() instanceof Opcao porto && !porto.id().isBlank()) {
			comando.put("porto", porto.id());
		}
		enviar(comando.build(), "Mover para " + zona.rotulo());
	}

	private void enviarRastreio(boolean investigarRumor) {
		JsonObject.Builder comando = JsonObject.builder().put("acao", Partida.ACAO_RASTREAR);
		if (investigarRumor) {
			comando.put("investigarRumor", true);
		} else if (alvoCombo.getSelectedItem() instanceof Opcao alvo && !alvo.id().isBlank()) {
			comando.put("alvo", alvo.id());
		}
		enviar(comando.build(), investigarRumor ? "Investigar rumor no mar" : "Rastrear");
	}

	private void enviarUsoGloria() {
		Opcao carta = (Opcao) gloriaCombo.getSelectedItem();
		if (carta == null) {
			mostrarFeedback("Selecione uma carta de glória.", EstiloComercioPorto.VERMELHO_ERRO);
			return;
		}
		if (aoResolverGloria != null) {
			aoResolverGloria.accept(carta.id());
			return;
		}
		enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
				.put("carta", carta.id())
				.build(), "Usar carta de glória");
	}

	private void enviarDecisao() {
		JsonObject decisao = payload.getObject("decisaoPendente")
				.orElseGet(() -> privada.getObject("decisaoPendente").orElse(null));
		if (decisao == null) {
			return;
		}
		JsonObject.Builder comando = JsonObject.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.getString("id").orElse(""));
		if (decisaoOpcoesCombo.getSelectedItem() instanceof Opcao opcao) {
			comando.put("opcao", opcao.id());
		}
		List<JsonValue> dados = new ArrayList<>();
		for (Opcao selecionado : decisaoDadosList.getSelectedValuesList()) {
			try {
				dados.add(new JsonNumber(BigDecimal.valueOf(Integer.parseInt(selecionado.id()))));
			} catch (NumberFormatException ignored) {
				// índice inválido não é enviado
			}
		}
		if (!dados.isEmpty()) {
			comando.put("dados", JsonArray.of(dados.toArray(JsonValue[]::new)));
		}
		enviar(comando.build(), "Resolver decisão");
	}

	private void enviarVenda() {
		List<String> ids = idsSelecionados(cargoList);
		if (ids.isEmpty()) {
			mostrarFeedback("Selecione ao menos uma carga para vender.", EstiloComercioPorto.VERMELHO_ERRO);
			return;
		}
		enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
				.put("cargas", JsonArray.ofStrings(ids))
				.build(), "Vender cargas");
	}

	private void enviarCompra() {
		List<String> ids = idsSelecionados(ofertaList);
		if (ids.isEmpty()) {
			mostrarFeedback("Selecione ao menos uma carga da oferta.", EstiloComercioPorto.VERMELHO_ERRO);
			return;
		}
		enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
				.put("cargas", JsonArray.ofStrings(ids))
				.build(), "Comprar cargas");
	}

	private void enviarEstaleiro() {
		String servico = String.valueOf(servicoCombo.getSelectedItem());
		JsonObject.Builder comando = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", servico);
		if (AcaoPorto.SERVICO_COMPRAR_NAVIO.equals(servico)) {
			if (navioCombo.getSelectedItem() instanceof Opcao navio) {
				comando.put("navio", navio.id());
			}
		} else if (AcaoPorto.SERVICO_REPARAR.equals(servico)) {
			if (localCombo.getSelectedItem() instanceof Opcao local) {
				comando.put("local", local.id());
			}
			Integer pontos = lerInteiro(pontosField);
			if (pontos != null) {
				comando.put("pontos", BigDecimal.valueOf(pontos));
			}
		} else if (AcaoPorto.SERVICO_ARMA_ESPECIAL.equals(servico)) {
			if (!(armaCombo.getSelectedItem() instanceof Opcao arma)) {
				mostrarFeedback("Selecione a arma especial.", EstiloComercioPorto.VERMELHO_ERRO);
				return;
			}
			comando.put("arma", arma.id())
					.put("operacao", String.valueOf(operacaoArmaCombo.getSelectedItem()));
		}
		enviar(comando.build(), "Estaleiro: " + rotuloServicoEstaleiro(servico));
	}

	static String rotuloServicoEstaleiro(String servico) {
		String codigo = servico == null ? "" : servico.trim().toUpperCase(Locale.ROOT);
		return switch (codigo) {
			case AcaoPorto.SERVICO_COMPRAR_NAVIO -> "Comprar navio";
			case AcaoPorto.SERVICO_REPARAR -> "Reparar";
			case AcaoPorto.SERVICO_MODIFICACAO -> "Comprar modificação";
			case AcaoPorto.SERVICO_REATIVAR_CASCO -> "Reativar casco";
			case AcaoPorto.SERVICO_ARMA_ESPECIAL -> "Arma especial";
			default -> "Serviço";
		};
	}

	private void enviarRecrutamento() {
		JsonObject.Builder comando = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_RECRUTAR);
		Integer tripulantes = lerInteiro(tripulantesField);
		if (tripulantes != null && tripulantes >= 0) {
			comando.put("tripulantes", BigDecimal.valueOf(tripulantes));
		}
		enviar(comando.build(), "Recrutar tripulação");
	}

	private void enviarMissao() {
		if (!(missaoCombo.getSelectedItem() instanceof Opcao missao)) {
			mostrarFeedback("Selecione uma missão.", EstiloComercioPorto.VERMELHO_ERRO);
			return;
		}
		enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", String.valueOf(operacaoMissaoCombo.getSelectedItem()))
				.put("missao", missao.id())
				.build(), "Missão: " + missao.rotulo());
	}

	private void obterRumor() {
		if (aoObterRumor != null) {
			aoObterRumor.run();
			return;
		}
		enviarAtividadeRumor("OBTER");
	}

	private void enviarAtividadeRumor(String operacao) {
		String rotulo = "INVESTIGAR".equalsIgnoreCase(operacao) ? "Investigar rumor" : "Obter rumor";
		enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_RUMOR)
				.put("operacao", operacao)
				.build(), "Rumor: " + rotulo);
	}

	private void enviarEspecialista() {
		if (!(especialistaCombo.getSelectedItem() instanceof Opcao especialista)) {
			mostrarFeedback("Selecione um especialista disponível no porto.", EstiloComercioPorto.VERMELHO_ERRO);
			return;
		}
		enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESPECIALISTA)
				.put("carta", especialista.id())
				.build(), "Contratar especialista " + especialista.rotulo());
	}

	private void enviarEnterroPorto() {
		enviarEnterro(enterrarQtdField, "Enterrar ouro no porto");
	}

	private void enviarEnterro(JTextField campo, String descricao) {
		if (aoEnterrarOuro != null) {
			aoEnterrarOuro.run();
			return;
		}
		Integer quantidade = lerInteiro(campo);
		if (quantidade == null || quantidade <= 0) {
			mostrarFeedback("Informe uma quantidade positiva de ouro.", EstiloComercioPorto.VERMELHO_ERRO);
			return;
		}
		enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ENTERRAR_OURO)
				.put("quantidade", BigDecimal.valueOf(quantidade))
				.build(), descricao);
	}

	private void enviarSaque(String modo) {
		enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_APLICAR_SAQUE)
				.put("modo", modo)
				.build(), "Saque: " + modo);
	}

	private void enviarSelecaoSaque() {
		Integer ouro = lerInteiro(saqueOuroField);
		if (ouro == null || ouro < 0) {
			mostrarFeedback("Informe uma quantidade não negativa de ouro para o saque.", EstiloComercioPorto.VERMELHO_ERRO);
			return;
		}
		List<String> cargas = idsSelecionados(saqueCargasList);
		List<String> cartas = idsSelecionados(saqueCartasList);
		List<String> armas = idsSelecionados(saqueArmasList);
		List<String> especialistas = idsSelecionados(saqueEspecialistasList);
		boolean rumor = saqueRumorCheck.isSelected();
		boolean capturar = saqueCapturarCheck.isSelected();
		if (ouro == 0 && cargas.isEmpty() && cartas.isEmpty() && armas.isEmpty() && especialistas.isEmpty()
				&& !rumor && !capturar) {
			mostrarFeedback("Selecione ao menos um item para o saque ou use Ignorar saque.", EstiloComercioPorto.VERMELHO_ERRO);
			return;
		}
		enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_APLICAR_SAQUE)
				.put("modo", "SELECAO")
				.put("ouro", BigDecimal.valueOf(ouro))
				.put("cargas", JsonArray.ofStrings(cargas))
				.put("cartas", JsonArray.ofStrings(cartas))
				.put("rumor", rumor)
				.put("armas", JsonArray.ofStrings(armas))
				.put("especialistas", JsonArray.ofStrings(especialistas))
				.put("capturarNavio", capturar)
				.build(), "Saque: seleção");
	}

	private void enviarEscolhaNavio(TipoNavio tipo) {
		if (!escolhaNavioPendente || preparacaoRevelada) {
			mostrarFeedback("Não há escolha secreta de embarcação pendente.", EstiloComercioPorto.VERMELHO_ERRO);
			return;
		}
		if (tipo == null || !tipo.escolhaInicial()) {
			mostrarFeedback("Escolha inicial deve ser Escuna ou Caravela.", EstiloComercioPorto.VERMELHO_ERRO);
			return;
		}
		enviar(JsonObject.builder()
				.put("acao", Preparacao.ACAO_ESCOLHER_NAVIO)
				.put("navio", tipo.name())
				.build(), "Escolha secreta: " + tipo.rotulo());
	}

	void acionarMoverMenu(String zona, String porto) {
		if (zona == null || zona.isBlank()) {
			mostrarFeedback("Destino inválido para mover.", EstiloComercioPorto.VERMELHO_ERRO);
			return;
		}
		JsonObject.Builder comando = JsonObject.builder()
				.put("acao", Partida.ACAO_MOVER)
				.put("zona", zona.trim());
		if (porto != null && !porto.isBlank()) {
			comando.put("porto", porto.trim());
		}
		enviar(comando.build(), "Mover para " + zona.trim());
	}

	void acionarRastrearMenu() {
		acionarRastrearMenu(null);
	}

	void acionarRastrearMenu(String alvo) {
		JsonObject.Builder comando = JsonObject.builder().put("acao", Partida.ACAO_RASTREAR);
		String descricao = "Rastrear";
		if (alvo != null && !alvo.isBlank()) {
			String alvoLimpo = alvo.trim();
			comando.put("alvo", alvoLimpo);
			descricao += " " + alvoLimpo;
		}
		enviar(comando.build(), descricao);
	}

	void acionarAtracarMenu(String zona, String porto) {
		if (zona == null || zona.isBlank() || porto == null || porto.isBlank()) {
			mostrarFeedback("Porto inválido para atracar.", EstiloComercioPorto.VERMELHO_ERRO);
			return;
		}
		enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_MOVER)
				.put("zona", zona.trim())
				.put("porto", porto.trim())
				.build(), "Atracar no porto " + porto.trim());
	}

	void acionarDesatracarMenu(String zona) {
		if (zona == null || zona.isBlank()) {
			mostrarFeedback("Zona inválida para desatracar.", EstiloComercioPorto.VERMELHO_ERRO);
			return;
		}
		enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_MOVER)
				.put("zona", zona.trim())
				.build(), "Desatracar para o mar");
	}

	void acionarPassarMenu() {
		enviar(JsonObject.builder().put("acao", Partida.ACAO_PASSAR).build(), "Passar turno");
	}

	void acionarReivindicarMissaoMenu(String missaoId) {
		if (missaoId == null || missaoId.isBlank()) {
			mostrarFeedback("Missão inválida para reivindicar.", EstiloComercioPorto.VERMELHO_ERRO);
			return;
		}
		String id = missaoId.trim();
		enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "REIVINDICAR")
				.put("missao", id)
				.build(), "Reivindicar missão " + id);
	}

	void enviarComandoDireto(JsonObject comando) throws IOException {
		if (enviador == null) {
			throw new IOException("Sem conexão ativa para enviar comandos.");
		}
		enviador.enviar(comando);
	}

	void acionarResolverRumorMenu(String acaoRumor, String rumorId) {
		String acao = acaoRumor == null ? "" : acaoRumor.trim().toUpperCase(Locale.ROOT);
		if ("RASTREAR".equals(acao)) {
			JsonObject.Builder comando = JsonObject.builder()
					.put("acao", Partida.ACAO_RASTREAR)
					.put("investigarRumor", true);
			if (rumorId != null && !rumorId.isBlank()) {
				comando.put("rumor", rumorId.trim());
			}
			enviar(comando.build(), "Resolver rumor (mar)");
			return;
		}
		enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_RUMOR)
				.put("operacao", "INVESTIGAR")
				.build(), "Resolver rumor (porto)");
	}

	void acionarResolverDecisaoMenu(String decisaoId, String opcao) {
		if (decisaoId == null || decisaoId.isBlank() || opcao == null || opcao.isBlank()) {
			mostrarFeedback("Selecione uma opção da decisão pendente.", EstiloComercioPorto.VERMELHO_ERRO);
			return;
		}
		enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisaoId.trim())
				.put("opcao", opcao.trim())
				.build(), "Resolver decisão");
	}

	void acionarResolverMissaoMenu(String conclusao, String missaoId, String operacao) {
		String tipo = conclusao == null ? "" : conclusao.trim().toUpperCase(Locale.ROOT);
		if ("RASTREAR_NO_MAR".equals(tipo)) {
			enviar(JsonObject.builder().put("acao", Partida.ACAO_RASTREAR).build(),
					"Resolver missão (mar)");
			return;
		}
		if (missaoId == null || missaoId.isBlank()) {
			mostrarFeedback("Missão inválida para resolver.", EstiloComercioPorto.VERMELHO_ERRO);
			return;
		}
		String id = missaoId.trim();
		enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", operacao)
				.put("missao", id)
				.build(), "Resolver missão " + id);
	}

	private void confirmarPerdao(String nacao) {
		JsonObject clemencia = privada.getObject("clemencia").orElse(JsonObject.empty());
		if (perdaoEmEnvio || !clemencia.getBoolean("disponivel").orElse(false)
				|| !clemencia.getBoolean("saldoSuficiente").orElse(false)) {
			return;
		}
		int custo = clemencia.getNumber("custo").map(BigDecimal::intValue).orElse(0);
		String evento = clemencia.getString("evento").orElse("");
		if (evento.isBlank() || custo <= 0) {
			mostrarFeedback("Dados do evento de Clemência inválidos.", EstiloComercioPorto.VERMELHO_ERRO);
			return;
		}
		if (!confirmarPerdao.test(nacao, custo)) {
			return;
		}
		perdaoEmEnvio = true;
		eventoPerdaoEmEnvio = evento;
		cartasJogador.definirPerdaoEmEnvio(true);
		enviar(JsonObject.builder().put("acao", Partida.ACAO_PAGAR_PERDAO)
				.put("evento", evento).put("nacao", nacao).build(), "Pagar perdão", () -> {
					perdaoEmEnvio = false;
					eventoPerdaoEmEnvio = "";
					cartasJogador.definirPerdaoEmEnvio(false);
				});
	}

	private void enviar(JsonObject comando, String descricao) {
		enviar(comando, descricao, () -> {});
	}

	private void enviar(JsonObject comando, String descricao, Runnable aoFalhar) {
		if (enviador == null) {
			mostrarFeedback("Sem conexão ativa para enviar comandos.", EstiloComercioPorto.VERMELHO_ERRO);
			aoFalhar.run();
			return;
		}
		mostrarFeedback("Enviando: " + descricao + "...", corNormal);
		Thread.ofVirtual().name("mermar-acao-ui").start(() -> {
			try {
				enviador.enviar(comando);
			} catch (Exception e) {
				String mensagem = e.getMessage() == null || e.getMessage().isBlank()
						? e.getClass().getSimpleName() : e.getMessage();
				SwingUtilities.invokeLater(() -> {
					mostrarFeedback("Falha ao enviar: " + mensagem, EstiloComercioPorto.VERMELHO_ERRO);
					aoFalhar.run();
				});
			}
		});
	}

	private static List<String> idsSelecionados(JList<Opcao> lista) {
		List<String> ids = new ArrayList<>();
		for (Opcao opcao : lista.getSelectedValuesList()) {
			if (opcao != null && !opcao.id().isBlank()) {
				ids.add(opcao.id());
			}
		}
		return ids;
	}

	private static Integer lerInteiro(JTextField campo) {
		String texto = campo.getText() == null ? "" : campo.getText().trim();
		if (texto.isEmpty()) {
			return null;
		}
		try {
			return Integer.parseInt(texto);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static void selecionarPorId(JComboBox<Opcao> combo, String id) {
		for (int i = 0; i < combo.getItemCount(); i++) {
			if (combo.getItemAt(i).id().equals(id)) {
				combo.setSelectedIndex(i);
				return;
			}
		}
	}

	private static String resumir(String texto, int limite) {
		String limpo = texto == null ? "" : texto.replace('\n', ' ').trim();
		return limpo.length() <= limite ? limpo : limpo.substring(0, limite) + "...";
	}

	JTabbedPane abasPrincipais() {
		return abasPrincipais;
	}

	JTabbedPane abas() {
		return abas;
	}

	JTabbedPane portoAbas() {
		return portoAbas;
	}

	InformacoesPanel informacoesPanel() {
		return informacoesPanel;
	}

	DemandasPanel demandasPanel() {
		return demandasPanel;
	}

	CartasJogadorPanel cartasJogador() {
		return cartasJogador;
	}

	private void mostrarFeedback(String texto, Color cor) {
		feedbackLabel.setText(texto == null ? "" : texto);
		feedbackLabel.setForeground(cor);
		feedbackLabel.setToolTipText(texto);
		if (cor != null && cor.equals(EstiloComercioPorto.VERMELHO_ERRO)) {
			notificador.erro(texto);
		}
	}

	String textoFeedback() {
		return feedbackLabel.getText();
	}
}
