package com.dsg.nexusmod.mermar.apresentacao.isometrica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.MapaCatalogo;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class LayoutIsometricoTest {

	private static final MapaCatalogo MAPA = CatalogoXml.carregar().mapa();

	private static String jsonPadrao() throws IOException {
		try (InputStream in = LayoutIsometrico.class.getResourceAsStream(LayoutIsometrico.RECURSO)) {
			assertNotNull(in, "recurso de layout deve existir no classpath");
			return new String(in.readAllBytes(), StandardCharsets.UTF_8);
		}
	}

	private static Ponto2D ponto(Number x, Number y) {
		return new Ponto2D(x.doubleValue(), y.doubleValue());
	}

	@Test
	void carregaLayoutPadraoCom17ZonasE16PortosValidosContraMapaXml() throws IOException {
		LayoutIsometrico layout = LayoutIsometrico.carregar();
		assertEquals(LayoutIsometrico.VERSAO_SUPORTADA, layout.versao());
		assertEquals(2560.0, layout.mundoLargura(), 1e-9);
		assertEquals(1440.0, layout.mundoAltura(), 1e-9);
		assertEquals("TOPO_ESQUERDA", layout.origem());
		assertEquals("2:1", layout.proporcao());
		assertEquals(17, layout.zonas().size());
		assertEquals(16, layout.portos().size());

		Set<String> zonesEsperadas = MAPA.porId().keySet();
		assertEquals(17, zonesEsperadas.size());
		assertEquals(zonesEsperadas, layout.zonasPorId().keySet());
		for (int i = 1; i <= 17; i++) {
			String id = String.format("Z%02d", i);
			assertTrue(layout.zona(id).isPresent(), "zona ausente: " + id);
		}

		Map<String, ZonaMapa> portosEsperados = MAPA.portosPorId();
		assertEquals(16, portosEsperados.size());
		assertEquals(portosEsperados.keySet(), layout.portosPorId().keySet());
		for (Map.Entry<String, ZonaMapa> entrada : portosEsperados.entrySet()) {
			String portoId = entrada.getKey();
			PortoIsometrico porto = layout.porto(portoId).orElseThrow();
			assertEquals(entrada.getValue().id(), porto.zonaId(),
					"porto " + portoId + " deve pertencer à zona " + entrada.getValue().id());
			ZonaIsometrica zona = layout.zona(porto.zonaId()).orElseThrow();
			assertTrue(zona.poligono().contem(porto.ancora()));
			for (Ponto2D vertice : porto.poligono().vertices()) {
				assertTrue(zona.poligono().contem(vertice),
						"polígono do porto " + portoId + " deve estar contido em " + zona.id());
			}
			assertTrue(porto.poligono().contem(porto.ancora()));
		}
		// Z17 não tem porto e não existe P17.
		assertTrue(layout.portos().stream().noneMatch(porto -> "Z17".equals(porto.zonaId())));
		assertTrue(layout.porto("P17").isEmpty());
		assertTrue(layout.zona("Z17").orElseThrow().poligono().contem(layout.zona("Z17").orElseThrow().ancora()));

		// IDs do JSON correspondem exatamente aos do mapa.xml.
		assertEquals(MAPA.porId().keySet(), layout.zonasPorId().keySet());
	}

	@Test
	void geometriaCobreOMundoComCelulasVoronoiSemSobreposicaoIndevida() {
		LayoutIsometrico layout = LayoutIsometrico.carregar();
		double areaTotal = 0.0;
		for (ZonaIsometrica zona : layout.zonas()) {
			PoligonoIsometrico poligono = zona.poligono();
			assertTrue(poligono.area() > 0, "polígono com área positiva: " + zona.id());
			areaTotal += poligono.area();
			for (Ponto2D vertice : poligono.vertices()) {
				assertTrue(vertice.x() >= -1e-9 && vertice.y() >= -1e-9
						&& vertice.x() <= 2560.0 + 1e-9 && vertice.y() <= 1440.0 + 1e-9,
						"vértice dentro do mundo: " + vertice);
			}
			assertTrue(poligono.contem(zona.ancora()), "âncora dentro da zona " + zona.id());
			assertTrue(zona.ancora().x() >= 0.0 && zona.ancora().x() <= 2560.0
					&& zona.ancora().y() >= 0.0 && zona.ancora().y() <= 1440.0,
					"âncora dentro do mundo: " + zona.ancora());
			assertEquals(LayoutIsometrico.ANCORAS_NAVIO_POR_ZONA, zona.ancorasNavio().size(),
					"4 slots de navio por zona");
			assertEquals(LayoutIsometrico.ANCORAS_NPC_POR_ZONA, zona.ancorasNpc().size(),
					"6 slots de NPC por zona");
			assertEquals(4, zona.ancorasNavio().stream().distinct().count());
			assertEquals(6, zona.ancorasNpc().stream().distinct().count());
			Set<Ponto2D> todosSlots = new java.util.HashSet<>(zona.ancorasNavio());
			todosSlots.addAll(zona.ancorasNpc());
			assertEquals(10, todosSlots.size(), "4 navios + 6 NPCs devem ser pontos distintos");
			for (Ponto2D slot : todosSlots) {
				assertTrue(slot.x() >= 0.0 && slot.x() <= 2560.0 && slot.y() >= 0.0
						&& slot.y() <= 1440.0, "slot dentro do mundo: " + slot);
			}
			for (Ponto2D slot : zona.ancorasNavio()) {
				assertTrue(poligono.contem(slot), "slot de navio dentro de " + zona.id());
			}
			for (Ponto2D slot : zona.ancorasNpc()) {
				assertTrue(poligono.contem(slot), "slot de NPC dentro de " + zona.id());
			}
		}
		assertEquals(2560.0 * 1440.0, areaTotal, 0.1,
				"soma das áreas das zonas deve cobrir exatamente o mundo 2560x1440");
		// Amostragem em grade: todo ponto do mundo pertence a exatamente uma célula
		// (a soma das áreas acima garante que não há sobreposição nem lacuna).
		int amostrados = 0;
		for (int x = 37; x < 2560; x += 137) {
			for (int y = 41; y < 1440; y += 113) {
				Ponto2D ponto = new Ponto2D(x, y);
				int contidas = 0;
				for (ZonaIsometrica zona : layout.zonas()) {
					if (zona.poligono().contem(ponto)) {
						contidas++;
					}
				}
				assertEquals(1, contidas, "ponto deve pertencer a exatamente uma célula: " + ponto);
				assertTrue(layout.zonaEm(ponto).isPresent(), "ponto sem zona na cobertura: " + ponto);
				amostrados++;
			}
		}
		assertTrue(amostrados > 100);
		for (ZonaIsometrica zona : layout.zonas()) {
			assertEquals(zona.id(), layout.zonaEm(zona.ancora()).orElseThrow().id());
			assertEquals(4, layout.ancorasNavio(zona.id()).size());
			assertEquals(6, layout.ancorasNpc(zona.id()).size());
		}
		assertEquals(17, layout.ancorasNavioPorZona().size());
		assertEquals(17, layout.ancorasNpcPorZona().size());
		for (PortoIsometrico porto : layout.portos()) {
			assertEquals(porto.ancora(), layout.ancoraPorto(porto.id()).orElseThrow());
			assertTrue(porto.poligono().area() > 0, "polígono do porto com área positiva: " + porto.id());
		}
		// Fora do mundo não há zona.
		assertTrue(layout.zonaEm(-10.0, -10.0).isEmpty());
		assertTrue(layout.zonaEm(3000.0, 2000.0).isEmpty());
		assertTrue(layout.zonaEm((Ponto2D) null).isEmpty());
		assertTrue(layout.zona("Z99").isEmpty());
		assertTrue(layout.porto("P99").isEmpty());
		assertTrue(layout.ancorasNavio("Z99").isEmpty());
		assertTrue(layout.ancorasNpc("Z99").isEmpty());
		assertFalse(layout.zonas().isEmpty());
	}

	@Test
	void spritesDosPortosCabemNoMundoComMargemSemClipping() {
		LayoutIsometrico layout = LayoutIsometrico.carregar();
		double meiaLargura = LayoutIsometrico.PORTO_LARGURA_MUNDO / 2.0;
		double pivoY = LayoutIsometrico.PORTO_ALTURA_MUNDO - LayoutIsometrico.PORTO_MARGEM_BASE_MUNDO;
		double baseY = LayoutIsometrico.PORTO_ALTURA_MUNDO - pivoY;
		double margemMinima = Double.POSITIVE_INFINITY;
		double minAncoraY = Double.POSITIVE_INFINITY;
		double maxAncoraY = Double.NEGATIVE_INFINITY;
		for (PortoIsometrico porto : layout.portos()) {
			Ponto2D ancora = porto.ancora();
			minAncoraY = Math.min(minAncoraY, ancora.y());
			maxAncoraY = Math.max(maxAncoraY, ancora.y());
			double minX = ancora.x() - meiaLargura;
			double maxX = ancora.x() + meiaLargura;
			double minY = ancora.y() - pivoY;
			double maxY = ancora.y() + baseY;
			assertTrue(minX >= 0.0 && minY >= 0.0 && maxX <= layout.mundoLargura()
					&& maxY <= layout.mundoAltura(),
					"retângulo 180x135 (pivô base 16) do porto " + porto.id()
							+ " não pode ser recortado pelo mundo: [" + minX + "," + minY + "]..["
							+ maxX + "," + maxY + "]");
			double margem = Math.min(Math.min(minX, layout.mundoLargura() - maxX),
					Math.min(minY, layout.mundoAltura() - maxY));
			assertTrue(margem >= 16.0, "porto " + porto.id() + " deve ter margem mínima de 16 mundo: "
					+ margem);
			margemMinima = Math.min(margemMinima, margem);
		}
		assertTrue(margemMinima >= 24.0, "margem mínima dos sprites de porto: " + margemMinima);
		// A margem vertical do mapeamento 2D→mundo é 160 mundo no topo e na base
		// (âncoras dos portos entre y=160 e y=1280); logo o sprite mais ao norte
		// (topo em y=160-119=41) e o mais ao sul (base em y=1280+16=1296) cabem.
		assertEquals(160.0, minAncoraY, 1e-3, "âncora de porto mais ao norte na margem de 160");
		assertTrue(maxAncoraY <= layout.mundoAltura() - 160.0 + 1e-3,
				"âncora de porto mais ao sul deve respeitar a margem inferior de 160: " + maxAncoraY);
	}

	@Test
	void disposicaoAcompanhaCoordenadasClassicasDoMapaXml() {
		LayoutIsometrico layout = LayoutIsometrico.carregar();
		List<ZonaMapa> zonas = List.copyOf(MAPA.porId().values());
		for (int i = 0; i < zonas.size(); i++) {
			ZonaMapa a = zonas.get(i);
			Ponto2D ancoraA = layout.zona(a.id()).orElseThrow().ancora();
			assertTrue(a.possuiLayout(), "zona sem x/y no mapa.xml: " + a.id());
			for (int j = i + 1; j < zonas.size(); j++) {
				ZonaMapa b = zonas.get(j);
				Ponto2D ancoraB = layout.zona(b.id()).orElseThrow().ancora();
				assertOrdem(a.posicaoX(), b.posicaoX(), ancoraA.x(), ancoraB.x(),
						"ordem X das zonas " + a.id() + "/" + b.id());
				assertOrdem(a.posicaoY(), b.posicaoY(), ancoraA.y(), ancoraB.y(),
						"ordem Y das zonas " + a.id() + "/" + b.id());
			}
		}
		List<Map.Entry<String, ZonaMapa>> portos = List.copyOf(MAPA.portosPorId().entrySet());
		for (int i = 0; i < portos.size(); i++) {
			ZonaMapa a = portos.get(i).getValue();
			Ponto2D ancoraA = layout.ancoraPorto(portos.get(i).getKey()).orElseThrow();
			assertTrue(a.possuiLayoutPorto(), "porto sem porto-x/porto-y no mapa.xml: " + a.id());
			for (int j = i + 1; j < portos.size(); j++) {
				ZonaMapa b = portos.get(j).getValue();
				Ponto2D ancoraB = layout.ancoraPorto(portos.get(j).getKey()).orElseThrow();
				assertOrdem(a.portoX(), b.portoX(), ancoraA.x(), ancoraB.x(),
						"ordem X dos portos " + portos.get(i).getKey() + "/" + portos.get(j).getKey());
				assertOrdem(a.portoY(), b.portoY(), ancoraA.y(), ancoraB.y(),
						"ordem Y dos portos " + portos.get(i).getKey() + "/" + portos.get(j).getKey());
			}
		}
		// Exemplos geográficos pedidos: norte/sul/leste/oeste acompanham o 2D.
		Ponto2D z01 = layout.zona("Z01").orElseThrow().ancora();
		Ponto2D z03 = layout.zona("Z03").orElseThrow().ancora();
		Ponto2D z04 = layout.zona("Z04").orElseThrow().ancora();
		Ponto2D z09 = layout.zona("Z09").orElseThrow().ancora();
		Ponto2D z10 = layout.zona("Z10").orElseThrow().ancora();
		Ponto2D z13 = layout.zona("Z13").orElseThrow().ancora();
		Ponto2D z14 = layout.zona("Z14").orElseThrow().ancora();
		Ponto2D z15 = layout.zona("Z15").orElseThrow().ancora();
		Ponto2D z17 = layout.zona("Z17").orElseThrow().ancora();
		assertTrue(z01.y() < z17.y() && z04.y() < z17.y(), "Z01/Z04 ao norte");
		assertTrue(z03.y() > z17.y() && z10.y() > z17.y(), "Z03/Z10 ao sul");
		assertTrue(z14.x() > z17.x() && z15.x() > z17.x(), "Z14/Z15 a leste");
		assertTrue(z09.x() < z17.x() && z03.x() < z17.x(), "Z09/Z03 a oeste");
		assertTrue(z14.x() > z13.x(), "Z14 a leste de Z13");
	}

	private static void assertOrdem(double classicoA, double classicoB, double mundoA, double mundoB,
			String mensagem) {
		int cmpClassico = Double.compare(classicoA, classicoB);
		int cmpMundo = Double.compare(mundoA, mundoB);
		if (cmpClassico < 0) {
			assertTrue(cmpMundo < 0, mensagem + ": " + classicoA + " < " + classicoB + " => " + mundoA
					+ " < " + mundoB);
		} else if (cmpClassico > 0) {
			assertTrue(cmpMundo > 0, mensagem + ": " + classicoA + " > " + classicoB + " => " + mundoA
					+ " > " + mundoB);
		} else {
			assertEquals(mundoA, mundoB, 1e-6, mensagem);
		}
	}

	private static String substituirPrimeiroPoligono(String json, String poligono) {
		int inicio = json.indexOf("\"poligono\": [");
		int fim = json.indexOf("], \"ancora\"", inicio);
		assertTrue(inicio >= 0 && fim > inicio, "polígono inicial presente no JSON");
		String mutado = json.substring(0, inicio) + "\"poligono\": " + poligono
				+ json.substring(fim + 1);
		assertFalse(json.equals(mutado), "mutação do polígono deve ter efeito");
		return mutado;
	}

	@Test
	void carregaLayoutComMapaInformadoSemRecarregarCatalogoXml() {
		LayoutIsometrico layout = LayoutIsometrico.carregar(MAPA);
		assertEquals(17, layout.zonas().size());
		assertEquals(16, layout.portos().size());
		assertEquals(MAPA.porId().keySet(), layout.zonasPorId().keySet());
		assertEquals(MAPA.portosPorId().keySet(), layout.portosPorId().keySet());
		for (Map.Entry<String, ZonaMapa> entrada : MAPA.portosPorId().entrySet()) {
			assertEquals(entrada.getValue().id(), layout.porto(entrada.getKey()).orElseThrow().zonaId());
		}
		assertEquals(LAYOUT_IDS_ZONAS, layout.zonas().stream().map(ZonaIsometrica::id).toList());
		assertThrows(NullPointerException.class, () -> LayoutIsometrico.carregar((MapaCatalogo) null));
	}

	private static final List<String> LAYOUT_IDS_ZONAS = List.of("Z01", "Z02", "Z03", "Z04", "Z05",
			"Z06", "Z07", "Z08", "Z09", "Z10", "Z11", "Z12", "Z13", "Z14", "Z15", "Z16", "Z17");

	@Test
	void rejeitaZonaDuplicada() throws IOException {
		String json = jsonPadrao();
		String duplicada = json.replaceFirst("\"id\": \"Z02\"", "\"id\": \"Z01\"");
		assertFalse(json.equals(duplicada), "mutação do JSON deve ter efeito");
		LayoutIsometricoException erro = assertThrows(LayoutIsometricoException.class,
				() -> LayoutIsometrico.deJson(duplicada, MAPA));
		assertTrue(erro.getMessage().toLowerCase().contains("duplicada"), erro.getMessage());
	}

	@Test
	void rejeitaZonaDesconhecida() throws IOException {
		String json = jsonPadrao();
		String desconhecida = json.replaceFirst("\"id\": \"Z17\"", "\"id\": \"Z99\"");
		assertFalse(json.equals(desconhecida));
		LayoutIsometricoException erro = assertThrows(LayoutIsometricoException.class,
				() -> LayoutIsometrico.deJson(desconhecida, MAPA));
		assertTrue(erro.getMessage().toLowerCase().contains("desconhecida"), erro.getMessage());
	}

	@Test
	void rejeitaPortoDuplicado() throws IOException {
		String json = jsonPadrao();
		String duplicado = json.replaceFirst("\"id\": \"P02\"", "\"id\": \"P01\"");
		assertFalse(json.equals(duplicado));
		LayoutIsometricoException erro = assertThrows(LayoutIsometricoException.class,
				() -> LayoutIsometrico.deJson(duplicado, MAPA));
		assertTrue(erro.getMessage().toLowerCase().contains("duplicado"), erro.getMessage());
	}

	@Test
	void rejeitaPortoDesconhecido() throws IOException {
		String json = jsonPadrao();
		String desconhecido = json.replaceFirst("\"id\": \"P16\"", "\"id\": \"P99\"");
		assertFalse(json.equals(desconhecido));
		LayoutIsometricoException erro = assertThrows(LayoutIsometricoException.class,
				() -> LayoutIsometrico.deJson(desconhecido, MAPA));
		assertTrue(erro.getMessage().toLowerCase().contains("desconhecido"), erro.getMessage());
	}

	@Test
	void rejeitaPortoEmZonaErrada() throws IOException {
		String json = jsonPadrao();
		String trocado = json
				.replaceFirst("\"id\": \"P01\", \"zonaId\": \"Z01\"", "\"id\": \"P01\", \"zonaId\": \"Z02\"")
				.replaceFirst("\"id\": \"P02\", \"zonaId\": \"Z02\"", "\"id\": \"P02\", \"zonaId\": \"Z01\"");
		assertFalse(json.equals(trocado));
		String finalJson = trocado;
		LayoutIsometricoException erro = assertThrows(LayoutIsometricoException.class,
				() -> LayoutIsometrico.deJson(finalJson, MAPA));
		assertTrue(erro.getMessage().contains("P01") && erro.getMessage().contains("Z01")
				&& erro.getMessage().contains("Z02"), erro.getMessage());
	}

	@Test
	void rejeitaPortoDeclaradoNaZ17QueNaoPossuiPorto() throws IOException {
		String json = jsonPadrao();
		String comPortoZ17 = json.replaceFirst("\"id\": \"P16\", \"zonaId\": \"Z16\"",
				"\"id\": \"P16\", \"zonaId\": \"Z17\"");
		assertFalse(json.equals(comPortoZ17));
		LayoutIsometricoException erro = assertThrows(LayoutIsometricoException.class,
				() -> LayoutIsometrico.deJson(comPortoZ17, MAPA));
		assertTrue(erro.getMessage().contains("P16") && erro.getMessage().contains("Z16")
				&& erro.getMessage().contains("Z17"), erro.getMessage());
	}

	@Test
	void rejeitaGeometriaInvalidaEJsonMalformado() throws IOException {
		String json = jsonPadrao();
		String foraDoMundo = substituirPrimeiroPoligono(json,
				"[[9999, 0], [10, 0], [20, 0]]");
		LayoutIsometricoException erroFora = assertThrows(LayoutIsometricoException.class,
				() -> LayoutIsometrico.deJson(foraDoMundo, MAPA));
		assertTrue(erroFora.getMessage().contains("fora do mundo"), erroFora.getMessage());

		String areaZeroJson = substituirPrimeiroPoligono(json,
				"[[200, 200], [300, 200], [400, 200]]");
		LayoutIsometricoException areaZero = assertThrows(LayoutIsometricoException.class,
				() -> LayoutIsometrico.deJson(areaZeroJson, MAPA));
		assertTrue(areaZero.getMessage().contains("área nula"), areaZero.getMessage());

		assertThrows(LayoutIsometricoException.class, () -> LayoutIsometrico.deJson("{", MAPA));
		assertThrows(LayoutIsometricoException.class, () -> LayoutIsometrico.deJson("   ", MAPA));
		assertThrows(LayoutIsometricoException.class, () -> LayoutIsometrico.deJson("[1, 2]", MAPA));
		assertThrows(NullPointerException.class, () -> LayoutIsometrico.deJson(json, null));

		String versaoErrada = json.replaceFirst("\"versao\": 1", "\"versao\": 2");
		LayoutIsometricoException erroVersao = assertThrows(LayoutIsometricoException.class,
				() -> LayoutIsometrico.deJson(versaoErrada, MAPA));
		assertTrue(erroVersao.getMessage().contains("Versão"), erroVersao.getMessage());
	}
}
