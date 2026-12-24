package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class EditorMapaPanelTest {

	@TempDir
	Path tempDir;

	private MapaXmlEditor editorCopia() throws Exception {
		Path destino = tempDir.resolve("mapa.xml");
		try (InputStream entrada = EditorMapaPanelTest.class.getClassLoader()
				.getResourceAsStream("mermar/catalogos/mapa.xml")) {
			assertNotNull(entrada);
			Files.copy(entrada, destino);
		}
		return new MapaXmlEditor(destino);
	}

	@Test
	void clicarNoTabuleiroPosicionaZonaEDepoisPorto() throws Exception {
		MapaXmlEditor editor = editorCopia();
		EditorMapaPanel painel = new EditorMapaPanel(editor);
		painel.previa().setSize(600, 600);
		painel.selecionarZona("Z01");
		assertEquals("Z01", painel.zonaSelecionada().id());
		assertEquals(EditorMapaPanel.Alvo.ZONA, painel.alvo());

		painel.clicarNoMapa(300, 300);
		assertEquals(512, editor.zona("Z01").x(), 1e-9);
		assertEquals(512, editor.zona("Z01").y(), 1e-9);
		assertTrue(painel.status().contains("não salvo"));

		painel.definirAlvo(EditorMapaPanel.Alvo.PORTO);
		assertEquals(EditorMapaPanel.Alvo.PORTO, painel.alvo());
		painel.clicarNoMapa(150, 150);
		assertEquals(256, editor.zona("Z01").portoX(), 1e-9);
		assertEquals(256, editor.zona("Z01").portoY(), 1e-9);
		assertEquals(512, editor.zona("Z01").x(), 1e-9, "posição da zona não deve mudar no modo porto");
		assertTrue(painel.status().contains("P01"));

		painel.salvar();
		String salvo = Files.readString(editor.arquivo(), StandardCharsets.UTF_8);
		assertTrue(salvo.contains("x=\"512\" y=\"512\" porto-x=\"256\" porto-y=\"256\""));
		assertTrue(painel.status().contains("Salvo em"));
		assertFalse(editor.alterado());
	}

	@Test
	void zonaSemPortoNaoPermitePosicionarPorto() throws Exception {
		MapaXmlEditor editor = editorCopia();
		EditorMapaPanel painel = new EditorMapaPanel(editor);
		painel.previa().setSize(600, 600);
		painel.selecionarZona("Z17");

		painel.definirAlvo(EditorMapaPanel.Alvo.PORTO);
		assertEquals(EditorMapaPanel.Alvo.ZONA, painel.alvo());
		assertTrue(painel.status().contains("porto"));
		double portoXAntes = editor.zona("Z17").portoX() == null ? -1 : editor.zona("Z17").portoX();
		painel.clicarNoMapa(100, 100);
		assertEquals(portoXAntes, editor.zona("Z17").portoX() == null ? -1 : editor.zona("Z17").portoX());
	}

	@Test
	void clicarForaDaAreaDoMapaNaoAlteraCoordenadas() throws Exception {
		MapaXmlEditor editor = editorCopia();
		EditorMapaPanel painel = new EditorMapaPanel(editor);
		painel.previa().setSize(600, 600);
		painel.selecionarZona("Z01");
		double xAntes = editor.zona("Z01").x();

		painel.clicarNoMapa(700, 300);
		assertEquals(xAntes, editor.zona("Z01").x(), 1e-9);
		assertTrue(painel.status().contains("dentro da área"));
	}

	@Test
	void previaPintaEmModoHeadless() throws Exception {
		MapaXmlEditor editor = editorCopia();
		EditorMapaPanel painel = new EditorMapaPanel(editor);
		painel.previa().setSize(600, 600);
		painel.selecionarZona("Z07");
		painel.definirAlvo(EditorMapaPanel.Alvo.PORTO);
		BufferedImage imagem = new BufferedImage(600, 600, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			painel.previa().paint(g);
		} finally {
			g.dispose();
		}
		assertTrue(imagem.getRGB(300, 300) != 0);
	}
}
