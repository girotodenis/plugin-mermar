package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;


class CatalogoIndependenteTest {

	@Test
	void consumidorIndependenteConstroiCatalogoSemXmlNemClassLoader() {
		Capitao capitao = new Capitao("CAP-TESTE", "Capitão Teste", Nacao.INGLATERRA, "P01",
				new Pericias(4, 3, 2, 1), "Habilidade Teste", true, null);
		List<Capitao> capitaes = new ArrayList<>(List.of(capitao));
		Map<TipoCarta, Integer> quantidadesCartas = new EnumMap<>(TipoCarta.class);
		quantidadesCartas.put(TipoCarta.GLORIA, 1);
		Map<String, String> mercadorias = new HashMap<>();
		mercadorias.put("CARTA-CARGA-01", "RUM");

		Catalogo.Dados dados = new Catalogo.Dados(1, 0, capitaes, List.of(), List.of(), List.of(),
				quantidadesCartas, Map.of(), mercadorias, Map.of(), Map.of(),
				new MapaCatalogo(List.of(), true, ""));
		capitaes.clear();
		quantidadesCartas.clear();
		mercadorias.clear();

		Catalogo catalogo = Catalogo.de(dados);
		assertEquals(1, catalogo.quantidadeOficialCapitaes());
		assertEquals(1, catalogo.capitaes().size());
		assertEquals("CAP-TESTE", catalogo.capitaes().get(0).id());
		assertEquals(1, catalogo.totalItens());
		assertEquals(1, catalogo.totalPlaceholders());
		assertTrue(catalogo.contemPlaceholders());
		assertEquals(1, catalogo.quantidadesOficiaisCartas().get(TipoCarta.GLORIA));
		assertEquals("RUM", catalogo.mercadoriaDaCarta("CARTA-CARGA-01").orElseThrow());
		assertEquals(dados, catalogo.dados());

		assertThrows(IllegalArgumentException.class, () -> new Catalogo.Dados(-1, 0, List.of(), List.of(),
				List.of(), List.of(), Map.of(), Map.of(), Map.of(), Map.of(), Map.of(),
				new MapaCatalogo(List.of(), true, "")));
		assertThrows(NullPointerException.class, () -> new Catalogo.Dados(0, 0, null, List.of(),
				List.of(), List.of(), Map.of(), Map.of(), Map.of(), Map.of(), Map.of(),
				new MapaCatalogo(List.of(), true, "")));
		assertThrows(NullPointerException.class, () -> Catalogo.de(null));
		assertThrows(IllegalArgumentException.class, () -> new MapaCatalogo(List.of(), false, " "));
	}

	@Test
	void adaptadorXmlEntregaDadosReaisEAvisosAoConsumidorSemAcoplarModelo() {
		List<String> avisos = new ArrayList<>();
		Catalogo catalogo = CatalogoXml.carregar(Catalogo.class.getClassLoader(), avisos::add);
		assertFalse(catalogo.capitaes().isEmpty());
		assertTrue(avisos.stream().anyMatch(aviso -> aviso.contains("itens conferidos")),
				"avisos do carregador vão para o consumidor informado pela borda");

		ClassLoader semRecursos = new ClassLoader(Catalogo.class.getClassLoader()) {
			@Override
			public InputStream getResourceAsStream(String name) {
				return null;
			}
		};
		IllegalStateException ausente = assertThrows(IllegalStateException.class,
				() -> CatalogoXml.carregar(semRecursos));
		assertTrue(ausente.getMessage().contains("Recurso de catálogo não encontrado"));

		String mapaInvalido = "<?xml version=\"1.0\"?><catalogo data-placeholder=\"false\"><zona id=\"Z1\" nome=\"Z\"/>"
				+ "</catalogo>";
		ClassLoader comMapaInvalido = new ClassLoader(Catalogo.class.getClassLoader()) {
			@Override
			public InputStream getResourceAsStream(String name) {
				if ("mermar/catalogos/mapa.xml".equals(name)) {
					return new ByteArrayInputStream(mapaInvalido.getBytes(java.nio.charset.StandardCharsets.UTF_8));
				}
				return super.getResourceAsStream(name);
			}
		};
		IllegalStateException semFonte = assertThrows(IllegalStateException.class,
				() -> CatalogoXml.carregar(comMapaInvalido));
		assertTrue(semFonte.getMessage().contains("Mapa não placeholder exige atributo fonte"));
	}
}
