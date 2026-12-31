package com.dsg.nexusmod.mermar.apresentacao.isometrica;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;

/**
 * Implementação de {@link FornecedorArtes} que desenha placeholders Java2D em
 * memória, sem arquivos externos e segura para testes headless. As imagens são
 * determinísticas e cacheadas por chave; o {@code plugin-mermar} substitui por
 * {@code ArtesMermar} na integração real.
 */
public final class FornecedorArtesPlaceholder implements FornecedorArtes {

	private static final Color OCEANO = new Color(18, 74, 112);
	private static final Color OCEANO_CLARO = new Color(28, 103, 146);
	private static final Color AREIA = new Color(214, 190, 132);
	private static final Color MADEIRA = new Color(105, 66, 35);

	private final Map<String, BufferedImage> cache = new ConcurrentHashMap<>();

	/**
	 * Devolve uma imagem placeholder para a chave. Chaves nulas ou em branco
	 * devolvem vazio. {@link #CHAVE_MAPA_BASE} gera um mapa 2560x1440 com mar,
	 * grade isométrica suave e faixa de areia nas bordas; outras chaves geram um
	 * cartão isométrico rotulado com a própria chave.
	 */
	@Override
	public Optional<Image> imagem(String chave) {
		if (chave == null || chave.isBlank()) {
			return Optional.empty();
		}
		String normalizada = chave.trim();
		BufferedImage imagem = cache.computeIfAbsent("chave:" + normalizada, ignorada -> {
			if (CHAVE_MAPA_BASE.equalsIgnoreCase(normalizada)) {
				return desenharMapaBase();
			}
			return desenharCartaoIsometrico(normalizada);
		});
		return Optional.of(imagem);
	}

	@Override
	public Optional<Image> embarcacao(TipoNavio tipo, int direcao, Nacao nacao) {
		Objects.requireNonNull(tipo, "tipo do navio é obrigatório");
		int direcaoNormalizada = Math.floorMod(direcao, 8);
		Nacao nacaoEfetiva = nacao == null ? Nacao.DESCONHECIDA : nacao;
		String chave = "embarcacao:" + tipo.name() + ":" + direcaoNormalizada + ":" + nacaoEfetiva.name();
		BufferedImage imagem = cache.computeIfAbsent(chave,
				ignorada -> desenharEmbarcacao(tipo, direcaoNormalizada, nacaoEfetiva));
		return Optional.of(imagem);
	}

	@Override
	public Optional<Image> porto(String portoId, Nacao nacao) {
		if (portoId == null || portoId.isBlank()) {
			return Optional.empty();
		}
		Nacao nacaoEfetiva = nacao == null ? Nacao.DESCONHECIDA : nacao;
		String chave = "porto:" + portoId.trim() + ":" + nacaoEfetiva.name();
		BufferedImage imagem = cache.computeIfAbsent(chave,
				ignorada -> desenharPorto(portoId.trim(), nacaoEfetiva));
		return Optional.of(imagem);
	}

	/**
	 * Placeholder do kit de jogador (tonalidade dourada/neutra), distinto do kit
	 * NPC/pirata.
	 */
	@Override
	public Optional<Image> embarcacaoJogador(TipoNavio tipo, int direcao) {
		Objects.requireNonNull(tipo, "tipo do navio é obrigatório");
		int direcaoNormalizada = Math.floorMod(direcao, 8);
		String chave = "embarcacaoJogador:" + tipo.name() + ":" + direcaoNormalizada;
		BufferedImage imagem = cache.computeIfAbsent(chave,
				ignorada -> desenharEmbarcacao(tipo, direcaoNormalizada, new Color(214, 178, 88), false));
		return Optional.of(imagem);
	}

	/**
	 * Placeholder do kit NPC: usa a cor da nação e, quando pirata, vela escura
	 * com marca clara para distinguir visualmente.
	 */
	@Override
	public Optional<Image> embarcacaoNpc(TipoNavio tipo, int direcao, Nacao nacao, boolean pirata) {
		Objects.requireNonNull(tipo, "tipo do navio é obrigatório");
		int direcaoNormalizada = Math.floorMod(direcao, 8);
		Nacao nacaoEfetiva = nacao == null ? Nacao.DESCONHECIDA : nacao;
		String chave = "embarcacaoNpc:" + tipo.name() + ":" + direcaoNormalizada + ":"
				+ nacaoEfetiva.name() + ":" + pirata;
		BufferedImage imagem = cache.computeIfAbsent(chave, ignorada -> desenharEmbarcacao(tipo,
				direcaoNormalizada, pirata ? new Color(34, 30, 30) : corNacao(nacaoEfetiva), pirata));
		return Optional.of(imagem);
	}

	private static BufferedImage desenharMapaBase() {
		BufferedImage imagem = new BufferedImage(2560, 1440, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			configurar(g);
			g.setPaint(new java.awt.GradientPaint(0, 0, OCEANO, 0, 1440, OCEANO_CLARO));
			g.fillRect(0, 0, 2560, 1440);
			// Faixa de areia nas bordas superior/inferior como referência visual.
			g.setColor(AREIA);
			g.fillRect(0, 0, 2560, 24);
			g.fillRect(0, 1416, 2560, 24);
			// Grade isométrica 2:1 suave (linhas de referência para o layout).
			g.setColor(new Color(255, 255, 255, 34));
			g.setStroke(new BasicStroke(2f));
			for (int x = -1440; x <= 2560 + 1440; x += 192) {
				g.drawLine(x, 0, x + 720, 1440);
				g.drawLine(x, 0, x - 720, 1440);
			}
			g.setColor(new Color(255, 255, 255, 70));
			g.setStroke(new BasicStroke(3f));
			g.drawRect(8, 8, 2544, 1424);
		} finally {
			g.dispose();
		}
		return imagem;
	}

