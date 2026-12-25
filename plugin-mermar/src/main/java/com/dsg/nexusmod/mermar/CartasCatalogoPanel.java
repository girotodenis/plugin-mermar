package com.dsg.nexusmod.mermar;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.font.LineBreakMeasurer;
import java.awt.font.TextAttribute;
import java.awt.font.TextLayout;
import java.awt.geom.Path2D;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.text.AttributedString;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.JToolTip;
import javax.swing.UIManager;

import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;

/**
 * Tela de catálogo em cartões ilustrados: um cartão por carta do tipo
 * selecionado (ou por embarcação, na tela Barcos). O cartão segue o layout de
 * {@code docs/plano-plugin-mermar/arte/cartas.png}: ilustração no topo com
 * medalhão, moldura dourada e pergaminho com o texto; abaixo ficam os destaques
 * numéricos e os atributos estruturados do catálogo.
 */
final class CartasCatalogoPanel extends JPanel implements Scrollable {

	private static final long serialVersionUID = 1L;

	private static final Color OURO = new Color(0xD9B45F);
	private static final Color OURO_CLARO = new Color(0xF0D48A);
	private static final Color CARTA_TOPO = new Color(0x0C2836);
	private static final Color CARTA_BASE = new Color(0x123B49);
	private static final Color TEXTO_CLARO = new Color(0xDDE6E8);
	private static final Color TEXTO_SUAVE = new Color(0x9FB4BB);
	private static final Color PERGAMINHO_CLARO = new Color(0xF7EBD1);
	private static final Color PERGAMINHO_ESCURO = new Color(0xE6D2A8);
	private static final Color TINTA = new Color(0x3A2A17);
	private static final Color SELO = new Color(0xE0B45C);

	static final int LARGURA_CARTA = 290;
	static final int ALTURA_CARTA = 480;
	static final int ESPACO_CARTA = 14;
	private static final int CAPA_ALTURA = 112;

	private final JLabel resumoLabel = new JLabel();
	private final JPanel grade = new JPanel();
	private final List<CartasCatalogo.Dados> dados;
	private final List<CardCarta> cartoes = new ArrayList<>();

	CartasCatalogoPanel(Catalogo catalogo, TipoCarta tipo) {
		this(CartasCatalogo.deCartas(catalogo, tipo), CartasCatalogo.tituloTela(tipo),
				CartasCatalogo.unidadeTela(tipo));
	}

	/** Construtor da tela Barcos (embarcações do catálogo). */
	CartasCatalogoPanel(Catalogo catalogo) {
		this(CartasCatalogo.deNavios(catalogo), "Barcos", "embarcações");
	}

	private CartasCatalogoPanel(List<CartasCatalogo.Dados> dados, String titulo, String unidade) {
		this.dados = List.copyOf(Objects.requireNonNull(dados, "dados do catálogo são obrigatórios"));
		setLayout(new BorderLayout(0, 10));
		setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

		PaletaTela paleta = PaletaTela.atual();
		JPanel topo = new JPanel();
		topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
		topo.setOpaque(false);
		JLabel tituloLabel = new JLabel(titulo);
		tituloLabel.setFont(fonteSerif(Font.BOLD, 20f));
		tituloLabel.setForeground(paleta.texto());
		tituloLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		resumoLabel.setFont(fonteBase(Font.PLAIN, 11.5f));
		resumoLabel.setForeground(paleta.suave());
		resumoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		topo.add(tituloLabel);
		topo.add(Box.createVerticalStrut(2));
		topo.add(resumoLabel);
		add(topo, BorderLayout.NORTH);

		grade.setOpaque(false);
		grade.setLayout(new GradeCartas());
		for (CartasCatalogo.Dados dado : this.dados) {
			CardCarta cartao = new CardCarta(dado);
			cartoes.add(cartao);
			grade.add(cartao);
		}
		grade.addComponentListener(new ComponentAdapter() {
			@Override
			public void componentResized(ComponentEvent e) {
				grade.revalidate();
			}
		});
		add(grade, BorderLayout.CENTER);
		atualizarResumo(unidade);
	}

