package com.dsg.nexusmod.mermar.apresentacao.isometrica;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.ImageObserver;
import java.awt.image.PixelGrabber;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.ToolTipManager;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.dominio.AdjacenciaMapa;
import com.dsg.nexusmod.mermar.dominio.MapaCatalogo;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;

/**
 * Painel Swing/Java2D da visão isométrica do tabuleiro (módulo de apresentação
 * puro, sem dependência de {@code plugin-mermar}).
 *
 * <p>Responsabilidades: desenhar o mapa-base ({@link FornecedorArtes}), zonas,
 * adjacências ({@link MapaCatalogo}), portos, navios e NPCs com animação de
 * deslocamento interpolada em coordenadas de mundo (~1350 ms, mapa por id
 * estável que não reinicia com atualização de payload), rótulos curtos/
 * tooltips, câmera com roda ancorada no cursor, pan por arraste com limiar de
 * 5 px, teclas {@code +}/{@code -}/{@code 0}/{@code Home} via
 * {@code InputMap/ActionMap} ({@code WHEN_FOCUSED}), e hit-test semântico
 * delegado ao {@link OuvinteTabuleiroIsometrico}.
 *
 * <p>Todo o estado Swing é mantido na EDT: os mutadores públicos agendam a
 * alteração com {@link SwingUtilities#invokeLater(Runnable)} quando chamados
 * fora da EDT (executam de forma síncrona quando já estão na EDT). Leituras de
 * consulta ({@link #camera()}, âncoras, {@link #alvoEm(int, int)}) devem ser
 * feitas na EDT. O construtor recebe layout, mapa e fornecedor de artes já
 * carregados (carregamento pesado é responsabilidade do chamador, fora da
 * EDT).
 *
 * <p>Quando {@link #definirMenuAberto(boolean) menuAberto} é {@code true}, o
 * painel não responde a roda/atalhos/pan/clique de tabuleiro (o overlay de
 * menus do {@code plugin-mermar} consome os eventos). {@code paintComponent}
 * nunca propaga exceção por dados/artes ausentes: usa fallback Java2D.
 *
 * <p>As artes podem ser carregadas fora da EDT com
 * {@link #precarregarImagens(LayoutIsometrico, MapaCatalogo, FornecedorArtes)}
 * e injetadas pelo construtor
 * {@link #TabuleiroIsometricoPanel(LayoutIsometrico, MapaCatalogo, FornecedorArtes, Map)};
 * nesse modo o painel nunca consulta o fornecedor ao construir, pintar,
 * calcular âncoras ou no hit-test. Os botões de câmera {@code +}, {@code -} e
 * {@code fit/reset} são desenhados em Java2D no canto inferior direito,
 * independentes de artes, e têm prioridade sobre o hit-test do mundo. A
 * direção dos sprites segue o kit: 0 = Norte, sentido horário
 * (N, NE, E, SE, S, SO, O, NO).
 */
public final class TabuleiroIsometricoPanel extends JPanel {

	private static final long serialVersionUID = 1L;

	/** Duração da animação de deslocamento em milissegundos (jogador e NPC). */
	public static final long DURACAO_ANIMACAO_MS = 1_350L;

	/** Duração da animação de deslocamento em nanossegundos. */
	public static final long DURACAO_ANIMACAO_NANOS = DURACAO_ANIMACAO_MS * 1_000_000L;

	/** Fator de zoom dos botões/atalhos +/-. */
	public static final double FATOR_ZOOM_BOTAO = 1.2;

	/** Fator base do zoom por passo de roda do mouse. */
	public static final double FATOR_ZOOM_RODA = 1.12;

	/** Deslocamento em pixels do pan pelas setas do teclado. */
	public static final int PASSO_PAN_TECLA = 40;

	/** Botões de câmera desenhados em Java2D no canto inferior direito. */
	public enum BotaoCamera {
		/** Aumenta o zoom no centro do viewport. */
		ZOOM_IN,
		/** Diminui o zoom no centro do viewport. */
		ZOOM_OUT,
		/** Volta ao fit centralizado (reset). */
		RESET
	}

	/** Lado de cada botão de câmera em pixels de tela. */
	public static final int BOTAO_CAMERA_TAMANHO = 34;

	/** Margem dos botões de câmera em relação à borda inferior/direita. */
	public static final int BOTAO_CAMERA_MARGEM = 12;

	/** Espaçamento vertical entre os botões de câmera em pixels. */
	public static final int BOTAO_CAMERA_ESPACO = 6;

	private static final double EPS = 1e-6;
	private static final long INTERVALO_TIMER_MS = 16L;

	// Geometria nominal em mundo usada para separação/colisão e camadas de contraste.
	private static final double PORTO_LARGURA_MUNDO = LayoutIsometrico.PORTO_LARGURA_MUNDO;
	private static final double PORTO_ALTURA_MUNDO = LayoutIsometrico.PORTO_ALTURA_MUNDO;
	private static final double PORTO_MARGEM_BASE_MUNDO = LayoutIsometrico.PORTO_MARGEM_BASE_MUNDO;
	private static final double NAVIO_TAMANHO_MUNDO = 120.0;
	private static final double NPC_TAMANHO_MUNDO = 100.0;
	// Sprites de embarcação: margem de 16 px em arte 192x192 (fração 16/192).
	private static final double FRACAO_MARGEM_BASE_SPRITE = 16.0 / 192.0;
	private static final double NAVIO_MARGEM_BASE_MUNDO = NAVIO_TAMANHO_MUNDO * FRACAO_MARGEM_BASE_SPRITE; // 10
	private static final double NPC_MARGEM_BASE_MUNDO = NPC_TAMANHO_MUNDO * FRACAO_MARGEM_BASE_SPRITE; // 8.3333
	private static final double SEPARACAO_GAP = 6.0;
	/**
	 * Direção isométrica (0 = Norte, sentido horário) em que o barco fica virado
	 * para a esquerda (Oeste) quando atracado ou sem rumo conhecido; em
	 * deslocamento o sprite encara o lado para onde está indo.
	 */
	static final int DIRECAO_BARCO_ESQUERDA = 6;
	/** Deslocamento mínimo (em mundo) que reorienta o barco por um novo rumo. */
	private static final double DESLOCAMENTO_MINIMO_DIRECAO = 1.0;
	/** Escala do navio atracado: 40% menor que o navio em alto-mar. */
	static final double ESCALA_NAVIO_ATRACADO = 0.6;
	private static final double SEPARACAO_EPS = 0.01;
	private static final int SEPARACAO_MAX_ITERACOES = 1024;
	private static final double ANEL_NAVIO_RAIO_X_MUNDO = 76.0;
	private static final double ANEL_NAVIO_RAIO_Y_MUNDO = 32.0;
	private static final double ANEL_NPC_RAIO_X_MUNDO = 62.0;
	private static final double ANEL_NPC_RAIO_Y_MUNDO = 27.0;
	private static final double ANEL_DESLOCAMENTO_Y_MUNDO = 10.0;
	private static final double SOMBRA_NAVIO_RAIO_X_MUNDO = 64.0;
	private static final double SOMBRA_NAVIO_RAIO_Y_MUNDO = 22.0;
	private static final double SOMBRA_NPC_RAIO_X_MUNDO = 54.0;
	private static final double SOMBRA_NPC_RAIO_Y_MUNDO = 19.0;
	// Marcadores estáticos: cenas de desfecho no porte de navio (120); barco
	// mercante 40% menor (fator 0.6 -> 72 mundo), incluindo sombra/anel/colisão.
	private static final double MARCADOR_TAMANHO_MUNDO = NAVIO_TAMANHO_MUNDO;
	private static final double FATOR_TAMANHO_MERCADOR = 0.6;
	private static final double MERCADOR_TAMANHO_MUNDO = MARCADOR_TAMANHO_MUNDO * FATOR_TAMANHO_MERCADOR;
	private static final double MERCADOR_MARGEM_BASE_MUNDO = NAVIO_MARGEM_BASE_MUNDO * FATOR_TAMANHO_MERCADOR;
	private static final double MERCADOR_ANEL_RAIO_X_MUNDO = ANEL_NAVIO_RAIO_X_MUNDO * FATOR_TAMANHO_MERCADOR;
	private static final double MERCADOR_ANEL_RAIO_Y_MUNDO = ANEL_NAVIO_RAIO_Y_MUNDO * FATOR_TAMANHO_MERCADOR;
	private static final double MERCADOR_ANEL_DESLOCAMENTO_Y_MUNDO = ANEL_DESLOCAMENTO_Y_MUNDO
			* FATOR_TAMANHO_MERCADOR;
	private static final Color COR_ANEL_MERCADOR = new Color(0xC62828);
	private static final float ESPESSURA_ANEL_MERCADOR_FIT_PX = 3.5f;
	private static final String CHAVE_NAUFRAGIO = "naufragio";
	private static final String CHAVE_CAIXAS_CARGA = "caixasCarga";
	private static final List<Nacao> NACOES_MERCADOR = List.of(Nacao.ESPANHA, Nacao.INGLATERRA,
			Nacao.FRANCA, Nacao.HOLANDA);

	private static final Color COR_ANEL_J1 = new Color(0xE27D7D);
	private static final Color COR_ANEL_J2 = new Color(0x7DD99A);
	private static final Color COR_ANEL_J3 = new Color(0xE0B45C);
	private static final Color COR_ANEL_J4 = new Color(0x6FC3DF);
	private static final Color[] PALETA_ANEL_BARCOS = { COR_ANEL_J1, COR_ANEL_J2, COR_ANEL_J3, COR_ANEL_J4 };
	private static final Color COR_ANEL_NPC_PIRATA = new Color(0x111111);
	private static final Color COR_ANEL_NPC_NAO_PIRATA = Color.WHITE;
	private static final Font FONTE_ZONA = new Font(Font.SANS_SERIF, Font.PLAIN, 11);
	private static final Font FONTE_ROTULO = new Font(Font.SANS_SERIF, Font.BOLD, 11);

	private static final Color COR_FUNDO = new Color(10, 32, 48);
	private static final Color COR_OCEANO = new Color(16, 62, 94);
	private static final Color[] CORES_FALLBACK_ZONAS = {
			new Color(24, 92, 124), new Color(31, 112, 140), new Color(22, 84, 112),
			new Color(34, 120, 146), new Color(26, 100, 128)
	};

	private final LayoutIsometrico layout;
	private final MapaCatalogo mapa;
	private final FornecedorArtes artes;
	private final boolean imagensPreCarregadas;
	private final HitTestIsometrico hitTest;
	private final CameraIsometrica camera;
	private final LongSupplier relogioNanos;
	private final boolean timerAutomatico;
	private final Map<String, EstadoEntidade> navios = new LinkedHashMap<>();
	private final Map<String, EstadoEntidade> npcs = new LinkedHashMap<>();
	private final List<Marcador> marcadores = new ArrayList<>();
	private final Map<String, Optional<Image>> cacheArtes = new HashMap<>();
	private final Map<String, RetanguloRenderizado> cacheCaixaEncostoPorto = new HashMap<>();
	private final Map<String, String> nomesJogadores = new LinkedHashMap<>();
	private final List<String> ordemJogadores = new ArrayList<>();
	private Set<String> atividadesPortoUtilizadas = Set.of();
	private ObjetoApresentacao visaoPrivada = ObjetoApresentacao.empty();
	private String jogadorId = "";
	private OuvinteTabuleiroIsometrico ouvinte;
	private boolean menuAberto;
	private AlvoTabuleiro alvoHover;
	private Set<String> zonasDestacadas = Set.of();

	private boolean pressionado;
	private boolean arrastando;
	private int pressX;
	private int pressY;
	private int ultimoPanX;
	private int ultimoPanY;

	private Timer timerAnimacao;

	/**
	 * Cria o painel com relógio de sistema e timer Swing para animações.
	 *
	 * @param layout layout isométrico validado (não nulo)
	 * @param mapa catálogo do mapa para nomes/adjacências/nacionalidades (não nulo)
	 * @param artes fornecedor de imagens (não nulo; pode ser placeholder)
	 */
	public TabuleiroIsometricoPanel(LayoutIsometrico layout, MapaCatalogo mapa, FornecedorArtes artes) {
		this(layout, mapa, artes, System::nanoTime, true, null);
	}

	/**
	 * Cria o painel usando exclusivamente o cache de imagens pré-carregado
	 * (obtido por {@link #precarregarImagens(LayoutIsometrico, MapaCatalogo, FornecedorArtes)}
	 * fora da EDT). Neste modo o painel nunca chama {@link FornecedorArtes} nem
	 * lê arquivos durante construção, pintura, âncoras ou hit-test: imagens
	 * ausentes caem no fallback Java2D e os pivôs usam o padrão do contrato
	 * {@code (largura/2, max(0, altura-16))}.
	 *
	 * @param layout layout isométrico validado (não nulo)
	 * @param mapa catálogo do mapa (não nulo)
	 * @param artes fornecedor de artes (pode ser nulo; não será chamado)
	 * @param imagensPrecarregadas mapa imutável de chave interna → imagem
	 *        (produzido por {@link #precarregarImagens}); chaves ausentes usam fallback
	 */
	public TabuleiroIsometricoPanel(LayoutIsometrico layout, MapaCatalogo mapa, FornecedorArtes artes,
			Map<String, Image> imagensPrecarregadas) {
		this(layout, mapa, artes, System::nanoTime, true, imagensPrecarregadas);
	}

	/**
	 * Cria o painel com relógio injetável e sem timer automático (uso em testes
	 * determinísticos: o chamador avança o relógio e chama
	 * {@link #atualizarAnimacoes()}).
	 *
	 * @param layout layout isométrico validado (não nulo)
	 * @param mapa catálogo do mapa (não nulo)
	 * @param artes fornecedor de imagens (não nulo)
	 * @param relogioNanos fonte de tempo monotônica em nanossegundos (não nula)
	 */
	public TabuleiroIsometricoPanel(LayoutIsometrico layout, MapaCatalogo mapa, FornecedorArtes artes,
			LongSupplier relogioNanos) {
		this(layout, mapa, artes, relogioNanos, false, null);
	}

	private TabuleiroIsometricoPanel(LayoutIsometrico layout, MapaCatalogo mapa, FornecedorArtes artes,
			LongSupplier relogioNanos, boolean timerAutomatico, Map<String, Image> imagensPrecarregadas) {
		this.layout = Objects.requireNonNull(layout, "layout isométrico é obrigatório");
		this.mapa = Objects.requireNonNull(mapa, "mapa do catálogo é obrigatório");
		this.relogioNanos = Objects.requireNonNull(relogioNanos, "relógio de animação é obrigatório");
		this.timerAutomatico = timerAutomatico;
		if (imagensPrecarregadas != null) {
			this.imagensPreCarregadas = true;
			this.artes = artes;
			for (Map.Entry<String, Image> entrada : imagensPrecarregadas.entrySet()) {
				if (entrada.getKey() != null && entrada.getValue() != null) {
					this.cacheArtes.put(entrada.getKey(), Optional.of(entrada.getValue()));
				}
			}
		} else {
			this.imagensPreCarregadas = false;
			this.artes = Objects.requireNonNull(artes, "fornecedor de artes é obrigatório");
		}
		this.hitTest = new HitTestIsometrico(layout);
		this.camera = new CameraIsometrica(layout.mundoLargura(), layout.mundoAltura());
		setOpaque(true);
		setBackground(COR_FUNDO);
		setPreferredSize(new Dimension(800, 600));
		setFocusable(true);
		setDoubleBuffered(true);
		instalarTeclado();
		instalarMouse();
		addComponentListener(new ComponentAdapter() {
			@Override
			public void componentResized(ComponentEvent e) {
				sincronizarViewport();
				repaint();
			}
		});
		if (timerAutomatico) {
			timerAnimacao = new Timer((int) INTERVALO_TIMER_MS, evento -> {
				if (!atualizarAnimacoes()) {
					pararTimer();
				}
				repaint();
			});
			timerAnimacao.setRepeats(true);
		}
		try {
			ToolTipManager.sharedInstance().registerComponent(this);
		} catch (RuntimeException ignorada) {
			// Ambiente headless restrito: tooltips são opcionais e não impedem o painel.
		}
	}

	// ------------------------------------------------------------------ API pública

	/**
	 * Atualiza os dados exibidos a partir das visões públicas/privadas. Pode ser
	 * chamada de qualquer thread: fora da EDT o processamento é agendado nela.
	 * Payloads repetidos (mesma posição lógica) não reiniciam animações em curso.
	 *
	 * @param visaoPublica visão pública da partida (documento de apresentação)
	 * @param jogadorId id do jogador visualizador (para destaque/âncora própria)
	 * @param nomesJogadores nomes exibidos por id de jogador (pode ser nulo)
	 * @param atividadesPortoUtilizadas atividades de porto já usadas (pode ser nulo)
	 * @param visaoPrivada visão privada do jogador (pode ser nula; não é exposta)
	 */
	public void atualizarVisao(ObjetoApresentacao visaoPublica, String jogadorId,
			Map<String, String> nomesJogadores, Set<String> atividadesPortoUtilizadas,
			ObjetoApresentacao visaoPrivada) {
		if (!SwingUtilities.isEventDispatchThread()) {
			ObjetoApresentacao publicaCopia = visaoPublica == null ? ObjetoApresentacao.empty()
					: visaoPublica.copia();
			ObjetoApresentacao privadaCopia = visaoPrivada == null ? ObjetoApresentacao.empty()
					: visaoPrivada.copia();
			Map<String, String> nomesCopia = nomesJogadores == null ? null
					: new LinkedHashMap<>(nomesJogadores);
			Set<String> atividadesCopia = atividadesPortoUtilizadas == null ? null
					: new LinkedHashSet<>(atividadesPortoUtilizadas);
			SwingUtilities.invokeLater(() -> atualizarVisao(publicaCopia, jogadorId, nomesCopia,
					atividadesCopia, privadaCopia));
			return;
		}
		aplicarVisao(visaoPublica, jogadorId, nomesJogadores, atividadesPortoUtilizadas, visaoPrivada);
	}

	/**
	 * Limpa entidades, animações, nomes e dados privados e volta a câmera ao fit.
	 * Pode ser chamada de qualquer thread.
	 */
	public void limparVisao() {
		if (!SwingUtilities.isEventDispatchThread()) {
			SwingUtilities.invokeLater(this::limparVisao);
			return;
		}
		navios.clear();
		npcs.clear();
		marcadores.clear();
		nomesJogadores.clear();
		ordemJogadores.clear();
		atividadesPortoUtilizadas = Set.of();
		visaoPrivada = ObjetoApresentacao.empty();
		jogadorId = "";
		alvoHover = null;
		zonasDestacadas = Set.of();
		pressionado = false;
		arrastando = false;
		pararTimer();
		camera.fit();
		repaint();
	}

	/**
	 * Define o ouvinte de cliques semânticos (nulo remove o ouvinte). Pode ser
	 * chamada de qualquer thread.
	 */
	public void definirOuvinte(OuvinteTabuleiroIsometrico ouvinte) {
		if (!SwingUtilities.isEventDispatchThread()) {
			SwingUtilities.invokeLater(() -> definirOuvinte(ouvinte));
			return;
		}
		this.ouvinte = ouvinte;
	}