	private static BufferedImage desenharCartaoIsometrico(String chave) {
		int largura = 192;
		int altura = 96;
		BufferedImage imagem = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			configurar(g);
			Path2D losango = losango(2, 2, largura - 4, altura - 4);
			g.setColor(new Color(28, 84, 120, 210));
			g.fill(losango);
			g.setColor(new Color(240, 226, 176, 190));
			g.setStroke(new BasicStroke(2f));
			g.draw(losango);
			g.setColor(Color.WHITE);
			g.setFont(g.getFont().deriveFont(12f));
			String texto = chave.length() > 26 ? chave.substring(0, 26) : chave;
			int larguraTexto = g.getFontMetrics().stringWidth(texto);
			g.drawString(texto, Math.max(6, (largura - larguraTexto) / 2), altura / 2 + 4);
		} finally {
			g.dispose();
		}
		return imagem;
	}

	private static BufferedImage desenharEmbarcacao(TipoNavio tipo, int direcao, Nacao nacao) {
		return desenharEmbarcacao(tipo, direcao, corNacao(nacao), false);
	}

	private static BufferedImage desenharEmbarcacao(TipoNavio tipo, int direcao, Color cor, boolean pirata) {
		int tamanho = switch (tipo) {
			case ESCUNA -> 96;
			case CARAVELA -> 112;
			case FRAGATA -> 128;
			case GALEAO -> 144;
			case MAN_O_WAR -> 144;
			case DESCONHECIDO -> 96;
		};
		BufferedImage imagem = new BufferedImage(tamanho, tamanho, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			configurar(g);
			int centro = tamanho / 2;
			g.translate(centro, centro);
			g.rotate(direcao * Math.PI / 4.0);
			// Casco
			Path2D casco = new Path2D.Double();
			double meia = tamanho * 0.28;
			double comprimento = tamanho * 0.36;
			casco.moveTo(0, -comprimento);
			casco.lineTo(meia, comprimento * 0.55);
			casco.lineTo(0, comprimento);
			casco.lineTo(-meia, comprimento * 0.55);
			casco.closePath();
			g.setColor(MADEIRA);
			g.fill(casco);
			g.setColor(cor);
			g.setStroke(new BasicStroke(2f));
			g.draw(casco);
			// Vela
			Path2D vela = new Path2D.Double();
			vela.moveTo(0, -comprimento * 0.8);
			vela.lineTo(meia * 0.7, comprimento * 0.1);
			vela.lineTo(0, comprimento * 0.3);
			vela.closePath();
			g.setColor(new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 210));
			g.fill(vela);
			g.setColor(Color.WHITE);
			g.setStroke(new BasicStroke(1.5f));
			g.draw(vela);
			// Marca de proa para indicar direção
			g.setColor(cor);
			g.fillOval(-3, (int) (-comprimento - 4), 6, 6);
			if (pirata) {
				// Marca de pirata na vela: dois pontos claros contrastantes.
				g.setColor(Color.WHITE);
				g.fillOval(-6, (int) (-comprimento * 0.25), 4, 4);
				g.fillOval(2, (int) (-comprimento * 0.25), 4, 4);
			}
		} finally {
			g.dispose();
		}
		return imagem;
	}

	private static BufferedImage desenharPorto(String portoId, Nacao nacao) {
		BufferedImage imagem = new BufferedImage(160, 120, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			configurar(g);
			Color cor = corNacao(nacao);
			Path2D base = losango(8, 48, 144, 64);
			g.setColor(new Color(214, 190, 132, 220));
			g.fill(base);
			g.setColor(new Color(60, 48, 32));
			g.setStroke(new BasicStroke(2f));
			g.draw(base);
			// Prédio isométrico simples
			Path2D frente = new Path2D.Double();
			frente.moveTo(80, 18);
			frente.lineTo(118, 38);
			frente.lineTo(118, 76);
			frente.lineTo(80, 96);
			frente.closePath();
			g.setColor(new Color(238, 232, 216));
			g.fill(frente);
			g.setColor(cor);
			g.setStroke(new BasicStroke(2f));
			g.draw(frente);
			Path2D lateral = new Path2D.Double();
			lateral.moveTo(80, 18);
			lateral.lineTo(42, 38);
			lateral.lineTo(42, 76);
			lateral.lineTo(80, 96);
			lateral.closePath();
			g.setColor(new Color(205, 196, 174));
			g.fill(lateral);
			g.setColor(cor);
			g.draw(lateral);
			// Bandeira na cor da nação
			g.setColor(cor);
			g.fillRect(80, 4, 22, 13);
			g.setColor(Color.WHITE);
			g.setFont(g.getFont().deriveFont(10f));
			g.drawString(portoId, 66, 116);
		} finally {
			g.dispose();
		}
		return imagem;
	}

	private static Path2D losango(double x, double y, double largura, double altura) {
		Path2D path = new Path2D.Double();
		path.moveTo(x + largura / 2.0, y);
		path.lineTo(x + largura, y + altura / 2.0);
		path.lineTo(x + largura / 2.0, y + altura);
		path.lineTo(x, y + altura / 2.0);
		path.closePath();
		return path;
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

	private static void configurar(Graphics2D g) {
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
	}
}
