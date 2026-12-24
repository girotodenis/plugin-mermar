package com.dsg.nexusmod.mermar;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.text.NumberFormat;
import java.util.Locale;

import javax.swing.JButton;

import com.dsg.nexusmod.mermar.dominio.Catalogo;

/**
 * Paleta e primitivas de pintura das telas de compra e venda do porto, feitas
 * em Java2D para lembrar os tabuleiros de madeira e pergaminho das artes de
 * referência.
 */
final class EstiloComercioPorto {

	static final Color MADEIRA_FUNDO = new Color(0x2A1A0F);
	static final Color MADEIRA_ESCURA = new Color(0x1B1008);
	static final Color MADEIRA_CLARA = new Color(0x4A2E1B);
	static final Color OURO = new Color(0xE7C15B);
	static final Color OURO_CLARO = new Color(0xF7E3A1);
	static final Color OURO_ESCURO = new Color(0x9C7226);
	static final Color CREME = new Color(0xF4E6C4);
	static final Color TINTA = new Color(0x3A2412);
	static final Color TINTA_SUAVE = new Color(0x6E5233);
	static final Color PERGAMINHO = new Color(0xEAD9B0);
	static final Color PERGAMINHO_ESCURO = new Color(0xD3BA85);
	static final Color CARTAO_ESCURO = new Color(0x142127);
	static final Color CARTAO_ESCURO_CLARO = new Color(0x22363D);
	static final Color VERDE_OK = new Color(0x8FE3C0);
	static final Color VERMELHO_ERRO = new Color(0xF08C7F);

	private static final NumberFormat FORMATO_NUMERO = NumberFormat.getIntegerInstance(new Locale("pt", "BR"));

	private EstiloComercioPorto() {
	}

	static Graphics2D preparar(Graphics g) {
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
		g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		return g2;
	}

	static Font fonte(int estilo, float tamanho) {
		return new Font(Font.SERIF, estilo, Math.max(9, Math.round(tamanho)));
	}

	static Font fonteSans(int estilo, float tamanho) {
		return new Font(Font.SANS_SERIF, estilo, Math.max(9, Math.round(tamanho)));
	}

