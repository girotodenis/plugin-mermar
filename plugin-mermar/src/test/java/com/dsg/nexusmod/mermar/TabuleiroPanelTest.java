package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import org.junit.jupiter.api.Test;

class TabuleiroPanelTest {

	@Test
	void mapaPlaceholderTemDezesseteZonas() {
		assertEquals(17, TabuleiroPanel.quantidadeZonas());
		assertEquals(17, TabuleiroPanel.centrosZonas().length);
	}

	@Test
	void centrosDasZonasEstaoAlinhadosAArteDoTabuleiro() {
		double[][] centros = TabuleiroPanel.centrosZonas();
		assertEquals(370 / 1024.0, centros[0][0], 1e-9, "Nassau alinhado à placa da arte");
		assertEquals(235 / 1024.0, centros[0][1], 1e-9, "Nassau alinhado à placa da arte");
		assertEquals(530 / 1024.0, centros[16][0], 1e-9, "Mar do Caribe alinhado à arte");
		assertEquals(630 / 1024.0, centros[16][1], 1e-9, "Mar do Caribe alinhado à arte");
		for (double[] centro : centros) {
			assertTrue(centro[0] > 0 && centro[0] < 1, "coordenada x normalizada");
			assertTrue(centro[1] > 0 && centro[1] < 1, "coordenada y normalizada");
		}
	}

	@Test
	void tokenAvancaNoQuadro() {
		TabuleiroPanel panel = new TabuleiroPanel();
		TabuleiroPanel.PosicaoRota antes = panel.posicaoToken();
		panel.avancarQuadro();
		TabuleiroPanel.PosicaoRota depois = panel.posicaoToken();

		assertNotEquals(antes.x(), depois.x(), 1e-9);
	}

	@Test
	void pinturaFuncionaEmModoHeadless() {
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(900, 600);
		BufferedImage imagem = new BufferedImage(900, 600, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			panel.paint(g);
		} finally {
			g.dispose();
		}

		assertNotEquals(0, imagem.getRGB(0, 0));
		assertFalse(panel.isAnimando());
		panel.liberarRecursos();
		assertFalse(panel.isAnimando());
	}

	@Test
	void fundoDoNavioUsaCorDoJogadorComTransparencia() {
		for (boolean proprio : new boolean[] { false, true }) {
			BufferedImage imagem = new BufferedImage(240, 240, BufferedImage.TYPE_INT_ARGB);
			Graphics2D g = imagem.createGraphics();
			try {
				TabuleiroPanel.desenharNavioToken(g, 120, 120, 40, new Color(0xE27D7D), proprio, false, null, true);
			} finally {
				g.dispose();
			}
			Color fundo = new Color(imagem.getRGB(164, 120), true);
			assertTrue(fundo.getAlpha() > 0 && fundo.getAlpha() < 255, "fundo do navio deve ser translúcido");
			assertTrue(fundo.getRed() > fundo.getBlue(), "fundo do navio deve usar a cor avermelhada do jogador");
		}
	}

	@Test
	void animacaoIniciaEPara() {
		TabuleiroPanel panel = new TabuleiroPanel();
		assertFalse(panel.isAnimando());
		panel.iniciarAnimacao();
		assertTrue(panel.isAnimando());
		panel.pararAnimacao();
		assertFalse(panel.isAnimando());
	}
}
