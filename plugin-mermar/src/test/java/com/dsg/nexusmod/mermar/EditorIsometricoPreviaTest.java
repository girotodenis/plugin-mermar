package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.dsg.nexusmod.mermar.EditorIsometricoPrevia.Selecao;
import com.dsg.nexusmod.mermar.EditorIsometricoPrevia.TipoSelecao;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.CameraIsometrica;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.LayoutIsometrico;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.Ponto2D;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.PortoIsometrico;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.ZonaIsometrica;

class EditorIsometricoPreviaTest {

	@TempDir
	Path tempDir;

	private MapaIsometricoEditor editorCopia() throws Exception {
		Path destino = tempDir.resolve("mapa-isometrico.json");
		try (InputStream entrada = EditorIsometricoPreviaTest.class.getClassLoader()
				.getResourceAsStream("mermar/isometrico/mapa-isometrico.json")) {
			assertNotNull(entrada);
			Files.copy(entrada, destino);
		}
		return new MapaIsometricoEditor(destino);
	}

	@Test
	void cameraFitContainNoEditorConverteMundoTelaEZoomAncoradoNoCursor() throws Exception {
		MapaIsometricoEditor editor = editorCopia();
		EditorIsometricoPrevia previa = new EditorIsometricoPrevia(editor);
		int largura = 1000;
		int altura = 1000;
		previa.setSize(largura, altura);
		double mundoLargura = editor.layout().mundoLargura();
		double mundoAltura = editor.layout().mundoAltura();
		double fitContain = Math.min(largura / mundoLargura, altura / mundoAltura);
		double fitCoverJogo = new CameraIsometrica(mundoLargura, mundoAltura, largura, altura).zoom();

		assertTrue(previa.camera().emFit());
		assertEquals(fitContain, previa.camera().zoom(), 1e-9, "editor usa fit contain");
		assertNotEquals(fitCoverJogo, previa.camera().zoom(), 1e-9,
				"jogo/tabuleiro continua usando fit cover");
		double[] cantoSuperior = previa.mundoParaTela(0, 0);
		double[] cantoInferior = previa.mundoParaTela(mundoLargura, mundoAltura);
		assertTrue(cantoSuperior[0] >= -1e-6 && cantoSuperior[1] >= -1e-6
				&& cantoInferior[0] <= largura + 1e-6 && cantoInferior[1] <= altura + 1e-6,
				"fit contain mostra o mundo inteiro dentro do viewport");

		previa.setSize(1280, 720);
		double[] tela = previa.mundoParaTela(600, 300);
		assertEquals(300, tela[0], 1e-9);
		assertEquals(150, tela[1], 1e-9);
		double[] mundo = previa.converterParaMundo((int) Math.round(tela[0]), (int) Math.round(tela[1]));
		assertEquals(600, mundo[0], 1e-9);
		assertEquals(300, mundo[1], 1e-9);

		previa.zoomEmCursor((int) Math.round(tela[0]), (int) Math.round(tela[1]), 2.0);
		assertEquals(1.0, previa.camera().zoom(), 1e-9);
		double[] mundoAposZoom = previa.converterParaMundo((int) Math.round(tela[0]), (int) Math.round(tela[1]));
		assertEquals(600, mundoAposZoom[0], 1e-6, "zoom ancorado no cursor");
		assertEquals(300, mundoAposZoom[1], 1e-6, "zoom ancorado no cursor");

		double centroAntes = previa.camera().centroMundoX();
		previa.pan(40, 0);
		assertTrue(previa.camera().centroMundoX() != centroAntes, "pan altera o centro");
		previa.resetCamera();
		assertTrue(previa.camera().emFit());
		assertEquals(0.5, previa.camera().zoom(), 1e-9, "Ver tudo/Home volta ao fit contain");
	}

	@Test
	void todasAsDezAlcasPorZonaProjetamDentroDoViewportNoFitInicial() throws Exception {
		MapaIsometricoEditor editor = editorCopia();
		EditorIsometricoPrevia previa = new EditorIsometricoPrevia(editor);
		int largura = 1280;
		int altura = 720;
		previa.setSize(largura, altura);
		assertTrue(previa.camera().emFit());
		for (ZonaIsometrica zona : editor.layout().zonas()) {
			assertEquals(4, zona.ancorasNavio().size(), "4 slots de jogador em " + zona.id());
			assertEquals(6, zona.ancorasNpc().size(), "6 slots de NPC em " + zona.id());
			for (Ponto2D slot : zona.ancorasNavio()) {
				assertDentroDoViewport(previa, slot, largura, altura, zona.id() + " navio");
			}
			for (Ponto2D slot : zona.ancorasNpc()) {
				assertDentroDoViewport(previa, slot, largura, altura, zona.id() + " NPC");
			}
			assertDentroDoViewport(previa, zona.ancora(), largura, altura, zona.id() + " âncora");
		}
		for (PortoIsometrico porto : editor.layout().portos()) {
			assertDentroDoViewport(previa, porto.ancora(), largura, altura, porto.id() + " âncora");
		}
		for (ZonaIsometrica zona : editor.layout().zonas()) {
			Ponto2D mercador = editor.layout().ancoraMercador(zona.id()).orElseThrow();
			assertDentroDoViewport(previa, mercador, largura, altura, zona.id() + " âncora do mercador");
		}
	}

	private static void assertDentroDoViewport(EditorIsometricoPrevia previa, Ponto2D mundo, int largura, int altura,
			String contexto) {
		double[] tela = previa.mundoParaTela(mundo.x(), mundo.y());
		assertTrue(tela[0] >= 0 && tela[0] <= largura && tela[1] >= 0 && tela[1] <= altura,
				contexto + " deve ficar no viewport no fit contain, tela=(" + tela[0] + "," + tela[1] + ")");
	}

