package com.dsg.nexusmod.mermar;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.mermar.apresentacao.ModeloItemZona;
import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.TextoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.MapaCatalogo;
import com.dsg.nexusmod.mermar.dominio.Tabuleiro;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoModificacao;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Tabuleiro do Mermar pintado em Java2D com a visão pública autorizada pelo
 * servidor: zonas, adjacências placeholder, portos, demanda/modificação,
 * navios públicos em porto ou no mar e NPCs nas zonas. A camada estática é
 * cacheada em {@link BufferedImage}; os NPCs, os navios e o aviso de mapa
 * placeholder são redesenhados conforme a visão recebida.
 */
public class TabuleiroPanel extends JPanel implements SuperficieTabuleiro {

	private static final long serialVersionUID = 1L;

	static final int QUADROS_POR_SEGUNDO = 30;
	private static final int INTERVALO_MS = 1000 / QUADROS_POR_SEGUNDO;
	private static final double VELOCIDADE_NORMALIZADA_POR_SEGUNDO = 0.35;
	private static final double PASSO_POR_QUADRO = VELOCIDADE_NORMALIZADA_POR_SEGUNDO / QUADROS_POR_SEGUNDO;
	private static final int TOTAL_ZONAS = 17;
	private static final int IMAGEM_LARGURA = 1024;
	private static final int IMAGEM_ALTURA = 1024;
	private static final String RECURSO_ARTE = "mermar/arte/arte_tabuleiro.jpeg";
	private static final double TRANSPARENCIA_PADRAO = 0.75;
	// Dimensões máximas do sprite do navio em múltiplos da escala s.
	private static final double LARGURA_MAXIMA_SPRITE = 3.0;
	private static final double ALTURA_MAXIMA_SPRITE = 2.5;
	// Reduz em 40% o token do navio do jogador (fundo, contorno e sprite).
	private static final double ESCALA_TOKEN_NAVIO = 0.6;
	// Ponto de atracação na imagem do porto como fração da altura (0 = topo,
	// 0.5 = centro). A bandeira ocupa o topo do sprite, então o centro visual
	// da ilha fica abaixo do meio da imagem.
	private static final double FRACAO_ANCORA_PORTO = 0.8;
	private static final double DISTANCIA_MINIMA_NAVIOS = 2.4;
	private static final double DISTANCIA_MINIMA_NPCS = 2.8;
	// Caixa mínima do token do jogador (o círculo de fundo e o anel têm 3,4s de
	// diâmetro) e folga mínima entre caixas: nenhum sprite de barco pode
	// sobrepor outro, seja de jogador ou de NPC.
	private static final double CAIXA_TOKEN_NAVIO = 3.4;
	private static final double ESPACO_MINIMO_BARCOS = 2.0;
	private static final int ITERACOES_SEPARACAO_BARCOS = 200;
	private static final Logger LOG = LoggerFactory.getLogger(TabuleiroPanel.class);

	// Ponto no mapa (normalizado 0..1) e marcador do porto alinhados à imagem
	// arte_tabuleiro.jpeg. O mapa.xml pode sobrescrever posição e
	// transparência da bola com o nome de cada zona pela visão pública.
	private record LayoutZona(String id, String nome, double x, double y, double[] porto, double transparencia) {
	}

	private static final List<LayoutZona> LAYOUT_ZONAS = List.of(
			layout("Z01", "Nassau", 370, 235, 300, 275),
			layout("Z02", "Havana", 110, 360, 127, 303),
			layout("Z03", "Old Providence", 135, 615, 166, 652),
			layout("Z04", "Tortuga", 430, 375, 478, 420),
			layout("Z05", "Petite Goave", 395, 545, 462, 506),
			layout("Z06", "Basse-Terre", 805, 610, 839, 565),
			layout("Z07", "Santo Domingo", 575, 450, 576, 497),
			layout("Z08", "San Juan", 695, 400, 702, 473),
			layout("Z09", "Port Royal", 215, 550, 292, 517),
			layout("Z10", "Cartagena", 350, 685, 348, 739),
			layout("Z11", "Caracas", 650, 665, 690, 728),
			layout("Z12", "Curaçao", 585, 655, 601, 691),
			layout("Z13", "St. Maarten", 825, 420, 840, 478),
			layout("Z14", "Bridgetown", 950, 615, 964, 663),
			layout("Z15", "St. John", 930, 380, 897, 511),
			layout("Z16", "Trinidad", 895, 780, 868, 731),
			layout("Z17", "Mar do Caribe", 530, 630, -1, -1));

	// Percurso circular do barco decorativo seguindo adjacências reais do mapa.
	private static final List<String> ROTA_TOKEN = List.of(
			"Z02", "Z01", "Z04", "Z07", "Z08", "Z13", "Z15", "Z14",
			"Z16", "Z11", "Z12", "Z10", "Z03", "Z09");

	private static final double[][] CENTROS_ZONAS = LAYOUT_ZONAS.stream()
			.map(zona -> new double[] { zona.x(), zona.y() })
			.toArray(double[][]::new);

	private static LayoutZona layout(String id, String nome, int x, int y, int portoX, int portoY) {
		double[] porto = portoX < 0 || portoY < 0 ? null
				: new double[] { portoX / (double) IMAGEM_LARGURA, portoY / (double) IMAGEM_ALTURA };
		return new LayoutZona(id, nome, x / (double) IMAGEM_LARGURA, y / (double) IMAGEM_ALTURA, porto,
				TRANSPARENCIA_PADRAO);
	}

