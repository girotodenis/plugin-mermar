package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Graphics2D;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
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
import com.dsg.nexusmod.mermar.apresentacao.isometrica.LayoutIsometrico;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.PoligonoIsometrico;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.Ponto2D;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.PortoIsometrico;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.ZonaIsometrica;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class EditorIsometricoPanelTest {

	@TempDir
	Path tempDir;

	private MapaIsometricoEditor editorCopia() throws Exception {
		Path destino = tempDir.resolve("mapa-isometrico.json");
		try (InputStream entrada = EditorIsometricoPanelTest.class.getClassLoader()
				.getResourceAsStream("mermar/isometrico/mapa-isometrico.json")) {
			assertNotNull(entrada);
			Files.copy(entrada, destino);
		}
		return new MapaIsometricoEditor(destino);
	}

	private static int[] telaDe(EditorIsometricoPanel painel, double mundoX, double mundoY) {
		double[] tela = painel.previa().mundoParaTela(mundoX, mundoY);
		return new int[] { (int) Math.round(tela[0]), (int) Math.round(tela[1]) };
	}

	@Test
	void selecionaPorListaEPorCliqueNoMapa() throws Exception {
		MapaIsometricoEditor editor = editorCopia();
		EditorIsometricoPanel painel = new EditorIsometricoPanel(editor);
		painel.previa().setSize(1280, 720);

		painel.selecionarZona("Z01");
		assertEquals(Selecao.zona("Z01"), painel.selecaoAtual());
		assertTrue(painel.coordenadas().contains("Zona Z01"), painel.coordenadas());

		PortoIsometrico porto = editor.layout().porto("P02").orElseThrow();
		int[] telaPorto = telaDe(painel, porto.ancora().x(), porto.ancora().y());
		painel.clicarNoMapa(telaPorto[0], telaPorto[1]);
		assertEquals(Selecao.porto("P02"), painel.selecaoAtual());
		assertTrue(painel.status().contains("Porto P02"), painel.status());

		painel.selecionarNavio("Z02", 0);
		assertEquals(TipoSelecao.NAVIO, painel.selecaoAtual().tipo());
		assertEquals(0, painel.selecaoAtual().indice());

		painel.selecionarNpc("Z02", 1);
		assertEquals(Selecao.npc("Z02", 1), painel.selecaoAtual());

		for (ZonaIsometrica zona : editor.layout().zonas()) {
			for (int i = 0; i < 4; i++) {
				painel.selecionarNavio(zona.id(), i);
				assertEquals(Selecao.navio(zona.id(), i), painel.selecaoAtual());
				assertTrue(painel.coordenadas().contains("navio " + (i + 1)), painel.coordenadas());
			}
			for (int i = 0; i < 6; i++) {
				painel.selecionarNpc(zona.id(), i);
				assertEquals(Selecao.npc(zona.id(), i), painel.selecaoAtual());
				assertTrue(painel.coordenadas().contains("NPC " + (i + 1)), painel.coordenadas());
			}
			painel.selecionarMercador(zona.id());
			assertEquals(Selecao.mercador(zona.id()), painel.selecaoAtual());
			assertTrue(painel.coordenadas().contains("mercador"), painel.coordenadas());
		}
		Selecao ultimaValida = painel.selecaoAtual();
		painel.selecionarNavio("Z02", 4);
		assertEquals(ultimaValida, painel.selecaoAtual(), "índice 4 de navio não deve selecionar");
		painel.selecionarNpc("Z02", 6);
		assertEquals(ultimaValida, painel.selecaoAtual(), "índice 6 de NPC não deve selecionar");
	}

	@Test
	void moverSelecaoPortoZonaESlotsAtualizaStatusEValida() throws Exception {
		MapaIsometricoEditor editor = editorCopia();
		EditorIsometricoPanel painel = new EditorIsometricoPanel(editor);
		painel.previa().setSize(1280, 720);

		painel.selecionarPorto("P02");
		assertTrue(painel.moverSelecaoPara(600, 600));
		assertEquals(600, editor.layout().porto("P02").orElseThrow().ancora().x(), 1e-9);
		assertTrue(painel.status().contains("não salvo"), painel.status());
		assertTrue(painel.coordenadas().contains("Porto P02"), painel.coordenadas());
		assertFalse(painel.moverSelecaoPara(2400, 300), "porto fora da zona deve ser rejeitado");
		assertTrue(painel.status().contains("Movimento inválido"), painel.status());
		assertEquals(600, editor.layout().porto("P02").orElseThrow().ancora().x(), 1e-9);

		painel.selecionarZona("Z01");
		assertTrue(painel.moverSelecaoPara(600, 300));
		assertEquals(600, editor.zona("Z01").x(), 1e-9);
		assertEquals(300, editor.zona("Z01").y(), 1e-9);
		assertFalse(painel.moverSelecaoPara(2559, 1), "âncora fora da zona rejeitada");
		assertEquals(600, editor.zona("Z01").x(), 1e-9);

		PoligonoIsometrico poligono = editor.layout().zona("Z02").orElseThrow().poligono();
		Ponto2D centro = poligono.centroide();
		for (int i = 0; i < 4; i++) {
			painel.selecionarNavio("Z02", i);
			Ponto2D alvo = new Ponto2D(centro.x() + i * 15, centro.y() - 20);
			assertTrue(poligono.contem(alvo));
			assertTrue(painel.moverSelecaoPara(alvo.x(), alvo.y()));
			assertEquals(alvo, editor.layout().ancorasNavio("Z02").get(i));
		}
		assertFalse(painel.moverSelecaoPara(2400, 300));
		assertTrue(painel.status().contains("Movimento inválido"), painel.status());
		assertEquals(4, editor.layout().ancorasNavio("Z02").size());

		for (int i = 0; i < 6; i++) {
			painel.selecionarNpc("Z02", i);
			Ponto2D alvo = new Ponto2D(centro.x() - 40 + i * 15, centro.y() + 20);
			assertTrue(poligono.contem(alvo));
			assertTrue(painel.moverSelecaoPara(alvo.x(), alvo.y()));
			assertEquals(alvo, editor.layout().ancorasNpc("Z02").get(i));
		}
		Ponto2D ultimoNpc = editor.layout().ancorasNpc("Z02").get(5);
		assertFalse(painel.moverSelecaoPara(-10, 600));
		assertEquals(ultimoNpc, editor.layout().ancorasNpc("Z02").get(5));
		assertEquals(6, editor.layout().ancorasNpc("Z02").size());
		assertFalse(editor.moverAncoraNavio("Z02", 4, 350, 700));
		assertFalse(editor.moverAncoraNpc("Z02", 6, 350, 700));

		painel.selecionarMercador("Z02");
		Ponto2D mercadorAlvo = new Ponto2D(centro.x() + 10, centro.y() + 10);
		assertTrue(poligono.contem(mercadorAlvo));
		assertTrue(painel.moverSelecaoPara(mercadorAlvo.x(), mercadorAlvo.y()));
		assertEquals(mercadorAlvo, editor.layout().ancoraMercador("Z02").orElseThrow());
		assertFalse(painel.moverSelecaoPara(2400, 300));
		assertTrue(painel.status().contains("Movimento inválido"), painel.status());
		assertEquals(mercadorAlvo, editor.layout().ancoraMercador("Z02").orElseThrow());
	}

	@Test
	void snapCheckboxECameraZoomPanResetFuncionam() throws Exception {
		MapaIsometricoEditor editor = editorCopia();
		EditorIsometricoPanel painel = new EditorIsometricoPanel(editor);
		painel.previa().setSize(1280, 720);
		assertFalse(painel.snapAtivo());

		painel.selecionarZona("Z01");
		painel.definirSnap(true);
		assertTrue(painel.snapAtivo());
		assertTrue(painel.moverSelecaoPara(603.7, 297.3));
		assertEquals(600, editor.zona("Z01").x(), 1e-9);
		assertEquals(300, editor.zona("Z01").y(), 1e-9);
		painel.definirSnap(false);
		assertTrue(painel.moverSelecaoPara(583.7, 296.2));
		assertEquals(583.7, editor.zona("Z01").x(), 1e-9);
		assertEquals(296.2, editor.zona("Z01").y(), 1e-9);

		EditorIsometricoPrevia previa = painel.previa();
		previa.resetCamera();
		double zoomFit = previa.camera().zoom();
		double fitEsperado = Math.min(1280.0 / editor.layout().mundoLargura(),
				720.0 / editor.layout().mundoAltura());
		assertEquals(fitEsperado, zoomFit, 1e-9);
		previa.zoomNoCentro(1.5);
		assertTrue(previa.camera().zoom() > zoomFit);
		double centroX = previa.camera().centroMundoX();
		previa.pan(30, 0);
		assertTrue(previa.camera().centroMundoX() != centroX);
		previa.resetCamera();
		assertTrue(previa.camera().emFit());
		assertEquals(fitEsperado, previa.camera().zoom(), 1e-9);
	}

	@Test
	void verTudoRestauraFitContainEFocalizaItemForaDaVista() throws Exception {
		MapaIsometricoEditor editor = editorCopia();
		EditorIsometricoPanel painel = new EditorIsometricoPanel(editor);
		EditorIsometricoPrevia previa = painel.previa();
		previa.setSize(1000, 1000);
		double fitContain = Math.min(1000.0 / editor.layout().mundoLargura(),
				1000.0 / editor.layout().mundoAltura());
		painel.verTudo();
		assertTrue(previa.camera().emFit());
		assertEquals(fitContain, previa.camera().zoom(), 1e-9);

		previa.zoomNoCentro(2.0);
		previa.pan(40, 30);
		assertFalse(previa.camera().emFit());
		painel.verTudo();
		assertTrue(previa.camera().emFit());
		assertEquals(fitContain, previa.camera().zoom(), 1e-9, "Ver tudo restaura fit contain");

		previa.setSize(1280, 720);
		previa.resetCamera();
		previa.zoomNoCentro(4.0);
		previa.pan(-2000, 0);
		painel.selecionarZona("Z03");
		Ponto2D ancoraZ03 = editor.layout().zona("Z03").orElseThrow().ancora();
		double[] tela = previa.mundoParaTela(ancoraZ03.x(), ancoraZ03.y());
		assertTrue(tela[0] >= 0 && tela[0] <= 1280 && tela[1] >= 0 && tela[1] <= 720,
				"selecionar item fora da vista deve recentralizar a câmera: " + tela[0] + "," + tela[1]);
	}

	@Test
	void arrasteSinteticoNoMapaMoveAncoraDaZonaSelecionada() throws Exception {
		MapaIsometricoEditor editor = editorCopia();
		EditorIsometricoPanel painel = new EditorIsometricoPanel(editor);
		EditorIsometricoPrevia previa = painel.previa();
		previa.setSize(1280, 720);
		painel.selecionarZona("Z01");

		int[] inicio = telaDe(painel, editor.zona("Z01").x(), editor.zona("Z01").y());
		int[] destino = telaDe(painel, 600, 300);
		long agora = System.currentTimeMillis();
		previa.dispatchEvent(new MouseEvent(previa, MouseEvent.MOUSE_PRESSED, agora,
				InputEvent.BUTTON1_DOWN_MASK, inicio[0], inicio[1], 1, false, MouseEvent.BUTTON1));
		previa.dispatchEvent(new MouseEvent(previa, MouseEvent.MOUSE_DRAGGED, agora + 1,
				InputEvent.BUTTON1_DOWN_MASK, destino[0], destino[1], 0, false, MouseEvent.NOBUTTON));
		previa.dispatchEvent(new MouseEvent(previa, MouseEvent.MOUSE_RELEASED, agora + 2, 0,
				destino[0], destino[1], 1, false, MouseEvent.BUTTON1));

		assertEquals(600, editor.zona("Z01").x(), 1.0 / previa.camera().zoom() + 1e-6);
		assertEquals(300, editor.zona("Z01").y(), 1.0 / previa.camera().zoom() + 1e-6);
		assertTrue(editor.alterado());

		// Arraste sintético também funciona para um slot de NPC (índice máximo 5).
		painel.selecionarNpc("Z02", 5);
		Ponto2D slotNpc = editor.layout().ancorasNpc("Z02").get(5);
		Ponto2D alvoNpc = new Ponto2D(slotNpc.x() + 20, slotNpc.y() - 20);
		int[] inicioNpc = telaDe(painel, slotNpc.x(), slotNpc.y());
		int[] destinoNpc = telaDe(painel, alvoNpc.x(), alvoNpc.y());
		previa.dispatchEvent(new MouseEvent(previa, MouseEvent.MOUSE_PRESSED, agora + 3,
				InputEvent.BUTTON1_DOWN_MASK, inicioNpc[0], inicioNpc[1], 1, false, MouseEvent.BUTTON1));
		previa.dispatchEvent(new MouseEvent(previa, MouseEvent.MOUSE_DRAGGED, agora + 4,
				InputEvent.BUTTON1_DOWN_MASK, destinoNpc[0], destinoNpc[1], 0, false, MouseEvent.NOBUTTON));
		previa.dispatchEvent(new MouseEvent(previa, MouseEvent.MOUSE_RELEASED, agora + 5, 0,
				destinoNpc[0], destinoNpc[1], 1, false, MouseEvent.BUTTON1));
		Ponto2D npcDepois = editor.layout().ancorasNpc("Z02").get(5);
		assertEquals(alvoNpc.x(), npcDepois.x(), 1.0 / previa.camera().zoom() + 1e-6);
		assertEquals(alvoNpc.y(), npcDepois.y(), 1.0 / previa.camera().zoom() + 1e-6);
	}

	@Test
	void cliqueForaDaAreaNaoSelecionaNemMuta() throws Exception {
		MapaIsometricoEditor editor = editorCopia();
		EditorIsometricoPanel painel = new EditorIsometricoPanel(editor);
		painel.previa().setSize(640, 640);
		painel.selecionarZona("Z01");
		double xAntes = editor.zona("Z01").x();
		double yAntes = editor.zona("Z01").y();

		painel.clicarNoMapa(700, 300);
		assertEquals(xAntes, editor.zona("Z01").x(), 1e-9);
		assertEquals(yAntes, editor.zona("Z01").y(), 1e-9);
		assertTrue(painel.status().contains("dentro da área"), painel.status());
	}

	@Test
	void salvarRecarregarDescartarFuncionamEmHeadless() throws Exception {
		MapaIsometricoEditor editor = editorCopia();
		EditorIsometricoPanel painel = new EditorIsometricoPanel(editor);
		painel.previa().setSize(1280, 720);

		painel.selecionarZona("Z01");
		assertTrue(painel.moverSelecaoPara(600, 300));
		painel.salvar();
		assertTrue(painel.status().contains("Salvo em"), painel.status());
		assertFalse(editor.alterado());
		assertEquals(600, LayoutIsometrico.carregar(editor.arquivo(), CatalogoXml.carregar().mapa())
				.zona("Z01").orElseThrow().ancora().x(), 1e-9);

		assertTrue(painel.moverSelecaoPara(610, 310));
		painel.descartar();
		assertFalse(editor.alterado());
		assertEquals(600, editor.zona("Z01").x(), 1e-9);
		assertTrue(painel.status().contains("descartadas"), painel.status());

		// Salvar/recarregar também preserva a âncora do mercador.
		painel.selecionarMercador("Z01");
		assertTrue(painel.moverSelecaoPara(581.3, 281.9));
		painel.salvar();
		assertTrue(painel.status().contains("Salvo em"), painel.status());
		assertEquals(581.3, LayoutIsometrico.carregar(editor.arquivo(), CatalogoXml.carregar().mapa())
				.ancoraMercador("Z01").orElseThrow().x(), 1e-9);
		painel.selecionarZona("Z01");

		assertTrue(painel.moverSelecaoPara(620, 320));
		painel.recarregar();
		assertFalse(editor.alterado());
		assertEquals(600, editor.zona("Z01").x(), 1e-9);
		assertTrue(painel.status().contains("Recarregado"), painel.status());
	}

	@Test
	void previaPintaMapaBaseEOverlaysEmModoHeadless() throws Exception {
		MapaIsometricoEditor editor = editorCopia();
		EditorIsometricoPanel painel = new EditorIsometricoPanel(editor);
		painel.previa().setSize(800, 450);
		painel.selecionarPorto("P02");
		BufferedImage imagem = new BufferedImage(800, 450, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			painel.previa().paint(g);
		} finally {
			g.dispose();
		}
		assertTrue(imagem.getRGB(400, 225) != 0);
		Set<Integer> cores = new HashSet<>();
		for (int y = 6; y < 450; y += 20) {
			for (int x = 6; x < 800; x += 20) {
				cores.add(imagem.getRGB(x, y));
			}
		}
		assertTrue(cores.size() > 25, "mapa-base real + overlays pintados (cores=" + cores.size() + ")");
	}
}