	static Color cor(int rgb, int alpha) {
		return new Color((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF, alpha);
	}

	static String numero(int valor) {
		return FORMATO_NUMERO.format(valor);
	}

	static void pintarFundoMadeira(Graphics2D g2, int largura, int altura) {
		GradientPaint base = new GradientPaint(0, 0, new Color(0x1D2F38), largura, 0,
				new Color(0x2D1C11));
		g2.setPaint(base);
		g2.fillRect(0, 0, largura, altura);
		GradientPaint lateral = new GradientPaint(0, 0, cor(0x2A1A0F, 90), 0, altura,
				cor(0x120A05, 200));
		g2.setPaint(lateral);
		g2.fillRect(0, 0, largura, altura);

		int alturaTabua = Math.max(48, altura / 8);
		for (int y = 0; y < altura; y += alturaTabua) {
			int variacao = (y / alturaTabua) % 2 == 0 ? 0 : 8;
			g2.setColor(cor(0x3A2416 + variacao, 90));
			g2.fillRect(0, y, largura, alturaTabua - 2);
			g2.setColor(cor(0x120A05, 150));
			g2.fillRect(0, y + alturaTabua - 2, largura, 2);
			for (int x = 18; x < largura; x += 170) {
				g2.setColor(cor(0x120A05, 35));
				g2.drawLine(x + variacao * 3, y + 4, x + variacao * 3, y + alturaTabua - 6);
			}
		}
		g2.setColor(new Color(0, 0, 0, 110));
		g2.fillRect(0, 0, 10, altura);
		g2.fillRect(largura - 10, 0, 10, altura);
		g2.setColor(cor(0xB58A3C, 80));
		g2.fillRect(10, 0, 2, altura);
		g2.fillRect(largura - 12, 0, 2, altura);
	}

	static void pintarPlacaTitulo(Graphics2D g2, int centroX, int y, String texto, float tamanhoFonte) {
		Font fonte = fonte(Font.BOLD, tamanhoFonte);
		FontMetrics fm = g2.getFontMetrics(fonte);
		int largura = Math.min((int) (fm.stringWidth(texto) + 96), centroX * 2 - 24);
		int altura = 42;
		int x = centroX - largura / 2;
		RoundRectangle2D placa = new RoundRectangle2D.Double(x, y, largura, altura, 14, 14);
		g2.setColor(new Color(0, 0, 0, 120));
		g2.fill(new RoundRectangle2D.Double(x + 3, y + 4, largura, altura, 14, 14));
		g2.setPaint(new GradientPaint(x, y, new Color(0x3E2615), x, y + altura, new Color(0x1C1008)));
		g2.fill(placa);
		g2.setColor(OURO_ESCURO);
		g2.setStroke(new BasicStroke(2.4f));
		g2.draw(placa);
		g2.setColor(OURO_CLARO);
		g2.setStroke(new BasicStroke(1f));
		g2.draw(new RoundRectangle2D.Double(x + 4, y + 4, largura - 8, altura - 8, 10, 10));
		desenharOrnamento(g2, x + 18, y + altura / 2, false);
		desenharOrnamento(g2, x + largura - 18, y + altura / 2, true);
		g2.setFont(fonte);
		g2.setColor(OURO_CLARO);
		int tx = centroX - fm.stringWidth(texto) / 2;
		int ty = y + (altura - fm.getHeight()) / 2 + fm.getAscent();
		g2.drawString(texto, tx, ty);
	}

	private static void desenharOrnamento(Graphics2D g2, int x, int centroY, boolean espelhado) {
		Path2D losango = new Path2D.Double();
		int r = 6;
		losango.moveTo(x, centroY - r);
		losango.lineTo(x + r, centroY);
		losango.lineTo(x, centroY + r);
		losango.lineTo(x - r, centroY);
		losango.closePath();
		g2.setColor(OURO);
		g2.fill(losango);
		g2.setColor(OURO_ESCURO);
		g2.setStroke(new BasicStroke(1f));
		g2.draw(losango);
		int direcao = espelhado ? -1 : 1;
		g2.drawLine(x + direcao * 9, centroY, x + direcao * 22, centroY);
	}

	static void pintarPergaminho(Graphics2D g2, int largura, int altura) {
		RoundRectangle2D forma = new RoundRectangle2D.Double(1, 1, largura - 2, altura - 2, 16, 16);
		g2.setColor(new Color(0, 0, 0, 90));
		g2.fill(new RoundRectangle2D.Double(4, 5, largura - 2, altura - 2, 16, 16));
		g2.setPaint(new GradientPaint(0, 0, new Color(0xF6EAC9), largura, altura, PERGAMINHO_ESCURO));
		g2.fill(forma);
		g2.setColor(new Color(0x8A6A34));
		g2.setStroke(new BasicStroke(2f));
		g2.draw(forma);
		g2.setColor(new Color(0xA88A54));
		g2.setStroke(new BasicStroke(1f));
		g2.draw(new RoundRectangle2D.Double(5, 5, largura - 10, altura - 10, 12, 12));
	}

	static void pintarCartaoPergaminho(Graphics2D g2, int largura, int altura) {
		RoundRectangle2D forma = new RoundRectangle2D.Double(2, 2, largura - 4, altura - 4, 14, 14);
		g2.setColor(new Color(0, 0, 0, 100));
		g2.fill(new RoundRectangle2D.Double(5, 6, largura - 4, altura - 4, 14, 14));
		g2.setPaint(new GradientPaint(0, 0, new Color(0xF2E5C4), 0, altura, new Color(0xD8BE8A)));
		g2.fill(forma);
		g2.setColor(new Color(0x8B6A32));
		g2.setStroke(new BasicStroke(2f));
		g2.draw(forma);
		g2.setColor(new Color(0xB89A60));
		g2.setStroke(new BasicStroke(1f));
		g2.draw(new RoundRectangle2D.Double(6, 6, largura - 12, altura - 12, 10, 10));
		g2.setColor(cor(0x8B6A32, 150));
		g2.setStroke(new BasicStroke(1.2f));
		g2.drawLine(8, 8, 24, 8);
		g2.drawLine(8, 8, 8, 24);
		g2.drawLine(largura - 8, altura - 8, largura - 24, altura - 8);
		g2.drawLine(largura - 8, altura - 8, largura - 8, altura - 24);
	}

	static void pintarCartaoEscuro(Graphics2D g2, int largura, int altura, boolean destaqueDemanda) {
		RoundRectangle2D forma = new RoundRectangle2D.Double(2, 2, largura - 4, altura - 4, 14, 14);
		if (destaqueDemanda) {
			for (int i = 4; i >= 1; i--) {
				g2.setColor(cor(0xE7C15B, 24));
				g2.setStroke(new BasicStroke(i * 3f));
				g2.draw(new RoundRectangle2D.Double(2 - i, 2 - i, largura - 4 + i * 2,
						altura - 4 + i * 2, 14, 14));
			}
		}
		g2.setColor(new Color(0, 0, 0, 110));
		g2.fill(new RoundRectangle2D.Double(5, 6, largura - 4, altura - 4, 14, 14));
		g2.setPaint(new GradientPaint(0, 0, CARTAO_ESCURO_CLARO, 0, altura, CARTAO_ESCURO));
		g2.fill(forma);
		g2.setColor(destaqueDemanda ? OURO : new Color(0x6C5A3C));
		g2.setStroke(new BasicStroke(destaqueDemanda ? 2.6f : 1.6f));
		g2.draw(forma);
		g2.setColor(cor(0xD9B45F, destaqueDemanda ? 160 : 70));
		g2.setStroke(new BasicStroke(1f));
		g2.draw(new RoundRectangle2D.Double(7, 7, largura - 14, altura - 14, 10, 10));
	}

	static void desenharToken(Graphics2D g2, String mercadoria, int x, int y, int tamanho) {
		BufferedImage imagem = ArtesMermar.tokenCarga(mercadoria);
		if (imagem != null) {
			g2.drawImage(imagem, x, y, tamanho, tamanho, null);
			return;
		}
		Ellipse2D circulo = new Ellipse2D.Double(x, y, tamanho, tamanho);
		g2.setPaint(new GradientPaint(x, y, new Color(0xD8C094), x + tamanho, y + tamanho,
				new Color(0xA8834C)));
		g2.fill(circulo);
		g2.setColor(new Color(0x6E5233));
		g2.setStroke(new BasicStroke(1.6f));
		g2.draw(circulo);
		String rotulo = iniciais(TokensCarga.nome(mercadoria));
		Font fonte = fonte(Font.BOLD, Math.max(10, tamanho * 0.34f));
		g2.setFont(fonte);
		g2.setColor(TINTA);
		FontMetrics fm = g2.getFontMetrics();
		g2.drawString(rotulo, x + (tamanho - fm.stringWidth(rotulo)) / 2,
				y + (tamanho - fm.getHeight()) / 2 + fm.getAscent());
	}

	static void desenharRetrato(Graphics2D g2, Catalogo catalogo, String capitaoId, String nome,
			String nacionalidade, int x, int y, int tamanho) {
		Shape recorte = new Ellipse2D.Double(x, y, tamanho, tamanho);
		g2.setColor(new Color(0, 0, 0, 120));
		g2.fill(new Ellipse2D.Double(x + 2, y + 3, tamanho, tamanho));
		BufferedImage retrato = ArtesMermar.retratoCapitao(catalogo, capitaoId, nome, nacionalidade);
		if (retrato != null) {
			Shape anterior = g2.getClip();
			g2.setClip(recorte);
			g2.drawImage(retrato, x, y, tamanho, tamanho, null);
			g2.setClip(anterior);
		} else {
			g2.setPaint(new GradientPaint(x, y, new Color(0x3F5C66), x + tamanho, y + tamanho,
					new Color(0x1E3038)));
			g2.fill(recorte);
			g2.setColor(CREME);
			g2.setFont(fonte(Font.BOLD, Math.max(12, tamanho * 0.36f)));
			String rotulo = iniciais(nome);
			FontMetrics fm = g2.getFontMetrics();
			g2.drawString(rotulo, x + (tamanho - fm.stringWidth(rotulo)) / 2,
					y + (tamanho - fm.getHeight()) / 2 + fm.getAscent());
		}
		g2.setColor(OURO);
		g2.setStroke(new BasicStroke(2.4f));
		g2.draw(recorte);
		g2.setColor(new Color(0x2A1A0F));
		g2.setStroke(new BasicStroke(1f));
		g2.draw(new Ellipse2D.Double(x + 3, y + 3, tamanho - 6, tamanho - 6));
	}

	static int desenharBandeira(Graphics2D g2, String nacionalidade, int x, int y) {
		int largura = 26;
		int altura = 17;
		String nacao = normalizar(nacionalidade).toUpperCase(Locale.ROOT);
		RoundRectangle2D forma = new RoundRectangle2D.Double(x, y, largura, altura, 4, 4);
		Shape anterior = g2.getClip();
		g2.setClip(forma);
		switch (nacao) {
		case "ESPANHA" -> {
			g2.setColor(new Color(0xC8312C));
			g2.fillRect(x, y, largura, altura);
			g2.setColor(new Color(0xF2C230));
			g2.fillRect(x, y + 4, largura, altura - 8);
		}
		case "INGLATERRA" -> {
			g2.setColor(new Color(0xF2EEE4));
			g2.fillRect(x, y, largura, altura);
			g2.setColor(new Color(0xC8312C));
			g2.fillRect(x + largura / 2 - 2, y, 4, altura);
			g2.fillRect(x, y + altura / 2 - 2, largura, 4);
		}
		case "FRANCA" -> {
			g2.setColor(new Color(0x2C4FA3));
			g2.fillRect(x, y, largura / 3, altura);
			g2.setColor(new Color(0xF2EEE4));
			g2.fillRect(x + largura / 3, y, largura / 3, altura);
			g2.setColor(new Color(0xC8312C));
			g2.fillRect(x + 2 * largura / 3, y, largura / 3 + 1, altura);
		}
		case "HOLANDA" -> {
			g2.setColor(new Color(0xC8312C));
			g2.fillRect(x, y, largura, altura / 3);
			g2.setColor(new Color(0xF2EEE4));
			g2.fillRect(x, y + altura / 3, largura, altura / 3);
			g2.setColor(new Color(0x2C4FA3));
			g2.fillRect(x, y + 2 * altura / 3, largura, altura / 3 + 1);
		}
		case "PIRATA" -> {
			g2.setColor(new Color(0x18181A));
			g2.fillRect(x, y, largura, altura);
			g2.setColor(new Color(0xE8E3D6));
			g2.fillOval(x + largura / 2 - 4, y + altura / 2 - 4, 8, 8);
		}
		default -> {
			g2.setColor(new Color(0x7D8B98));
			g2.fillRect(x, y, largura, altura);
		}
		}
		g2.setClip(anterior);
		g2.setColor(new Color(0x3A2412));
		g2.setStroke(new BasicStroke(1.2f));
		g2.draw(forma);
		return largura;
	}

	static void desenharMoeda(Graphics2D g2, int centroX, int centroY, int raio) {
		Ellipse2D moeda = new Ellipse2D.Double(centroX - raio, centroY - raio, raio * 2.0, raio * 2.0);
		g2.setPaint(new GradientPaint(centroX - raio, centroY - raio, OURO_CLARO, centroX + raio,
				centroY + raio, OURO_ESCURO));
		g2.fill(moeda);
		g2.setColor(OURO_ESCURO);
		g2.setStroke(new BasicStroke(Math.max(1f, raio * 0.14f)));
		g2.draw(moeda);
		g2.setColor(cor(0xFFF3C9, 170));
		g2.setStroke(new BasicStroke(Math.max(1f, raio * 0.10f)));
		g2.draw(new Ellipse2D.Double(centroX - raio * 0.62, centroY - raio * 0.62, raio * 1.24,
				raio * 1.24));
	}

	static void desenharCaixa(Graphics2D g2, int x, int y, int largura, int altura) {
		RoundRectangle2D caixa = new RoundRectangle2D.Double(x, y, largura, altura, 5, 5);
		g2.setPaint(new GradientPaint(x, y, new Color(0xB58A52), x, y + altura, new Color(0x7A5228)));
		g2.fill(caixa);
		g2.setColor(new Color(0x5B3A1A));
		g2.setStroke(new BasicStroke(1.4f));
		g2.draw(caixa);
		g2.drawLine(x + 4, y + altura / 3, x + largura - 4, y + altura / 3);
		g2.drawLine(x + 4, y + 2 * altura / 3, x + largura - 4, y + 2 * altura / 3);
		g2.drawLine(x + largura / 2, y + 2, x + largura / 2, y + altura - 2);
	}

	static void desenharAncora(Graphics2D g2, int centroX, int centroY, int tamanho) {
		g2.setColor(new Color(0xB9C9D6));
		g2.setStroke(new BasicStroke(Math.max(2f, tamanho * 0.14f), BasicStroke.CAP_ROUND,
				BasicStroke.JOIN_ROUND));
		int metade = tamanho / 2;
		int deslocX = (int) Math.round(metade * 0.6);
		int deslocY = (int) Math.round(metade * 0.55);
		int inicioArcoY = centroY - (int) Math.round(metade * 0.2);
		g2.drawLine(centroX, centroY - metade, centroX, centroY + metade);
		g2.drawLine(centroX - deslocX, centroY - deslocY, centroX + deslocX, centroY - deslocY);
		g2.drawArc(centroX - metade, inicioArcoY, tamanho, tamanho, 200, 140);
		g2.drawOval(centroX - 4, centroY - metade - 4, 8, 8);
	}

	static void textoCentralizado(Graphics2D g2, String texto, int centroX, int linhaBase) {
		FontMetrics fm = g2.getFontMetrics();
		g2.drawString(texto, centroX - fm.stringWidth(texto) / 2, linhaBase);
	}

	static String textoQueCabe(Graphics2D g2, String texto, Font fonte, int larguraMaxima) {
		if (texto == null || texto.isBlank()) {
			return "";
		}
		g2.setFont(fonte);
		FontMetrics fm = g2.getFontMetrics();
		if (fm.stringWidth(texto) <= larguraMaxima) {
			return texto;
		}
		String cortado = texto;
		while (cortado.length() > 3 && fm.stringWidth(cortado + "...") > larguraMaxima) {
			cortado = cortado.substring(0, cortado.length() - 1);
		}
		return cortado + "...";
	}

	/** Medalhão vetorial de Ponto de Glória (sem arte externa). */
	static void desenharMedalhaoGloria(Graphics2D g2, int centroX, int centroY, int raio) {
		Graphics2D g = (Graphics2D) g2.create();
		try {
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g.setColor(OURO_CLARO);
			g.fill(new Ellipse2D.Double(centroX - raio, centroY - raio, raio * 2.0, raio * 2.0));
			g.setColor(OURO_ESCURO);
			g.setStroke(new BasicStroke(Math.max(1.2f, raio * 0.16f)));
			g.draw(new Ellipse2D.Double(centroX - raio, centroY - raio, raio * 2.0, raio * 2.0));
			Path2D estrela = new Path2D.Double();
			double r = raio * 0.58;
			for (int i = 0; i < 10; i++) {
				double angulo = -Math.PI / 2 + i * Math.PI / 5;
				double raioPonto = i % 2 == 0 ? r : r * 0.45;
				double px = centroX + Math.cos(angulo) * raioPonto;
				double py = centroY + Math.sin(angulo) * raioPonto;
				if (i == 0) {
					estrela.moveTo(px, py);
				} else {
					estrela.lineTo(px, py);
				}
			}
			estrela.closePath();
			g.setColor(OURO_ESCURO);
			g.fill(estrela);
		} finally {
			g.dispose();
		}
	}

	/** Pergaminho vetorial de Carta de Glória (sem arte externa). */
	static void desenharPergaminhoGloria(Graphics2D g2, int centroX, int centroY, int tamanho) {
		Graphics2D g = (Graphics2D) g2.create();
		try {
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			double largura = tamanho * 0.82;
			double altura = tamanho;
			RoundRectangle2D folha = new RoundRectangle2D.Double(centroX - largura / 2.0,
					centroY - altura / 2.0, largura, altura, tamanho * 0.14, tamanho * 0.14);
			g.setColor(PERGAMINHO);
			g.fill(folha);
			g.setColor(OURO_ESCURO);
			g.setStroke(new BasicStroke(Math.max(1.2f, tamanho * 0.09f)));
			g.draw(folha);
			g.setColor(cor(0x8B6A32, 170));
			g.setStroke(new BasicStroke(Math.max(1f, tamanho * 0.06f)));
			for (int i = -1; i <= 1; i++) {
				double y = centroY + i * altura * 0.22;
				g.drawLine((int) Math.round(centroX - largura * 0.28), (int) Math.round(y),
						(int) Math.round(centroX + largura * 0.28), (int) Math.round(y));
			}
			double selo = tamanho * 0.2;
			g.setColor(OURO);
			g.fill(new Ellipse2D.Double(centroX + largura * 0.16, centroY + altura * 0.2, selo, selo));
			g.setColor(OURO_ESCURO);
			g.draw(new Ellipse2D.Double(centroX + largura * 0.16, centroY + altura * 0.2, selo, selo));
		} finally {
			g.dispose();
		}
	}

	static String iniciais(String nome) {
		String limpo = nome == null ? "" : nome.trim();
		if (limpo.isEmpty()) {
			return "?";
		}
		String[] partes = limpo.split("\\s+");
		if (partes.length >= 2) {
			return (partes[0].substring(0, 1) + partes[1].substring(0, 1)).toUpperCase(Locale.ROOT);
		}
		return limpo.substring(0, Math.min(2, limpo.length())).toUpperCase(Locale.ROOT);
	}

	private static String normalizar(String valor) {
		if (valor == null) {
			return "";
		}
		String semAcento = java.text.Normalizer.normalize(valor, java.text.Normalizer.Form.NFD)
				.replaceAll("\\p{M}", "");
		return semAcento.trim().toLowerCase(Locale.ROOT);
	}

	/** Botão arredondado dourado (primário) ou escuro com borda dourada (secundário). */
	static final class BotaoPorto extends JButton {

		private static final long serialVersionUID = 1L;

		private final boolean primario;
		private final boolean compacto;

		BotaoPorto(String texto, boolean primario) {
			this(texto, primario, false, 14f);
		}

		BotaoPorto(String texto, boolean primario, boolean compacto) {
			this(texto, primario, compacto, 14f);
		}

		BotaoPorto(String texto, boolean primario, float tamanhoFonte) {
			this(texto, primario, false, tamanhoFonte);
		}

		BotaoPorto(String texto, boolean primario, boolean compacto, float tamanhoFonte) {
			super(texto);
			this.primario = primario;
			this.compacto = compacto;
			setContentAreaFilled(false);
			setBorderPainted(false);
			setFocusPainted(false);
			setOpaque(false);
			setRolloverEnabled(false);
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			setFont(fonte(Font.BOLD, tamanhoFonte));
			setMargin(compacto ? new java.awt.Insets(0, 0, 0, 0) : new java.awt.Insets(2, 10, 2, 10));
			setForeground(primario ? new Color(0x2A1808) : CREME);
		}

		@Override
		public java.awt.Dimension getPreferredSize() {
			if (compacto) {
				return new java.awt.Dimension(30, 28);
			}
			java.awt.Dimension base = super.getPreferredSize();
			return new java.awt.Dimension(Math.max(base.width + 26, 138), Math.max(base.height + 8, 32));
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = preparar(g);
			int largura = getWidth();
			int altura = getHeight();
			RoundRectangle2D forma = new RoundRectangle2D.Double(1, 1, largura - 2, altura - 2,
					compacto ? 8 : 10, compacto ? 8 : 10);
			if (primario) {
				if (isEnabled()) {
					g2.setPaint(new GradientPaint(0, 1, new Color(0xF7DC8E), 0, altura,
							new Color(0xB9862B)));
				} else {
					g2.setColor(new Color(0x6B6048));
				}
				g2.fill(forma);
				g2.setColor(isEnabled() ? new Color(0xFFEDB8) : new Color(0x8A7E64));
				g2.setStroke(new BasicStroke(1.5f));
				g2.draw(forma);
			} else {
				g2.setColor(compacto ? new Color(0x2A1A0F) : new Color(0x24150C));
				g2.fill(forma);
				g2.setColor(isEnabled() ? OURO : new Color(0x6B6048));
				g2.setStroke(new BasicStroke(1.4f));
				g2.draw(forma);
			}
			g2.dispose();
			super.paintComponent(g);
		}
	}
}