	private void atualizarResumo(String unidade) {
		int total = dados.size();
		int placeholders = (int) dados.stream().filter(CartasCatalogo.Dados::placeholder).count();
		int eventos = (int) dados.stream().filter(d -> d.subtitulo().endsWith("· Evento")).count();
		int npcs = (int) dados.stream().filter(d -> d.subtitulo().endsWith("· NPC")).count();
		StringBuilder texto = new StringBuilder();
		texto.append(total).append(' ').append(unidade).append(" no catálogo");
		if (eventos > 0 || npcs > 0) {
			texto.append(" (").append(eventos).append(" eventos e ").append(npcs).append(" NPCs)");
		}
		if (placeholders > 0) {
			texto.append(" · ").append(placeholders).append(" em placeholder (conteúdo provisório)");
		}
		resumoLabel.setText(texto.toString());
	}

	int totalCartoes() {
		return cartoes.size();
	}

	List<String> idsCartoes() {
		return dados.stream().map(CartasCatalogo.Dados::id).toList();
	}

	String textoResumo() {
		return resumoLabel.getText();
	}

	List<CartasCatalogo.Dados> dados() {
		return dados;
	}

	CartasCatalogo.Dados dado(String id) {
		if (id == null) {
			return null;
		}
		return dados.stream().filter(d -> d.id().equals(id)).findFirst().orElse(null);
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
		return 96;
	}

	@Override
	public boolean getScrollableTracksViewportWidth() {
		return true;
	}

	@Override
	public boolean getScrollableTracksViewportHeight() {
		return false;
	}

	private static int colunasParaLargura(int largura) {
		if (largura <= 0) {
			return 3;
		}
		return Math.max(1, (largura + ESPACO_CARTA) / (LARGURA_CARTA + ESPACO_CARTA));
	}

	/** Distribui os cartões de tamanho fixo em quantas colunas couberem na largura. */
	private static final class GradeCartas implements LayoutManager {

		@Override
		public void addLayoutComponent(String name, Component comp) {
		}

		@Override
		public void removeLayoutComponent(Component comp) {
		}

		@Override
		public Dimension preferredLayoutSize(Container parent) {
			int largura = parent.getWidth() > 0 ? parent.getWidth()
					: 3 * LARGURA_CARTA + 2 * ESPACO_CARTA;
			int colunas = colunasParaLargura(largura);
			int total = parent.getComponentCount();
			int linhas = total == 0 ? 0 : (total + colunas - 1) / colunas;
			int altura = linhas == 0 ? 0 : linhas * ALTURA_CARTA + (linhas - 1) * ESPACO_CARTA;
			return new Dimension(largura, altura);
		}

		@Override
		public Dimension minimumLayoutSize(Container parent) {
			return preferredLayoutSize(parent);
		}

		@Override
		public void layoutContainer(Container parent) {
			int total = parent.getComponentCount();
			if (total == 0) {
				return;
			}
			int largura = parent.getWidth();
			int colunas = colunasParaLargura(largura);
			int larguraGrade = colunas * LARGURA_CARTA + (colunas - 1) * ESPACO_CARTA;
			int xInicial = Math.max(0, (largura - larguraGrade) / 2);
			for (int i = 0; i < total; i++) {
				int linha = i / colunas;
				int coluna = i % colunas;
				int x = xInicial + coluna * (LARGURA_CARTA + ESPACO_CARTA);
				int y = linha * (ALTURA_CARTA + ESPACO_CARTA);
				parent.getComponent(i).setBounds(x, y, LARGURA_CARTA, ALTURA_CARTA);
			}
		}
	}

	/** Cria o mesmo cartão ilustrado do catálogo para pré-visualizações (ex.: tooltip). */
	static JComponent criarCartaoCarta(CartasCatalogo.Dados dado) {
		return new CardCarta(dado);
	}

	static JToolTip criarTooltipCarta(CartasCatalogo.Dados dado) {
		JComponent cartao = criarCartaoCarta(dado);
		cartao.setToolTipText(null);
		return new TooltipCarta(cartao);
	}

	static final class RotuloCarta extends JLabel {

		private static final long serialVersionUID = 1L;

		private transient CartasCatalogo.Dados dado;
		private transient JPopupMenu previaAberta;

		RotuloCarta() {
			addMouseListener(new MouseAdapter() {
				@Override
				public void mouseClicked(MouseEvent evento) {
					if (SwingUtilities.isLeftMouseButton(evento)) {
						alternarPrevia();
					}
				}
			});
		}

