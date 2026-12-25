package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class NaviosIniciaisTest {

	private static final Map<TipoNavio, int[]> ESPERADO = new EnumMap<>(Map.of(
			TipoNavio.ESCUNA, new int[] { 2, 2, 2, 1, 4 },
			TipoNavio.CARAVELA, new int[] { 3, 4, 1, 1, 2 },
			TipoNavio.FRAGATA, new int[] { 3, 3, 3, 3, 3 },
			TipoNavio.GALEAO, new int[] { 4, 5, 4, 4, 2 },
			TipoNavio.MAN_O_WAR, new int[] { 5, 3, 5, 5, 2 }));

	private static Catalogo catalogoComNavios(String xml) {
		ClassLoader base = NaviosIniciaisTest.class.getClassLoader();
		ClassLoader custom = new ClassLoader(base) {
			@Override
			public InputStream getResourceAsStream(String name) {
				if ("mermar/catalogos/navios.xml".equals(name)) {
					return new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
				}
				return super.getResourceAsStream(name);
			}
		};
		return CatalogoXml.carregar(custom);
	}

	@Test
	void criaOsCincoTiposComAtributosDoCatalogoEFallbackEquivalentes() {
		Catalogo catalogo = CatalogoXml.carregar();
		for (Map.Entry<TipoNavio, int[]> entrada : ESPERADO.entrySet()) {
			TipoNavio tipo = entrada.getKey();
			int[] valores = entrada.getValue();
			Navio doCatalogo = NaviosIniciais.criarDoTipo("NAVIO-" + tipo.name(), tipo, catalogo);
			Navio fallback = NaviosIniciais.criarDoTipo("NAVIO-" + tipo.name(), tipo);
			assertar(doCatalogo, tipo, valores);
			assertar(fallback, tipo, valores);
			assertFalse(doCatalogo.placeholder(), "catálogo consolidado: " + tipo);
			assertNull(doCatalogo.miniaturas(), "miniaturas não são inferidas: " + tipo);
			assertTrue(doCatalogo.atributosProvisoriosAplicaveis(), "atributos aplicáveis: " + tipo);
			Navio catalogado = catalogo.navioPorTipo(tipo).orElseThrow();
			assertar(catalogado, tipo, valores);
			assertFalse(catalogado.placeholder());
			assertNull(catalogado.miniaturas());
			assertEquals(catalogado.placeholder(), fallback.placeholder(),
					"fallback referencia navios.md e acompanha o catálogo: " + tipo);
		}
	}

	@Test
	void locaisDeImpactoDerivamDosAtributosProvisorios() {
		Catalogo catalogo = CatalogoXml.carregar();
		for (TipoNavio tipo : ESPERADO.keySet()) {
			Navio navio = NaviosIniciais.criarDoTipo("NAVIO-" + tipo.name(), tipo, catalogo);
			Map<LocalImpacto, Integer> locais = NaviosIniciais.locaisImpacto(navio);
			assertEquals(navio.rigidez(), locais.get(LocalImpacto.CASCO));
			assertEquals(navio.rigidez(), locais.get(LocalImpacto.MASTROS));
			assertEquals(navio.carga(), locais.get(LocalImpacto.CARGA));
			assertEquals(navio.tripulacao(), locais.get(LocalImpacto.TRIPULACAO));
			assertEquals(navio.canhoes(), locais.get(LocalImpacto.CANHOES));
		}
	}

	@Test
	void escolhaInicialAceitaApenasEscunaECaravela() {
		Catalogo catalogo = CatalogoXml.carregar();
		assertEquals(TipoNavio.ESCUNA,
				NaviosIniciais.criar("NAVIO-E", TipoNavio.ESCUNA, catalogo).tipo());
		assertEquals(TipoNavio.CARAVELA,
				NaviosIniciais.criar("NAVIO-C", TipoNavio.CARAVELA, catalogo).tipo());
		for (TipoNavio tipo : new TipoNavio[] { TipoNavio.FRAGATA, TipoNavio.GALEAO, TipoNavio.MAN_O_WAR }) {
			assertThrows(IllegalArgumentException.class,
					() -> NaviosIniciais.criar("NAVIO-X", tipo, catalogo));
		}
	}

	@Test
	void atributosIncompletosNaoSaoAplicaveisENaoEntramNoCatalogo() {
		Navio desconhecido = new Navio("NAV-DESCONHECIDO", TipoNavio.DESCONHECIDO, 0, 0, 0, 0, 0, true);
		Navio incompleto = new Navio("NAV-INCOMPLETO", TipoNavio.ESCUNA, 2, 0, 2, 1, 4, true);
		assertFalse(desconhecido.atributosProvisoriosAplicaveis());
		assertFalse(incompleto.atributosProvisoriosAplicaveis());

		String xml = """
				<?xml version="1.0" encoding="UTF-8"?>
				<catalogo tipo="EMBARCACAO" quantidade-oficial="1" data-placeholder="true"
					fonte="fixture-teste-navio">
					<item id="NAV-INCOMPLETO" data-placeholder="true" fonte="fixture-teste-navio">
						<tipo>ESCUNA</tipo>
						<rigidez>2</rigidez>
						<carga>0</carga>
						<tripulacao>2</tripulacao>
						<canhoes>1</canhoes>
						<manobrabilidade>4</manobrabilidade>
					</item>
				</catalogo>
				""";
		IllegalStateException erro = assertThrows(IllegalStateException.class,
				() -> catalogoComNavios(xml));
		assertTrue(erro.getMessage().contains("NAV-INCOMPLETO"));

		Catalogo semFragata = catalogoComNavios("""
				<?xml version="1.0" encoding="UTF-8"?>
				<catalogo tipo="EMBARCACAO" quantidade-oficial="1" data-placeholder="true"
					fonte="fixture-teste-navio">
					<item id="NAV-ESCUNA-01" data-placeholder="true" fonte="fixture-teste-navio">
						<tipo>ESCUNA</tipo>
						<rigidez>2</rigidez>
						<carga>2</carga>
						<tripulacao>2</tripulacao>
						<canhoes>1</canhoes>
						<manobrabilidade>4</manobrabilidade>
					</item>
				</catalogo>
				""");
		assertThrows(IllegalArgumentException.class,
				() -> NaviosIniciais.criarDoTipo("NAVIO-F", TipoNavio.FRAGATA, semFragata));
	}

	private static void assertar(Navio navio, TipoNavio tipo, int[] valores) {
		assertEquals(tipo, navio.tipo());
		assertEquals(valores[0], navio.rigidez());
		assertEquals(valores[1], navio.carga());
		assertEquals(valores[2], navio.tripulacao());
		assertEquals(valores[3], navio.canhoes());
		assertEquals(valores[4], navio.manobrabilidade());
	}
}
