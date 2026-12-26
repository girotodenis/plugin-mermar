package com.dsg.nexusmod.mermar;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;
import javax.swing.JPanel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Prévia interativa do tabuleiro para o editor de mapa. Converte o clique em
 * coordenadas da arte (1024×1024) usadas por {@code mapa.xml}.
 */
final class EditorMapaPrevia extends JPanel {

	private static final long serialVersionUID = 1L;
	private static final Logger LOG = LoggerFactory.getLogger(EditorMapaPrevia.class);
	static final int LARGURA_ARTE = 1024;
	static final int ALTURA_ARTE = 1024;
	private static final String RECURSO_ARTE = "mermar/arte/arte_tabuleiro.jpeg";

	private record AreaImagem(int x, int y, int largura, int altura) {

		double px(double normalizadoX) {
			return x + normalizadoX * largura;
		}

		double py(double normalizadoY) {
			return y + normalizadoY * altura;
		}
	}

	private final transient MapaXmlEditor editor;
	private final transient BufferedImage fundo;
	private String zonaSelecionada = "";
	private boolean alvoPorto;

	EditorMapaPrevia(MapaXmlEditor editor) {
		this.editor = editor;
		this.fundo = carregarFundo();
		setPreferredSize(new Dimension(640, 640));
		setMinimumSize(new Dimension(320, 320));
		setBackground(new Color(0x07131E));
	}

	private static BufferedImage carregarFundo() {
		try (InputStream entrada = EditorMapaPrevia.class.getClassLoader().getResourceAsStream(RECURSO_ARTE)) {
			if (entrada != null) {
				return ImageIO.read(entrada);
			}
		} catch (IOException e) {
			LOG.debug("Arte do tabuleiro indisponível no editor: {}", RECURSO_ARTE, e);
		}
		return null;
	}

	void definirSelecao(String zonaId, boolean alvoPorto) {
		this.zonaSelecionada = zonaId == null ? "" : zonaId;
		this.alvoPorto = alvoPorto;
		repaint();
	}

