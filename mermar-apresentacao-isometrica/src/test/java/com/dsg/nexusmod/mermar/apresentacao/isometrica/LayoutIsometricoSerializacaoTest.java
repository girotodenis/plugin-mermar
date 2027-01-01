package com.dsg.nexusmod.mermar.apresentacao.isometrica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.dsg.nexusmod.mermar.dominio.MapaCatalogo;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class LayoutIsometricoSerializacaoTest {

	private static final MapaCatalogo MAPA = CatalogoXml.carregar().mapa();

	@TempDir
	Path tempDir;

	private static void assertLayoutIgual(LayoutIsometrico esperado, LayoutIsometrico atual) {
		assertEquals(esperado.versao(), atual.versao());
		assertEquals(esperado.mundoLargura(), atual.mundoLargura(), 0.0);
		assertEquals(esperado.mundoAltura(), atual.mundoAltura(), 0.0);
		assertEquals(esperado.origem(), atual.origem());
		assertEquals(esperado.proporcao(), atual.proporcao());
		assertEquals(esperado.unidade(), atual.unidade());
		assertEquals(17, atual.zonas().size(), "17 zonas");
		assertEquals(16, atual.portos().size(), "16 portos");
		assertEquals(esperado.zonas(), atual.zonas(), "zonas/polígonos/âncoras/slots");
		assertEquals(esperado.portos(), atual.portos(), "portos/polígonos/âncoras");
		assertEquals(esperado.zonasPorId(), atual.zonasPorId());
		assertEquals(esperado.portosPorId(), atual.portosPorId());
		assertEquals(esperado.ancorasNavioPorZona(), atual.ancorasNavioPorZona());
		assertEquals(esperado.ancorasNpcPorZona(), atual.ancorasNpcPorZona());
		for (ZonaIsometrica zona : esperado.zonas()) {
			ZonaIsometrica relida = atual.zona(zona.id()).orElseThrow();
			assertEquals(zona.id(), relida.id());
			assertEquals(zona.poligono().vertices(), relida.poligono().vertices());
			assertEquals(zona.ancora(), relida.ancora());
			assertEquals(zona.ancorasNavio(), relida.ancorasNavio());
			assertEquals(zona.ancorasNpc(), relida.ancorasNpc());
			assertEquals(zona.ancoraMercador(), relida.ancoraMercador());
			assertEquals(esperado.ancoraMercador(zona.id()), atual.ancoraMercador(zona.id()));
		}
		for (PortoIsometrico porto : esperado.portos()) {
			PortoIsometrico relido = atual.porto(porto.id()).orElseThrow();
			assertEquals(porto.id(), relido.id());
			assertEquals(porto.zonaId(), relido.zonaId());
			assertEquals(porto.poligono().vertices(), relido.poligono().vertices());
			assertEquals(porto.ancora(), relido.ancora());
		}
	}

	@Test
	void paraJsonFazRoundTripCompletoEEstavelDoLayoutAtual() {
		LayoutIsometrico original = LayoutIsometrico.carregar();
		assertNotNull(original);
		String primeiro = original.paraJson();
		assertNotNull(primeiro);
		assertTrue(primeiro.startsWith("{\n  \"versao\": "), "schema legível preservado");
		assertTrue(primeiro.endsWith("\n"), "quebra de linha final estável");

		LayoutIsometrico relido = LayoutIsometrico.deJson(primeiro, MAPA);
		assertLayoutIgual(original, relido);
		String segundo = relido.paraJson();
		assertEquals(primeiro, segundo, "paraJson() -> deJson() -> paraJson() deve ser estável");
		assertLayoutIgual(original, LayoutIsometrico.deJson(segundo, MAPA));
	}

	@Test
	void carregaDeArquivoUtf8EFazRoundTrip() throws IOException {
		LayoutIsometrico original = LayoutIsometrico.carregar();
		Path arquivo = tempDir.resolve("layout-roundtrip.json");
		Files.writeString(arquivo, original.paraJson(), StandardCharsets.UTF_8);

		LayoutIsometrico lido = LayoutIsometrico.carregar(arquivo, MAPA);
		assertLayoutIgual(original, lido);
		assertEquals(original.paraJson(), lido.paraJson());

		String utf8 = original.paraJson().replace("\"unidade\": \"px\"", "\"unidade\": \"px-çã\"");
		Path arquivoUtf8 = tempDir.resolve("layout-utf8.json");
		Files.writeString(arquivoUtf8, utf8, StandardCharsets.UTF_8);
		LayoutIsometrico lidoUtf8 = LayoutIsometrico.carregar(arquivoUtf8, MAPA);
		assertEquals("px-çã", lidoUtf8.unidade());
		assertEquals(utf8, lidoUtf8.paraJson());
	}

	@Test
	void preservaPrecisaoDeDoubleNoRoundTrip() {
		LayoutIsometrico base = LayoutIsometrico.carregar();
		List<ZonaIsometrica> zonas = copiarZonas(base);
		ZonaIsometrica z = zonas.get(0);
		Ponto2D centro = z.poligono().centroide();
		double fx = 0.8123456789;
		double fy = 0.7123456789;
		Ponto2D altaPrecisao = new Ponto2D(
				centro.x() * fx + z.ancora().x() * (1.0 - fx),
				centro.y() * fy + z.ancora().y() * (1.0 - fy));
		zonas.set(0, new ZonaIsometrica(z.id(), z.poligono(), altaPrecisao, z.ancorasNavio(),
				z.ancorasNpc(), z.ancoraMercador()));
		LayoutIsometrico lido = montar(base, zonas, copiarPortos(base));
		Ponto2D ancora = lido.zona(z.id()).orElseThrow().ancora();
		assertEquals(altaPrecisao, ancora);
		assertEquals(Double.doubleToLongBits(altaPrecisao.x()),
				Double.doubleToLongBits(ancora.x()));
		assertEquals(Double.doubleToLongBits(altaPrecisao.y()),
				Double.doubleToLongBits(ancora.y()));
		LayoutIsometrico relido = LayoutIsometrico.deJson(lido.paraJson(), MAPA);
		assertEquals(ancora, relido.zona(z.id()).orElseThrow().ancora());
		assertEquals(lido.paraJson(), relido.paraJson());
	}

	@Test
	void ancoraMercadorOpcionalFazFallbackParaAncoraEPreservaRoundTrip() {
		LayoutIsometrico base = LayoutIsometrico.carregar();
		List<ZonaIsometrica> zonas = copiarZonas(base);
		ZonaIsometrica z01 = zonas.get(0);
		// Construtor de 5 argumentos (sem ancoraMercador) continua compatível.
		zonas.set(0, new ZonaIsometrica(z01.id(), z01.poligono(), z01.ancora(),
				z01.ancorasNavio(), z01.ancorasNpc()));
		// Sem exigir desigualdade de slots: mercador pode coincidir com um slot.
		ZonaIsometrica z02 = zonas.get(1);
		zonas.set(1, new ZonaIsometrica(z02.id(), z02.poligono(), z02.ancora(),
				z02.ancorasNavio(), z02.ancorasNpc(), z02.ancorasNavio().get(0)));
		LayoutIsometrico layout = montar(base, zonas, copiarPortos(base));
		assertEquals(z01.ancora(), layout.ancoraMercador("Z01").orElseThrow());
		assertEquals(z02.ancorasNavio().get(0), layout.ancoraMercador("Z02").orElseThrow());
		assertTrue(layout.ancoraMercador("Z99").isEmpty());
		String json = layout.paraJson();
		int ocorrencias = json.split("\"ancoraMercador\"", -1).length - 1;
		assertEquals(16, ocorrencias, "Z01 sem ancoraMercador no JSON; demais 16 presentes");
		LayoutIsometrico relido = LayoutIsometrico.deJson(json, MAPA);
		assertLayoutIgual(layout, relido);
		assertEquals(json, relido.paraJson());
	}

	@Test
	void ancoraMercadorInvalidaForaDoPoligonoERejeitada() {
		LayoutIsometrico base = LayoutIsometrico.carregar();
		List<ZonaIsometrica> zonas = copiarZonas(base);
		ZonaIsometrica z = zonas.get(0);
		Ponto2D fora = new Ponto2D(3000.0, 2000.0);
		zonas.set(0, new ZonaIsometrica(z.id(), z.poligono(), z.ancora(), z.ancorasNavio(),
				z.ancorasNpc(), fora));
		LayoutIsometricoException erro = assertThrows(LayoutIsometricoException.class,
				() -> montar(base, zonas, copiarPortos(base)));
		assertTrue(erro.getMessage().contains("mercador"), erro.getMessage());
		assertTrue(erro.getMessage().contains("fora"), erro.getMessage());
	}

	@Test
	void rejeitaArquivoInexistenteEJsonInvalidoOuDivergente() throws IOException {
		Path inexistente = tempDir.resolve("nao-existe.json");
		LayoutIsometricoException erroArquivo = assertThrows(LayoutIsometricoException.class,
				() -> LayoutIsometrico.carregar(inexistente, MAPA));
		assertTrue(erroArquivo.getMessage().contains(inexistente.toString()), erroArquivo.getMessage());

		Path invalido = tempDir.resolve("invalido.json");
		Files.writeString(invalido, "{ json quebrado", StandardCharsets.UTF_8);
		LayoutIsometricoException erroJson = assertThrows(LayoutIsometricoException.class,
				() -> LayoutIsometrico.carregar(invalido, MAPA));
		assertTrue(erroJson.getMessage().toLowerCase().contains("json"), erroJson.getMessage());

		String mutado = LayoutIsometrico.carregar().paraJson()
				.replaceFirst("\"id\": \"Z17\"", "\"id\": \"Z99\"");
		Path divergente = tempDir.resolve("divergente.json");
		Files.writeString(divergente, mutado, StandardCharsets.UTF_8);
		LayoutIsometricoException erroMapa = assertThrows(LayoutIsometricoException.class,
				() -> LayoutIsometrico.carregar(divergente, MAPA));
		assertTrue(erroMapa.getMessage().contains("Z99"), erroMapa.getMessage());

		assertThrows(NullPointerException.class, () -> LayoutIsometrico.carregar((Path) null, MAPA));
		assertThrows(NullPointerException.class, () -> LayoutIsometrico.carregar(invalido, null));
	}

	private static Ponto2D copiar(Ponto2D ponto) {
		return new Ponto2D(ponto.x(), ponto.y());
	}

	private static List<Ponto2D> copiarPontos(List<Ponto2D> pontos) {
		List<Ponto2D> copia = new ArrayList<>(pontos.size());
		for (Ponto2D ponto : pontos) {
			copia.add(copiar(ponto));
		}
		return copia;
	}

	private static List<ZonaIsometrica> copiarZonas(LayoutIsometrico layout) {
		List<ZonaIsometrica> zonas = new ArrayList<>();
		for (ZonaIsometrica zona : layout.zonas()) {
			PoligonoIsometrico poligono = new PoligonoIsometrico(copiarPontos(zona.poligono().vertices()));
			zonas.add(new ZonaIsometrica(zona.id(), poligono, copiar(zona.ancora()),
					copiarPontos(zona.ancorasNavio()), copiarPontos(zona.ancorasNpc()),
					zona.ancoraMercador() == null ? null : copiar(zona.ancoraMercador())));
		}
		return zonas;
	}

	private static List<PortoIsometrico> copiarPortos(LayoutIsometrico layout) {
		List<PortoIsometrico> portos = new ArrayList<>();
		for (PortoIsometrico porto : layout.portos()) {
			PoligonoIsometrico poligono = new PoligonoIsometrico(copiarPontos(porto.poligono().vertices()));
			portos.add(new PortoIsometrico(porto.id(), porto.zonaId(), poligono, copiar(porto.ancora())));
		}
		return portos;
	}

	private static LayoutIsometrico montar(LayoutIsometrico base, List<ZonaIsometrica> zonas,
			List<PortoIsometrico> portos) {
		return LayoutIsometrico.deGeometria(base.versao(), base.mundoLargura(), base.mundoAltura(),
				base.origem(), base.proporcao(), base.unidade(), zonas, portos, MAPA);
	}

	@Test
	void deGeometriaAceitaRecordsPublicosEPreservaRoundTrip() throws Exception {
		assertNotNull(PoligonoIsometrico.class.getConstructor(List.class));
		assertNotNull(ZonaIsometrica.class.getConstructor(String.class, PoligonoIsometrico.class,
				Ponto2D.class, List.class, List.class));
		assertNotNull(ZonaIsometrica.class.getConstructor(String.class, PoligonoIsometrico.class,
				Ponto2D.class, List.class, List.class, Ponto2D.class));
		assertNotNull(PortoIsometrico.class.getConstructor(String.class, String.class,
				PoligonoIsometrico.class, Ponto2D.class));
		// As classes são records públicos (construtores canônicos públicos).
		for (Class<?> tipo : List.of(PoligonoIsometrico.class, ZonaIsometrica.class, PortoIsometrico.class)) {
			assertTrue(java.lang.reflect.Modifier.isPublic(tipo.getModifiers()));
		}
		Constructor<?> construtor = PoligonoIsometrico.class.getConstructor(List.class);
		assertTrue(java.lang.reflect.Modifier.isPublic(construtor.getModifiers()));

		LayoutIsometrico original = LayoutIsometrico.carregar();
		List<ZonaIsometrica> zonas = copiarZonas(original);
		List<PortoIsometrico> portos = copiarPortos(original);
		LayoutIsometrico montado = montar(original, zonas, portos);
		assertLayoutIgual(original, montado);
		assertEquals(original.paraJson(), montado.paraJson());
		assertLayoutIgual(original, LayoutIsometrico.deJson(montado.paraJson(), MAPA));
	}

	@Test
	void deGeometriaRejeitaInvariantesInvalidas() {
		LayoutIsometrico base = LayoutIsometrico.carregar();
		List<ZonaIsometrica> zonas = copiarZonas(base);
		List<PortoIsometrico> portos = copiarPortos(base);

		LayoutIsometricoException versao = assertThrows(LayoutIsometricoException.class,
				() -> LayoutIsometrico.deGeometria(2, base.mundoLargura(), base.mundoAltura(),
						base.origem(), base.proporcao(), base.unidade(), zonas, portos, MAPA));
		assertTrue(versao.getMessage().contains("Versão"), versao.getMessage());

		for (double larguraInvalida : new double[] { 0.0, -10.0, Double.NaN }) {
			LayoutIsometricoException mundo = assertThrows(LayoutIsometricoException.class,
					() -> LayoutIsometrico.deGeometria(base.versao(), larguraInvalida,
							base.mundoAltura(), base.origem(), base.proporcao(), base.unidade(),
							zonas, portos, MAPA));
			assertTrue(mundo.getMessage().contains("Número positivo"), mundo.getMessage());
		}
		assertThrows(LayoutIsometricoException.class, () -> LayoutIsometrico.deGeometria(base.versao(),
				base.mundoLargura(), base.mundoAltura(), "RODAPE", base.proporcao(), base.unidade(),
				zonas, portos, MAPA));
		assertThrows(LayoutIsometricoException.class, () -> LayoutIsometrico.deGeometria(base.versao(),
				base.mundoLargura(), base.mundoAltura(), base.origem(), "3:1", base.unidade(),
				zonas, portos, MAPA));
		assertThrows(LayoutIsometricoException.class, () -> LayoutIsometrico.deGeometria(base.versao(),
				base.mundoLargura(), base.mundoAltura(), base.origem(), base.proporcao(), " ",
				zonas, portos, MAPA));
		assertThrows(LayoutIsometricoException.class, () -> LayoutIsometrico.deGeometria(base.versao(),
				base.mundoLargura(), base.mundoAltura(), base.origem(), base.proporcao(), base.unidade(),
				null, portos, MAPA));
		assertThrows(LayoutIsometricoException.class, () -> LayoutIsometrico.deGeometria(base.versao(),
				base.mundoLargura(), base.mundoAltura(), base.origem(), base.proporcao(), base.unidade(),
				zonas, null, MAPA));
		assertThrows(NullPointerException.class, () -> LayoutIsometrico.deGeometria(base.versao(),
				base.mundoLargura(), base.mundoAltura(), base.origem(), base.proporcao(), base.unidade(),
				zonas, portos, null));

		// Zona duplicada / desconhecida / ausente.
		List<ZonaIsometrica> duplicadas = copiarZonas(base);
		duplicadas.add(duplicadas.get(0));
		LayoutIsometricoException dupZona = assertThrows(LayoutIsometricoException.class,
				() -> montar(base, duplicadas, portos));
		assertTrue(dupZona.getMessage().contains("duplicada"), dupZona.getMessage());

		List<ZonaIsometrica> desconhecida = copiarZonas(base);
		ZonaIsometrica z0 = desconhecida.get(0);
		desconhecida.set(0, new ZonaIsometrica("Z99", z0.poligono(), z0.ancora(),
				z0.ancorasNavio(), z0.ancorasNpc()));
		LayoutIsometricoException erroDesconhecida = assertThrows(LayoutIsometricoException.class,
				() -> montar(base, desconhecida, portos));
		assertTrue(erroDesconhecida.getMessage().contains("desconhecida"), erroDesconhecida.getMessage());

		List<ZonaIsometrica> ausente = copiarZonas(base);
		ausente.remove(ausente.size() - 1);
		LayoutIsometricoException erroAusente = assertThrows(LayoutIsometricoException.class,
				() -> montar(base, ausente, portos));
		assertTrue(erroAusente.getMessage().contains("ausente"), erroAusente.getMessage());

		// Porto duplicado / desconhecido / ausente / em zona errada.
		List<PortoIsometrico> portosDup = copiarPortos(base);
		PortoIsometrico p0 = portosDup.get(0);
		PortoIsometrico p1 = portosDup.get(1);
		portosDup.set(1, new PortoIsometrico(p0.id(), p1.zonaId(), p1.poligono(), p1.ancora()));
		LayoutIsometricoException dupPorto = assertThrows(LayoutIsometricoException.class,
				() -> montar(base, zonas, portosDup));
		assertTrue(dupPorto.getMessage().contains("duplicado"), dupPorto.getMessage());

		List<PortoIsometrico> portosDesc = copiarPortos(base);
		PortoIsometrico pd = portosDesc.get(0);
		portosDesc.set(0, new PortoIsometrico("P99", pd.zonaId(), pd.poligono(), pd.ancora()));
		LayoutIsometricoException erroPortoDesc = assertThrows(LayoutIsometricoException.class,
				() -> montar(base, zonas, portosDesc));
		assertTrue(erroPortoDesc.getMessage().contains("desconhecido"), erroPortoDesc.getMessage());

		List<PortoIsometrico> portosAusente = copiarPortos(base);
		portosAusente.remove(portosAusente.size() - 1);
		LayoutIsometricoException erroPortoAusente = assertThrows(LayoutIsometricoException.class,
				() -> montar(base, zonas, portosAusente));
		assertTrue(erroPortoAusente.getMessage().contains("ausente"), erroPortoAusente.getMessage());

		List<PortoIsometrico> portoZonaErrada = copiarPortos(base);
		PortoIsometrico pe = portoZonaErrada.get(0);
		portoZonaErrada.set(0, new PortoIsometrico(pe.id(), "Z17", pe.poligono(), pe.ancora()));
		LayoutIsometricoException erroZonaPorto = assertThrows(LayoutIsometricoException.class,
				() -> montar(base, zonas, portoZonaErrada));
		assertTrue(erroZonaPorto.getMessage().contains("P01")
				&& erroZonaPorto.getMessage().contains("Z01")
				&& erroZonaPorto.getMessage().contains("Z17"), erroZonaPorto.getMessage());

		// Âncora e slot fora da zona; polígono fora do mundo e área nula.
		List<ZonaIsometrica> ancorasInvalidas = copiarZonas(base);
		ZonaIsometrica za = ancorasInvalidas.get(0);
		ancorasInvalidas.set(0, new ZonaIsometrica(za.id(), za.poligono(), new Ponto2D(2559, 1),
				za.ancorasNavio(), za.ancorasNpc()));
		LayoutIsometricoException erroAncora = assertThrows(LayoutIsometricoException.class,
				() -> montar(base, ancorasInvalidas, portos));
		assertTrue(erroAncora.getMessage().contains("fora do polígono"), erroAncora.getMessage());

		List<ZonaIsometrica> slotsInvalidos = copiarZonas(base);
		ZonaIsometrica zs = slotsInvalidos.get(0);
		List<Ponto2D> nausFora = new ArrayList<>(zs.ancorasNavio());
		nausFora.set(0, new Ponto2D(2559, 1));
		slotsInvalidos.set(0, new ZonaIsometrica(zs.id(), zs.poligono(), zs.ancora(), nausFora,
				zs.ancorasNpc()));
		LayoutIsometricoException erroSlot = assertThrows(LayoutIsometricoException.class,
				() -> montar(base, slotsInvalidos, portos));
		assertTrue(erroSlot.getMessage().contains("fora da zona"), erroSlot.getMessage());

		List<ZonaIsometrica> foraDoMundo = copiarZonas(base);
		ZonaIsometrica zf = foraDoMundo.get(0);
		PoligonoIsometrico polFora = new PoligonoIsometrico(List.of(new Ponto2D(3000, 0),
				new Ponto2D(3200, 0), new Ponto2D(3100, 100)));
		foraDoMundo.set(0, new ZonaIsometrica(zf.id(), polFora, zf.ancora(), zf.ancorasNavio(),
				zf.ancorasNpc()));
		LayoutIsometricoException erroFora = assertThrows(LayoutIsometricoException.class,
				() -> montar(base, foraDoMundo, portos));
		assertTrue(erroFora.getMessage().contains("fora do mundo"), erroFora.getMessage());

		List<ZonaIsometrica> areaNula = copiarZonas(base);
		ZonaIsometrica zn = areaNula.get(0);
		PoligonoIsometrico polNulo = new PoligonoIsometrico(List.of(new Ponto2D(0, 0),
				new Ponto2D(100, 0), new Ponto2D(200, 0)));
		areaNula.set(0, new ZonaIsometrica(zn.id(), polNulo, zn.ancora(), zn.ancorasNavio(),
				zn.ancorasNpc()));
		LayoutIsometricoException erroArea = assertThrows(LayoutIsometricoException.class,
				() -> montar(base, areaNula, portos));
		assertTrue(erroArea.getMessage().contains("área nula"), erroArea.getMessage());

		// Polígono do porto fora da própria zona emissora.
		List<PortoIsometrico> portoForaDaZona = copiarPortos(base);
		PortoIsometrico pz = portoForaDaZona.get(0);
		PoligonoIsometrico polPortoFora = new PoligonoIsometrico(List.of(new Ponto2D(1200, 700),
				new Ponto2D(1300, 700), new Ponto2D(1250, 780)));
		portoForaDaZona.set(0, new PortoIsometrico(pz.id(), pz.zonaId(), polPortoFora,
				new Ponto2D(1250, 730)));
		LayoutIsometricoException erroPortoFora = assertThrows(LayoutIsometricoException.class,
				() -> montar(base, zonas, portoForaDaZona));
		assertTrue(erroPortoFora.getMessage().contains("não está contido"), erroPortoFora.getMessage());

		// Slots: quantidade canônica 4/6 e pontos distintos.
		List<ZonaIsometrica> slotsMenos = copiarZonas(base);
		ZonaIsometrica zm = slotsMenos.get(0);
		slotsMenos.set(0, new ZonaIsometrica(zm.id(), zm.poligono(), zm.ancora(),
				zm.ancorasNavio().subList(0, 3), zm.ancorasNpc()));
		LayoutIsometricoException erroSlots = assertThrows(LayoutIsometricoException.class,
				() -> montar(base, slotsMenos, portos));
		assertTrue(erroSlots.getMessage().contains("exatamente 4"), erroSlots.getMessage());

		List<ZonaIsometrica> slotsDuplicados = copiarZonas(base);
		ZonaIsometrica zd = slotsDuplicados.get(0);
		List<Ponto2D> nausDup = new ArrayList<>(zd.ancorasNavio());
		nausDup.set(1, nausDup.get(0));
		slotsDuplicados.set(0, new ZonaIsometrica(zd.id(), zd.poligono(), zd.ancora(), nausDup,
				zd.ancorasNpc()));
		LayoutIsometricoException erroDupSlot = assertThrows(LayoutIsometricoException.class,
				() -> montar(base, slotsDuplicados, portos));
		assertTrue(erroDupSlot.getMessage().contains("duplicada"), erroDupSlot.getMessage());

		// Soma das áreas: reduz Z01 para uma caixa que ainda contém porto/âncora/
		// slots, mas não cobre a área da célula original.
		List<ZonaIsometrica> areaMenor = copiarZonas(base);
		ZonaIsometrica zr = areaMenor.get(0);
		PortoIsometrico pr = base.porto("P01").orElseThrow();
		double minX = Double.POSITIVE_INFINITY;
		double minY = Double.POSITIVE_INFINITY;
		double maxX = Double.NEGATIVE_INFINITY;
		double maxY = Double.NEGATIVE_INFINITY;
		List<Ponto2D> envolvidos = new ArrayList<>();
		envolvidos.addAll(pr.poligono().vertices());
		envolvidos.add(pr.ancora());
		envolvidos.add(zr.ancora());
		envolvidos.addAll(zr.ancorasNavio());
		envolvidos.addAll(zr.ancorasNpc());
		for (Ponto2D ponto : envolvidos) {
			minX = Math.min(minX, ponto.x());
			maxX = Math.max(maxX, ponto.x());
			minY = Math.min(minY, ponto.y());
			maxY = Math.max(maxY, ponto.y());
		}
		double margem = 2.0;
		PoligonoIsometrico caixa = new PoligonoIsometrico(List.of(
				new Ponto2D(minX - margem, minY - margem),
				new Ponto2D(maxX + margem, minY - margem),
				new Ponto2D(maxX + margem, maxY + margem),
				new Ponto2D(minX - margem, maxY + margem)));
		areaMenor.set(0, new ZonaIsometrica(zr.id(), caixa, zr.ancora(), zr.ancorasNavio(),
				zr.ancorasNpc()));
		LayoutIsometricoException erroSoma = assertThrows(LayoutIsometricoException.class,
				() -> montar(base, areaMenor, portos));
		assertTrue(erroSoma.getMessage().contains("Soma das áreas"), erroSoma.getMessage());
	}
}