	private static String normalizarNome(String valor) {
		if (valor == null) {
			return "";
		}
		String semAcento = Normalizer.normalize(valor, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		return semAcento.trim().toLowerCase(Locale.ROOT);
	}

	private static LayoutZona localizarLayout(String zonaId, String nome) {
		if (zonaId != null && !zonaId.isBlank()) {
			for (LayoutZona zona : LAYOUT_ZONAS) {
				if (zona.id().equalsIgnoreCase(zonaId.trim())) {
					return zona;
				}
			}
		}
		if (nome != null && !nome.isBlank()) {
			String alvo = normalizarNome(nome);
			for (LayoutZona zona : LAYOUT_ZONAS) {
				if (normalizarNome(zona.nome()).equals(alvo)) {
					return zona;
				}
			}
		}
		return null;
	}

	private record AreaImagem(int x, int y, int largura, int altura) {

		double px(double normalizadoX) {
			return x + normalizadoX * largura;
		}

		double py(double normalizadoY) {
			return y + normalizadoY * altura;
		}
	}

	private static AreaImagem areaImagem(int largura, int altura) {
		// Escala "cover": a arte preenche todo o painel preservando a proporção,
		// com o excedente cortado igualmente nas bordas.
		double escala = Math.max(largura / (double) IMAGEM_LARGURA, altura / (double) IMAGEM_ALTURA);
		int larguraArte = Math.max(1, (int) Math.round(IMAGEM_LARGURA * escala));
		int alturaArte = Math.max(1, (int) Math.round(IMAGEM_ALTURA * escala));
		return new AreaImagem((largura - larguraArte) / 2, (altura - alturaArte) / 2, larguraArte, alturaArte);
	}

	private static final Color COR_MAR_TOPO = new Color(0x0E2A3D);
	private static final Color COR_MAR_BASE = new Color(0x07131E);
	private static final Color COR_ONDA = new Color(255, 255, 255, 14);
	private static final Color COR_ZONA_A = new Color(0x1F4E66);
	private static final Color COR_ZONA_B = new Color(0x235B72);
	private static final Color COR_ZONA_BORDA = new Color(0x7FD3EF);
	private static final Color COR_TEXTO = new Color(0xE6F4FA);

	private static final List<String> ZONAS_PADRAO = List.of(
			"Z01", "Z02", "Z03", "Z04", "Z05", "Z06", "Z07", "Z08", "Z09",
			"Z10", "Z11", "Z12", "Z13", "Z14", "Z15", "Z16", "Z17");
	private static final List<String> PORTOS_PADRAO = List.of(
			"P01", "P02", "P03", "P04", "P05", "P06", "P07", "P08",
			"P09", "P10", "P11", "P12", "P13", "P14", "P15", "P16");
	// Cores das embarcações na mesma ordem das linhas de mermar/arte/barcos.jpeg.
	private static final Color[] CORES_JOGADORES = {
			new Color(0xE27D7D), new Color(0x6FC3DF), new Color(0xE0B45C), new Color(0x7DD99A) };
	private static final int ALFA_FUNDO_NAVIO = 114;

	private final Timer timer;
	private final List<SegmentoRota> segmentosRota;
	private final double perimetroRota;
	private final List<ZonaRender> zonasRender = new ArrayList<>();
	private final List<PortoRender> portosRender = new ArrayList<>();
	private final List<NavioRender> naviosRender = new ArrayList<>();
	private final List<NpcRender> npcsRender = new ArrayList<>();
	private List<String> jogadoresOrdem = List.of();
	private final MenuAcoesFlutuante menuAcoes = new MenuAcoesFlutuante();
	private MenuAcoesFlutuante.Ouvinte ouvinteMenuAcoes;
	private Consumer<AjudaContextual.FocoMenu> ouvinteFocoAjuda;
	private final MenuZonaFlutuante menuZona = new MenuZonaFlutuante();
	private final BarraAcoesJogador barra = new BarraAcoesJogador();
	private boolean barraAcoesAtiva;
	private boolean barraVisivel;
	private MenuAcoesFlutuante.Contexto contextoBarra = MenuAcoesFlutuante.Contexto.vazio();
	private Set<String> zonasDestacadas = Set.of();
	private ObjetoApresentacao ultimaVisaoPublica = ObjetoApresentacao.empty();
	private ObjetoApresentacao ultimaVisaoPrivada = ObjetoApresentacao.empty();
	private Map<String, String> nomesJogadores = Map.of();
	private Set<String> alvosRastreadosTurno = Set.of();
	private Set<String> atividadesPortoUtilizadas = Set.of();
	private ObjetoApresentacao rumorAtivo = ObjetoApresentacao.empty();
	private ObjetoApresentacao missaoAtiva = ObjetoApresentacao.empty();
	private String npcMissaoAtivaId = "";
	private ObjetoApresentacao decisaoPendente = ObjetoApresentacao.empty();
	private String decisaoAnteriorId = "";
	private boolean tripulacaoDisponivel;
	private boolean temMercadoriaParaVender;
	private int tripulacaoAtual;
	private int capacidadeTripulacao;
	private Catalogo catalogo;
	private ContextoMenuTabuleiro menuTabuleiro;
	private ContextoMenuTabuleiro.Estado estadoMenu = ContextoMenuTabuleiro.Estado.vazio();
	private String meuJogadorId = "";
	private boolean partidaEncerrada;
	private String jogadorAtivo = "";
	private int acoesRestantes;
	private boolean modoTeste;
	private boolean sessaoPortoAtiva;
	private boolean podeEnterrarOuro = true;
	private boolean podeDeclararVitoria;
	private String motivoEnterrarOuro = "";
	private String aguardandoJogador = "";
	private AnimacaoDeslocamento animacaoNavio;
	private final Map<String, AnimacaoDeslocamento> animacoesNavios = new HashMap<>();
	private final Map<String, AnimacaoDeslocamento> animacoesNpcs = new HashMap<>();
	private Runnable aoTerminarMovimento;
	private boolean movimentoEmAndamento;

	private record AnimacaoDeslocamento(double origemX, double origemY, long inicio) {
	}

	private record PosicaoAnterior(String chavePosicao, double x, double y) {
	}

	private static final long DURACAO_MOVIMENTO_NS = 900_000_000L;

	private double distanciaPercorrida;
	private BufferedImage cacheMapa;
	private int cacheLargura;
	private int cacheAltura;
	private BufferedImage imagemFundo;
	private boolean imagemFundoCarregada;
	private boolean mapaPlaceholder = true;
	private String avisoMapa = Tabuleiro.AVISO_MAPA_PLACEHOLDER;

	private record SegmentoRota(double ax, double ay, double dx, double dy, double comprimento) {
	}

	record PosicaoRota(double x, double y, double dx, double dy) {
	}

	record ZonaRender(String id, String nome, List<String> adjacentes, boolean possuiPorto, boolean placeholder,
			Double x, Double y, Double portoX, Double portoY, double transparencia,
			String efeitoLocal, boolean efeitoConfirmado) {

		ZonaRender(String id, String nome, List<String> adjacentes, boolean possuiPorto, boolean placeholder,
				Double x, Double y, Double portoX, Double portoY, double transparencia) {
			this(id, nome, adjacentes, possuiPorto, placeholder, x, y, portoX, portoY, transparencia, "", false);
		}
	}

	record PortoRender(String id, String nome, String zona, String nacionalidade, boolean placeholder,
			boolean demandaRevelada, String demandaTexto, boolean modificacaoRevelada, String modificacaoTexto) {
	}

	record NavioRender(String jogador, String zona, String porto, String local, String tipo, boolean proprio) {
	}

	record NpcRender(String id, String capitao, String categoria, String nacao, String embarcacao,
			String embarcacaoRotulo, String zona, boolean placeholder, ObjetoApresentacao danos) {
	}

	public TabuleiroPanel() {
		if (CENTROS_ZONAS.length != TOTAL_ZONAS) {
			throw new IllegalStateException("O mapa placeholder deve ter " + TOTAL_ZONAS + " zonas");
		}
		setDoubleBuffered(true);
		setOpaque(true);
		setBackground(COR_MAR_BASE);
		setPreferredSize(new Dimension(900, 757));
		menuAcoes.definirAoMudar(this::repaint);
		menuAcoes.definirAoMudarFocoAjuda(foco -> {
			repaint();
			if (ouvinteFocoAjuda != null) {
				ouvinteFocoAjuda.accept(foco);
			}
		});

		segmentosRota = new ArrayList<>(ROTA_TOKEN.size());
		double perimetro = 0;
		for (int i = 0; i < ROTA_TOKEN.size(); i++) {
			LayoutZona a = localizarLayout(ROTA_TOKEN.get(i), null);
			LayoutZona b = localizarLayout(ROTA_TOKEN.get((i + 1) % ROTA_TOKEN.size()), null);
			if (a == null || b == null) {
				continue;
			}
			double dx = b.x() - a.x();
			double dy = b.y() - a.y();
			double comprimento = Math.hypot(dx, dy);
			segmentosRota.add(new SegmentoRota(a.x(), a.y(), dx, dy, comprimento));
			perimetro += comprimento;
		}
		perimetroRota = perimetro <= 0 ? 1 : perimetro;

		timer = new Timer(INTERVALO_MS, e -> avancarQuadro());
		timer.setCoalesce(true);
		MouseAdapter interacao = new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				receberClique(e.getX(), e.getY(), SwingUtilities.isLeftMouseButton(e));
			}

			@Override
			public void mouseMoved(MouseEvent e) {
				receberHover(e.getX(), e.getY());
			}

			@Override
			public void mouseWheelMoved(MouseWheelEvent e) {
				receberRoda(e.getX(), e.getY(), e.getWheelRotation());
			}

			@Override
			public void mouseExited(MouseEvent e) {
				receberSaidaMouse();
			}
		};
		addMouseListener(interacao);
		addMouseMotionListener(interacao);
		addMouseWheelListener(interacao);
		inicializarMapaPadrao();
		menuTabuleiro = new ContextoMenuTabuleiro(catalogo,
				zona -> rotuloZona(zona.id(), zona.nome(), indiceDaZona(zona.id())),
				porto -> rotuloPorto(porto.id(), porto.nome(), porto.zona()));
		barra.definirCatalogo(catalogo);
		atualizarEstadoMenu();
	}

	@Override
	public void definirOuvinteMenuAcoes(MenuAcoesFlutuante.Ouvinte ouvinte) {
		this.ouvinteMenuAcoes = ouvinte;
	}

	@Override
	public void definirOuvinteFocoAjuda(Consumer<AjudaContextual.FocoMenu> ouvinte) {
		this.ouvinteFocoAjuda = ouvinte;
	}

	@Override
	public void fecharMenuAcoes() {
		if (menuAcoes.isAberto()) {
			menuAcoes.fechar();
			repaint();
		}
	}

	@Override
	public void fecharMenuZona() {
		if (menuZona.isAberto()) {
			menuZona.fechar();
			repaint();
		}
	}

	@Override
	public void definirBarraAcoesAtiva(boolean ativa) {
		barraAcoesAtiva = ativa;
		if (ativa) {
			menuAcoes.fechar();
		} else {
			barra.limpar();
			zonasDestacadas = Set.of();
		}
		atualizarBarra();
		repaint();
	}

	@Override
	public boolean barraAcoesAtiva() {
		return barraAcoesAtiva;
	}

	MenuAcoesFlutuante menuAcoes() {
		return menuAcoes;
	}

	MenuZonaFlutuante menuZona() {
		return menuZona;
	}

	@Override
	public JComponent componente() {
		return this;
	}

	@Override
	public void iniciarAnimacao() {
		if (!timer.isRunning()) {
			timer.start();
		}
	}

	@Override
	public void pararAnimacao() {
		if (timer.isRunning()) {
			timer.stop();
		}
	}

	public boolean isAnimando() {
		return timer.isRunning();
	}

	@Override
	public void liberarRecursos() {
		pararAnimacao();
		cacheMapa = null;
		cacheLargura = 0;
		cacheAltura = 0;
		barra.limpar();
	}

	void avancarQuadro() {
		distanciaPercorrida = (distanciaPercorrida + PASSO_POR_QUADRO) % perimetroRota;
		long agora = System.nanoTime();
		if (animacaoNavio != null && agora - animacaoNavio.inicio() >= DURACAO_MOVIMENTO_NS) {
			animacaoNavio = null;
			Runnable concluido = aoTerminarMovimento;
			aoTerminarMovimento = null;
			if (concluido != null) {
				concluido.run();
			}
		}
		animacoesNavios.values().removeIf(animacao -> agora - animacao.inicio() >= DURACAO_MOVIMENTO_NS);
		animacoesNpcs.values().removeIf(animacao -> agora - animacao.inicio() >= DURACAO_MOVIMENTO_NS);
		repaint();
	}

	private static double progressoAnimacao(AnimacaoDeslocamento animacao) {
		return Math.max(0, Math.min(1,
				(System.nanoTime() - animacao.inicio()) / (double) DURACAO_MOVIMENTO_NS));
	}

	private Map<String, PosicaoAnterior> posicoesAnterioresNavios(LayoutBarcosTela layoutAnterior, int largura,
			int altura) {
		if (layoutAnterior == null) {
			return Map.of();
		}
		Map<String, PosicaoAnterior> posicoes = new HashMap<>();
		for (NavioTela item : layoutAnterior.navios()) {
			String jogador = item.navio().jogador();
			if (!item.posicionado() || jogador == null || jogador.isBlank()) {
				continue;
			}
			posicoes.put(jogador, new PosicaoAnterior(chavePosicaoNavio(item.navio()),
					item.px() / largura, item.py() / altura));
		}
		return posicoes;
	}

	private Map<String, PosicaoAnterior> posicoesAnterioresNpcs(LayoutBarcosTela layoutAnterior, int largura,
			int altura) {
		if (layoutAnterior == null) {
			return Map.of();
		}
		Map<String, PosicaoAnterior> posicoes = new HashMap<>();
		for (NpcTela item : layoutAnterior.npcs()) {
			String id = item.npc().id();
			if (!item.posicionado() || id == null || id.isBlank()) {
				continue;
			}
			posicoes.put(id, new PosicaoAnterior(chavePosicaoNpc(item.npc()),
					item.px() / largura, item.py() / altura));
		}
		return posicoes;
	}

	private void atualizarAnimacoesDeslocamento(Map<String, PosicaoAnterior> posicoesAnterioresNavios,
			Map<String, PosicaoAnterior> posicoesAnterioresNpcs) {
		long agora = System.nanoTime();
		Set<String> jogadoresAtuais = new HashSet<>();
		for (NavioRender navio : naviosRender) {
			String jogador = navio.jogador();
			if (navio.proprio() || jogador == null || jogador.isBlank()) {
				continue;
			}
			jogadoresAtuais.add(jogador);
			PosicaoAnterior anterior = posicoesAnterioresNavios.get(jogador);
			if (anterior == null) {
				animacoesNavios.remove(jogador);
				continue;
			}
			if (chavePosicaoNavio(navio).equals(anterior.chavePosicao())) {
				continue;
			}
			animacoesNavios.put(jogador, new AnimacaoDeslocamento(anterior.x(), anterior.y(), agora));
		}
		animacoesNavios.keySet().removeIf(jogador -> !jogadoresAtuais.contains(jogador));

		Set<String> npcsAtuais = new HashSet<>();
		for (NpcRender npc : npcsRender) {
			String id = npc.id();
			if (id == null || id.isBlank()) {
				continue;
			}
			npcsAtuais.add(id);
			PosicaoAnterior anterior = posicoesAnterioresNpcs.get(id);
			if (anterior == null) {
				animacoesNpcs.remove(id);
				continue;
			}
			if (chavePosicaoNpc(npc).equals(anterior.chavePosicao())) {
				continue;
			}
			animacoesNpcs.put(id, new AnimacaoDeslocamento(anterior.x(), anterior.y(), agora));
		}
		animacoesNpcs.keySet().removeIf(id -> !npcsAtuais.contains(id));
	}

	private static String chavePosicaoNavio(NavioRender navio) {
		return normalizarChave(navio.zona()) + "|" + normalizarChave(navio.porto()) + "|"
				+ normalizarChave(navio.local());
	}

	private static String chavePosicaoNpc(NpcRender npc) {
		return normalizarChave(npc.zona());
	}

	private static String normalizarChave(String valor) {
		return valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT);
	}

	@Override
	public void definirMovimentoEmAndamento(boolean ativo) {
		movimentoEmAndamento = ativo;
		if (ativo) {
			menuAcoes.fechar();
			menuZona.fechar();
			limparInteracaoBarra();
		} else {
			animacaoNavio = null;
			aoTerminarMovimento = null;
		}
	}

	@Override
	public boolean modoTeste() {
		return modoTeste;
	}

	@Override
	public boolean animandoMovimento() {
		return animacaoNavio != null && timer.isRunning();
	}

	@Override
	public void aoTerminarMovimento(Runnable acao) {
		if (animacaoNavio == null || !timer.isRunning()) {
			animacaoNavio = null;
			acao.run();
		} else {
			aoTerminarMovimento = acao;
		}
	}

	PosicaoRota posicaoToken() {
		double distancia = distanciaPercorrida % perimetroRota;
		for (SegmentoRota segmento : segmentosRota) {
			if (distancia <= segmento.comprimento()) {
				double t = segmento.comprimento() <= 0 ? 0 : distancia / segmento.comprimento();
				return new PosicaoRota(segmento.ax() + segmento.dx() * t, segmento.ay() + segmento.dy() * t,
						segmento.dx(), segmento.dy());
			}
			distancia -= segmento.comprimento();
		}
		SegmentoRota ultimo = segmentosRota.get(segmentosRota.size() - 1);
		return new PosicaoRota(ultimo.ax() + ultimo.dx(), ultimo.ay() + ultimo.dy(), ultimo.dx(), ultimo.dy());
	}

	static int quantidadeZonas() {
		return TOTAL_ZONAS;
	}

	static double[][] centrosZonas() {
		return CENTROS_ZONAS.clone();
	}

	private void inicializarMapaPadrao() {
		try {
			Catalogo carregado = CatalogoXml.carregar();
			this.catalogo = carregado;
			menuAcoes.definirCatalogo(carregado);
			menuZona.definirCatalogo(carregado);
			MapaCatalogo mapa = carregado.mapa();
			if (mapa != null && mapa.conferido()) {
				preencherComMapaCatalogo(mapa);
				return;
			}
		} catch (RuntimeException e) {
			LOG.debug("Mapa oficial indisponível no painel; usando topologia placeholder", e);
		}
		inicializarMapaPlaceholderPadrao();
	}

	private void preencherComMapaCatalogo(MapaCatalogo mapa) {
		zonasRender.clear();
		for (ZonaMapa zona : mapa.zonas()) {
			zonasRender.add(new ZonaRender(zona.id(), zona.nome(), zona.zonasVizinhas(), zona.possuiPorto(),
					zona.placeholder(), zona.posicaoX(), zona.posicaoY(), zona.portoX(), zona.portoY(),
					zona.transparencia(), zona.efeitoLocal(), zona.efeitoConfirmado()));
		}
		portosRender.clear();
		for (Map.Entry<String, ZonaMapa> entrada : mapa.portosPorId().entrySet()) {
			ZonaMapa zona = entrada.getValue();
			portosRender.add(new PortoRender(entrada.getKey(), zona.porto(), zona.id(), zona.nacao().name(),
					zona.placeholder(), false, "?", false, "?"));
		}
		naviosRender.clear();
		npcsRender.clear();
		mapaPlaceholder = false;
		avisoMapa = "";
		cacheMapa = null;
	}

	private void inicializarMapaPlaceholderPadrao() {
		zonasRender.clear();
		for (int i = 0; i < ZONAS_PADRAO.size(); i++) {
			String id = ZONAS_PADRAO.get(i);
			List<String> adjacentes = List.of(ZONAS_PADRAO.get((i + 1) % ZONAS_PADRAO.size()),
					ZONAS_PADRAO.get((i - 1 + ZONAS_PADRAO.size()) % ZONAS_PADRAO.size()));
			LayoutZona layout = i < LAYOUT_ZONAS.size() ? LAYOUT_ZONAS.get(i) : null;
			String nome = layout == null ? id : layout.nome();
			zonasRender.add(new ZonaRender(id, nome, adjacentes,
					i < PORTOS_PADRAO.size(), true, null, null, null, null, TRANSPARENCIA_PADRAO));
		}
		portosRender.clear();
		for (int i = 0; i < PORTOS_PADRAO.size(); i++) {
			String id = PORTOS_PADRAO.get(i);
			LayoutZona layout = i < LAYOUT_ZONAS.size() ? LAYOUT_ZONAS.get(i) : null;
			String nome = layout == null ? id : layout.nome();
			portosRender.add(new PortoRender(id, nome, ZONAS_PADRAO.get(i),
					"DESCONHECIDA", true, false, "?", false, "?"));
		}
		naviosRender.clear();
		npcsRender.clear();
		mapaPlaceholder = true;
		avisoMapa = Tabuleiro.AVISO_MAPA_PLACEHOLDER;
		cacheMapa = null;
	}

	@Override
	public void atualizarVisao(ObjetoApresentacao visaoPublica, String jogadorId,
			Map<String, String> nomesJogadores, Set<String> atividadesPortoUtilizadas,
			ObjetoApresentacao visaoPrivada) {
		atualizarVisaoPublica(visaoPublica, jogadorId, nomesJogadores, atividadesPortoUtilizadas, visaoPrivada);
	}

	/**
	 * Atualiza o tabuleiro com a visão pública autorizada pelo servidor.
	 * Nenhum dado privado é aceito ou desenhado aqui.
	 */
	public void atualizarVisaoPublica(ObjetoApresentacao visaoPublica, String jogadorId) {
		atualizarVisaoPublica(visaoPublica, jogadorId, Map.of(), Set.of());
	}

	public void atualizarVisaoPublica(ObjetoApresentacao visaoPublica, String jogadorId,
			Map<String, String> nomesJogadores) {
		atualizarVisaoPublica(visaoPublica, jogadorId, nomesJogadores, Set.of());
	}

	public void atualizarVisaoPublica(ObjetoApresentacao visaoPublica, String jogadorId,
			Map<String, String> nomesJogadores, Set<String> atividadesPortoUtilizadas) {
		atualizarVisaoPublica(visaoPublica, jogadorId, nomesJogadores, atividadesPortoUtilizadas,
				ObjetoApresentacao.empty());
	}

	public void atualizarVisaoPublica(ObjetoApresentacao visaoPublica, String jogadorId,
			Map<String, String> nomesJogadores, Set<String> atividadesPortoUtilizadas,
			ObjetoApresentacao visaoPrivada) {
		if (visaoPublica == null) {
			limparVisao();
			return;
		}
		int largura = getWidth();
		int altura = getHeight();
		LayoutBarcosTela layoutAnterior = largura > 0 && altura > 0
				? calcularLayoutBarcosTela(largura, altura)
				: null;
		NavioTela navioAnterior = layoutAnterior == null ? null : localizarMeuNavio(layoutAnterior.navios());
		Map<String, PosicaoAnterior> posicoesAnterioresNavios = posicoesAnterioresNavios(layoutAnterior, largura,
				altura);
		Map<String, PosicaoAnterior> posicoesAnterioresNpcs = posicoesAnterioresNpcs(layoutAnterior, largura, altura);
		this.atividadesPortoUtilizadas = atividadesPortoUtilizadas == null ? Set.of()
				: Set.copyOf(atividadesPortoUtilizadas);
		lerTripulacao(visaoPrivada);
		lerCargaParaVenda(visaoPrivada);
		lerRumor(visaoPrivada);
		lerMissao(visaoPrivada);
		lerDecisao(visaoPrivada);
		lerEnterroOuro(visaoPrivada);
		lerDeclararVitoria(visaoPrivada);
		sessaoPortoAtiva = visaoPrivada != null && visaoPrivada.getObject("porto")
				.flatMap(porto -> porto.getString("porto"))
				.filter(id -> !id.isBlank()).isPresent();
		String jogadorAtivoAnterior = this.jogadorAtivo;
		String meuJogadorAnterior = this.meuJogadorId;
		this.ultimaVisaoPublica = visaoPublica;
		this.ultimaVisaoPrivada = visaoPrivada == null ? ObjetoApresentacao.empty() : visaoPrivada;
		this.nomesJogadores = nomesJogadores == null ? Map.of() : Map.copyOf(nomesJogadores);
		final ObjetoApresentacao mesa = visaoPublica.getObject("tabuleiro").orElse(visaoPublica);
		meuJogadorId = jogadorId == null ? "" : jogadorId;
		partidaEncerrada = "ENCERRADA".equalsIgnoreCase(visaoPublica.getString("estado").orElse(""));
		jogadorAtivo = visaoPublica.getString("jogadorAtivo").orElse("");
		aguardandoJogador = visaoPublica.getString("aguardandoJogador").orElse("");
		acoesRestantes = visaoPublica.getNumber("acoesRestantes").map(numero -> numero.intValue()).orElse(0);
		modoTeste = visaoPublica.getBoolean("modoTeste").orElse(false);
		alvosRastreadosTurno = lerAlvosRastreados(visaoPublica);
		mapaPlaceholder = mesa.getBoolean("mapaPlaceholder").orElse(true);
		avisoMapa = mesa.getString("avisoMapa").orElse(Tabuleiro.AVISO_MAPA_PLACEHOLDER);
		List<String> ordemJogadores = new ArrayList<>();
		visaoPublica.getArray("jogadores").ifPresent(array -> {
			for (ValorApresentacao valor : array.values()) {
				if (valor instanceof TextoApresentacao texto && !texto.value().isBlank()) {
					ordemJogadores.add(texto.value());
				} else if (valor != null) {
					String id = String.valueOf(valor.toJavaObject());
					if (!id.isBlank() && !"null".equals(id)) {
						ordemJogadores.add(id);
					}
				}
			}
		});
		jogadoresOrdem = List.copyOf(ordemJogadores);

		List<ZonaRender> novasZonas = new ArrayList<>();
		mesa.getArray("zonas").ifPresent(array -> {
			for (ValorApresentacao valor : array.values()) {
				if (valor instanceof ObjetoApresentacao zona && !zona.getString("id").orElse("").isBlank()) {
					List<String> adjacentes = new ArrayList<>();
					zona.getArray("adjacentes").ifPresent(lista -> lista.values().forEach(item -> {
						if (item instanceof com.dsg.nexusmod.mermar.apresentacao.TextoApresentacao texto) {
							adjacentes.add(texto.value());
						}
					}));
					novasZonas.add(new ZonaRender(zona.getString("id").orElse(""),
							zona.getString("nome").orElse(""), List.copyOf(adjacentes),
							zona.getBoolean("possuiPorto").orElse(false),
							zona.getBoolean("placeholder").orElse(mapaPlaceholder),
							numeroOpcional(zona, "x"), numeroOpcional(zona, "y"),
							numeroOpcional(zona, "portoX"), numeroOpcional(zona, "portoY"),
							zona.getNumber("transparencia").map(numero -> numero.doubleValue())
									.orElse(TRANSPARENCIA_PADRAO),
							zona.getString("efeitoLocal").orElse(""),
							zona.getBoolean("efeitoConfirmado").orElse(false)));
				}
			}
		});
		if (!novasZonas.isEmpty()) {
			zonasRender.clear();
			zonasRender.addAll(novasZonas);
		}

		List<PortoRender> novosPortos = new ArrayList<>();
		mesa.getArray("portos").ifPresent(array -> {
			for (ValorApresentacao valor : array.values()) {
				if (valor instanceof ObjetoApresentacao porto && !porto.getString("id").orElse("").isBlank()) {
					ObjetoApresentacao demanda = porto.getObject("demanda").orElse(ObjetoApresentacao.empty());
					ObjetoApresentacao modificacao = porto.getObject("modificacao").orElse(ObjetoApresentacao.empty());
					boolean demandaRevelada = demanda.getBoolean("revelada").orElse(false);
					boolean modificacaoRevelada = modificacao.getBoolean("revelada").orElse(false);
					String demandaMercadoria = demanda.getString("mercadoria").orElse("");
					String demandaTexto = demandaRevelada
							? (demandaMercadoria.isBlank() ? demanda.getString("id").orElse("?")
									: TokensCarga.nome(demandaMercadoria))
							: "?";
					novosPortos.add(new PortoRender(
							porto.getString("id").orElse(""),
							porto.getString("nome").orElse(""),
							porto.getString("zona").orElse(""),
							porto.getString("nacionalidade").or(() -> porto.getString("nacao"))
									.orElse("DESCONHECIDA"),
							porto.getBoolean("placeholder").orElse(mapaPlaceholder),
							demandaRevelada,
							demandaTexto,
							modificacaoRevelada,
							textoModificacao(modificacao, modificacaoRevelada)));
				}
			}
		});
		portosRender.clear();
		portosRender.addAll(novosPortos);

		List<NavioRender> novosNavios = new ArrayList<>();
		ObjetoApresentacao origemNavios = visaoPublica.getArray("navios").isPresent() ? visaoPublica : mesa;
		origemNavios.getArray("navios").ifPresent(array -> {
			for (ValorApresentacao valor : array.values()) {
				if (valor instanceof ObjetoApresentacao navio) {
					String jogador = navio.getString("jogador").orElse("");
					if (jogador.isBlank()) {
						continue;
					}
					ObjetoApresentacao posicao = navio.getObject("posicao").orElse(ObjetoApresentacao.empty());
					ObjetoApresentacao dadosNavio = navio.getObject("navio").orElse(ObjetoApresentacao.empty());
					String tipo = dadosNavio.getString("tipoRotulo")
							.or(() -> dadosNavio.getString("tipo"))
							.orElse("?");
					novosNavios.add(new NavioRender(jogador,
							posicao.getString("zona").orElse(""),
							posicao.getString("porto").orElse(""),
							posicao.getString("local").orElse("PORTO"),
							tipo,
							jogador.equals(jogadorId)));
				}
			}
		});
		naviosRender.clear();
		naviosRender.addAll(novosNavios);

		List<NpcRender> novosNpcs = new ArrayList<>();
		ObjetoApresentacao origemNpcs = visaoPublica.getArray("npcs").isPresent() ? visaoPublica : mesa;
		origemNpcs.getArray("npcs").ifPresent(array -> {
			for (ValorApresentacao valor : array.values()) {
				if (!(valor instanceof ObjetoApresentacao npc)) {
					continue;
				}
				String id = npc.getString("id").orElse("");
				if (id.isBlank()) {
					continue;
				}
				String embarcacao = npc.getString("embarcacao").orElse("");
				novosNpcs.add(new NpcRender(id,
						npc.getString("capitao").orElse(""),
						npc.getString("categoria").orElse(""),
						npc.getString("nacao").orElse(""),
						embarcacao,
						npc.getString("embarcacaoRotulo").orElse(embarcacao),
						npc.getString("zona").orElse(""),
						npc.getBoolean("placeholder").orElse(false),
						npc.getObject("danos").orElse(ObjetoApresentacao.empty())));
			}
		});
		npcsRender.clear();
		npcsRender.addAll(novosNpcs);

		if (largura > 0 && altura > 0) {
			atualizarAnimacoesDeslocamento(posicoesAnterioresNavios, posicoesAnterioresNpcs);
		}

		NavioTela navioAtual = localizarMeuNavio(calcularNaviosTela(getWidth(), getHeight()));
		if (movimentoEmAndamento && navioAnterior != null && navioAtual != null
				&& navioAnterior.navio().jogador().equals(navioAtual.navio().jogador())
				&& !navioAnterior.navio().zona().equals(navioAtual.navio().zona())
				&& navioAnterior.posicionado() && navioAtual.posicionado() && getWidth() > 0 && getHeight() > 0) {
			animacaoNavio = new AnimacaoDeslocamento(navioAnterior.px() / getWidth(),
					navioAnterior.py() / getHeight(), System.nanoTime());
		}

		atualizarEstadoMenu();
		boolean temNavioProprio = naviosRender.stream().anyMatch(NavioRender::proprio);
		String decisaoId = decisaoPendente.getString("id").orElse("");
		boolean novaDecisao = !decisaoId.isBlank() && !decisaoId.equals(decisaoAnteriorId);
		decisaoAnteriorId = decisaoId;
		if (menuAcoes.isAberto() && (!temNavioProprio || barraAcoesAtiva)) {
			menuAcoes.fechar();
		} else if (!barraAcoesAtiva && temNavioProprio
				&& (novaDecisao || entrouNaMinhaVez(jogadorAtivoAnterior, meuJogadorAnterior))) {
			menuZona.fechar();
			menuAcoes.abrir();
		}
		if (menuZona.isAberto()) {
			if (indiceDaZona(menuZona.zonaId()) < 0) {
				menuZona.fechar();
			} else {
				menuZona.atualizarItens(menuTabuleiro.itensZona(estadoMenu, menuZona.zonaId()));
				menuZona.atualizarRotas(rotasParaZona(menuZona.zonaId()));
			}
		}
		cacheMapa = null;
		repaint();
	}

	private void atualizarEstadoMenu() {
		List<ContextoMenuTabuleiro.ZonaMenu> zonas = new ArrayList<>(zonasRender.size());
		for (ZonaRender zona : zonasRender) {
			zonas.add(new ContextoMenuTabuleiro.ZonaMenu(zona.id(), zona.nome(), zona.adjacentes()));
		}
		List<ContextoMenuTabuleiro.PortoMenu> portos = new ArrayList<>(portosRender.size());
		for (PortoRender porto : portosRender) {
			portos.add(new ContextoMenuTabuleiro.PortoMenu(porto.id(), porto.nome(), porto.zona(),
					porto.nacionalidade()));
		}
		List<ContextoMenuTabuleiro.NavioMenu> navios = new ArrayList<>(naviosRender.size());
		for (NavioRender navio : naviosRender) {
			navios.add(new ContextoMenuTabuleiro.NavioMenu(navio.jogador(), navio.zona(), navio.porto(),
					navio.local(), navio.proprio()));
		}
		List<ContextoMenuTabuleiro.NpcMenu> npcs = new ArrayList<>(npcsRender.size());
		for (NpcRender npc : npcsRender) {
			npcs.add(new ContextoMenuTabuleiro.NpcMenu(npc.id(), npc.capitao(), npc.categoria(),
					npc.embarcacaoRotulo(), npc.zona()));
		}
		estadoMenu = new ContextoMenuTabuleiro.Estado(
				new ContextoMenuTabuleiro.Visao(ultimaVisaoPublica, ultimaVisaoPrivada, meuJogadorId,
						nomesJogadores, zonas, portos, navios, npcs),
				new ContextoMenuTabuleiro.Turno(partidaEncerrada, jogadorAtivo, aguardandoJogador,
						acoesRestantes, modoTeste, sessaoPortoAtiva, alvosRastreadosTurno,
						atividadesPortoUtilizadas),
				new ContextoMenuTabuleiro.Privado(tripulacaoDisponivel, tripulacaoAtual,
						capacidadeTripulacao, temMercadoriaParaVender, rumorAtivo, missaoAtiva,
						decisaoPendente, podeEnterrarOuro, motivoEnterrarOuro, podeDeclararVitoria));
		atualizarBarra();
	}

	private void atualizarBarra() {
		MenuAcoesFlutuante.Contexto contexto = contextoMenuAtual();
		boolean temNavioProprio = naviosRender.stream().anyMatch(NavioRender::proprio);
		contextoBarra = contexto;
		if (!barraAcoesAtiva || !temNavioProprio) {
			barra.limpar();
			barraVisivel = false;
		} else {
			barraVisivel = true;
			barra.atualizarContexto(contexto);
		}
		zonasDestacadas = barra.zonasDestacadas();
	}

	private void sincronizarBarra() {
		contextoBarra = contextoMenuAtual();
		barra.atualizarContexto(contextoBarra);
		zonasDestacadas = barra.zonasDestacadas();
		repaint();
	}

	private void limparInteracaoBarra() {
		barra.fecharSubmenu();
		barra.cancelarModoMover();
		barra.limparHover();
		zonasDestacadas = Set.of();
		repaint();
	}

	private int topoBarra() {
		return Math.max(0, getHeight() - BarraAcoesJogador.ALTURA_BARRA);
	}

	private boolean pontoNaBarra(int x, int y) {
		return barraVisivel && x >= 0 && x <= getWidth() && y >= topoBarra() && y < getHeight();
	}

	private void clicarNaBarra(int xLocal, int yLocal) {
		if (!barraVisivel) {
			return;
		}
		MenuAcoesFlutuante.Contexto contexto = contextoMenuAtual();
		contextoBarra = contexto;
		if (!barra.clicarBarra(xLocal, yLocal, getWidth(), contexto, ouvinteMenuAcoes)) {
			return;
		}
		if (menuAcoes.isAberto() || menuZona.isAberto()) {
			menuAcoes.fechar();
			menuZona.fechar();
		}
		sincronizarBarra();
	}

	private boolean entrouNaMinhaVez(String jogadorAtivoAnterior, String meuJogadorAnterior) {
		if (partidaEncerrada || meuJogadorId.isBlank() || !meuJogadorId.equals(jogadorAtivo)) {
			return false;
		}
		return !meuJogadorId.equals(jogadorAtivoAnterior) || !meuJogadorId.equals(meuJogadorAnterior);
	}

	@Override
	public void limparVisao() {
		animacaoNavio = null;
		animacoesNavios.clear();
		animacoesNpcs.clear();
		aoTerminarMovimento = null;
		movimentoEmAndamento = false;
		jogadoresOrdem = List.of();
		meuJogadorId = "";
		partidaEncerrada = false;
		jogadorAtivo = "";
		aguardandoJogador = "";
		acoesRestantes = 0;
		modoTeste = false;
		sessaoPortoAtiva = false;
		ultimaVisaoPublica = ObjetoApresentacao.empty();
		ultimaVisaoPrivada = ObjetoApresentacao.empty();
		nomesJogadores = Map.of();
		alvosRastreadosTurno = Set.of();
		atividadesPortoUtilizadas = Set.of();
		rumorAtivo = ObjetoApresentacao.empty();
		missaoAtiva = ObjetoApresentacao.empty();
		npcMissaoAtivaId = "";
		decisaoPendente = ObjetoApresentacao.empty();
		decisaoAnteriorId = "";
		tripulacaoDisponivel = false;
		podeDeclararVitoria = false;
		temMercadoriaParaVender = false;
		tripulacaoAtual = 0;
		capacidadeTripulacao = 0;
		menuAcoes.fechar();
		menuZona.fechar();
		barra.limpar();
		barraVisivel = false;
		zonasDestacadas = Set.of();
		contextoBarra = MenuAcoesFlutuante.Contexto.vazio();
		inicializarMapaPadrao();
		atualizarEstadoMenu();
		repaint();
	}

	boolean isMapaPlaceholder() {
		return mapaPlaceholder;
	}

	String avisoMapa() {
		return avisoMapa;
	}

	List<ZonaRender> zonasRenderizadas() {
		return List.copyOf(zonasRender);
	}

	List<PortoRender> portosRenderizados() {
		return List.copyOf(portosRender);
	}

	List<NavioRender> naviosRenderizados() {
		return List.copyOf(naviosRender);
	}

	List<NpcRender> npcsRenderizados() {
		return List.copyOf(npcsRender);
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		int largura = getWidth();
		int altura = getHeight();
		if (largura <= 0 || altura <= 0) {
			return;
		}
		Graphics2D g2 = (Graphics2D) g.create();
		try {
			aplicarHints(g2);
			g2.drawImage(obterMapaCacheado(largura, altura), 0, 0, null);
			desenharZonasDestacadas(g2, largura, altura);
			LayoutBarcosTela barcosTela = calcularLayoutBarcosTela(largura, altura);
			desenharNpcs(g2, largura, altura, barcosTela.npcs());
			desenharNavios(g2, largura, altura, barcosTela.navios());
			List<NavioTela> naviosTela = barcosTela.navios();
			if (naviosRender.isEmpty()) {
				desenharToken(g2, largura, altura);
			}
			if (barraVisivel) {
				Graphics2D gBarra = (Graphics2D) g2.create();
				try {
					gBarra.translate(0, Math.max(0, altura - BarraAcoesJogador.ALTURA_BARRA));
					barra.desenharBarra(gBarra, largura, contextoBarra);
				} finally {
					gBarra.dispose();
				}
			}
			if (barra.temSubmenu()) {
				barra.desenharSubmenu(g2, largura, largura, altura, contextoBarra);
			}
			if (menuAcoes.isAberto()) {
				NavioTela meu = localizarMeuNavio(naviosTela);
				if (meu != null) {
					menuAcoes.desenhar(g2, largura, altura, (int) Math.round(meu.px()),
							(int) Math.round(meu.py()), construirContextoMenu(meu));
				}
			}
			if (menuZona.isAberto()) {
				double[] ancora = posicaoAncoraZona(menuZona.zonaId(), largura, altura);
				if (ancora != null) {
					menuZona.desenhar(g2, largura, altura, (int) Math.round(ancora[0]),
							(int) Math.round(ancora[1]));
				}
			}
		} finally {
			g2.dispose();
		}
	}

	private void desenharZonasDestacadas(Graphics2D g2, int largura, int altura) {
		if (zonasDestacadas.isEmpty()) {
			return;
		}
		double base = Math.min(largura, altura);
		double raioX = Math.max(20, base * 0.070);
		double raioY = Math.max(14, base * 0.050);
		AreaImagem imagem = areaImagem(largura, altura);
		for (int i = 0; i < zonasRender.size(); i++) {
			ZonaRender zona = zonasRender.get(i);
			if (!zonasDestacadas.contains(zona.id())) {
				continue;
			}
			LayoutZona layout = posicaoZona(zona, i);
			if (layout == null) {
				continue;
			}
			double cx = imagem.px(layout.x());
			double cy = imagem.py(layout.y());
			Ellipse2D.Double forma = new Ellipse2D.Double(cx - raioX, cy - raioY, raioX * 2, raioY * 2);
			g2.setColor(new Color(255, 214, 102, 96));
			g2.fill(forma);
			g2.setColor(new Color(255, 224, 130, 240));
			g2.setStroke(new BasicStroke(2.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.draw(forma);
		}
	}

	private BufferedImage obterMapaCacheado(int largura, int altura) {
		if (cacheMapa == null || cacheLargura != largura || cacheAltura != altura) {
			BufferedImage imagem = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_ARGB);
			Graphics2D g2 = imagem.createGraphics();
			try {
				aplicarHints(g2);
				desenharMapa(g2, largura, altura);
			} finally {
				g2.dispose();
			}
			cacheMapa = imagem;
			cacheLargura = largura;
			cacheAltura = altura;
		}
		return cacheMapa;
	}

	private void desenharMapa(Graphics2D g2, int largura, int altura) {
		g2.setPaint(new GradientPaint(0, 0, COR_MAR_TOPO, 0, altura, COR_MAR_BASE));
		g2.fillRect(0, 0, largura, altura);

		AreaImagem imagem = areaImagem(largura, altura);
		BufferedImage arte = obterImagemFundo();
		if (arte != null) {
			g2.drawImage(arte, imagem.x(), imagem.y(), imagem.largura(), imagem.altura(), null);
		} else {
			desenharOndas(g2, largura, altura);
		}

		double base = Math.min(largura, altura);
		desenharAdjacencias(g2, imagem);
		desenharZonas(g2, imagem, base);
		desenharPortos(g2, imagem, base);

		if (mapaPlaceholder) {
			Font fonteLegenda = new Font(Font.SANS_SERIF, Font.BOLD,
					Math.max(9, (int) Math.round(base * 0.018)));
			g2.setFont(fonteLegenda);
			FontMetrics metrics = g2.getFontMetrics();
			int avisoY = altura - 14;
			g2.setColor(new Color(7, 20, 32, 190));
			g2.fillRect(6, avisoY - metrics.getAscent() - 3,
					metrics.stringWidth(avisoMapa) + 12, metrics.getHeight() + 4);
			g2.setColor(new Color(0xF2D08A));
			g2.drawString(avisoMapa, 12, avisoY);
		}
	}

	private BufferedImage obterImagemFundo() {
		if (!imagemFundoCarregada) {
			imagemFundoCarregada = true;
			try (InputStream entrada = TabuleiroPanel.class.getClassLoader().getResourceAsStream(RECURSO_ARTE)) {
				if (entrada != null) {
					imagemFundo = ImageIO.read(entrada);
				}
			} catch (IOException e) {
				LOG.debug("Arte do tabuleiro indisponível: {}", RECURSO_ARTE, e);
			}
		}
		return imagemFundo;
	}

	private void desenharAdjacencias(Graphics2D g2, AreaImagem imagem) {
		Set<String> desenhadas = new HashSet<>();
		g2.setColor(new Color(159, 232, 255, 135));
		g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f,
				new float[] { 6f, 5f }, 0f));
		for (int i = 0; i < zonasRender.size(); i++) {
			ZonaRender zona = zonasRender.get(i);
			LayoutZona origem = posicaoZona(zona, i);
			if (origem == null) {
				continue;
			}
			for (String adjacente : zona.adjacentes()) {
				String chave = zona.id().compareTo(adjacente) <= 0 ? zona.id() + "|" + adjacente
						: adjacente + "|" + zona.id();
				if (!desenhadas.add(chave)) {
					continue;
				}
				int indiceDestino = indiceDaZona(adjacente);
				LayoutZona destino = indiceDestino >= 0
						? posicaoZona(zonasRender.get(indiceDestino), indiceDestino)
						: posicaoZona(adjacente, "", indiceDestino);
				if (destino == null) {
					continue;
				}
				g2.draw(new Line2D.Double(imagem.px(origem.x()), imagem.py(origem.y()),
						imagem.px(destino.x()), imagem.py(destino.y())));
			}
		}
	}

	private void desenharZonas(Graphics2D g2, AreaImagem imagem, double base) {
		Font fonteZona = new Font(Font.SANS_SERIF, Font.BOLD, Math.max(10, (int) Math.round(base * 0.020)));
		g2.setFont(fonteZona);
		FontMetrics metrics = g2.getFontMetrics();
		double raioX = Math.max(20, base * 0.070);
		double raioY = Math.max(14, base * 0.050);
		for (int i = 0; i < zonasRender.size(); i++) {
			ZonaRender zona = zonasRender.get(i);
			LayoutZona layout = posicaoZona(zona, i);
			double transparencia = Math.max(0, Math.min(1, zona.transparencia()));
			if (layout == null || transparencia <= 0) {
				continue;
			}
			double cx = imagem.px(layout.x());
			double cy = imagem.py(layout.y());
			Ellipse2D.Double forma = new Ellipse2D.Double(cx - raioX, cy - raioY, raioX * 2, raioY * 2);
			String rotulo = rotuloZona(zona, i);
			int larguraTexto = metrics.stringWidth(rotulo);
			int alturaTexto = metrics.getHeight();
			double placaX = cx - larguraTexto / 2.0 - 7;
			double placaY = cy - alturaTexto / 2.0 - 2;
			RoundRectangle2D.Double placa = new RoundRectangle2D.Double(placaX, placaY, larguraTexto + 14,
					alturaTexto + 4, 12, 12);

			// A transparência configurada no mapa.xml aplica-se à bola com o
			// nome da zona como um todo (0 = oculta, 1 = opaca).
			Composite compositeOriginal = g2.getComposite();
			g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) transparencia));
			try {
				Color preenchimento = (i % 2 == 0 ? COR_ZONA_A : COR_ZONA_B);
				g2.setColor(new Color(preenchimento.getRed(), preenchimento.getGreen(), preenchimento.getBlue(),
						80));
				g2.fill(forma);
				g2.setColor(COR_ZONA_BORDA);
				g2.setStroke(new BasicStroke(1.3f));
				g2.draw(forma);

				g2.setColor(new Color(7, 20, 32));
				g2.fill(placa);
				g2.setColor(COR_ZONA_BORDA);
				g2.setStroke(new BasicStroke(1f));
				g2.draw(placa);
				int textoX = (int) Math.round(cx - larguraTexto / 2.0);
				int textoY = (int) Math.round(cy - alturaTexto / 2.0 + metrics.getAscent());
				g2.setColor(COR_TEXTO);
				g2.drawString(rotulo, textoX, textoY);
			} finally {
				g2.setComposite(compositeOriginal);
			}
		}
	}

	private record PortoMapa(double px, double py, double raio) {
	}

	private String textoModificacao(ObjetoApresentacao modificacao, boolean revelada) {
		if (!revelada) {
			return "?";
		}
		String nome = modificacao.getString("nome").orElse("").trim();
		if (!nome.isBlank()) {
			return nome;
		}
		String id = modificacao.getString("id").orElse("").trim();
		if (catalogo != null && !id.isBlank()) {
			for (Carta carta : catalogo.cartas(TipoCarta.MODIFICACAO)) {
				if (carta.id().equals(id)) {
					String nomeCarta = carta.detalhes().nome();
					if (nomeCarta != null && !nomeCarta.isBlank()) {
						return nomeCarta;
					}
					break;
				}
			}
			Optional<TipoModificacao> tipo = catalogo.tipoModificacaoDaCarta(id);
			if (tipo.isPresent()) {
				return tipo.get().rotulo();
			}
		}
		String rotulo = modificacao.getString("rotulo").orElse("").trim();
		if (!rotulo.isBlank()) {
			return rotulo;
		}
		return id.isBlank() ? "?" : id;
	}

	private PortoMapa posicaoPorto(PortoRender porto, AreaImagem imagem, double base) {
		int indiceZona = indiceDaZona(porto.zona());
		ZonaRender zonaRender = indiceZona >= 0 ? zonasRender.get(indiceZona) : null;
		LayoutZona layout = posicaoZona(zonaRender, indiceZona);
		if (layout == null) {
			layout = localizarPortoPorId(porto.id());
		}
		if (layout == null) {
			return null;
		}
		double[] alvo = layout.porto() != null ? layout.porto() : new double[] { layout.x(), layout.y() };
		return new PortoMapa(imagem.px(alvo[0]), imagem.py(alvo[1]), Math.max(12, base * 0.028) * 1.3);
	}

	private void desenharPortos(Graphics2D g2, AreaImagem imagem, double base) {
		Font fontePorto = new Font(Font.SANS_SERIF, Font.BOLD, Math.max(8, (int) Math.round(base * 0.014)));
		Font fonteDetalhe = new Font(Font.SANS_SERIF, Font.PLAIN, Math.max(7, (int) Math.round(base * 0.012)));
		for (PortoRender porto : portosRender) {
			PortoMapa posicao = posicaoPorto(porto, imagem, base);
			if (posicao == null) {
				continue;
			}
			double px = posicao.px();
			double py = posicao.py();
			double r = posicao.raio();
			BufferedImage imagemPorto = ArtesMermar.porto(porto.nacionalidade());
			double meioPorto = r;
			if (imagemPorto != null) {
				desenharImagem(g2, imagemPorto, px, py);
				meioPorto = imagemPorto.getHeight() / 2.0;
			} else {
				Ellipse2D.Double anel = new Ellipse2D.Double(px - r, py - r, r * 2, r * 2);
				g2.setColor(new Color(242, 208, 138, 35));
				g2.fill(anel);
				g2.setColor(new Color(242, 208, 138, 220));
				g2.setStroke(new BasicStroke(1.6f));
				g2.draw(anel);
			}

			g2.setFont(fontePorto);
			FontMetrics fmPorto = g2.getFontMetrics();
			int textoY = (int) Math.round(py + meioPorto + fmPorto.getAscent() + 2);
			String rotulo = rotuloPorto(porto);
			int larguraRotulo = fmPorto.stringWidth(rotulo);
			float textoX = (float) (px - larguraRotulo / 2.0);
			RoundRectangle2D.Double targa = new RoundRectangle2D.Double(textoX - 5,
					textoY - fmPorto.getAscent() - 2, larguraRotulo + 10, fmPorto.getHeight() + 4, 10, 10);
			g2.setColor(new Color(7, 20, 32));
			g2.fill(targa);
			g2.setColor(COR_TEXTO);
			g2.drawString(rotulo, textoX, textoY);
			g2.setFont(fonteDetalhe);
			FontMetrics fmDetalhe = g2.getFontMetrics();
			String demanda = "D:" + porto.demandaTexto();
			String modificacao = "M:" + porto.modificacaoTexto();
			int yDetalhe = textoY + fmDetalhe.getHeight();
			Color corDemanda = porto.demandaRevelada() ? new Color(0x8FE3C0) : new Color(0xC2CFDB);
			Color corModificacao = porto.modificacaoRevelada() ? new Color(0xF2D08A) : new Color(0xC2CFDB);
			desenharTextoComSombra(g2, demanda, (float) (px - fmDetalhe.stringWidth(demanda) / 2.0), yDetalhe,
					corDemanda);
			desenharTextoComSombra(g2, modificacao,
					(float) (px - fmDetalhe.stringWidth(modificacao) / 2.0), yDetalhe + fmDetalhe.getHeight(),
					corModificacao);
		}
	}

	private static void desenharImagem(Graphics2D g2, BufferedImage imagem, double px, double py) {
		Graphics2D tg = (Graphics2D) g2.create();
		try {
			tg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			tg.drawImage(imagem, (int) Math.round(px - imagem.getWidth() / 2.0),
					(int) Math.round(py - imagem.getHeight() / 2.0), null);
		} finally {
			tg.dispose();
		}
	}

	private static void desenharTextoComSombra(Graphics2D g2, String texto, float x, float y, Color cor) {
		g2.setColor(new Color(0, 0, 0, 195));
		g2.drawString(texto, x + 1f, y + 1f);
		g2.setColor(cor);
		g2.drawString(texto, x, y);
	}

	record NavioTela(int indice, NavioRender navio, double px, double py, double s, boolean posicionado) {
	}

	private record BaseNavioTela(int indice, NavioRender navio, String zona, double x, double y, boolean emPorto,
			boolean posicionado) {
	}

	record PosicaoNavioProprio(double x, double y, double raio) {
	}

	private static double raioDistribuicaoNavios(double s, int quantidade) {
		if (quantidade <= 1) {
			return 0;
		}
		double seno = Math.sin(Math.PI / quantidade);
		return (s * DISTANCIA_MINIMA_NAVIOS) / (2.0 * seno);
	}

	private record LayoutBarcosTela(List<NpcTela> npcs, List<NavioTela> navios) {
	}

	private static final class CaixaBarco {
		private double px;
		private double py;
		private final double largura;
		private final double altura;

		private CaixaBarco(double px, double py, double largura, double altura) {
			this.px = px;
			this.py = py;
			this.largura = largura;
			this.altura = altura;
		}
	}

	List<NavioTela> calcularNaviosTela(int largura, int altura) {
		if (naviosRender.isEmpty()) {
			return List.of();
		}
		return calcularLayoutBarcosTela(largura, altura).navios();
	}

	private static void separarCaixasBarcos(List<CaixaBarco> barcos, int largura, int altura) {
		for (CaixaBarco caixa : barcos) {
			moverCaixa(caixa, 0, 0, largura, altura);
		}
		for (int iteracao = 0; iteracao < ITERACOES_SEPARACAO_BARCOS; iteracao++) {
			boolean ajustou = false;
			for (int i = 0; i < barcos.size(); i++) {
				CaixaBarco a = barcos.get(i);
				for (int j = i + 1; j < barcos.size(); j++) {
					CaixaBarco b = barcos.get(j);
					double dx = b.px - a.px;
					double dy = b.py - a.py;
					double sobreX = (a.largura + b.largura) / 2.0 + ESPACO_MINIMO_BARCOS - Math.abs(dx);
					double sobreY = (a.altura + b.altura) / 2.0 + ESPACO_MINIMO_BARCOS - Math.abs(dy);
					if (sobreX <= 0 || sobreY <= 0) {
						continue;
					}
					ajustou = true;
					if (sobreX <= sobreY) {
						int sinal = dx > 0 ? 1 : dx < 0 ? -1 : ((i + j) % 2 == 0 ? 1 : -1);
						moverCaixa(a, -sinal * sobreX / 2.0, 0, largura, altura);
						moverCaixa(b, sinal * sobreX / 2.0, 0, largura, altura);
					} else {
						int sinal = dy > 0 ? 1 : dy < 0 ? -1 : ((i + j) % 2 == 0 ? 1 : -1);
						moverCaixa(a, 0, -sinal * sobreY / 2.0, largura, altura);
						moverCaixa(b, 0, sinal * sobreY / 2.0, largura, altura);
					}
				}
			}
			if (!ajustou) {
				return;
			}
		}
	}

	private static void moverCaixa(CaixaBarco caixa, double dx, double dy, int largura, int altura) {
		double meiaLargura = caixa.largura / 2.0;
		double meiaAltura = caixa.altura / 2.0;
		double maxX = Math.max(meiaLargura, largura - meiaLargura);
		double maxY = Math.max(meiaAltura, altura - meiaAltura);
		caixa.px = Math.max(meiaLargura, Math.min(maxX, caixa.px + dx));
		caixa.py = Math.max(meiaAltura, Math.min(maxY, caixa.py + dy));
	}

	private LayoutBarcosTela calcularLayoutBarcosTela(int largura, int altura) {
		double base = Math.min(largura, altura);
		double sNavio = Math.max(8, base * 0.026) * ESCALA_TOKEN_NAVIO;
		double sNpc = Math.max(7, base * 0.024);
		AreaImagem imagem = areaImagem(largura, altura);

		// Posições pretendidas dos NPCs (anel por zona) antes da separação.
		int totalNpcs = npcsRender.size();
		double[] npcPx = new double[totalNpcs];
		double[] npcPy = new double[totalNpcs];
		boolean[] npcPosicionado = new boolean[totalNpcs];
		double[] npcAncoraX = new double[totalNpcs];
		double[] npcAncoraY = new double[totalNpcs];
		Map<String, List<Integer>> npcsPorZona = new LinkedHashMap<>();
		for (int i = 0; i < totalNpcs; i++) {
			NpcRender npc = npcsRender.get(i);
			int indiceZona = indiceDaZona(npc.zona());
			ZonaRender zonaRender = indiceZona >= 0 ? zonasRender.get(indiceZona) : null;
			LayoutZona layout = posicaoZona(zonaRender, indiceZona);
			if (layout == null && !npc.zona().isBlank()) {
				layout = posicaoZona(npc.zona(), "", indiceZona);
			}
			if (layout == null) {
				continue;
			}
			npcAncoraX[i] = imagem.px(layout.x());
			npcAncoraY[i] = imagem.py(layout.y());
			npcPosicionado[i] = true;
			String chave = npc.zona().isBlank() ? layout.id() : npc.zona().trim().toUpperCase(Locale.ROOT);
			npcsPorZona.computeIfAbsent(chave, ignorada -> new ArrayList<>()).add(i);
		}
		for (List<Integer> grupo : npcsPorZona.values()) {
			int total = grupo.size();
			double cx = 0;
			double cy = 0;
			for (int i : grupo) {
				cx += npcAncoraX[i];
				cy += npcAncoraY[i];
			}
			cx /= total;
			cy /= total;
			double raio = raioDistribuicaoNpcs(sNpc, total);
			for (int k = 0; k < total; k++) {
				int i = grupo.get(k);
				double angulo = -Math.PI / 2 + (Math.PI * 2 * k) / total;
				npcPx[i] = cx + Math.cos(angulo) * raio;
				npcPy[i] = cy + Math.sin(angulo) * raio;
			}
		}

		// Posições pretendidas dos navios dos jogadores (anel por zona/porto).
		List<BaseNavioTela> bases = new ArrayList<>(naviosRender.size());
		for (int i = 0; i < naviosRender.size(); i++) {
			NavioRender navio = naviosRender.get(i);
			boolean emPorto = !"MAR".equalsIgnoreCase(navio.local());
			String chaveZona = "";
			double bx = 0;
			double by = 0;
			boolean posicionado = false;
			if (emPorto) {
				PortoRender porto = portosRender.stream()
						.filter(candidato -> candidato.id().equals(navio.porto()))
						.findFirst().orElse(null);
				String zonaId = porto != null && !porto.zona().isBlank() ? porto.zona() : navio.zona();
				int indiceZona = indiceDaZona(zonaId);
				ZonaRender zonaRender = indiceZona >= 0 ? zonasRender.get(indiceZona) : null;
				LayoutZona layout = posicaoZona(zonaRender, indiceZona);
				if (layout == null) {
					layout = localizarPortoPorId(navio.porto());
				}
				if (layout != null) {
					double[] alvo = layout.porto() != null ? layout.porto() : new double[] { layout.x(), layout.y() };
					bx = imagem.px(alvo[0]);
					by = imagem.py(alvo[1]);
					BufferedImage imagemPorto = porto == null ? null : ArtesMermar.porto(porto.nacionalidade());
					if (imagemPorto != null) {
						by += imagemPorto.getHeight() * (FRACAO_ANCORA_PORTO - 0.5);
					} else {
						by -= sNavio * 1.8;
					}
					chaveZona = !zonaId.isBlank() ? zonaId : layout.id();
					posicionado = true;
				}
			} else {
				int indiceZona = indiceDaZona(navio.zona());
				ZonaRender zonaRender = indiceZona >= 0 ? zonasRender.get(indiceZona) : null;
				LayoutZona layout = posicaoZona(zonaRender, indiceZona);
				if (layout != null) {
					bx = imagem.px(layout.x());
					by = imagem.py(layout.y());
					chaveZona = !navio.zona().isBlank() ? navio.zona() : layout.id();
					posicionado = true;
				}
			}
			bases.add(new BaseNavioTela(i, navio, chaveZona, bx, by, emPorto, posicionado));
		}

		double[] navioPx = new double[bases.size()];
		double[] navioPy = new double[bases.size()];
		boolean[] navioPosicionado = new boolean[bases.size()];
		Map<String, List<BaseNavioTela>> naviosPorZona = new LinkedHashMap<>();
		for (BaseNavioTela baseNavio : bases) {
			navioPosicionado[baseNavio.indice()] = baseNavio.posicionado();
			if (!baseNavio.posicionado()) {
				continue;
			}
			naviosPorZona.computeIfAbsent(chaveDe(baseNavio), ignorada -> new ArrayList<>()).add(baseNavio);
		}
		for (List<BaseNavioTela> grupo : naviosPorZona.values()) {
			int quantidade = grupo.size();
			double ancoraX = 0;
			double ancoraY = 0;
			for (BaseNavioTela baseNavio : grupo) {
				ancoraX += baseNavio.x();
				ancoraY += baseNavio.y();
			}
			ancoraX /= quantidade;
			ancoraY /= quantidade;
			if (quantidade == 1) {
				BaseNavioTela unico = grupo.get(0);
				navioPx[unico.indice()] = ancoraX + (unico.emPorto() ? 0 : sNavio * 1.2);
				navioPy[unico.indice()] = ancoraY;
				continue;
			}
			double raio = raioDistribuicaoNavios(sNavio, quantidade);
			for (int k = 0; k < quantidade; k++) {
				BaseNavioTela baseNavio = grupo.get(k);
				double angulo = (Math.PI * 2 * k) / quantidade;
				navioPx[baseNavio.indice()] = ancoraX + Math.cos(angulo) * raio;
				navioPy[baseNavio.indice()] = ancoraY + Math.sin(angulo) * raio;
			}
		}

		int pendentesNpc = 0;
		for (int i = 0; i < totalNpcs; i++) {
			if (npcPosicionado[i]) {
				continue;
			}
			npcPx[i] = 44 + pendentesNpc * sNpc * 4.5;
			npcPy[i] = altura - 20;
			pendentesNpc++;
		}
		int pendentesNavio = 0;
		for (int i = 0; i < bases.size(); i++) {
			if (navioPosicionado[i]) {
				continue;
			}
			navioPx[i] = 44 + pendentesNavio * sNavio * 4.5;
			navioPy[i] = altura - 38;
			pendentesNavio++;
		}

		// Nenhum sprite de barco (jogador ou NPC) pode sobrepor outro: a
		// passagem de separação empurra as caixas máximas que se cruzam.
		List<CaixaBarco> caixas = new ArrayList<>(totalNpcs + bases.size());
		for (int i = 0; i < totalNpcs; i++) {
			NpcRender npc = npcsRender.get(i);
			BufferedImage sprite = ArtesMermar.spriteNpc(npc.categoria(), npc.nacao(), npc.embarcacao());
			if (sprite == null) {
				sprite = ArtesMermar.navio(0, npc.embarcacao());
			}
			double larguraCaixa = (sprite == null ? 3.6 : LARGURA_MAXIMA_SPRITE) * sNpc;
			caixas.add(new CaixaBarco(npcPx[i], npcPy[i], larguraCaixa, ALTURA_MAXIMA_SPRITE * sNpc));
		}
		for (BaseNavioTela baseNavio : bases) {
			int i = baseNavio.indice();
			caixas.add(new CaixaBarco(navioPx[i], navioPy[i],
					CAIXA_TOKEN_NAVIO * sNavio, CAIXA_TOKEN_NAVIO * sNavio));
		}
		separarCaixasBarcos(caixas, largura, altura);
		int indiceCaixa = 0;
		for (int i = 0; i < totalNpcs; i++) {
			npcPx[i] = caixas.get(indiceCaixa).px;
			npcPy[i] = caixas.get(indiceCaixa).py;
			indiceCaixa++;
		}
		for (BaseNavioTela baseNavio : bases) {
			int i = baseNavio.indice();
			navioPx[i] = caixas.get(indiceCaixa).px;
			navioPy[i] = caixas.get(indiceCaixa).py;
			indiceCaixa++;
		}

		List<NpcTela> npcsTela = new ArrayList<>(totalNpcs);
		for (int i = 0; i < totalNpcs; i++) {
			double px = npcPx[i];
			double py = npcPy[i];
			if (npcPosicionado[i]) {
				AnimacaoDeslocamento animacao = animacoesNpcs.get(npcsRender.get(i).id());
				if (animacao != null) {
					double progresso = progressoAnimacao(animacao);
					px = animacao.origemX() * largura * (1 - progresso) + px * progresso;
					py = animacao.origemY() * altura * (1 - progresso) + py * progresso;
				}
			}
			npcsTela.add(new NpcTela(i, npcsRender.get(i), px, py, sNpc, npcPosicionado[i]));
		}

		List<NavioTela> naviosTela = new ArrayList<>(bases.size());
		for (BaseNavioTela baseNavio : bases) {
			int i = baseNavio.indice();
			double px = navioPx[i];
			double py = navioPy[i];
			if (baseNavio.posicionado()) {
				AnimacaoDeslocamento animacao = baseNavio.navio().proprio() ? animacaoNavio
						: animacoesNavios.get(baseNavio.navio().jogador());
				if (animacao != null) {
					double progresso = progressoAnimacao(animacao);
					px = animacao.origemX() * largura * (1 - progresso) + px * progresso;
					py = animacao.origemY() * altura * (1 - progresso) + py * progresso;
				}
			}
			naviosTela.add(new NavioTela(i, baseNavio.navio(), px, py, sNavio, baseNavio.posicionado()));
		}
		return new LayoutBarcosTela(List.copyOf(npcsTela), List.copyOf(naviosTela));
	}

	private static String chaveDe(BaseNavioTela baseNavio) {
		return baseNavio.zona() == null || baseNavio.zona().isBlank()
				? "indice:" + baseNavio.indice()
				: baseNavio.zona().trim().toUpperCase(Locale.ROOT);
	}

	private void desenharNavios(Graphics2D g2, int largura, int altura, List<NavioTela> naviosTela) {
		if (naviosTela.isEmpty()) {
			return;
		}
		double base = Math.min(largura, altura);
		for (NavioTela item : naviosTela) {
			NavioRender navio = item.navio();
			double s = item.s();
			int indiceCor = indiceCorJogador(navio.jogador(), item.indice());
			Color cor = CORES_JOGADORES[indiceCor];
			BufferedImage spriteNavio = ArtesMermar.navio(indiceCor, navio.tipo());
			boolean emPorto = !"MAR".equalsIgnoreCase(navio.local());
			if (!item.posicionado()) {
				g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, Math.max(9, (int) Math.round(base * 0.016))));
				g2.setColor(new Color(0xE0B45C));
				g2.drawString(navio.jogador() + " (" + (emPorto ? "porto" : "mar") + " pendente)",
						(float) (item.px() - s), (float) (item.py() + s * 2.2f));
			}
			desenharNavioToken(g2, item.px(), item.py(), s, cor, navio.proprio(), emPorto, spriteNavio, true);
			g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(9, (int) Math.round(base * 0.016))));
			g2.setColor(cor);
			String rotulo = navio.jogador() + (emPorto ? " [porto]" : " [mar]");
			g2.drawString(rotulo, (float) (item.px() - s * 1.5), (float) (item.py() - s * 1.5));
		}
	}

	record NpcTela(int indice, NpcRender npc, double px, double py, double s, boolean posicionado) {
	}

	private static double raioDistribuicaoNpcs(double s, int quantidade) {
		if (quantidade <= 1) {
			return s * 2.0;
		}
		double seno = Math.sin(Math.PI / quantidade);
		return (s * DISTANCIA_MINIMA_NPCS) / (2.0 * seno);
	}

	List<NpcTela> calcularNpcsTela(int largura, int altura) {
		if (npcsRender.isEmpty()) {
			return List.of();
		}
		return calcularLayoutBarcosTela(largura, altura).npcs();
	}

	private void desenharNpcs(Graphics2D g2, int largura, int altura, List<NpcTela> npcsTela) {
		if (npcsTela.isEmpty()) {
			return;
		}
		double base = Math.min(largura, altura);
		Font fonte = new Font(Font.SANS_SERIF, Font.BOLD, Math.max(8, (int) Math.round(base * 0.014)));
		for (NpcTela item : npcsTela) {
			if (!item.posicionado()) {
				continue;
			}
			NpcRender npc = item.npc();
			double s = item.s();
			BufferedImage sprite = ArtesMermar.spriteNpc(npc.categoria(), npc.nacao(), npc.embarcacao());
			if (sprite == null) {
				sprite = ArtesMermar.navio(0, npc.embarcacao());
			}
			if (sprite != null) {
				desenharSprite(g2, sprite, item.px(), item.py(), s);
			} else {
				desenharNavioToken(g2, item.px(), item.py(), s, CORES_JOGADORES[0], false, false, null, false);
			}
			boolean daMissao = !npcMissaoAtivaId.isBlank() && npcMissaoAtivaId.equalsIgnoreCase(npc.id());
			if (daMissao) {
				double raio = Math.max(9.0, s * 1.55);
				g2.setColor(new Color(242, 208, 138, 230));
				g2.setStroke(new BasicStroke(Math.max(1.6f, (float) (s * 0.12))));
				g2.draw(new java.awt.geom.Ellipse2D.Double(item.px() - raio, item.py() - raio,
						raio * 2.0, raio * 2.0));
			}
			if (base >= 480) {
				g2.setFont(fonte);
				FontMetrics fm = g2.getFontMetrics();
				String rotulo = rotuloNpcCurto(npc);
				if (!rotulo.isBlank()) {
					desenharTextoComSombra(g2, rotulo,
							(float) (item.px() - fm.stringWidth(rotulo) / 2.0),
							(float) (item.py() + s * 1.9), COR_TEXTO);
				}
			}
		}
	}

	private static void desenharSprite(Graphics2D g2, BufferedImage sprite, double px, double py, double s) {
		Graphics2D tg = (Graphics2D) g2.create();
		try {
			tg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			double larguraMax = s * LARGURA_MAXIMA_SPRITE;
			double alturaMax = s * ALTURA_MAXIMA_SPRITE;
			double escala = Math.min(larguraMax / sprite.getWidth(), alturaMax / sprite.getHeight());
			int largura = (int) Math.round(sprite.getWidth() * escala);
			int altura = (int) Math.round(sprite.getHeight() * escala);
			tg.drawImage(sprite, (int) Math.round(px - largura / 2.0), (int) Math.round(py - altura / 2.0),
					largura, altura, null);
		} finally {
			tg.dispose();
		}
	}

	private static String rotuloNpcCurto(NpcRender npc) {
		String rotulo = npc.embarcacaoRotulo() == null ? "" : npc.embarcacaoRotulo().trim();
		if (rotulo.isBlank()) {
			rotulo = npc.capitao() == null ? "" : npc.capitao().trim();
		}
		if (rotulo.length() > 16) {
			return rotulo.substring(0, 14) + "…";
		}
		return rotulo;
	}

	private NpcTela npcNoPonto(int x, int y, int largura, int altura) {
		for (NpcTela item : calcularNpcsTela(largura, altura)) {
			if (!item.posicionado()) {
				continue;
			}
			double raio = Math.max(14, item.s() * 1.6);
			if (Math.hypot(x - item.px(), y - item.py()) <= raio) {
				return item;
			}
		}
		return null;
	}

	private NavioTela localizarMeuNavio(List<NavioTela> naviosTela) {
		for (NavioTela item : naviosTela) {
			if (item.navio().proprio()) {
				return item;
			}
		}
		return null;
	}

	private static boolean sobreNavio(NavioTela navio, int x, int y) {
		double raio = Math.max(18, navio.s() * 1.9);
		return Math.hypot(x - navio.px(), y - navio.py()) <= raio;
	}

	double[] posicaoAncoraZona(String zonaId, int largura, int altura) {
		int indice = indiceDaZona(zonaId);
		if (indice < 0) {
			return null;
		}
		LayoutZona layout = posicaoZona(zonasRender.get(indice), indice);
		if (layout == null) {
			return null;
		}
		AreaImagem imagem = areaImagem(largura, altura);
		return new double[] { imagem.px(layout.x()), imagem.py(layout.y()) };
	}

	private PortoRender portoNoPonto(int x, int y, int largura, int altura) {
		AreaImagem imagem = areaImagem(largura, altura);
		double base = Math.min(largura, altura);
		PortoRender maisProximo = null;
		double menorDistancia = Double.MAX_VALUE;
		for (PortoRender porto : portosRender) {
			PortoMapa posicao = posicaoPorto(porto, imagem, base);
			if (posicao == null) {
				continue;
			}
			BufferedImage imagemPorto = ArtesMermar.porto(porto.nacionalidade());
			double meiaLargura = imagemPorto == null ? posicao.raio() : imagemPorto.getWidth() / 2.0;
			double meiaAltura = imagemPorto == null ? posicao.raio() : imagemPorto.getHeight() / 2.0;
			double dx = x - posicao.px();
			double dy = y - posicao.py();
			if (Math.abs(dx) <= meiaLargura && Math.abs(dy) <= meiaAltura) {
				double distancia = dx * dx + dy * dy;
				if (distancia < menorDistancia) {
					menorDistancia = distancia;
					maisProximo = porto;
				}
			}
		}
		return maisProximo;
	}

	private ZonaRender zonaNoPonto(int x, int y, int largura, int altura) {
		AreaImagem imagem = areaImagem(largura, altura);
		double base = Math.min(largura, altura);
		double raioX = Math.max(20, base * 0.070) * 1.1;
		double raioY = Math.max(14, base * 0.050) * 1.1;
		ZonaRender melhor = null;
		double melhorDistancia = Double.MAX_VALUE;
		for (int i = 0; i < zonasRender.size(); i++) {
			ZonaRender zona = zonasRender.get(i);
			if (zona.transparencia() <= 0) {
				continue;
			}
			LayoutZona layout = posicaoZona(zona, i);
			if (layout == null) {
				continue;
			}
			double dx = (x - imagem.px(layout.x())) / raioX;
			double dy = (y - imagem.py(layout.y())) / raioY;
			double distancia = dx * dx + dy * dy;
			if (distancia <= 1.0 && distancia < melhorDistancia) {
				melhorDistancia = distancia;
				melhor = zona;
			}
		}
		return melhor;
	}

	private String tooltipNpcOuZona(NpcTela npc, ZonaRender zona) {
		if (npc != null && !npc.npc().id().isBlank()
				&& npc.npc().id().equalsIgnoreCase(npcMissaoAtivaId)) {
			String nomeCarta = missaoAtiva.getString("nome").orElse("");
			String capitao = npc.npc().capitao().isBlank() ? npc.npc().id() : npc.npc().capitao();
			return capitao + (nomeCarta.isBlank() ? " — missão ativa" : " — missão " + nomeCarta);
		}
		return tooltipZona(zona);
	}

	private String tooltipZona(ZonaRender zona) {
		if (zona == null) {
			return null;
		}
		String efeito = zona.efeitoLocal();
		boolean confirmado = zona.efeitoConfirmado();
		if ((efeito == null || efeito.isBlank()) && catalogo != null && catalogo.mapa() != null) {
			ZonaMapa zonaMapa = catalogo.mapa().zona(zona.id()).orElse(null);
			if (zonaMapa != null) {
				efeito = zonaMapa.efeitoLocal();
				confirmado = zonaMapa.efeitoConfirmado();
			}
		}
		if (efeito == null || efeito.isBlank()) {
			return null;
		}
		String nome = zona.nome().isBlank() ? zona.id() : zona.nome();
		return nome + " — Habilidade da zona: " + efeito + (confirmado ? "" : " (não confirmada)");
	}

	private void abrirMenuZona(ZonaRender zona) {
		int indice = indiceDaZona(zona.id());
		String nome = rotuloZona(zona, Math.max(0, indice));
		List<ModeloItemZona> itens = menuTabuleiro.itensZona(estadoMenu, zona.id());
		limparInteracaoBarra();
		menuAcoes.fechar();
		menuZona.abrir(zona.id(), nome, itens);
		menuZona.atualizarRotas(rotasParaZona(zona.id()));
	}

	/**
	 * Abre o menu flutuante de ações ancorado no navio do jogador. Usado pelos
	 * atalhos do painel lateral (imagem do capitão) e equivale ao clique no
	 * próprio navio no tabuleiro.
	 */
	@Override
	public boolean abrirMenuAcoes() {
		if (movimentoEmAndamento || barraAcoesAtiva) {
			return false;
		}
		NavioTela meu = localizarMeuNavio(calcularNaviosTela(getWidth(), getHeight()));
		if (meu == null) {
			return false;
		}
		limparInteracaoBarra();
		menuZona.fechar();
		menuAcoes.abrir();
		repaint();
		return true;
	}

	/**
	 * Abre o menu flutuante da zona indicada. Usado pelo card "Zona atual" do
	 * painel lateral e equivale ao clique na zona no tabuleiro.
	 */
	@Override
	public boolean abrirMenuZona(String zonaId) {
		if (zonaId == null || zonaId.isBlank()) {
			return false;
		}
		int indice = indiceDaZona(zonaId);
		if (indice < 0) {
			return false;
		}
		abrirMenuZona(zonasRender.get(indice));
		repaint();
		return true;
	}

	@Override
	public void receberClique(int x, int y, boolean botaoEsquerdo) {
		if (movimentoEmAndamento) {
			return;
		}
		int largura = getWidth();
		int altura = getHeight();
		if (largura <= 0 || altura <= 0) {
			return;
		}
		if (!botaoEsquerdo) {
			if (menuAcoes.isAberto()) {
				menuAcoes.fechar();
				repaint();
			}
			if (menuZona.isAberto()) {
				menuZona.fechar();
				repaint();
			}
			limparInteracaoBarra();
			return;
		}
		List<NavioTela> naviosTela = calcularNaviosTela(largura, altura);
		NavioTela meu = localizarMeuNavio(naviosTela);
		if (menuAcoes.isAberto()) {
			if (meu != null) {
				MenuAcoesFlutuante.Contexto contexto = construirContextoMenu(meu);
				menuAcoes.clicar(x, y, largura, altura, (int) Math.round(meu.px()),
						(int) Math.round(meu.py()), contexto, ouvinteMenuAcoes);
			} else {
				menuAcoes.fechar();
			}
			repaint();
			return;
		}
		if (menuZona.isAberto()) {
			String zonaDestino = menuZona.zonaId();
			double[] ancora = posicaoAncoraZona(menuZona.zonaId(), largura, altura);
			int ax = ancora == null ? 0 : (int) Math.round(ancora[0]);
			int ay = ancora == null ? 0 : (int) Math.round(ancora[1]);
			menuZona.clicar(x, y, largura, altura, ax, ay, destino -> {
				boolean disponivel = rotasParaZona(zonaDestino).stream()
						.anyMatch(rota -> rota.destino().rota().equals(destino.rota()));
				if (disponivel && ouvinteMenuAcoes != null) {
					ouvinteMenuAcoes.aoMover(destino);
				} else if (!disponivel) {
					LOG.warn("Rota para {} não está mais disponível: {}", zonaDestino, destino.rota());
				}
			});
			repaint();
			return;
		}
		if (barra.temSubmenu()) {
			MenuAcoesFlutuante.Contexto contexto = contextoMenuAtual();
			contextoBarra = contexto;
			if (!barra.clicarSubmenu(x, y, largura, largura, altura, contexto, ouvinteMenuAcoes)) {
				barra.fecharSubmenu();
			}
			sincronizarBarra();
			return;
		}
		if (pontoNaBarra(x, y)) {
			clicarNaBarra(x, y - topoBarra());
			return;
		}
		if (barra.isModoMover()) {
			ZonaRender zonaAlvo = zonaNoPonto(x, y, largura, altura);
			if (zonaAlvo == null) {
				PortoRender portoAlvo = portoNoPonto(x, y, largura, altura);
				if (portoAlvo != null) {
					int indiceZona = indiceDaZona(portoAlvo.zona());
					zonaAlvo = indiceZona >= 0 ? zonasRender.get(indiceZona) : null;
				}
			}
			if (zonaAlvo == null) {
				NpcTela npcAlvo = npcNoPonto(x, y, largura, altura);
				if (npcAlvo != null) {
					int indiceZona = indiceDaZona(npcAlvo.npc().zona());
					zonaAlvo = indiceZona >= 0 ? zonasRender.get(indiceZona) : null;
				}
			}
			if (zonaAlvo != null
					&& barra.clicarZona(zonaAlvo.id(), contextoMenuAtual(), ouvinteMenuAcoes)) {
				sincronizarBarra();
			}
			return;
		}
		if (meu != null && sobreNavio(meu, x, y)) {
			if (barraAcoesAtiva) {
				return;
			}
			limparInteracaoBarra();
			menuAcoes.abrir();
			repaint();
			return;
		}
		PortoRender porto = portoNoPonto(x, y, largura, altura);
		if (porto != null) {
			int indiceZona = indiceDaZona(porto.zona());
			if (indiceZona >= 0) {
				abrirMenuZona(zonasRender.get(indiceZona));
				repaint();
				return;
			}
		}
		NpcTela npc = npcNoPonto(x, y, largura, altura);
		if (npc != null) {
			int indiceZona = indiceDaZona(npc.npc().zona());
			if (indiceZona >= 0) {
				abrirMenuZona(zonasRender.get(indiceZona));
				repaint();
				return;
			}
		}
		ZonaRender zona = zonaNoPonto(x, y, largura, altura);
		if (zona != null) {
			abrirMenuZona(zona);
			repaint();
		}
	}

	@Override
	public void receberHover(int x, int y) {
		int largura = getWidth();
		int altura = getHeight();
		if (largura <= 0 || altura <= 0) {
			return;
		}
		List<NavioTela> naviosTela = calcularNaviosTela(largura, altura);
		NavioTela meu = localizarMeuNavio(naviosTela);
		if (menuAcoes.isAberto()) {
			if (meu == null) {
				menuAcoes.fechar();
				repaint();
				return;
			}
			MenuAcoesFlutuante.Contexto contexto = construirContextoMenu(meu);
			if (menuAcoes.moverMouse(x, y, largura, altura, (int) Math.round(meu.px()),
					(int) Math.round(meu.py()), contexto)) {
				repaint();
			}
			return;
		}
		if (menuZona.isAberto()) {
			double[] ancora = posicaoAncoraZona(menuZona.zonaId(), largura, altura);
			int ax = ancora == null ? 0 : (int) Math.round(ancora[0]);
			int ay = ancora == null ? 0 : (int) Math.round(ancora[1]);
			if (menuZona.moverMouse(x, y, largura, altura, ax, ay)) {
				repaint();
			}
			int indice = menuZona.itemSobMouse();
			boolean sobreItemClicavel = indice >= 0 && indice < menuZona.itens().size()
					&& menuZona.itens().get(indice).clicavel();
			MenuZonaFlutuante.Layout layout = menuZona.calcularLayout(largura, altura, ax, ay);
			sobreItemClicavel |= layout.acaoMover() != null && layout.acaoMover().contem(x, y);
			sobreItemClicavel |= layout.rotas().stream().anyMatch(item -> item.area().contem(x, y));
			setToolTipText(layout.rotas().stream().filter(item -> item.area().contem(x, y))
					.map(item -> String.join(" → ", item.rota().etapas())).findFirst().orElse(null));
			setCursor(sobreItemClicavel ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
					: Cursor.getDefaultCursor());
			return;
		}
		if (barra.temSubmenu()) {
			if (barra.moverMouseSubmenu(x, y, largura, largura, altura, contextoMenuAtual())) {
				repaint();
			}
			return;
		}
		if (pontoNaBarra(x, y)) {
			MenuAcoesFlutuante.Contexto contexto = contextoMenuAtual();
			int yLocal = y - topoBarra();
			boolean mudou = barra.moverMouseBarra(x, yLocal, largura, contexto);
			setToolTipText(barra.dicaEm(x, yLocal, largura, contexto));
			boolean sobreItem = barra.sobreItemBarra(x, yLocal, largura, contexto);
			setCursor(sobreItem ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
					: Cursor.getDefaultCursor());
			if (mudou) {
				repaint();
			}
			return;
		}
		ZonaRender zonaSobMouse = zonaNoPonto(x, y, largura, altura);
		NpcTela npcSobMouse = npcNoPonto(x, y, largura, altura);
		setToolTipText(tooltipNpcOuZona(npcSobMouse, zonaSobMouse));
		boolean sobre = (meu != null && sobreNavio(meu, x, y))
				|| portoNoPonto(x, y, largura, altura) != null
				|| npcNoPonto(x, y, largura, altura) != null
				|| zonaSobMouse != null;
		setCursor(sobre ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
	}

	@Override
	public void receberSaidaMouse() {
		if (menuAcoes.isAberto()) {
			menuAcoes.limparHover();
			repaint();
		}
		if (menuZona.isAberto()) {
			menuZona.limparHover();
			repaint();
		}
		barra.limparHover();
		setToolTipText(null);
		repaint();
	}

	@Override
	public boolean receberRoda(int x, int y, int rotacao) {
		if (menuZona.isAberto()) {
			double[] ancora = posicaoAncoraZona(menuZona.zonaId(), getWidth(), getHeight());
			if (ancora != null && menuZona.rolar(x, y, rotacao,
					getWidth(), getHeight(), (int) Math.round(ancora[0]), (int) Math.round(ancora[1]))) {
				repaint();
				return true;
			}
		}
		return false;
	}

	@Override
	public MenuAcoesFlutuante.Contexto contextoMenuAtual() {
		NavioTela meu = localizarMeuNavio(calcularNaviosTela(getWidth(), getHeight()));
		return meu == null ? MenuAcoesFlutuante.Contexto.vazio() : construirContextoMenu(meu);
	}

	@Override
	public List<ModeloItemZona> itensZona(String zonaId) {
		return menuTabuleiro.itensZona(estadoMenu, zonaId);
	}

	@Override
	public AncoraTela ancoraNavioProprio() {
		PosicaoNavioProprio posicao = posicaoNavioProprio();
		return posicao == null ? null : new AncoraTela(posicao.x(), posicao.y());
	}

	@Override
	public AncoraTela ancoraZona(String zonaId) {
		double[] posicao = posicaoAncoraZona(zonaId, getWidth(), getHeight());
		return posicao == null ? null : new AncoraTela(posicao[0], posicao[1]);
	}

	@Override
	public AncoraTela ancoraPorto(String portoId) {
		if (portoId == null || portoId.isBlank()) {
			return null;
		}
		PortoRender porto = null;
		for (PortoRender candidato : portosRender) {
			if (candidato.id().equals(portoId)) {
				porto = candidato;
				break;
			}
		}
		if (porto == null) {
			return null;
		}
		int largura = getWidth();
		int altura = getHeight();
		PortoMapa posicao = posicaoPorto(porto, areaImagem(largura, altura), Math.min(largura, altura));
		return posicao == null ? null : new AncoraTela(posicao.px(), posicao.py());
	}

	PosicaoNavioProprio posicaoNavioProprio() {
		NavioTela meu = localizarMeuNavio(calcularNaviosTela(getWidth(), getHeight()));
		return meu == null ? null
				: new PosicaoNavioProprio(meu.px(), meu.py(), Math.max(18, meu.s() * 1.9));
	}

	private void lerEnterroOuro(ObjetoApresentacao visaoPrivada) {
		ObjetoApresentacao recursos = visaoPrivada == null ? ObjetoApresentacao.empty()
				: visaoPrivada.getObject("recursos").orElse(ObjetoApresentacao.empty());
		podeEnterrarOuro = recursos.getBoolean("podeEnterrarOuro").orElse(true);
		motivoEnterrarOuro = recursos.getString("motivoEnterrarOuro").orElse("");
	}

	/**
	 * Lê da visão privada a marcação de elegibilidade calculada pelo domínio
	 * ({@code recursos.podeDeclararVitoria}); ausente equivale a não elegível.
	 */
	private void lerDeclararVitoria(ObjetoApresentacao visaoPrivada) {
		ObjetoApresentacao recursos = visaoPrivada == null ? ObjetoApresentacao.empty()
				: visaoPrivada.getObject("recursos").orElse(ObjetoApresentacao.empty());
		podeDeclararVitoria = recursos.getBoolean("podeDeclararVitoria").orElse(false);
	}

	private MenuAcoesFlutuante.Contexto construirContextoMenu(NavioTela meu) {
		NavioRender navio = meu.navio();
		return menuTabuleiro.contexto(estadoMenu, new ContextoMenuTabuleiro.NavioMenu(
				navio.jogador(), navio.zona(), navio.porto(), navio.local(), navio.proprio()));
	}

	@Override
	public List<MenuZonaFlutuante.Rota> rotasParaZona(String zonaId) {
		return menuTabuleiro.rotasParaZona(estadoMenu, contextoMenuAtual(), zonaId, movimentoEmAndamento);
	}

	private void lerRumor(ObjetoApresentacao visaoPrivada) {
		ObjetoApresentacao rumor = visaoPrivada == null ? null
				: visaoPrivada.getObject("recursos")
						.flatMap(recursos -> recursos.getObject("rumor")).orElse(null);
		rumorAtivo = rumor == null ? ObjetoApresentacao.empty() : rumor;
	}

	private void lerMissao(ObjetoApresentacao visaoPrivada) {
		ObjetoApresentacao missao = visaoPrivada == null ? null
				: visaoPrivada.getObject("recursos")
						.flatMap(recursos -> recursos.getObject("missao")).orElse(null);
		missaoAtiva = missao == null ? ObjetoApresentacao.empty() : missao;
		npcMissaoAtivaId = missaoAtiva.getString("npcMissao").orElse("").trim();
	}

	private void lerDecisao(ObjetoApresentacao visaoPrivada) {
		ObjetoApresentacao decisao = visaoPrivada == null ? null
				: visaoPrivada.getObject("decisaoPendente").orElse(null);
		decisaoPendente = decisao == null ? ObjetoApresentacao.empty() : decisao;
	}

	private void lerTripulacao(ObjetoApresentacao visaoPrivada) {
		tripulacaoDisponivel = false;
		tripulacaoAtual = 0;
		capacidadeTripulacao = 0;
		if (visaoPrivada == null) {
			return;
		}
		ObjetoApresentacao recursos = visaoPrivada.getObject("recursos").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao navio = recursos.getObject("navio").orElse(ObjetoApresentacao.empty());
		int capacidade = navio.getNumber("tripulacao").map(numero -> numero.intValue()).orElse(0);
		Optional<Integer> atual = recursos.getNumber("tripulacaoAtual")
				.map(numero -> numero.intValue());
		if (capacidade <= 0 && atual.isEmpty()) {
			return;
		}
		capacidadeTripulacao = Math.max(0, capacidade);
		tripulacaoAtual = atual.orElse(capacidadeTripulacao);
		tripulacaoDisponivel = true;
	}

	private void lerCargaParaVenda(ObjetoApresentacao visaoPrivada) {
		temMercadoriaParaVender = TelaVendaMercadoria.temMercadoriaParaVenderNaVisao(visaoPrivada);
	}

	private static Set<String> lerAlvosRastreados(ObjetoApresentacao visaoPublica) {
		ObjetoApresentacao turno = visaoPublica.getObject("turno").orElse(ObjetoApresentacao.empty());
		ListaApresentacao array = turno.getArray("alvosRastreados").orElse(ListaApresentacao.empty());
		Set<String> alvos = new java.util.LinkedHashSet<>();
		for (ValorApresentacao valor : array.values()) {
			if (valor instanceof TextoApresentacao texto && !texto.value().isBlank()) {
				alvos.add(texto.value().trim());
			} else if (valor != null) {
				String alvo = String.valueOf(valor.toJavaObject()).trim();
				if (!alvo.isBlank() && !"null".equals(alvo)) {
					alvos.add(alvo);
				}
			}
		}
		return Set.copyOf(alvos);
	}

	private int indiceCorJogador(String jogador, int fallback) {
		int indice = jogador == null ? -1 : jogadoresOrdem.indexOf(jogador);
		if (indice < 0) {
			indice = fallback;
		}
		return Math.floorMod(indice, CORES_JOGADORES.length);
	}

	static void desenharNavioToken(Graphics2D g2, double px, double py, double s, Color cor, boolean proprio,
			boolean emPorto, BufferedImage sprite, boolean fundoColorido) {
		Graphics2D tg = (Graphics2D) g2.create();
		try {
			if (fundoColorido && cor != null) {
				tg.setColor(new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), ALFA_FUNDO_NAVIO));
				tg.fill(new Ellipse2D.Double(px - s * 1.5, py - s * 1.5, s * 3, s * 3));
			}
			if (emPorto) {
				tg.setColor(new Color(0xF2D08A));
				tg.setStroke(new BasicStroke(1.6f));
				tg.draw(new Ellipse2D.Double(px - s * 1.7, py - s * 1.7, s * 3.4, s * 3.4));
			} else {
				tg.setColor(new Color(127, 211, 239, 150));
				tg.setStroke(new BasicStroke(1.4f));
				double onda = s * 1.8;
				Path2D.Double mar = new Path2D.Double();
				mar.moveTo(px - onda, py + s * 1.2);
				mar.quadTo(px - onda / 2, py + s * 0.7, px, py + s * 1.2);
				mar.quadTo(px + onda / 2, py + s * 1.7, px + onda, py + s * 1.2);
				tg.draw(mar);
			}
			if (proprio) {
				tg.setColor(new Color(0xFFFFFF));
				tg.setStroke(new BasicStroke(1.6f));
				tg.draw(new Ellipse2D.Double(px - s * 1.7, py - s * 1.7, s * 3.4, s * 3.4));
			}
			if (sprite != null) {
				tg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
				double larguraMax = s * LARGURA_MAXIMA_SPRITE;
				double alturaMax = s * ALTURA_MAXIMA_SPRITE;
				double escala = Math.min(larguraMax / sprite.getWidth(), alturaMax / sprite.getHeight());
				int largura = (int) Math.round(sprite.getWidth() * escala);
				int altura = (int) Math.round(sprite.getHeight() * escala);
				tg.drawImage(sprite, (int) Math.round(px - largura / 2.0), (int) Math.round(py - altura / 2.0),
						largura, altura, null);
				return;
			}
			tg.translate(px, py);
			Path2D.Double casco = new Path2D.Double();
			casco.moveTo(-s, -s * 0.35);
			casco.lineTo(s * 0.55, -s * 0.45);
			casco.lineTo(s, 0);
			casco.lineTo(s * 0.55, s * 0.45);
			casco.lineTo(-s, s * 0.35);
			casco.closePath();
			tg.setColor(cor);
			tg.fill(casco);
			tg.setColor(new Color(0x2B2017));
			tg.setStroke(new BasicStroke(1.1f));
			tg.draw(casco);

			Path2D.Double vela = new Path2D.Double();
			vela.moveTo(-s * 0.15, -s * 0.15);
			vela.lineTo(-s * 0.15, -s * 1.25);
			vela.lineTo(s * 0.55, -s * 0.15);
			vela.closePath();
			tg.setColor(new Color(0xF3EAD4));
			tg.fill(vela);
			tg.setColor(new Color(0x4A321A));
			tg.draw(vela);
		} finally {
			tg.dispose();
		}
	}

	private int indiceDaZona(String zonaId) {
		if (zonaId == null || zonaId.isBlank()) {
			return -1;
		}
		for (int i = 0; i < zonasRender.size(); i++) {
			if (zonasRender.get(i).id().equals(zonaId)) {
				return i;
			}
		}
		return -1;
	}

	private LayoutZona posicaoZona(ZonaRender zona, int indice) {
		if (zona == null) {
			return null;
		}
		LayoutZona estatico = posicaoZona(zona.id(), zona.nome(), indice);
		if (zona.x() != null && zona.y() != null) {
			double[] porto = null;
			if (zona.portoX() != null && zona.portoY() != null) {
				porto = new double[] { zona.portoX() / IMAGEM_LARGURA, zona.portoY() / IMAGEM_ALTURA };
			} else if (estatico != null) {
				porto = estatico.porto();
			}
			return new LayoutZona(zona.id(), zona.nome(), zona.x() / IMAGEM_LARGURA,
					zona.y() / IMAGEM_ALTURA, porto, zona.transparencia());
		}
		if (estatico == null) {
			return null;
		}
		return new LayoutZona(estatico.id(), estatico.nome(), estatico.x(), estatico.y(), estatico.porto(),
				zona.transparencia());
	}

	private LayoutZona posicaoZona(String zonaId, String nome, int indice) {
		if (zonaId == null && (nome == null || nome.isBlank())) {
			return null;
		}
		LayoutZona layout = localizarLayout(zonaId, nome);
		if (layout != null) {
			return layout;
		}
		if (indice < 0) {
			return null;
		}
		double[] centro = CENTROS_ZONAS[Math.floorMod(indice, TOTAL_ZONAS)];
		return new LayoutZona(zonaId == null ? "" : zonaId, nome == null ? "" : nome, centro[0], centro[1], null,
				TRANSPARENCIA_PADRAO);
	}

	private static Double numeroOpcional(ObjetoApresentacao objeto, String campo) {
		return objeto.getNumber(campo).map(valor -> valor.doubleValue()).orElse(null);
	}

	private static LayoutZona localizarPortoPorId(String portoId) {
		if (portoId != null && portoId.length() > 1 && (portoId.charAt(0) == 'P' || portoId.charAt(0) == 'p')) {
			try {
				int numero = Integer.parseInt(portoId.substring(1));
				if (numero >= 1 && numero <= LAYOUT_ZONAS.size()) {
					return LAYOUT_ZONAS.get(numero - 1);
				}
			} catch (NumberFormatException ignored) {
			}
		}
		return null;
	}

	String rotuloZona(ZonaRender zona, int indice) {
		return rotuloZona(zona.id(), zona.nome(), indice);
	}

	String rotuloZona(String zonaId, String nomeZonaOriginal, int indice) {
		String nome = RotulosMapa.nomeZona(catalogo, zonaId, nomeZonaOriginal);
		if (!RotulosMapa.textoInvalido(nome, zonaId)) {
			return nome;
		}
		LayoutZona layout = localizarLayout(zonaId, null);
		if (layout != null) {
			return layout.nome();
		}
		if (indice >= 0 && indice < LAYOUT_ZONAS.size()) {
			return LAYOUT_ZONAS.get(indice).nome();
		}
		return nome.isBlank() ? String.format("Zona %02d", indice + 1) : nome;
	}

	String rotuloPorto(PortoRender porto) {
		return rotuloPorto(porto.id(), porto.nome(), porto.zona());
	}

	String rotuloPorto(String portoId, String portoNome, String portoZona) {
		int indiceZona = indiceDaZona(portoZona);
		String nomeZona = indiceZona >= 0 ? zonasRender.get(indiceZona).nome() : "";
		nomeZona = RotulosMapa.nomeZona(catalogo, portoZona, nomeZona);
		if (RotulosMapa.textoInvalido(nomeZona, portoZona)) {
			LayoutZona layout = localizarLayout(portoZona, portoNome);
			if (layout != null) {
				nomeZona = layout.nome();
			}
		}
		if (RotulosMapa.textoInvalido(nomeZona, portoZona)) {
			return portoNome;
		}
		return nomeZona;
	}

	private void desenharOndas(Graphics2D g2, int largura, int altura) {
		g2.setColor(COR_ONDA);
		g2.setStroke(new BasicStroke(1f));
		int linhas = 7;
		for (int i = 1; i <= linhas; i++) {
			double y = altura * (i / (double) (linhas + 1));
			Path2D.Double onda = new Path2D.Double();
			onda.moveTo(0, y);
			int passos = 8;
			for (int p = 1; p <= passos; p++) {
				double x0 = largura * ((p - 1) / (double) passos);
				double x1 = largura * (p / (double) passos);
				double amplitude = (p % 2 == 0 ? 6 : -6);
				onda.quadTo((x0 + x1) / 2.0, y + amplitude, x1, y);
			}
			g2.draw(onda);
		}
	}

	private void desenharToken(Graphics2D g2, int largura, int altura) {
		PosicaoRota posicao = posicaoToken();
		AreaImagem imagem = areaImagem(largura, altura);
		double base = Math.min(largura, altura);
		double px = imagem.px(posicao.x());
		double py = imagem.py(posicao.y());
		double angulo = Math.atan2(posicao.dy() * imagem.altura(), posicao.dx() * imagem.largura());
		double s = Math.max(8, base * 0.028);

		Graphics2D tg = (Graphics2D) g2.create();
		try {
			tg.setColor(new Color(255, 255, 255, 40));
			tg.fill(new Ellipse2D.Double(px - s * 1.5, py - s * 1.5, s * 3, s * 3));
			BufferedImage sprite = ArtesMermar.navio(2, "Escuna");
			if (sprite != null) {
				tg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
				double larguraMax = s * LARGURA_MAXIMA_SPRITE;
				double alturaMax = s * ALTURA_MAXIMA_SPRITE;
				double escala = Math.min(larguraMax / sprite.getWidth(), alturaMax / sprite.getHeight());
				int larguraSprite = (int) Math.round(sprite.getWidth() * escala);
				int alturaSprite = (int) Math.round(sprite.getHeight() * escala);
				if (Math.cos(angulo) < 0) {
					tg.translate(px, py);
					tg.scale(-1, 1);
					tg.drawImage(sprite, -larguraSprite / 2, -alturaSprite / 2, larguraSprite, alturaSprite, null);
				} else {
					tg.drawImage(sprite, (int) Math.round(px - larguraSprite / 2.0),
							(int) Math.round(py - alturaSprite / 2.0), larguraSprite, alturaSprite, null);
				}
				return;
			}
			tg.translate(px, py);
			tg.rotate(angulo);

			Path2D.Double casco = new Path2D.Double();
			casco.moveTo(-s, -s * 0.35);
			casco.lineTo(s * 0.55, -s * 0.45);
			casco.lineTo(s, 0);
			casco.lineTo(s * 0.55, s * 0.45);
			casco.lineTo(-s, s * 0.35);
			casco.closePath();
			tg.setColor(new Color(0xC9975B));
			tg.fill(casco);
			tg.setColor(new Color(0x4A321A));
			tg.setStroke(new BasicStroke(1.2f));
			tg.draw(casco);

			Path2D.Double vela = new Path2D.Double();
			vela.moveTo(-s * 0.15, -s * 0.15);
			vela.lineTo(-s * 0.15, -s * 1.35);
			vela.lineTo(s * 0.55, -s * 0.15);
			vela.closePath();
			tg.setColor(new Color(0xF3EAD4));
			tg.fill(vela);
			tg.setColor(new Color(0x4A321A));
			tg.draw(vela);
		} finally {
			tg.dispose();
		}
	}

	private static void aplicarHints(Graphics2D g2) {
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
	}
}
