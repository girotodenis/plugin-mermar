package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MapaXmlEditorTest {

	@TempDir
	Path tempDir;

	private Path copiarMapaXml() throws Exception {
		Path destino = tempDir.resolve("mapa.xml");
		try (InputStream entrada = MapaXmlEditorTest.class.getClassLoader()
				.getResourceAsStream("mermar/catalogos/mapa.xml")) {
			assertNotNull(entrada, "mapa.xml de produção deve estar no classpath");
			Files.copy(entrada, destino);
		}
		return destino;
	}

	@Test
	void leZonasEPortosDoMapaXml() throws Exception {
		MapaXmlEditor editor = new MapaXmlEditor(copiarMapaXml());

		assertEquals(17, editor.zonas().size());
		MapaXmlEditor.ZonaEditor z01 = editor.zona("Z01");
		assertNotNull(z01);
		assertEquals("Nassau", z01.nome());
		assertEquals("Nassau", z01.porto());
		assertEquals("INGLATERRA", z01.nacionalidade());
		assertEquals("P01", z01.portoId());
		assertTrue(z01.possuiPorto());
		assertEquals(116, z01.x(), 1e-9);
		assertEquals(192, z01.y(), 1e-9);
		assertEquals(54, z01.portoX(), 1e-9);
		assertEquals(123, z01.portoY(), 1e-9);
		assertFalse(z01.alterada());

		MapaXmlEditor.ZonaEditor z02 = editor.zona("Z02");
		assertEquals("P02", z02.portoId());

		MapaXmlEditor.ZonaEditor z17 = editor.zona("Z17");
		assertNotNull(z17);
		assertFalse(z17.possuiPorto());
		assertEquals("", z17.portoId());
		assertNull(z17.portoX());
		assertEquals(546, z17.x(), 1e-9);
	}

	@Test
	void moverESalvarAlteraSomenteOsAtributosDaZonaEscolhida() throws Exception {
		Path arquivo = copiarMapaXml();
		String original = Files.readString(arquivo, StandardCharsets.UTF_8);
		assertTrue(original.contains("x=\"116\" y=\"192\" porto-x=\"54\" porto-y=\"123\""));
		MapaXmlEditor editor = new MapaXmlEditor(arquivo);

		assertTrue(editor.moverZona("Z01", 123, 234));
		assertTrue(editor.moverPorto("Z01", 345, 456));
		assertTrue(editor.alterado());
		assertFalse(editor.moverPorto("Z17", 10, 20), "zona sem porto não recebe coordenada de porto");

		editor.salvar();
		assertFalse(editor.alterado());
		String salvo = Files.readString(arquivo, StandardCharsets.UTF_8);
		String esperado = original.replace("x=\"116\" y=\"192\" porto-x=\"54\" porto-y=\"123\"",
				"x=\"123\" y=\"234\" porto-x=\"345\" porto-y=\"456\"");
		assertEquals(esperado, salvo, "o restante do XML deve permanecer intacto");
		assertTrue(salvo.contains("Catálogo estruturado do mapa"));
		assertTrue(salvo.contains("x=\"162\" y=\"378\""), "outras zonas não devem ser alteradas");

		MapaXmlEditor recarregado = new MapaXmlEditor(arquivo);
		MapaXmlEditor.ZonaEditor z01 = recarregado.zona("Z01");
		assertEquals(123, z01.x(), 1e-9);
		assertEquals(234, z01.y(), 1e-9);
		assertEquals(345, z01.portoX(), 1e-9);
		assertEquals(456, z01.portoY(), 1e-9);
	}

	@Test
	void semAlteracoesMantemConteudoOriginal() throws Exception {
		Path arquivo = copiarMapaXml();
		String original = Files.readString(arquivo, StandardCharsets.UTF_8);
		MapaXmlEditor editor = new MapaXmlEditor(arquivo);
		assertEquals(original, editor.gerarConteudo());
	}

	@Test
	void encontraMapaXmlOficialDoReatorPorPadrao() throws Exception {
		String anterior = System.getProperty("mermar.mapa.xml");
		try {
			System.clearProperty("mermar.mapa.xml");
			Path padrao = MapaXmlEditor.resolverArquivoPadrao();
			assertTrue(Files.isRegularFile(padrao), "mapa.xml do módulo mermar-core deve ser localizado");
			assertTrue(padrao.normalize().toString().replace('\\', '/')
					.endsWith("mermar-core/src/main/resources/mermar/catalogos/mapa.xml"));
			assertTrue(Files.readString(padrao, StandardCharsets.UTF_8).contains("Z01"));
		} finally {
			if (anterior == null) {
				System.clearProperty("mermar.mapa.xml");
			} else {
				System.setProperty("mermar.mapa.xml", anterior);
			}
		}
	}

	@Test
	void respeitaPropriedadeDeCaminhoDoMapaXml() {
		String anterior = System.getProperty("mermar.mapa.xml");
		try {
			Path arquivo = tempDir.resolve("mapa-custom.xml");
			System.setProperty("mermar.mapa.xml", arquivo.toString());
			assertEquals(arquivo.toAbsolutePath().normalize(), MapaXmlEditor.resolverArquivoPadrao());
		} finally {
			if (anterior == null) {
				System.clearProperty("mermar.mapa.xml");
			} else {
				System.setProperty("mermar.mapa.xml", anterior);
			}
		}
	}
}