	@Test
	void selecaoPorCliquePriorizaHandlesEPortosEDepoisZonas() throws Exception {
		MapaIsometricoEditor editor = editorCopia();
		EditorIsometricoPrevia previa = new EditorIsometricoPrevia(editor);
		previa.setSize(1280, 720);

		PortoIsometrico porto = editor.layout().porto("P02").orElseThrow();
		double[] telaPorto = previa.mundoParaTela(porto.ancora().x(), porto.ancora().y());
		Selecao selecaoPorto = previa.selecionarEm((int) Math.round(telaPorto[0]),
				(int) Math.round(telaPorto[1]));
		assertEquals(Selecao.porto("P02"), selecaoPorto);

		Ponto2D ancoraZ01 = editor.layout().zona("Z01").orElseThrow().ancora();
		double[] telaZona = previa.mundoParaTela(ancoraZ01.x(), ancoraZ01.y());
		Selecao selecaoZona = previa.selecionarEm((int) Math.round(telaZona[0]),
				(int) Math.round(telaZona[1]));
		assertTrue(selecaoZona != null && selecaoZona.tipo() == TipoSelecao.ZONA
				&& selecaoZona.id().equals("Z01"), String.valueOf(selecaoZona));

		Ponto2D slotNavio = editor.layout().ancorasNavio("Z02").get(0);
		double[] telaNavio = previa.mundoParaTela(slotNavio.x(), slotNavio.y());
		assertEquals(Selecao.navio("Z02", 0),
				previa.selecionarEm((int) Math.round(telaNavio[0]), (int) Math.round(telaNavio[1])));

		Ponto2D slotNpc = editor.layout().ancorasNpc("Z02").get(1);
		double[] telaNpc = previa.mundoParaTela(slotNpc.x(), slotNpc.y());
		assertEquals(Selecao.npc("Z02", 1),
				previa.selecionarEm((int) Math.round(telaNpc[0]), (int) Math.round(telaNpc[1])));

		for (int i = 0; i < 4; i++) {
			Ponto2D slot = editor.layout().ancorasNavio("Z01").get(i);
			double[] tela = previa.mundoParaTela(slot.x(), slot.y());
			assertEquals(Selecao.navio("Z01", i),
					previa.selecionarEm((int) Math.round(tela[0]), (int) Math.round(tela[1])));
		}
		for (int i = 0; i < 6; i++) {
			Ponto2D slot = editor.layout().ancorasNpc("Z01").get(i);
			double[] tela = previa.mundoParaTela(slot.x(), slot.y());
			assertEquals(Selecao.npc("Z01", i),
					previa.selecionarEm((int) Math.round(tela[0]), (int) Math.round(tela[1])));
		}
	}

	@Test
	void todosOsQuatroNaviosESeisNpcsDeCadaZonaSaoSelecionaveisPorClique() throws Exception {
		MapaIsometricoEditor editor = editorCopia();
		EditorIsometricoPrevia previa = new EditorIsometricoPrevia(editor);
		previa.setSize(1280, 720);
		for (ZonaIsometrica zona : editor.layout().zonas()) {
			for (int i = 0; i < 4; i++) {
				Ponto2D slot = zona.ancorasNavio().get(i);
				double[] tela = previa.mundoParaTela(slot.x(), slot.y());
				assertEquals(Selecao.navio(zona.id(), i),
						previa.selecionarEm((int) Math.round(tela[0]), (int) Math.round(tela[1])),
						"navio " + i + " de " + zona.id());
			}
			for (int i = 0; i < 6; i++) {
				Ponto2D slot = zona.ancorasNpc().get(i);
				double[] tela = previa.mundoParaTela(slot.x(), slot.y());
				assertEquals(Selecao.npc(zona.id(), i),
						previa.selecionarEm((int) Math.round(tela[0]), (int) Math.round(tela[1])),
						"NPC " + i + " de " + zona.id());
			}
		}
	}

	@Test
	void todasAs17AncorasDeMercadorSaoSelecionaveisPorClique() throws Exception {
		MapaIsometricoEditor editor = editorCopia();
		EditorIsometricoPrevia previa = new EditorIsometricoPrevia(editor);
		previa.setSize(1280, 720);
		for (ZonaIsometrica zona : editor.layout().zonas()) {
			Ponto2D mercador = editor.layout().ancoraMercador(zona.id()).orElseThrow();
			double[] tela = previa.mundoParaTela(mercador.x(), mercador.y());
			assertEquals(Selecao.mercador(zona.id()),
					previa.selecionarEm((int) Math.round(tela[0]), (int) Math.round(tela[1])),
					"âncora de mercador de " + zona.id());
		}
	}

	@Test
	void pintaMapaBaseRealEOverlaysEmModoHeadless() throws Exception {
		MapaIsometricoEditor editor = editorCopia();
		EditorIsometricoPrevia previa = new EditorIsometricoPrevia(editor);
		previa.setSize(960, 540);
		previa.definirSelecao(Selecao.porto("P02"));
		previa.definirHover(Selecao.zona("Z01"));
		BufferedImage imagem = new BufferedImage(960, 540, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			previa.paint(g);
		} finally {
			g.dispose();
		}
		assertTrue(imagem.getRGB(480, 270) != 0);
		Set<Integer> cores = new HashSet<>();
		for (int y = 8; y < 540; y += 24) {
			for (int x = 8; x < 960; x += 24) {
				cores.add(imagem.getRGB(x, y));
			}
		}
		assertTrue(cores.size() > 30, "deve pintar mapa-base real e overlays (cores=" + cores.size() + ")");
	}
}