	/**
	 * Define se há menu flutuante aberto sobre o painel. Quando {@code true}, o
	 * painel ignora roda/atalhos/pan/clique de tabuleiro (o overlay consome os
	 * eventos). Pode ser chamada de qualquer thread.
	 */
	public void definirMenuAberto(boolean aberto) {
		if (!SwingUtilities.isEventDispatchThread()) {
			SwingUtilities.invokeLater(() -> definirMenuAberto(aberto));
			return;
		}
		this.menuAberto = aberto;
		pressionado = false;
		arrastando = false;
		alvoHover = null;
		repaint();
	}

	/**
	 * Define as zonas que devem ser destacadas no mapa (por exemplo, os
	 * destinos alcançáveis durante a ação MOVER). Pode ser chamada de qualquer
	 * thread.
	 *
	 * @param zonas ids de zona ({@code Z01..Z17}); nulo ou vazio limpa o destaque
	 */
	public void definirZonasDestacadas(Set<String> zonas) {
		if (!SwingUtilities.isEventDispatchThread()) {
			Set<String> copia = zonas == null ? Set.of() : new LinkedHashSet<>(zonas);
			SwingUtilities.invokeLater(() -> definirZonasDestacadas(copia));
			return;
		}
		Set<String> normalizadas = new LinkedHashSet<>();
		if (zonas != null) {
			for (String zona : zonas) {
				if (zona != null && !zona.isBlank()) {
					normalizadas.add(zona.trim());
				}
			}
		}
		Set<String> novo = Set.copyOf(normalizadas);
		if (!novo.equals(zonasDestacadas)) {
			zonasDestacadas = novo;
			repaint();
		}
	}

	/** Ids das zonas atualmente destacadas (conjunto imutável; leitura na EDT). */
	public Set<String> zonasDestacadas() {
		return zonasDestacadas;
	}

	/** Câmera atual (mutável pelo próprio painel; leitura/ajuste na EDT). */
	public CameraIsometrica camera() {
		sincronizarViewport();
		return camera;
	}

	/** Volta a câmera ao fit centralizado (não faz nada com menu aberto). */
	public void resetCamera() {
		if (!SwingUtilities.isEventDispatchThread()) {
			SwingUtilities.invokeLater(this::resetCamera);
			return;
		}
		if (menuAberto) {
			return;
		}
		sincronizarViewport();
		camera.fit();
		repaint();
	}

	/** Aplica um passo de zoom no centro do viewport (não faz nada com menu aberto). */
	public void zoomIn() {
		if (!SwingUtilities.isEventDispatchThread()) {
			SwingUtilities.invokeLater(this::zoomIn);
			return;
		}
		if (menuAberto) {
			return;
		}
		sincronizarViewport();
		camera.zoomNoCentro(FATOR_ZOOM_BOTAO);
		repaint();
	}

	/** Aplica um passo de zoom para fora no centro do viewport (não faz nada com menu aberto). */
	public void zoomOut() {
		if (!SwingUtilities.isEventDispatchThread()) {
			SwingUtilities.invokeLater(this::zoomOut);
			return;
		}
		if (menuAberto) {
			return;
		}
		sincronizarViewport();
		camera.zoomNoCentro(1.0 / FATOR_ZOOM_BOTAO);
		repaint();
	}

	/**
	 * Layout isométrico associado ao painel. Não é possível expor o nome
	 * {@code layout()} porque {@link java.awt.Container#layout()} declara
	 * {@code void layout()} e a linguagem não permite sobrescrever mudando o tipo
	 * de retorno; este é o nome equivalente da API.
	 */
	public LayoutIsometrico layoutIsometrico() {
		return layout;
	}

	/**
	 * Âncora em pixels de tela do navio do próprio jogador (ou {@code null} se
	 * o jogador não foi informado ou não possui navio na visão atual).
	 */
	public Ponto2D ancoraNavioProprio() {
		if (jogadorId == null || jogadorId.isBlank()) {
			return null;
		}
		return ancoraNavio(jogadorId);
	}

	/** Âncora em pixels de tela do navio do jogador, na posição interpolada atual; {@code null} se ausente. */
	public Ponto2D ancoraNavio(String jogadorId) {
		return ancoraEntidade(navios, jogadorId);
	}

	/** Âncora em pixels de tela do NPC, na posição interpolada atual; {@code null} se ausente. */
	public Ponto2D ancoraNpc(String npcId) {
		return ancoraEntidade(npcs, npcId);
	}

	/** Âncora em pixels de tela da zona (coordenada de mundo transformada pela câmera); {@code null} se desconhecida. */
	public Ponto2D ancoraZona(String zonaId) {
		if (zonaId == null) {
			return null;
		}
		ZonaIsometrica zona = layout.zona(zonaId).orElse(null);
		if (zona == null) {
			return null;
		}
		sincronizarViewport();
		return camera.mundoParaTela(zona.ancora());
	}

	/** Âncora em pixels de tela do porto; {@code null} se desconhecido. */
	public Ponto2D ancoraPorto(String portoId) {
		if (portoId == null) {
			return null;
		}
		PortoIsometrico porto = layout.porto(portoId).orElse(null);
		if (porto == null) {
			return null;
		}
		sincronizarViewport();
		return camera.mundoParaTela(porto.ancora());
	}

	/**
	 * Executa o hit-test lógico na coordenada de tela informada usando a câmera
	 * atual e as posições interpoladas renderizadas das entidades.
	 *
	 * @param telaX coordenada X em pixels do painel
	 * @param telaY coordenada Y em pixels do painel
	 * @return alvo encontrado (NAVIO/NPC &gt; PORTO &gt; ZONA) ou vazio
	 */
	public Optional<AlvoTabuleiro> alvoEm(int telaX, int telaY) {
		sincronizarViewport();
		return hitTest.testar(camera, entidadesRenderizadas(agoraNanos()), telaX, telaY);
	}

	/**
	 * Avança o estado das animações com o relógio atual (término → posição final
	 * e remoção da animação). Retorna {@code true} se ainda há alguma animação
	 * ativa. O timer Swing chama este método periodicamente; em testes com
	 * relógio injetado o chamador pode avançar o relógio e chamá-lo manualmente.
	 *
	 * @return {@code true} enquanto houver animação em andamento
	 */
	public boolean atualizarAnimacoes() {
		long agora = agoraNanos();
		boolean ativas = false;
		for (EstadoEntidade estado : navios.values()) {
			if (atualizarAnimacaoDoEstado(estado, agora)) {
				ativas = true;
			}
		}
		for (EstadoEntidade estado : npcs.values()) {
			if (atualizarAnimacaoDoEstado(estado, agora)) {
				ativas = true;
			}
		}
		return ativas;
	}

	/** Indica se existe alguma animação de deslocamento em andamento. */
	public boolean animacaoAtiva() {
		for (EstadoEntidade estado : navios.values()) {
			if (estado.animacao != null) {
				return true;
			}
		}
		for (EstadoEntidade estado : npcs.values()) {
			if (estado.animacao != null) {
				return true;
			}
		}
		return false;
	}

	// ------------------------------------------------------------------ ciclo de vida Swing

	@Override
	public void addNotify() {
		super.addNotify();
		if (timerAutomatico && animacaoAtiva()) {
			iniciarTimerSePossivel();
		}
	}

	@Override
	public void removeNotify() {
		pararTimer();
		super.removeNotify();
	}

