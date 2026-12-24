package com.dsg.nexusmod.mermar;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Scrollable;

/**
 * Aba "Ajuda" do painel de ações da partida: exibe o que o jogador precisa
 * fazer no momento atual e, abaixo, a regra referente ao contexto.
 */
final class AjudaPanel extends JPanel implements Scrollable {

	private static final long serialVersionUID = 1L;
	private static final int LARGURA_MINIMA_TEXTO = 160;
	private static final Color TITULO_SECAO = new Color(0x8A6418);

	private final JLabel titulo = new JLabel("Ajuda");
	private final JLabel subtitulo = new JLabel("Regras para o momento atual");
	private final SecaoAjuda secaoAgora = new SecaoAjuda("O QUE FAZER AGORA");
	private final SecaoAjuda secaoRegra = new SecaoAjuda("REGRA");
	private String topico = "";
	private String oQueFazer = "";
	private String regra = "";
	private int larguraAplicada = -1;

	AjudaPanel() {
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setOpaque(false);
		setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

		titulo.setFont(EstiloComercioPorto.fonte(Font.BOLD, 20f));
		titulo.setForeground(EstiloComercioPorto.OURO_CLARO);
		titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
		subtitulo.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 11.5f));
		subtitulo.setForeground(EstiloComercioPorto.CREME);
		subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
		secaoAgora.setAlignmentX(Component.LEFT_ALIGNMENT);
		secaoRegra.setAlignmentX(Component.LEFT_ALIGNMENT);

		add(titulo);
		add(Box.createVerticalStrut(2));
		add(subtitulo);
		add(Box.createVerticalStrut(10));
		add(secaoAgora);
		add(Box.createVerticalStrut(10));
		add(secaoRegra);
		add(Box.createVerticalGlue());

		addComponentListener(new ComponentAdapter() {
			@Override
			public void componentResized(ComponentEvent evento) {
				int largura = larguraTexto(getWidth());
				if (largura != larguraAplicada) {
					renderizar(largura);
				}
			}
		});
		atualizar(new AjudaContextual.Conteudo("Antes da partida",
				"Aguardando o início da partida.", "As regras da partida aparecerão aqui."));
	}

	void atualizar(AjudaContextual.Conteudo conteudo) {
		AjudaContextual.Conteudo atual = conteudo == null
				? new AjudaContextual.Conteudo("", "", "")
				: conteudo;
		topico = atual.topico();
		oQueFazer = atual.oQueFazer();
		regra = atual.regra();
		subtitulo.setText(topico);
		renderizar(larguraTexto(getWidth()));
	}

	private void renderizar(int largura) {
		larguraAplicada = largura;
		secaoAgora.definirTexto(oQueFazer, largura);
		secaoRegra.definirTexto(regra, largura);
		revalidate();
		repaint();
	}

	private static int larguraTexto(int larguraPainel) {
		int base = larguraPainel > 0 ? larguraPainel : 320;
		return Math.max(LARGURA_MINIMA_TEXTO, base - 60);
	}

	String topico() {
		return topico;
	}

	String textoOQueFazer() {
		return oQueFazer;
	}

	String textoRegra() {
		return regra;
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
		return 64;
	}

	@Override
	public boolean getScrollableTracksViewportWidth() {
		return true;
	}

	@Override
	public boolean getScrollableTracksViewportHeight() {
		return false;
	}

	private static String html(String texto) {
		String escapado = texto == null ? "" : texto
				.replace("&", "&amp;")
				.replace("<", "&lt;")
				.replace(">", "&gt;");
		return escapado.replace("\n", "<br>");
	}

	private static final class SecaoAjuda extends JPanel {

		private static final long serialVersionUID = 1L;

		private final JLabel textoLabel = new JLabel();
		private String texto = "";

		SecaoAjuda(String tituloSecao) {
			setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
			setOpaque(false);
			setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
			JLabel tituloLabel = new JLabel(tituloSecao);
			tituloLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 10.5f));
			tituloLabel.setForeground(TITULO_SECAO);
			tituloLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
			textoLabel.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 12f));
			textoLabel.setForeground(EstiloComercioPorto.TINTA);
			textoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
			add(tituloLabel);
			add(Box.createVerticalStrut(6));
			add(textoLabel);
		}

		void definirTexto(String valor, int largura) {
			texto = valor == null ? "" : valor;
			textoLabel.setText("<html><body style='width:" + largura + "px;'>" + html(texto)
					+ "</body></html>");
			revalidate();
			repaint();
		}

		String texto() {
			return texto;
		}

		@Override
		public Dimension getMaximumSize() {
			return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			EstiloComercioPorto.pintarCartaoPergaminho(g2, getWidth(), getHeight());
			g2.dispose();
			super.paintComponent(g);
		}
	}
}