	double[] converterParaArte(int x, int y) {
		AreaImagem area = areaImagem(getWidth(), getHeight());
		if (area.largura() <= 0 || area.altura() <= 0 || x < area.x() || x >= area.x() + area.largura()
				|| y < area.y() || y >= area.y() + area.altura()) {
			return null;
		}
		double arteX = (x - area.x()) * LARGURA_ARTE / (double) area.largura();
		double arteY = (y - area.y()) * ALTURA_ARTE / (double) area.altura();
		return new double[] { Math.max(0, Math.min(LARGURA_ARTE, arteX)),
				Math.max(0, Math.min(ALTURA_ARTE, arteY)) };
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
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			AreaImagem area = areaImagem(largura, altura);
			if (fundo != null) {
				g2.drawImage(fundo, area.x(), area.y(), area.largura(), area.altura(), null);
			} else {
				g2.setColor(new Color(0x0E2A3D));
				g2.fillRect(0, 0, largura, altura);
			}
			double base = Math.min(largura, altura);
			desenharZonas(g2, area, base);
			desenharPortos(g2, area, base);
		} finally {
			g2.dispose();
		}
	}

	private void desenharPortos(Graphics2D g2, AreaImagem area, double base) {
		int raio = (int) Math.round(Math.max(12, base * 0.022) * 1.3);
		Font fonte = new Font(Font.SANS_SERIF, Font.BOLD, Math.max(8, (int) Math.round(base * 0.012)));
		for (MapaXmlEditor.ZonaEditor zona : editor.zonas()) {
			if (!zona.possuiPorto() || zona.portoX() == null || zona.portoY() == null) {
				continue;
			}
			double px = area.px(zona.portoX() / LARGURA_ARTE);
			double py = area.py(zona.portoY() / ALTURA_ARTE);
			BufferedImage imagemPorto = ArtesMermar.porto(zona.nacionalidade());
			if (imagemPorto != null) {
				int lado = raio * 2;
				double escala = Math.min(lado / (double) imagemPorto.getWidth(),
						lado / (double) imagemPorto.getHeight());
				int largura = (int) Math.round(imagemPorto.getWidth() * escala);
				int altura = (int) Math.round(imagemPorto.getHeight() * escala);
				g2.drawImage(imagemPorto, (int) Math.round(px - largura / 2.0),
						(int) Math.round(py - altura / 2.0), largura, altura, null);
			} else {
				g2.setColor(new Color(242, 208, 138, 60));
				g2.fill(new Ellipse2D.Double(px - raio, py - raio, raio * 2, raio * 2));
				g2.setColor(new Color(242, 208, 138, 230));
				g2.setStroke(new BasicStroke(1.6f));
				g2.draw(new Ellipse2D.Double(px - raio, py - raio, raio * 2, raio * 2));
			}
			boolean selecionado = alvoPorto && zona.id().equals(zonaSelecionada);
			if (selecionado) {
				desenharDestaque(g2, px, py, raio + 5);
			}
			g2.setFont(fonte);
			String rotulo = zona.portoId().isBlank() ? "?" : zona.nome();
			FontMetrics fm = g2.getFontMetrics();
			desenharTextoComSombra(g2, rotulo, (float) (px - fm.stringWidth(rotulo) / 2.0),
					(float) (py + raio + fm.getAscent() + 2), selecionado ? Color.YELLOW : Color.WHITE);
		}
	}

	private void desenharZonas(Graphics2D g2, AreaImagem area, double base) {
		int raio = Math.max(9, (int) Math.round(base * 0.016));
		Font fonte = new Font(Font.SANS_SERIF, Font.BOLD, Math.max(8, (int) Math.round(base * 0.013)));
		for (MapaXmlEditor.ZonaEditor zona : editor.zonas()) {
			double px = area.px(zona.x() / LARGURA_ARTE);
			double py = area.py(zona.y() / ALTURA_ARTE);
			boolean selecionada = !alvoPorto && zona.id().equals(zonaSelecionada);
			g2.setColor(selecionada ? new Color(255, 221, 102, 110) : new Color(127, 211, 239, 70));
			g2.fill(new Ellipse2D.Double(px - raio, py - raio, raio * 2, raio * 2));
			g2.setColor(selecionada ? new Color(0xFFDD66) : new Color(0x7FD3EF));
			g2.setStroke(new BasicStroke(selecionada ? 2.6f : 1.5f));
			g2.draw(new Ellipse2D.Double(px - raio, py - raio, raio * 2, raio * 2));
			if (selecionada) {
				desenharDestaque(g2, px, py, raio + 8);
			}
			g2.setFont(fonte);
			FontMetrics fm = g2.getFontMetrics();
			String rotulo = RotulosMapa.nomeZona(null, zona.id(), zona.nome());
			if (rotulo.isBlank()) {
				rotulo = zona.id();
			}
			desenharTextoComSombra(g2, rotulo, (float) (px - fm.stringWidth(rotulo) / 2.0),
					(float) (py - raio - 3), selecionada ? Color.YELLOW : Color.WHITE);
		}
	}

	private static void desenharDestaque(Graphics2D g2, double px, double py, double raio) {
		g2.setColor(new Color(255, 221, 102));
		g2.setStroke(new BasicStroke(2.2f));
		g2.draw(new Ellipse2D.Double(px - raio, py - raio, raio * 2, raio * 2));
		g2.drawLine((int) Math.round(px - raio - 4), (int) Math.round(py),
				(int) Math.round(px + raio + 4), (int) Math.round(py));
		g2.drawLine((int) Math.round(px), (int) Math.round(py - raio - 4),
				(int) Math.round(px), (int) Math.round(py + raio + 4));
	}

	private static void desenharTextoComSombra(Graphics2D g2, String texto, float x, float y, Color cor) {
		g2.setColor(new Color(0, 0, 0, 195));
		g2.drawString(texto, x + 1f, y + 1f);
		g2.setColor(cor);
		g2.drawString(texto, x, y);
	}

	private static AreaImagem areaImagem(int largura, int altura) {
		double escala = Math.max(largura / (double) LARGURA_ARTE, altura / (double) ALTURA_ARTE);
		int larguraArte = Math.max(1, (int) Math.round(LARGURA_ARTE * escala));
		int alturaArte = Math.max(1, (int) Math.round(ALTURA_ARTE * escala));
		return new AreaImagem((largura - larguraArte) / 2, (altura - alturaArte) / 2, larguraArte, alturaArte);
	}
}