		void definirCarta(String texto, CartasCatalogo.Dados dados, String dica) {
			setText(texto);
			dado = dados;
			setToolTipText(dica);
			setCursor(dados == null ? Cursor.getDefaultCursor() : Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		}

		@Override
		public JToolTip createToolTip() {
			return dado == null ? super.createToolTip() : criarTooltipCarta(dado);
		}

		private void alternarPrevia() {
			if (dado == null) {
				return;
			}
			if (previaAberta != null && previaAberta.isVisible()) {
				previaAberta.setVisible(false);
				return;
			}
			JPopupMenu previa = new JPopupMenu();
			previa.setBorder(BorderFactory.createEmptyBorder());
			previa.add(criarCartaoCarta(dado));
			previaAberta = previa;
			previa.show(this, 0, getHeight());
		}
	}

	private static final class TooltipCarta extends JToolTip {

		private static final long serialVersionUID = 1L;

		private final JComponent conteudo;

		TooltipCarta(JComponent conteudo) {
			this.conteudo = conteudo;
			setLayout(new BorderLayout());
			setBorder(BorderFactory.createEmptyBorder());
			setOpaque(false);
			add(conteudo, BorderLayout.CENTER);
		}

		@Override
		public void setTipText(String tipText) {
			// A imagem completa da carta substitui o texto padrão da dica.
		}

		@Override
		public Dimension getPreferredSize() {
			return conteudo.getPreferredSize();
		}
	}

	private static final class CardCarta extends JPanel {

		private static final long serialVersionUID = 1L;

		private final CartasCatalogo.Dados dado;

		CardCarta(CartasCatalogo.Dados dado) {
			this.dado = dado;
			setOpaque(false);
			setLayout(new BorderLayout());
			setBorder(BorderFactory.createEmptyBorder(8, 8, 13, 8));
			Dimension fixa = new Dimension(LARGURA_CARTA, ALTURA_CARTA);
			setPreferredSize(fixa);
			setMinimumSize(fixa);
			setMaximumSize(fixa);

			add(new CapaCarta(dado), BorderLayout.NORTH);

			JPanel corpo = new JPanel();
			corpo.setLayout(new BoxLayout(corpo, BoxLayout.Y_AXIS));
			corpo.setOpaque(false);
			corpo.setBorder(BorderFactory.createEmptyBorder(7, 2, 0, 2));

			TextoQuebrado tituloCard = new TextoQuebrado(dado.titulo(), fonteSerif(Font.BOLD, 15.5f), OURO_CLARO, 240);
			tituloCard.setAlignmentX(Component.LEFT_ALIGNMENT);
			corpo.add(tituloCard);
			corpo.add(Box.createVerticalStrut(3));

			JPanel linhaId = new JPanel(new BorderLayout(6, 0));
			linhaId.setOpaque(false);
			linhaId.setAlignmentX(Component.LEFT_ALIGNMENT);
			linhaId.setMaximumSize(new Dimension(Integer.MAX_VALUE, 17));
			JLabel idLabel = new JLabel(dado.subtitulo());
			idLabel.setFont(fonteBase(Font.PLAIN, 9f));
			idLabel.setForeground(TEXTO_SUAVE);
			linhaId.add(idLabel, BorderLayout.WEST);
			if (dado.placeholder()) {
				linhaId.add(new SeloProvisorio(), BorderLayout.EAST);
			}
			corpo.add(linhaId);
			corpo.add(Box.createVerticalStrut(6));

			Pergaminho pergaminho = new Pergaminho(dado.texto());
			pergaminho.setAlignmentX(Component.LEFT_ALIGNMENT);
			corpo.add(pergaminho);

			if (!dado.destaques().isEmpty()) {
				corpo.add(Box.createVerticalStrut(6));
				ChipsView chips = new ChipsView(dado.destaques());
				chips.setAlignmentX(Component.LEFT_ALIGNMENT);
				corpo.add(chips);
			}

			if (!dado.atributos().isEmpty()) {
				corpo.add(Box.createVerticalStrut(7));
				for (int i = 0; i < dado.atributos().size(); i++) {
					CartasCatalogo.Atributo atributo = dado.atributos().get(i);
					LinhaAtributo linha = new LinhaAtributo(atributo.rotulo(), atributo.valor());
					linha.setAlignmentX(Component.LEFT_ALIGNMENT);
					corpo.add(linha);
					if (i + 1 < dado.atributos().size()) {
						corpo.add(Box.createVerticalStrut(3));
					}
				}
			}

			add(corpo, BorderLayout.CENTER);
			String dica = dado.id();
			if (!dado.pendencias().isBlank()) {
				dica += " · Pendências: " + dado.pendencias();
			}
			setToolTipText(dica);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			int w = getWidth();
			int h = getHeight();
			if (w > 0 && h > 0) {
				g2.setColor(new Color(0, 0, 0, 55));
				g2.fill(new RoundRectangle2D.Float(4, 5, w - 6, h - 6, 18, 18));
				g2.setPaint(new GradientPaint(0, 3, CARTA_TOPO, 0, Math.max(4, h - 3), CARTA_BASE));
				g2.fill(new RoundRectangle2D.Float(2, 2, w - 4, h - 4, 18, 18));
				g2.setColor(OURO);
				g2.setStroke(new BasicStroke(1.6f));
				g2.draw(new RoundRectangle2D.Float(2, 2, w - 4, h - 4, 18, 18));
			}
			g2.dispose();
			super.paintComponent(g);
		}

