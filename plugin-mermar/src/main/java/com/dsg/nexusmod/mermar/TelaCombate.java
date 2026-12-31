package com.dsg.nexusmod.mermar;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.ModeloResultado;
import com.dsg.nexusmod.mermar.apresentacao.NumeroApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.TextoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.controlador.FonteAtualizacoesPartida;
import com.dsg.nexusmod.mermar.apresentacao.controlador.OuvinteTelaPartida;
import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.Assinatura;
import com.dsg.nexusmod.mermar.aplicacao.porta.ErroJogo;
import com.dsg.nexusmod.mermar.aplicacao.previsao.PrevisaoCombate;
import com.dsg.nexusmod.mermar.dominio.ArmasEspeciais;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.EfeitoCombateTripulacaoEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.EfeitoLocalImpactoEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoCombateNavioMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoEscoltaGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Tela dedicada do combate naval. Abre automaticamente para o agressor, o
 * defensor e para o controlador de NPC quando um combate começa (por exemplo,
 * após um Rastrear bem-sucedido), mostra o estado dos dois navios, a fase, os
 * testes, impactos e o registro do combate, e resolve as decisões pendentes
 * {@code COMBATE_*}. Enquanto a decisão é do adversário a tela apenas aguarda;
 * ao encerrar o combate mostra o resultado até o jogador voltar ao tabuleiro.
 */
final class TelaCombate extends JPanel implements Notificavel {

	private static final long serialVersionUID = 1L;
	private static final Logger LOG = LoggerFactory.getLogger(TelaCombate.class);
	private static final int ALTURA_CABECALHO = 88;
	private static final int ALTURA_CARD_NAVIO = 250;
	private static final int ALTURA_DECLARACOES = 86;
	private static final int ALTURA_ULTIMA_RODADA = 90;
	private static final int GAP_MESA = 10;

	@FunctionalInterface
	interface Enviador {
		void enviar(EventoJogo comando) throws IOException;
	}

	record Participante(String id, String papel, String tipo, String nome, String capitaoId,
			String capitaoNome, String nacionalidade, String categoria, String navioTipo,
			String navioTipoRotulo, int casco, int cascoMax, int velame, int velameMax, int tripulacao,
			int tripulacaoMax, int canhoes, int canhoesMax, int carga, int cargaMax, int manobrabilidade,
			int navegacao, int lideranca, boolean afundado, List<String> destruidos) {

		Participante {
			destruidos = destruidos == null ? List.of() : List.copyOf(destruidos);
		}

		boolean ehJogador() {
			return "JOGADOR".equalsIgnoreCase(tipo) || "ADVERSARIO".equalsIgnoreCase(tipo);
		}
	}

	private final transient Catalogo catalogo;
	private final transient Enviador enviador;
	private final transient FonteAtualizacoesPartida fonte;
	private final transient Runnable aoVoltar;
	private transient Notificador notificador = new Notificador();

	private transient ModeloPartida payload = ModeloPartida.vazia();
	private transient ObjetoApresentacao publica = ObjetoApresentacao.empty();
	private transient ObjetoApresentacao privada = ObjetoApresentacao.empty();
	private transient ObjetoApresentacao combate = ObjetoApresentacao.empty();
	private transient ObjetoApresentacao tripulacaoCombate = ObjetoApresentacao.empty();
	private transient ObjetoApresentacao saquePendente = ObjetoApresentacao.empty();
	private transient ObjetoApresentacao decision = null;
	private transient ObjetoApresentacao testeAgressor = null;
	private transient ObjetoApresentacao testeDefensor = null;
	private transient ObjetoApresentacao ultimaRodada = null;
	private List<Participante> participantes = List.of();
	private Map<String, String> declaracoes = Map.of();
	private List<ObjetoApresentacao> impactos = List.of();
	private List<String> eventos = List.of();
	private List<String> posBatalha = List.of();
	private List<ProtecaoInicio> protecoesInicio = List.of();
	private List<String> relatorioBatalha = List.of();

	record ProtecaoInicio(String jogador, String carta, String acao) {
	}
	private String meuId = "";
	private String decisaoId = "";
	private String decisaoDescricao = "";
	private List<String> opcoes = List.of();
	private Map<String, String> motivosOpcoes = Map.of();
	private List<Integer> dadosSelecionaveis = List.of();
	private final Set<Integer> dadosMarcados = new LinkedHashSet<>();
	private String opcaoSelecionada = "";
	private String assinaturaDecisao = "";
	private String assinaturaDados = "";
	private int numeroCombate;
	private int rodada;
	private int impactosPendentes;
	private String fase = "";
	private String papel = "";
	private String participanteControlado = "";
	private String agressorId = "";
	private String defensorId = "";
	private String zonaId = "";
	private String zonaNome = "Mar das Antilhas";
	private boolean modoTripulacao;
	private String aguardandoJogador = "";
	private String desfecho = "";
	private String motivoEncerramento = "";
	private String vencedor = "";
	private String perdedor = "";
	private String fugitivo = "";
	private boolean emCombate;
	private boolean encerrado = true;
	private boolean voltando;
	private boolean iniciado;
	private int corAgressor;
	private int corDefensor;

