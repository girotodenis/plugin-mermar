package com.dsg.nexusmod.mermar;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.protocolo.AdaptadorProtocoloJson;
import com.google.gson.JsonObject;

class ProbeProvisoriaTest {

	@Test
	void gerarProbe() throws Exception {
		Partida partida = new Partida("M-PROBE", List.of("J1", "J2"),
				FixtureMapaOficial.preparacaoRevelada());
		partida.registrarMovimento("J1", "Z04", "P04");
		JsonObject publica = AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"));

		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(900, 600);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(publica), "J1");
		BufferedImage imagem = new BufferedImage(900, 600, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			panel.paint(g);
		} finally {
			g.dispose();
		}
		ImageIO.write(imagem, "png", new File("/tmp/probe_tabuleiro.png"));
		ImageIO.write(ArtesMermar.porto("FRANCA"), "png", new File("/tmp/probe_porto.png"));
		panel.liberarRecursos();
	}
}