		@Override
		public void paint(Graphics g) {
			super.paint(g);
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			int w = getWidth();
			int h = getHeight();
			if (w > 30 && h > 30) {
				for (int[] canto : new int[][] { { 12, 12 }, { w - 12, 12 }, { 12, h - 12 }, { w - 12, h - 12 } }) {
					g2.setColor(new Color(0xC9A44C));
					g2.fillOval(canto[0] - 3, canto[1] - 3, 7, 7);
					g2.setColor(new Color(0x0C2836));
					g2.fillOval(canto[0] - 1, canto[1] - 1, 3, 3);
				}
				desenharAncora(g2, w / 2, h - 8, 5, OURO);
			}
			g2.dispose();
		}
	}

	private static final class CapaCarta extends JComponent {

		private static final long serialVersionUID = 1L;

		private final CartasCatalogo.Dados dado;

		CapaCarta(CartasCatalogo.Dados dado) {
			this.dado = dado;
			setPreferredSize(new Dimension(LARGURA_CARTA - 16, CAPA_ALTURA));
			setMinimumSize(new Dimension(120, CAPA_ALTURA));
			setMaximumSize(new Dimension(Integer.MAX_VALUE, CAPA_ALTURA));
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			int w = getWidth();
			int h = getHeight();
			if (w <= 0 || h <= 0) {
				g2.dispose();
				return;
			}
			Shape recorte = new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 14, 14);
			Shape anterior = g2.getClip();
			g2.clip(recorte);
			if (!desenharImagem(g2, w, h)) {
				desenharCenaVetorial(g2, w, h, dado.arte());
			}
			g2.setPaint(new GradientPaint(0, h * 0.45f, new Color(0, 0, 0, 0), 0, h, new Color(0, 16, 26, 165)));
			g2.fillRect(0, 0, w, h);
			g2.setClip(anterior);
			g2.setColor(OURO);
			g2.setStroke(new BasicStroke(1.6f));
			g2.draw(recorte);

			desenharMedalhao(g2, w, dado.arte());
			desenharTokenCarga(g2, w, h, dado.mercadoria());
			g2.dispose();
		}

		private boolean desenharImagem(Graphics2D g2, int w, int h) {
			BufferedImage imagem = ArtesMermar.arteCarta(dado.arte());
			if (imagem == null) {
				return false;
			}
			double escala = Math.max(w / (double) imagem.getWidth(), h / (double) imagem.getHeight());
			int largura = (int) Math.ceil(imagem.getWidth() * escala);
			int altura = (int) Math.ceil(imagem.getHeight() * escala);
			int x = (w - largura) / 2;
			int y = (h - altura) / 2;
			g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			g2.drawImage(imagem, x, y, largura, altura, null);
			return true;
		}

		private static void desenharCenaVetorial(Graphics2D g2, int w, int h, String arte) {
			Color ceu = switch (arte == null ? "" : arte) {
				case "evento" -> new Color(0x182E48);
				case "rumor" -> new Color(0x3A2418);
				case "gloria" -> new Color(0x2C6FA6);
				case "carga" -> new Color(0x4A90C2);
				default -> new Color(0x2C86B8);
			};
			Color mar = switch (arte == null ? "" : arte) {
				case "evento" -> new Color(0x0E2238);
				case "rumor" -> new Color(0x281810);
				default -> new Color(0x1C7F9E);
			};
			g2.setPaint(new GradientPaint(0, 0, ceu, 0, h, mar));
			g2.fillRect(0, 0, w, h);
			g2.setColor(new Color(255, 255, 255, 36));
			for (int i = 0; i < 4; i++) {
				int y = (int) (h * (0.55 + i * 0.1));
				g2.drawArc(-20, y, w + 40, 24, 0, 180);
			}
			desenharEmblema(g2, arte, w / 2, (int) (h * 0.46), Math.min(w, h) / 4, new Color(0xE7C877));
		}