	private final JLabel tituloDecisaoLabel = new JLabel("SUA DECISÃO", SwingConstants.LEFT);
	private final JTextArea descricaoArea = new JTextArea();
	private final JPanel painelListaOpcoes = new JPanel();
	private final JPanel painelDados = new JPanel(new GridLayout(0, 2, 6, 6));
	private final Map<String, ItemOpcao> linhasOpcao = new LinkedHashMap<>();
	private final JScrollPane rolagemOpcoes;
	private final JPanel painelDecisao = new JPanel(new BorderLayout(0, 6)) {
		private static final long serialVersionUID = 1L;

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			if (getWidth() > 0 && getHeight() > 0) {
				EstiloComercioPorto.pintarCartaoEscuro(g2, getWidth(), getHeight(), false);
			}
			g2.dispose();
		}
	};
	private final JScrollPane rolagemDados;
	private final PainelMesa painelMesa = new PainelMesa();
	private final PainelRegistro painelRegistro = new PainelRegistro();
	private final PainelResultado painelResultado = new PainelResultado();
	private final CardLayout layoutCentro = new CardLayout();
	private final JPanel painelCentro = new JPanel(layoutCentro);
	private final JPanel colunaEsquerda = new JPanel(new BorderLayout());
	private final JPanel blocoEsquerdo = new JPanel();
	private final JPanel painelBotoes = new JPanel();
	private final JPanel painelResultadoRodape = new JPanel(new BorderLayout());
	private final JLabel feedbackLabel = new JLabel(" ", SwingConstants.LEFT);
	private final EstiloComercioPorto.BotaoPorto botaoPrincipal = new EstiloComercioPorto.BotaoPorto(
			"SELECIONE UMA OPÇÃO", true);
	private final EstiloComercioPorto.BotaoPorto botaoVoltar = new EstiloComercioPorto.BotaoPorto(
			"OCULTAR / VOLTAR AO MAPA", false);
	private transient Assinatura assinatura;

	TelaCombate(Catalogo catalogo, Enviador enviador, FonteAtualizacoesPartida fonte, Runnable aoVoltar) {
		this.catalogo = catalogo == null ? CatalogoXml.carregar() : catalogo;
		this.enviador = enviador;
		this.fonte = fonte;
		this.aoVoltar = aoVoltar == null ? () -> {
		} : aoVoltar;
		setLayout(new BorderLayout());
		setBorder(BorderFactory.createEmptyBorder(ALTURA_CABECALHO, 14, 8, 14));
		setOpaque(true);
		setPreferredSize(new Dimension(1080, 757));
		setMinimumSize(new Dimension(900, 600));

		tituloDecisaoLabel.setFont(EstiloComercioPorto.fonte(Font.BOLD, 15f));
		tituloDecisaoLabel.setForeground(EstiloComercioPorto.OURO_CLARO);
		tituloDecisaoLabel.setBorder(BorderFactory.createEmptyBorder(10, 12, 2, 12));

		descricaoArea.setEditable(false);
		descricaoArea.setOpaque(false);
		descricaoArea.setLineWrap(true);
		descricaoArea.setWrapStyleWord(true);
		descricaoArea.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 12.5f));
		descricaoArea.setForeground(EstiloComercioPorto.CREME);
		descricaoArea.setBorder(BorderFactory.createEmptyBorder(2, 12, 2, 12));
		descricaoArea.setFocusable(false);
		descricaoArea.setRows(2);
		descricaoArea.setPreferredSize(new Dimension(260, 54));

		painelListaOpcoes.setLayout(new BoxLayout(painelListaOpcoes, BoxLayout.Y_AXIS));
		painelListaOpcoes.setOpaque(false);
		painelListaOpcoes.setBorder(BorderFactory.createEmptyBorder(2, 10, 2, 10));
		rolagemOpcoes = new JScrollPane(painelListaOpcoes);
		rolagemOpcoes.setBorder(null);
		rolagemOpcoes.setOpaque(false);
		rolagemOpcoes.getViewport().setOpaque(false);
		rolagemOpcoes.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		rolagemOpcoes.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		rolagemOpcoes.getVerticalScrollBar().setUnitIncrement(16);

		painelDados.setOpaque(false);
		painelDados.setBorder(BorderFactory.createEmptyBorder(2, 10, 6, 10));
		rolagemDados = new JScrollPane(painelDados);
		rolagemDados.setBorder(null);
		rolagemDados.setOpaque(false);
		rolagemDados.getViewport().setOpaque(false);
		rolagemDados.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		rolagemDados.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
		rolagemDados.setPreferredSize(new Dimension(300, 48));
		rolagemDados.setVisible(false);

		JPanel topoDecisao = new JPanel(new BorderLayout());
		topoDecisao.setOpaque(false);
		topoDecisao.add(tituloDecisaoLabel, BorderLayout.NORTH);
		topoDecisao.add(descricaoArea, BorderLayout.CENTER);
		painelDecisao.add(topoDecisao, BorderLayout.NORTH);
		painelDecisao.add(rolagemOpcoes, BorderLayout.CENTER);
		painelDecisao.add(rolagemDados, BorderLayout.SOUTH);
		painelDecisao.setOpaque(false);
		painelDecisao.setPreferredSize(new Dimension(260, 200));

		painelMesa.setOpaque(false);
		painelRegistro.setOpaque(false);
		JScrollPane rolagemMesa = rolagemTransparente(painelMesa);
		JScrollPane rolagemRegistro = rolagemTransparente(painelRegistro);

		feedbackLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11.5f));
		feedbackLabel.setForeground(EstiloComercioPorto.VERDE_OK);
		feedbackLabel.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
		feedbackLabel.setPreferredSize(new Dimension(260, 28));
		JPanel colunaDireita = new JPanel(new BorderLayout(0, 4));
		colunaDireita.setOpaque(false);
		colunaDireita.add(feedbackLabel, BorderLayout.NORTH);
		colunaDireita.add(rolagemRegistro, BorderLayout.CENTER);

		painelBotoes.setOpaque(false);
		painelBotoes.setLayout(new BoxLayout(painelBotoes, BoxLayout.Y_AXIS));
		botaoPrincipal.setAlignmentX(Component.CENTER_ALIGNMENT);
		botaoPrincipal.setPreferredSize(new Dimension(260, 46));
		botaoPrincipal.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
		botaoPrincipal.setFont(EstiloComercioPorto.fonte(Font.BOLD, 15f));
		botaoPrincipal.setName("confirmarCombate");
		botaoPrincipal.addActionListener(evento -> confirmar());
		botaoVoltar.setAlignmentX(Component.CENTER_ALIGNMENT);
		botaoVoltar.setPreferredSize(new Dimension(260, 36));
		botaoVoltar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
		botaoVoltar.setName("ocultarCombate");
		botaoVoltar.setToolTipText("Oculta a tela de combate; ela reabre quando houver nova decisão");
		botaoVoltar.addActionListener(evento -> ocultar());
		painelBotoes.add(botaoPrincipal);
		painelBotoes.add(Box.createVerticalStrut(8));
		painelBotoes.add(botaoVoltar);

		blocoEsquerdo.setOpaque(false);
		blocoEsquerdo.setLayout(new BoxLayout(blocoEsquerdo, BoxLayout.Y_AXIS));
		painelDecisao.setAlignmentX(Component.LEFT_ALIGNMENT);
		painelBotoes.setAlignmentX(Component.LEFT_ALIGNMENT);
		blocoEsquerdo.add(painelDecisao);
		blocoEsquerdo.add(Box.createVerticalStrut(10));
		blocoEsquerdo.add(painelBotoes);
		colunaEsquerda.setOpaque(false);
		colunaEsquerda.add(blocoEsquerdo, BorderLayout.NORTH);

		JPanel painelCombate = new JPanel(new LayoutTresColunas(10));
		painelCombate.setOpaque(false);
		painelCombate.add(colunaEsquerda);
		painelCombate.add(rolagemMesa);
		painelCombate.add(colunaDireita);

		painelResultadoRodape.setOpaque(false);
		JPanel areaResultado = new JPanel(new BorderLayout());
		areaResultado.setOpaque(false);
		areaResultado.add(painelResultado, BorderLayout.CENTER);
		areaResultado.add(painelResultadoRodape, BorderLayout.SOUTH);

		painelCentro.setOpaque(false);
		painelCentro.add(painelCombate, "combate");
		painelCentro.add(areaResultado, "encerrado");
		add(painelCentro, BorderLayout.CENTER);

		getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
				"mermar-ocultar-combate");
		getActionMap().put("mermar-ocultar-combate", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent evento) {
				ocultar();
			}
		});
		atualizarBotoes();
	}

	private static final class LayoutTresColunas implements java.awt.LayoutManager {

		private static final double PESO_ESQUERDA = 0.28;
		private static final double PESO_CENTRO = 0.44;
		private final int gap;

		LayoutTresColunas(int gap) {
			this.gap = gap;
		}

		@Override
		public void addLayoutComponent(String name, Component comp) {
		}

		@Override
		public void removeLayoutComponent(Component comp) {
		}

		@Override
		public Dimension preferredLayoutSize(java.awt.Container parent) {
			Insets insets = parent.getInsets();
			return new Dimension(insets.left + insets.right + 900 + gap * 2,
					insets.top + insets.bottom + 600);
		}

		@Override
		public Dimension minimumLayoutSize(java.awt.Container parent) {
			Insets insets = parent.getInsets();
			return new Dimension(insets.left + insets.right + 720 + gap * 2,
					insets.top + insets.bottom + 420);
		}

		@Override
		public void layoutContainer(java.awt.Container parent) {
			Insets insets = parent.getInsets();
			int largura = parent.getWidth() - insets.left - insets.right;
			int altura = parent.getHeight() - insets.top - insets.bottom;
			if (largura <= 0 || altura <= 0) {
				return;
			}
			Component[] componentes = parent.getComponents();
			int disponivel = Math.max(0, largura - gap * 2);
			int esquerda = (int) Math.round(disponivel * PESO_ESQUERDA);
			int centro = (int) Math.round(disponivel * PESO_CENTRO);
			int direita = Math.max(0, disponivel - esquerda - centro);
			int x = insets.left;
			int[] larguras = {esquerda, centro, direita};
			for (int i = 0; i < componentes.length && i < larguras.length; i++) {
				componentes[i].setBounds(x, insets.top, larguras[i], altura);
				x += larguras[i] + gap;
			}
		}
	}

	private static JScrollPane rolagemTransparente(JComponent conteudo) {
		JScrollPane rolagem = new JScrollPane(conteudo);
		rolagem.setBorder(null);
		rolagem.setOpaque(false);
		rolagem.getViewport().setOpaque(false);
		rolagem.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		rolagem.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		rolagem.getVerticalScrollBar().setUnitIncrement(16);
		return rolagem;
	}

	void iniciar(ModeloPartida estadoInicial) {
		iniciado = true;
		voltando = false;
		opcaoSelecionada = "";
		dadosMarcados.clear();
		assinaturaDecisao = "";
		assinaturaDados = "";
		registrarOuvinte();
		atualizar(estadoInicial);
	}

	void desativar() {
		if (assinatura != null) {
			assinatura.cancelar();
		}
		assinatura = null;
	}

	private void registrarOuvinte() {
		if (fonte == null || assinatura != null) {
			return;
		}
		assinatura = fonte.assinar(new OuvinteTelaPartida() {
			@Override
			public void aoAtualizarPartida(ModeloPartida modelo) {
				atualizar(modelo);
			}

			@Override
			public void aoReceberResultado(ModeloResultado resultado) {
				TelaCombate.this.aoReceberResultado(resultado);
			}

			@Override
			public void aoReceberErro(ErroJogo erro) {
				TelaCombate.this.aoReceberErro(erro);
			}
		});
	}

	void atualizar(ModeloPartida payloadRecebido) {
		payload = payloadRecebido == null ? ModeloPartida.vazia() : payloadRecebido;
		publica = payload.getObject("visaoPublica").orElse(ObjetoApresentacao.empty());
		privada = payload.getObject("visaoPrivada").orElse(ObjetoApresentacao.empty());
		String jogador = privada.getString("jogador").orElse("");
		if (!jogador.isBlank()) {
			meuId = jogador;
		}
		combate = publica.getObject("combate").orElse(ObjetoApresentacao.empty());
		tripulacaoCombate = publica.getObject("combateTripulacao")
				.orElse(ObjetoApresentacao.empty());
		saquePendente = privada.getObject("saquePendente").orElse(ObjetoApresentacao.empty());
		modoTripulacao = combate.isEmpty() && !tripulacaoCombate.isEmpty();
		emCombate = modoTripulacao || publica.getBoolean("emCombate").orElse(!combate.isEmpty()
				&& !combate.getBoolean("encerrado").orElse(true));
		encerrado = modoTripulacao ? false
				: !emCombate || combate.isEmpty() || combate.getBoolean("encerrado").orElse(true);
		lerCombate();
		if (modoTripulacao) {
			rodada = inteiro(tripulacaoCombate, "rodada", 0);
			agressorId = tripulacaoCombate.getString("primeiro").orElse("");
			defensorId = tripulacaoCombate.getString("segundo").orElse("");
			desfecho = tripulacaoCombate.getString("desfecho").orElse("");
			fase = "TRIPULACAO";
		}

		decision = payload.getObject("decisaoPendente")
				.or(() -> privada.getObject("decisaoPendente")).orElse(null);
		String id = decision == null ? "" : decision.getString("id").orElse("");
		boolean combateDecisao = id.startsWith("COMBATE_")
				|| id.startsWith(Partida.DECISAO_MISSAO_COMBATE_TRIPULACAO_ALMIRANTE);
		decisaoId = combateDecisao ? id : "";
		decisaoDescricao = combateDecisao ? decision.getString("descricao").orElse("") : "";
		opcoes = combateDecisao ? lerTextos(decision.getArray("opcoes").orElse(ListaApresentacao.empty()))
				: List.of();
		motivosOpcoes = combateDecisao
				? lerMapaTextos(decision.getObject("opcoesIndisponiveis").orElse(null))
				: Map.of();
		dadosSelecionaveis = combateDecisao
				? lerInteiros(decision.getArray("dadosSelecionaveis").orElse(ListaApresentacao.empty()))
				: List.of();
		aguardandoJogador = publica.getString("aguardandoJogador").orElse("");
		if (decisaoId.isBlank()) {
			limparSelecao();
		}
		atualizarOpcoes();
		atualizarDados();
		ajustarAlturaPaineis();
		posicionarBotoes(encerrado);

		layoutCentro.show(painelCentro, encerrado ? "encerrado" : "combate");
		atualizarTextosDecisao();
		atualizarBotoes();
		painelMesa.revalidate();
		painelRegistro.revalidate();
		painelDecisao.revalidate();
		revalidate();
		repaint();
	}

	private void posicionarBotoes(boolean noResultado) {
		JComponent destino = noResultado ? painelResultadoRodape : blocoEsquerdo;
		if (painelBotoes.getParent() != destino) {
			if (painelBotoes.getParent() != null) {
				painelBotoes.getParent().remove(painelBotoes);
			}
			painelResultadoRodape.removeAll();
			painelBotoes.setAlignmentX(Component.LEFT_ALIGNMENT);
			if (noResultado) {
				painelBotoes.setAlignmentX(Component.CENTER_ALIGNMENT);
				painelResultadoRodape.add(painelBotoes, BorderLayout.CENTER);
			} else {
				blocoEsquerdo.add(painelBotoes);
			}
		}
		int principalAltura = noResultado ? 50 : 46;
		int principalLargura = noResultado ? 420 : 260;
		botaoPrincipal.setPreferredSize(new Dimension(principalLargura, principalAltura));
		botaoPrincipal.setMaximumSize(new Dimension(noResultado ? principalLargura : Integer.MAX_VALUE,
				principalAltura));
		botaoPrincipal.setAlignmentX(Component.CENTER_ALIGNMENT);
		int voltarAltura = noResultado ? 38 : 36;
		int voltarLargura = noResultado ? 230 : 260;
		botaoVoltar.setPreferredSize(new Dimension(voltarLargura, voltarAltura));
		botaoVoltar.setMaximumSize(new Dimension(noResultado ? voltarLargura : Integer.MAX_VALUE,
				voltarAltura));
		botaoVoltar.setAlignmentX(Component.CENTER_ALIGNMENT);
		if (noResultado) {
			painelResultadoRodape.setBorder(BorderFactory.createEmptyBorder(10, 0, 8, 0));
		} else {
			painelResultadoRodape.setBorder(null);
		}
		painelBotoes.revalidate();
		painelBotoes.repaint();
	}

	private void ajustarAlturaPaineis() {
		int alturaMesa = 4 + ALTURA_CARD_NAVIO + GAP_MESA + ALTURA_DECLARACOES + GAP_MESA
				+ alturaTestes()
				+ (ultimaRodada != null && !ultimaRodada.isEmpty() ? GAP_MESA + ALTURA_ULTIMA_RODADA : 0)
				+ 6;
		painelMesa.setPreferredSize(new Dimension(500, Math.max(360, alturaMesa)));
		painelRegistro.revalidate();
	}

	private int alturaTestes() {
		int maxFaces = Math.max(facesDoTeste(testeAgressor).size(), facesDoTeste(testeDefensor).size());
		int linhas = maxFaces <= 6 ? 1 : (maxFaces <= 12 ? 2 : 3);
		return 62 + linhas * 25 + 8;
	}

	private void limparSelecao() {
		assinaturaDecisao = "|";
		assinaturaDados = "|";
		opcaoSelecionada = "";
		motivosOpcoes = Map.of();
		dadosMarcados.clear();
		painelListaOpcoes.removeAll();
		linhasOpcao.clear();
		painelDados.removeAll();
		rolagemDados.setVisible(false);
	}

	private void lerCombate() {
		numeroCombate = inteiro(combate, "numero", 0);
		rodada = inteiro(combate, "rodada", 0);
		fase = combate.getString("fase").orElse("");
		agressorId = combate.getString("agressor").orElse("");
		defensorId = combate.getString("defensor").orElse("");
		zonaId = combate.getString("zonaId").orElse("");
		zonaNome = combate.getString("zonaNome").filter(texto -> !texto.isBlank())
				.orElse("Mar das Antilhas");
		desfecho = combate.getString("desfecho").orElse("");
		motivoEncerramento = combate.getString("motivoEncerramento").orElse("");
		vencedor = combate.getString("vencedor").orElse("");
		perdedor = combate.getString("perdedor").orElse("");
		fugitivo = combate.getString("fugitivo").orElse("");
		papel = combate.getString("papel").orElse("");
		if (papel.isBlank() && !meuId.isBlank()) {
			if (meuId.equals(agressorId)) {
				papel = "AGRESSOR";
			} else if (meuId.equals(defensorId)) {
				papel = "DEFENSOR";
			}
		}
		participanteControlado = combate.getString("participanteControlado").orElse("");
		testeAgressor = combate.getObject("testeAgressor").orElse(null);
		testeDefensor = combate.getObject("testeDefensor").orElse(null);
		ultimaRodada = combate.getObject("ultimaRodada").orElse(null);
		impactosPendentes = inteiro(combate, "impactosPendentes", 0);
		lerProtecoesInicio();
		lerParticipantes();
		lerDeclaracoes();
		lerImpactos();
		lerEventos();
		lerRelatorioBatalha();
		corAgressor = ArtesMermar.corJogador(publica, agressorId);
		corDefensor = ArtesMermar.corJogador(publica, defensorId);
	}

	private void lerProtecoesInicio() {
		List<ProtecaoInicio> lidas = new ArrayList<>();
		for (ValorApresentacao valor : combate.getArray("protecoesInicioCombate")
				.orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao objeto) {
				String jogador = objeto.getString("jogador").orElse("");
				String carta = objeto.getString("carta").orElse("");
				String acao = objeto.getString("acao").orElse("");
				if (!carta.isBlank() || !acao.isBlank()) {
					lidas.add(new ProtecaoInicio(jogador, carta, acao));
				}
			}
		}
		protecoesInicio = List.copyOf(lidas);
	}

	private String textoProtecaoInicio() {
		if (protecoesInicio.isEmpty()) {
			return "";
		}
		List<String> partes = new ArrayList<>();
		for (ProtecaoInicio protecao : protecoesInicio) {
			String nome = protecao.carta().isBlank() ? "Proteção" : protecao.carta();
			String alvo = protecao.jogador().isBlank() ? ""
					: " de " + nomeParticipante(protecao.jogador());
			String acao = protecao.acao().isBlank() ? "" : " (" + protecao.acao() + ")";
			partes.add(nome + ": proteção ativa" + alvo + acao);
		}
		return String.join("; ", partes);
	}

	private void lerParticipantes() {
		List<Participante> lidos = new ArrayList<>();
		for (ValorApresentacao valor : combate.getArray("participantes").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao objeto) {
				lidos.add(participante(objeto));
			}
		}
		if (lidos.isEmpty()) {
			if (!agressorId.isBlank()) {
				lidos.add(participanteFallback(agressorId, "AGRESSOR"));
			}
			if (!defensorId.isBlank()) {
				lidos.add(participanteFallback(defensorId, "DEFENSOR"));
			}
		}
		participantes = List.copyOf(lidos);
	}

	private static Participante participante(ObjetoApresentacao objeto) {
		String id = objeto.getString("id").orElse("");
		return new Participante(id,
				objeto.getString("papel").orElse("AGRESSOR"),
				objeto.getString("tipo").orElse("JOGADOR"),
				objeto.getString("nome").orElse(id),
				objeto.getString("capitaoId").orElse(""),
				objeto.getString("capitaoNome").orElse(""),
				objeto.getString("nacionalidade").orElse(""),
				objeto.getString("categoria").orElse(""),
				objeto.getString("navioTipo").orElse(""),
				objeto.getString("navioTipoRotulo").orElse(""),
				inteiro(objeto, "casco", 0), inteiro(objeto, "cascoMax", 0),
				inteiro(objeto, "velame", 0), inteiro(objeto, "velameMax", 0),
				inteiro(objeto, "tripulacao", 0), inteiro(objeto, "tripulacaoMax", 0),
				inteiro(objeto, "canhoes", 0), inteiro(objeto, "canhoesMax", 0),
				inteiro(objeto, "carga", 0), inteiro(objeto, "cargaMax", 0),
				inteiro(objeto, "manobrabilidade", 0), inteiro(objeto, "navegacao", 0),
				inteiro(objeto, "lideranca", 0),
				objeto.getBoolean("afundado").orElse(false),
				lerTextos(objeto.getArray("destruidos").orElse(ListaApresentacao.empty())));
	}

	private Participante participanteFallback(String id, String papelParticipante) {
		String capitaoNome = "";
		String navioRotulo = "";
		for (ValorApresentacao valor : publica.getArray("navios").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao navio && id.equals(navio.getString("jogador").orElse(""))) {
				capitaoNome = navio.getObject("capitao")
						.flatMap(capitao -> capitao.getString("nome")).orElse("");
				navioRotulo = navio.getObject("navio")
						.flatMap(embarcacao -> embarcacao.getString("tipoRotulo")).orElse("");
			}
		}
		for (ValorApresentacao valor : publica.getArray("npcs").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao npc && id.equals(npc.getString("id").orElse(""))) {
				capitaoNome = npc.getString("capitao").orElse("");
				navioRotulo = npc.getString("embarcacaoRotulo").orElse("");
			}
		}
		return new Participante(id, papelParticipante, "JOGADOR", id, "", capitaoNome, "", "", "",
				navioRotulo, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, false, List.of());
	}

	private void lerDeclaracoes() {
		Map<String, String> lidas = new LinkedHashMap<>();
		ObjetoApresentacao objeto = combate.getObject("declaracoes").orElse(ObjetoApresentacao.empty());
		for (String chave : objeto.keys()) {
			String acao = objeto.getString(chave).orElse("");
			if (!acao.isBlank()) {
				lidas.put(chave, acao);
			}
		}
		declaracoes = Map.copyOf(lidas);
	}

	private void lerImpactos() {
		List<ObjetoApresentacao> lidos = new ArrayList<>();
		for (ValorApresentacao valor : combate.getArray("impactos").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao objeto) {
				lidos.add(objeto);
			}
		}
		impactos = List.copyOf(lidos);
	}

	private void lerEventos() {
		List<ObjetoApresentacao> todos = new ArrayList<>();
		for (ValorApresentacao valor : publica.getArray("eventos").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao evento) {
				todos.add(evento);
			}
		}
		int inicio = 0;
		for (int i = 0; i < todos.size(); i++) {
			if ("COMBATE_INICIO".equals(todos.get(i).getString("acao").orElse(""))) {
				inicio = i;
			}
		}
		List<String> lidos = new ArrayList<>();
		List<String> posBatalhaLidos = new ArrayList<>();
		for (int i = inicio; i < todos.size(); i++) {
			ObjetoApresentacao evento = todos.get(i);
			String acao = evento.getString("acao").orElse("");
			boolean especialista = "ESPECIALISTA".equals(acao);
			boolean posBatalhaEvento = especialista || Partida.ACAO_USAR_CARTA_GLORIA.equals(acao)
					|| "SUCESSAO".equals(acao);
			if (!acao.startsWith("COMBATE_") && !"HABILIDADE_CAPITAO".equals(acao) && !posBatalhaEvento) {
				continue;
			}
			String detalhe = evento.getString("detalhe").filter(texto -> !texto.isBlank())
					.orElseGet(() -> rotuloEventoCombate(acao));
			String amigavel = textoEventoAmigavel(detalhe);
			lidos.add(amigavel);
			if (posBatalhaEvento) {
				posBatalhaLidos.add(amigavel);
			}
		}
		ObjetoApresentacao retorno = privada.getObject("retornoPortoOrigem").orElse(null);
		if (retorno != null && !retorno.isEmpty()
				&& posBatalhaLidos.stream().noneMatch(linha -> linha.contains("Sobrevivente"))) {
			String linha = linhaRetornoSobrevivente(retorno);
			if (!linha.isBlank()) {
				posBatalhaLidos.add(linha);
			}
		}
		ObjetoApresentacao navioPreservado = privada.getObject("navioPreservado").orElse(null);
		if (navioPreservado != null && !navioPreservado.isEmpty()
				&& posBatalhaLidos.stream().noneMatch(linha -> linha.contains("Navio com uma história"))) {
			String linha = linhaNavioPreservado(navioPreservado);
			if (!linha.isBlank()) {
				posBatalhaLidos.add(linha);
			}
		}
		eventos = List.copyOf(lidos);
		posBatalha = List.copyOf(posBatalhaLidos);
	}

	private void lerRelatorioBatalha() {
		List<String> linhas = new ArrayList<>();
		for (ValorApresentacao valor : combate.getArray("rodadas")
				.orElse(ListaApresentacao.empty()).values()) {
			if (!(valor instanceof ObjetoApresentacao rodadaJson)) {
				continue;
			}
			int numero = inteiro(rodadaJson, "rodada", 1);
			String acaoA = rodadaJson.getString("acaoAgressor").orElse("");
			String acaoD = rodadaJson.getString("acaoDefensor").orElse("");
			linhas.add("Rodada " + numero + ": " + nomeParticipante(agressorId) + " "
					+ rotuloAcao(acaoA) + " • " + nomeParticipante(defensorId) + " "
					+ rotuloAcao(acaoD));

			ObjetoApresentacao testeA = rodadaJson.getObject("testeAgressor").orElse(null);
			ObjetoApresentacao testeD = rodadaJson.getObject("testeDefensor").orElse(null);
			if (testeA != null) {
				linhas.add("  Teste de " + periciaRotulo(testeA.getString("pericia").orElse("NAVEGACAO"))
						+ " - " + nomeParticipante(agressorId) + ": "
						+ inteiro(testeA, "sucessos", 0) + " sucesso(s)");
			}
			if (testeD != null) {
				linhas.add("  Teste de " + periciaRotulo(testeD.getString("pericia").orElse("NAVEGACAO"))
						+ " - " + nomeParticipante(defensorId) + ": "
						+ inteiro(testeD, "sucessos", 0) + " sucesso(s)");
			}
			int danosA = inteiro(rodadaJson, "impactosAgressor", 0);
			int danosD = inteiro(rodadaJson, "impactosDefensor", 0);
			linhas.add("  Danos: " + nomeParticipante(agressorId) + " causou " + danosA
					+ " • " + nomeParticipante(defensorId) + " causou " + danosD);
		}

		for (ObjetoApresentacao impacto : impactos) {
			String origem = impacto.getString("origem").orElse("");
			String alvo = impacto.getString("alvo").orElse("");
			String local = impacto.getString("localFinal")
					.or(() -> impacto.getString("localRolado")).orElse("");
			boolean anulado = impacto.getBoolean("anulado").orElse(false);
			boolean absorvido = impacto.getBoolean("absorvido").orElse(false);
			boolean refletido = impacto.getBoolean("refletido").orElse(false);
			String status = anulado ? " dano evitado" : (absorvido ? " dano absorvido" : " dano aplicado");
			linhas.add("  Impacto: " + nomeParticipante(refletido ? alvo : origem) + " -> "
					+ nomeParticipante(refletido ? origem : alvo) + " • "
					+ rotuloLocal(local) + status);
		}

		for (ValorApresentacao valor : publica.getArray("eventos").orElse(ListaApresentacao.empty()).values()) {
			if (!(valor instanceof ObjetoApresentacao evento)) {
				continue;
			}
			String acao = evento.getString("acao").orElse("");
			String detalhe = evento.getString("detalhe").filter(texto -> !texto.isBlank())
					.orElseGet(() -> rotuloEventoCombate(acao));
			String texto = textoEventoAmigavel(detalhe);
			if (texto.isBlank() || acao.equals("COMBATE_INICIO")
					|| acao.equals("COMBATE_DECLARACAO") || acao.equals("COMBATE_FINALIZADO")) {
				continue;
			}
			String categoria;
			String chave = acao.toUpperCase(Locale.ROOT);
			String textoBaixo = texto.toLowerCase(Locale.ROOT);
			if (chave.contains("GLORIA") || acao.equals("USAR_CARTA_GLORIA")
					|| textoBaixo.contains("carta de glória") || textoBaixo.contains("gloria")) {
				categoria = "Carta de glória";
			} else if (chave.contains("ARMA_ESPECIAL") || chave.contains("MODIFICACAO")
					|| chave.contains("CASCO_REFORCADO") || textoBaixo.contains("arma especial")
					|| textoBaixo.contains("ganchos") || textoBaixo.contains("modificação")
					|| textoBaixo.contains("casco reforçado")) {
				categoria = "Melhoria / arma";
			} else {
				categoria = "Efeito";
			}
			linhas.add("  " + categoria + ": " + texto);
		}
		if (linhas.isEmpty() && encerrado) {
			linhas.add("Nenhum detalhe de rodadas registrado.");
		}
		relatorioBatalha = List.copyOf(linhas);
		painelResultado.atualizarConteudo();
	}

	private String linhaNavioPreservado(ObjetoApresentacao navio) {
		String tipo = navio.getString("navioRotulo").orElse("");
		if (tipo.isBlank()) {
			tipo = navio.getString("navio").orElse("");
		}
		String zona = navio.getString("zonaNome").orElse("");
		if (zona.isBlank()) {
			String zonaId = navio.getString("zona").orElse("");
			zona = zonaId.isBlank() ? "" : RotulosMapa.nomeZona(catalogo, zonaId, zonaId);
		}
		int danoTotal = navio.getNumber("danoTotal").map(BigDecimal::intValue)
				.orElseGet(() -> somarDanos(navio.getObject("danos").orElse(ObjetoApresentacao.empty())));
		boolean escolha = navio.getBoolean("escolhaPendente").orElse(false);
		StringBuilder linha = new StringBuilder("Navio com uma história: ");
		linha.append(tipo.isBlank() ? "navio" : tipo).append(" preservada");
		linha.append(danoTotal <= 0 ? " (sem danos)" : " (danos: " + danoTotal + ")");
		if (!zona.isBlank()) {
			linha.append(" em ").append(zona);
		}
		linha.append(escolha
				? " — responda à decisão para o novo capitão iniciar com ele"
				: " — o novo capitão inicia com ele e a tripulação recuperada");
		return linha.toString();
	}

	private static int somarDanos(ObjetoApresentacao danos) {
		if (danos == null) {
			return 0;
		}
		int total = 0;
		for (String chave : danos.keys()) {
			total += danos.getNumber(chave).map(BigDecimal::intValue).orElse(0);
		}
		return total;
	}

	private String linhaRetornoSobrevivente(ObjetoApresentacao retorno) {
		String porto = retorno.getString("portoOrigem").orElse("");
		String portoNome = retorno.getString("portoOrigemNome").orElse("");
		if (portoNome.isBlank() && !porto.isBlank()) {
			portoNome = RotulosMapa.nomeZona(catalogo, porto, porto);
		}
		boolean escolha = retorno.getBoolean("escolhaPendente").orElse(false);
		StringBuilder linha = new StringBuilder(
				"Sobrevivente: capitão conservado; retorno no próximo turno");
		if (!portoNome.isBlank()) {
			linha.append(" no porto de origem (").append(portoNome).append(')');
		}
		linha.append(escolha ? " — escolha escuna ou caravela"
				: " com escolha de escuna ou caravela");
		return linha.toString();
	}

	private static final Pattern HABILIDADE_COM_TESTE = Pattern.compile(
			"Habilidade do capitão\\s+[A-Z0-9_]+:\\s*teste de\\s+(NAVEGACAO|RASTREAR|LIDERANCA|INFLUENCIA)\\b");
	private static final Pattern HABILIDADE_GENERICA = Pattern.compile(
			"Habilidade do capitão\\s+([A-Z0-9_]+)\\b:?");
	private static final Pattern CODIGO_INTERNO = Pattern.compile("\\b[A-Z][A-Z0-9]*(?:_[A-Z0-9]+)+\\b");
	private static final Pattern ID_CARTA = Pattern.compile("\\b(?:CARTA|ARMA)-[A-Z0-9_-]+\\b");
	private static final Pattern PALAVRA_ENUM = Pattern.compile(
			"\\b(CASCO|CARGA|MASTROS|TRIPULACAO|CANHOES|INFLUENCIA|NAVEGACAO|LIDERANCA|RASTREAR)\\b");

	private static final Map<String, String> ROTULOS_HABILIDADE = Map.ofEntries(
			Map.entry("MODIFICACOES_POR_UM_OURO", "Modificações por 1 ouro"),
			Map.entry("CARGA_ADICIONAL_E_MUNICOES_INICIAIS", "Carga adicional e munições iniciais"),
			Map.entry("REPARO_GRATUITO_PORTO_INGLES", "Reparo gratuito em porto inglês"),
			Map.entry("OURO_ENTERRADO_PORTO_ADICIONAL", "Ouro enterrado em porto adicional"),
			Map.entry("DADO_ADICIONAL_NAVEGACAO_NAO_PIRATAS", "Dado adicional de Navegação"),
			Map.entry("MUDAR_LOCAL_IMPACTO_UMA_VEZ_POR_BATALHA", "Mudar local do impacto"),
			Map.entry("EVITAR_IMPACTO_CANHAO_PIRATA_UMA_VEZ_POR_BATALHA",
					"Evitar impacto de canhão pirata"),
			Map.entry("DUAS_CARTAS_GLORIA_SEM_LIMITE_MAO", "Duas cartas de Glória sem limite de mão"),
			Map.entry("IGNORAR_TEMPESTADES", "Ignorar tempestades"),
			Map.entry("REPETIR_SUCESSOS_RASTREAR_PIRATAS", "Repetir sucessos ao rastrear piratas"),
			Map.entry("CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL", "Controlar movimento de navio espanhol"),
			Map.entry("DOIS_RUMORES_E_REPETIR_INFLUENCIA", "Dois rumores e repetir Influência"),
			Map.entry("ENTRAR_EM_QUALQUER_PORTO_COM_TESTE_INFLUENCIA",
					"Teste de Influência para aportar"),
			Map.entry("CARGA_ADICIONAL_PORTO_FRANCES_E_OURO_EXTRA_ACUCAR",
					"Carga adicional em porto francês"),
			Map.entry("COMPRAR_CARGA_EXTRA_PORTO_INGLES", "Comprar carga extra em porto inglês"),
			Map.entry("PEGAR_CARTAS_GLORIA_DESCARTADAS", "Pegar cartas de Glória descartadas"));

	private static final Map<String, String> ROTULOS_PALAVRA = Map.of(
			"CASCO", "Casco",
			"CARGA", "Carga",
			"MASTROS", "Velame",
			"TRIPULACAO", "Tripulação",
			"CANHOES", "Canhões",
			"INFLUENCIA", "Influência",
			"NAVEGACAO", "Navegação",
			"LIDERANCA", "Liderança",
			"RASTREAR", "Rastrear");

	private String textoEventoAmigavel(String texto) {
		if (texto == null || texto.isBlank()) {
			return "";
		}
		Matcher teste = HABILIDADE_COM_TESTE.matcher(texto);
		StringBuilder comTeste = new StringBuilder();
		while (teste.find()) {
			teste.appendReplacement(comTeste, Matcher.quoteReplacement(
					"Habilidade de Capitão: Teste de " + periciaRotulo(teste.group(1))));
		}
		teste.appendTail(comTeste);
		String tratado = comTeste.toString();
		Matcher habilidade = HABILIDADE_GENERICA.matcher(tratado);
		StringBuilder comHabilidade = new StringBuilder();
		while (habilidade.find()) {
			String codigo = habilidade.group(1);
			String rotulo = ROTULOS_HABILIDADE.getOrDefault(codigo, humanizarCodigo(codigo));
			habilidade.appendReplacement(comHabilidade,
					Matcher.quoteReplacement("Habilidade de Capitão (" + rotulo + "):"));
		}
		habilidade.appendTail(comHabilidade);
		tratado = comHabilidade.toString().replace("Habilidade do capitão", "Habilidade de Capitão");

		Matcher carta = ID_CARTA.matcher(tratado);
		StringBuilder comCartas = new StringBuilder();
		while (carta.find()) {
			String id = carta.group();
			String rotulo = rotuloArmaCurto(id);
			carta.appendReplacement(comCartas, Matcher.quoteReplacement(
					rotulo == null || rotulo.isBlank() || rotulo.equalsIgnoreCase(id)
							? humanizarCodigo(id) : rotulo));
		}
		carta.appendTail(comCartas);
		tratado = comCartas.toString();

		Matcher codigo = CODIGO_INTERNO.matcher(tratado);
		StringBuilder comCodigos = new StringBuilder();
		while (codigo.find()) {
			String achado = codigo.group();
			String rotulo = ROTULOS_HABILIDADE.getOrDefault(achado, humanizarCodigo(achado));
			codigo.appendReplacement(comCodigos, Matcher.quoteReplacement(rotulo));
		}
		codigo.appendTail(comCodigos);
		tratado = comCodigos.toString();

		Matcher palavra = PALAVRA_ENUM.matcher(tratado);
		StringBuilder comPalavras = new StringBuilder();
		while (palavra.find()) {
			palavra.appendReplacement(comPalavras,
					Matcher.quoteReplacement(ROTULOS_PALAVRA.getOrDefault(palavra.group(1), palavra.group(1))));
		}
		palavra.appendTail(comPalavras);
		tratado = comPalavras.toString();

		StringBuilder ids = new StringBuilder();
		for (Participante participante : participantes) {
			String id = participante.id();
			if (id.isBlank()) {
				continue;
			}
			if (ids.length() > 0) {
				ids.append('|');
			}
			ids.append(Pattern.quote(id));
		}
		if (ids.length() > 0) {
			Matcher participante = Pattern.compile("\\b(" + ids + ")\\b").matcher(tratado);
			StringBuilder comNomes = new StringBuilder();
			while (participante.find()) {
				participante.appendReplacement(comNomes,
						Matcher.quoteReplacement(nomeCurtoParticipante(participante.group(1))));
			}
			participante.appendTail(comNomes);
			tratado = comNomes.toString();
		}
		return tratado;
	}

	private static String periciaRotulo(String pericia) {
		String chave = pericia == null ? "" : pericia.trim().toUpperCase(Locale.ROOT);
		return switch (chave) {
		case "NAVEGACAO" -> "Navegação";
		case "RASTREAR" -> "Rastrear";
		case "LIDERANCA" -> "Liderança";
		case "INFLUENCIA" -> "Influência";
		default -> humanizarCodigo(chave);
		};
	}

	private static String humanizarCodigo(String codigo) {
		if (codigo == null || codigo.isBlank()) {
			return "";
		}
		String texto = codigo.trim().replace('_', ' ').toLowerCase(Locale.ROOT);
		return texto.isEmpty() ? "" : Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
	}

	private static String rotuloEventoCombate(String acao) {
		String chave = acao == null ? "" : acao.trim().toUpperCase(Locale.ROOT);
		return switch (chave) {
		case "COMBATE_INICIO" -> "Combate iniciado";
		case "COMBATE_INICIO_GLORIA" -> "Carta de glória no início do combate";
		case "COMBATE_ESCOLTA" -> "Escolta";
		case "COMBATE_ALERTA_PIRATA" -> "Alerta Pirata no combate";
		case "COMBATE_ALERTA_PIRATA_DERROTADO" -> "Alerta Pirata derrotado";
		case "COMBATE_REACAO_GLORIA" -> "Carta de glória em reação ao impacto";
		case "COMBATE_RECARGA_RAPIDA" -> "Recarga rápida";
		case "COMBATE_AJUSTE_SUCESSOS_GLORIA" -> "Carta de glória na disputa de Navegação";
		case "COMBATE_RERROLAGEM_GLORIA" -> "Carta de glória na repetição de Navegação";
		case "COMBATE_ABORDAGEM_CANCELADA" -> "Abordagem cancelada";
		case "COMBATE_ABORDAGEM_GANCHOS" -> "Abordagem protegida por Ganchos";
		case "COMBATE_DECLARACAO" -> "Ações declaradas";
		case "COMBATE_GANCHOS" -> "Uso de ganchos";
		case "COMBATE_ARMA_ESPECIAL" -> "Uso de arma especial";
		case "COMBATE_CASCO_REFORCADO" -> "Uso de casco reforçado";
		case "COMBATE_ESPECIALISTA" -> "Especialista em combate";
		case "ESPECIALISTA" -> "Especialista pós-batalha";
		case "USAR_CARTA_GLORIA" -> "Carta de glória pós-batalha";
		case "COMBATE_TRIPULACAO_ESPECIALISTA" -> "Especialista no combate de tripulação";
		case "COMBATE_TRIPULACAO_RERROLAGEM" -> "Rerrolagem de Liderança";
		case "COMBATE_TRIPULACAO_FIM" -> "Combate de tripulação";
		case "HABILIDADE_CAPITAO" -> "Habilidade de Capitão";
		default -> {
			String base = chave.startsWith("COMBATE_") ? chave.substring("COMBATE_".length()) : chave;
			yield humanizarCodigo(base);
		}
		};
	}

	private String nomeCurtoParticipante(String id) {
		Participante participante = participante(id);
		if (participante == null) {
			return id;
		}
		if (!participante.nome().isBlank() && !participante.nome().equals(participante.id())) {
			return participante.nome();
		}
		if (!participante.capitaoNome().isBlank()) {
			return participante.capitaoNome();
		}
		return participante.id();
	}

	List<String> eventosRegistro() {
		return eventos;
	}

	List<String> posBatalhaRegistro() {
		return posBatalha;
	}

	List<String> relatorioBatalha() {
		return relatorioBatalha;
	}

	private void atualizarOpcoes() {
		String assinatura = decisaoId + "|" + motivosOpcoes + "|" + String.join(",", opcoes);
		boolean rebuild = !assinatura.equals(assinaturaDecisao);
		assinaturaDecisao = assinatura;
		if (rebuild) {
			painelListaOpcoes.removeAll();
			linhasOpcao.clear();
			for (int i = 0; i < opcoes.size(); i++) {
				ItemOpcao linha = new ItemOpcao(opcoes.get(i));
				linhasOpcao.put(opcoes.get(i), linha);
				painelListaOpcoes.add(linha);
				if (i < opcoes.size() - 1) {
					painelListaOpcoes.add(Box.createVerticalStrut(6));
				}
			}
			painelListaOpcoes.revalidate();
			painelListaOpcoes.repaint();
			opcaoSelecionada = primeiraOpcaoHabilitada();
		}
		if (!opcoes.contains(opcaoSelecionada) || opcaoDesabilitada(opcaoSelecionada)) {
			opcaoSelecionada = primeiraOpcaoHabilitada();
		}
		for (ItemOpcao linha : linhasOpcao.values()) {
			linha.atualizarSelecao();
		}
		ajustarAlturaDecisao();
	}

	private void ajustarAlturaDecisao() {
		int visiveis = Math.min(Math.max(opcoes.size(), 1), 4);
		int alturaOpcoes = opcoes.isEmpty() ? 48
				: visiveis * 60 + Math.max(0, visiveis - 1) * 6 + 6;
		rolagemOpcoes.setPreferredSize(new Dimension(260, alturaOpcoes));
		int altura = 86 + 6 + alturaOpcoes;
		if (!dadosSelecionaveis.isEmpty() && rolagemDados.isVisible()) {
			altura += 6 + rolagemDados.getPreferredSize().height;
		}
		altura = Math.max(altura, 170);
		painelDecisao.setPreferredSize(new Dimension(260, altura));
		painelDecisao.setMaximumSize(new Dimension(Integer.MAX_VALUE, altura));
		painelDecisao.revalidate();
	}

	private void atualizarDados() {
		String assinatura = decisaoId + "|" + dadosSelecionaveis;
		boolean rebuild = !assinatura.equals(assinaturaDados);
		assinaturaDados = assinatura;
		if (rebuild) {
			painelDados.removeAll();
			dadosMarcados.clear();
			ObjetoApresentacao teste = testeDoMeuParticipante();
			List<ObjetoApresentacao> faces = facesDoTeste(teste);
			for (Integer indice : dadosSelecionaveis) {
				BotaoDado botao = new BotaoDado(rotuloDado(indice, faces));
				botao.setName("dadoCombate:" + indice);
				botao.setToolTipText("Selecione os dados a repetir (vazio = todos)");
				botao.addActionListener(evento -> {
					if (botao.isSelected()) {
						dadosMarcados.add(indice);
					} else {
						dadosMarcados.remove(indice);
					}
				});
				painelDados.add(botao);
			}
			painelDados.revalidate();
			painelDados.repaint();
		}
		int linhas = Math.max(1, (dadosSelecionaveis.size() + 1) / 2);
		rolagemDados.setPreferredSize(new Dimension(260, linhas * 34 + 16));
		rolagemDados.setVisible(!dadosSelecionaveis.isEmpty());
		boolean habilitado = minhaDecisao();
		for (java.awt.Component componente : painelDados.getComponents()) {
			componente.setEnabled(habilitado);
		}
		ajustarAlturaDecisao();
	}

	private ObjetoApresentacao testeDoMeuParticipante() {
		if (decisaoId.startsWith("COMBATE_GLORIA_DADOS_AGRESSOR_")) {
			return testeAgressor;
		}
		if (decisaoId.startsWith("COMBATE_GLORIA_DADOS_DEFENSOR_")) {
			return testeDefensor;
		}
		if (decisaoId.startsWith(Partida.DECISAO_COMBATE_TRIPULACAO_GLORIA_DADOS)) {
			return testeTripulacaoDoAlvo();
		}
		Participante meu = meuParticipante();
		if (meu == null) {
			return null;
		}
		return "AGRESSOR".equals(meu.papel()) ? testeAgressor : testeDefensor;
	}

	private ObjetoApresentacao testeTripulacaoDoAlvo() {
		ObjetoApresentacao tripulacao = publica.getObject("combateTripulacao").orElse(null);
		if (tripulacao == null) {
			return null;
		}
		String primeiro = tripulacao.getString("primeiro").orElse("");
		String segundo = tripulacao.getString("segundo").orElse("");
		boolean alvoProprio = decisaoId.contains("_DADOS_" + Partida.OPCAO_RERROLAR_TESTE_PROPRIO + "_");
		String alvo = alvoProprio ? meuId : (meuId.equals(primeiro) ? segundo : primeiro);
		if (alvo == null || alvo.isBlank()) {
			return null;
		}
		return ultimoTesteTripulacaoDe(alvo);
	}

	private ObjetoApresentacao testeTripulacaoProprio() {
		ObjetoApresentacao tripulacao = publica.getObject("combateTripulacao").orElse(null);
		if (tripulacao == null || meuId.isBlank()) {
			return null;
		}
		String primeiro = tripulacao.getString("primeiro").orElse("");
		String segundo = tripulacao.getString("segundo").orElse("");
		if (!meuId.equals(primeiro) && !meuId.equals(segundo)) {
			return null;
		}
		return ultimoTesteTripulacaoDe(meuId);
	}

	private ObjetoApresentacao ultimoTesteTripulacaoDe(String alvo) {
		ObjetoApresentacao encontrado = null;
		for (ValorApresentacao valor : publica.getArray("testesPericia")
				.orElse(ListaApresentacao.empty()).values()) {
			if (!(valor instanceof ObjetoApresentacao teste)) {
				continue;
			}
			if (!alvo.equals(teste.getString("jogador").orElse(""))) {
				continue;
			}
			if (!Partida.CONTEXTO_COMBATE_TRIPULACAO
					.equalsIgnoreCase(teste.getString("contexto").orElse(""))) {
				continue;
			}
			encontrado = teste;
		}
		return encontrado;
	}

	private String rotuloDadoTripulacaoProprio(int indice) {
		if (indice < 0) {
			return "";
		}
		List<ObjetoApresentacao> faces = facesDoTeste(testeTripulacaoProprio());
		return indice < faces.size() ? rotuloDado(indice, faces) : "";
	}

	private static int indiceDadoEspecialista(String opcao) {
		String prefixo = EfeitoCombateTripulacaoEspecialista.OPCAO_RERROLAR_LIDERANCA + "@";
		if (opcao == null || !opcao.startsWith(prefixo)) {
			return -1;
		}
		try {
			return Integer.parseInt(opcao.substring(prefixo.length()).trim());
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	private static List<ObjetoApresentacao> facesDoTeste(ObjetoApresentacao teste) {
		List<ObjetoApresentacao> faces = new ArrayList<>();
		if (teste == null) {
			return faces;
		}
		for (ValorApresentacao valor : teste.getArray("dados").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao objeto) {
				faces.add(objeto);
			}
		}
		return faces;
	}

	private static String rotuloDado(int indice, List<ObjetoApresentacao> faces) {
		String base = "Dado " + (indice + 1);
		if (indice < 0 || indice >= faces.size()) {
			return base;
		}
		ObjetoApresentacao face = faces.get(indice);
		boolean sucesso = face.getBoolean("sucesso").orElse(false);
		int valor = inteiro(face, "valorNumerico", 0);
		return base + (sucesso ? " (sucesso)" : " (" + valor + ")");
	}

	private void atualizarTextosDecisao() {
		if (encerrado) {
			return;
		}
		if (minhaDecisao()) {
			tituloDecisaoLabel.setText("SUA DECISÃO");
			tituloDecisaoLabel.setForeground(EstiloComercioPorto.OURO_CLARO);
			descricaoArea.setText(decisaoDescricao.isBlank() ? "Escolha uma opção." : decisaoDescricao);
		} else if (!aguardandoJogador.isBlank()) {
			tituloDecisaoLabel.setText("AGUARDANDO ADVERSÁRIO");
			tituloDecisaoLabel.setForeground(EstiloComercioPorto.CREME);
			String nome = nomeParticipante(aguardandoJogador);
			descricaoArea.setText("Aguardando a decisão de " + nome
					+ ". O combate continua automaticamente quando o adversário confirmar.");
		} else {
			tituloDecisaoLabel.setText("COMBATE EM ANDAMENTO");
			tituloDecisaoLabel.setForeground(EstiloComercioPorto.CREME);
			descricaoArea.setText("Nenhuma decisão pendente para você neste momento.");
		}
	}

	private String nomeParticipante(String id) {
		if (id == null || id.isBlank()) {
			return "?";
		}
		Participante participante = participante(id);
		if (participante == null) {
			return id;
		}
		String nome = participante.nome().isBlank() ? participante.id() : participante.nome();
		String capitao = participante.capitaoNome();
		if (capitao.isBlank() || "NPC".equals(participante.tipo())) {
			return nome;
		}
		return nome + " (" + capitao + ")";
	}

	private Participante participante(String id) {
		if (id == null) {
			return null;
		}
		for (Participante participante : participantes) {
			if (id.equals(participante.id())) {
				return participante;
			}
		}
		return null;
	}

	static Participante paraTestes(ObjetoApresentacao objeto) {
		return participante(objeto);
	}

	private Participante meuParticipante() {
		if ("AGRESSOR".equals(papel)) {
			return participante(agressorId);
		}
		if ("DEFENSOR".equals(papel)) {
			return participante(defensorId);
		}
		if ("CONTROLADOR_NPC".equals(papel) && !participanteControlado.isBlank()) {
			return participante(participanteControlado);
		}
		return null;
	}

	private Participante oponente() {
		Participante meu = meuParticipante();
		if (meu == null) {
			return null;
		}
		return participante(meu.id().equals(agressorId) ? defensorId : agressorId);
	}

	private boolean minhaDecisao() {
		if (decisaoId.isBlank() || decision == null) {
			return false;
		}
		String jogador = decision.getString("jogador").orElse("");
		return jogador.isBlank() || meuId.isBlank() || jogador.equals(meuId);
	}

	private boolean podeResolver() {
		if (enviador == null || decision == null) {
			return false;
		}
		String jogadorDecisao = decision.getString("jogador").orElse("");
		return PrevisaoCombate.resolverDecisao(decisaoId, jogadorDecisao, meuId, encerrado).disponivel();
	}

	private String opcaoEfetiva() {
		if (!opcaoSelecionada.isBlank() && opcoes.contains(opcaoSelecionada)
				&& !opcaoDesabilitada(opcaoSelecionada)) {
			return opcaoSelecionada;
		}
		return primeiraOpcaoHabilitada();
	}

	private boolean opcaoDesabilitada(String opcao) {
		if (opcao == null || opcao.isBlank()) {
			return true;
		}
		return motivosOpcoes.containsKey(opcao)
				|| opcao.endsWith("@" + EfeitoEscoltaGloria.SUFIXO_INDISPONIVEL);
	}

	private String primeiraOpcaoHabilitada() {
		for (String opcao : opcoes) {
			if (!opcaoDesabilitada(opcao)) {
				return opcao;
			}
		}
		return "";
	}

	private void atualizarBotoes() {
		if (encerrado) {
			botaoPrincipal.setText("VOLTAR AO TABULEIRO");
			botaoPrincipal.setEnabled(!voltando);
			botaoVoltar.setVisible(false);
			botaoVoltar.setEnabled(false);
			return;
		}
		botaoVoltar.setVisible(true);
		botaoVoltar.setEnabled(!voltando);
		if (!minhaDecisao()) {
			botaoPrincipal.setText(aguardandoJogador.isBlank() ? "SEM DECISÃO PENDENTE"
					: "AGUARDANDO " + nomeParticipante(aguardandoJogador).toUpperCase(Locale.ROOT));
			botaoPrincipal.setEnabled(false);
			return;
		}
		String opcao = opcaoEfetiva();
		botaoPrincipal.setText(opcao.isBlank() ? "SELECIONE UMA OPÇÃO"
				: "CONFIRMAR: " + rotuloOpcao(opcao));
		botaoPrincipal.setEnabled(!voltando && !opcao.isBlank() && podeResolver());
	}

	void selecionarOpcao(String opcao) {
		if (opcao == null || !opcoes.contains(opcao) || opcaoDesabilitada(opcao)) {
			return;
		}
		opcaoSelecionada = opcao;
		for (ItemOpcao linha : linhasOpcao.values()) {
			linha.atualizarSelecao();
		}
		atualizarBotoes();
		repaint();
	}

	void alternarDado(int indice) {
		if (!dadosSelecionaveis.contains(indice)) {
			return;
		}
		if (!dadosMarcados.remove(indice)) {
			dadosMarcados.add(indice);
		}
		for (java.awt.Component componente : painelDados.getComponents()) {
			if (componente instanceof JToggleButton botao
					&& ("dadoCombate:" + indice).equals(botao.getName())) {
				botao.setSelected(dadosMarcados.contains(indice));
			}
		}
		repaint();
	}

	void confirmar() {
		if (encerrado) {
			concluirEVoltar();
			return;
		}
		if (!minhaDecisao()) {
			if (!aguardandoJogador.isBlank()) {
				mostrarFeedback("Aguardando a decisão de " + nomeParticipante(aguardandoJogador) + ".",
						EstiloComercioPorto.CREME);
			} else {
				mostrarErro("Nenhuma decisão de combate pendente para você.");
			}
			return;
		}
		if (!podeResolver()) {
			mostrarErro("Sem conexão ativa para enviar a decisão.");
			return;
		}
		String opcao = opcaoEfetiva();
		if (opcao.isBlank()) {
			mostrarErro("Selecione uma opção de combate.");
			return;
		}
		enviarDecisao(opcao);
	}

	private void enviarDecisao(String opcao) {
		EventoJogo payloadComando = new EventoJogo.ResolverDecisao(decisaoId, opcao,
				new ArrayList<>(dadosMarcados));
		mostrarFeedback("Enviando: " + rotuloOpcao(opcao) + "...", EstiloComercioPorto.CREME);
		Thread.ofVirtual().name("mermar-combate-decisao").start(() -> {
			try {
				enviador.enviar(payloadComando);
			} catch (Exception e) {
				String mensagem = e.getMessage() == null || e.getMessage().isBlank()
						? e.getClass().getSimpleName() : e.getMessage();
				LOG.debug("Falha ao enviar decisão do combate naval", e);
				SwingUtilities.invokeLater(() -> mostrarErro("Falha ao enviar: " + mensagem));
			}
		});
	}

	private void enviarSaqueResultado(String modo) {
		if (enviador == null) {
			mostrarErro("Sem conexão ativa para reivindicar o espólio.");
			return;
		}
		EventoJogo payloadComando = new EventoJogo.AplicarSaque(modo);
		mostrarFeedback("Enviando: " + ("CAPTURAR".equals(modo)
				? "reivindicar embarcação" : "reivindicar espólio") + "...",
				EstiloComercioPorto.CREME);
		Thread.ofVirtual().name("mermar-combate-saque").start(() -> {
			try {
				enviador.enviar(payloadComando);
			} catch (Exception e) {
				String mensagem = e.getMessage() == null || e.getMessage().isBlank()
						? e.getClass().getSimpleName() : e.getMessage();
				LOG.debug("Falha ao enviar saque do combate naval", e);
				SwingUtilities.invokeLater(() -> mostrarErro("Falha ao reivindicar espólio: " + mensagem));
			}
		});
	}

	private void enviarSaqueSelecaoResultado(int ouro, List<String> cargas, List<String> cartas,
			boolean rumor, List<String> armas, List<String> especialistas) {
		if (enviador == null) {
			mostrarErro("Sem conexão ativa para reivindicar o espólio.");
			return;
		}
		EventoJogo payloadComando = new EventoJogo.AplicarSaqueSelecao(ouro, cargas, cartas, rumor,
				armas, especialistas, false);
		mostrarFeedback("Enviando seleção do espólio...", EstiloComercioPorto.CREME);
		Thread.ofVirtual().name("mermar-combate-saque").start(() -> {
			try {
				enviador.enviar(payloadComando);
			} catch (Exception e) {
				String mensagem = e.getMessage() == null || e.getMessage().isBlank()
						? e.getClass().getSimpleName() : e.getMessage();
				LOG.debug("Falha ao enviar seleção de saque do combate naval", e);
				SwingUtilities.invokeLater(() -> mostrarErro(
						"Falha ao reivindicar espólio: " + mensagem));
			}
		});
	}

	void ocultar() {
		if (encerrado) {
			concluirEVoltar();
			return;
		}
		if (voltando) {
			return;
		}
		aoVoltar.run();
	}

	private void concluirEVoltar() {
		if (voltando) {
			return;
		}
		voltando = true;
		atualizarBotoes();
		desativar();
		if (encerrado && enviador != null) {
			Thread.ofVirtual().name("mermar-confirmar-relatorio-combate").start(() -> {
				try {
					enviador.enviar(new EventoJogo.ConfirmarRelatorioBatalha());
				} catch (Exception e) {
					LOG.debug("Falha ao confirmar relatório do combate naval", e);
				}
			});
		}
		aoVoltar.run();
	}

	void aoReceberErro(ErroJogo erro) {
		String codigo = erro == null ? "ERRO" : erro.codigo();
		String mensagem = erro == null || erro.mensagem().isBlank() ? "Falha no comando" : erro.mensagem();
		mostrarErro(codigo + ": " + mensagem);
	}

	private void mostrarErro(String texto) {
		mostrarFeedback(texto, EstiloComercioPorto.VERMELHO_ERRO);
	}

	private void mostrarFeedback(String texto, Color cor) {
		feedbackLabel.setText(texto == null ? "" : texto);
		feedbackLabel.setForeground(cor);
		feedbackLabel.setToolTipText(texto);
		if (cor != null && cor.equals(EstiloComercioPorto.VERMELHO_ERRO)) {
			notificador.erro(texto);
		}
		feedbackLabel.repaint();
	}

	@Override
	public void definirNotificador(Notificador notificador) {
		this.notificador = notificador == null ? new Notificador() : notificador;
	}

	void aoReceberResultado(ModeloResultado resultado) {
		if (resultado == null) {
			return;
		}
		if (resultado.duplicado()) {
			mostrarFeedback("Comando já aplicado anteriormente (duplicado ignorado).",
					EstiloComercioPorto.CREME);
		} else if (resultado.aplicado()) {
			mostrarFeedback("Decisão de combate enviada.", EstiloComercioPorto.VERDE_OK);
		} else {
			mostrarErro("Comando não aplicado.");
		}
	}

	// ---- Rótulos de domínio ----

	private String rotuloOpcao(String opcao) {
		if (opcao == null || opcao.isBlank()) {
			return "";
		}
		if (decisaoEscolta() && opcao.startsWith("CARTA-GLORIA-")) {
			String nome = nomeCartaGloriaDecisao(opcao).toUpperCase(Locale.ROOT);
			if (opcao.endsWith("@" + EfeitoEscoltaGloria.SUFIXO_INDISPONIVEL)) {
				return nome + " — INDISPONÍVEL";
			}
			String resto = opcao.substring(opcao.indexOf('@') + 1);
			int separador = resto.indexOf('@');
			if (separador > 0) {
				String acao = resto.substring(0, separador);
				String npc = resto.substring(separador + 1);
				String acaoRotulo = "LUTAR".equalsIgnoreCase(acao) ? "LUTAR NO LUGAR" : "EVITAR BATALHA";
				return "USAR " + nome + " — " + acaoRotulo + " (" + nomeNpcDecisao(npc) + ")";
			}
			return "USAR " + nome;
		}
		if (decisaoCombateTripulacaoMissao()) {
			if (EfeitoMissao.OPCAO_INTERROMPER_COMBATE_TRIPULACAO.equals(opcao)) {
				return "INTERROMPER/FUGIR (CONCLUI A MISSÃO)";
			}
			if (EfeitoMissao.OPCAO_CONTINUAR_COMBATE_TRIPULACAO.equals(opcao)) {
				return "CONTINUAR O COMBATE";
			}
		}
		if (decisaoNavioMissao()) {
			if (Partida.OPCAO_NAO_USAR.equals(opcao)) {
				return "USAR MEU NAVIO";
			}
			if (opcao.startsWith(EfeitoCombateNavioMissao.PREFIXO_OPCAO_USAR)) {
				String npc = opcao.substring(EfeitoCombateNavioMissao.PREFIXO_OPCAO_USAR.length());
				return "USAR " + EfeitoCombateNavioMissao.NOME_ALERTA_PIRATA.toUpperCase(Locale.ROOT)
						+ " (" + nomeNpcDecisao(npc) + ")";
			}
		}
		if (decisaoId.startsWith("COMBATE_INICIO_") && isAcaoCombate(opcao)) {
			return "PROTEGER " + opcao;
		}
		if (decisaoReacaoImpacto() && opcao.startsWith("CARTA-GLORIA-")) {
			return "USAR " + nomeCartaGloriaDecisao(opcao).toUpperCase(Locale.ROOT);
		}
		if (decisaoRecargaRapida() && opcao.startsWith("CARTA-GLORIA-")) {
			return "USAR " + nomeCartaGloriaDecisao(opcao).toUpperCase(Locale.ROOT);
		}
		if (decisaoEvitarAbordagem() && opcao.startsWith("CARTA-GLORIA-")) {
			return "USAR " + nomeCartaGloriaDecisao(opcao).toUpperCase(Locale.ROOT);
		}
		if (decisaoAjusteSucessos() && opcao.startsWith("CARTA-GLORIA-")) {
			String nome = nomeCartaGloriaDecisao(opcao).toUpperCase(Locale.ROOT);
			if (opcao.endsWith("@ADICIONAR_SUCESSO_PROPRIO")) {
				return "USAR " + nome + " — +1 SUCESSO PRÓPRIO";
			}
			if (opcao.endsWith("@REMOVER_SUCESSO_OPONENTE")) {
				return "USAR " + nome + " — −1 SUCESSO DO OPONENTE";
			}
			return "USAR " + nome;
		}
		if (decisaoId.startsWith(Partida.DECISAO_COMBATE_TRIPULACAO_GLORIA)
				&& opcao.startsWith(EfeitoCombateTripulacaoEspecialista.OPCAO_RERROLAR_LIDERANCA + "@")) {
			int indice = indiceDadoEspecialista(opcao);
			return "REPETIR 1 DADO (MESTRE DAS ARMAS)"
					+ (indice >= 0 ? " — DADO " + (indice + 1) : "");
		}
		if (decisaoId.startsWith(Partida.DECISAO_COMBATE_TRIPULACAO_GLORIA)
				&& opcao.startsWith("CARTA-GLORIA-") && opcao.contains("@")) {
			String nome = nomeCartaGloriaDecisao(opcao).toUpperCase(Locale.ROOT);
			return nome + " — "
					+ (opcao.endsWith("@" + Partida.OPCAO_RERROLAR_TESTE_PROPRIO)
							? "REPETIR MEU TESTE" : "REPETIR TESTE DO OPONENTE");
		}
		if ("ATIRAR".equals(opcao)) {
			return "ATIRAR";
		}
		if ("ABORDAR".equals(opcao)) {
			return "ABORDAR";
		}
		if ("FUGIR".equals(opcao)) {
			return "FUGIR";
		}
		if (Partida.OPCAO_USAR_PUAS.equals(opcao)) {
			return "USAR PUAS";
		}
		if (Partida.OPCAO_USAR_GANCHOS.equals(opcao)) {
			return "USAR GANCHOS";
		}
		if (Partida.OPCAO_USAR_HABILIDADE.equals(opcao)) {
			return "USAR HABILIDADE";
		}
		if (Partida.OPCAO_USAR_CASCO_REFORCADO.equals(opcao)) {
			return "USAR CASCO REFORÇADO";
		}
		if (Partida.OPCAO_USAR_ESPECIALISTA_IMPACTO.equals(opcao)) {
			return "USAR MESTRE ATIRADOR";
		}
		if (decisaoRepeticaoLocalImpacto()
				&& EfeitoLocalImpactoEspecialista.OPCAO_REPETIR_LOCALIZACAO.equals(opcao)) {
			return "REPETIR LOCALIZAÇÃO (CAPITÃO ATIRADOR)";
		}
		if (Partida.OPCAO_NAO_USAR.equals(opcao)) {
			return "NÃO USAR";
		}
		if (Partida.ACAO_USAR_CARTA_GLORIA.equals(opcao)) {
			return "USAR CARTA DE GLÓRIA";
		}
		if (decisaoGloriaNavegacao() && opcao.startsWith("CARTA-GLORIA-") && opcao.contains("@")
				&& EfeitoCarta.RERROLAR_CANHAO.equals(efeitoCartaOpcao(opcao))) {
			String nome = nomeCartaGloriaDecisao(opcao).toUpperCase(Locale.ROOT);
			return nome + " — "
					+ (alvoEhMeuTeste(opcao) ? "REPETIR MEU TESTE" : "FORÇAR OPONENTE");
		}
		if (opcao.startsWith("CARTA-GLORIA-") && opcao.contains("@")) {
			return "RERROLAR: " + nomeParticipante(opcao.endsWith("@AGRESSOR") ? agressorId : defensorId);
		}
		if (opcao.startsWith("ESPECIALISTA@")) {
			return "MESTRE EM VELEJAR: RERROLAR "
					+ nomeParticipante(opcao.endsWith("@AGRESSOR") ? agressorId : defensorId);
		}
		if (ehLocalImpacto(opcao)) {
			return "ATINGIR " + rotuloLocal(opcao).toUpperCase(Locale.ROOT);
		}
		if (ehArmaEspecial(opcao)) {
			return "USAR ARMA: " + rotuloArmaCurto(opcao);
		}
		return opcao;
	}

	private String subtituloOpcao(String opcao) {
		if (opcao == null || opcao.isBlank()) {
			return "";
		}
		if (decisaoEscolta()) {
			if (Partida.OPCAO_NAO_USAR.equals(opcao)) {
				return "Mantém a carta na mão e segue com o combate";
			}
			String motivo = motivosOpcoes.get(opcao);
			if (motivo != null && !motivo.isBlank()) {
				return "Indisponível: " + motivo;
			}
			if (opcao.endsWith("@" + EfeitoEscoltaGloria.SUFIXO_INDISPONIVEL)) {
				return "Requisitos da Escolta não atendidos";
			}
			if (opcao.contains("@LUTAR@")) {
				return "Paga 5 ouros; o navio naval luta no lugar do jogador contra o oponente";
			}
			if (opcao.contains("@EVITAR@")) {
				return "Paga 5 ouros; evita a batalha contra o pirata e cancela o encontro";
			}
		}
		if (decisaoCombateTripulacaoMissao()) {
			if (EfeitoMissao.OPCAO_INTERROMPER_COMBATE_TRIPULACAO.equals(opcao)) {
				return "Encerra o combate sem vencedor, resgata a pessoa e conclui a missão com +15 ouros";
			}
			if (EfeitoMissao.OPCAO_CONTINUAR_COMBATE_TRIPULACAO.equals(opcao)) {
				return "Disputa a próxima rodada do combate de tripulação";
			}
		}
		if (decisaoNavioMissao()) {
			if (Partida.OPCAO_NAO_USAR.equals(opcao)) {
				return "Segue com o seu próprio navio";
			}
			if (opcao.startsWith(EfeitoCombateNavioMissao.PREFIXO_OPCAO_USAR)) {
				return "Move o " + EfeitoCombateNavioMissao.NOME_ALERTA_PIRATA
						+ " para a sua zona e luta com os atributos dele; se for derrotado, o combate continua com o seu navio";
			}
		}
		if (decisaoId.startsWith("COMBATE_INICIO_") && isAcaoCombate(opcao)) {
			return "Neblina protege esta ação na 1ª rodada (armas de longo alcance bloqueadas)";
		}
		if (decisaoReacaoImpacto() && opcao.startsWith("CARTA-GLORIA-")) {
			return "Cancela o impacto recebido e o aplica ao atacante no mesmo local";
		}
		if (decisaoReacaoImpacto() && Partida.OPCAO_NAO_USAR.equals(opcao)) {
			return "Mantém o impacto no seu navio";
		}
		if (decisaoRecargaRapida() && opcao.startsWith("CARTA-GLORIA-")) {
			return "Rola os dados de recarga; cada sucesso gera um novo impacto no oponente com nova localização";
		}
		if (decisaoRecargaRapida() && Partida.OPCAO_NAO_USAR.equals(opcao)) {
			return "Segue sem usar a recarga rápida";
		}
		if (decisaoRepeticaoLocalImpacto()
				&& EfeitoLocalImpactoEspecialista.OPCAO_REPETIR_LOCALIZACAO.equals(opcao)) {
			return "Repete 1 dado de localização de impacto; a nova localização substitui a sorteada";
		}
		if (decisaoRepeticaoLocalImpacto() && Partida.OPCAO_NAO_USAR.equals(opcao)) {
			return "Mantém a localização sorteada";
		}
		if (decisaoEvitarAbordagem() && opcao.startsWith("CARTA-GLORIA-")) {
			return "Cancela a abordagem bem-sucedida; o combate naval continua";
		}
		if (decisaoEvitarAbordagem() && Partida.OPCAO_NAO_USAR.equals(opcao)) {
			return "Aceita a abordagem e inicia o combate de tripulação";
		}
		if (decisaoAjusteSucessos() && opcao.endsWith("@ADICIONAR_SUCESSO_PROPRIO")) {
			return "Adiciona 1 sucesso ao seu teste de Navegação na disputa";
		}
		if (decisaoAjusteSucessos() && opcao.endsWith("@REMOVER_SUCESSO_OPONENTE")) {
			return "Remove 1 sucesso do teste de Navegação do oponente";
		}
		if (decisaoAjusteSucessos() && Partida.OPCAO_NAO_USAR.equals(opcao)) {
			return "Mantém o resultado original da disputa de Navegação";
		}
		if (decisaoId.startsWith(Partida.DECISAO_COMBATE_TRIPULACAO_GLORIA)
				&& opcao.startsWith(EfeitoCombateTripulacaoEspecialista.OPCAO_RERROLAR_LIDERANCA + "@")) {
			int indice = indiceDadoEspecialista(opcao);
			String dado = rotuloDadoTripulacaoProprio(indice);
			return "Repete 1 dado próprio do teste de Liderança (1 uso por rodada)"
					+ (dado.isBlank() ? "" : " — " + dado);
		}
		if (decisaoId.startsWith(Partida.DECISAO_COMBATE_TRIPULACAO_GLORIA)
				&& opcao.startsWith("CARTA-GLORIA-") && opcao.contains("@")) {
			return opcao.endsWith("@" + Partida.OPCAO_RERROLAR_TESTE_PROPRIO)
					? "Repete os dados de Liderança selecionados do seu teste"
					: "Repete os dados de Liderança selecionados do teste do oponente";
		}
		if (decisaoId.startsWith(Partida.DECISAO_COMBATE_TRIPULACAO_GLORIA)
				&& Partida.OPCAO_NAO_USAR.equals(opcao)) {
			return "Mantém os testes de Liderança sem rerrolagem";
		}
		if ("ATIRAR".equals(opcao)) {
			return "Causa impactos pelos sucessos de Navegação; o alvo rola a localização";
		}
		if ("ABORDAR".equals(opcao)) {
			return "Disputa de sucessos de Navegação; vitória prepara ganchos e abordagem";
		}
		if ("FUGIR".equals(opcao)) {
			return "Tenta escapar se o oponente terminar o teste de Navegação sem sucesso";
		}
		if (Partida.OPCAO_USAR_PUAS.equals(opcao)) {
			return "Causa 1 impacto imediato no oponente que declarou fuga";
		}
		if (Partida.OPCAO_USAR_GANCHOS.equals(opcao)) {
			return "Gasta a arma de ganchos para repetir dados de Navegação";
		}
		if (Partida.OPCAO_USAR_HABILIDADE.equals(opcao)) {
			return "Aciona a habilidade do capitão no combate";
		}
		if (Partida.OPCAO_USAR_CASCO_REFORCADO.equals(opcao)) {
			return "Absorve 1 impacto neste local e desativa a modificação";
		}
		if (decisaoId.startsWith(Partida.DECISAO_COMBATE_ESPECIALISTA_IMPACTO)) {
			if (Partida.OPCAO_USAR_ESPECIALISTA_IMPACTO.equals(opcao)) {
				return "Cancela 1 impacto nos canhões (1 uso por batalha)";
			}
			if (Partida.OPCAO_NAO_USAR.equals(opcao)) {
				return "Mantém o impacto no seu navio";
			}
		}
		if (Partida.OPCAO_NAO_USAR.equals(opcao)) {
			return "Segue sem usar o recurso";
		}
		if (Partida.ACAO_USAR_CARTA_GLORIA.equals(opcao)) {
			return dadosSelecionaveis.isEmpty() ? "Confirma o uso da carta e repete todo o teste"
					: "Confirma o uso da carta e repete os dados selecionados";
		}
		if (decisaoGloriaNavegacao() && opcao.startsWith("CARTA-GLORIA-") && opcao.contains("@")
				&& EfeitoCarta.RERROLAR_CANHAO.equals(efeitoCartaOpcao(opcao))) {
			return alvoEhMeuTeste(opcao)
					? "Repete todo o seu teste de Navegação da rodada"
					: "Força o oponente a repetir todo o teste de Navegação dele";
		}
		if (opcao.startsWith("CARTA-GLORIA-") && opcao.contains("@")) {
			String id = opcao.substring(0, opcao.indexOf('@'));
			String nome = catalogo.cartas(TipoCarta.GLORIA).stream()
					.filter(carta -> carta.id().equals(id))
					.map(carta -> carta.detalhes().nome()).findFirst().orElse(id);
			return nome + " (" + id + ") — escolher o teste de Navegação";
		}
		if (ehLocalImpacto(opcao)) {
			return "Local atingido pelo impacto de sucesso";
		}
		if (ehArmaEspecial(opcao)) {
			return "Direciona os sucessos para o local da arma especial";
		}
		return opcao;
	}

	private static boolean ehLocalImpacto(String opcao) {
		return "CASCO".equals(opcao) || "CARGA".equals(opcao) || "MASTROS".equals(opcao)
				|| "TRIPULACAO".equals(opcao) || "CANHOES".equals(opcao);
	}

	private static boolean isAcaoCombate(String opcao) {
		return "ATIRAR".equals(opcao) || "ABORDAR".equals(opcao) || "FUGIR".equals(opcao);
	}

	private boolean decisaoReacaoImpacto() {
		return decisaoId.startsWith(Partida.DECISAO_COMBATE_REACAO_IMPACTO);
	}

	private boolean decisaoRecargaRapida() {
		return decisaoId.startsWith(Partida.DECISAO_COMBATE_RECARGA_RAPIDA);
	}

	private boolean decisaoRepeticaoLocalImpacto() {
		return decisaoId.startsWith(Partida.DECISAO_COMBATE_ESPECIALISTA_LOCAL);
	}

	private boolean decisaoEvitarAbordagem() {
		return decisaoId.startsWith(Partida.DECISAO_COMBATE_EVITAR_ABORDAGEM);
	}

	private boolean decisaoAjusteSucessos() {
		return decisaoId.startsWith(Partida.DECISAO_COMBATE_AJUSTE_SUCESSOS);
	}

	private boolean decisaoEscolta() {
		return decisaoId.startsWith(Partida.DECISAO_COMBATE_ESCOLTA);
	}

	private boolean decisaoNavioMissao() {
		return decisaoId.startsWith(Partida.DECISAO_COMBATE_NAVIO_MISSAO);
	}

	private boolean decisaoCombateTripulacaoMissao() {
		return decisaoId.startsWith(Partida.DECISAO_COMBATE_TRIPULACAO_MISSAO)
				|| decisaoId.startsWith(Partida.DECISAO_MISSAO_COMBATE_TRIPULACAO_ALMIRANTE);
	}

	private boolean decisaoGloriaNavegacao() {
		return decisaoId.startsWith("COMBATE_GLORIA_NAVEGACAO_");
	}

	private String efeitoCartaOpcao(String opcao) {
		if (opcao == null || catalogo == null) {
			return "";
		}
		int separador = opcao.indexOf('@');
		String id = (separador < 0 ? opcao : opcao.substring(0, separador)).trim();
		if (!id.startsWith("CARTA-GLORIA-")) {
			return "";
		}
		for (Carta carta : catalogo.cartas(TipoCarta.GLORIA)) {
			if (carta.id().equalsIgnoreCase(id)) {
				return carta.detalhes().efeito().codigo();
			}
		}
		return "";
	}

	private boolean alvoEhMeuTeste(String opcao) {
		if (opcao == null) {
			return false;
		}
		String alvoId = null;
		if (opcao.endsWith("@AGRESSOR")) {
			alvoId = agressorId;
		} else if (opcao.endsWith("@DEFENSOR")) {
			alvoId = defensorId;
		}
		if (alvoId == null || alvoId.isBlank()) {
			return false;
		}
		Participante meu = meuParticipante();
		String meuParticipanteId = meu == null ? meuId : meu.id();
		return alvoId.equals(meuParticipanteId);
	}

	private String nomeCartaGloriaDecisao(String opcao) {
		int separador = opcao == null ? -1 : opcao.indexOf('@');
		String id = separador < 0 ? opcao : opcao.substring(0, separador);
		if (catalogo != null && id != null) {
			for (Carta carta : catalogo.cartas(TipoCarta.GLORIA)) {
				if (carta.id().equalsIgnoreCase(id.trim())) {
					String nome = carta.detalhes().nome();
					if (nome != null && !nome.isBlank()) {
						return nome;
					}
				}
			}
		}
		return "Carta de glória";
	}

	private String nomeNpcDecisao(String npcId) {
		if (npcId == null || npcId.isBlank()) {
			return "";
		}
		for (ValorApresentacao valor : publica.getArray("npcs").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao npc && npcId.equals(npc.getString("id").orElse(""))) {
				String capitao = npc.getString("capitao").orElse("");
				String embarcacao = npc.getString("embarcacaoRotulo").orElse("");
				if (!capitao.isBlank() && !embarcacao.isBlank()) {
					return capitao + " — " + embarcacao;
				}
				if (!capitao.isBlank()) {
					return capitao;
				}
			}
		}
		return npcId;
	}

	private boolean ehArmaEspecial(String opcao) {
		if (opcao == null || opcao.isBlank()) {
			return false;
		}
		if (ArmasEspeciais.classificarId(opcao).isPresent()) {
			return true;
		}
		if (catalogo != null) {
			for (Carta carta : catalogo.cartas(TipoCarta.ARMA_ESPECIAL)) {
				if (carta.id().equalsIgnoreCase(opcao)) {
					return true;
				}
			}
		}
		return false;
	}

	private String nomeArma(String id) {
		if (catalogo != null) {
			for (Carta carta : catalogo.cartas(TipoCarta.ARMA_ESPECIAL)) {
				if (carta.id().equalsIgnoreCase(id)) {
					String rotulo = CartasCatalogo.rotuloArmaEspecial(carta);
					if (rotulo != null && !rotulo.isBlank()) {
						return rotulo;
					}
				}
			}
		}
		return ArmasEspeciais.classificarId(id).map(ArmasEspeciais.Tipo::rotulo).orElse(id);
	}

	private String rotuloArmaCurto(String id) {
		if (catalogo != null) {
			for (Carta carta : catalogo.cartas(TipoCarta.ARMA_ESPECIAL)) {
				if (carta.id().equalsIgnoreCase(id)) {
					if (!carta.detalhes().nome().isBlank()) {
						return carta.detalhes().nome();
					}
					return ArmasEspeciais.classificarEstruturado(carta)
							.map(ArmasEspeciais.Tipo::rotulo).orElse(nomeArma(id));
				}
			}
		}
		return ArmasEspeciais.classificarId(id).map(ArmasEspeciais.Tipo::rotulo).orElse(id);
	}

	private static String rotuloLocal(String chave) {
		if (chave == null) {
			return "?";
		}
		return switch (chave.trim().toUpperCase(Locale.ROOT)) {
		case "CASCO" -> "Casco";
		case "MASTROS" -> "Velame";
		case "TRIPULACAO" -> "Tripulação";
		case "CANHOES" -> "Canhões";
		case "CARGA" -> "Carga";
		default -> chave;
		};
	}

	private static String rotuloAcao(String acao) {
		if (acao == null || acao.isBlank()) {
			return "aguardando declaração";
		}
		return switch (acao.trim().toUpperCase(Locale.ROOT)) {
		case "ATIRAR" -> "ATIRAR";
		case "ABORDAR" -> "ABORDAR";
		case "FUGIR" -> "FUGIR";
		default -> acao;
		};
	}

	private String faseRotulo() {
		if (encerrado) {
			return "ENCERRADO";
		}
		return switch (fase) {
		case "DECLARACAO" -> "DECLARAÇÃO DE AÇÕES";
		case "PUAS" -> "PUAS";
		case "NAVEGACAO" -> "TESTE DE NAVEGAÇÃO";
		case "GLORIA_NAVEGACAO" -> "CARTA DE GLÓRIA";
		case "GANCHOS" -> "GANCHOS";
		case "RESOLUCAO" -> "RESOLUÇÃO DA RODADA";
		case "EVITAR_IMPACTO" -> "EVITAR IMPACTO";
		case "ARMA_ESPECIAL" -> "ARMA ESPECIAL";
		case "IMPACTOS" -> "APLICAR IMPACTOS";
		case "POS_IMPACTOS" -> "PÓS-IMPACTOS";
		case "ABORDAGEM" -> "ABORDAGEM";
		case "TRIPULACAO" -> "COMBATE DE TRIPULAÇÃO";
		default -> "DECLARAÇÃO DE AÇÕES";
		};
	}

	private String desfechoRotulo() {
		if (desfecho == null || desfecho.isBlank() || "EM_ANDAMENTO".equals(desfecho)) {
			return "COMBATE ENCERRADO";
		}
		return switch (desfecho) {
		case "VITORIA_NAVAL" -> "VITÓRIA NAVAL";
		case "ABORDAGEM" -> "ABORDAGEM";
		case "VITORIA_TRIPULACAO" -> "VITÓRIA DE TRIPULAÇÃO";
		case "FUGA" -> "FUGA";
		case "FUGA_DUPLA" -> "FUGA DUPLA";
		case "EMPATE" -> "EMPATE";
		case "SEM_VENCEDOR" -> "SEM VENCEDOR";
		case "AFUNDADO" -> "NAVIO AFUNDADO";
		default -> desfecho;
		};
	}

	private String papelRotulo() {
		return switch (papel) {
		case "AGRESSOR" -> "VOCÊ É O AGRESSOR";
		case "DEFENSOR" -> "VOCÊ É O DEFENSOR";
		case "CONTROLADOR_NPC" -> "VOCÊ CONTROLA " + nomeParticipante(participanteControlado).toUpperCase(Locale.ROOT);
		case "ESPECTADOR" -> "ESPECTADOR";
		default -> "";
		};
	}

	private String resultadoParaMim() {
		if (vencedor == null || vencedor.isBlank()) {
			return "";
		}
		Participante meu = meuParticipante();
		if (meu == null) {
			return "";
		}
		if (meu.id().equals(vencedor)) {
			return "VITÓRIA";
		}
		if (meu.id().equals(perdedor)) {
			return "DERROTA";
		}
		return "";
	}

	String statusRodape() {
		String protecao = textoProtecaoInicio();
		String sufixoProtecao = protecao.isBlank() ? "" : " — " + protecao;
		if (modoTripulacao) {
			return "Combate de tripulação — rodada " + Math.max(1, rodada)
					+ " — adversário: " + defensorId
					+ (minhaDecisao() ? " — resolva sua decisão." : " — aguardando.");
		}
		if (encerrado) {
			return "Combate naval encerrado — " + desfechoRotulo().toLowerCase(Locale.ROOT)
					+ ". Volte ao tabuleiro para continuar." + sufixoProtecao;
		}
		return "Combate naval — rodada " + rodada + " — " + faseRotulo().toLowerCase(Locale.ROOT)
				+ (minhaDecisao() ? " — resolva sua decisão." : " — aguardando adversário.")
				+ sufixoProtecao;
	}

	String statusProtecaoInicio() {
		return textoProtecaoInicio();
	}

	// ---- Acesso para testes ----

	String decisaoIdAtual() {
		return decisaoId;
	}

	List<String> opcoes() {
		return opcoes;
	}

	String opcaoSelecionada() {
		return opcaoSelecionada;
	}

	Map<String, String> motivosOpcoes() {
		return motivosOpcoes;
	}

	boolean opcaoHabilitada(String opcao) {
		return !opcaoDesabilitada(opcao);
	}

	String rotuloOpcaoParaTestes(String opcao) {
		return rotuloOpcao(opcao);
	}

	String subtituloOpcaoParaTestes(String opcao) {
		return subtituloOpcao(opcao);
	}

	Set<Integer> dadosSelecionados() {
		return Set.copyOf(dadosMarcados);
	}

	String textoFeedback() {
		return feedbackLabel.getText();
	}

	String textoDecisao() {
		return descricaoArea.getText();
	}

	String faseRotuloAtual() {
		return faseRotulo();
	}

	String papel() {
		return papel;
	}

	boolean emResultado() {
		return encerrado;
	}

	boolean saquePendenteDisponivel() {
		return !saquePendente.isEmpty();
	}

	boolean podeReivindicarEmbarcacao() {
		return saquePendenteDisponivel()
				&& saquePendente.getBoolean("podeCapturarNavio").orElse(false);
	}

	int numeroCombate() {
		return numeroCombate;
	}

	List<Participante> participantes() {
		return participantes;
	}

	JButton botaoPrincipal() {
		return botaoPrincipal;
	}

	JButton botaoVoltar() {
		return botaoVoltar;
	}

	// ---- Pintura ----

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = EstiloComercioPorto.preparar(g);
		pintarFundoMar(g2, getWidth(), getHeight());
		pintarCabecalho(g2, getWidth());
		g2.dispose();
	}

	private void pintarCabecalho(Graphics2D g2, int largura) {
		String titulo = modoTripulacao ? "COMBATE DE TRIPULAÇÃO"
				: "COMBATE NAVAL - " + zonaNome.toUpperCase(Locale.ROOT);
		EstiloComercioPorto.pintarPlacaTitulo(g2, largura / 2, 4, titulo, 21f);
		int topoFaixa = 46;
		g2.setColor(EstiloComercioPorto.cor(0x0B1318, 150));
		g2.fillRect(0, topoFaixa, largura, ALTURA_CABECALHO - topoFaixa - 4);
		g2.setColor(EstiloComercioPorto.OURO_ESCURO);
		g2.setStroke(new BasicStroke(1.6f));
		g2.drawLine(0, topoFaixa, largura, topoFaixa);
		g2.drawLine(0, ALTURA_CABECALHO - 3, largura, ALTURA_CABECALHO - 3);

		g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 10f));
		g2.setColor(new Color(0xD8C9A8));
		EstiloComercioPorto.textoCentralizado(g2,
				"RODADA " + Math.max(1, rodada) + " • " + faseRotulo(), largura / 2, 61);
		Font fonteStatus = EstiloComercioPorto.fonte(Font.BOLD, 12.5f);
		g2.setFont(fonteStatus);
		g2.setColor(EstiloComercioPorto.OURO_CLARO);
		String status = papelRotulo();
		if (status.isBlank()) {
			status = encerrado ? "COMBATE ENCERRADO"
					: minhaDecisao() ? "SUA DECISÃO PENDENTE"
					: !aguardandoJogador.isBlank()
							? "AGUARDANDO " + nomeParticipante(aguardandoJogador).toUpperCase(Locale.ROOT)
							: "EM ANDAMENTO";
		}
		String protecao = textoProtecaoInicio();
		if (!protecao.isBlank()) {
			status = status + " • " + protecao;
		}
		EstiloComercioPorto.textoCentralizado(g2,
				EstiloComercioPorto.textoQueCabe(g2, status, fonteStatus, Math.max(160, largura - 80)),
				largura / 2, 78);
	}

	private static void pintarFundoMar(Graphics2D g2, int largura, int altura) {
		int horizonte = (int) (altura * 0.52);
		g2.setPaint(new GradientPaint(0, 0, new Color(0x1D2C3A), 0, horizonte,
				new Color(0x5F7481)));
		g2.fillRect(0, 0, largura, horizonte);
		for (int i = 0; i < 14; i++) {
			int cx = (int) ((i * 137.0 + 60) % Math.max(1, largura));
			int cy = 40 + (i * 37) % Math.max(1, horizonte - 60);
			int rw = 150 + (i % 4) * 80;
			int rh = 45 + (i % 3) * 22;
			g2.setColor(EstiloComercioPorto.cor(0x223342, 70 + (i % 3) * 18));
			g2.fillOval(cx - rw / 2, cy - rh / 2, rw, rh);
		}
		g2.setPaint(new GradientPaint(0, horizonte, new Color(0x1D4C60), 0, altura,
				new Color(0x0A202B)));
		g2.fillRect(0, horizonte, largura, altura - horizonte);
		g2.setColor(EstiloComercioPorto.cor(0xCBD9E0, 35));
		g2.setStroke(new BasicStroke(1.2f));
		for (int y = horizonte + 18; y < altura; y += 26) {
			int amplitude = 4 + (y - horizonte) / 40;
			Path2D onda = new Path2D.Double();
			onda.moveTo(0, y);
			for (int x = 0; x <= largura; x += 36) {
				double delta = Math.sin((x + y) / 58.0) * amplitude;
				onda.lineTo(x, y + delta);
			}
			g2.draw(onda);
		}
		g2.setPaint(new GradientPaint(0, 0, EstiloComercioPorto.cor(0x000000, 120), 120, 0,
				EstiloComercioPorto.cor(0x000000, 0)));
		g2.fillRect(0, 0, Math.min(180, largura), altura);
		g2.setPaint(new GradientPaint(Math.max(0, largura - 180), 0,
				EstiloComercioPorto.cor(0x000000, 0), largura, 0,
				EstiloComercioPorto.cor(0x000000, 140)));
		g2.fillRect(Math.max(0, largura - 180), 0, Math.min(180, largura), altura);
	}

	private static void desenharEspadasCruzadas(Graphics2D g2, int centroX, int centroY, int tamanho) {
		g2.setColor(new Color(0xD9DEE2));
		g2.setStroke(new BasicStroke(Math.max(2f, tamanho * 0.13f), BasicStroke.CAP_ROUND,
				BasicStroke.JOIN_ROUND));
		int meia = tamanho / 2;
		g2.drawLine(centroX - meia, centroY + meia, centroX + meia, centroY - meia);
		g2.drawLine(centroX + meia, centroY + meia, centroX - meia, centroY - meia);
		g2.setColor(EstiloComercioPorto.OURO);
		g2.setStroke(new BasicStroke(Math.max(1.6f, tamanho * 0.10f)));
		g2.drawLine(centroX - meia - 3, centroY + meia - 6, centroX - meia + 5, centroY + meia + 1);
		g2.drawLine(centroX + meia + 3, centroY + meia - 6, centroX + meia - 5, centroY + meia + 1);
	}

	private static List<String> quebrarLinhas(Graphics2D g2, String texto, int larguraMax) {
		List<String> linhas = new ArrayList<>();
		if (texto == null || texto.isBlank()) {
			return linhas;
		}
		FontMetrics fm = g2.getFontMetrics();
		StringBuilder linha = new StringBuilder();
		for (String palavra : texto.split("\\s+")) {
			String restante = palavra;
			while (!restante.isEmpty()) {
				String tentativa = linha.length() == 0 ? restante : linha + " " + restante;
				if (fm.stringWidth(tentativa) <= larguraMax) {
					linha.setLength(0);
					linha.append(tentativa);
					restante = "";
				} else if (linha.length() > 0) {
					linhas.add(linha.toString());
					linha.setLength(0);
				} else {
					int corte = 1;
					while (corte < restante.length()
							&& fm.stringWidth(restante.substring(0, corte + 1)) <= larguraMax) {
						corte++;
					}
					linhas.add(restante.substring(0, corte));
					restante = restante.substring(corte);
				}
			}
		}
		if (linha.length() > 0) {
			linhas.add(linha.toString());
		}
		return linhas;
	}

	private static void pintarTextoQuebrado(Graphics2D g2, String texto, int x, int y, int larguraMax,
			int alturaLinha) {
		int linhaAtual = y;
		for (String linha : quebrarLinhas(g2, texto, larguraMax)) {
			g2.drawString(linha, x, linhaAtual);
			linhaAtual += alturaLinha;
		}
	}

	private static int linhasDeTexto(Graphics2D g2, String texto, int larguraMax) {
		return quebrarLinhas(g2, texto, larguraMax).size();
	}

	private static void pintarBarra(Graphics2D g2, int x, int y, int largura, String rotulo, int atual,
			int maximo, Color cor) {
		Font fonte = EstiloComercioPorto.fonteSans(Font.BOLD, 9.5f);
		g2.setFont(fonte);
		g2.setColor(new Color(0xE2D3B2));
		g2.drawString(rotulo, x, y);
		String valor = atual + "/" + maximo;
		g2.setColor(EstiloComercioPorto.CREME);
		g2.drawString(valor, x + largura - g2.getFontMetrics().stringWidth(valor), y);
		int topo = y + 4;
		RoundRectangle2D fundo = new RoundRectangle2D.Double(x, topo, largura, 7, 5, 5);
		g2.setColor(new Color(0x0B1318));
		g2.fill(fundo);
		if (maximo > 0 && atual > 0) {
			int preenchido = Math.max(4, (int) Math.round(largura * Math.min(1.0, atual / (double) maximo)));
			RoundRectangle2D barra = new RoundRectangle2D.Double(x + 1, topo + 1, preenchido - 2, 5, 4, 4);
			g2.setColor(cor);
			g2.fill(barra);
		}
		g2.setColor(EstiloComercioPorto.OURO_ESCURO);
		g2.setStroke(new BasicStroke(1.1f));
		g2.draw(fundo);
		if (atual <= 0) {
			g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 8f));
			g2.setColor(EstiloComercioPorto.VERMELHO_ERRO);
			g2.drawString("DESTRUÍDO", x + 4, topo + 6);
		}
	}

	private static void pintarDado(Graphics2D g2, int x, int y, int tamanho, boolean sucesso, int valor) {
		RoundRectangle2D forma = new RoundRectangle2D.Double(x, y, tamanho, tamanho, 7, 7);
		g2.setColor(sucesso ? new Color(0x2F5A48) : new Color(0x5A3028));
		g2.fill(forma);
		g2.setColor(sucesso ? EstiloComercioPorto.VERDE_OK : EstiloComercioPorto.VERMELHO_ERRO);
		g2.setStroke(new BasicStroke(1.6f));
		g2.draw(forma);
		String rotulo = sucesso ? "S" : String.valueOf(valor);
		Font fonte = EstiloComercioPorto.fonte(Font.BOLD, tamanho * 0.46f);
		g2.setFont(fonte);
		g2.setColor(EstiloComercioPorto.CREME);
		FontMetrics fm = g2.getFontMetrics();
		g2.drawString(rotulo, x + (tamanho - fm.stringWidth(rotulo)) / 2,
				y + (tamanho - fm.getHeight()) / 2 + fm.getAscent());
	}

	// ---- Leitura de JSON ----

	private static List<String> lerTextos(ListaApresentacao array) {
		if (array == null) {
			return List.of();
		}
		List<String> textos = new ArrayList<>();
		for (ValorApresentacao valor : array.values()) {
			String texto = valorTexto(valor);
			if (!texto.isBlank()) {
				textos.add(texto);
			}
		}
		return List.copyOf(textos);
	}

	private static Map<String, String> lerMapaTextos(ObjetoApresentacao objeto) {
		if (objeto == null || objeto.isEmpty()) {
			return Map.of();
		}
		Map<String, String> mapa = new LinkedHashMap<>();
		for (String chave : objeto.keys()) {
			String valor = objeto.getString(chave).orElse("");
			if (chave != null && !chave.isBlank() && !valor.isBlank()) {
				mapa.put(chave, valor);
			}
		}
		return Map.copyOf(mapa);
	}

	private static List<Integer> lerInteiros(ListaApresentacao array) {
		if (array == null) {
			return List.of();
		}
		List<Integer> inteiros = new ArrayList<>();
		for (ValorApresentacao valor : array.values()) {
			try {
				inteiros.add(Integer.parseInt(valorTexto(valor).trim()));
			} catch (NumberFormatException ignorada) {
				// índice inválido não é considerado
			}
		}
		return List.copyOf(inteiros);
	}

	private static String valorTexto(ValorApresentacao valor) {
		if (valor == null) {
			return "";
		}
		if (valor instanceof TextoApresentacao texto) {
			return texto.value() == null ? "" : texto.value();
		}
		Object objeto = valor.toJavaObject();
		return objeto == null ? "" : String.valueOf(objeto);
	}

	private static int inteiro(ObjetoApresentacao objeto, String chave) {
		return inteiro(objeto, chave, 0);
	}

	private static int inteiro(ObjetoApresentacao objeto, String chave, int padrao) {
		if (objeto == null) {
			return padrao;
		}
		return objeto.getNumber(chave).map(BigDecimal::intValue).orElse(padrao);
	}

	// ---- Componentes internos ----

	private final class BotaoDado extends JToggleButton {

		private static final long serialVersionUID = 1L;
		private final String rotulo;

		BotaoDado(String rotulo) {
			super(rotulo);
			this.rotulo = rotulo;
			setOpaque(false);
			setContentAreaFilled(false);
			setBorderPainted(false);
			setFocusPainted(false);
			setRolloverEnabled(false);
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			setPreferredSize(new Dimension(84, 30));
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			boolean selecionado = isSelected();
			boolean habilitado = isEnabled();
			RoundRectangle2D forma = new RoundRectangle2D.Double(1, 1, getWidth() - 2, getHeight() - 2, 8, 8);
			g2.setColor(selecionado ? new Color(0x5A3F18) : EstiloComercioPorto.cor(0x1B2B34, 220));
			g2.fill(forma);
			g2.setColor(selecionado ? EstiloComercioPorto.OURO : new Color(0x5F7078));
			g2.setStroke(new BasicStroke(selecionado ? 2f : 1.2f));
			g2.draw(forma);
			Font fonte = EstiloComercioPorto.fonteSans(Font.BOLD, 10.5f);
			g2.setFont(fonte);
			g2.setColor(!habilitado ? new Color(0x7A7365)
					: selecionado ? EstiloComercioPorto.OURO_CLARO : EstiloComercioPorto.CREME);
			FontMetrics fm = g2.getFontMetrics();
			String texto = EstiloComercioPorto.textoQueCabe(g2, rotulo, fonte, getWidth() - 10);
			g2.drawString(texto, (getWidth() - fm.stringWidth(texto)) / 2,
					(getHeight() - fm.getHeight()) / 2 + fm.getAscent());
			g2.dispose();
		}
	}

	private final class ItemOpcao extends JPanel {

		private static final long serialVersionUID = 1L;
		private final String opcao;

		ItemOpcao(String opcao) {
			this.opcao = opcao;
			setName("opcaoCombate:" + opcao);
			setOpaque(false);
			setPreferredSize(new Dimension(120, 60));
			setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			addMouseListener(new MouseAdapter() {
				@Override
				public void mouseClicked(MouseEvent evento) {
					if (!opcaoDesabilitada(opcao)) {
						selecionarOpcao(opcao);
					}
				}
			});
		}

		void atualizarSelecao() {
			repaint();
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			boolean desabilitada = opcaoDesabilitada(opcao);
			boolean selecionada = !desabilitada && opcao.equals(opcaoSelecionada);
			int largura = getWidth();
			int altura = getHeight();
			RoundRectangle2D forma = new RoundRectangle2D.Double(1, 1, largura - 2, altura - 2, 10, 10);
			g2.setColor(selecionada ? new Color(0x3C2A16) : EstiloComercioPorto.cor(0x1B2B34, 190));
			g2.fill(forma);
			g2.setColor(desabilitada ? new Color(0x4A5357)
					: (selecionada ? EstiloComercioPorto.OURO : new Color(0x5F7078)));
			g2.setStroke(new BasicStroke(selecionada ? 2.2f : 1.2f));
			g2.draw(forma);
			if (selecionada) {
				g2.setColor(EstiloComercioPorto.OURO);
				int cx = 14;
				int cy = altura / 2;
				Path2D seta = new Path2D.Double();
				seta.moveTo(cx - 5, cy - 5);
				seta.lineTo(cx + 3, cy);
				seta.lineTo(cx - 5, cy + 5);
				seta.closePath();
				g2.fill(seta);
			}
			Font fonteTitulo = EstiloComercioPorto.fonte(Font.BOLD, 13f);
			g2.setFont(fonteTitulo);
			g2.setColor(desabilitada ? new Color(0x8C969A)
					: (selecionada ? EstiloComercioPorto.OURO_CLARO : EstiloComercioPorto.CREME));
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, rotuloOpcao(opcao), fonteTitulo,
					largura - 38), 26, 23);
			Font fonteSub = EstiloComercioPorto.fonteSans(Font.PLAIN, 10.5f);
			g2.setFont(fonteSub);
			g2.setColor(desabilitada ? new Color(0x7E878B) : new Color(0xCBBE9F));
			pintarTextoQuebrado(g2, subtituloOpcao(opcao), 26, 40, largura - 38, 13);
			g2.dispose();
		}
	}

	private final class PainelMesa extends JPanel implements Scrollable {

		private static final long serialVersionUID = 1L;

		PainelMesa() {
			setOpaque(false);
			setPreferredSize(new Dimension(500, 560));
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			int largura = getWidth();
			if (largura <= 0) {
				g2.dispose();
				return;
			}
			if (modoTripulacao) {
				pintarCombateTripulacao(g2, largura);
				g2.dispose();
				return;
			}
			int margem = 4;
			int gap = GAP_MESA;
			int cardW = Math.max(150, (largura - margem * 2 - gap) / 2);
			for (int i = 0; i < 2; i++) {
				Participante participante = i < participantes.size() ? participantes.get(i) : null;
				int x = margem + i * (cardW + gap);
				pintarParticipanteCard(g2, participante, x, 4, cardW, ALTURA_CARD_NAVIO);
			}
			int y = 4 + ALTURA_CARD_NAVIO + gap;
			pintarDeclaracoes(g2, margem, y, largura - margem * 2, ALTURA_DECLARACOES);
			y += ALTURA_DECLARACOES + gap;
			int testesH = alturaTestes();
			pintarTestes(g2, margem, y, largura - margem * 2, testesH);
			y += testesH + gap;
			if (ultimaRodada != null && !ultimaRodada.isEmpty()) {
				pintarUltimaRodada(g2, margem, y, largura - margem * 2, ALTURA_ULTIMA_RODADA);
			}
			g2.dispose();
		}

		private void pintarCombateTripulacao(Graphics2D g2, int largura) {
			int altura = Math.max(240, getHeight() - 8);
			EstiloComercioPorto.pintarCartaoEscuro(g2, largura - 8, altura, false);
			int x = 24;
			int y = 42;
			g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 15f));
			g2.setColor(EstiloComercioPorto.OURO_CLARO);
			g2.drawString("COMBATE DE TRIPULAÇÃO", x, y);
			y += 30;
			g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12f));
			g2.setColor(EstiloComercioPorto.CREME);
			int tripulacaoPrimeiro = inteiro(tripulacaoCombate, "tripulacaoPrimeiro", 0);
			int tripulacaoSegundo = inteiro(tripulacaoCombate, "tripulacaoSegundo", 0);
			int liderancaPrimeiro = inteiro(tripulacaoCombate, "liderancaPrimeiro", 0);
			int liderancaSegundo = inteiro(tripulacaoCombate, "liderancaSegundo", 0);
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, "Rodada: " + Math.max(1, rodada),
					g2.getFont(), largura - 48), x, y);
			y += 26;
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
					"Adversário: " + (defensorId.isBlank() ? "almirante" : defensorId),
					g2.getFont(), largura - 48), x, y);
			y += 30;
			g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 11.5f));
			g2.setColor(new Color(0xD9C9A4));
			g2.drawString("Sua tripulação: " + tripulacaoPrimeiro + " • Liderança: " + liderancaPrimeiro,
					x, y);
			y += 24;
			g2.drawString("Tripulação do adversário: " + tripulacaoSegundo + " • Liderança: "
					+ liderancaSegundo, x, y);
		}

		private void pintarParticipanteCard(Graphics2D g2, Participante participante, int x, int y,
				int largura, int altura) {
			g2.translate(x, y);
			EstiloComercioPorto.pintarCartaoEscuro(g2, largura, altura, false);
			if (participante == null) {
				g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12f));
				g2.setColor(EstiloComercioPorto.CREME);
				EstiloComercioPorto.textoCentralizado(g2, "AGUARDANDO PARTICIPANTE", largura / 2,
						altura / 2);
				g2.translate(-x, -y);
				return;
			}
			int margem = 12;
			int retratoTam = 28;
			int retratoX = largura - margem - retratoTam;
			EstiloComercioPorto.desenharRetrato(g2, catalogo, participante.capitaoId(),
					participante.capitaoNome().isBlank() ? participante.nome() : participante.capitaoNome(),
					participante.nacionalidade(), retratoX, 8, retratoTam);
			Font fonteNome = EstiloComercioPorto.fonte(Font.BOLD, 14f);
			g2.setFont(fonteNome);
			g2.setColor(EstiloComercioPorto.CREME);
			String nome = participante.capitaoNome().isBlank() ? participante.nome()
					: participante.capitaoNome();
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, nome, fonteNome,
					Math.max(80, largura - margem * 2 - retratoTam - 6)), margem, 20);
			g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 9.5f));
			g2.setColor("AGRESSOR".equals(participante.papel()) ? new Color(0xF4B04A)
					: new Color(0x8CC7D9));
			String papel = "AGRESSOR".equals(participante.papel()) ? "AGRESSOR" : "DEFENSOR";
			if (participante.id().equals(meuParticipanteId())) {
				papel = papel + " • VOCÊ";
			}
			if (participante.id().equals(participanteControlado)) {
				papel = papel + " • CONTROLADO";
			}
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, papel, g2.getFont(),
					largura - margem * 2), margem, 34);
			g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 10.5f));
			g2.setColor(new Color(0xD9C9A4));
			String navio = participante.navioTipoRotulo().isBlank() ? "Sem embarcação"
					: participante.navioTipoRotulo();
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, navio, g2.getFont(),
					largura - margem * 2), margem, 48);
			g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 9.5f));
			g2.setColor(new Color(0xD8C9A8));
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
					"NAVEGAÇÃO: " + participante.navegacao(), g2.getFont(), largura - margem * 2),
					margem, 62);
			int spriteTam = 52;
			int spriteX = margem;
			int spriteY = 69;
			BufferedImage sprite = spriteDoParticipante(participante);
			if (sprite != null) {
				g2.drawImage(sprite, spriteX, spriteY, spriteTam, spriteTam, null);
			} else {
				desenharNavioFallback(g2, spriteX + spriteTam / 2, spriteY + spriteTam / 2, spriteTam / 2);
			}
			g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 9.5f));
			g2.setColor(new Color(0xD8C9A8));
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
					"MANOBRA: " + participante.manobrabilidade(), g2.getFont(),
					Math.max(70, largura - margem * 2)), margem, 135);
			int infoX = spriteX + spriteTam + 10;
			int infoLargura = Math.max(60, largura - infoX - margem);
			String declaracao = declaracoes.getOrDefault(participante.id(), "");
			g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 9.5f));
			g2.setColor(declaracao.isBlank() ? new Color(0xB9AB8F) : EstiloComercioPorto.OURO_CLARO);
			String textoDecl = declaracao.isBlank() ? "AGUARDANDO" : rotuloAcao(declaracao);
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, "AÇÃO: " + textoDecl,
					g2.getFont(), infoLargura), infoX, 90);
			if (participante.afundado()) {
				g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 10.5f));
				g2.setColor(EstiloComercioPorto.VERMELHO_ERRO);
				g2.drawString(EstiloComercioPorto.textoQueCabe(g2, "NAVIO AFUNDADO", g2.getFont(),
						infoLargura), infoX, 107);
			}
			int barraX = margem;
			int barraLargura = largura - margem * 2;
			int barraY = 150;
			int passo = 16;
			pintarBarra(g2, barraX, barraY, barraLargura, "CASCO", participante.casco(),
					participante.cascoMax(), new Color(0x9AD6A5));
			pintarBarra(g2, barraX, barraY + passo, barraLargura, "VELAME",
					participante.velame(), participante.velameMax(), new Color(0x8CC7D9));
			pintarBarra(g2, barraX, barraY + passo * 2, barraLargura, "TRIPULAÇÃO",
					participante.tripulacao(), participante.tripulacaoMax(), new Color(0xE7C15B));
			pintarBarra(g2, barraX, barraY + passo * 3, barraLargura, "CANHÕES", participante.canhoes(),
					participante.canhoesMax(), new Color(0xE89B6B));
			pintarBarra(g2, barraX, barraY + passo * 4, barraLargura, "CARGA", participante.carga(),
					participante.cargaMax(), new Color(0xD7A46B));
			g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 9.5f));
			g2.setColor(new Color(0xCBBE9F));
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
					"LIDERANÇA: " + participante.lideranca(), g2.getFont(), barraLargura),
					margem, altura - 10);
			g2.translate(-x, -y);
		}

		private String meuParticipanteId() {
			Participante meu = meuParticipante();
			return meu == null ? "" : meu.id();
		}

		private void pintarDeclaracoes(Graphics2D g2, int x, int y, int largura, int altura) {
			g2.translate(x, y);
			EstiloComercioPorto.pintarCartaoEscuro(g2, largura, altura, false);
			g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 11.5f));
			g2.setColor(EstiloComercioPorto.OURO_CLARO);
			g2.drawString("DECLARAÇÕES DA RODADA " + Math.max(1, rodada), 12, 20);
			int coluna = (largura - 24) / 2;
			Participante a = participante(agressorId);
			Participante d = participante(defensorId);
			pintarDeclaracao(g2, "AGRESSOR", a, 12, 38, coluna - 8);
			pintarDeclaracao(g2, "DEFENSOR", d, 12 + coluna, 38, coluna - 8);
			Participante op = oponente();
			if (op != null && impactosPendentes > 0) {
				g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 9.5f));
				g2.setColor(EstiloComercioPorto.CREME);
				g2.drawString("Impactos pendentes: " + impactosPendentes, 12, altura - 9);
			}
			g2.translate(-x, -y);
		}

		private void pintarDeclaracao(Graphics2D g2, String rotulo, Participante participante, int x,
				int y, int largura) {
			g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 9f));
			g2.setColor(new Color(0xD8C9A8));
			String nome = participante == null ? "?" : nomeParticipante(participante.id());
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, rotulo + ": " + nome, g2.getFont(),
					Math.max(80, largura)), x, y);
			g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 13.5f));
			g2.setColor(EstiloComercioPorto.CREME);
			String acao = participante == null ? "" : declaracoes.getOrDefault(participante.id(), "");
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, rotuloAcao(acao), g2.getFont(),
					Math.max(80, largura)), x, y + 22);
		}

		private void pintarTestes(Graphics2D g2, int x, int y, int largura, int altura) {
			g2.translate(x, y);
			EstiloComercioPorto.pintarCartaoEscuro(g2, largura, altura, false);
			g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 11.5f));
			g2.setColor(EstiloComercioPorto.OURO_CLARO);
			g2.drawString("TESTE DE NAVEGAÇÃO", 12, 20);
			int coluna = (largura - 24) / 2;
			pintarTeste(g2, "AGRESSOR", participante(agressorId), 12, 38, coluna - 8);
			pintarTeste(g2, "DEFENSOR", participante(defensorId), 12 + coluna, 38, coluna - 8);
			g2.translate(-x, -y);
		}

		private void pintarTeste(Graphics2D g2, String rotulo, Participante participante, int x, int y,
				int largura) {
			if (participante == null) {
				return;
			}
			ObjetoApresentacao teste = "AGRESSOR".equals(rotulo) ? testeAgressor : testeDefensor;
			g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 9f));
			g2.setColor(new Color(0xD8C9A8));
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
					rotulo + ": " + nomeParticipante(participante.id()), g2.getFont(), largura),
					x, y);
			if (teste == null) {
				g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 10.5f));
				g2.setColor(new Color(0xB9AB8F));
				g2.drawString("Dados ainda não rolados", x, y + 18);
				return;
			}
			int sucessos = inteiro(teste, "sucessos", 0);
			int quantidade = inteiro(teste, "quantidadeDados", 0);
			g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 10f));
			g2.setColor(sucessos > 0 ? EstiloComercioPorto.VERDE_OK : EstiloComercioPorto.VERMELHO_ERRO);
			g2.drawString(sucessos + " sucesso(s) em " + quantidade + " dado(s)", x, y + 16);
			int dx = x;
			int dy = y + 22;
			int tamanho = 22;
			List<ObjetoApresentacao> faces = facesDoTeste(teste);
			int maximo = Math.min(faces.size(), 10);
			for (int i = 0; i < maximo; i++) {
				ObjetoApresentacao face = faces.get(i);
				pintarDado(g2, dx, dy, tamanho, face.getBoolean("sucesso").orElse(false),
						inteiro(face, "valorNumerico", 0));
				dx += tamanho + 3;
				if (dx + tamanho > x + largura) {
					dx = x;
					dy += tamanho + 3;
				}
			}
		}

		private void pintarUltimaRodada(Graphics2D g2, int x, int y, int largura, int altura) {
			ObjetoApresentacao rodadaJson = ultimaRodada;
			if (rodadaJson == null) {
				return;
			}
			g2.translate(x, y);
			EstiloComercioPorto.pintarCartaoEscuro(g2, largura, altura, false);
			int numeroRodada = inteiro(rodadaJson, "rodada", rodada);
			g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 11.5f));
			g2.setColor(EstiloComercioPorto.OURO_CLARO);
			g2.drawString("RESULTADO DA RODADA " + numeroRodada, 12, 20);
			g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 11f));
			g2.setColor(EstiloComercioPorto.CREME);
			String acaoA = rodadaJson.getString("acaoAgressor").orElse("");
			String acaoD = rodadaJson.getString("acaoDefensor").orElse("");
			int impA = inteiro(rodadaJson, "impactosAgressor", 0);
			int impD = inteiro(rodadaJson, "impactosDefensor", 0);
			String linha = "Agressor " + rotuloAcao(acaoA) + " • Defensor " + rotuloAcao(acaoD)
					+ " • Impactos: " + impA + " / " + impD;
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, linha, g2.getFont(), largura - 24), 12, 40);
			ObjetoApresentacao disputa = rodadaJson.getObject("disputa").orElse(ObjetoApresentacao.empty());
			StringBuilder detalhe = new StringBuilder();
			if (!disputa.isEmpty()) {
				if (disputa.getBoolean("semVencedor").orElse(false)) {
					detalhe.append("Disputa sem vencedor");
				} else {
					detalhe.append("Disputa vencida por ")
							.append(nomeParticipante(disputa.getString("vencedor").orElse("?")));
				}
				detalhe.append(" (").append(inteiro(disputa, "sucessosVencedor", 0)).append(" x ")
						.append(inteiro(disputa, "sucessosPerdedor", 0)).append(")");
			}
			if (rodadaJson.getBoolean("abordagem").orElse(false)) {
				detalhe.append(detalhe.length() > 0 ? " • " : "").append("Abordagem!");
			}
			if (rodadaJson.getBoolean("fugaBemSucedida").orElse(false)) {
				detalhe.append(detalhe.length() > 0 ? " • " : "").append("Fuga bem-sucedida");
			}
			if (rodadaJson.getBoolean("fugaBloqueada").orElse(false)) {
				detalhe.append(detalhe.length() > 0 ? " • " : "").append("Fuga bloqueada");
			}
			if (rodadaJson.getBoolean("fugaDupla").orElse(false)) {
				detalhe.append(detalhe.length() > 0 ? " • " : "").append("Ambos fugiram");
			}
			g2.setColor(new Color(0xD9C9A4));
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, detalhe.toString(), g2.getFont(),
					largura - 24), 12, 62);
			g2.translate(-x, -y);
		}

		private BufferedImage spriteDoParticipante(Participante participante) {
			if (participante == null) {
				return null;
			}
			if (!participante.ehJogador()) {
				BufferedImage npc = ArtesMermar.spriteNpc(participante.categoria(),
						participante.nacionalidade(), participante.navioTipoRotulo());
				if (npc != null) {
					return npc;
				}
			}
			int cor = participante.id().equals(agressorId) ? corAgressor : corDefensor;
			BufferedImage navio = ArtesMermar.navio(cor,
					participante.navioTipoRotulo().isBlank() ? participante.navioTipo()
							: participante.navioTipoRotulo());
			return navio;
		}

		private void desenharNavioFallback(Graphics2D g2, int cx, int cy, int raio) {
			g2.setColor(new Color(0x6B4A22));
			Path2D casco = new Path2D.Double();
			casco.moveTo(cx - raio, cy);
			casco.lineTo(cx + raio, cy);
			casco.lineTo(cx + raio * 0.6, cy + raio * 0.45);
			casco.lineTo(cx - raio * 0.6, cy + raio * 0.45);
			casco.closePath();
			g2.fill(casco);
			g2.setColor(EstiloComercioPorto.OURO);
			g2.setStroke(new BasicStroke(2f));
			g2.drawLine(cx, cy, cx, cy - raio);
			g2.setColor(EstiloComercioPorto.CREME);
			Path2D vela = new Path2D.Double();
			vela.moveTo(cx + 2, cy - raio);
			vela.lineTo(cx + raio * 0.7, cy - raio * 0.3);
			vela.lineTo(cx + 2, cy - raio * 0.3);
			vela.closePath();
			g2.fill(vela);
		}

		@Override
		public Dimension getPreferredScrollableViewportSize() {
			return new Dimension(500, 560);
		}

		@Override
		public int getScrollableUnitIncrement(Rectangle visivel, int orientacao, int direcao) {
			return 18;
		}

		@Override
		public int getScrollableBlockIncrement(Rectangle visivel, int orientacao, int direcao) {
			return 120;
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

	private final class PainelRegistro extends JPanel implements Scrollable {

		private static final long serialVersionUID = 1L;

		PainelRegistro() {
			setOpaque(false);
			setPreferredSize(new Dimension(320, 360));
		}

		@Override
		public Dimension getPreferredSize() {
			int largura = getParent() != null && getParent().getWidth() > 0 ? getParent().getWidth()
					: getWidth();
			if (largura <= 0) {
				largura = 320;
			}
			largura = Math.max(160, largura);
			return new Dimension(largura, Math.max(160, alturaConteudo(largura)));
		}

		private int alturaConteudo(int largura) {
			BufferedImage imagem = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
			Graphics2D g2 = EstiloComercioPorto.preparar(imagem.createGraphics());
			try {
				return renderizar(g2, largura, false);
			} finally {
				g2.dispose();
			}
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			int largura = getWidth();
			if (largura <= 0) {
				g2.dispose();
				return;
			}
			int altura = Math.max(getHeight(), 160);
			EstiloComercioPorto.pintarCartaoEscuro(g2, largura, altura, false);
			renderizar(g2, largura, true);
			g2.dispose();
		}

		private int renderizar(Graphics2D g2, int largura, boolean desenhar) {
			int x = 12;
			int larguraTexto = Math.max(80, largura - 24);
			int y = 20;
			g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 11.5f));
			g2.setColor(EstiloComercioPorto.OURO_CLARO);
			if (desenhar) {
				g2.drawString("IMPACTOS (" + impactos.size() + ")", x, y);
			}
			y += 18;
			g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 10.5f));
			g2.setColor(EstiloComercioPorto.CREME);
			if (impactos.isEmpty()) {
				g2.setColor(new Color(0xB9AB8F));
				if (desenhar) {
					g2.drawString("Nenhum impacto aplicado ainda.", x, y);
				}
				y += 18;
			} else {
				for (ObjetoApresentacao impacto : impactos) {
					String texto = textoImpacto(impacto);
					if (desenhar) {
						pintarTextoQuebrado(g2, texto, x, y, larguraTexto, 13);
					}
					int linhas = linhasDeTexto(g2, texto, larguraTexto);
					y += linhas * 13 + 4;
				}
			}
			y += 8;
			if (desenhar) {
				g2.setColor(EstiloComercioPorto.OURO_ESCURO);
				g2.setStroke(new BasicStroke(1f));
				g2.drawLine(x, y - 8, largura - x, y - 8);
			}
			g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 11.5f));
			g2.setColor(EstiloComercioPorto.OURO_CLARO);
			if (desenhar) {
				g2.drawString("REGISTRO DO COMBATE", x, y + 6);
			}
			y += 24;
			g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 10.5f));
			if (eventos.isEmpty()) {
				g2.setColor(new Color(0xB9AB8F));
				if (desenhar) {
					g2.drawString("Sem eventos de combate registrados.", x, y);
				}
				y += 16;
			} else {
				int inicio = Math.max(0, eventos.size() - 30);
				for (int i = inicio; i < eventos.size(); i++) {
					String texto = eventos.get(i);
					g2.setColor(i == eventos.size() - 1 ? EstiloComercioPorto.CREME
							: new Color(0xD0C2A4));
					if (desenhar) {
						pintarTextoQuebrado(g2, "• " + texto, x, y, larguraTexto, 13);
					}
					int linhas = linhasDeTexto(g2, "• " + texto, larguraTexto);
					y += linhas * 13 + 4;
				}
			}
			return y + 10;
		}

		private String textoImpacto(ObjetoApresentacao impacto) {
			int ordem = inteiro(impacto, "ordem", 0);
			String origem = impacto.getString("origem").orElse("?");
			String alvo = impacto.getString("alvo").orElse("?");
			String local = impacto.getString("localFinal")
					.filter(texto -> !texto.isBlank())
					.or(() -> impacto.getString("localRolado")).orElse("");
			StringBuilder texto = new StringBuilder("#").append(ordem).append(" ")
					.append(nomeParticipante(origem)).append(" → ").append(nomeParticipante(alvo));
			if (!local.isBlank()) {
				texto.append(" em ").append(rotuloLocal(local));
			}
			if (impacto.getBoolean("escolhaDoAlvo").orElse(false)) {
				texto.append(" (escolha do alvo)");
			}
			if (impacto.getBoolean("redirecionadoCasco").orElse(false)) {
				texto.append(" (redirecionado ao casco)");
			}
			if (impacto.getBoolean("refletido").orElse(false)) {
				texto.append(" (refletido ao atacante)");
			}
			if (impacto.getBoolean("absorvido").orElse(false)) {
				texto.append(" (absorvido)");
			}
			if (impacto.getBoolean("anulado").orElse(false)) {
				texto.append(" (anulado)");
			}
			String arma = impacto.getString("armaEspecial").orElse("");
			if (!arma.isBlank()) {
				texto.append(" [").append(rotuloArmaCurto(arma)).append("]");
			}
			return texto.toString();
		}

		@Override
		public Dimension getPreferredScrollableViewportSize() {
			return new Dimension(320, 520);
		}

		@Override
		public int getScrollableUnitIncrement(Rectangle visivel, int orientacao, int direcao) {
			return 18;
		}

		@Override
		public int getScrollableBlockIncrement(Rectangle visivel, int orientacao, int direcao) {
			return 120;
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

	private final class PainelResultado extends JPanel {

		private static final long serialVersionUID = 1L;
		private final JPanel cabecalho = new JPanel() {
			private static final long serialVersionUID = 1L;

			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				Graphics2D g2 = EstiloComercioPorto.preparar(g);
				int largura = getWidth();
				int centro = largura / 2;
				g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 22f));
				g2.setColor(EstiloComercioPorto.OURO_CLARO);
				EstiloComercioPorto.textoCentralizado(g2, desfechoRotulo(), centro, 34);
				g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11f));
				g2.setColor(new Color(0xD8C9A8));
				EstiloComercioPorto.textoCentralizado(g2,
						nomeParticipante(agressorId).toUpperCase(Locale.ROOT) + " × "
								+ nomeParticipante(defensorId).toUpperCase(Locale.ROOT),
						centro, 58);
				g2.setColor(EstiloComercioPorto.OURO_ESCURO);
				g2.drawLine(24, 70, largura - 24, 70);
				g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 11f));
				g2.setColor(EstiloComercioPorto.CREME);
				String resultado = resultadoParaMim();
				String linha = vencedor.isBlank() ? "" : "Vencedor: " + nomeParticipante(vencedor);
				if (!resultado.isBlank()) {
					linha += linha.isBlank() ? "Seu resultado: " + resultado
							: "  •  Seu resultado: " + resultado;
				}
				if (!motivoEncerramento.isBlank()) {
					linha += (linha.isBlank() ? "" : "  •  ") + motivoEncerramento;
				}
				EstiloComercioPorto.textoCentralizado(g2,
						EstiloComercioPorto.textoQueCabe(g2, linha, g2.getFont(), largura - 48),
						centro, 92);
				g2.dispose();
			}
		};
		private final JPanel conteudo = new JPanel();
		private final JScrollPane rolagem;

		PainelResultado() {
			setOpaque(false);
			setLayout(new BorderLayout(0, 8));
			setPreferredSize(new Dimension(760, 380));
			setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

			cabecalho.setOpaque(false);
			cabecalho.setPreferredSize(new Dimension(720, 112));
			cabecalho.setMinimumSize(new Dimension(360, 112));
			add(cabecalho, BorderLayout.NORTH);

			conteudo.setOpaque(false);
			conteudo.setLayout(new BoxLayout(conteudo, BoxLayout.Y_AXIS));
			conteudo.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
			rolagem = new JScrollPane(conteudo);
			rolagem.setBorder(null);
			rolagem.setOpaque(false);
			rolagem.getViewport().setOpaque(false);
			rolagem.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
			rolagem.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
			rolagem.getVerticalScrollBar().setUnitIncrement(18);
			add(rolagem, BorderLayout.CENTER);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			EstiloComercioPorto.pintarCartaoEscuro(g2, getWidth(), getHeight(), true);
			g2.dispose();
			super.paintComponent(g);
		}

		void atualizarConteudo() {
			conteudo.removeAll();
			Map<Integer, List<String>> linhasPorRodada = new LinkedHashMap<>();
			for (ValorApresentacao valor : combate.getArray("rodadas")
					.orElse(ListaApresentacao.empty()).values()) {
				if (!(valor instanceof ObjetoApresentacao rodada)) {
					continue;
				}
				int numero = inteiro(rodada, "rodada", 1);
				List<String> linhas = new ArrayList<>();
				String acaoA = rodada.getString("acaoAgressor").orElse("");
				String acaoD = rodada.getString("acaoDefensor").orElse("");
				linhas.add("Ações: " + nomeParticipante(agressorId) + " — " + rotuloAcao(acaoA)
						+ "  •  " + nomeParticipante(defensorId) + " — " + rotuloAcao(acaoD));

				ObjetoApresentacao testeA = rodada.getObject("testeAgressor").orElse(null);
				ObjetoApresentacao testeD = rodada.getObject("testeDefensor").orElse(null);
				if (testeA != null) {
					linhas.add("Teste - " + nomeParticipante(agressorId) + ": "
							+ inteiro(testeA, "sucessos", 0) + " sucesso(s) em "
							+ inteiro(testeA, "quantidadeDados", 0) + " dado(s)");
				}
				if (testeD != null) {
					linhas.add("Teste - " + nomeParticipante(defensorId) + ": "
							+ inteiro(testeD, "sucessos", 0) + " sucesso(s) em "
							+ inteiro(testeD, "quantidadeDados", 0) + " dado(s)");
				}
				int danosA = inteiro(rodada, "impactosAgressor", 0);
				int danosD = inteiro(rodada, "impactosDefensor", 0);
				linhas.add("Danos causados: " + nomeParticipante(agressorId) + " " + danosA
						+ "  •  " + nomeParticipante(defensorId) + " " + danosD);
				linhasPorRodada.put(numero, linhas);
			}

			for (ObjetoApresentacao impacto : impactos) {
				String origem = impacto.getString("origem").orElse("");
				String alvo = impacto.getString("alvo").orElse("");
				String local = impacto.getString("localFinal")
						.or(() -> impacto.getString("localRolado")).orElse("");
				boolean refletido = impacto.getBoolean("refletido").orElse(false);
				String linha = "Impacto: " + nomeParticipante(refletido ? alvo : origem) + " → "
						+ nomeParticipante(refletido ? origem : alvo) + " — " + rotuloLocal(local);
				if (impacto.getBoolean("anulado").orElse(false)) {
					linha += " (evitado)";
				} else if (impacto.getBoolean("absorvido").orElse(false)) {
					linha += " (absorvido)";
				}
				int rodada = Math.max(1, inteiro(combate, "rodada", 1));
				linhasPorRodada.computeIfAbsent(rodada, chave -> new ArrayList<>()).add(linha);
			}

			List<String> efeitos = new ArrayList<>();
			for (ValorApresentacao valor : publica.getArray("eventos").orElse(ListaApresentacao.empty()).values()) {
				if (!(valor instanceof ObjetoApresentacao evento)) {
					continue;
				}
				String acao = evento.getString("acao").orElse("");
				String chave = acao.toUpperCase(Locale.ROOT);
				if (!chave.contains("GLORIA") && !chave.contains("ARMA_ESPECIAL")
						&& !chave.contains("MODIFICACAO") && !chave.contains("ESPECIALISTA")
						&& !chave.contains("CASCO_REFORCADO") && !chave.contains("GANCHOS")
						&& !chave.contains("RECARGA")) {
					continue;
				}
				String detalhe = evento.getString("detalhe").filter(texto -> !texto.isBlank())
						.orElseGet(() -> rotuloEventoCombate(acao));
				efeitos.add(textoEventoAmigavel(detalhe));
			}
			if (!efeitos.isEmpty()) {
				int rodada = linhasPorRodada.isEmpty()
						? 1 : linhasPorRodada.keySet().stream().mapToInt(Integer::intValue).max().orElse(1);
				List<String> linhas = linhasPorRodada.computeIfAbsent(rodada, chave -> new ArrayList<>());
				linhas.add("Carta / melhoria / arma:");
				linhas.addAll(efeitos.stream().map(texto -> "• " + texto).toList());
			}

			if (linhasPorRodada.isEmpty()) {
				addCard("Rodada: 1", List.of("Nenhum detalhe de rodada registrado."));
			} else {
				for (Map.Entry<Integer, List<String>> entrada : linhasPorRodada.entrySet()) {
					addCard("Rodada: " + entrada.getKey(), entrada.getValue());
				}
			}
			if (!posBatalha.isEmpty()) {
				addCard("Pós-batalha", posBatalha);
			}
			addCardSaque();
			conteudo.revalidate();
			conteudo.repaint();
			cabecalho.repaint();
			revalidate();
			repaint();
		}

		private void addCardSaque() {
			if (saquePendente.isEmpty()) {
				return;
			}
			String alvo = saquePendente.getString("alvo").orElse("");
			String tipoAlvo = saquePendente.getString("tipoAlvo").orElse("");
			int ouroDisponivel = inteiro(saquePendente, "ouroDisponivel", 0);
			boolean podeCapturar = saquePendente.getBoolean("podeCapturarNavio").orElse(false);
			boolean possuiItens = ouroDisponivel > 0
					|| saquePendente.getArray("cargas").orElse(ListaApresentacao.empty()).size() > 0
					|| saquePendente.getArray("cartasGloria").orElse(ListaApresentacao.empty()).size() > 0
					|| !saquePendente.getString("rumor").orElse("").isBlank()
					|| saquePendente.getArray("armas").orElse(ListaApresentacao.empty()).size() > 0
					|| saquePendente.getArray("especialistas").orElse(ListaApresentacao.empty()).size() > 0;
			if (!podeCapturar && !possuiItens) {
				return;
			}

			JPanel card = criarCardFundo();
			JLabel titulo = new JLabel("REIVINDICAR ESPÓLIO", SwingConstants.LEFT);
			titulo.setFont(EstiloComercioPorto.fonte(Font.BOLD, 14f));
			titulo.setForeground(EstiloComercioPorto.OURO_CLARO);
			titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
			card.add(titulo);
			card.add(Box.createVerticalStrut(6));

			JTextArea alvoArea = new JTextArea("Derrotado: " + nomeParticipante(alvo)
					+ (tipoAlvo.isBlank() ? "" : " • " + humanizarCodigo(tipoAlvo)));
			alvoArea.setEditable(false);
			alvoArea.setFocusable(false);
			alvoArea.setOpaque(false);
			alvoArea.setLineWrap(true);
			alvoArea.setWrapStyleWord(true);
			alvoArea.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 11.5f));
			alvoArea.setForeground(EstiloComercioPorto.CREME);
			alvoArea.setAlignmentX(Component.LEFT_ALIGNMENT);
			card.add(alvoArea);

			if (podeCapturar) {
				EstiloComercioPorto.BotaoPorto reivindicar = new EstiloComercioPorto.BotaoPorto(
						"REIVINDICAR EMBARCAÇÃO", true);
				reivindicar.setName("reivindicarEmbarcacaoCombate");
				reivindicar.setAlignmentX(Component.LEFT_ALIGNMENT);
				reivindicar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
				reivindicar.addActionListener(evento -> enviarSaqueResultado("CAPTURAR"));
				card.add(Box.createVerticalStrut(8));
				card.add(reivindicar);
			}

			if (!possuiItens) {
				conteudo.add(card);
				conteudo.add(Box.createVerticalStrut(8));
				return;
			}

			JTextField ouro = new JTextField("0", 6);
			ouro.setName("ouroSaqueCombate");
			ouro.setToolTipText("Máximo disponível: " + ouroDisponivel);
			ouro.setMaximumSize(new Dimension(160, 32));
			ouro.setAlignmentX(Component.LEFT_ALIGNMENT);
			card.add(Box.createVerticalStrut(8));
			card.add(rotuloCampo("Ouro a reivindicar (máximo " + ouroDisponivel + "):"));
			card.add(ouro);

			List<JCheckBox> caixas = new ArrayList<>();
			adicionarSelecaoSaque(card, caixas, "Cargas", saquePendente
					.getArray("cargas").orElse(ListaApresentacao.empty()), "id", true);
			adicionarSelecaoSaque(card, caixas, "Cartas de Glória", saquePendente
					.getArray("cartasGloria").orElse(ListaApresentacao.empty()), "id", false);
			adicionarSelecaoSaque(card, caixas, "Armas especiais", saquePendente
					.getArray("armas").orElse(ListaApresentacao.empty()), "texto", false);
			adicionarSelecaoSaque(card, caixas, "Especialistas", saquePendente
					.getArray("especialistas").orElse(ListaApresentacao.empty()), "id", false);

			String rumor = saquePendente.getString("rumor").orElse("");
			if (!rumor.isBlank()) {
				JCheckBox rumorBox = new JCheckBox("Rumor: " + rumor);
				rumorBox.setName("rumorSaqueCombate");
				rumorBox.setActionCommand(rumor);
				rumorBox.setOpaque(false);
				rumorBox.setForeground(EstiloComercioPorto.CREME);
				rumorBox.setAlignmentX(Component.LEFT_ALIGNMENT);
				caixas.add(rumorBox);
				card.add(rumorBox);
			}

			EstiloComercioPorto.BotaoPorto confirmar = new EstiloComercioPorto.BotaoPorto(
					"CONFIRMAR SELEÇÃO", true);
			confirmar.setName("confirmarSelecaoSaqueCombate");
			confirmar.setAlignmentX(Component.LEFT_ALIGNMENT);
			confirmar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
			confirmar.addActionListener(evento -> confirmarSelecaoSaqueResultado(ouro, caixas));
			card.add(Box.createVerticalStrut(8));
			card.add(confirmar);

			conteudo.add(card);
			conteudo.add(Box.createVerticalStrut(8));
		}

		private JPanel criarCardFundo() {
			JPanel card = new JPanel() {
				private static final long serialVersionUID = 1L;

				@Override
				protected void paintComponent(Graphics g) {
					super.paintComponent(g);
					Graphics2D g2 = EstiloComercioPorto.preparar(g);
					RoundRectangle2D forma = new RoundRectangle2D.Double(1, 1, getWidth() - 2,
							getHeight() - 2, 12, 12);
					g2.setColor(new Color(0x1B2B34, true));
					g2.fill(forma);
					g2.setColor(new Color(0x5F7078));
					g2.setStroke(new BasicStroke(1f));
					g2.draw(forma);
					g2.dispose();
				}
			};
			card.setOpaque(false);
			card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
			card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
			card.setAlignmentX(Component.LEFT_ALIGNMENT);
			card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
			return card;
		}

		private JLabel rotuloCampo(String texto) {
			JLabel label = new JLabel(texto);
			label.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11f));
			label.setForeground(new Color(0xD8C9A8));
			label.setAlignmentX(Component.LEFT_ALIGNMENT);
			return label;
		}

		private void adicionarSelecaoSaque(JPanel card, List<JCheckBox> caixas, String titulo,
				ListaApresentacao itens, String chaveId, boolean carga) {
			if (itens == null || itens.isEmpty()) {
				return;
			}
			card.add(Box.createVerticalStrut(8));
			card.add(rotuloCampo(titulo + ":"));
			for (ValorApresentacao valor : itens.values()) {
				String id = "";
				String rotulo = "";
				if (valor instanceof ObjetoApresentacao objeto) {
					id = objeto.getString("id").orElse("");
					String nome = objeto.getString("nome").orElse("");
					String mercadoria = objeto.getString("mercadoria").orElse("");
					rotulo = carga && !mercadoria.isBlank()
							? mercadoria + " (" + id + ")"
							: (!nome.isBlank() ? nome : id);
				} else if (valor instanceof TextoApresentacao texto) {
					id = texto.value();
					rotulo = chaveId.equals("texto") ? rotuloArmaCurto(id) : nomeCartaGloriaOuId(id);
				}
				if (id.isBlank()) {
					continue;
				}
				JCheckBox caixa = new JCheckBox(rotulo.isBlank() ? id : rotulo);
				caixa.setActionCommand(id);
				caixa.setName(titulo);
				caixa.setOpaque(false);
				caixa.setForeground(EstiloComercioPorto.CREME);
				caixa.setAlignmentX(Component.LEFT_ALIGNMENT);
				caixas.add(caixa);
				card.add(caixa);
			}
		}

		private String nomeCartaGloriaOuId(String id) {
			try {
				String nome = CartasCatalogo.nomeCartaGloria(catalogo, id);
				return nome == null || nome.isBlank() || nome.equals(id) ? id : nome;
			} catch (RuntimeException e) {
				return id;
			}
		}

		private void confirmarSelecaoSaqueResultado(JTextField ouroField, List<JCheckBox> caixas) {
			int ouro;
			try {
				ouro = Integer.parseInt(ouroField.getText().trim());
			} catch (RuntimeException e) {
				mostrarErro("Informe uma quantidade válida de ouro.");
				return;
			}
			if (ouro < 0) {
				mostrarErro("O ouro não pode ser negativo.");
				return;
			}
			List<String> cargas = new ArrayList<>();
			List<String> cartas = new ArrayList<>();
			List<String> armas = new ArrayList<>();
			List<String> especialistas = new ArrayList<>();
			boolean rumor = false;
			for (JCheckBox caixa : caixas) {
				if (!caixa.isSelected()) {
					continue;
				}
				String categoria = caixa.getName() == null ? "" : caixa.getName();
				String id = caixa.getActionCommand();
				if ("rumorSaqueCombate".equals(categoria)) {
					rumor = true;
				} else if ("Cargas".equals(categoria)) {
					cargas.add(id);
				} else if ("Cartas de Glória".equals(categoria)) {
					cartas.add(id);
				} else if ("Armas especiais".equals(categoria)) {
					armas.add(id);
				} else if ("Especialistas".equals(categoria)) {
					especialistas.add(id);
				}
			}
			enviarSaqueSelecaoResultado(ouro, cargas, cartas, rumor, armas, especialistas);
		}

		private void addCard(String titulo, List<String> linhas) {
			JPanel card = new JPanel() {
				private static final long serialVersionUID = 1L;

				@Override
				protected void paintComponent(Graphics g) {
					super.paintComponent(g);
					Graphics2D g2 = EstiloComercioPorto.preparar(g);
					RoundRectangle2D forma = new RoundRectangle2D.Double(1, 1, getWidth() - 2,
							getHeight() - 2, 12, 12);
					g2.setColor(new Color(0x1B2B34, true));
					g2.fill(forma);
					g2.setColor(new Color(0x5F7078));
					g2.setStroke(new BasicStroke(1f));
					g2.draw(forma);
					g2.dispose();
				}
			};
			card.setOpaque(false);
			card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
			card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
			card.setAlignmentX(Component.LEFT_ALIGNMENT);
			card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

			JLabel tituloLabel = new JLabel(titulo, SwingConstants.LEFT);
			tituloLabel.setFont(EstiloComercioPorto.fonte(Font.BOLD, 14f));
			tituloLabel.setForeground(EstiloComercioPorto.OURO_CLARO);
			tituloLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
			card.add(tituloLabel);
			card.add(Box.createVerticalStrut(6));

			for (String linha : linhas) {
				JTextArea texto = new JTextArea(linha);
				texto.setEditable(false);
				texto.setFocusable(false);
				texto.setLineWrap(true);
				texto.setWrapStyleWord(true);
				texto.setOpaque(false);
				texto.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 11.5f));
				texto.setForeground(EstiloComercioPorto.CREME);
				texto.setAlignmentX(Component.LEFT_ALIGNMENT);
				card.add(texto);
			}
			conteudo.add(card);
			conteudo.add(Box.createVerticalStrut(8));
		}
	}
}
