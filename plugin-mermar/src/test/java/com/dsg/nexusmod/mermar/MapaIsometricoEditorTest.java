package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.dsg.nexusmod.mermar.apresentacao.isometrica.LayoutIsometrico;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.PoligonoIsometrico;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.Ponto2D;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.PortoIsometrico;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class MapaIsometricoEditorTest {

	@TempDir
	Path tempDir;

	private Path copiarLayout() throws Exception {
		return copiarLayout(tempDir.resolve("mapa-isometrico.json"));
	}

	private static Path copiarLayout(Path destino) throws Exception {
		Files.createDirectories(destino.getParent());
		try (InputStream entrada = MapaIsometricoEditorTest.class.getClassLoader()
				.getResourceAsStream("mermar/isometrico/mapa-isometrico.json")) {
			assertNotNull(entrada, "layout isométrico de produção deve estar no classpath");
			Files.copy(entrada, destino);
		}
		return destino;
	}

	private static LayoutIsometrico reler(Path arquivo) {
		return LayoutIsometrico.carregar(arquivo, CatalogoXml.carregar().mapa());
	}

	@Test
	void leLayoutAtualCom17Zonas16PortosESlotsExatos() throws Exception {
		MapaIsometricoEditor editor = new MapaIsometricoEditor(copiarLayout());

		assertEquals(17, editor.zonas().size());
		assertEquals(16, editor.layout().portos().size());
		MapaIsometricoEditor.ZonaEditor z01 = editor.zona("Z01");
		assertNotNull(z01);
		assertEquals("Nassau", z01.nome());
		assertEquals("P01", z01.portoId());
		assertTrue(z01.possuiPorto());
		assertEquals(592.0891, z01.x(), 1e-9);
		assertEquals(312.8691, z01.y(), 1e-9);
		assertEquals(579.61, z01.portoX(), 1e-9);
		assertEquals(160, z01.portoY(), 1e-9);
		for (MapaIsometricoEditor.ZonaEditor zona : editor.zonas()) {
			assertEquals(4, zona.ancorasNavio().size(), "4 slots de jogador/navio em " + zona.id());
			assertEquals(6, zona.ancorasNpc().size(), "6 slots de NPC em " + zona.id());
			assertEquals(4, new HashSet<>(zona.ancorasNavio()).size(), "slots de navio distintos em " + zona.id());
			assertEquals(6, new HashSet<>(zona.ancorasNpc()).size(), "slots de NPC distintos em " + zona.id());
			for (Ponto2D slot : zona.ancorasNavio()) {
				assertTrue(zona.poligono().contem(slot), "navio dentro do polígono em " + zona.id());
				assertTrue(slot.x() >= 0 && slot.y() >= 0
						&& slot.x() <= editor.layout().mundoLargura() && slot.y() <= editor.layout().mundoAltura());
			}
			for (Ponto2D slot : zona.ancorasNpc()) {
				assertTrue(zona.poligono().contem(slot), "NPC dentro do polígono em " + zona.id());
				assertTrue(slot.x() >= 0 && slot.y() >= 0
						&& slot.x() <= editor.layout().mundoLargura() && slot.y() <= editor.layout().mundoAltura());
			}
			assertFalse(zona.alterada());
		}
		MapaIsometricoEditor.ZonaEditor z17 = editor.zona("Z17");
		assertNotNull(z17);
		assertFalse(z17.possuiPorto());
		assertEquals("", z17.portoId());
		assertNull(z17.portoX());
		assertNull(z17.portoGeometria());
		assertFalse(editor.alterado());
		assertFalse(editor.snapAtivo(), "snap começa desligado");
	}

	@Test
	void salvaERecarregaSemPerdaComRoundTripCanonicoEAceitoPelaApi() throws Exception {
		Path arquivo = copiarLayout();
		MapaIsometricoEditor editor = new MapaIsometricoEditor(arquivo);
		LayoutIsometrico original = reler(arquivo);
		assertEquals(original.paraJson(), editor.gerarConteudo());

		editor.salvar();
		assertFalse(editor.alterado());
		String salvo = Files.readString(arquivo, StandardCharsets.UTF_8);
		LayoutIsometrico relido = reler(arquivo);
		assertEquals(original.paraJson(), relido.paraJson(), "round-trip salvar→recarregar sem perda");
		assertEquals(relido.paraJson(), salvo);
		MapaIsometricoEditor recarregado = new MapaIsometricoEditor(arquivo);
		assertEquals(17, recarregado.zonas().size());
		assertEquals(16, recarregado.layout().portos().size());
		assertEquals(relido.paraJson(), recarregado.gerarConteudo());
	}

	@Test
	void moverPortoTransladaAncoraEPoligonoPreservandoFormaEZonaId() throws Exception {
		Path arquivo = copiarLayout();
		MapaIsometricoEditor editor = new MapaIsometricoEditor(arquivo);
		PortoIsometrico antes = editor.layout().porto("P02").orElseThrow();
		double areaAntes = antes.poligono().area();
		double larguraAntes = antes.poligono().largura();
		double alturaAntes = antes.poligono().altura();
		List<Ponto2D> verticesAntes = antes.poligono().vertices();

		assertTrue(editor.moverPorto("P02", 600, 600));
		assertTrue(editor.alterado());
		assertTrue(editor.zona("Z02").alterada());
		PortoIsometrico depois = editor.layout().porto("P02").orElseThrow();
		assertEquals("Z02", depois.zonaId());
		assertEquals(600, depois.ancora().x(), 1e-9);
		assertEquals(600, depois.ancora().y(), 1e-9);
		assertEquals(areaAntes, depois.poligono().area(), 1e-9, "área do porto preservada");
		assertEquals(larguraAntes, depois.poligono().largura(), 1e-9);
		assertEquals(alturaAntes, depois.poligono().altura(), 1e-9);
		double dx = 600 - antes.ancora().x();
		double dy = 600 - antes.ancora().y();
		for (int i = 0; i < verticesAntes.size(); i++) {
			assertEquals(verticesAntes.get(i).x() + dx, depois.poligono().vertices().get(i).x(), 1e-9);
			assertEquals(verticesAntes.get(i).y() + dy, depois.poligono().vertices().get(i).y(), 1e-9);
		}
		assertEquals(antes.poligono().vertices().size(), depois.poligono().vertices().size());

		assertTrue(editor.moverPorto("Z02", 590, 590), "aceita também o id da zona dona");
		PortoIsometrico porZona = editor.layout().porto("P02").orElseThrow();
		assertEquals(590, porZona.ancora().x(), 1e-9);
		assertEquals(590, porZona.ancora().y(), 1e-9);

		editor.salvar();
		LayoutIsometrico relido = reler(arquivo);
		assertEquals(590, relido.porto("P02").orElseThrow().ancora().x(), 1e-9);
		assertEquals("Z02", relido.porto("P02").orElseThrow().zonaId());
	}

	@Test
	void portoForaDaZonaOuMundoERejeitadoSemMutar() throws Exception {
		MapaIsometricoEditor editor = new MapaIsometricoEditor(copiarLayout());
		String antes = editor.gerarConteudo();
		PortoIsometrico p02Antes = editor.layout().porto("P02").orElseThrow();

		assertFalse(editor.moverPorto("P02", 2400, 300));
		assertFalse(editor.ultimoErro().isBlank());
		assertEquals(antes, editor.gerarConteudo());
		assertEquals(p02Antes, editor.layout().porto("P02").orElseThrow());
		assertFalse(editor.alterado());

		assertFalse(editor.moverPorto("P02", -50, 600));
		assertFalse(editor.ultimoErro().isBlank());
		assertEquals(antes, editor.gerarConteudo());
		assertFalse(editor.moverPorto("Z17", 100, 100), "Z17 não possui porto");
		assertTrue(editor.ultimoErro().toLowerCase().contains("porto"), editor.ultimoErro());
		assertFalse(editor.moverPorto("P99", 100, 100));
		assertEquals(antes, editor.gerarConteudo());
		assertFalse(editor.alterado());
	}

	@Test
	void moverAncoraZonaNaoAlteraPoligonoNemSlotsERejeitaFronteiraOuFora() throws Exception {
		MapaIsometricoEditor editor = new MapaIsometricoEditor(copiarLayout());
		MapaIsometricoEditor.ZonaEditor z01 = editor.zona("Z01");
		PoligonoIsometrico poligonoAntes = z01.poligono();
		List<Ponto2D> naviosAntes = z01.ancorasNavio();
		List<Ponto2D> npcsAntes = z01.ancorasNpc();
		String antes = editor.gerarConteudo();

		assertTrue(editor.moverAncoraZona("Z01", 600, 300));
		assertEquals(600, editor.zona("Z01").x(), 1e-9);
		assertEquals(300, editor.zona("Z01").y(), 1e-9);
		assertEquals(poligonoAntes, editor.zona("Z01").poligono(), "polígono fixo");
		assertEquals(naviosAntes, editor.zona("Z01").ancorasNavio(), "slots de navio fixos");
		assertEquals(npcsAntes, editor.zona("Z01").ancorasNpc(), "slots de NPC fixos");
		assertTrue(editor.alterado());

		String depoisValido = editor.gerarConteudo();
		assertFalse(editor.moverAncoraZona("Z01", 2559, 1), "fora do polígono");
		assertTrue(editor.ultimoErro().contains("fora do polígono"), editor.ultimoErro());
		assertEquals(depoisValido, editor.gerarConteudo());

		// Vértice/fronteira compartilhada Z01/Z04: deGeometria aceita contido,
		// mas o editor recusa para não ambiguar zonaEm/testes.
		assertFalse(editor.moverAncoraZona("Z01", 734.851, 0), "fronteira compartilhada");
		assertTrue(editor.ultimoErro().toLowerCase().contains("fronteira"), editor.ultimoErro());
		assertEquals(600, editor.zona("Z01").x(), 1e-9);
		assertEquals(300, editor.zona("Z01").y(), 1e-9);
		assertFalse(editor.moverAncoraZona("Z99", 100, 100));
		assertFalse(editor.moverAncoraZona("Z01", Double.NaN, 300));
		assertTrue(editor.ultimoErro().toLowerCase().contains("finitas"), editor.ultimoErro());
		assertEquals(depoisValido, editor.gerarConteudo());
	}

	@Test
	void moverSlotsDeNavioENpcValidaIndiceZonaEPreservaQuantidades() throws Exception {
		MapaIsometricoEditor editor = new MapaIsometricoEditor(copiarLayout());
		List<Ponto2D> naviosOriginal = List.copyOf(editor.zona("Z02").ancorasNavio());
		List<Ponto2D> npcsOriginal = List.copyOf(editor.zona("Z02").ancorasNpc());
		PoligonoIsometrico poligono = editor.zona("Z02").poligono();
		double ancoraZonaX = editor.zona("Z02").x();
		Ponto2D centro = poligono.centroide();

		Ponto2D[] novosNavios = new Ponto2D[4];
		for (int i = 0; i < 4; i++) {
			Ponto2D alvo = new Ponto2D(centro.x() + i * 15, centro.y() - 20);
			assertTrue(poligono.contem(alvo), "alvo de teste dentro de Z02: " + alvo);
			novosNavios[i] = alvo;
			assertTrue(editor.moverAncoraNavio("Z02", i, alvo.x(), alvo.y()));
			assertEquals(alvo, editor.zona("Z02").ancorasNavio().get(i));
		}
		for (int i = 0; i < 4; i++) {
			assertEquals(novosNavios[i], editor.layout().ancorasNavio("Z02").get(i));
		}
		assertEquals(4, editor.zona("Z02").ancorasNavio().size());
		assertEquals(npcsOriginal, editor.zona("Z02").ancorasNpc());
		assertEquals(poligono, editor.zona("Z02").poligono());
		assertEquals(ancoraZonaX, editor.zona("Z02").x(), 1e-9);

		Ponto2D[] novosNpcs = new Ponto2D[6];
		for (int i = 0; i < 6; i++) {
			Ponto2D alvo = new Ponto2D(centro.x() - 40 + i * 15, centro.y() + 20);
			assertTrue(poligono.contem(alvo), "alvo de teste dentro de Z02: " + alvo);
			novosNpcs[i] = alvo;
			assertTrue(editor.moverAncoraNpc("Z02", i, alvo.x(), alvo.y()));
			assertEquals(alvo, editor.zona("Z02").ancorasNpc().get(i));
		}
		for (int i = 0; i < 6; i++) {
			assertEquals(novosNpcs[i], editor.layout().ancorasNpc("Z02").get(i));
		}
		assertEquals(6, editor.zona("Z02").ancorasNpc().size());

		String valido = editor.gerarConteudo();
		assertFalse(editor.moverAncoraNavio("Z02", 0, 2400, 300), "fora da zona/mundo");
		assertFalse(editor.moverAncoraNpc("Z02", 0, 2400, 300), "fora da zona/mundo");
		assertFalse(editor.moverAncoraNavio("Z02", -1, 350, 700), "índice negativo");
		assertFalse(editor.moverAncoraNpc("Z02", -1, 350, 700), "índice negativo");
		assertFalse(editor.moverAncoraNavio("Z02", 4, 350, 700), "índice 4 de navio não existe");
		assertFalse(editor.moverAncoraNpc("Z02", 6, 350, 700), "índice 6 de NPC não existe");
		assertFalse(editor.moverAncoraNavio("Z99", 0, 350, 700));
		assertEquals(valido, editor.gerarConteudo());
		assertEquals(4, editor.layout().ancorasNavio("Z02").size());
		assertEquals(6, editor.layout().ancorasNpc("Z02").size());
	}

	@Test
	void snapDezFicaDesligadoPorPadraoEAplicaQuandoAtivado() throws Exception {
		MapaIsometricoEditor editor = new MapaIsometricoEditor(copiarLayout());
		assertFalse(editor.snapAtivo());
		assertTrue(editor.moverAncoraZona("Z01", 603.7, 297.3));
		assertEquals(603.7, editor.zona("Z01").x(), 1e-9);
		assertEquals(297.3, editor.zona("Z01").y(), 1e-9);

		assertTrue(editor.alternarSnap());
		assertTrue(editor.snapAtivo());
		assertTrue(editor.moverAncoraZona("Z01", 583.7, 296.2));
		assertEquals(580, editor.zona("Z01").x(), 1e-9);
		assertEquals(300, editor.zona("Z01").y(), 1e-9);
		assertTrue(editor.moverAncoraNavio("Z01", 0, 367.8, 287.7));
		assertEquals(new Ponto2D(370, 290), editor.zona("Z01").ancorasNavio().get(0));
		editor.definirSnapAtivo(false);
		assertFalse(editor.snapAtivo());
		assertTrue(editor.moverAncoraZona("Z01", 581.3, 301.9));
		assertEquals(581.3, editor.zona("Z01").x(), 1e-9);
		assertEquals(301.9, editor.zona("Z01").y(), 1e-9);
	}

	@Test
	void backupBakGuardaVersaoAnteriorESobrescreveComAUltimaAnterior() throws Exception {
		Path arquivo = copiarLayout();
		String original = Files.readString(arquivo, StandardCharsets.UTF_8);
		MapaIsometricoEditor editor = new MapaIsometricoEditor(arquivo);
		Path backup = arquivo.resolveSibling("mapa-isometrico.json.bak");

		assertTrue(editor.moverAncoraZona("Z01", 600, 300));
		editor.salvar();
		assertTrue(Files.isRegularFile(backup));
		assertEquals(original, Files.readString(backup, StandardCharsets.UTF_8), "backup = versão anterior");
		String primeiroSalvo = Files.readString(arquivo, StandardCharsets.UTF_8);

		assertTrue(editor.moverAncoraZona("Z01", 610, 310));
		editor.salvar();
		assertEquals(primeiroSalvo, Files.readString(backup, StandardCharsets.UTF_8),
				"backup sobrescrito com a última versão anterior");
		assertEquals(610, reler(arquivo).zona("Z01").orElseThrow().ancora().x(), 1e-9);
	}

	@Test
	void salvamentoInvalidoNaoSobrescreveNemCriaBackup() throws Exception {
		Path arquivo = copiarLayout();
		String original = Files.readString(arquivo, StandardCharsets.UTF_8);
		Path backup = arquivo.resolveSibling("mapa-isometrico.json.bak");
		MapaIsometricoEditor invalido = new MapaIsometricoEditor(arquivo) {
			@Override
			String gerarConteudo() {
				return "{ \"versao\": 1, \"invalido\": ";
			}
		};

		IOException erro = assertThrows(IOException.class, invalido::salvar);
		assertTrue(erro.getMessage().contains("inválido"), erro.getMessage());
		assertEquals(original, Files.readString(arquivo, StandardCharsets.UTF_8),
				"arquivo não pode ser sobrescrito por layout inválido");
		assertFalse(Files.exists(backup), "nenhum backup deve ser criado se a validação falhar");
	}

	@Test
	void recarregarEDescartarRestauramUltimoSalvo() throws Exception {
		Path arquivo = copiarLayout();
		MapaIsometricoEditor editor = new MapaIsometricoEditor(arquivo);
		double xOriginal = editor.zona("Z01").x();
		double yOriginal = editor.zona("Z01").y();

		assertTrue(editor.moverAncoraZona("Z01", 600, 300));
		assertTrue(editor.alterado());
		editor.descartar();
		assertFalse(editor.alterado());
		assertEquals(xOriginal, editor.zona("Z01").x(), 1e-9);
		assertEquals(yOriginal, editor.zona("Z01").y(), 1e-9);

		assertTrue(editor.moverAncoraZona("Z01", 600, 300));
		editor.salvar();
		assertTrue(editor.moverAncoraZona("Z01", 610, 310));
		assertTrue(editor.alterado());
		editor.recarregar();
		assertFalse(editor.alterado());
		assertEquals(600, editor.zona("Z01").x(), 1e-9);
		assertEquals(300, editor.zona("Z01").y(), 1e-9);
	}

	@Test
	void rejeitaLayoutDivergenteDoMapa17Zonas16PortosIdsEPortosNaZona() throws Exception {
		Path arquivo = copiarLayout();
		String original = Files.readString(arquivo, StandardCharsets.UTF_8);
		Path idZona = tempDir.resolve("id-zona-invalido.json");
		Files.writeString(idZona, original.replaceFirst("\"id\": \"Z17\"", "\"id\": \"Z99\""),
				StandardCharsets.UTF_8);
		IOException erroZona = assertThrows(IOException.class, () -> new MapaIsometricoEditor(idZona));
		assertTrue(erroZona.getMessage().contains("Z99"), erroZona.getMessage());

		Path idPorto = tempDir.resolve("id-porto-invalido.json");
		Files.writeString(idPorto, original.replaceFirst("\"id\": \"P16\"", "\"id\": \"P99\""),
				StandardCharsets.UTF_8);
		IOException erroPorto = assertThrows(IOException.class, () -> new MapaIsometricoEditor(idPorto));
		assertTrue(erroPorto.getMessage().contains("P99"), erroPorto.getMessage());

		Path zonaPorto = tempDir.resolve("porto-zona-errada.json");
		Files.writeString(zonaPorto, original.replaceFirst("\"zonaId\": \"Z16\"", "\"zonaId\": \"Z17\""),
				StandardCharsets.UTF_8);
		assertThrows(IOException.class, () -> new MapaIsometricoEditor(zonaPorto));
	}

	@Test
	void salvarCopiaBestEffortParaTargetClassesSeDiretorioExistir() throws Exception {
		Path raiz = tempDir.resolve("projeto");
		Path fonte = raiz.resolve("mermar-apresentacao-isometrica/src/main/resources/mermar/isometrico/mapa-isometrico.json");
		copiarLayout(fonte);
		Path targetDir = raiz.resolve("mermar-apresentacao-isometrica/target/classes/mermar/isometrico");
		Files.createDirectories(targetDir);
		MapaIsometricoEditor editor = new MapaIsometricoEditor(fonte);
		assertTrue(editor.moverAncoraZona("Z01", 600, 300));
		editor.salvar();
		Path copia = targetDir.resolve("mapa-isometrico.json");
		assertTrue(Files.isRegularFile(copia), "cópia best-effort para target/classes");
		assertEquals(Files.readString(fonte, StandardCharsets.UTF_8),
				Files.readString(copia, StandardCharsets.UTF_8));
		assertEquals(600, reler(copia).zona("Z01").orElseThrow().ancora().x(), 1e-9);
	}

	@Test
	void salvarEmArquivoTemporarioNuncaTocaTargetClassesDoModulo() throws Exception {
		Path raiz = tempDir.resolve("nao-canonico");
		Path targetDir = raiz.resolve("mermar-apresentacao-isometrica/target/classes/mermar/isometrico");
		Files.createDirectories(targetDir);
		Path arquivo = raiz.resolve("mapa-isometrico.json");
		copiarLayout(arquivo);
		MapaIsometricoEditor editor = new MapaIsometricoEditor(arquivo);
		assertTrue(editor.moverAncoraZona("Z01", 600, 300));
		editor.salvar();
		assertFalse(Files.exists(targetDir.resolve("mapa-isometrico.json")),
				"salvar cópia temporária não pode copiar para target/classes");
	}

	@Test
	void encontraLayoutOficialPorPadraoERespeitaPropriedade() throws Exception {
		String anterior = System.getProperty(MapaIsometricoEditor.PROPRIEDADE_ARQUIVO);
		try {
			System.clearProperty(MapaIsometricoEditor.PROPRIEDADE_ARQUIVO);
			Path padrao = MapaIsometricoEditor.resolverArquivoPadrao();
			assertTrue(Files.isRegularFile(padrao), "mapa-isometrico.json do módulo deve ser localizado");
			assertTrue(padrao.normalize().toString().replace('\\', '/')
					.endsWith("mermar-apresentacao-isometrica/src/main/resources/mermar/isometrico/mapa-isometrico.json"));
			assertTrue(Files.readString(padrao, StandardCharsets.UTF_8).contains("Z01"));

			Path arquivo = tempDir.resolve("layout-custom.json");
			System.setProperty(MapaIsometricoEditor.PROPRIEDADE_ARQUIVO, arquivo.toString());
			assertEquals(arquivo.toAbsolutePath().normalize(), MapaIsometricoEditor.resolverArquivoPadrao());
		} finally {
			if (anterior == null) {
				System.clearProperty(MapaIsometricoEditor.PROPRIEDADE_ARQUIVO);
			} else {
				System.setProperty(MapaIsometricoEditor.PROPRIEDADE_ARQUIVO, anterior);
			}
		}
	}
}