		private static void desenharMedalhao(Graphics2D g2, int w, String arte) {
			int cx = w / 2;
			int cy = 15;
			int r = 14;
			g2.setColor(new Color(0x0B2431));
			g2.fillOval(cx - r, cy - r, r * 2, r * 2);
			g2.setColor(OURO);
			g2.setStroke(new BasicStroke(2f));
			g2.drawOval(cx - r, cy - r, r * 2, r * 2);
			desenharEmblema(g2, arte, cx, cy, r - 5, OURO_CLARO);
		}

		private static void desenharTokenCarga(Graphics2D g2, int w, int h, String mercadoria) {
			if (mercadoria == null || mercadoria.isBlank()) {
				return;
			}
			BufferedImage token = ArtesMermar.tokenCarga(mercadoria);
			if (token == null) {
				return;
			}
			int lado = 44;
			int x = w - lado - 8;
			int y = h - lado - 8;
			g2.setColor(new Color(0x0B2431));
			g2.fillOval(x - 3, y - 3, lado + 6, lado + 6);
			g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			g2.drawImage(token, x, y, lado, lado, null);
			g2.setColor(OURO);
			g2.setStroke(new BasicStroke(1.6f));
			g2.drawOval(x - 3, y - 3, lado + 6, lado + 6);
		}
	}