	// ------------------------------------------------------------------ pintura

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		sincronizarViewport();
		if (getWidth() <= 0 || getHeight() <= 0 || camera.zoom() <= 0) {
			return;
		}
		Graphics2D g2 = (Graphics2D) g.create();
		try {
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
					RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			g2.setRenderingHint(RenderingHints.KEY_RENDERING, camera.zoom() >= 1.0
					? RenderingHints.VALUE_RENDER_QUALITY : RenderingHints.VALUE_RENDER_SPEED);
			long agora = agoraNanos();
			Map<String, Ponto2D> posicoes = posicoesRenderizadas(agora);
			desenharFundo(g2);
			desenharZonas(g2);
			desenharPortos(g2);
			desenharMarcadores(g2, posicoes);
			desenharEntidades(g2, posicoes, agora);
			desenharRotulos(g2, posicoes);
			desenharBotoesCamera(g2);
		} finally {
			g2.dispose();
		}
	}

	private void desenharFundo(Graphics2D g) {
		Image base = imagemCache(chaveMapaBase(),
				() -> artes.imagem(FornecedorArtes.CHAVE_MAPA_BASE));
		if (base != null) {
			int iw = base.getWidth(null);
			int ih = base.getHeight(null);
			if (iw > 0 && ih > 0 && camera.zoom() > 0) {
				Graphics2D gb = (Graphics2D) g.create();
				try {
					double zoom = camera.zoom();
					double tx = camera.viewportLargura() / 2.0 - camera.centroMundoX() * zoom;
					double ty = camera.viewportAltura() / 2.0 - camera.centroMundoY() * zoom;
					gb.transform(new AffineTransform(zoom, 0, 0, zoom, tx, ty));
					gb.drawImage(base, 0, 0, null);
				} catch (RuntimeException ignorada) {
					desenharFundoFallback(g);
				} finally {
					gb.dispose();
				}
				return;
			}
		}
		desenharFundoFallback(g);
	}

	private void desenharFundoFallback(Graphics2D g) {
		g.setColor(COR_OCEANO);
		g.fillRect(0, 0, getWidth(), getHeight());
		int indice = 0;
		for (ZonaIsometrica zona : layout.zonas()) {
			Path2D caminho = caminhoTela(zona.poligono());
			g.setColor(CORES_FALLBACK_ZONAS[indice++ % CORES_FALLBACK_ZONAS.length]);
			g.fill(caminho);
			// Sem contorno estático dos polígonos das zonas: a arte base é um mar
			// contínuo (sem quadrantes delimitados); o realce fica só no hover.
		}
	}

	private void desenharZonas(Graphics2D g) {
		// Adjacências públicas lidas do MapaCatalogo (mapa.xml).
		g.setColor(new Color(255, 255, 255, 70));
		g.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f,
				new float[] { 6f, 6f }, 0f));
		Set<String> paresDesenhados = new HashSet<>();
		for (ZonaMapa zonaMapa : mapa.zonas()) {
			ZonaIsometrica origem = layout.zona(zonaMapa.id()).orElse(null);
			if (origem == null) {
				continue;
			}
			Ponto2D telaOrigem = camera.mundoParaTela(origem.ancora());
			for (AdjacenciaMapa adjacencia : zonaMapa.adjacencias()) {
				String vizinhaId = adjacencia.zonaVizinha();
				String par = zonaMapa.id().compareTo(vizinhaId) <= 0
						? zonaMapa.id() + "|" + vizinhaId
						: vizinhaId + "|" + zonaMapa.id();
				if (!paresDesenhados.add(par)) {
					continue;
				}
				ZonaIsometrica destino = layout.zona(vizinhaId).orElse(null);
				if (destino == null) {
					continue;
				}
				Ponto2D telaDestino = camera.mundoParaTela(destino.ancora());
				g.draw(new Line2D.Double(telaOrigem.x(), telaOrigem.y(), telaDestino.x(),
						telaDestino.y()));
			}
		}

		for (ZonaIsometrica zona : layout.zonas()) {
			// O mapa-base é um mar contínuo sem quadrantes delimitados: nenhum
			// contorno estático é desenhado no estado normal. Hover/seleção
			// destacam o polígono da zona (o polígono e o hit-test permanecem).
			boolean destaque = alvoHover != null && zona.id().equals(alvoHover.zonaId())
					&& alvoHover.tipo() != TipoAlvo.ZONA;
			boolean hoverZona = alvoHover != null && alvoHover.tipo() == TipoAlvo.ZONA
					&& zona.id().equals(alvoHover.id());
			boolean zonaDestacada = zonasDestacadas.contains(zona.id());
			if (!destaque && !hoverZona && !zonaDestacada) {
				continue;
			}
			Path2D caminho = caminhoTela(zona.poligono());
			if (zonaDestacada) {
				g.setColor(new Color(255, 214, 102, 96));
				g.fill(caminho);
				g.setColor(new Color(255, 224, 130, 240));
				g.setStroke(new BasicStroke(2.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g.draw(caminho);
			} else {
				g.setColor(new Color(255, 224, 130, 70));
				g.fill(caminho);
				g.setColor(new Color(230, 236, 224, 210));
				g.setStroke(new BasicStroke(2.2f));
				g.draw(caminho);
			}
		}
	}

	private void desenharPortos(Graphics2D g) {
		double zoom = camera.zoom();
		for (PortoIsometrico porto : layout.portos()) {
			Ponto2D tela = camera.mundoParaTela(porto.ancora());
			Nacao nacao = nacaoPorto(porto.id());
			Image imagens = imagemCache(chavePorto(porto.id(), nacao),
					() -> artes.porto(porto.id(), nacao));
			// Tamanho nominal em unidades de mundo (180x135, 4:3) multiplicado pelo
			// zoom: acompanha fit/pan/zoom independente do polígono de hit/validação
			// do JSON (losango 90x45 no layout 2D).
			double larguraTela = Math.max(1.0, PORTO_LARGURA_MUNDO * zoom);
			double alturaTela = Math.max(1.0, PORTO_ALTURA_MUNDO * zoom);
			boolean desenhou = false;
			if (imagens != null) {
				int iw = imagens.getWidth(null);
				int ih = imagens.getHeight(null);
				if (iw > 0 && ih > 0) {
					double escala = Math.min(larguraTela / iw, alturaTela / ih);
					int dw = Math.max(1, (int) Math.round(iw * escala));
					int dh = Math.max(1, (int) Math.round(ih * escala));
					Ponto2D pivo = pivoPorto(porto.id(), nacao, iw, ih);
					int x = (int) Math.round(tela.x() - dw * limitarPivo(pivo.x(), iw) / iw);
					int y = (int) Math.round(tela.y() - dh * limitarPivo(pivo.y(), ih) / ih);
					g.drawImage(imagens, x, y, dw, dh, null);
					desenhou = true;
				}
			}
			if (!desenhou) {
				desenharPortoFallback(g, tela, nacao, larguraTela, alturaTela);
			}
			boolean hover = alvoHover != null && alvoHover.tipo() == TipoAlvo.PORTO
					&& porto.id().equals(alvoHover.id());
			if (hover) {
				g.setColor(new Color(255, 230, 140, 230));
				g.setStroke(new BasicStroke(2.2f));
				double raio = Math.max(16.0, Math.max(larguraTela, alturaTela) * 0.42);
				g.drawOval((int) Math.round(tela.x() - raio), (int) Math.round(tela.y() - raio),
						(int) Math.round(raio * 2.0), (int) Math.round(raio * 2.0));
			}
		}
	}

	private void desenharPortoFallback(Graphics2D g, Ponto2D tela, Nacao nacao, double largura, double altura) {
		Path2D losango = new Path2D.Double();
		double x = tela.x();
		double y = tela.y();
		// Pivô padrão (centro, base a 16/135 da altura acima da âncora): losango
		// acompanha o zoom e coincide com o retângulo nominal 180x135.
		double margemBase = altura * (PORTO_MARGEM_BASE_MUNDO / PORTO_ALTURA_MUNDO);
		double topo = y - (altura - margemBase);
		double base = y + margemBase;
		losango.moveTo(x, topo);
		losango.lineTo(x + largura / 2.0, (topo + base) / 2.0);
		losango.lineTo(x, base);
		losango.lineTo(x - largura / 2.0, (topo + base) / 2.0);
		losango.closePath();
		g.setColor(new Color(214, 190, 132, 230));
		g.fill(losango);
		g.setColor(corNacao(nacao));
		g.setStroke(new BasicStroke(Math.max(1f, (float) (1.5 + altura * 0.02))));
		g.draw(losango);
		g.fillRect((int) Math.round(x - largura * 0.08), (int) Math.round(topo + altura * 0.12),
				Math.max(2, (int) Math.round(largura * 0.16)), Math.max(2, (int) Math.round(altura * 0.32)));
	}

	/**
	 * Desenha os marcadores estáticos (mercador revelado e cenas de desfecho):
	 * cenas têm sombra; o mercador NÃO tem sombra (interior do anel transparente,
	 * deixando o mar aparecer) e recebe SOMENTE UM anel elíptico vermelho
	 * ({@code #C62828}, contorno apenas, sem preenchimento/segundo anel); cenas
	 * não têm anel nem rótulo; nenhum marcador tem texto persistente.
	 */
	private void desenharMarcadores(Graphics2D g, Map<String, Ponto2D> posicoes) {
		if (marcadores.isEmpty()) {
			return;
		}
		double zoom = camera.zoom();
		List<Marcador> ordenados = new ArrayList<>(marcadores);
		ordenados.sort(Comparator.comparingDouble((Marcador m) -> {
			Ponto2D mundo = posicoes.get(m.chave());
			return mundo == null ? Double.MAX_VALUE : camera.mundoParaTela(mundo).y();
		}).thenComparing(Marcador::chave));
		for (Marcador marcador : ordenados) {
			Ponto2D mundo = posicoes.get(marcador.chave());
			if (mundo == null) {
				continue;
			}
			Ponto2D tela = camera.mundoParaTela(mundo);
			desenharSombraMarcador(g, marcador, tela, zoom);
			if (marcador.tipo() == TipoMarcador.MERCADOR) {
				desenharAnelMercador(g, tela, zoom);
			}
		}
		for (Marcador marcador : ordenados) {
			Ponto2D mundo = posicoes.get(marcador.chave());
			if (mundo == null) {
				continue;
			}
			desenharSpriteMarcador(g, marcador, camera.mundoParaTela(mundo), zoom);
		}
	}

	private void desenharSombraMarcador(Graphics2D g, Marcador marcador, Ponto2D tela, double zoom) {
		// O interior do anel do mercador deve ser transparente (mar do mapa), sem
		// sombra/preenchimento escuro; naufrágio e caixas mantêm a sombra.
		if (marcador.tipo() == TipoMarcador.MERCADOR) {
			return;
		}
		double rx = SOMBRA_NPC_RAIO_X_MUNDO * zoom;
		double ry = SOMBRA_NPC_RAIO_Y_MUNDO * zoom;
		double cy = tela.y() - 4.0 * zoom;
		g.setColor(new Color(0, 0, 0, 70));
		g.fill(new Ellipse2D.Double(tela.x() - rx * 1.18, cy - ry * 1.25, rx * 2.36, ry * 2.5));
		g.setColor(new Color(0, 0, 0, 105));
		g.fill(new Ellipse2D.Double(tela.x() - rx * 0.90, cy - ry * 0.90, rx * 1.80, ry * 1.80));
	}

	/** Único anel do mercador: contorno elíptico vermelho #C62828, sem halo/preenchimento. */
	private void desenharAnelMercador(Graphics2D g, Ponto2D tela, double zoom) {
		double rx = MERCADOR_ANEL_RAIO_X_MUNDO * zoom;
		double ry = MERCADOR_ANEL_RAIO_Y_MUNDO * zoom;
		double cy = tela.y() - MERCADOR_ANEL_DESLOCAMENTO_Y_MUNDO * zoom;
		Ellipse2D elipse = new Ellipse2D.Double(tela.x() - rx, cy - ry, rx * 2.0, ry * 2.0);
		double fit = camera.fitZoom();
		float traco = fit > 0.0
				? Math.max(3.0f, (float) (ESPESSURA_ANEL_MERCADOR_FIT_PX * zoom / fit))
				: ESPESSURA_ANEL_MERCADOR_FIT_PX;
		g.setColor(COR_ANEL_MERCADOR);
		g.setStroke(new BasicStroke(traco, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.draw(elipse);
	}

	private void desenharSpriteMarcador(Graphics2D g, Marcador marcador, Ponto2D tela, double zoom) {
		Image sprite;
		if (marcador.tipo() == TipoMarcador.MERCADOR) {
			sprite = imagemCache(chaveMercador(marcador.nacao()),
					() -> artes == null ? Optional.empty() : artes.mercador(marcador.nacao()));
		} else if (marcador.tipo() == TipoMarcador.NAUFRAGIO) {
			sprite = imagemCache(chaveNaufragio(),
					() -> artes == null ? Optional.empty() : artes.naufragio());
		} else {
			sprite = imagemCache(chaveCaixasCarga(),
					() -> artes == null ? Optional.empty() : artes.caixasCarga());
		}
		double tamanhoMundo = marcador.tipo() == TipoMarcador.MERCADOR ? MERCADOR_TAMANHO_MUNDO
				: MARCADOR_TAMANHO_MUNDO;
		int ladoBase = Math.max(1, (int) Math.round(tamanhoMundo * zoom));
		boolean desenhou = false;
		if (sprite != null) {
			int iw = sprite.getWidth(null);
			int ih = sprite.getHeight(null);
			if (iw > 0 && ih > 0) {
				int dw = Math.max(1, (int) Math.round(ladoBase * iw / (double) Math.max(iw, ih)));
				int dh = Math.max(1, (int) Math.round(ladoBase * ih / (double) Math.max(iw, ih)));
				Ponto2D pivo = pivoPadrao(iw, ih);
				int x = (int) Math.round(tela.x() - dw * limitarPivo(pivo.x(), iw) / iw);
				int y = (int) Math.round(tela.y() - dh * limitarPivo(pivo.y(), ih) / ih);
				g.drawImage(sprite, x, y, dw, dh, null);
				desenhou = true;
			}
		}
		if (!desenhou) {
			desenharMarcadorFallback(g, marcador, tela, ladoBase);
		}
	}

	/** Cores do fallback do mercador sem coincidir com o vermelho do anel (#C62828). */
	private static Color corMercadorFallback(Nacao nacao) {
		if (nacao == Nacao.ESPANHA) {
			return new Color(176, 120, 40);
		}
		return corNacao(nacao);
	}

	private void desenharMarcadorFallback(Graphics2D g, Marcador marcador, Ponto2D tela, int lado) {
		Graphics2D gb = (Graphics2D) g.create();
		try {
			double x = tela.x();
			double y = tela.y();
			double meia = lado * 0.32;
			gb.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			if (marcador.tipo() == TipoMarcador.MERCADOR) {
				Color cor = corMercadorFallback(marcador.nacao());
				Path2D casco = new Path2D.Double();
				casco.moveTo(x, y - lado * 0.10);
				casco.lineTo(x + meia, y - lado * 0.32);
				casco.lineTo(x + meia * 0.55, y);
				casco.lineTo(x - meia * 0.55, y);
				casco.lineTo(x - meia, y - lado * 0.32);
				casco.closePath();
				gb.setColor(new Color(112, 72, 40));
				gb.fill(casco);
				gb.setColor(cor);
				gb.setStroke(new BasicStroke(Math.max(1.0f, (float) (lado * 0.03))));
				gb.draw(casco);
				Path2D vela = new Path2D.Double();
				vela.moveTo(x, y - lado * 0.95);
				vela.lineTo(x + meia * 0.62, y - lado * 0.45);
				vela.lineTo(x, y - lado * 0.35);
				vela.closePath();
				gb.setColor(new Color(232, 214, 170));
				gb.fill(vela);
				gb.setColor(cor);
				gb.fillRect((int) Math.round(x - meia * 0.12), (int) Math.round(y - lado * 0.98),
						Math.max(2, (int) Math.round(lado * 0.20)),
						Math.max(2, (int) Math.round(lado * 0.12)));
			} else if (marcador.tipo() == TipoMarcador.NAUFRAGIO) {
				Path2D casco = new Path2D.Double();
				casco.moveTo(x - lado * 0.36, y - lado * 0.12);
				casco.lineTo(x - lado * 0.12, y - lado * 0.30);
				casco.lineTo(x + lado * 0.10, y - lado * 0.24);
				casco.lineTo(x + lado * 0.38, y - lado * 0.15);
				casco.lineTo(x + lado * 0.22, y);
				casco.lineTo(x - lado * 0.28, y);
				casco.closePath();
				gb.setColor(new Color(88, 60, 40));
				gb.fill(casco);
				gb.setStroke(new BasicStroke(Math.max(1.5f, (float) (lado * 0.045))));
				gb.drawLine((int) Math.round(x - lado * 0.05), (int) Math.round(y - lado * 0.24),
						(int) Math.round(x + lado * 0.16), (int) Math.round(y - lado * 0.68));
				gb.setColor(new Color(210, 196, 170));
				gb.setStroke(new BasicStroke(Math.max(1f, (float) (lado * 0.025))));
				gb.drawArc((int) Math.round(x - lado * 0.5), (int) Math.round(y - lado * 0.02),
						(int) Math.round(lado), (int) Math.round(lado * 0.22), 200, 140);
			} else {
				int caixa = Math.max(6, (int) Math.round(lado * 0.30));
				gb.setStroke(new BasicStroke(Math.max(1f, (float) (lado * 0.025))));
				int[][] posicoes = { { -caixa, -caixa }, { 0, -caixa }, { -caixa / 2, -2 * caixa } };
				for (int[] pos : posicoes) {
					int rx = (int) Math.round(x + pos[0]);
					int ry = (int) Math.round(y + pos[1]);
					gb.setColor(new Color(176, 137, 84));
					gb.fillRect(rx, ry, caixa, caixa);
					gb.setColor(new Color(96, 66, 36));
					gb.drawRect(rx, ry, caixa, caixa);
					gb.drawLine(rx, ry, rx + caixa, ry + caixa);
					gb.drawLine(rx + caixa, ry, rx, ry + caixa);
				}
			}
		} finally {
			gb.dispose();
		}
	}

	/**
	 * Desenha as entidades em três fases para garantir profundidade e
	 * legibilidade: (1) sombras e anéis coloridos sob os sprites; (2) sprites
	 * ordenados pela base Y (profundidade); (3) realce de hover. Os rótulos são
	 * desenhados depois por {@link #desenharRotulos(Graphics2D, Map)}.
	 */
	private void desenharEntidades(Graphics2D g, Map<String, Ponto2D> posicoes, long agora) {
		double zoom = camera.zoom();
		List<DesenhoEntidade> desenhos = new ArrayList<>();
		for (EstadoEntidade estado : npcs.values()) {
			Ponto2D mundo = posicoes.get(chaveEntidade(TipoAlvo.NPC, estado.id));
			if (mundo != null) {
				desenhos.add(new DesenhoEntidade(estado, camera.mundoParaTela(mundo)));
			}
		}
		for (EstadoEntidade estado : navios.values()) {
			Ponto2D mundo = posicoes.get(chaveEntidade(TipoAlvo.NAVIO, estado.id));
			if (mundo != null) {
				desenhos.add(new DesenhoEntidade(estado, camera.mundoParaTela(mundo)));
			}
		}
		desenhos.sort(Comparator.<DesenhoEntidade>comparingDouble(d -> d.tela().y())
				.thenComparing(d -> d.estado().id));
		// 1) anéis/sombras sob os sprites.
		for (DesenhoEntidade desenho : desenhos) {
			desenharSombraEmbarcacao(g, desenho.estado(), desenho.tela(), zoom);
			desenharAnelEmbarcacao(g, desenho.estado(), desenho.tela(), zoom);
		}
		// 2) sprites ordenados pela base Y (profundidade).
		for (DesenhoEntidade desenho : desenhos) {
			desenharSpriteEmbarcacao(g, desenho.estado(), desenho.tela(), zoom, agora);
		}
		// 3) realce de hover acima do sprite, sem substituir o anel permanente.
		for (DesenhoEntidade desenho : desenhos) {
			EstadoEntidade estado = desenho.estado();
			if (alvoHover == null || alvoHover.tipo() != estado.tipo || !estado.id.equals(alvoHover.id())) {
				continue;
			}
			Ponto2D tela = desenho.tela();
			int lado = ladoBaseSprite(estado, zoom);
			double centroCorpoX = tela.x();
			double centroCorpoY = tela.y() - lado * 0.45;
			g.setColor(new Color(255, 230, 140, 240));
			g.setStroke(new BasicStroke(2.5f));
			double raio = Math.max(16.0, lado * 0.52);
			g.drawOval((int) Math.round(centroCorpoX - raio), (int) Math.round(centroCorpoY - raio),
					(int) Math.round(raio * 2.0), (int) Math.round(raio * 2.0));
		}
	}

	private static int ladoBaseSprite(EstadoEntidade estado, double zoom) {
		double ladoMundo = estado.tipo == TipoAlvo.NAVIO ? NAVIO_TAMANHO_MUNDO : NPC_TAMANHO_MUNDO;
		return Math.max(1, (int) Math.round(ladoMundo * estado.escala() * zoom));
	}

	/** Sombra/halo escuro suave em elipse translúcida sob o barco, proporcional ao zoom. */
	private void desenharSombraEmbarcacao(Graphics2D g, EstadoEntidade estado, Ponto2D tela, double zoom) {
		boolean navio = estado.tipo == TipoAlvo.NAVIO;
		double escala = estado.escala();
		double rx = (navio ? SOMBRA_NAVIO_RAIO_X_MUNDO : SOMBRA_NPC_RAIO_X_MUNDO) * escala * zoom;
		double ry = (navio ? SOMBRA_NAVIO_RAIO_Y_MUNDO : SOMBRA_NPC_RAIO_Y_MUNDO) * escala * zoom;
		double cy = tela.y() - 4.0 * escala * zoom;
		g.setColor(new Color(0, 0, 0, 70));
		g.fill(new Ellipse2D.Double(tela.x() - rx * 1.18, cy - ry * 1.25, rx * 2.36, ry * 2.5));
		g.setColor(new Color(0, 0, 0, 105));
		g.fill(new Ellipse2D.Double(tela.x() - rx * 0.90, cy - ry * 0.90, rx * 1.80, ry * 1.80));
	}

	/** Anel elíptico colorido em volta de todo barco, proporcional ao zoom e sob o sprite. */
	private void desenharAnelEmbarcacao(Graphics2D g, EstadoEntidade estado, Ponto2D tela, double zoom) {
		boolean navio = estado.tipo == TipoAlvo.NAVIO;
		Color cor = navio ? corAnelNavio(estado.id, ordemJogadores) : corAnelNpc(estado.pirata);
		Color contraste = corContrasteAnel(cor);
		double escala = estado.escala();
		double rx = (navio ? ANEL_NAVIO_RAIO_X_MUNDO : ANEL_NPC_RAIO_X_MUNDO) * escala * zoom;
		double ry = (navio ? ANEL_NAVIO_RAIO_Y_MUNDO : ANEL_NPC_RAIO_Y_MUNDO) * escala * zoom;
		double cy = tela.y() - ANEL_DESLOCAMENTO_Y_MUNDO * escala * zoom;
		Ellipse2D elipse = new Ellipse2D.Double(tela.x() - rx, cy - ry, rx * 2.0, ry * 2.0);
		double espessura = espessuraAnelPx(zoom);
		g.setColor(contraste);
		g.setStroke(new BasicStroke((float) espessura));
		g.draw(elipse);
		g.setColor(cor);
		g.setStroke(new BasicStroke((float) (espessura - 2.6)));
		g.draw(elipse);
	}

	private void desenharSpriteEmbarcacao(Graphics2D g, EstadoEntidade estado, Ponto2D tela, double zoom,
			long agora) {
		boolean navio = estado.tipo == TipoAlvo.NAVIO;
		int dwBase = ladoBaseSprite(estado, zoom);
		int direcao = estado.direcaoExibida(agora);
		Image sprite = navio
				? imagemCache(chaveEmbarcacaoJogador(estado.tipoNavio, direcao),
						() -> artes.embarcacaoJogador(estado.tipoNavio, direcao))
				: imagemCache(chaveEmbarcacaoNpc(estado.tipoNavio, direcao, estado.nacao, estado.pirata),
						() -> artes.embarcacaoNpc(estado.tipoNavio, direcao, estado.nacao,
								estado.pirata));
		boolean desenhou = false;
		if (sprite != null) {
			int iw = sprite.getWidth(null);
			int ih = sprite.getHeight(null);
			if (iw > 0 && ih > 0) {
				int dw = Math.max(1, (int) Math.round(dwBase * iw / (double) Math.max(iw, ih)));
				int dh = Math.max(1, (int) Math.round(dwBase * ih / (double) Math.max(iw, ih)));
				Ponto2D pivo = navio ? pivoEmbarcacaoJogador(estado, direcao, iw, ih)
						: pivoEmbarcacaoNpc(estado, direcao, iw, ih);
				int x = (int) Math.round(tela.x() - dw * limitarPivo(pivo.x(), iw) / iw);
				int y = (int) Math.round(tela.y() - dh * limitarPivo(pivo.y(), ih) / ih);
				g.drawImage(sprite, x, y, dw, dh, null);
				desenhou = true;
			}
		}
		if (!desenhou) {
			desenharEmbarcacaoFallback(g, estado, tela, dwBase, dwBase, direcao);
		}
	}

	/** Rótulos (zonas, portos com nome próprio e entidades) desenhados por cima de tudo. */
	private void desenharRotulos(Graphics2D g, Map<String, Ponto2D> posicoes) {
		double zoom = camera.zoom();
		g.setFont(FONTE_ZONA);
		for (ZonaIsometrica zona : layout.zonas()) {
			Ponto2D tela = camera.mundoParaTela(zona.ancora());
			desenharRotulo(g, nomeZona(zona.id()), tela.x(), tela.y() - 4.0,
					new Color(235, 244, 250, 190));
		}
		g.setFont(FONTE_ROTULO);
		for (PortoIsometrico porto : layout.portos()) {
			String rotuloPorto = nomePorto(porto.id());
			if (!rotuloPortoDeveSerDesenhado(rotuloPorto, nomeZona(porto.zonaId()))) {
				continue;
			}
			Ponto2D tela = camera.mundoParaTela(porto.ancora());
			double alturaTela = Math.max(1.0, PORTO_ALTURA_MUNDO * zoom);
			desenharRotulo(g, rotuloPorto, tela.x(), tela.y() + alturaTela * 0.22 + 6.0, Color.WHITE);
		}
		List<EstadoEntidade> ordenadas = new ArrayList<>();
		ordenadas.addAll(npcs.values());
		ordenadas.addAll(navios.values());
		ordenadas.sort(Comparator.comparingDouble((EstadoEntidade e) -> {
			Ponto2D mundo = posicoes.get(chaveEntidade(e.tipo, e.id));
			return mundo == null ? Double.MAX_VALUE : camera.mundoParaTela(mundo).y();
		}).thenComparing(e -> e.id));
		g.setFont(FONTE_ROTULO);
		for (EstadoEntidade estado : ordenadas) {
			Ponto2D mundo = posicoes.get(chaveEntidade(estado.tipo, estado.id));
			if (mundo == null) {
				continue;
			}
			Ponto2D tela = camera.mundoParaTela(mundo);
			int lado = ladoBaseSprite(estado, zoom);
			desenharRotulo(g, estado.nome, tela.x(), tela.y() - lado * 0.92 - 4.0, Color.WHITE);
		}
	}

	private void desenharEmbarcacaoFallback(Graphics2D g, EstadoEntidade estado, Ponto2D tela, int largura,
			int altura, int direcao) {
		Graphics2D gb = (Graphics2D) g.create();
		try {
			Color cor = estado.tipo == TipoAlvo.NAVIO ? new Color(230, 200, 120)
					: estado.pirata ? new Color(40, 30, 30) : corNacao(estado.nacao);
			gb.translate(tela.x(), tela.y());
			gb.rotate(direcao * Math.PI / 4.0);
			// Base na âncora: casco apontando para cima (Norte na direção 0).
			double meia = largura * 0.28;
			Path2D casco = new Path2D.Double();
			casco.moveTo(0, -altura * 0.78);
			casco.lineTo(meia, -altura * 0.12);
			casco.lineTo(0, 0);
			casco.lineTo(-meia, -altura * 0.12);
			casco.closePath();
			gb.setColor(new Color(105, 66, 35));
			gb.fill(casco);
			gb.setColor(cor);
			gb.setStroke(new BasicStroke(1.5f));
			gb.draw(casco);
			Path2D vela = new Path2D.Double();
			vela.moveTo(0, -altura * 0.68);
			vela.lineTo(meia * 0.65, -altura * 0.28);
			vela.lineTo(0, -altura * 0.16);
			vela.closePath();
			gb.setColor(cor);
			gb.fill(vela);
		} finally {
			gb.dispose();
		}
	}

	private Path2D caminhoTela(PoligonoIsometrico poligono) {
		Path2D caminho = new Path2D.Double();
		List<Ponto2D> vertices = poligono.vertices();
		for (int i = 0; i < vertices.size(); i++) {
			Ponto2D tela = camera.mundoParaTela(vertices.get(i));
			if (i == 0) {
				caminho.moveTo(tela.x(), tela.y());
			} else {
				caminho.lineTo(tela.x(), tela.y());
			}
		}
		caminho.closePath();
		return caminho;
	}

	private void desenharRotulo(Graphics2D g, String texto, double x, double y, Color cor) {
		if (texto == null || texto.isBlank()) {
			return;
		}
		int largura = g.getFontMetrics().stringWidth(texto);
		float tx = (float) (x - largura / 2.0);
		float ty = (float) y;
		g.setColor(new Color(0, 0, 0, 150));
		g.drawString(texto, tx + 1f, ty + 1f);
		g.setColor(cor);
		g.drawString(texto, tx, ty);
	}

	// ------------------------------------------------------------------ mouse/teclado

	private void instalarMouse() {
		addMouseWheelListener(evento -> {
			if (menuAberto) {
				return;
			}
			sincronizarViewport();
			double rotacao = evento.getPreciseWheelRotation();
			if (!Double.isFinite(rotacao) || rotacao == 0.0) {
				return;
			}
			double fator = Math.pow(FATOR_ZOOM_RODA, -rotacao);
			camera.zoomEm(evento.getX(), evento.getY(), fator);
			repaint();
		});
		MouseAdapter mouse = new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent evento) {
				if (menuAberto || !SwingUtilities.isLeftMouseButton(evento)) {
					return;
				}
				sincronizarViewport();
				pressionado = true;
				arrastando = false;
				pressX = evento.getX();
				pressY = evento.getY();
				ultimoPanX = pressX;
				ultimoPanY = pressY;
				requestFocusInWindow();
			}

			@Override
			public void mouseDragged(MouseEvent evento) {
				if (!pressionado || menuAberto) {
					return;
				}
				if (!arrastando && HitTestIsometrico.excedeLimiarArraste(pressX, pressY,
						evento.getX(), evento.getY())) {
					arrastando = true;
				}
				if (arrastando) {
					int dx = evento.getX() - ultimoPanX;
					int dy = evento.getY() - ultimoPanY;
					ultimoPanX = evento.getX();
					ultimoPanY = evento.getY();
					camera.pan(dx, dy);
					alvoHover = null;
					repaint();
				}
			}

			@Override
			public void mouseReleased(MouseEvent evento) {
				if (!pressionado) {
					return;
				}
				boolean eraArrasto = arrastando;
				pressionado = false;
				arrastando = false;
				if (menuAberto || eraArrasto || !SwingUtilities.isLeftMouseButton(evento)) {
					return;
				}
				if (HitTestIsometrico.excedeLimiarArraste(pressX, pressY, evento.getX(),
						evento.getY())) {
					return;
				}
				dispararClique(evento.getX(), evento.getY());
			}

			@Override
			public void mouseMoved(MouseEvent evento) {
				if (menuAberto) {
					return;
				}
				AlvoTabuleiro novo = alvoEm(evento.getX(), evento.getY()).orElse(null);
				if (!Objects.equals(novo, alvoHover)) {
					alvoHover = novo;
					repaint();
				}
			}

			@Override
			public void mouseExited(MouseEvent evento) {
				if (alvoHover != null) {
					alvoHover = null;
					repaint();
				}
			}
		};
		addMouseListener(mouse);
		addMouseMotionListener(mouse);
	}

	private void instalarTeclado() {
		InputMap input = getInputMap(WHEN_FOCUSED);
		ActionMap acoes = getActionMap();
		vincular(input, acoes, "isoZoomIn1", KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, 0),
				this::zoomIn);
		vincular(input, acoes, "isoZoomIn2",
				KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, InputEvent.SHIFT_DOWN_MASK), this::zoomIn);
		vincular(input, acoes, "isoZoomIn3", KeyStroke.getKeyStroke(KeyEvent.VK_ADD, 0),
				this::zoomIn);
		vincular(input, acoes, "isoZoomOut1", KeyStroke.getKeyStroke(KeyEvent.VK_MINUS, 0),
				this::zoomOut);
		vincular(input, acoes, "isoZoomOut2", KeyStroke.getKeyStroke(KeyEvent.VK_SUBTRACT, 0),
				this::zoomOut);
		vincular(input, acoes, "isoReset1", KeyStroke.getKeyStroke(KeyEvent.VK_0, 0),
				this::resetCamera);
		vincular(input, acoes, "isoReset2", KeyStroke.getKeyStroke(KeyEvent.VK_HOME, 0),
				this::resetCamera);
		vincular(input, acoes, "isoPanLeft", KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0),
				() -> panTeclado(PASSO_PAN_TECLA, 0));
		vincular(input, acoes, "isoPanRight", KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0),
				() -> panTeclado(-PASSO_PAN_TECLA, 0));
		vincular(input, acoes, "isoPanUp", KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0),
				() -> panTeclado(0, PASSO_PAN_TECLA));
		vincular(input, acoes, "isoPanDown", KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0),
				() -> panTeclado(0, -PASSO_PAN_TECLA));
	}

	private void vincular(InputMap input, ActionMap acoes, String nome, KeyStroke tecla, Runnable acao) {
		input.put(tecla, nome);
		acoes.put(nome, new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent evento) {
				if (menuAberto) {
					return;
				}
				acao.run();
			}
		});
	}

	private void panTeclado(int dx, int dy) {
		if (menuAberto) {
			return;
		}
		sincronizarViewport();
		camera.pan(dx, dy);
		repaint();
	}

	/**
	 * Área em pixels de tela do botão de câmera informado (canto inferior
	 * direito, empilhados de cima para baixo: {@code +}, {@code -}, {@code fit/reset}).
	 * A área é fixa em relação ao viewport e não depende do zoom nem de artes.
	 *
	 * @param botao botão de câmera (não nulo)
	 * @return retângulo em coordenadas de tela do painel
	 */
	public Rectangle areaBotaoCamera(BotaoCamera botao) {
		Objects.requireNonNull(botao, "botão de câmera é obrigatório");
		int tamanho = BOTAO_CAMERA_TAMANHO;
		int totalAltura = 3 * tamanho + 2 * BOTAO_CAMERA_ESPACO;
		int x = Math.max(0, getWidth() - BOTAO_CAMERA_MARGEM - tamanho);
		int yBase = Math.max(0, getHeight() - BOTAO_CAMERA_MARGEM - totalAltura);
		int indice = switch (botao) {
			case ZOOM_IN -> 0;
			case ZOOM_OUT -> 1;
			case RESET -> 2;
		};
		int y = yBase + indice * (tamanho + BOTAO_CAMERA_ESPACO);
		return new Rectangle(x, y, tamanho, tamanho);
	}

	/**
	 * Indica qual botão de câmera está sob a coordenada de tela, se algum. Usado
	 * antes do hit-test do mundo; quando {@code menuAberto} está ativo os
	 * cliques são ignorados pelo painel antes de consultar os botões.
	 *
	 * @param telaX coordenada X em pixels do painel
	 * @param telaY coordenada Y em pixels do painel
	 * @return botão sob o ponto, ou vazio
	 */
	public Optional<BotaoCamera> botaoEm(int telaX, int telaY) {
		for (BotaoCamera botao : BotaoCamera.values()) {
			if (areaBotaoCamera(botao).contains(telaX, telaY)) {
				return Optional.of(botao);
			}
		}
		return Optional.empty();
	}

	private void acionarBotaoCamera(BotaoCamera botao) {
		switch (botao) {
			case ZOOM_IN -> zoomIn();
			case ZOOM_OUT -> zoomOut();
			case RESET -> resetCamera();
		}
	}

	private void desenharBotoesCamera(Graphics2D g) {
		for (BotaoCamera botao : BotaoCamera.values()) {
			Rectangle area = areaBotaoCamera(botao);
			RoundRectangle2D fundo = new RoundRectangle2D.Double(area.x, area.y, area.width, area.height, 10, 10);
			g.setColor(new Color(12, 28, 40, 215));
			g.fill(fundo);
			g.setColor(new Color(230, 240, 250, 225));
			g.setStroke(new BasicStroke(1.5f));
			g.draw(fundo);
			g.setColor(Color.WHITE);
			g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			double cx = area.getCenterX();
			double cy = area.getCenterY();
			switch (botao) {
				case ZOOM_IN -> {
					g.draw(new Line2D.Double(cx - 7, cy, cx + 7, cy));
					g.draw(new Line2D.Double(cx, cy - 7, cx, cy + 7));
				}
				case ZOOM_OUT -> g.draw(new Line2D.Double(cx - 7, cy, cx + 7, cy));
				case RESET -> {
					// Ícone de enquadrar (cantos): fit/reset.
					double h = 6.5;
					double braco = 5.0;
					g.draw(new Line2D.Double(cx - h, cy - h + braco, cx - h, cy - h));
					g.draw(new Line2D.Double(cx - h, cy - h, cx - h + braco, cy - h));
					g.draw(new Line2D.Double(cx + h - braco, cy - h, cx + h, cy - h));
					g.draw(new Line2D.Double(cx + h, cy - h, cx + h, cy - h + braco));
					g.draw(new Line2D.Double(cx - h, cy + h - braco, cx - h, cy + h));
					g.draw(new Line2D.Double(cx - h, cy + h, cx - h + braco, cy + h));
					g.draw(new Line2D.Double(cx + h - braco, cy + h, cx + h, cy + h));
					g.draw(new Line2D.Double(cx + h, cy + h, cx + h, cy + h - braco));
				}
			}
		}
	}

	private void dispararClique(int telaX, int telaY) {
		if (menuAberto) {
			return;
		}
		BotaoCamera botao = botaoEm(telaX, telaY).orElse(null);
		if (botao != null) {
			acionarBotaoCamera(botao);
			return;
		}
		OuvinteTabuleiroIsometrico destinatario = this.ouvinte;
		if (destinatario == null) {
			return;
		}
		Optional<AlvoTabuleiro> alvo = alvoEm(telaX, telaY);
		if (alvo.isEmpty()) {
			destinatario.aoClicarFora(telaX, telaY);
			return;
		}
		AlvoTabuleiro encontrado = alvo.get();
		switch (encontrado.tipo()) {
			case NAVIO -> destinatario.aoClicarNavio(encontrado.id(), telaX, telaY);
			case NPC -> destinatario.aoClicarNpc(encontrado.id(), telaX, telaY);
			case PORTO -> destinatario.aoClicarPorto(encontrado.id(), telaX, telaY);
			case ZONA -> destinatario.aoClicarZona(encontrado.id(), telaX, telaY);
		}
	}

	@Override
	public String getToolTipText(MouseEvent evento) {
		if (evento == null || menuAberto) {
			return null;
		}
		return alvoEm(evento.getX(), evento.getY()).map(this::descreverAlvo).orElse(null);
	}

	private String descreverAlvo(AlvoTabuleiro alvo) {
		return switch (alvo.tipo()) {
			case NAVIO -> {
				EstadoEntidade estado = navios.get(alvo.id());
				String nome = estado != null ? estado.nome : alvo.id();
				String tipo = estado != null && estado.tipoNavio != TipoNavio.DESCONHECIDO
						? " (" + estado.tipoNavio.rotulo() + ")" : "";
				yield "Navio de " + nome + tipo;
			}
			case NPC -> {
				EstadoEntidade estado = npcs.get(alvo.id());
				yield "NPC " + (estado != null ? estado.nome : alvo.id())
						+ (estado != null && estado.pirata ? " (pirata)" : "");
			}
			case PORTO -> "Porto: " + nomePorto(alvo.id()) + " (" + alvo.zonaId() + ")";
			case ZONA -> "Zona: " + nomeZona(alvo.id());
		};
	}

	// ------------------------------------------------------------------ visão/dados

	private void aplicarVisao(ObjetoApresentacao visaoPublica, String jogadorId,
			Map<String, String> nomesJogadores, Set<String> atividadesPortoUtilizadas,
			ObjetoApresentacao visaoPrivada) {
		long agora = agoraNanos();
		ObjetoApresentacao publica = visaoPublica == null ? ObjetoApresentacao.empty() : visaoPublica;
		this.jogadorId = jogadorId == null ? "" : jogadorId;
		this.nomesJogadores.clear();
		if (nomesJogadores != null) {
			this.nomesJogadores.putAll(nomesJogadores);
		}
		this.atividadesPortoUtilizadas = atividadesPortoUtilizadas == null ? Set.of()
				: Set.copyOf(atividadesPortoUtilizadas);
		this.visaoPrivada = visaoPrivada == null ? ObjetoApresentacao.empty() : visaoPrivada;
		this.ordemJogadores.clear();
		publica.getArray("jogadores").map(ListaApresentacao::textos).ifPresent(this.ordemJogadores::addAll);
		if (this.ordemJogadores.isEmpty()) {
			this.ordemJogadores.addAll(this.nomesJogadores.keySet());
		}

		// Posições atuais (interpoladas + separadas) servem de origem para novas animações.
		Map<String, Ponto2D> renderAtual = posicoesRenderizadas(agora);
		List<DadosEntidade> dadosNavios = lerNavios(publica);
		List<DadosEntidade> dadosNpcs = lerNpcs(publica);
		List<Marcador> dadosMarcadores = lerMarcadores(publica);
		Map<String, DadosPosicao> desejadas = new LinkedHashMap<>();
		for (DadosEntidade dado : dadosNavios) {
			desejadas.put(chaveEntidade(dado.tipo(), dado.id()), new DadosPosicao(dado.tipo(),
					dado.alvoMundo(), dado.portoAtracado(), escalaEntidade(dado.tipo(), dado.portoAtracado())));
		}
		for (DadosEntidade dado : dadosNpcs) {
			desejadas.put(chaveEntidade(dado.tipo(), dado.id()),
					new DadosPosicao(dado.tipo(), dado.alvoMundo(), null, 1.0));
		}
		marcadores.clear();
		marcadores.addAll(dadosMarcadores);
		Map<String, Ponto2D> repouso = resolverSeparacao(desejadas);
		Map<String, EstadoEntidade> novosNavios = construirEstados(dadosNavios, navios, agora, renderAtual,
				repouso);
		Map<String, EstadoEntidade> novosNpcs = construirEstados(dadosNpcs, npcs, agora, renderAtual,
				repouso);
		navios.clear();
		navios.putAll(novosNavios);
		npcs.clear();
		npcs.putAll(novosNpcs);
		alvoHover = null;
		if (animacaoAtiva()) {
			iniciarTimerSePossivel();
		} else {
			pararTimer();
		}
		repaint();
	}

	private List<DadosEntidade> lerNavios(ObjetoApresentacao publica) {
		Map<String, DadosNavioBruto> brutos = new LinkedHashMap<>();
		publica.getArray("navios").ifPresent(lista -> {
			for (ValorApresentacao valor : lista.values()) {
				if (!(valor instanceof ObjetoApresentacao item)) {
					continue;
				}
				String id = item.getString("jogador").orElse("").trim();
				if (id.isEmpty()) {
					continue;
				}
				ObjetoApresentacao posicao = item.getObject("posicao").orElse(ObjetoApresentacao.empty());
				String zona = posicao.getString("zona").orElse("").trim();
				String porto = posicao.getString("porto").orElse("").trim();
				String tipoTexto = item.getObject("navio").flatMap(nav -> nav.getString("tipo"))
						.orElse("").trim();
				brutos.put(id, new DadosNavioBruto(id, zona, porto, tipoTexto));
			}
		});
		publica.getObject("posicoes").ifPresent(posicoes -> {
			for (String id : new ArrayList<>(posicoes.keys())) {
				if (id == null || id.isBlank() || brutos.containsKey(id)) {
					continue;
				}
				ObjetoApresentacao posicao = posicoes.getObject(id).orElse(null);
				if (posicao == null) {
					continue;
				}
				brutos.put(id, new DadosNavioBruto(id, posicao.getString("zona").orElse("").trim(),
						posicao.getString("porto").orElse("").trim(), ""));
			}
		});

		List<DadosEntidade> resultado = new ArrayList<>();
		Map<String, List<DadosNavioBruto>> noMarPorZona = new LinkedHashMap<>();
		Map<String, List<DadosNavioBruto>> docadosPorPorto = new LinkedHashMap<>();
		for (DadosNavioBruto bruto : brutos.values()) {
			PortoIsometrico porto = bruto.porto().isEmpty() ? null
					: layout.porto(bruto.porto()).orElse(null);
			if (porto != null) {
				docadosPorPorto.computeIfAbsent(porto.id(), ignorada -> new ArrayList<>()).add(bruto);
			} else if (!bruto.zona().isEmpty() && layout.zona(bruto.zona()).isPresent()) {
				noMarPorZona.computeIfAbsent(bruto.zona(), ignorada -> new ArrayList<>()).add(bruto);
			}
		}
		// Navios atracados: docas determinísticas em volta da arte do porto, com o
		// anel do navio (40% menor) encostado nela e posições separadas por id; o
		// resolvedor garante a não sobreposição entre entidades.
		for (Map.Entry<String, List<DadosNavioBruto>> entrada : docadosPorPorto.entrySet()) {
			PortoIsometrico porto = layout.porto(entrada.getKey()).orElseThrow();
			ZonaIsometrica zona = layout.zona(porto.zonaId()).orElse(null);
			List<DadosNavioBruto> grupo = new ArrayList<>(entrada.getValue());
			grupo.sort(Comparator.comparing(DadosNavioBruto::id));
			List<Ponto2D> candidatos = candidatosDoca(porto, zona, grupo.size());
			for (int i = 0; i < grupo.size(); i++) {
				DadosNavioBruto bruto = grupo.get(i);
				Ponto2D alvo = candidatos.get(i % candidatos.size());
				String zonaId = bruto.zona().isEmpty() ? porto.zonaId() : bruto.zona();
				resultado.add(new DadosEntidade(bruto.id(), TipoAlvo.NAVIO, zonaId, nomeJogador(bruto.id()),
						parseTipoNavio(bruto.tipo()), Nacao.DESCONHECIDA, false, alvo, porto.id()));
			}
		}
		for (Map.Entry<String, List<DadosNavioBruto>> entrada : noMarPorZona.entrySet()) {
			List<DadosNavioBruto> grupo = new ArrayList<>(entrada.getValue());
			grupo.sort(Comparator.comparing(DadosNavioBruto::id));
			List<Ponto2D> slots = layout.ancorasNavio(entrada.getKey());
			ZonaIsometrica zona = layout.zona(entrada.getKey()).orElseThrow();
			List<Ponto2D> candidatos = candidatosZona(zona, TipoAlvo.NAVIO, slots);
			for (int i = 0; i < grupo.size(); i++) {
				DadosNavioBruto bruto = grupo.get(i);
				Ponto2D alvo = candidatos.get(i % candidatos.size());
				resultado.add(new DadosEntidade(bruto.id(), TipoAlvo.NAVIO, entrada.getKey(),
						nomeJogador(bruto.id()), parseTipoNavio(bruto.tipo()), Nacao.DESCONHECIDA, false,
						alvo, null));
			}
		}
		return resultado;
	}

	/**
	 * Candidatos determinísticos de posicionamento em uma zona para navios/NPCs:
	 * usa primeiro os slots do layout na ordem do JSON (4 de navio / 6 de NPC,
	 * válidos dentro do mundo e do polígono da zona); depois acrescenta um
	 * fallback determinístico em grade espaçada pelo tamanho do sprite + folga
	 * (retângulo completo na zona primeiro, depois âncora na zona) para grupos
	 * que excedem os slots fixos. O resolvedor de separação garante a não
	 * sobreposição global em ambos os casos.
	 */
	private List<Ponto2D> candidatosZona(ZonaIsometrica zona, TipoAlvo tipo, List<Ponto2D> slots) {
		double lado = tipo == TipoAlvo.NAVIO ? NAVIO_TAMANHO_MUNDO : NPC_TAMANHO_MUNDO;
		double passo = lado + SEPARACAO_GAP;
		List<Ponto2D> ordenados = new ArrayList<>();
		// 1) slots do JSON primeiro, na ordem recebida (distintos).
		for (Ponto2D slot : slots) {
			if (slot == null) {
				continue;
			}
			RetanguloRenderizado rc = retanguloEntidade(tipo, slot);
			if (!retanguloNoMundo(rc) || !zona.poligono().contem(slot)) {
				continue;
			}
			adicionarCandidatoUnico(ordenados, slot, 1.0);
		}
		// 2) fallback em grade para grupos acima dos slots.
		double minX = Double.POSITIVE_INFINITY;
		double maxX = Double.NEGATIVE_INFINITY;
		double minY = Double.POSITIVE_INFINITY;
		double maxY = Double.NEGATIVE_INFINITY;
		for (Ponto2D vertice : zona.poligono().vertices()) {
			minX = Math.min(minX, vertice.x());
			maxX = Math.max(maxX, vertice.x());
			minY = Math.min(minY, vertice.y());
			maxY = Math.max(maxY, vertice.y());
		}
		List<Ponto2D> completaNaZona = new ArrayList<>();
		List<Ponto2D> ancoraNaZona = new ArrayList<>();
		int linha = 0;
		for (double y = minY + passo * 0.5; y <= maxY; y += passo) {
			double deslocamento = (linha++ % 2 == 0) ? 0.0 : passo * 0.5;
			for (double x = minX + deslocamento; x <= maxX; x += passo) {
				Ponto2D candidato = new Ponto2D(x, y);
				if (!zona.poligono().contem(candidato)) {
					continue;
				}
				RetanguloRenderizado rc = retanguloEntidade(tipo, candidato);
				if (!retanguloNoMundo(rc)) {
					continue;
				}
				if (retanguloDentroDoPoligono(rc, zona.poligono())) {
					adicionarCandidatoUnico(completaNaZona, candidato, 1.0);
				} else {
					adicionarCandidatoUnico(ancoraNaZona, candidato, 1.0);
				}
			}
		}
		for (Ponto2D candidato : completaNaZona) {
			adicionarCandidatoUnico(ordenados, candidato, 1.0);
		}
		for (Ponto2D candidato : ancoraNaZona) {
			adicionarCandidatoUnico(ordenados, candidato, 1.0);
		}
		if (ordenados.isEmpty()) {
			ordenados.add(zona.ancora());
		}
		return ordenados;
	}

	private static void adicionarCandidatoUnico(List<Ponto2D> lista, Ponto2D candidato, double distanciaMinima) {
		for (Ponto2D existente : lista) {
			if (Math.hypot(existente.x() - candidato.x(), existente.y() - candidato.y()) < distanciaMinima) {
				return;
			}
		}
		lista.add(candidato);
	}

	private static int[] sequenciaOffsets(int maximo) {
		int[] offsets = new int[2 * maximo + 1];
		offsets[0] = 0;
		int indice = 1;
		for (int k = 1; k <= maximo; k++) {
			offsets[indice++] = k;
			offsets[indice++] = -k;
		}
		return offsets;
	}

	/**
	 * Docas determinísticas em volta da arte visível do porto ({@link
	 * #caixaEncostoPorto(PortoIsometrico)}), avaliando a frente (abaixo), a
	 * direita e a esquerda com passo lateral contínuo. O navio atracado é
	 * desenhado menor ({@link #ESCALA_NAVIO_ATRACADO}) e a âncora é escolhida para
	 * o anel colorido encostar na borda do porto. Os candidatos são filtrados
	 * pelo retângulo completo do navio dentro da zona/mundo, sem sobrepor outros
	 * portos, e ordenados pela distância ao porto (encostados primeiro). Um
	 * conjunto máximo determinístico de posições encostadas sem sobreposição
	 * entre navios é colocado primeiro (para vários navios no mesmo porto); se o
	 * grupo exceder essa capacidade, posições adicionais na zona (sem
	 * sobreposição) são escolhidas por distância crescente ao porto.
	 */
	private List<Ponto2D> candidatosDoca(PortoIsometrico porto, ZonaIsometrica zona, int quantidade) {
		List<CandidatoDoca> adjacentes = candidatosDocaAdjacentes(porto, zona);
		List<CandidatoDoca> selecionados = selecionarDocasSemSobreposicao(adjacentes);
		selecionados.sort(COMPARADOR_DOCA);
		Set<String> usados = new HashSet<>();
		List<Ponto2D> ordenados = new ArrayList<>();
		for (CandidatoDoca candidato : selecionados) {
			String chave = chaveDoca(candidato.ancora());
			if (usados.add(chave)) {
				ordenados.add(candidato.ancora());
			}
		}
		List<CandidatoDoca> restantes = new ArrayList<>();
		for (CandidatoDoca candidato : adjacentes) {
			restantes.add(candidato);
		}
		restantes.sort(COMPARADOR_DOCA);
		List<CandidatoDoca> proximos = new ArrayList<>();
		if (ordenados.size() < quantidade) {
			proximos = candidatosDocaProximos(porto, zona);
			restantes.addAll(proximos);
			restantes.sort(COMPARADOR_DOCA);
			// Completa o conjunto inicial com os próximos candidatos compatíveis
			// (sem sobreposição entre navios), preservando a adjacência ao porto.
			for (CandidatoDoca candidato : restantes) {
				if (selecionados.size() >= quantidade) {
					break;
				}
				boolean conflita = false;
				for (CandidatoDoca escolhido : selecionados) {
					if (penetracao(candidato.retangulo(), escolhido.retangulo()) > SEPARACAO_EPS) {
						conflita = true;
						break;
					}
				}
				if (!conflita) {
					selecionados.add(candidato);
				}
			}
		}
		// Ordena o conjunto final por distância real à borda do porto e
		// completa com os demais candidatos (fallback para grupos excedentes).
		selecionados.sort(COMPARADOR_DOCA);
		ordenados.clear();
		usados.clear();
		for (CandidatoDoca candidato : selecionados) {
			String chave = chaveDoca(candidato.ancora());
			if (usados.add(chave)) {
				ordenados.add(candidato.ancora());
			}
		}
		for (CandidatoDoca candidato : restantes) {
			String chave = chaveDoca(candidato.ancora());
			if (usados.add(chave)) {
				ordenados.add(candidato.ancora());
			}
		}
		if (ordenados.isEmpty()) {
			ordenados.add(porto.ancora());
		}
		return ordenados;
	}

	/** Candidato de doca; {@code distanciaPorto} é 0 no encosto exato e cresce conforme se afasta do porto. */
	private record CandidatoDoca(Ponto2D ancora, RetanguloRenderizado retangulo, double distanciaPorto,
			int lado, double posicaoLateral) {
	}

	private static final Comparator<CandidatoDoca> COMPARADOR_DOCA = Comparator
			.comparingDouble(CandidatoDoca::distanciaPorto)
			.thenComparingInt(CandidatoDoca::lado)
			.thenComparingDouble(c -> Math.abs(c.posicaoLateral()))
			.thenComparingDouble(c -> c.ancora().x())
			.thenComparingDouble(c -> c.ancora().y());

	private static String chaveDoca(Ponto2D ancora) {
		return Math.round(ancora.x() * 1000.0) + "|" + Math.round(ancora.y() * 1000.0);
	}

	private List<CandidatoDoca> candidatosDocaAdjacentes(PortoIsometrico porto, ZonaIsometrica zona) {
		RetanguloRenderizado alvo = caixaEncostoPorto(porto);
		double escala = ESCALA_NAVIO_ATRACADO;
		double lado = NAVIO_TAMANHO_MUNDO * escala;
		double margemBase = margemBaseEntidade(TipoAlvo.NAVIO) * escala;
		double raioX = ANEL_NAVIO_RAIO_X_MUNDO * escala;
		double raioY = ANEL_NAVIO_RAIO_Y_MUNDO * escala;
		double deslocamento = ANEL_DESLOCAMENTO_Y_MUNDO * escala;
		double centroX = (alvo.minX() + alvo.maxX()) / 2.0;
		double centroY = (alvo.minY() + alvo.maxY()) / 2.0;
		double centroNavioY = (lado - margemBase - margemBase) / 2.0;
		double passo = 4.0;
		List<CandidatoDoca> candidatos = new ArrayList<>();
		// Abaixo (lado 0): frente do porto, desloca ao longo de X. Não há doca
		// acima: o anel ficaria atrás da ilha, encostado no topo pontudo da arte.
		double ancoraAbaixoY = alvo.maxY() + deslocamento + raioY;
		for (double off = -148.0; off <= 148.0 + 1e-9; off += passo) {
			adicionarCandidatoDocaAdjacente(candidatos, porto, zona, alvo,
					new Ponto2D(centroX + off, ancoraAbaixoY), 0, off);
		}
		// Direita (lado 2) e esquerda (lado 3): desloca ao longo de Y.
		double ancoraDireitaX = alvo.maxX() + raioX;
		double ancoraEsquerdaX = alvo.minX() - raioX;
		double ancoraLadoY = centroY + centroNavioY;
		for (double off = -124.0; off <= 124.0 + 1e-9; off += passo) {
			adicionarCandidatoDocaAdjacente(candidatos, porto, zona, alvo,
					new Ponto2D(ancoraDireitaX, ancoraLadoY + off), 2, off);
			adicionarCandidatoDocaAdjacente(candidatos, porto, zona, alvo,
					new Ponto2D(ancoraEsquerdaX, ancoraLadoY + off), 3, off);
		}
		return candidatos;
	}

	private void adicionarCandidatoDocaAdjacente(List<CandidatoDoca> destino, PortoIsometrico porto,
			ZonaIsometrica zona, RetanguloRenderizado alvo, Ponto2D ancora, int lado, double posicaoLateral) {
		double escala = ESCALA_NAVIO_ATRACADO;
		RetanguloRenderizado rc = retanguloEntidade(TipoAlvo.NAVIO, ancora, escala);
		if (!retanguloNoMundo(rc)) {
			return;
		}
		if (zona != null && !retanguloDentroDoPoligono(rc, zona.poligono())) {
			return;
		}
		double distanciaAnel = distanciaRetangulos(retanguloAnelNavio(ancora, escala), alvo);
		if (distanciaAnel > SEPARACAO_EPS) {
			return;
		}
		if (sobrepoeOutroPorto(rc, porto.id())) {
			return;
		}
		destino.add(new CandidatoDoca(ancora, rc, distanciaAnel, lado, posicaoLateral));
	}

	private List<CandidatoDoca> candidatosDocaProximos(PortoIsometrico porto, ZonaIsometrica zona) {
		RetanguloRenderizado alvo = caixaEncostoPorto(porto);
		RetanguloRenderizado pr = retanguloPorto(porto.ancora());
		double escala = ESCALA_NAVIO_ATRACADO;
		double lado = NAVIO_TAMANHO_MUNDO;
		double passo = 16.0;
		double minX = alvo.minX() - lado;
		double maxX = alvo.maxX() + lado;
		double minY = alvo.minY() - lado;
		double maxY = alvo.maxY() + lado;
		// A grade cobre a zona inteira: com o casco encostado no porto as posições
		// coladas ao cais se esgotam antes de grupos grandes.
		if (zona != null) {
			for (Ponto2D vertice : zona.poligono().vertices()) {
				minX = Math.min(minX, vertice.x());
				maxX = Math.max(maxX, vertice.x());
				minY = Math.min(minY, vertice.y());
				maxY = Math.max(maxY, vertice.y());
			}
		}
		double distanciaMaxima = 2.0 * (lado + SEPARACAO_GAP);
		List<CandidatoDoca> candidatos = new ArrayList<>();
		int linha = 0;
		for (double y = minY; y <= maxY; y += passo) {
			double deslocamento = (linha++ % 2 == 0) ? 0.0 : passo * 0.5;
			for (double x = minX + deslocamento; x <= maxX; x += passo) {
				Ponto2D ancora = new Ponto2D(x, y);
				RetanguloRenderizado rc = retanguloEntidade(TipoAlvo.NAVIO, ancora, escala);
				if (!retanguloNoMundo(rc)) {
					continue;
				}
				if (zona != null && !retanguloDentroDoPoligono(rc, zona.poligono())) {
					continue;
				}
				// Posições já encostadas no porto vêm dos candidatos adjacentes; aqui
				// só interessam as que ficam um pouco mais afastadas.
				double distancia = distanciaRetangulos(retanguloAnelNavio(ancora, escala), alvo);
				if (distancia <= SEPARACAO_EPS || distancia > distanciaMaxima) {
					continue;
				}
				if (penetracao(rc, pr) > SEPARACAO_EPS || sobrepoeOutroPorto(rc, porto.id())) {
					continue;
				}
				candidatos.add(new CandidatoDoca(ancora, rc, distancia, 4, 0.0));
			}
		}
		candidatos.sort(COMPARADOR_DOCA);
		return candidatos;
	}

	private List<CandidatoDoca> selecionarDocasSemSobreposicao(List<CandidatoDoca> adjacentes) {
		List<CandidatoDoca> melhor = List.of();
		for (int seed = 0; seed < 64; seed++) {
			List<CandidatoDoca> copia = new ArrayList<>(adjacentes);
			Collections.shuffle(copia, new Random(seed));
			List<CandidatoDoca> escolhidos = new ArrayList<>();
			for (CandidatoDoca candidato : copia) {
				boolean conflita = false;
				for (CandidatoDoca escolhido : escolhidos) {
					if (penetracao(candidato.retangulo(), escolhido.retangulo()) > SEPARACAO_EPS) {
						conflita = true;
						break;
					}
				}
				if (!conflita) {
					escolhidos.add(candidato);
				}
			}
			if (escolhidos.size() > melhor.size()) {
				melhor = escolhidos;
			}
		}
		return new ArrayList<>(melhor);
	}

	/**
	 * Caixa (em mundo) ocupada pela arte visível do porto, usada como alvo de
	 * encosto das docas: o PNG do porto tem folga transparente, então o
	 * retângulo nominal 180x135 não corresponde à ilha desenhada. Sem arte
	 * disponível, cai no retângulo nominal.
	 */
	RetanguloRenderizado caixaEncostoPorto(PortoIsometrico porto) {
		Nacao nacao = nacaoPorto(porto.id());
		String chave = chavePorto(porto.id(), nacao);
		RetanguloRenderizado caixa = cacheCaixaEncostoPorto.get(chave);
		if (caixa == null) {
			caixa = calcularCaixaEncostoPorto(porto, chave, nacao);
			cacheCaixaEncostoPorto.put(chave, caixa);
		}
		return caixa;
	}

	private RetanguloRenderizado calcularCaixaEncostoPorto(PortoIsometrico porto, String chave, Nacao nacao) {
		RetanguloRenderizado nominal = retanguloPorto(porto.ancora());
		Image imagem = imagemCache(chave, () -> artes.porto(porto.id(), nacao));
		if (imagem == null) {
			return nominal;
		}
		int largura = imagem.getWidth(null);
		int altura = imagem.getHeight(null);
		if (largura <= 0 || altura <= 0) {
			return nominal;
		}
		int[] limites = limitesOpacos(imagem, largura, altura);
		if (limites == null) {
			return nominal;
		}
		Ponto2D pivo = pivoPorto(porto.id(), nacao, largura, altura);
		double escala = Math.min(PORTO_LARGURA_MUNDO / largura, PORTO_ALTURA_MUNDO / altura);
		double minX = porto.ancora().x() + (limites[0] - pivo.x()) * escala;
		double maxX = porto.ancora().x() + (limites[2] + 1 - pivo.x()) * escala;
		double minY = porto.ancora().y() + (limites[1] - pivo.y()) * escala;
		double maxY = porto.ancora().y() + (limites[3] + 1 - pivo.y()) * escala;
		return new RetanguloRenderizado(minX, minY, maxX, maxY);
	}

	/** Limites {minX, minY, maxX, maxY} em pixels dos pontos não transparentes da imagem. */
	private static int[] limitesOpacos(Image imagem, int largura, int altura) {
		int[] pixels = new int[largura * altura];
		try {
			PixelGrabber captura = new PixelGrabber(imagem, 0, 0, largura, altura, pixels, 0, largura);
			if (!captura.grabPixels() || (captura.getStatus() & ImageObserver.ABORT) != 0) {
				return null;
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			return null;
		}
		int minX = largura;
		int minY = altura;
		int maxX = -1;
		int maxY = -1;
		for (int y = 0; y < altura; y++) {
			for (int x = 0; x < largura; x++) {
				if ((pixels[y * largura + x] >>> 24) > 40) {
					minX = Math.min(minX, x);
					maxX = Math.max(maxX, x);
					minY = Math.min(minY, y);
					maxY = Math.max(maxY, y);
				}
			}
		}
		return maxX < 0 ? null : new int[] { minX, minY, maxX, maxY };
	}

	private boolean sobrepoeOutroPorto(RetanguloRenderizado rc, String portoId) {
		for (PortoIsometrico outro : layout.portos()) {
			if (outro.id().equals(portoId)) {
				continue;
			}
			if (penetracao(rc, retanguloPorto(outro.ancora())) > SEPARACAO_EPS) {
				return true;
			}
		}
		return false;
	}

	private static double distanciaRetangulos(RetanguloRenderizado a, RetanguloRenderizado b) {
		double dx = Math.max(0.0, Math.max(a.minX() - b.maxX(), b.minX() - a.maxX()));
		double dy = Math.max(0.0, Math.max(a.minY() - b.maxY(), b.minY() - a.maxY()));
		return Math.hypot(dx, dy);
	}

	private boolean retanguloNoMundo(RetanguloRenderizado r) {
		return r.minX() >= 0.0 && r.minY() >= 0.0 && r.maxX() <= layout.mundoLargura()
				&& r.maxY() <= layout.mundoAltura();
	}

	private static boolean retanguloDentroDoPoligono(RetanguloRenderizado r, PoligonoIsometrico poligono) {
		return poligono.contem(new Ponto2D(r.minX(), r.minY()))
				&& poligono.contem(new Ponto2D(r.maxX(), r.minY()))
				&& poligono.contem(new Ponto2D(r.minX(), r.maxY()))
				&& poligono.contem(new Ponto2D(r.maxX(), r.maxY()));
	}

	private List<DadosEntidade> lerNpcs(ObjetoApresentacao publica) {
		Map<String, List<DadosEntidade>> porZona = new LinkedHashMap<>();
		publica.getArray("npcs").ifPresent(lista -> {
			for (ValorApresentacao valor : lista.values()) {
				if (!(valor instanceof ObjetoApresentacao item)) {
					continue;
				}
				String id = item.getString("id").orElse("").trim();
				String zona = item.getString("zona").orElse("").trim();
				if (id.isEmpty() || zona.isEmpty() || layout.zona(zona).isEmpty()) {
					continue;
				}
				String nome = item.getString("capitao").orElse(id);
				String tipoTexto = item.getObject("navio").flatMap(nav -> nav.getString("tipo"))
						.orElse(item.getString("embarcacao").orElse(""));
				String categoria = item.getString("categoria").orElse("");
				boolean pirata = "PIRATA".equalsIgnoreCase(categoria.trim());
				Nacao nacao = parseNacao(item.getString("nacao").orElse(""));
				porZona.computeIfAbsent(zona, ignorada -> new ArrayList<>())
						.add(new DadosEntidade(id, TipoAlvo.NPC, zona, nome, parseTipoNavio(tipoTexto),
								nacao, pirata, null, null));
			}
		});
		List<DadosEntidade> resultado = new ArrayList<>();
		for (Map.Entry<String, List<DadosEntidade>> entrada : porZona.entrySet()) {
			List<DadosEntidade> grupo = new ArrayList<>(entrada.getValue());
			grupo.sort(Comparator.comparing(DadosEntidade::id));
			List<Ponto2D> slots = layout.ancorasNpc(entrada.getKey());
			ZonaIsometrica zona = layout.zona(entrada.getKey()).orElseThrow();
			List<Ponto2D> candidatos = candidatosZona(zona, TipoAlvo.NPC, slots);
			for (int i = 0; i < grupo.size(); i++) {
				DadosEntidade dado = grupo.get(i);
				Ponto2D alvo = candidatos.get(i % candidatos.size());
				resultado.add(new DadosEntidade(dado.id(), dado.tipo(), entrada.getKey(), dado.nome(),
						dado.tipoNavio(), dado.nacao(), dado.pirata(), alvo, null));
			}
		}
		return resultado;
	}

	/**
	 * Lê os marcadores públicos: mercadores por zona somente quando
	 * {@code presente && revelada && !viradaParaBaixo}; cenas de
	 * {@code desfechosMercador} para cada item (naufrágio ou cargas). Sem novo
	 * {@link TipoAlvo}/hit-test: os marcadores são apenas visuais e entram no
	 * resolvedor como obstáculos de alta prioridade.
	 */
	private List<Marcador> lerMarcadores(ObjetoApresentacao publica) {
		List<Marcador> lista = new ArrayList<>();
		Set<String> zonasComMercador = new LinkedHashSet<>();
		publica.getArray("mercadoresPorZona").ifPresent(array -> {
			for (ValorApresentacao valor : array.values()) {
				if (!(valor instanceof ObjetoApresentacao item)) {
					continue;
				}
				String zona = item.getString("zona").orElse("").trim();
				if (zona.isEmpty() || layout.zona(zona).isEmpty()) {
					continue;
				}
				boolean presente = item.getBoolean("presente").orElse(false);
				boolean revelada = item.getBoolean("revelada").orElse(false);
				boolean viradaParaBaixo = item.getBoolean("viradaParaBaixo").orElse(false);
				if (!presente || !revelada || viradaParaBaixo || !zonasComMercador.add(zona)) {
					continue;
				}
				Nacao nacionalidade = parseNacao(item.getString("nacionalidade").orElse(""));
				Ponto2D ancora = layout.ancoraMercador(zona)
						.orElseGet(() -> layout.zona(zona).orElseThrow().ancora());
				lista.add(new Marcador("MERCADOR:" + zona, zona, TipoMarcador.MERCADOR, ancora,
						nacionalidade));
			}
		});
		Map<String, Integer> cenasPorZona = new LinkedHashMap<>();
		publica.getArray("desfechosMercador").ifPresent(array -> {
			for (ValorApresentacao valor : array.values()) {
				if (!(valor instanceof ObjetoApresentacao item)) {
					continue;
				}
				String zona = item.getString("zona").orElse("").trim();
				if (zona.isEmpty() || layout.zona(zona).isEmpty()) {
					continue;
				}
				String tipoTexto = item.getString("tipo").orElse("").trim().toUpperCase(Locale.ROOT);
				TipoMarcador tipo;
				if ("NAUFRAGIO".equals(tipoTexto)) {
					tipo = TipoMarcador.NAUFRAGIO;
				} else if ("CARGAS".equals(tipoTexto) || "CAIXAS".equals(tipoTexto)) {
					tipo = TipoMarcador.CAIXAS;
				} else {
					continue;
				}
				int indice = cenasPorZona.merge(zona, 1, Integer::sum);
				String chave = indice == 1 ? "CENA:" + zona : "CENA:" + zona + "#" + indice;
				Ponto2D ancora = layout.ancoraMercador(zona)
						.orElseGet(() -> layout.zona(zona).orElseThrow().ancora());
				lista.add(new Marcador(chave, zona, tipo, ancora, Nacao.DESCONHECIDA));
			}
		});
		return lista;
	}

	private Map<String, EstadoEntidade> construirEstados(List<DadosEntidade> dados,
			Map<String, EstadoEntidade> antigos, long agora, Map<String, Ponto2D> renderAtual,
			Map<String, Ponto2D> repouso) {
		Map<String, EstadoEntidade> novos = new LinkedHashMap<>();
		for (DadosEntidade dado : dados) {
			String chave = chaveEntidade(dado.tipo(), dado.id());
			Ponto2D alvo = repouso.getOrDefault(chave, dado.alvoMundo());
			EstadoEntidade estado = antigos.get(dado.id());
			if (estado == null) {
				estado = new EstadoEntidade(dado);
				estado.posicaoAtual = alvo;
				estado.alvoMundo = alvo;
			} else {
				String portoOrigem = estado.portoAtracado;
				estado.atualizarDados(dado);
				if (!mesmoPonto(estado.alvoMundo, alvo)) {
					Ponto2D origem = renderAtual.getOrDefault(chave, estado.posicaoBruta(agora));
					estado.posicaoAtual = origem;
					estado.alvoMundo = alvo;
					estado.animacao = new Animacao(origem, alvo, agora, DURACAO_ANIMACAO_NANOS, portoOrigem);
					estado.direcao = direcaoDoDeslocamento(origem, alvo, estado.direcao);
				}
			}
			novos.put(dado.id(), estado);
		}
		return novos;
	}

	private boolean atualizarAnimacaoDoEstado(EstadoEntidade estado, long agora) {
		if (estado.animacao == null) {
			return false;
		}
		if (estado.animacao.terminadaEm(agora)) {
			estado.posicaoAtual = estado.animacao.destino;
			estado.animacao = null;
			return false;
		}
		return true;
	}

	/**
	 * Posições renderizadas de todas as entidades no instante informado:
	 * interpolação em mundo (quando animando) seguida do resolvedor de separação
	 * determinístico contra portos e entre entidades. Usadas por pintura,
	 * hit-test, âncoras, tooltips e menus.
	 */
	Map<String, Ponto2D> posicoesRenderizadas(long agora) {
		Map<String, DadosPosicao> desejadas = new LinkedHashMap<>();
		for (EstadoEntidade estado : navios.values()) {
			desejadas.put(chaveEntidade(TipoAlvo.NAVIO, estado.id),
					new DadosPosicao(TipoAlvo.NAVIO, estado.posicaoBruta(agora), estado.portoIgnorado(agora),
							estado.escala()));
		}
		for (EstadoEntidade estado : npcs.values()) {
			desejadas.put(chaveEntidade(TipoAlvo.NPC, estado.id),
					new DadosPosicao(TipoAlvo.NPC, estado.posicaoBruta(agora), null, estado.escala()));
		}
		Map<String, Ponto2D> posicoes = resolverSeparacao(desejadas);
		posicoes.putAll(posicoesMarcadores());
		return posicoes;
	}

	/**
	 * Resolvedor determinístico de separação em coordenadas de mundo: portos são
	 * obstáculos fixos, exceto o porto em que a entidade está atracada (ou de onde
	 * acabou de sair, durante a animação de saída), no qual o anel do navio
	 * atracado encosta; entidades são ordenadas por chave estável
	 * ({@code NAVIO:...} / {@code NPC:...}) e empurradas ao longo do eixo de
	 * menor penetração (com folga {@link #SEPARACAO_GAP}), respeitando os limites
	 * do mundo. É uma função pura das posições de entrada: sem histórico nem
	 * oscilação entre quadros; em posições de repouso já separadas é idempotente.
	 */
	private Map<String, Ponto2D> resolverSeparacao(Map<String, DadosPosicao> desejadas) {
		Map<String, Ponto2D> posicoes = new LinkedHashMap<>();
		if (desejadas.isEmpty()) {
			return posicoes;
		}
		List<String> chaves = new ArrayList<>(desejadas.keySet());
		Collections.sort(chaves);
		List<PortoIsometrico> portos = layout.portos();
		Map<String, RetanguloRenderizado> portosRect = new LinkedHashMap<>();
		for (PortoIsometrico porto : portos) {
			portosRect.put(porto.id(), retanguloPorto(porto.ancora()));
		}
		Map<String, RetanguloRenderizado> marcadoresRect = new LinkedHashMap<>();
		for (Map.Entry<String, Ponto2D> entrada : posicoesMarcadores().entrySet()) {
			Marcador marcador = marcadorPorChave(entrada.getKey());
			if (marcador != null) {
				marcadoresRect.put(entrada.getKey(), retanguloMarcador(marcador, entrada.getValue()));
			}
		}
		Map<String, List<RetanguloRenderizado>> obstaculosPorChave = new LinkedHashMap<>();
		for (String chave : chaves) {
			DadosPosicao dado = desejadas.get(chave);
			List<RetanguloRenderizado> obstaculos = new ArrayList<>();
			for (PortoIsometrico porto : portos) {
				if (!porto.id().equals(dado.portoAtracado())) {
					obstaculos.add(portosRect.get(porto.id()));
				}
			}
			obstaculos.addAll(marcadoresRect.values());
			obstaculosPorChave.put(chave, obstaculos);
			posicoes.put(chave, limitarEntidadeNoMundo(dado.tipo(), dado.posicao(), dado.escala()));
		}
		for (int iteracao = 0; iteracao < SEPARACAO_MAX_ITERACOES; iteracao++) {
			boolean moveu = false;
			for (String chave : chaves) {
				DadosPosicao dado = desejadas.get(chave);
				Ponto2D ponto = posicoes.get(chave);
				Ponto2D escolhido = resolverEntidadeContraObstaculosFixos(dado, ponto,
						obstaculosPorChave.get(chave));
				if (!mesmoPonto(ponto, escolhido)) {
					moveu = true;
					ponto = escolhido;
					posicoes.put(chave, ponto);
				}
			}
			for (int i = 0; i < chaves.size(); i++) {
				String chaveI = chaves.get(i);
				DadosPosicao dadoI = desejadas.get(chaveI);
				Ponto2D pi = posicoes.get(chaveI);
				for (int j = i + 1; j < chaves.size(); j++) {
					String chaveJ = chaves.get(j);
					DadosPosicao dadoJ = desejadas.get(chaveJ);
					Ponto2D pj = posicoes.get(chaveJ);
					RetanguloRenderizado ri = dadoI.retangulo(pi);
					RetanguloRenderizado rj = dadoJ.retangulo(pj);
					double overlapX = Math.min(ri.maxX(), rj.maxX()) - Math.max(ri.minX(), rj.minX())
							+ SEPARACAO_GAP;
					double overlapY = Math.min(ri.maxY(), rj.maxY()) - Math.max(ri.minY(), rj.minY())
							+ SEPARACAO_GAP;
					if (overlapX > SEPARACAO_EPS && overlapY > SEPARACAO_EPS) {
						double ciX = (ri.minX() + ri.maxX()) / 2.0;
						double ciY = (ri.minY() + ri.maxY()) / 2.0;
						double cjX = (rj.minX() + rj.maxX()) / 2.0;
						double cjY = (rj.minY() + rj.maxY()) / 2.0;
						double sinalX = cjX - ciX >= 0.0 ? 1.0 : -1.0;
						double sinalY = cjY - ciY >= 0.0 ? 1.0 : -1.0;
						double sepX = overlapX / 2.0 + SEPARACAO_EPS / 2.0;
						double sepY = overlapY / 2.0 + SEPARACAO_EPS / 2.0;
						List<RetanguloRenderizado> obstaculosI = obstaculosPorChave.get(chaveI);
						List<RetanguloRenderizado> obstaculosJ = obstaculosPorChave.get(chaveJ);
						List<CandidatoPar> candidatos = new ArrayList<>();
						candidatos.add(criarCandidatoPar(dadoI, dadoJ, obstaculosI, obstaculosJ,
								pi.somar(-sinalX * sepX, 0.0), pj.somar(sinalX * sepX, 0.0), pi, pj));
						candidatos.add(criarCandidatoPar(dadoI, dadoJ, obstaculosI, obstaculosJ,
								pi.somar(0.0, -sinalY * sepY), pj.somar(0.0, sinalY * sepY), pi, pj));
						candidatos.add(criarCandidatoPar(dadoI, dadoJ, obstaculosI, obstaculosJ,
								pi.somar(-sinalX * (overlapX + SEPARACAO_EPS), 0.0), pj, pi, pj));
						candidatos.add(criarCandidatoPar(dadoI, dadoJ, obstaculosI, obstaculosJ,
								pi, pj.somar(sinalX * (overlapX + SEPARACAO_EPS), 0.0), pi, pj));
						candidatos.add(criarCandidatoPar(dadoI, dadoJ, obstaculosI, obstaculosJ,
								pi.somar(0.0, -sinalY * (overlapY + SEPARACAO_EPS)), pj, pi, pj));
						candidatos.add(criarCandidatoPar(dadoI, dadoJ, obstaculosI, obstaculosJ,
								pi, pj.somar(0.0, sinalY * (overlapY + SEPARACAO_EPS)), pi, pj));
						CandidatoPar melhor = null;
						for (CandidatoPar candidato : candidatos) {
							if (melhor == null || candidato.penetracao() < melhor.penetracao() - SEPARACAO_EPS
									|| (Math.abs(candidato.penetracao() - melhor.penetracao()) <= SEPARACAO_EPS
											&& candidato.custo() < melhor.custo() - SEPARACAO_EPS)) {
								melhor = candidato;
							}
						}
						if (melhor != null && (!mesmoPonto(pi, melhor.pi()) || !mesmoPonto(pj, melhor.pj()))) {
							pi = melhor.pi();
							pj = melhor.pj();
							posicoes.put(chaveI, pi);
							posicoes.put(chaveJ, pj);
							moveu = true;
						}
					}
				}
			}
			if (!moveu) {
				break;
			}
		}
		return posicoes;
	}

	private Ponto2D resolverEntidadeContraObstaculosFixos(DadosPosicao dado, Ponto2D ponto,
			List<RetanguloRenderizado> obstaculos) {
		RetanguloRenderizado atual = dado.retangulo(ponto);
		double penalidadeAtual = 0.0;
		for (RetanguloRenderizado obstaculo : obstaculos) {
			penalidadeAtual += penetracao(atual, obstaculo);
		}
		if (penalidadeAtual <= SEPARACAO_EPS) {
			return ponto;
		}
		List<Ponto2D> candidatos = new ArrayList<>();
		double folga = SEPARACAO_GAP + SEPARACAO_EPS;
		for (RetanguloRenderizado obstaculo : obstaculos) {
			if (penetracao(atual, obstaculo) <= SEPARACAO_EPS) {
				continue;
			}
			double dxDireita = obstaculo.maxX() - atual.minX() + folga;
			double dxEsquerda = atual.maxX() - obstaculo.minX() + folga;
			double dyBaixo = obstaculo.maxY() - atual.minY() + folga;
			double dyCima = atual.maxY() - obstaculo.minY() + folga;
			candidatos.add(limitarEntidadeNoMundo(dado.tipo(),
					new Ponto2D(ponto.x() + dxDireita, ponto.y()), dado.escala()));
			candidatos.add(limitarEntidadeNoMundo(dado.tipo(),
					new Ponto2D(ponto.x() - dxEsquerda, ponto.y()), dado.escala()));
			candidatos.add(limitarEntidadeNoMundo(dado.tipo(),
					new Ponto2D(ponto.x(), ponto.y() + dyBaixo), dado.escala()));
			candidatos.add(limitarEntidadeNoMundo(dado.tipo(),
					new Ponto2D(ponto.x(), ponto.y() - dyCima), dado.escala()));
		}
		Ponto2D melhor = ponto;
		double melhorPenalidade = penalidadeAtual;
		double melhorCusto = Double.POSITIVE_INFINITY;
		for (Ponto2D candidato : candidatos) {
			RetanguloRenderizado rc = dado.retangulo(candidato);
			double penalidade = 0.0;
			for (RetanguloRenderizado obstaculo : obstaculos) {
				penalidade += penetracao(rc, obstaculo);
			}
			double custo = Math.hypot(candidato.x() - ponto.x(), candidato.y() - ponto.y());
			if (penalidade < melhorPenalidade - SEPARACAO_EPS
					|| (Math.abs(penalidade - melhorPenalidade) <= SEPARACAO_EPS
							&& penalidade < penalidadeAtual - SEPARACAO_EPS && custo < melhorCusto)) {
				melhor = candidato;
				melhorPenalidade = penalidade;
				melhorCusto = custo;
			}
		}
		return melhor;
	}

	private record CandidatoPar(Ponto2D pi, Ponto2D pj, double penetracao, double custo) {
	}

	private CandidatoPar criarCandidatoPar(DadosPosicao dadoI, DadosPosicao dadoJ,
			List<RetanguloRenderizado> obstaculosI, List<RetanguloRenderizado> obstaculosJ,
			Ponto2D ni, Ponto2D nj, Ponto2D piOriginal, Ponto2D pjOriginal) {
		Ponto2D ci = limitarEntidadeNoMundo(dadoI.tipo(), ni, dadoI.escala());
		Ponto2D cj = limitarEntidadeNoMundo(dadoJ.tipo(), nj, dadoJ.escala());
		RetanguloRenderizado ri = dadoI.retangulo(ci);
		RetanguloRenderizado rj = dadoJ.retangulo(cj);
		double pen = penetracao(ri, rj);
		pen += penalidadeTotal(ri, obstaculosI);
		pen += penalidadeTotal(rj, obstaculosJ);
		double custo = Math.hypot(ci.x() - piOriginal.x(), ci.y() - piOriginal.y())
				+ Math.hypot(cj.x() - pjOriginal.x(), cj.y() - pjOriginal.y());
		return new CandidatoPar(ci, cj, pen, custo);
	}

	private static double penalidadeTotal(RetanguloRenderizado retangulo,
			List<RetanguloRenderizado> obstaculos) {
		double total = 0.0;
		for (RetanguloRenderizado obstaculo : obstaculos) {
			total += penetracao(retangulo, obstaculo);
		}
		return total;
	}

	/** Penetração entre dois retângulos considerando a folga; 0 se já separados. */
	private static double penetracao(RetanguloRenderizado a, RetanguloRenderizado b) {
		double px = Math.min(a.maxX(), b.maxX()) - Math.max(a.minX(), b.minX()) + SEPARACAO_GAP;
		double py = Math.min(a.maxY(), b.maxY()) - Math.max(a.minY(), b.minY()) + SEPARACAO_GAP;
		if (px > SEPARACAO_EPS && py > SEPARACAO_EPS) {
			return Math.min(px, py);
		}
		return 0.0;
	}

	private Ponto2D limitarEntidadeNoMundo(TipoAlvo tipo, Ponto2D ponto, double escala) {
		double lado = (tipo == TipoAlvo.NAVIO ? NAVIO_TAMANHO_MUNDO : NPC_TAMANHO_MUNDO) * escala;
		double pivoX = lado / 2.0;
		double margemBase = margemBaseEntidade(tipo) * escala;
		double pivoY = Math.max(0.0, lado - margemBase);
		double minX = pivoX;
		double maxX = layout.mundoLargura() - (lado - pivoX);
		double minY = pivoY;
		double maxY = layout.mundoAltura() - (lado - pivoY);
		double x = Math.max(minX, Math.min(maxX, ponto.x()));
		double y = Math.max(minY, Math.min(maxY, ponto.y()));
		return new Ponto2D(x, y);
	}

	private Marcador marcadorPorChave(String chave) {
		if (chave == null) {
			return null;
		}
		for (Marcador marcador : marcadores) {
			if (marcador.chave().equals(chave)) {
				return marcador;
			}
		}
		return null;
	}

	/**
	 * Posições estáticas e determinísticas dos marcadores (mercador e cenas):
	 * mercador tem prioridade na âncora preferencial; cenas são afastadas do
	 * mercador/portos/outras cenas com o mesmo critério de folga do resolvedor.
	 */
	Map<String, Ponto2D> posicoesMarcadores() {
		Map<String, Ponto2D> resultado = new LinkedHashMap<>();
		if (marcadores.isEmpty()) {
			return resultado;
		}
		List<Marcador> ordenados = new ArrayList<>(marcadores);
		ordenados.sort(Comparator.comparingInt((Marcador m) -> m.tipo() == TipoMarcador.MERCADOR ? 0 : 1)
				.thenComparing(Marcador::chave));
		List<RetanguloRenderizado> portosRect = new ArrayList<>();
		for (PortoIsometrico porto : layout.portos()) {
			portosRect.add(retanguloPorto(porto.ancora()));
		}
		for (Marcador marcador : ordenados) {
			Ponto2D desejado = limitarMarcadorNoMundo(marcador, marcador.ancoraPreferencial());
			ZonaIsometrica zona = layout.zona(marcador.zonaId()).orElse(null);
			Ponto2D posicao = encontrarPosicaoMarcador(marcador, desejado, resultado, portosRect, zona);
			resultado.put(marcador.chave(), posicao);
		}
		return resultado;
	}

	/**
	 * Encontra a posição livre mais próxima da âncora preferencial para um
	 * marcador: prioridade para permanecer dentro da zona e no mundo, sem
	 * sobrepor portos nem marcadores já posicionados (com a folga do resolvedor).
	 */
	private Ponto2D encontrarPosicaoMarcador(Marcador marcador, Ponto2D desejado,
			Map<String, Ponto2D> posicoesAnteriores, List<RetanguloRenderizado> portosRect,
			ZonaIsometrica zona) {
		if (posicaoLivreMarcador(marcador, desejado, posicoesAnteriores, portosRect, zona, false)) {
			return desejado;
		}
		double passo = 12.0;
		double raioMaximo = 360.0;
		for (int tentativa = 0; tentativa < 2; tentativa++) {
			boolean exigirZona = tentativa == 0;
			for (double raio = passo; raio <= raioMaximo + 1e-9; raio += passo) {
				Ponto2D melhor = null;
				double melhorDistancia = Double.POSITIVE_INFINITY;
				long passos = Math.round(raio / passo);
				for (long i = -passos; i <= passos; i++) {
					for (long j = -passos; j <= passos; j++) {
						if (Math.max(Math.abs(i), Math.abs(j)) != passos) {
							continue;
						}
						double dx = i * passo;
						double dy = j * passo;
						Ponto2D candidato = new Ponto2D(desejado.x() + dx, desejado.y() + dy);
						if (!posicaoLivreMarcador(marcador, candidato, posicoesAnteriores, portosRect, zona,
								exigirZona)) {
							continue;
						}
						double distancia = Math.hypot(dx, dy);
						if (distancia < melhorDistancia - 1e-9
								|| (Math.abs(distancia - melhorDistancia) <= 1e-9
										&& (melhor == null || candidato.x() < melhor.x()
												|| (candidato.x() == melhor.x()
														&& candidato.y() < melhor.y())))) {
							melhor = candidato;
							melhorDistancia = distancia;
						}
					}
				}
				if (melhor != null) {
					return melhor;
				}
			}
		}
		return desejado;
	}

	private boolean posicaoLivreMarcador(Marcador marcador, Ponto2D ancora,
			Map<String, Ponto2D> posicoesAnteriores, List<RetanguloRenderizado> portosRect,
			ZonaIsometrica zona, boolean exigirZona) {
		RetanguloRenderizado retangulo = retanguloMarcador(marcador, ancora);
		if (retangulo.minX() < 0.0 || retangulo.minY() < 0.0
				|| retangulo.maxX() > layout.mundoLargura()
				|| retangulo.maxY() > layout.mundoAltura()) {
			return false;
		}
		if (exigirZona && zona != null && !zona.poligono().contem(ancora)) {
			return false;
		}
		for (RetanguloRenderizado portoRect : portosRect) {
			if (penetracao(retangulo, portoRect) > SEPARACAO_EPS) {
				return false;
			}
		}
		for (Map.Entry<String, Ponto2D> anterior : posicoesAnteriores.entrySet()) {
			Marcador marcadorAnterior = marcadorPorChave(anterior.getKey());
			if (marcadorAnterior == null) {
				continue;
			}
			if (penetracao(retangulo, retanguloMarcador(marcadorAnterior, anterior.getValue()))
					> SEPARACAO_EPS) {
				return false;
			}
		}
		return true;
	}

	private Ponto2D limitarMarcadorNoMundo(Marcador marcador, Ponto2D ponto) {
		boolean mercador = marcador.tipo() == TipoMarcador.MERCADOR;
		double meiaLargura = mercador
				? Math.max(MERCADOR_TAMANHO_MUNDO / 2.0, MERCADOR_ANEL_RAIO_X_MUNDO)
				: MARCADOR_TAMANHO_MUNDO / 2.0;
		double topo = mercador ? MERCADOR_TAMANHO_MUNDO - MERCADOR_MARGEM_BASE_MUNDO
				: MARCADOR_TAMANHO_MUNDO - NAVIO_MARGEM_BASE_MUNDO;
		double base = mercador
				? Math.max(MERCADOR_MARGEM_BASE_MUNDO,
						MERCADOR_ANEL_RAIO_Y_MUNDO - MERCADOR_ANEL_DESLOCAMENTO_Y_MUNDO)
				: NAVIO_MARGEM_BASE_MUNDO;
		double minX = meiaLargura;
		double maxX = layout.mundoLargura() - meiaLargura;
		double minY = topo;
		double maxY = layout.mundoAltura() - base;
		double x = Math.max(minX, Math.min(maxX, ponto.x()));
		double y = Math.max(minY, Math.min(maxY, ponto.y()));
		return new Ponto2D(x, y);
	}

	private RetanguloRenderizado retanguloMarcador(Marcador marcador, Ponto2D ancora) {
		if (marcador.tipo() != TipoMarcador.MERCADOR) {
			return retanguloEntidade(TipoAlvo.NAVIO, ancora);
		}
		double meiaLargura = MERCADOR_TAMANHO_MUNDO / 2.0;
		double topo = MERCADOR_TAMANHO_MUNDO - MERCADOR_MARGEM_BASE_MUNDO;
		double centroY = ancora.y() - MERCADOR_ANEL_DESLOCAMENTO_Y_MUNDO;
		return new RetanguloRenderizado(
				Math.min(ancora.x() - meiaLargura, ancora.x() - MERCADOR_ANEL_RAIO_X_MUNDO),
				Math.min(ancora.y() - topo, centroY - MERCADOR_ANEL_RAIO_Y_MUNDO),
				Math.max(ancora.x() + meiaLargura, ancora.x() + MERCADOR_ANEL_RAIO_X_MUNDO),
				Math.max(ancora.y() + MERCADOR_MARGEM_BASE_MUNDO,
						centroY + MERCADOR_ANEL_RAIO_Y_MUNDO));
	}

	private Ponto2D empurrarMarcadorParaFora(Marcador marcador, Ponto2D ponto,
			RetanguloRenderizado obstaculo) {
		RetanguloRenderizado rm = retanguloMarcador(marcador, ponto);
		double overlapX = Math.min(rm.maxX(), obstaculo.maxX()) - Math.max(rm.minX(), obstaculo.minX())
				+ SEPARACAO_GAP;
		double overlapY = Math.min(rm.maxY(), obstaculo.maxY()) - Math.max(rm.minY(), obstaculo.minY())
				+ SEPARACAO_GAP;
		if (overlapX <= SEPARACAO_EPS || overlapY <= SEPARACAO_EPS) {
			return ponto;
		}
		double cx = (rm.minX() + rm.maxX()) / 2.0;
		double cy = (rm.minY() + rm.maxY()) / 2.0;
		double ocx = (obstaculo.minX() + obstaculo.maxX()) / 2.0;
		double ocy = (obstaculo.minY() + obstaculo.maxY()) / 2.0;
		double sinalX = cx - ocx >= 0.0 ? 1.0 : -1.0;
		double sinalY = cy - ocy >= 0.0 ? 1.0 : -1.0;
		Ponto2D candX = limitarMarcadorNoMundo(marcador,
				new Ponto2D(ponto.x() + sinalX * (overlapX + SEPARACAO_EPS), ponto.y()));
		Ponto2D candY = limitarMarcadorNoMundo(marcador,
				new Ponto2D(ponto.x(), ponto.y() + sinalY * (overlapY + SEPARACAO_EPS)));
		double penX = penetracao(retanguloMarcador(marcador, candX), obstaculo);
		double penY = penetracao(retanguloMarcador(marcador, candY), obstaculo);
		if (penX <= SEPARACAO_EPS && penY <= SEPARACAO_EPS) {
			return overlapX <= overlapY ? candX : candY;
		}
		if (penX <= SEPARACAO_EPS) {
			return candX;
		}
		if (penY <= SEPARACAO_EPS) {
			return candY;
		}
		return penX <= penY ? candX : candY;
	}

	static RetanguloRenderizado retanguloPorto(Ponto2D ancora) {
		double pivoX = PORTO_LARGURA_MUNDO / 2.0;
		double pivoY = Math.max(0.0, PORTO_ALTURA_MUNDO - PORTO_MARGEM_BASE_MUNDO);
		return new RetanguloRenderizado(ancora.x() - pivoX, ancora.y() - pivoY,
				ancora.x() + (PORTO_LARGURA_MUNDO - pivoX),
				ancora.y() + (PORTO_ALTURA_MUNDO - pivoY));
	}

	private static double margemBaseEntidade(TipoAlvo tipo) {
		return tipo == TipoAlvo.NAVIO ? NAVIO_MARGEM_BASE_MUNDO : NPC_MARGEM_BASE_MUNDO;
	}

	static RetanguloRenderizado retanguloEntidade(TipoAlvo tipo, Ponto2D ancora) {
		return retanguloEntidade(tipo, ancora, 1.0);
	}

	static RetanguloRenderizado retanguloEntidade(TipoAlvo tipo, Ponto2D ancora, double escala) {
		double lado = (tipo == TipoAlvo.NAVIO ? NAVIO_TAMANHO_MUNDO : NPC_TAMANHO_MUNDO) * escala;
		double pivoX = lado / 2.0;
		double margemBase = margemBaseEntidade(tipo) * escala;
		double pivoY = Math.max(0.0, lado - margemBase);
		return new RetanguloRenderizado(ancora.x() - pivoX, ancora.y() - pivoY,
				ancora.x() + (lado - pivoX), ancora.y() + (lado - pivoY));
	}

	/** Caixa (em mundo) do anel colorido do navio ancorado no ponto informado. */
	static RetanguloRenderizado retanguloAnelNavio(Ponto2D ancora, double escala) {
		double centroY = ancora.y() - ANEL_DESLOCAMENTO_Y_MUNDO * escala;
		double raioX = ANEL_NAVIO_RAIO_X_MUNDO * escala;
		double raioY = ANEL_NAVIO_RAIO_Y_MUNDO * escala;
		return new RetanguloRenderizado(ancora.x() - raioX, centroY - raioY, ancora.x() + raioX,
				centroY + raioY);
	}

	/**
	 * Portos que cada navio encosta (e que por isso não são obstáculo para ele)
	 * no instante informado, chaveado por {@code NAVIO:id}: o porto onde está
	 * atracado ou aquele de onde está saindo durante a animação de saída. Helper
	 * package-private para testes de encosto no porto.
	 */
	Map<String, String> portosEncostados(long agora) {
		Map<String, String> encostados = new LinkedHashMap<>();
		for (EstadoEntidade estado : navios.values()) {
			String porto = estado.portoIgnorado(agora);
			if (porto != null) {
				encostados.put(chaveEntidade(TipoAlvo.NAVIO, estado.id), porto);
			}
		}
		return Collections.unmodifiableMap(encostados);
	}

	/**
	 * Retângulos renderizados de portos e entidades no instante informado
	 * (posições interpoladas + separadas), chaveados por {@code PORTO:Pxx},
	 * {@code NAVIO:id} e {@code NPC:id}. Helper package-private para testes de
	 * não sobreposição.
	 */
	Map<String, RetanguloRenderizado> retangulosRenderizados(long agora) {
		Map<String, Ponto2D> posicoes = posicoesRenderizadas(agora);
		Map<String, RetanguloRenderizado> retangulos = new LinkedHashMap<>();
		for (PortoIsometrico porto : layout.portos()) {
			retangulos.put("PORTO:" + porto.id(), retanguloPorto(porto.ancora()));
		}
		for (EstadoEntidade estado : navios.values()) {
			Ponto2D mundo = posicoes.get(chaveEntidade(TipoAlvo.NAVIO, estado.id));
			if (mundo != null) {
				retangulos.put(chaveEntidade(TipoAlvo.NAVIO, estado.id),
						retanguloEntidade(TipoAlvo.NAVIO, mundo, estado.escala()));
			}
		}
		for (EstadoEntidade estado : npcs.values()) {
			Ponto2D mundo = posicoes.get(chaveEntidade(TipoAlvo.NPC, estado.id));
			if (mundo != null) {
				retangulos.put(chaveEntidade(TipoAlvo.NPC, estado.id),
						retanguloEntidade(TipoAlvo.NPC, mundo));
			}
		}
		for (Marcador marcador : marcadores) {
			Ponto2D mundo = posicoes.get(marcador.chave());
			if (mundo != null) {
				retangulos.put(marcador.chave(), retanguloMarcador(marcador, mundo));
			}
		}
		return Collections.unmodifiableMap(retangulos);
	}

	/** Elipse (em pixels de tela) do anel colorido da entidade no instante informado. */
	ElipseRenderizada elipseAnelRenderizada(String chave, long agora) {
		if (chave == null) {
			return null;
		}
		if (chave.startsWith("MERCADOR:")) {
			Ponto2D mundo = posicoesMarcadores().get(chave);
			if (mundo == null) {
				return null;
			}
			sincronizarViewport();
			Ponto2D tela = camera.mundoParaTela(mundo);
			double zoom = camera.zoom();
			return new ElipseRenderizada(tela.x(),
					tela.y() - MERCADOR_ANEL_DESLOCAMENTO_Y_MUNDO * zoom,
					MERCADOR_ANEL_RAIO_X_MUNDO * zoom, MERCADOR_ANEL_RAIO_Y_MUNDO * zoom);
		}
		EstadoEntidade estado = null;
		TipoAlvo tipo = null;
		if (chave.startsWith("NAVIO:")) {
			estado = navios.get(chave.substring("NAVIO:".length()));
			tipo = TipoAlvo.NAVIO;
		} else if (chave.startsWith("NPC:")) {
			estado = npcs.get(chave.substring("NPC:".length()));
			tipo = TipoAlvo.NPC;
		}
		if (estado == null) {
			return null;
		}
		Ponto2D mundo = posicoesRenderizadas(agora).get(chave);
		if (mundo == null) {
			return null;
		}
		sincronizarViewport();
		Ponto2D tela = camera.mundoParaTela(mundo);
		double zoom = camera.zoom();
		boolean navio = tipo == TipoAlvo.NAVIO;
		double escala = estado.escala();
		double rx = (navio ? ANEL_NAVIO_RAIO_X_MUNDO : ANEL_NPC_RAIO_X_MUNDO) * escala * zoom;
		double ry = (navio ? ANEL_NAVIO_RAIO_Y_MUNDO : ANEL_NPC_RAIO_Y_MUNDO) * escala * zoom;
		return new ElipseRenderizada(tela.x(), tela.y() - ANEL_DESLOCAMENTO_Y_MUNDO * escala * zoom, rx, ry);
	}

	private static String chaveEntidade(TipoAlvo tipo, String id) {
		return tipo.name() + ":" + id;
	}

	/** Direção isométrica desenhada do sprite da entidade no instante informado (0..7). */
	Integer direcaoRenderizada(String chave, long agora) {
		if (chave == null) {
			return null;
		}
		EstadoEntidade estado = null;
		if (chave.startsWith("NAVIO:")) {
			estado = navios.get(chave.substring("NAVIO:".length()));
		} else if (chave.startsWith("NPC:")) {
			estado = npcs.get(chave.substring("NPC:".length()));
		}
		return estado == null ? null : estado.direcaoExibida(agora);
	}

	private List<EntidadeRenderizada> entidadesRenderizadas(long agora) {
		Map<String, Ponto2D> posicoes = posicoesRenderizadas(agora);
		List<EntidadeRenderizada> lista = new ArrayList<>(navios.size() + npcs.size());
		double zoom = camera.zoom();
		for (EstadoEntidade estado : navios.values()) {
			String chave = chaveEntidade(TipoAlvo.NAVIO, estado.id);
			Ponto2D posicao = posicoes.get(chave);
			if (posicao != null) {
				double escala = estado.escala();
				// O anel do navio inteiro é clicável: qualquer ponto da elipse pintada
				// abre o menu do navio, não só o casco.
				lista.add(new EntidadeRenderizada(estado.id, TipoAlvo.NAVIO, estado.zonaId, posicao,
						EntidadeRenderizada.RAIO_PADRAO_NAVIO * escala)
						.comAnel(raioAcertoAnelMundo(ANEL_NAVIO_RAIO_X_MUNDO * escala, zoom),
								raioAcertoAnelMundo(ANEL_NAVIO_RAIO_Y_MUNDO * escala, zoom),
								-ANEL_DESLOCAMENTO_Y_MUNDO * escala));
			}
		}
		for (EstadoEntidade estado : npcs.values()) {
			String chave = chaveEntidade(TipoAlvo.NPC, estado.id);
			Ponto2D posicao = posicoes.get(chave);
			if (posicao != null) {
				lista.add(new EntidadeRenderizada(estado.id, TipoAlvo.NPC, estado.zonaId, posicao,
						EntidadeRenderizada.RAIO_PADRAO_NPC));
			}
		}
		return lista;
	}

	/** Raio de acerto (mundo) do anel: o raio pintado mais meia espessura do traço. */
	private static double raioAcertoAnelMundo(double raioMundo, double zoom) {
		if (zoom <= 0) {
			return raioMundo;
		}
		return raioMundo + espessuraAnelPx(zoom) / (2.0 * zoom);
	}

	/** Espessura total pintada do anel (traço colorido + contorno de contraste) em pixels. */
	private static double espessuraAnelPx(double zoom) {
		return Math.max(2.5, 3.2 * zoom) + 2.6;
	}

	private Ponto2D ancoraEntidade(Map<String, EstadoEntidade> estados, String id) {
		if (id == null) {
			return null;
		}
		EstadoEntidade estado = estados.get(id);
		if (estado == null) {
			return null;
		}
		Ponto2D mundo = posicoesRenderizadas(agoraNanos()).get(chaveEntidade(estado.tipo, id));
		if (mundo == null) {
			return null;
		}
		sincronizarViewport();
		return camera.mundoParaTela(mundo);
	}

	private void sincronizarViewport() {
		int largura = Math.max(0, getWidth());
		int altura = Math.max(0, getHeight());
		if (camera.viewportLargura() != largura || camera.viewportAltura() != altura) {
			camera.redimensionar(largura, altura);
		}
	}

	private long agoraNanos() {
		return relogioNanos.getAsLong();
	}

	private void iniciarTimerSePossivel() {
		if (!timerAutomatico || timerAnimacao == null || !isDisplayable()) {
			return;
		}
		if (!timerAnimacao.isRunning()) {
			timerAnimacao.start();
		}
	}

	private void pararTimer() {
		if (timerAnimacao != null && timerAnimacao.isRunning()) {
			timerAnimacao.stop();
		}
	}

	private static boolean mesmoPonto(Ponto2D a, Ponto2D b) {
		if (a == null || b == null) {
			return a == b;
		}
		return Math.hypot(a.x() - b.x(), a.y() - b.y()) <= EPS;
	}

	private String nomeJogador(String id) {
		if (id == null) {
			return "";
		}
		String nome = nomesJogadores.get(id);
		return nome == null || nome.isBlank() ? id : nome;
	}

	private String nomeZona(String zonaId) {
		if (zonaId == null) {
			return "";
		}
		return mapa.zona(zonaId).map(ZonaMapa::nome).orElse(zonaId);
	}

	private String nomePorto(String portoId) {
		if (portoId == null) {
			return "";
		}
		ZonaMapa zona = mapa.portosPorId().get(portoId);
		if (zona == null || zona.porto().isBlank()) {
			return portoId;
		}
		return zona.porto().replace("\\n", " ").replaceAll("\\s+", " ").trim();
	}

	/**
	 * Decide se o rótulo do porto deve ser desenhado na visão pública. Quando o
	 * nome do porto é equivalente ao nome da zona (ignorando caixa, acentos e
	 * espaços, como em Tortuga ou "Santo Domingo" vs. "Santo \n Domingo"), o
	 * rótulo da zona já identifica o local e o rótulo do porto seria duplicado/
	 * sobreposto; nesse caso apenas o rótulo da zona é mantido.
	 *
	 * @param nomePorto nome exibido do porto (pode ser nulo/vazio)
	 * @param nomeZona nome exibido da zona dona do porto (pode ser nulo/vazio)
	 * @return {@code true} se o porto tem nome próprio distinto do da zona
	 */
	static boolean rotuloPortoDeveSerDesenhado(String nomePorto, String nomeZona) {
		String porto = normalizarRotulo(nomePorto);
		String zona = normalizarRotulo(nomeZona);
		if (porto.isEmpty()) {
			return false;
		}
		return !porto.equals(zona);
	}

	private static String normalizarRotulo(String texto) {
		if (texto == null) {
			return "";
		}
		String semQuebraEscapada = texto.replace("\\n", " ");
		String semAcento = Normalizer.normalize(semQuebraEscapada, Normalizer.Form.NFD)
				.replaceAll("\\p{M}", "");
		return semAcento.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
	}

	private Nacao nacaoPorto(String portoId) {
		ZonaMapa zona = portoId == null ? null : mapa.portosPorId().get(portoId);
		return zona == null ? Nacao.DESCONHECIDA : zona.nacao();
	}

	private static TipoNavio parseTipoNavio(String texto) {
		if (texto == null || texto.isBlank()) {
			return TipoNavio.DESCONHECIDO;
		}
		try {
			return TipoNavio.valueOf(texto.trim().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			return TipoNavio.DESCONHECIDO;
		}
	}

	private static Nacao parseNacao(String texto) {
		if (texto == null || texto.isBlank()) {
			return Nacao.DESCONHECIDA;
		}
		try {
			return Nacao.valueOf(texto.trim().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			return Nacao.DESCONHECIDA;
		}
	}

	/**
	 * Cor do anel de um navio de jogador: J1 vermelho, J2 verde, J3 amarelo,
	 * J4 azul (paleta do requisito); para outros ids usa a posição em
	 * {@code ordemJogadores} e, por fim, o número extraído do id.
	 */
	static Color corAnelNavio(String jogadorId, List<String> ordemJogadores) {
		if (jogadorId != null && !jogadorId.isBlank()) {
			String id = jogadorId.trim().toUpperCase(Locale.ROOT);
			if (id.equals("J1")) {
				return COR_ANEL_J1;
			}
			if (id.equals("J2")) {
				return COR_ANEL_J2;
			}
			if (id.equals("J3")) {
				return COR_ANEL_J3;
			}
			if (id.equals("J4")) {
				return COR_ANEL_J4;
			}
			if (ordemJogadores != null) {
				int indice = ordemJogadores.indexOf(jogadorId);
				if (indice >= 0) {
					return PALETA_ANEL_BARCOS[indice % PALETA_ANEL_BARCOS.length];
				}
			}
			int numero = extrairNumero(jogadorId);
			if (numero >= 1) {
				return PALETA_ANEL_BARCOS[(numero - 1) % PALETA_ANEL_BARCOS.length];
			}
		}
		return COR_ANEL_J1;
	}

	private static int extrairNumero(String texto) {
		int valor = -1;
		int atual = 0;
		boolean lendo = false;
		for (int i = 0; i < texto.length(); i++) {
			char c = texto.charAt(i);
			if (Character.isDigit(c)) {
				lendo = true;
				atual = Math.min(100000, atual * 10 + (c - '0'));
			} else if (lendo) {
				valor = atual;
				break;
			}
		}
		if (lendo) {
			valor = atual;
		}
		return valor;
	}

	/** NPC pirata: preto; NPC não pirata: branco. */
	static Color corAnelNpc(boolean pirata) {
		return pirata ? COR_ANEL_NPC_PIRATA : COR_ANEL_NPC_NAO_PIRATA;
	}

	/**
	 * Contraste externo do anel: claro sobre cores escuras (ex.: pirata preto) e
	 * escuro sobre cores claras (ex.: NPC branco ou cores vivas de jogador).
	 */
	static Color corContrasteAnel(Color cor) {
		if (cor == null) {
			return new Color(8, 16, 24, 225);
		}
		double luminancia = (0.299 * cor.getRed() + 0.587 * cor.getGreen() + 0.114 * cor.getBlue()) / 255.0;
		return luminancia < 0.35 ? new Color(245, 247, 250, 235) : new Color(8, 16, 24, 225);
	}

	private static Color corNacao(Nacao nacao) {
		if (nacao == null) {
			return new Color(120, 120, 120);
		}
		return switch (nacao) {
			case ESPANHA -> new Color(186, 34, 38);
			case INGLATERRA -> new Color(30, 58, 138);
			case FRANCA -> new Color(36, 98, 176);
			case HOLANDA -> new Color(224, 122, 24);
			case DESCONHECIDA -> new Color(120, 120, 120);
		};
	}

	private Image imagemCache(String chave, Supplier<Optional<Image>> carregador) {
		if (imagensPreCarregadas) {
			Optional<Image> carregada = cacheArtes.get(chave);
			return carregada == null ? null : carregada.orElse(null);
		}
		Optional<Image> existente = cacheArtes.get(chave);
		if (existente == null) {
			try {
				Optional<Image> obtido = carregador.get();
				existente = (obtido == null || obtido.isEmpty() || obtido.get() == null)
						? Optional.empty() : obtido;
			} catch (RuntimeException e) {
				existente = Optional.empty();
			}
			cacheArtes.put(chave, existente);
		}
		return existente.orElse(null);
	}

	/**
	 * Pré-carrega, fora da EDT e sem tocar Swing, todas as imagens usadas pelo
	 * painel: mapa-base, portos {@code P01..P16}, sprites de jogador (todos os
	 * {@link TipoNavio}, 8 direções) e sprites NPC/pirata (todos os tipos, 8
	 * direções, todas as {@link Nacao} e {@code pirata} verdadeiro/falso). O mapa
	 * devolvido é imutável, chaveado pelas chaves internas do cache do painel e
	 * pode ser passado ao construtor
	 * {@link #TabuleiroIsometricoPanel(LayoutIsometrico, MapaCatalogo, FornecedorArtes, Map)}.
	 * Chamadas que falharem ou devolverem vazio são simplesmente omitidas (o
	 * painel usa fallback Java2D para chaves ausentes).
	 *
	 * @param layout layout isométrico validado (não nulo)
	 * @param mapa catálogo do mapa (não nulo)
	 * @param artes fornecedor de artes (não nulo)
	 * @return mapa imutável chave interna → imagem (nunca nulo)
	 */
	public static Map<String, Image> precarregarImagens(LayoutIsometrico layout, MapaCatalogo mapa,
			FornecedorArtes artes) {
		Objects.requireNonNull(layout, "layout isométrico é obrigatório");
		Objects.requireNonNull(mapa, "mapa do catálogo é obrigatório");
		Objects.requireNonNull(artes, "fornecedor de artes é obrigatório");
		Map<String, Image> imagens = new LinkedHashMap<>();
		carregarImagemPreCarregada(imagens, chaveMapaBase(),
				() -> artes.imagem(FornecedorArtes.CHAVE_MAPA_BASE));
		Map<String, ZonaMapa> portos = mapa.portosPorId();
		for (PortoIsometrico porto : layout.portos()) {
			ZonaMapa zona = portos.get(porto.id());
			Nacao nacao = zona == null ? Nacao.DESCONHECIDA : zona.nacao();
			carregarImagemPreCarregada(imagens, chavePorto(porto.id(), nacao),
					() -> artes.porto(porto.id(), nacao));
		}
		for (TipoNavio tipo : TipoNavio.values()) {
			for (int direcao = 0; direcao < 8; direcao++) {
				int dir = direcao;
				carregarImagemPreCarregada(imagens, chaveEmbarcacaoJogador(tipo, dir),
						() -> artes.embarcacaoJogador(tipo, dir));
				for (Nacao nacao : Nacao.values()) {
					for (boolean pirata : new boolean[] { false, true }) {
						carregarImagemPreCarregada(imagens, chaveEmbarcacaoNpc(tipo, dir, nacao, pirata),
								() -> artes.embarcacaoNpc(tipo, dir, nacao, pirata));
					}
				}
			}
		}
		for (Nacao nacao : NACOES_MERCADOR) {
			carregarImagemPreCarregada(imagens, chaveMercador(nacao),
					() -> artes.mercador(nacao));
		}
		carregarImagemPreCarregada(imagens, chaveNaufragio(), () -> artes.naufragio());
		carregarImagemPreCarregada(imagens, chaveCaixasCarga(), () -> artes.caixasCarga());
		return Collections.unmodifiableMap(imagens);
	}

	private static void carregarImagemPreCarregada(Map<String, Image> destino, String chave,
			Supplier<Optional<Image>> carregador) {
		try {
			Optional<Image> obtido = carregador.get();
			if (obtido != null && obtido.isPresent() && obtido.get() != null) {
				destino.put(chave, obtido.get());
			}
		} catch (RuntimeException ignorada) {
			// Imagem ausente/falha de arte fica fora do cache e usa fallback Java2D.
		}
	}

	private static String chaveMapaBase() {
		return "chave:" + FornecedorArtes.CHAVE_MAPA_BASE;
	}

	private static String chavePorto(String portoId, Nacao nacao) {
		return "porto:" + portoId + ":" + nacao.name();
	}

	private static String chaveEmbarcacaoJogador(TipoNavio tipo, int direcao) {
		return "embJogador:" + tipo.name() + ":" + direcao;
	}

	private static String chaveEmbarcacaoNpc(TipoNavio tipo, int direcao, Nacao nacao, boolean pirata) {
		return "embNpc:" + tipo.name() + ":" + direcao + ":" + nacao.name() + ":" + pirata;
	}

	private static String chaveMercador(Nacao nacao) {
		return "mercador:" + (nacao == null ? Nacao.DESCONHECIDA : nacao).name();
	}

	private static String chaveNaufragio() {
		return CHAVE_NAUFRAGIO;
	}

	private static String chaveCaixasCarga() {
		return CHAVE_CAIXAS_CARGA;
	}

	private static Ponto2D pivoPadrao(int largura, int altura) {
		return new Ponto2D(largura / 2.0, Math.max(0.0, altura - 16.0));
	}

	private static double limitarPivo(double valor, int dimensao) {
		if (!Double.isFinite(valor)) {
			return dimensao / 2.0;
		}
		return Math.max(0.0, Math.min(dimensao, valor));
	}

	private Ponto2D pivoPorto(String portoId, Nacao nacao, int largura, int altura) {
		if (imagensPreCarregadas || artes == null) {
			return pivoPadrao(largura, altura);
		}
		try {
			Ponto2D pivo = artes.pivoPorto(portoId, nacao, largura, altura);
			return pivo == null ? pivoPadrao(largura, altura) : pivo;
		} catch (RuntimeException e) {
			return pivoPadrao(largura, altura);
		}
	}

	private Ponto2D pivoEmbarcacaoJogador(EstadoEntidade estado, int direcao, int largura, int altura) {
		if (imagensPreCarregadas || artes == null) {
			return pivoPadrao(largura, altura);
		}
		try {
			Ponto2D pivo = artes.pivoEmbarcacaoJogador(estado.tipoNavio, direcao, largura, altura);
			return pivo == null ? pivoPadrao(largura, altura) : pivo;
		} catch (RuntimeException e) {
			return pivoPadrao(largura, altura);
		}
	}

	private Ponto2D pivoEmbarcacaoNpc(EstadoEntidade estado, int direcao, int largura, int altura) {
		if (imagensPreCarregadas || artes == null) {
			return pivoPadrao(largura, altura);
		}
		try {
			Ponto2D pivo = artes.pivoEmbarcacaoNpc(estado.tipoNavio, direcao, estado.nacao, estado.pirata,
					largura, altura);
			return pivo == null ? pivoPadrao(largura, altura) : pivo;
		} catch (RuntimeException e) {
			return pivoPadrao(largura, altura);
		}
	}

	/** Acesso de leitura aos nomes de jogadores usados nos rótulos (cópia imutável). */
	public Map<String, String> nomesJogadores() {
		return Map.copyOf(nomesJogadores);
	}

	/** Acesso de leitura às atividades de porto recebidas na última visão. */
	public Set<String> atividadesPortoUtilizadas() {
		return atividadesPortoUtilizadas;
	}

	/** Visão privada recebida na última atualização (cópia), usada apenas pelo painel. */
	public ObjetoApresentacao visaoPrivada() {
		return visaoPrivada;
	}

	// ------------------------------------------------------------------ tipos internos

	private record DadosNavioBruto(String id, String zona, String porto, String tipo) {
	}

	private record DadosEntidade(String id, TipoAlvo tipo, String zonaId, String nome, TipoNavio tipoNavio,
			Nacao nacao, boolean pirata, Ponto2D alvoMundo, String portoAtracado) {
	}

	private record DesenhoEntidade(EstadoEntidade estado, Ponto2D tela) {
	}

	private static final class EstadoEntidade {
		final String id;
		final TipoAlvo tipo;
		String zonaId;
		String nome;
		TipoNavio tipoNavio;
		Nacao nacao;
		boolean pirata;
		Ponto2D posicaoAtual;
		Ponto2D alvoMundo;
		Animacao animacao;
		String portoAtracado;
		/** Último rumo conhecido (0 = Norte, sentido horário); vale enquanto o barco se desloca. */
		int direcao = DIRECAO_BARCO_ESQUERDA;

		EstadoEntidade(DadosEntidade dado) {
			this.id = dado.id();
			this.tipo = dado.tipo();
			atualizarDados(dado);
		}

		void atualizarDados(DadosEntidade dado) {
			this.zonaId = dado.zonaId();
			this.nome = dado.nome();
			this.tipoNavio = dado.tipoNavio();
			this.nacao = dado.nacao();
			this.pirata = dado.pirata();
			this.portoAtracado = dado.portoAtracado();
		}

		Ponto2D posicaoBruta(long agora) {
			if (animacao != null) {
				return animacao.posicaoEm(agora);
			}
			return posicaoAtual == null ? alvoMundo : posicaoAtual;
		}

		/**
		 * Porto que deixa de ser obstáculo para esta entidade: o porto onde está
		 * atracada (o casco encosta nele) ou aquele de onde está saindo enquanto a
		 * animação de saída não termina.
		 */
		String portoIgnorado(long agora) {
			if (portoAtracado != null) {
				return portoAtracado;
			}
			if (animacao != null && !animacao.terminadaEm(agora)) {
				return animacao.portoOrigem();
			}
			return null;
		}

		/** Escala do sprite/anel: navio atracado é 40% menor que em alto-mar. */
		double escala() {
			return escalaEntidade(tipo, portoAtracado);
		}

		/**
		 * Direção do sprite no instante informado: em deslocamento o barco encara o
		 * lado para onde está indo; parado, o navio atracado fica virado para a
		 * esquerda e os demais mantêm o último rumo.
		 */
		int direcaoExibida(long agora) {
			if (animacao != null && !animacao.terminadaEm(agora)) {
				return direcao;
			}
			return tipo == TipoAlvo.NAVIO && portoAtracado != null ? DIRECAO_BARCO_ESQUERDA : direcao;
		}
	}

	/**
	 * Direção isométrica (0 = Norte, 2 = Leste, 4 = Sul, 6 = Oeste) do
	 * deslocamento {@code origem -> destino} em coordenadas de mundo (Y cresce
	 * para baixo, como na tela). Deslocamento nulo ou desprezível preserva
	 * {@code direcaoAtual}.
	 */
	static int direcaoDoDeslocamento(Ponto2D origem, Ponto2D destino, int direcaoAtual) {
		int atual = Math.floorMod(direcaoAtual, 8);
		if (origem == null || destino == null) {
			return atual;
		}
		double dx = destino.x() - origem.x();
		double dy = destino.y() - origem.y();
		if (!Double.isFinite(dx) || !Double.isFinite(dy)
				|| Math.hypot(dx, dy) < DESLOCAMENTO_MINIMO_DIRECAO) {
			return atual;
		}
		double octante = Math.atan2(dx, -dy) / (Math.PI / 4.0);
		return Math.floorMod((int) Math.round(octante), 8);
	}

	/** Escala de desenho/colisão da entidade (navio atracado encolhe 40%). */
	private static double escalaEntidade(TipoAlvo tipo, String portoAtracado) {
		return tipo == TipoAlvo.NAVIO && portoAtracado != null ? ESCALA_NAVIO_ATRACADO : 1.0;
	}

	/** Retângulo em coordenadas de mundo usado no resolvedor e nos testes de não sobreposição. */
	record RetanguloRenderizado(double minX, double minY, double maxX, double maxY) {

		boolean intersecta(RetanguloRenderizado outro) {
			return minX < outro.maxX && maxX > outro.minX && minY < outro.maxY && maxY > outro.minY;
		}
	}

	/** Elipse em pixels de tela do anel colorido de uma entidade. */
	record ElipseRenderizada(double centroX, double centroY, double raioX, double raioY) {
	}

	private enum TipoMarcador { MERCADOR, NAUFRAGIO, CAIXAS }

	private record Marcador(String chave, String zonaId, TipoMarcador tipo, Ponto2D ancoraPreferencial,
			Nacao nacao) {
	}

	private record DadosPosicao(TipoAlvo tipo, Ponto2D posicao, String portoAtracado, double escala) {

		RetanguloRenderizado retangulo(Ponto2D ponto) {
			return retanguloEntidade(tipo, ponto, escala);
		}
	}

	private record Animacao(Ponto2D origem, Ponto2D destino, long inicioNanos, long duracaoNanos,
			String portoOrigem) {

		Ponto2D posicaoEm(long agora) {
			double progresso = duracaoNanos <= 0 ? 1.0
					: (agora - inicioNanos) / (double) duracaoNanos;
			double limitado = Math.max(0.0, Math.min(1.0, progresso));
			double suave = limitado < 0.5
					? 2.0 * limitado * limitado
					: 1.0 - Math.pow(-2.0 * limitado + 2.0, 2.0) / 2.0;
			return origem.interpolar(destino, suave);
		}

		boolean terminadaEm(long agora) {
			return agora - inicioNanos >= duracaoNanos;
		}
	}
}
