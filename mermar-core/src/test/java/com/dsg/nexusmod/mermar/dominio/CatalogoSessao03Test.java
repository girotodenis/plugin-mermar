package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/** Transcrição provisória da Sessão 03 (CM-02, CM-03, CM-08) e bloqueios mantidos. */
class CatalogoSessao03Test {

	private static Catalogo catalogoComNavios(String xml) {
		ClassLoader base = CatalogoSessao03Test.class.getClassLoader();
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

	private static Catalogo catalogoComFichas(String xml) {
		ClassLoader base = CatalogoSessao03Test.class.getClassLoader();
		ClassLoader custom = new ClassLoader(base) {
			@Override
			public InputStream getResourceAsStream(String name) {
				if ("mermar/catalogos/fichas.xml".equals(name)) {
					return new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
				}
				return super.getResourceAsStream(name);
			}
		};
		return CatalogoXml.carregar(custom);
	}

	@Test
	void carregaDezesseisCapitaesComAtributosEPortaONacaoDerivadosDoMapa() {
		Catalogo catalogo = CatalogoXml.carregar();
		MapaCatalogo mapa = catalogo.mapa();
		Map<String, ZonaMapa> portos = mapa.portosPorId();

		assertEquals(16, catalogo.capitaes().size());
		Capitao yuQuan = catalogo.capitaes().get(0);
		assertEquals("CAP-01", yuQuan.id());
		assertEquals("Yu Quan", yuQuan.nome());
		assertEquals("P14", yuQuan.portoOrigem());
		assertEquals("Bridgetown", portos.get("P14").porto());
		assertEquals("Z14", portos.get("P14").id());
		assertEquals(new Pericias(2, 4, 3, 1), yuQuan.pericias());
		assertEquals(Nacao.INGLATERRA, yuQuan.nacionalidade());
		assertEquals(portos.get(yuQuan.portoOrigem()).nacao(), yuQuan.nacionalidade());
		assertEquals("P14", mapa.portoIdPorNome("Bridgetown").orElseThrow());

		long habilidadesPendentes = 0;
		for (Capitao capitao : catalogo.capitaes()) {
			assertFalse(capitao.placeholder(), "capitães do catálogo consolidado sem selo placeholder");
			assertTrue(portos.containsKey(capitao.portoOrigem()),
					"porto-origem deve existir no mapa: " + capitao.id());
			assertEquals(portos.get(capitao.portoOrigem()).nacao(), capitao.nacionalidade(),
					"nacionalidade derivada do porto/zona do mapa: " + capitao.id());
			for (Pericia pericia : Pericia.values()) {
				int valor = capitao.valor(pericia);
				assertTrue(valor >= 1 && valor <= 5,
						"perícia fora de 1..5 em " + capitao.id() + "/" + pericia + ": " + valor);
			}
			assertNotNull(capitao.habilidade(), "habilidade estruturada: " + capitao.id());
			assertFalse(capitao.habilidade().bloqueada(), "habilidade consolidada não fica bloqueada: " + capitao.id());
			if (capitao.habilidade().parametro("confirmacao-pendente") != null) {
				habilidadesPendentes++;
			}
		}
		assertEquals(0, habilidadesPendentes, "as 7 decisões pendentes foram resolvidas no catálogo");
		assertEquals("RASTREAR", catalogo.capitaes().get(6).habilidade().parametro("pericia"));
		assertEquals("ESPANHOL", catalogo.capitaes().get(7).habilidade().parametro("navio"));
		for (Capitao capitao : catalogo.capitaes()) {
			assertTrue(capitao.habilidade().efeitoProvisorioAplicavel(),
					"habilidade estruturada suficiente para aplicar provisoriamente: " + capitao.id());
		}
	}

	@Test
	void carregaVinteEmbarcacoesEmCincoTiposComAtributosDeNaviosMd() {
		Catalogo catalogo = CatalogoXml.carregar();
		assertEquals(20, catalogo.navios().size());

		Map<TipoNavio, Integer> quantidadePorTipo = new EnumMap<>(TipoNavio.class);
		for (Navio navio : catalogo.navios()) {
			assertFalse(navio.placeholder());
			assertNull(navio.miniaturas(), "miniaturas não são inferidas das cartas");
			quantidadePorTipo.merge(navio.tipo(), 1, Integer::sum);
		}
		assertEquals(4, quantidadePorTipo.get(TipoNavio.ESCUNA));
		assertEquals(4, quantidadePorTipo.get(TipoNavio.CARAVELA));
		assertEquals(4, quantidadePorTipo.get(TipoNavio.FRAGATA));
		assertEquals(4, quantidadePorTipo.get(TipoNavio.GALEAO));
		assertEquals(4, quantidadePorTipo.get(TipoNavio.MAN_O_WAR));
		assertEquals(5, quantidadePorTipo.size(), "cinco tipos catalogados conforme navios.md");

		assertar(navioDoTipo(catalogo, TipoNavio.ESCUNA), 2, 2, 2, 1, 4);
		assertar(navioDoTipo(catalogo, TipoNavio.CARAVELA), 3, 4, 1, 1, 2);
		assertar(navioDoTipo(catalogo, TipoNavio.FRAGATA), 3, 3, 3, 3, 3);
		assertar(navioDoTipo(catalogo, TipoNavio.GALEAO), 4, 5, 4, 4, 2);
		assertar(navioDoTipo(catalogo, TipoNavio.MAN_O_WAR), 5, 3, 5, 5, 2);

		Navio criada = NaviosIniciais.criar("NAVIO-TESTE", TipoNavio.ESCUNA, catalogo);
		assertar(criada, 2, 2, 2, 1, 4);
	}

	private static Navio navioDoTipo(Catalogo catalogo, TipoNavio tipo) {
		return catalogo.navioPorTipo(tipo).orElseThrow();
	}

	private static void assertar(Navio navio, int rigidez, int carga, int tripulacao, int canhoes,
			int manobrabilidade) {
		assertEquals(rigidez, navio.rigidez());
		assertEquals(carga, navio.carga());
		assertEquals(tripulacao, navio.tripulacao());
		assertEquals(canhoes, navio.canhoes());
		assertEquals(manobrabilidade, navio.manobrabilidade());
	}

	@Test
	void naviosIniciaisConsomemAtributosDoCatalogoEmVezDeValoresFixos() {
		String xml = """
				<?xml version="1.0" encoding="UTF-8"?>
				<catalogo tipo="EMBARCACAO" quantidade-oficial="1" data-placeholder="true"
					fonte="fixture-teste-navio">
					<item id="NAV-FIXTURE-01" data-placeholder="true" fonte="fixture-teste-navio">
						<tipo>ESCUNA</tipo>
						<rigidez>1</rigidez>
						<carga>5</carga>
						<tripulacao>3</tripulacao>
						<canhoes>2</canhoes>
						<manobrabilidade>1</manobrabilidade>
						<miniaturas>3</miniaturas>
					</item>
				</catalogo>
				""";
		Catalogo catalogo = catalogoComNavios(xml);
		Navio navio = NaviosIniciais.criar("NAVIO-CATALOGO", TipoNavio.ESCUNA, catalogo);
		assertar(navio, 1, 5, 3, 2, 1);
		assertEquals(Integer.valueOf(3), navio.miniaturas());
	}

	@Test
	void cargaDeCargaMdMantemSessentaEQuatroCartasEBlockEfeitos() {
		Catalogo catalogo = CatalogoXml.carregar();
		List<Carta> cargas = catalogo.cartas(TipoCarta.CARGA);
		assertEquals(64, cargas.size());

		long explicitas = cargas.stream().filter(carta -> !carta.id().contains("PLACEHOLDER")).count();
		assertEquals(64, explicitas, "carga.md traz as 64 cartas do inventário");
		assertEquals(0, cargas.size() - explicitas);

		Carta comidaFuga = cargas.get(0);
		assertEquals("CARTA-CARGA-01", comidaFuga.id());
		assertEquals("COMIDA", catalogo.mercadoriaDaCarta(comidaFuga.id()).orElse(""));
		assertEquals(1, comidaFuga.detalhes().saqueOuro());
		assertEquals(1, comidaFuga.detalhes().iconeFuga());
		assertEquals(0, comidaFuga.detalhes().impacto(LocalImpacto.MASTROS));

		Carta comidaMastros = cargas.get(2);
		assertEquals(3, comidaMastros.detalhes().saqueOuro());
		assertEquals(1, comidaMastros.detalhes().impacto(LocalImpacto.MASTROS));
		assertEquals(0, comidaMastros.detalhes().iconeFuga());

		Carta comidaTripulacao = cargas.get(5);
		assertEquals(1, comidaTripulacao.detalhes().impacto(LocalImpacto.TRIPULACAO));

		Carta especiariaCasco = cargas.get(14);
		assertEquals("ESPECIARIAS", catalogo.mercadoriaDaCarta(especiariaCasco.id()).orElse(""));
		assertEquals(4, especiariaCasco.detalhes().saqueOuro());
		assertEquals(1, especiariaCasco.detalhes().impacto(LocalImpacto.CASCO));

		Carta tecidos = cargas.get(16);
		assertEquals("TECIDOS", catalogo.mercadoriaDaCarta(tecidos.id()).orElse(""));
		assertEquals(1, tecidos.detalhes().saqueOuro());
		assertEquals(1, tecidos.detalhes().impacto(LocalImpacto.MASTROS));

		Carta tecidosCasco = cargas.get(18);
		assertEquals("CARTA-CARGA-19", tecidosCasco.id());
		assertEquals("TECIDOS", catalogo.mercadoriaDaCarta(tecidosCasco.id()).orElse(""));
		assertEquals(3, tecidosCasco.detalhes().saqueOuro());
		assertEquals(1, tecidosCasco.detalhes().impacto(LocalImpacto.CASCO));

		Carta rum = cargas.get(24);
		assertEquals("CARTA-CARGA-25", rum.id());
		assertEquals("RUM", catalogo.mercadoriaDaCarta(rum.id()).orElse(""));
		assertEquals(1, rum.detalhes().saqueOuro());
		assertEquals(1, rum.detalhes().impacto(LocalImpacto.CASCO));

		Carta acucarCanhoes = cargas.get(56);
		assertEquals("CARTA-CARGA-57", acucarCanhoes.id());
		assertEquals("ACUCAR", catalogo.mercadoriaDaCarta(acucarCanhoes.id()).orElse(""));
		assertEquals(1, acucarCanhoes.detalhes().saqueOuro());
		assertEquals(1, acucarCanhoes.detalhes().impacto(LocalImpacto.CANHOES));

		for (Carta carta : cargas) {
			assertFalse(carta.placeholder(), "carta de carga consolidada sem selo placeholder");
			assertFalse(carta.efeitoResolvido());
			assertFalse(carta.detalhes().possuiEfeitoConfirmado(),
					"carga sem confirmação oficial segue sem efeito confirmado");
			assertTrue(carta.detalhes().possuiDadosCargaProvisorios(),
					"carga transcrita tem dados provisórios aplicáveis: " + carta.id());
			assertTrue(catalogo.mercadoriaDaCarta(carta.id()).isPresent(),
					"toda carga do inventário tem mercadoria classificada: " + carta.id());
		}

		List<Ficha> demandas = catalogo.fichas(TipoFicha.DEMANDA);
		assertEquals(24, demandas.size());
		Set<String> mercadoriasCarga = new HashSet<>();
		for (Carta carga : cargas) {
			catalogo.mercadoriaDaCarta(carga.id()).ifPresent(mercadoriasCarga::add);
		}
		Map<String, Integer> contagemDemandas = new java.util.LinkedHashMap<>();
		for (Ficha ficha : demandas) {
			assertFalse(ficha.placeholder(), "ficha de demanda consolidada sem selo placeholder: " + ficha.id());
			assertFalse(ficha.descricao().isBlank(), "demanda sem descrição provisória: " + ficha.id());
			String mercadoria = catalogo.mercadoriaDaFicha(ficha.id()).orElse("");
			assertFalse(mercadoria.isBlank(), "demanda sem mercadoria classificada: " + ficha.id());
			assertTrue(mercadoriasCarga.contains(mercadoria),
					"mercadoria da demanda deve existir no catálogo de cargas: " + ficha.id() + "=" + mercadoria);
			contagemDemandas.merge(mercadoria, 1, Integer::sum);
		}
		assertEquals(Map.of("COMIDA", 3, "ESPECIARIAS", 3, "TECIDOS", 3, "RUM", 3,
				"TABACO", 3, "CACAU", 3, "MADEIRA", 3, "ACUCAR", 3), contagemDemandas);
	}

	@Test
	void recusaFichaDeDemandaSemMercadoriaOuComMercadoriaDesconhecida() {
		String semMercadoria = """
				<?xml version="1.0" encoding="UTF-8"?>
				<catalogo data-placeholder="true" fonte="fixture-demanda-invalida">
					<familia tipo="DEMANDA" quantidade-oficial="1" data-placeholder="true">
						<item id="FICHA-DEMANDA-X" data-placeholder="true">
							<descricao>Demanda sem mercadoria</descricao>
						</item>
					</familia>
				</catalogo>
				""";
		IllegalStateException erroSemMercadoria = assertThrows(IllegalStateException.class,
				() -> catalogoComFichas(semMercadoria));
		assertTrue(erroSemMercadoria.getMessage().contains("sem mercadoria"));

		String desconhecida = """
				<?xml version="1.0" encoding="UTF-8"?>
				<catalogo data-placeholder="true" fonte="fixture-demanda-invalida">
					<familia tipo="DEMANDA" quantidade-oficial="1" data-placeholder="true">
						<item id="FICHA-DEMANDA-Y" data-placeholder="true">
							<descricao>Demanda com mercadoria desconhecida</descricao>
							<mercadoria>CAFE</mercadoria>
						</item>
					</familia>
				</catalogo>
				""";
		IllegalStateException erroDesconhecida = assertThrows(IllegalStateException.class,
				() -> catalogoComFichas(desconhecida));
		assertTrue(erroDesconhecida.getMessage().contains("Mercadoria desconhecida"));
	}

	@Test
	void armaEspecialClassificaPeloTipoOficialDoCatalogo() {
		Catalogo fixture = FixtureFase07.catalogoTeste();
		List<Carta> armas = fixture.cartas(TipoCarta.ARMA_ESPECIAL);
		assertEquals(ArmasEspeciais.Tipo.GANCHOS, ArmasEspeciais.classificar(armas.get(0)).orElseThrow());
		assertEquals(ArmasEspeciais.Tipo.TIROS_DE_CORRENTE,
				ArmasEspeciais.classificar(armas.get(1)).orElseThrow());
		assertEquals(ArmasEspeciais.Tipo.TIROS_DE_ESTILHACOS,
				ArmasEspeciais.classificar(armas.get(2)).orElseThrow());
	}
}