	private static void desenharEmblema(Graphics2D g2, String arte, int cx, int cy, int r, Color cor) {
		int raio = Math.max(4, r);
		Graphics2D g = (Graphics2D) g2.create();
		g.setColor(cor);
		g.setStroke(new BasicStroke(Math.max(1.2f, raio / 7f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		switch (arte == null ? "" : arte) {
			case "evento" -> {
				g.fillOval(cx - raio, cy - raio / 3, raio, raio);
				g.fillOval(cx - raio / 2, cy - raio * 2 / 3, raio * 6 / 5, raio * 6 / 5);
				g.fillOval(cx + raio / 4, cy - raio / 3, raio * 3 / 4, raio);
				Path2D raioLuz = new Path2D.Float();
				raioLuz.moveTo(cx + raio / 4, cy + raio / 4);
				raioLuz.lineTo(cx - raio / 5, cy + raio);
				raioLuz.lineTo(cx + raio / 6, cy + raio);
				raioLuz.lineTo(cx - raio / 6, cy + raio * 3 / 2);
				raioLuz.lineTo(cx + raio * 2 / 5, cy + raio * 4 / 5);
				raioLuz.lineTo(cx + raio / 10, cy + raio * 4 / 5);
				raioLuz.closePath();
				g.fill(raioLuz);
			}
			case "gloria" -> {
				Path2D estrela = new Path2D.Float();
				for (int i = 0; i < 8; i++) {
					double angulo = Math.PI / 4 * i - Math.PI / 2;
					double comprimento = i % 2 == 0 ? raio : raio / 2.6;
					double x = cx + Math.cos(angulo) * comprimento;
					double y = cy + Math.sin(angulo) * comprimento;
					if (i == 0) {
						estrela.moveTo(x, y);
					} else {
						estrela.lineTo(x, y);
					}
				}
				estrela.closePath();
				g.fill(estrela);
			}
			case "carga" -> {
				g.drawRect(cx - raio * 3 / 4, cy - raio * 3 / 4, raio * 3 / 2, raio * 3 / 2);
				g.drawLine(cx - raio * 3 / 4, cy - raio / 4, cx + raio * 3 / 4, cy - raio / 4);
				g.drawLine(cx - raio * 3 / 4, cy + raio / 4, cx + raio * 3 / 4, cy + raio / 4);
			}
			case "missao" -> {
				g.rotate(Math.toRadians(-35), cx, cy);
				g.fillRoundRect(cx - raio, cy - raio / 4, raio * 18 / 10, raio / 2, 3, 3);
				g.fillRoundRect(cx + raio * 8 / 10, cy - raio / 2, raio / 3, raio, 2, 2);
				g.rotate(Math.toRadians(35), cx, cy);
			}
			case "rumor" -> {
				g.drawRoundRect(cx - raio * 2 / 3, cy - raio / 2, raio * 4 / 3, raio * 3 / 2, 4, 4);
				g.drawArc(cx - raio / 2, cy - raio, raio, raio, 0, 180);
				g.fillOval(cx - raio / 5, cy, raio * 2 / 5, raio * 2 / 5);
			}
			case "barcos" -> {
				Path2D casco = new Path2D.Float();
				casco.moveTo(cx - raio, cy + raio / 2);
				casco.lineTo(cx + raio, cy + raio / 2);
				casco.lineTo(cx + raio * 3 / 4, cy + raio);
				casco.lineTo(cx - raio * 3 / 4, cy + raio);
				casco.closePath();
				g.fill(casco);
				g.drawLine(cx, cy - raio, cx, cy + raio / 2);
				Path2D vela = new Path2D.Float();
				vela.moveTo(cx + raio / 12, cy - raio);
				vela.lineTo(cx + raio * 3 / 4, cy);
				vela.lineTo(cx + raio / 12, cy);
				vela.closePath();
				g.fill(vela);
			}
			default -> desenharEstrelaSimples(g, cx, cy, raio);
		}
		g.dispose();
	}

	private static void desenharEstrelaSimples(Graphics2D g, int cx, int cy, int raio) {
		Path2D estrela = new Path2D.Float();
		for (int i = 0; i < 10; i++) {
			double angulo = Math.PI / 5 * i - Math.PI / 2;
			double comprimento = i % 2 == 0 ? raio : raio / 2.4;
			double x = cx + Math.cos(angulo) * comprimento;
			double y = cy + Math.sin(angulo) * comprimento;
			if (i == 0) {
				estrela.moveTo(x, y);
			} else {
				estrela.lineTo(x, y);
			}
		}
		estrela.closePath();
		g.fill(estrela);
	}

	private static void desenharAncora(Graphics2D g2, int cx, int cy, int r, Color cor) {
		g2.setColor(cor);
		g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g2.drawOval(cx - r / 2, cy - r, r, r);
		g2.drawLine(cx, cy - r / 2, cx, cy + r);
		g2.drawLine(cx - r * 4 / 5, cy - r / 8, cx + r * 4 / 5, cy - r / 8);
		g2.drawArc(cx - r, cy - r / 4, r * 2, r * 8 / 5, 200, 140);
	}

	private static final class Pergaminho extends JPanel {

		private static final long serialVersionUID = 1L;

		Pergaminho(String texto) {
			setOpaque(false);
			setLayout(new BorderLayout());
			setBorder(BorderFactory.createEmptyBorder(7, 9, 8, 9));
			TextoQuebrado textoView = new TextoQuebrado(texto, fonteSerif(Font.PLAIN, 11f), TINTA, 220);
			add(textoView, BorderLayout.CENTER);
		}

		@Override
		public Dimension getMaximumSize() {
			Dimension preferido = getPreferredSize();
			return new Dimension(Integer.MAX_VALUE, preferido.height);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			int w = getWidth();
			int h = getHeight();
			if (w > 0 && h > 0) {
				g2.setPaint(new GradientPaint(0, 0, PERGAMINHO_CLARO, 0, h, PERGAMINHO_ESCURO));
				g2.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);
				g2.setColor(new Color(0xB7914E));
				g2.setStroke(new BasicStroke(1f));
				g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
				g2.setColor(new Color(255, 255, 255, 90));
				g2.drawRoundRect(3, 3, w - 7, h - 7, 8, 8);
			}
			g2.dispose();
			super.paintComponent(g);
		}
	}

	private static final class SeloProvisorio extends JComponent {

		private static final long serialVersionUID = 1L;

		SeloProvisorio() {
			setPreferredSize(new Dimension(78, 17));
			setMaximumSize(new Dimension(78, 17));
			setToolTipText("Conteúdo provisório (placeholder) pendente de conferência");
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			int w = getWidth();
			int h = getHeight();
			if (w > 0 && h > 0) {
				g2.setColor(new Color(SELO.getRed(), SELO.getGreen(), SELO.getBlue(), 48));
				g2.fillRoundRect(0, 1, w - 1, h - 2, 8, 8);
				g2.setColor(new Color(SELO.getRed(), SELO.getGreen(), SELO.getBlue(), 190));
				g2.setStroke(new BasicStroke(1f));
				g2.drawRoundRect(0, 1, w - 1, h - 2, 8, 8);
				g2.setFont(fonteBase(Font.BOLD, 7.5f));
				g2.setColor(OURO_CLARO);
				String texto = "PROVISÓRIO";
				FontMetrics fm = g2.getFontMetrics();
				g2.drawString(texto, (w - fm.stringWidth(texto)) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
			}
			g2.dispose();
		}
	}

	private static final class ChipsView extends JPanel {

		private static final long serialVersionUID = 1L;

		ChipsView(List<CartasCatalogo.Atributo> chips) {
			setOpaque(false);
			setLayout(new GridLayout(1, Math.max(1, chips.size()), 6, 0));
			for (CartasCatalogo.Atributo atributo : chips) {
				add(new Chip(atributo, chips.size()));
			}
		}

		@Override
		public Dimension getPreferredSize() {
			return new Dimension(240, 38);
		}

		@Override
		public Dimension getMaximumSize() {
			return new Dimension(Integer.MAX_VALUE, 38);
		}
	}

	private static final class Chip extends JComponent {

		private static final long serialVersionUID = 1L;

		private final CartasCatalogo.Atributo atributo;
		private final int total;

		Chip(CartasCatalogo.Atributo atributo, int total) {
			this.atributo = atributo;
			this.total = total;
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			int w = getWidth();
			int h = getHeight();
			if (w <= 0 || h <= 0) {
				g2.dispose();
				return;
			}
			g2.setColor(new Color(6, 22, 31, 180));
			g2.fillRoundRect(0, 0, w - 1, h - 1, 9, 9);
			g2.setColor(new Color(OURO.getRed(), OURO.getGreen(), OURO.getBlue(), 170));
			g2.setStroke(new BasicStroke(1f));
			g2.drawRoundRect(0, 0, w - 1, h - 1, 9, 9);

			float tamanhoRotulo = total >= 5 ? 6.8f : total == 4 ? 7.2f : 7.8f;
			Font fonteRotulo = fonteQueCabe(g2, atributo.rotulo().toUpperCase(Locale.ROOT), Font.BOLD, tamanhoRotulo,
					w - 6);
			g2.setFont(fonteRotulo);
			g2.setColor(OURO);
			desenharCentrado(g2, atributo.rotulo().toUpperCase(Locale.ROOT), w / 2, 12);

			Font fonteValor = fonteQueCabe(g2, atributo.valor(), Font.BOLD, total >= 5 ? 12f : 13.5f, w - 6);
			g2.setFont(fonteValor);
			g2.setColor(new Color(0xF5EDD9));
			desenharCentrado(g2, atributo.valor(), w / 2, Math.min(h - 6, 29));
			g2.dispose();
		}
	}

	private static final class LinhaAtributo extends JPanel {

		private static final long serialVersionUID = 1L;

		LinhaAtributo(String rotulo, String valor) {
			setOpaque(false);
			setLayout(new BorderLayout(8, 0));
			JLabel rotuloLabel = new JLabel(rotulo == null ? "" : rotulo.toUpperCase(Locale.ROOT));
			rotuloLabel.setFont(fonteComEspacamento(Font.BOLD, 8f, 0.03f));
			rotuloLabel.setForeground(OURO);
			rotuloLabel.setVerticalAlignment(SwingConstants.TOP);
			rotuloLabel.setPreferredSize(new Dimension(106, 13));
			add(rotuloLabel, BorderLayout.WEST);
			add(new TextoQuebrado(valor, fonteBase(Font.PLAIN, 9.8f), TEXTO_CLARO, 140), BorderLayout.CENTER);
		}

		@Override
		public Dimension getMaximumSize() {
			Dimension preferido = getPreferredSize();
			return new Dimension(Integer.MAX_VALUE, preferido.height);
		}
	}

	private static final class TextoQuebrado extends JComponent {

		private static final long serialVersionUID = 1L;

		private final String texto;
		private final Font fonte;
		private final Color cor;
		private final int larguraPadrao;

		TextoQuebrado(String texto, Font fonte, Color cor, int larguraPadrao) {
			this.texto = texto == null ? "" : texto;
			this.fonte = fonte;
			this.cor = cor;
			this.larguraPadrao = Math.max(40, larguraPadrao);
			setOpaque(false);
		}

		@Override
		public Dimension getPreferredSize() {
			int largura = getWidth() > 0 ? getWidth() : larguraPadrao;
			return new Dimension(larguraPadrao, alturaPara(largura));
		}

		@Override
		public Dimension getMinimumSize() {
			return new Dimension(40, alturaPara(larguraPadrao));
		}

		@Override
		public Dimension getMaximumSize() {
			return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
		}

		private int alturaPara(int largura) {
			if (texto.isBlank()) {
				return 0;
			}
			int altura = 0;
			FontRenderContext frc = new FontRenderContext(null, true, true);
			for (TextLayout layout : layouts(frc, largura)) {
				if (layout == null) {
					altura += (int) Math.ceil(fonte.getSize() * 0.6);
				} else {
					altura += (int) Math.ceil(layout.getAscent() + layout.getDescent() + layout.getLeading());
				}
			}
			return Math.max(1, altura);
		}

		private List<TextLayout> layouts(FontRenderContext frc, int largura) {
			List<TextLayout> resultado = new ArrayList<>();
			String[] paragrafos = texto.split("\n", -1);
			int larguraUtil = Math.max(24, largura);
			for (String paragrafo : paragrafos) {
				if (paragrafo.isEmpty()) {
					resultado.add(null);
					continue;
				}
				AttributedString atribuida = new AttributedString(paragrafo);
				atribuida.addAttribute(TextAttribute.FONT, fonte);
				atribuida.addAttribute(TextAttribute.FOREGROUND, cor);
				LineBreakMeasurer medidor = new LineBreakMeasurer(atribuida.getIterator(), frc);
				while (medidor.getPosition() < paragrafo.length()) {
					resultado.add(medidor.nextLayout(larguraUtil));
				}
			}
			return resultado;
		}

		@Override
		protected void paintComponent(Graphics g) {
			if (texto.isBlank()) {
				return;
			}
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			FontRenderContext frc = new FontRenderContext(null, true, true);
			int largura = getWidth() > 0 ? getWidth() : larguraPadrao;
			float y = 0;
			for (TextLayout layout : layouts(frc, largura)) {
				if (layout == null) {
					y += (float) (fonte.getSize() * 0.6);
					continue;
				}
				y += layout.getAscent();
				layout.draw(g2, 0, y);
				y += layout.getDescent() + layout.getLeading();
			}
			g2.dispose();
		}
	}

	private record PaletaTela(Color base, Color texto, Color suave) {

		static PaletaTela atual() {
			Color base = corOu("Panel.background", new Color(0x2B2B2B));
			Color texto = corOu("Label.foreground", new Color(0xDDE3EA));
			Color suave = misturar(texto, base, 0.42);
			return new PaletaTela(base, texto, suave);
		}

		private static Color corOu(String chave, Color padrao) {
			Color cor = UIManager.getColor(chave);
			return cor == null ? padrao : cor;
		}

		private static Color misturar(Color a, Color b, double pesoB) {
			double p = Math.max(0, Math.min(1, pesoB));
			return new Color((int) Math.round(a.getRed() * (1 - p) + b.getRed() * p),
					(int) Math.round(a.getGreen() * (1 - p) + b.getGreen() * p),
					(int) Math.round(a.getBlue() * (1 - p) + b.getBlue() * p));
		}
	}

	private static Font fonteSerif(int estilo, float tamanho) {
		return new Font(Font.SERIF, estilo, 12).deriveFont(estilo, tamanho);
	}

	private static Font fonteBase(int estilo, float tamanho) {
		Font base = UIManager.getFont("Label.font");
		if (base == null) {
			base = new Font(Font.SANS_SERIF, estilo, Math.round(tamanho));
		}
		return base.deriveFont(estilo, tamanho);
	}

	private static Font fonteComEspacamento(int estilo, float tamanho, float tracking) {
		java.util.Map<TextAttribute, Object> atributos = new java.util.HashMap<>();
		atributos.put(TextAttribute.TRACKING, tracking);
		return fonteBase(estilo, tamanho).deriveFont(atributos);
	}

	private static Font fonteQueCabe(Graphics2D g2, String texto, int estilo, float tamanho, int larguraMaxima) {
		float tamanhoEfetivo = tamanho;
		Font fonte = fonteBase(estilo, tamanhoEfetivo);
		FontMetrics fm = g2.getFontMetrics(fonte);
		while (tamanhoEfetivo > 5.5f && fm.stringWidth(texto) > Math.max(10, larguraMaxima)) {
			tamanhoEfetivo -= 0.5f;
			fonte = fonteBase(estilo, tamanhoEfetivo);
			fm = g2.getFontMetrics(fonte);
		}
		return fonte;
	}

	private static void desenharCentrado(Graphics2D g2, String texto, int centroX, int baseY) {
		FontMetrics fm = g2.getFontMetrics();
		g2.drawString(texto, centroX - fm.stringWidth(texto) / 2, baseY);
	}
}
