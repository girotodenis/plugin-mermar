package com.dsg.nexusmod.mermar;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.ListCellRenderer;

/**
 * Tokens de carga exibidos como imagem (recorte de {@code carga.jpeg}) junto ao
 * nome da mercadoria. Mercadorias sem token na folha usam um selo vetorial de
 * reserva com as iniciais.
 */
final class TokensCarga {

	private static final int ICONE_LISTA = 22;

	private static final Map<String, Icon> CACHE_ICONES = new ConcurrentHashMap<>();

	private TokensCarga() {
	}

	/** Item de lista que referencia uma mercadoria de carga. */
	interface ItemCarga {
		String id();

		String rotulo();

		String mercadoria();
	}

	static String nome(String mercadoria) {
		String chave = normalizar(mercadoria);
		if (chave.isEmpty()) {
			return "";
		}
		return switch (chave) {
			case "acucar" -> "Açúcar";
			case "algodao" -> "Algodão";
			case "cacau" -> "Cacau";
			case "cafe" -> "Café";
			case "comida" -> "Comida";
			case "especiarias" -> "Especiarias";
			case "madeira" -> "Madeira";
			case "rum", "run" -> "Rum";
			case "tabaco" -> "Tabaco";
			case "tecido", "tecidos" -> "Tecidos";
			default -> mercadoria.trim();
		};
	}

	static Icon icone(String mercadoria, int tamanho) {
		String chaveMercadoria = normalizar(mercadoria);
		String chave = chaveMercadoria + "#" + tamanho;
		Icon cache = CACHE_ICONES.get(chave);
		if (cache != null) {
			return cache;
		}
		BufferedImage imagem = ArtesMermar.tokenCarga(mercadoria);
		Icon icone = imagem == null
				? new IconeToken(nome(mercadoria), tamanho)
				: new ImageIcon(imagem.getScaledInstance(tamanho, tamanho, Image.SCALE_SMOOTH));
		CACHE_ICONES.put(chave, icone);
		return icone;
	}

	static ListCellRenderer<ItemCarga> criarRenderer() {
		DefaultListCellRenderer base = new DefaultListCellRenderer();
		return (list, value, index, isSelected, cellHasFocus) -> {
			Component componente = base.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
			if (value instanceof ItemCarga item) {
				Icon icone = icone(item.mercadoria(), ICONE_LISTA);
				base.setIcon(icone);
				base.setIconTextGap(6);
				base.setText(item.rotulo());
			}
			return componente;
		};
	}

	private static final class IconeToken implements Icon {

		private final String iniciais;
		private final int tamanho;

		IconeToken(String nome, int tamanho) {
			this.iniciais = iniciais(nome);
			this.tamanho = tamanho;
		}

		@Override
		public void paintIcon(Component componente, Graphics g, int x, int y) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(new Color(0xE7D6B4));
			g2.fillOval(x, y, tamanho - 1, tamanho - 1);
			g2.setColor(new Color(0x7A4B2A));
			g2.drawOval(x, y, tamanho - 1, tamanho - 1);
			g2.setFont(new Font(Font.SERIF, Font.BOLD, Math.max(9, Math.round(tamanho * 0.42f))));
			g2.setColor(new Color(0x4A2C18));
			FontMetrics fm = g2.getFontMetrics();
			int tx = x + (tamanho - fm.stringWidth(iniciais)) / 2;
			int ty = y + (tamanho - fm.getHeight()) / 2 + fm.getAscent();
			g2.drawString(iniciais, tx, ty);
			g2.dispose();
		}

		@Override
		public int getIconWidth() {
			return tamanho;
		}

		@Override
		public int getIconHeight() {
			return tamanho;
		}

		private static String iniciais(String nome) {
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
	}

	private static String normalizar(String valor) {
		if (valor == null) {
			return "";
		}
		String semAcento = Normalizer.normalize(valor, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		return semAcento.trim().toLowerCase(Locale.ROOT);
	}
}
