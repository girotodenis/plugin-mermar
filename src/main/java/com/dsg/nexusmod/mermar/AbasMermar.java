package com.dsg.nexusmod.mermar;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JTabbedPane;
import javax.swing.plaf.basic.BasicTabbedPaneUI;

/**
 * Abas com o visual de madeira e ouro das telas do estaleiro, usadas no painel
 * de ações da partida para manter o mesmo tema em todos os níveis de abas.
 */
final class AbasMermar extends JTabbedPane {

	private static final long serialVersionUID = 1L;

	AbasMermar() {
		setTabLayoutPolicy(WRAP_TAB_LAYOUT);
		setUI(new AbasEstaleiroUI());
		setOpaque(false);
		setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 10f));
		setForeground(EstiloComercioPorto.CREME);
	}

	@Override
	public void updateUI() {
		if (getUI() instanceof AbasEstaleiroUI) {
			return;
		}
		setUI(new AbasEstaleiroUI());
		setOpaque(false);
	}

	private static final class AbasEstaleiroUI extends BasicTabbedPaneUI {

		private static final Color FUNDO_ABA = new Color(0x24150C);
		private static final Color FUNDO_ABA_SELECIONADA = new Color(0x3E2615);
		private static final Color BORDA_ABA = new Color(0x6B4A22);

		@Override
		protected void installDefaults() {
			tabPane.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 10f));
			tabPane.setBackground(EstiloComercioPorto.MADEIRA_ESCURA);
			tabPane.setForeground(EstiloComercioPorto.CREME);
			tabAreaInsets = new Insets(2, 2, 0, 2);
			tabInsets = new Insets(4, 8, 4, 8);
			selectedTabPadInsets = new Insets(0, 0, 0, 0);
			contentBorderInsets = new Insets(0, 0, 0, 0);
		}

		@Override
		protected int calculateTabHeight(int tabPlacement, int tabIndex, int fontHeight) {
			return Math.max(22, fontHeight + 8);
		}

		@Override
		protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w,
				int h, boolean isSelected) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			RoundRectangle2D forma = new RoundRectangle2D.Double(x + 1, y + 1, w - 2, h - 1, 8, 8);
			if (isSelected) {
				g2.setPaint(new GradientPaint(x, y, FUNDO_ABA_SELECIONADA, x, y + h, FUNDO_ABA));
				g2.fill(forma);
				g2.setColor(EstiloComercioPorto.OURO);
				g2.setStroke(new BasicStroke(1.4f));
				g2.draw(forma);
				g2.setColor(EstiloComercioPorto.OURO_CLARO);
				g2.setStroke(new BasicStroke(2f));
				g2.drawLine(x + 6, y + h - 1, x + w - 6, y + h - 1);
			} else {
				g2.setColor(FUNDO_ABA);
				g2.fill(forma);
				g2.setColor(BORDA_ABA);
				g2.setStroke(new BasicStroke(1f));
				g2.draw(forma);
			}
			g2.dispose();
		}

		@Override
		protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h,
				boolean isSelected) {
		}

		@Override
		protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects, int tabIndex,
				Rectangle iconRect, Rectangle textRect, boolean isSelected) {
		}

		@Override
		protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
		}

		@Override
		protected void paintText(Graphics g, int tabPlacement, Font font, FontMetrics metrics, int tabIndex,
				String title, Rectangle textRect, boolean isSelected) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
					RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			g2.setFont(font);
			boolean habilitada = tabPane.isEnabledAt(tabIndex);
			if (!habilitada) {
				g2.setColor(new Color(0x8A7A62));
			} else if (isSelected) {
				g2.setColor(EstiloComercioPorto.OURO_CLARO);
			} else {
				g2.setColor(EstiloComercioPorto.CREME);
			}
			FontMetrics fm = g2.getFontMetrics();
			int x = textRect.x + Math.max(0, (textRect.width - fm.stringWidth(title)) / 2);
			int y = textRect.y + (textRect.height - fm.getHeight()) / 2 + fm.getAscent();
			g2.drawString(title, x, y);
			g2.dispose();
		}
	}
}
