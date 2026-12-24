package com.dsg.nexusmod.mermar;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Utilitários de desenho compartilhados pelas telas de relatório: dados com
 * caveira/pips e quebra de texto em Java2D.
 */
final class DesenhoRelatorio {

	private DesenhoRelatorio() {
	}

	static void desenharDado(Graphics2D g2, int x, int y, int lado, TelaRelatorioMissao.DadoUi dado) {
		Graphics2D g = (Graphics2D) g2.create();
		try {
			boolean ok = dado.sucesso();
			if (ok) {
				g.setColor(EstiloComercioPorto.cor(0x5FE39A, 90));
				g.fill(new RoundRectangle2D.Double(x - 5, y - 5, lado + 10, lado + 10, 16, 16));
			}
			RoundRectangle2D forma = new RoundRectangle2D.Double(x, y, lado, lado, lado * 0.18, lado * 0.18);
			g.setPaint(new GradientPaint(x, y, ok ? new Color(0xEAFFEF) : new Color(0xF6ECD2), x + lado,
					y + lado, ok ? new Color(0xB9E8C8) : new Color(0xD8C49A)));
			g.fill(forma);
			g.setColor(ok ? new Color(0x2E7D4F) : new Color(0x8A6A34));
			g.setStroke(new BasicStroke(2f));
			g.draw(forma);
			if (ok) {
				desenharCaveira(g, x + lado / 2.0, y + lado / 2.0, lado * 0.29);
			} else {
				desenharPips(g, x, y, lado, dado.pips());
			}
			g.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 10.5f));
			FontMetrics fm = g.getFontMetrics();
			String rotulo = dado.rotulo();
			g.setColor(ok ? new Color(0x8FE3C0) : new Color(0xE0B45C));
			g.drawString(rotulo, x + (lado - fm.stringWidth(rotulo)) / 2, y + lado + 17);
		} finally {
			g.dispose();
		}
	}

	private static void desenharPips(Graphics2D g, int x, int y, int lado, int pips) {
		double cx = x + lado / 2.0;
		double cy = y + lado / 2.0;
		double r = Math.max(2.2, lado * 0.075);
		double d = lado * 0.24;
		double[][] pontos = switch (pips) {
			case 1 -> new double[][] { { cx, cy } };
			case 2 -> new double[][] { { cx - d, cy - d }, { cx + d, cy + d } };
			case 3 -> new double[][] { { cx - d, cy - d }, { cx, cy }, { cx + d, cy + d } };
			default -> new double[][] { { cx - d, cy - d }, { cx + d, cy - d },
					{ cx - d, cy + d }, { cx + d, cy + d } };
		};
		g.setColor(new Color(0x3A2412));
		for (double[] ponto : pontos) {
			g.fill(new Ellipse2D.Double(ponto[0] - r, ponto[1] - r, r * 2, r * 2));
		}
	}

	private static void desenharCaveira(Graphics2D g, double cx, double cy, double r) {
		g.setColor(new Color(0x2A1808));
		g.fill(new Ellipse2D.Double(cx - r, cy - r * 1.05, r * 2, r * 1.8));
		g.fill(new RoundRectangle2D.Double(cx - r * 0.58, cy + r * 0.35, r * 1.16, r * 0.8,
				r * 0.3, r * 0.3));
		g.setColor(new Color(0xEAFFEF));
		g.fill(new Ellipse2D.Double(cx - r * 0.58, cy - r * 0.35, r * 0.42, r * 0.52));
		g.fill(new Ellipse2D.Double(cx + r * 0.16, cy - r * 0.35, r * 0.42, r * 0.52));
		Path2D nariz = new Path2D.Double();
		nariz.moveTo(cx, cy + r * 0.02);
		nariz.lineTo(cx - r * 0.14, cy + r * 0.28);
		nariz.lineTo(cx + r * 0.14, cy + r * 0.28);
		nariz.closePath();
		g.fill(nariz);
		g.setColor(new Color(0x2A1808));
		g.setStroke(new BasicStroke(1.2f));
		for (int i = -1; i <= 1; i++) {
			double tx = cx + i * r * 0.28;
			g.drawLine((int) Math.round(tx), (int) Math.round(cy + r * 0.55),
					(int) Math.round(tx), (int) Math.round(cy + r * 1.05));
		}
	}

	static List<String> quebrarTexto(Graphics2D g2, String texto, int larguraMax) {
		List<String> linhas = new ArrayList<>();
		String valor = texto == null ? "" : texto.replace('\n', ' ').trim();
		if (valor.isEmpty()) {
			return linhas;
		}
		FontMetrics fm = g2.getFontMetrics();
		for (String paragrafo : valor.split("\\s+")) {
			if (fm.stringWidth(paragrafo) > larguraMax) {
				int inicio = 0;
				while (inicio < paragrafo.length()) {
					int fim = inicio + 1;
					while (fim < paragrafo.length()
							&& fm.stringWidth(paragrafo.substring(inicio, fim + 1)) <= larguraMax) {
						fim++;
					}
					linhas.add(paragrafo.substring(inicio, fim));
					inicio = fim;
				}
				continue;
			}
			if (linhas.isEmpty()) {
				linhas.add(paragrafo);
				continue;
			}
			String ultima = linhas.get(linhas.size() - 1);
			if (fm.stringWidth(ultima + " " + paragrafo) <= larguraMax) {
				linhas.set(linhas.size() - 1, ultima + " " + paragrafo);
			} else {
				linhas.add(paragrafo);
			}
		}
		return linhas;
	}
}
