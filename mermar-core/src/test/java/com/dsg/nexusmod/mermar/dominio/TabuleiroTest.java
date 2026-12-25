package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.FixtureMapaOficial;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class TabuleiroTest {

	private static final class AleatoriedadeFixa implements Aleatoriedade {

		@Override
		public <T> void embaralhar(List<T> lista) {
			Collections.reverse(lista);
		}

		@Override
		public int proximoInt(int limite) {
			return 0;
		}
	}

	private static Preparacao preparacao() {
		return new Preparacao(CatalogoXml.carregar(), List.of("J1", "J2"), new AleatoriedadeFixa());
	}

	private static Preparacao preparacaoMapaPlaceholder() {
		return new Preparacao(FixtureMetadados.catalogoComMapaPlaceholder(), List.of("J1", "J2"),
				new AleatoriedadeFixa());
	}

	private static ObjetoJson porto(ObjetoJson mesa, String id) {
		for (var valor : mesa.getArray("portos").orElseThrow().values()) {
			if (valor instanceof ObjetoJson porto && id.equals(porto.getString("id").orElse(""))) {
				return porto;
			}
		}
		throw new AssertionError("porto ausente: " + id);
	}

	@Test
	void montaDezesseteZonasComTopologiaPlaceholderSimetricaE16Portos() {
		Preparacao preparacao = preparacaoMapaPlaceholder();
		Tabuleiro tabuleiro = new Tabuleiro(preparacao);

		assertTrue(tabuleiro.placeholder());
		assertTrue(tabuleiro.avisoMapa().contains("MAPA PLACEHOLDER"));
		assertEquals(preparacao.catalogo().mapa(), tabuleiro.mapaCatalogo());
		assertTrue(tabuleiro.mapaCatalogo().placeholder(),
				"catálogo placeholder mantém a topologia em anel em uso");
		assertEquals(Tabuleiro.QUANTIDADE_ZONAS, tabuleiro.zonas().size());
		assertEquals(Tabuleiro.QUANTIDADE_PORTOS, tabuleiro.portos().size());
		assertTrue(tabuleiro.zonas().stream().allMatch(ZonaMaritima::placeholder));
		assertFalse(tabuleiro.zona("Z17").possuiPorto());
		assertTrue(tabuleiro.zona("Z01").possuiPorto());
		assertNotNull(tabuleiro.portoDaZona("Z01"));
		assertEquals("Z01", tabuleiro.porto("P01").zonaId());

		for (ZonaMaritima zona : tabuleiro.zonas()) {
			assertFalse(zona.adjacentes().isEmpty(), "zona sem adjacentes: " + zona.id());
			assertFalse(zona.adjacentes().contains(zona.id()));
			for (String adjacente : zona.adjacentes()) {
				assertTrue(tabuleiro.zona(adjacente).adjacenteA(zona.id()),
						"adjacência assimétrica: " + zona.id() + " -> " + adjacente);
			}
		}
		Map<String, List<String>> topologia = Tabuleiro.criarTopologiaPlaceholder();
		assertEquals(17, topologia.size());
		assertEquals(Set.of("Z01", "Z03"), new HashSet<>(topologia.get("Z02")));

		for (Porto porto : tabuleiro.portos()) {
			assertTrue(porto.placeholder());
			assertEquals(Nacao.DESCONHECIDA, porto.nacao());
			assertNotNull(porto.demanda());
			assertNotNull(porto.modificacao());
			assertTrue(porto.possuiDemanda());
			assertTrue(porto.possuiModificacao());
		}
	}

	@Test
	void mapaDeProducaoMontaTopologiaOficialComNomesEVizinhosDaPlanilha() {
		Tabuleiro tabuleiro = new Tabuleiro(preparacao());

		assertFalse(tabuleiro.placeholder());
		assertEquals("", tabuleiro.avisoMapa());
		assertEquals("Nassau", tabuleiro.zona("Z01").nome());
		assertEquals("Port Royal", tabuleiro.zona("Z09").nome());
		assertEquals("Mar do Caribe", tabuleiro.zona("Z17").nome());
		assertTrue(tabuleiro.zona("Z01").adjacenteA("Z04"),
				"Nassau se conecta a Tortuga pela borda SUDESTE");
		assertTrue(tabuleiro.zona("Z04").adjacenteA("Z09"));
		assertTrue(tabuleiro.zona("Z09").adjacenteA("Z04"),
				"Port Royal recebe a recíproca NE de Tortuga");
		assertEquals("Z04", tabuleiro.destinoNaDirecaoMapa("Z01", DirecaoMapa.SUDESTE));
		assertEquals("Z02", tabuleiro.destinoNaDirecao("Z01", Direcao.OESTE),
				"direção cardinal usa a fronteira SUDOESTE quando não há borda OESTE exata");
		assertEquals(Nacao.INGLATERRA, tabuleiro.nacaoDaZona("Z01"));
		assertFalse(tabuleiro.zona("Z17").possuiPorto());

		ObjetoJson z01 = zona(tabuleiro.visaoPublicaJson(), "Z01");
		assertEquals(116, z01.getNumber("x").orElseThrow().intValue());
		assertEquals(192, z01.getNumber("y").orElseThrow().intValue());
		assertEquals(54, z01.getNumber("portoX").orElseThrow().intValue());
		assertEquals(123, z01.getNumber("portoY").orElseThrow().intValue());
		assertEquals(0.01, z01.getNumber("transparencia").orElseThrow().doubleValue(), 1e-9);
	}

	@Test
	void montaTopologiaOficialComPortosNacoesDirecoesEefeitosLocais() {
		Catalogo catalogo = FixtureMapaOficial.catalogo();
		Preparacao preparacao = new Preparacao(catalogo, List.of("J1", "J2"), new AleatoriedadeFixa());
		Tabuleiro tabuleiro = new Tabuleiro(preparacao);

		assertFalse(tabuleiro.placeholder());
		assertEquals("", tabuleiro.avisoMapa());
		assertFalse(tabuleiro.mapaCatalogo().placeholder());
		assertTrue(tabuleiro.mapaCatalogo().conferido());
		assertTrue(tabuleiro.mapaCatalogo().simetriaValida());
		assertEquals(Tabuleiro.QUANTIDADE_ZONAS, tabuleiro.zonas().size());
		assertEquals(Tabuleiro.QUANTIDADE_PORTOS, tabuleiro.portos().size());
		assertTrue(tabuleiro.zona("Z01").possuiPorto());
		assertFalse(tabuleiro.zona("Z17").possuiPorto());
		assertEquals("Zona Teste 01", tabuleiro.zona("Z01").nome());
		assertFalse(tabuleiro.zona("Z01").placeholder());
		assertEquals("Porto Teste 01", tabuleiro.porto("P01").nome());
		assertEquals(Nacao.ESPANHA, tabuleiro.porto("P01").nacao());
		assertFalse(tabuleiro.porto("P01").placeholder());
		assertEquals(Nacao.INGLATERRA, tabuleiro.nacaoDaZona("Z03"));
		assertEquals(Nacao.DESCONHECIDA, tabuleiro.nacaoDaZona("Z17"));

		assertEquals("Z02", tabuleiro.destinoNaDirecao("Z01", Direcao.LESTE));
		assertEquals("Z17", tabuleiro.destinoNaDirecao("Z01", Direcao.OESTE));
		assertEquals("Z02", tabuleiro.destinoNaDirecaoMapa("Z01", DirecaoMapa.LESTE));
		assertEquals("Z17", tabuleiro.destinoNaDirecaoMapa("Z01", DirecaoMapa.OESTE));
		Map<String, List<String>> topologia = Tabuleiro.criarTopologiaOficial(tabuleiro.mapaCatalogo());
		assertEquals(17, topologia.size());
		assertEquals(List.of("Z02", "Z17"), topologia.get("Z01"));

		tabuleiro.definirNacaoZona("Z03", Nacao.HOLANDA);
		assertEquals(Nacao.HOLANDA, tabuleiro.nacaoDaZona("Z03"));

		ObjetoJson mesa = tabuleiro.visaoPublicaJson();
		assertFalse(mesa.getBoolean("mapaPlaceholder").orElse(true));
		assertEquals("", mesa.getString("avisoMapa").orElse("x"));
		assertFalse(mesa.toString().contains("MAPA PLACEHOLDER"));
		ObjetoJson z01 = zona(mesa, "Z01");
		assertEquals("ESPANHA", z01.getString("nacionalidade").orElse(""));
		assertEquals("Efeito local de teste da zona 01.", z01.getString("efeitoLocal").orElse(""));
		assertTrue(z01.getBoolean("efeitoConfirmado").orElse(false));
		ObjetoJson z03 = zona(mesa, "Z03");
		assertFalse(z03.getBoolean("efeitoConfirmado").orElse(true));
	}

	private static ObjetoJson zona(ObjetoJson mesa, String id) {
		for (var valor : mesa.getArray("zonas").orElseThrow().values()) {
			if (valor instanceof ObjetoJson zona && id.equals(zona.getString("id").orElse(""))) {
				return zona;
			}
		}
		throw new AssertionError("zona ausente: " + id);
	}

	@Test
	void trilhasRemovemPlaceholderQuandoCatalogoConfirmado() {
		Preparacao preparacao = new Preparacao(FixtureMapaOficial.catalogoConfirmado(), List.of("J1", "J2"),
				new AleatoriedadeFixa());
		Tabuleiro tabuleiro = new Tabuleiro(preparacao);
		ObjetoJson mesa = tabuleiro.visaoPublicaJson();

		ObjetoJson trilha = mesa.getObject("trilhaRecompensas").orElseThrow();
		assertFalse(trilha.getBoolean("placeholder").orElse(true));
		assertFalse(trilha.contains("aviso"));
		assertEquals(20, trilha.getArray("fichas").map(ListaJson::size).orElse(0));
		ObjetoJson primeira = (ObjetoJson) trilha.getArray("fichas").orElseThrow().get(0);
		assertEquals("FICHA-RECOMPENSA-S02-01", primeira.getString("id").orElse(""));
		assertEquals("INGLATERRA", primeira.getString("nacionalidade").orElse(""));
		assertEquals("TRILHA-1", primeira.getString("posicao").orElse(""));
		assertEquals(5, primeira.getNumber("valor").orElseThrow().intValue());

		for (var valor : mesa.getArray("trilhaMercadores").orElseThrow().values()) {
			ObjetoJson mercador = (ObjetoJson) valor;
			assertFalse(mercador.getBoolean("placeholder").orElse(true));
		}

		Preparacao catalogoComFichasIncompletas = new Preparacao(FixtureFase09.catalogoTeste(), List.of("J1", "J2"),
				new AleatoriedadeFixa());
		Tabuleiro placeholder = new Tabuleiro(catalogoComFichasIncompletas);
		ObjetoJson trilhaPlaceholder = placeholder.visaoPublicaJson().getObject("trilhaRecompensas")
				.orElseThrow();
		assertTrue(trilhaPlaceholder.getBoolean("placeholder").orElse(false));
		assertTrue(trilhaPlaceholder.getString("aviso").orElse("").contains("seção 19"));
		assertTrue(trilhaPlaceholder.getString("motivoPlaceholder").orElse("")
				.contains("FICHA-RECOMPENSA-01"), "motivo de pendência exposto por ficha");
		assertTrue(trilhaPlaceholder.getString("motivoPlaceholder").orElse("").contains("nacionalidade"));
		assertFalse(trilhaPlaceholder.getArray("fichas").isPresent());
	}

	@Test
	void trilhaDeRecompensasUsaDadosMinimosProvisoriosDoCatalogo() {
		Tabuleiro tabuleiro = new Tabuleiro(preparacao());
		ObjetoJson trilha = tabuleiro.visaoPublicaJson().getObject("trilhaRecompensas").orElseThrow();

		assertFalse(trilha.getBoolean("placeholder").orElse(true),
				"20 fichas provisórias com nacionalidade, posição e valor liberam a trilha");
		assertFalse(trilha.contains("aviso"));
		assertFalse(trilha.contains("motivoPlaceholder"));
		assertEquals(20, trilha.getArray("fichas").map(ListaJson::size).orElse(0));
		Map<String, Integer> porNacao = new java.util.LinkedHashMap<>();
		for (var valor : trilha.getArray("fichas").orElseThrow().values()) {
			ObjetoJson ficha = (ObjetoJson) valor;
			assertFalse(ficha.getBoolean("placeholder").orElse(true), "cartão consolidado: "
					+ ficha.getString("id").orElse(""));
			assertTrue(ficha.getString("nacionalidade").isPresent());
			assertTrue(ficha.getString("posicao").orElse("").matches("TRILHA-[1-5]"));
			assertEquals(5, ficha.getNumber("valor").orElseThrow().intValue());
			porNacao.merge(ficha.getString("nacionalidade").orElse(""), 1, Integer::sum);
		}
		assertEquals(Map.of("ESPANHA", 5, "INGLATERRA", 5, "FRANCA", 5, "HOLANDA", 5), porNacao);
	}

	@Test
	void visaoPublicaExibeDemandasSemprePublicasEModificacoesOcultasAteRevelacao() {
		Preparacao preparacao = preparacao();
		Tabuleiro tabuleiro = new Tabuleiro(preparacao);
		Ficha demandaP01 = preparacao.demandaPorPorto().get("P01");
		Ficha demandaP02 = preparacao.demandaPorPorto().get("P02");
		Carta modificacaoP01 = preparacao.modificacaoPorPorto().get("P01");
		Carta modificacaoP02 = preparacao.modificacaoPorPorto().get("P02");

		ObjetoJson mesa = tabuleiro.visaoPublicaJson();
		assertFalse(mesa.getBoolean("mapaPlaceholder").orElse(true));
		assertEquals("", mesa.getString("avisoMapa").orElse("x"));
		assertEquals(17, mesa.getArray("zonas").map(ListaJson::size).orElse(0));
		assertEquals(16, mesa.getArray("portos").map(ListaJson::size).orElse(0));
		assertEquals(17, mesa.getArray("trilhaMercadores").map(ListaJson::size).orElse(0));
		assertEquals(2, mesa.getArray("missoesReveladas").map(ListaJson::size).orElse(0));
		assertFalse(mesa.getObject("trilhaRecompensas")
				.flatMap(trilha -> trilha.getBoolean("placeholder")).orElse(true));
		assertEquals(20, mesa.getObject("trilhaRecompensas")
				.flatMap(trilha -> trilha.getArray("fichas")).map(ListaJson::size).orElse(0));
		assertEquals(10, mesa.getObject("trilhaGloria").flatMap(trilha -> trilha.getNumber("meta"))
				.map(valor -> valor.intValue()).orElse(0));
		assertEquals(20, mesa.getObject("reservas").flatMap(reservas -> reservas.getNumber("recompensas"))
				.map(valor -> valor.intValue()).orElse(0));

		ObjetoJson p01 = porto(mesa, "P01");
		ObjetoJson p02 = porto(mesa, "P02");
		assertFalse(p01.getObject("demanda").flatMap(d -> d.getBoolean("viradaParaBaixo")).orElse(true));
		assertTrue(p01.getObject("demanda").flatMap(d -> d.getBoolean("revelada")).orElse(false));
		assertEquals(demandaP01.id(), p01.getObject("demanda").flatMap(d -> d.getString("id")).orElse(""));
		assertEquals(preparacao.catalogo().mercadoriaDaFicha(demandaP01.id()).orElse(""),
				p01.getObject("demanda").flatMap(d -> d.getString("mercadoria")).orElse(""));
		assertEquals(demandaP02.id(), p02.getObject("demanda").flatMap(d -> d.getString("id")).orElse(""));
		assertFalse(p01.getObject("modificacao").flatMap(m -> m.getString("id")).isPresent());
		assertFalse(mesa.toString().contains(modificacaoP01.id()));
		assertFalse(mesa.toString().contains(modificacaoP02.id()));

		assertEquals(demandaP01, tabuleiro.revelarDemanda("P01"));
		assertFalse(porto(tabuleiro.visaoPublicaJson(), "P01").getObject("modificacao")
				.flatMap(m -> m.getString("id")).isPresent());

		assertEquals(modificacaoP01, tabuleiro.revelarModificacao("P01"));
		ObjetoJson mesaComModificacao = tabuleiro.visaoPublicaJson();
		assertEquals(modificacaoP01.id(), porto(mesaComModificacao, "P01").getObject("modificacao")
				.flatMap(m -> m.getString("id")).orElse(""));
		assertFalse(modificacaoP01.detalhes().nome().isBlank());
		assertEquals(modificacaoP01.detalhes().nome(), porto(mesaComModificacao, "P01")
				.getObject("modificacao").flatMap(m -> m.getString("nome")).orElse(""));
		assertFalse(mesaComModificacao.toString().contains(modificacaoP02.id()));

		assertThrows(RegraJogoException.class, () -> tabuleiro.revelarDemanda("P99"));
	}
}
