package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.FixtureMapaOficial;

class PreparacaoTest {

	private static final class AleatoriedadeFixa implements Aleatoriedade {

		private final int indicePrimeiroJogador;
		private final boolean inverter;
		private int ultimoLimite = -1;
		private int chamadas;

		private AleatoriedadeFixa(int indicePrimeiroJogador, boolean inverter) {
			this.indicePrimeiroJogador = indicePrimeiroJogador;
			this.inverter = inverter;
		}

		@Override
		public <T> void embaralhar(List<T> lista) {
			if (inverter) {
				Collections.reverse(lista);
			}
		}

		@Override
		public int proximoInt(int limite) {
			chamadas++;
			ultimoLimite = limite;
			if (limite <= 0) {
				throw new IllegalArgumentException("limite inválido: " + limite);
			}
			return indicePrimeiroJogador;
		}

		private int chamadas() {
			return chamadas;
		}

		private int ultimoLimite() {
			return ultimoLimite;
		}
	}

	private static Preparacao preparacao(List<String> jogadores, AleatoriedadeFixa aleatoriedade) {
		return new Preparacao(Catalogo.carregar(), jogadores, aleatoriedade);
	}

	private static void coletarIds(Iterable<String> ids, Set<String> todos) {
		for (String id : ids) {
			assertTrue(todos.add(id), "item duplicado na distribuição: " + id);
		}
	}

	@Test
	void distribuiMesaECapitaesComAleatoriedadeInjetadaSemDuplicacoes() {
		Catalogo catalogo = Catalogo.carregar();
		AleatoriedadeFixa aleatoriedade = new AleatoriedadeFixa(1, true);
		Preparacao preparacao = new Preparacao(catalogo, List.of("J1", "J2"), aleatoriedade);

		assertEquals(Preparacao.QUANTIDADE_ZONAS, preparacao.zonas().size());
		assertEquals(Preparacao.QUANTIDADE_PORTOS, preparacao.portos().size());
		assertTrue(preparacao.portos().stream().noneMatch(preparacao.zonas()::contains));
		assertTrue(preparacao.zonas().contains("Z17"));
		assertFalse(preparacao.portos().contains("Z17"));

		Map<String, Ficha> demandas = preparacao.demandaPorPorto();
		assertEquals(preparacao.portos(), List.copyOf(demandas.keySet()));
		List<Ficha> demandasOriginais = catalogo.fichas(TipoFicha.DEMANDA);
		assertEquals(demandasOriginais.get(demandasOriginais.size() - 1).id(), demandas.get("P01").id());
		Set<String> idsDemandas = new HashSet<>();
		coletarIds(demandas.values().stream().map(Ficha::id).toList(), idsDemandas);
		coletarIds(preparacao.demandasReserva().stream().map(Ficha::id).toList(), idsDemandas);
		assertEquals(demandasOriginais.size(), idsDemandas.size());
		assertEquals(demandasOriginais.size() - preparacao.portos().size(), preparacao.demandasReserva().size());

		Map<String, Carta> modificacoes = preparacao.modificacaoPorPorto();
		assertEquals(preparacao.portos(), List.copyOf(modificacoes.keySet()));
		List<Carta> modificacoesOriginais = catalogo.cartas(TipoCarta.MODIFICACAO);
		assertEquals(modificacoesOriginais.get(modificacoesOriginais.size() - 1).id(),
				modificacoes.get("P01").id());
		Set<String> idsModificacoes = new HashSet<>();
		coletarIds(modificacoes.values().stream().map(Carta::id).toList(), idsModificacoes);
		coletarIds(preparacao.modificacoesReserva().stream().map(Carta::id).toList(), idsModificacoes);
		assertEquals(modificacoesOriginais.size(), idsModificacoes.size());

		Map<String, Ficha> mercadores = preparacao.mercadorPorZona();
		assertEquals(preparacao.zonas(), List.copyOf(mercadores.keySet()));
		assertTrue(mercadores.containsKey("Z17"));
		Set<String> idsMercadores = new HashSet<>();
		coletarIds(mercadores.values().stream().map(Ficha::id).toList(), idsMercadores);
		assertEquals(Preparacao.QUANTIDADE_ZONAS, idsMercadores.size());
		for (Ficha mercador : mercadores.values()) {
			assertFalse(mercador.placeholder(), "ficha de mercador consolidada: " + mercador.id());
			assertTrue(FichaMercador.revelaNacionalidadePelaZona(mercador),
					"ficha de mercador com revelação provisória pela zona: " + mercador.id());
		}

		List<Carta> missoes = preparacao.missoesReveladas();
		assertEquals(Preparacao.MISSOES_REVELADAS, missoes.size());
		assertNotEquals(missoes.get(0).id(), missoes.get(1).id());
		assertEquals(catalogo.cartas(TipoCarta.MISSAO).size() - 2, preparacao.cartasRestantes(TipoCarta.MISSAO));

		for (String jogador : List.of("J1", "J2")) {
			assertEquals(Preparacao.GLORIA_PUBLICA_INICIAL, preparacao.gloriaPublica(jogador));
		}
		List<Capitao> capitaesOriginais = catalogo.capitaes();
		assertEquals(capitaesOriginais.get(capitaesOriginais.size() - 1).id(), preparacao.capitao("J1").id());
		assertEquals(capitaesOriginais.get(capitaesOriginais.size() - 2).id(), preparacao.capitao("J2").id());
		assertNotEquals(preparacao.capitao("J1").id(), preparacao.capitao("J2").id());
		assertFalse(preparacao.revelada());
		assertEquals(0, aleatoriedade.chamadas());
	}

	@Test
	void distribuiVinteEQuatroDemandasEntreDezesseisPortosEOitoDaReservaParaQualquerJogadores() {
		Catalogo catalogo = Catalogo.carregar();
		for (int quantidadeJogadores = 2; quantidadeJogadores <= 5; quantidadeJogadores++) {
			List<String> jogadores = new java.util.ArrayList<>();
			for (int i = 1; i <= quantidadeJogadores; i++) {
				jogadores.add("J" + i);
			}
			Preparacao preparacao = new Preparacao(catalogo, jogadores, new AleatoriedadeFixa(0, false));

			assertEquals(16, preparacao.portos().size());
			assertEquals(16, preparacao.demandaPorPorto().size());
			assertEquals(8, preparacao.demandasReserva().size());
			assertEquals(List.copyOf(preparacao.portos()), List.copyOf(preparacao.demandaPorPorto().keySet()));

			Set<String> ids = new HashSet<>();
			coletarIds(preparacao.demandaPorPorto().values().stream().map(Ficha::id).toList(), ids);
			coletarIds(preparacao.demandasReserva().stream().map(Ficha::id).toList(), ids);
			assertEquals(24, ids.size());

			List<Ficha> todas = new java.util.ArrayList<>(preparacao.demandaPorPorto().values());
			todas.addAll(preparacao.demandasReserva());
			for (Ficha ficha : todas) {
				assertFalse(ficha.placeholder(), "demanda consolidada: " + ficha.id());
				assertTrue(catalogo.mercadoriaDaFicha(ficha.id()).isPresent(),
						"demanda com mercadoria estruturada: " + ficha.id());
			}
		}
	}

	@Test
	void escolhaSecretaRevelaSimultaneamenteEAplicaRecursosIniciais() {
		AleatoriedadeFixa aleatoriedade = new AleatoriedadeFixa(1, false);
		Preparacao preparacao = preparacao(List.of("J1", "J2"), aleatoriedade);
		String capitaoJ1 = preparacao.capitao("J1").id();
		String capitaoJ2 = preparacao.capitao("J2").id();

		VisaoPreparacao visaoInicialJ1 = preparacao.visaoPara("J1");
		VisaoPreparacao visaoInicialJ2 = preparacao.visaoPara("J2");
		assertFalse(visaoInicialJ1.publica().getBoolean("revelada").orElse(true));
		assertFalse(visaoInicialJ1.publica().contains("capitaes"));
		assertFalse(visaoInicialJ1.publica().contains("navios"));
		assertFalse(visaoInicialJ1.publica().toString().contains(capitaoJ1));
		assertFalse(visaoInicialJ1.publica().toString().contains(capitaoJ2));
		assertTrue(visaoInicialJ1.privada().toString().contains(capitaoJ1));
		assertFalse(visaoInicialJ1.privada().toString().contains(capitaoJ2));
		assertFalse(visaoInicialJ2.privada().toString().contains(capitaoJ1));
		assertEquals(Preparacao.ID_DECISAO_ESCOLHA_NAVIO,
				visaoInicialJ1.privada().getObject("decisaoPendente").flatMap(d -> d.getString("id")).orElse(""));
		assertTrue(visaoInicialJ2.privada().getObject("decisaoPendente").isPresent());

		Preparacao.ResultadoEscolha escolhaJ1 = preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		assertTrue(escolhaJ1.aplicado());
		assertFalse(escolhaJ1.revelou());
		assertFalse(preparacao.revelada());

		Preparacao.ResultadoEscolha duplicada = preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		assertFalse(duplicada.aplicado());
		assertTrue(duplicada.duplicado());
		RegraJogoException alteracao = assertThrows(RegraJogoException.class,
				() -> preparacao.escolherNavio("J1", TipoNavio.CARAVELA));
		assertEquals(RegraJogoException.DECISAO_INVALIDA, alteracao.codigo());

		VisaoPreparacao visaoAposJ1 = preparacao.visaoPara("J2");
		assertFalse(visaoAposJ1.publica().getBoolean("revelada").orElse(true));
		assertFalse(visaoAposJ1.publica().contains("capitaes"));
		assertFalse(visaoAposJ1.publica().contains("navios"));
		assertFalse(visaoAposJ1.privada().toString().contains(capitaoJ1));
		assertTrue(visaoAposJ1.privada().getObject("decisaoPendente").isPresent());
		assertTrue(visaoAposJ1.publica().getArray("aguardandoEscolha")
				.map(array -> array.size() == 1).orElse(false));

		Preparacao.ResultadoEscolha escolhaJ2 = preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		assertTrue(escolhaJ2.aplicado());
		assertTrue(escolhaJ2.revelou());
		assertTrue(preparacao.revelada());
		assertEquals(1, aleatoriedade.chamadas());
		assertEquals(2, aleatoriedade.ultimoLimite());
		assertEquals("J2", preparacao.primeiroJogador());
		List<Preparacao.Sorteio> sorteios = preparacao.sorteios();
		assertEquals(1, sorteios.size());
		assertEquals("PRIMEIRO_JOGADOR", sorteios.get(0).finalidade());
		assertEquals("J2", sorteios.get(0).resultado());
		assertEquals(List.of("J1", "J2"), sorteios.get(0).candidatos());
		assertEquals(Preparacao.METODO_SORTEIO_PRIMEIRO_JOGADOR, sorteios.get(0).metodo());

		Navio navioJ1 = preparacao.navio("J1");
		Navio navioJ2 = preparacao.navio("J2");
		assertEquals(TipoNavio.ESCUNA, navioJ1.tipo());
		assertEquals(TipoNavio.CARAVELA, navioJ2.tipo());
		assertEquals(Preparacao.OURO_INICIAL, preparacao.ouro("J1"));
		assertEquals(Preparacao.OURO_INICIAL, preparacao.ouro("J2"));
		assertEquals(1, preparacao.cartasGloria("J1").size());
		assertEquals(1, preparacao.cartasGloria("J2").size());
		assertNotEquals(preparacao.cartasGloria("J1").get(0).id(), preparacao.cartasGloria("J2").get(0).id());

		assertEquals(preparacao.capitao("J1").portoOrigem(), preparacao.posicao("J1").porto());
		assertEquals(preparacao.capitao("J2").portoOrigem(), preparacao.posicao("J2").porto());
		assertTrue(preparacao.portos().contains(preparacao.posicao("J1").porto()),
				"posição inicial placeholder aponta para um porto do mapa placeholder");
		assertTrue(preparacao.portos().contains(preparacao.posicao("J2").porto()));
		assertEquals(navioJ1.tripulacao(), navioJ1.valorInicial(LocalImpacto.TRIPULACAO));
		assertEquals(2, navioJ1.valorInicial(LocalImpacto.CASCO));
		assertEquals(2, navioJ1.valorInicial(LocalImpacto.MASTROS));
		assertEquals(2, navioJ1.valorInicial(LocalImpacto.CARGA));
		assertEquals(1, navioJ1.valorInicial(LocalImpacto.CANHOES));
		assertEquals(3, navioJ2.valorInicial(LocalImpacto.CASCO));
		assertEquals(3, navioJ2.valorInicial(LocalImpacto.MASTROS));
		assertEquals(4, navioJ2.valorInicial(LocalImpacto.CARGA));
		assertEquals(1, navioJ2.valorInicial(LocalImpacto.TRIPULACAO));
		assertEquals(1, navioJ2.valorInicial(LocalImpacto.CANHOES));

		VisaoPreparacao visaoReveladaJ1 = preparacao.visaoPara("J1");
		JsonObject publica = visaoReveladaJ1.publica();
		assertTrue(publica.getBoolean("revelada").orElse(false));
		assertTrue(publica.getObject("capitaes").isPresent());
		assertTrue(publica.getObject("navios").isPresent());
		assertEquals(capitaoJ1,
				publica.getObject("capitaes").flatMap(c -> c.getObject("J1")).flatMap(c -> c.getString("id"))
						.orElse(""));
		assertEquals(capitaoJ2,
				publica.getObject("capitaes").flatMap(c -> c.getObject("J2")).flatMap(c -> c.getString("id"))
						.orElse(""));
		assertEquals("J2", publica.getString("primeiroJogador").orElse(""));
		assertEquals("J2", publica.getObject("sorteioPrimeiroJogador")
				.flatMap(s -> s.getString("resultado")).orElse(""));
		assertFalse(publica.toString().contains(preparacao.cartasGloria("J1").get(0).id()));

		JsonObject privadaJ1 = visaoReveladaJ1.privada();
		assertEquals(Preparacao.OURO_INICIAL,
				privadaJ1.getNumber("ouro").map(valor -> valor.intValue()).orElse(0));
		assertEquals(1, privadaJ1.getArray("cartasGloria").map(array -> array.size()).orElse(0));
		assertTrue(privadaJ1.toString().contains(preparacao.cartasGloria("J1").get(0).id()));
		assertFalse(privadaJ1.toString().contains(preparacao.cartasGloria("J2").get(0).id()));
		assertEquals(2, privadaJ1.getObject("locaisImpacto")
				.flatMap(locais -> locais.getNumber("casco")).map(valor -> valor.intValue()).orElse(0));
	}

	@Test
	void rejeitaEscolhaInvalidaEConteudoInsuficiente() {
		AleatoriedadeFixa aleatoriedade = new AleatoriedadeFixa(0, false);
		Preparacao preparacao = preparacao(List.of("J1", "J2"), aleatoriedade);

		RegraJogoException fragata = assertThrows(RegraJogoException.class,
				() -> preparacao.escolherNavio("J1", TipoNavio.FRAGATA));
		assertEquals(RegraJogoException.DECISAO_INVALIDA, fragata.codigo());
		RegraJogoException desconhecido = assertThrows(RegraJogoException.class,
				() -> preparacao.escolherNavio("J9", TipoNavio.ESCUNA));
		assertEquals(RegraJogoException.JOGADOR_DESCONHECIDO, desconhecido.codigo());

		List<String> muitosJogadores = List.of(
				"J1", "J2", "J3", "J4", "J5", "J6", "J7", "J8", "J9",
				"J10", "J11", "J12", "J13", "J14", "J15", "J16", "J17");
		RegraJogoException insuficiente = assertThrows(RegraJogoException.class,
				() -> preparacao(muitosJogadores, new AleatoriedadeFixa(0, false)));
		assertEquals(RegraJogoException.CONTEUDO_INSUFICIENTE, insuficiente.codigo());
	}

	@Test
	void preparacaoConsomeMapaOficialEExpoeLocaisEstruturadosDasMissoes() {
		Catalogo catalogo = FixtureMapaOficial.catalogoConfirmado();
		Preparacao preparacao = new Preparacao(catalogo, List.of("J1", "J2"),
				new AleatoriedadeFixa(0, false));

		assertEquals(17, preparacao.zonas().size());
		assertEquals("Z01", preparacao.zonas().get(0));
		assertEquals("Z17", preparacao.zonas().get(16));
		assertEquals(16, preparacao.portos().size());
		assertEquals("Z01", preparacao.zonaDoPorto("P01"));
		assertEquals("Z16", preparacao.zonaDoPorto("P16"));
		assertEquals("", preparacao.zonaDoPorto("P99"));
		assertTrue(preparacao.mercadorPorZona().containsKey("Z17"),
				"zona oficial sem porto continua recebendo mercador na preparação");

		JsonObject publica = preparacao.visaoPara("J1").publica();
		assertFalse(publica.getBoolean("mapaPlaceholder").orElse(true));
		assertEquals("", publica.getString("avisoMapa").orElse("x"));
		var missoes = publica.getArray("missoesReveladas").orElseThrow();
		assertEquals(2, missoes.size());
		JsonObject primeira = (JsonObject) missoes.get(0);
		JsonObject locais = primeira.getObject("locais").orElseThrow();
		assertFalse(locais.getBoolean("pendente").orElse(true));
		JsonObject inicio = locais.getObject("inicio").orElseThrow();
		assertEquals("P01", inicio.getString("porto").orElse(""));
		assertEquals("Z01", inicio.getString("zona").orElse(""));
		assertTrue(inicio.getBoolean("confirmado").orElse(false));
		JsonObject conclusao = locais.getObject("conclusao").orElseThrow();
		assertEquals("P02", conclusao.getString("porto").orElse(""));
		assertEquals("Z02", conclusao.getString("zona").orElse(""));
	}

	@Test
	void preparacaoPlaceholderMantemLocaisDeMissaoPendentes() {
		Preparacao preparacao = new Preparacao(FixtureMetadados.catalogoComMapaPlaceholder(), List.of("J1", "J2"),
				new AleatoriedadeFixa(0, false));
		JsonObject publica = preparacao.visaoPara("J1").publica();
		assertTrue(publica.getBoolean("mapaPlaceholder").orElse(false));
		assertTrue(publica.getString("avisoMapa").orElse("").contains("MAPA PLACEHOLDER"));
		for (var valor : publica.getArray("missoesReveladas").orElseThrow().values()) {
			JsonObject missao = (JsonObject) valor;
			assertTrue(missao.getObject("locais").flatMap(locais -> locais.getBoolean("pendente")).orElse(false),
					"missão placeholder mantém locais pendentes");
		}
	}

	@Test
	void capitaoConfirmadoPrecisaApontarPortoDoMapaConfirmado() {
		Catalogo valido = FixtureMapaOficial.catalogoComCapitaesConfirmados("P01");
		Preparacao preparacao = new Preparacao(valido, List.of("J1", "J2"), new AleatoriedadeFixa(0, false));
		assertEquals("CAP-S02-01", preparacao.capitao("J1").id());
		assertEquals("Z01", preparacao.posicao("J1").zona());

		Catalogo invalido = FixtureMapaOficial.catalogoComCapitaesConfirmados("P99");
		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> new Preparacao(invalido, List.of("J1", "J2"), new AleatoriedadeFixa(0, false)));
		assertEquals(RegraJogoException.CONTEUDO_INSUFICIENTE, erro.codigo());
		assertTrue(erro.getMessage().contains("P99"));
	}

	@Test
	void aleatoriedadeDeProducaoFicaDentroDoLimite() {
		Aleatoriedade producao = Aleatoriedade.deProducao();
		for (int i = 0; i < 200; i++) {
			int sorteado = producao.proximoInt(17);
			assertTrue(sorteado >= 0 && sorteado < 17);
		}
	}

	@Test
	void modoPadraoContinuaSorteioDireto() {
		Preparacao preparacao = new Preparacao(Catalogo.carregar(), List.of("J1", "J2"),
				new AleatoriedadeFixa(0, false));
		assertEquals(ModoCapitaes.SORTEIO_DIRETO, preparacao.modo());
		assertEquals("SORTEIO_DIRETO",
				preparacao.visaoPara("J1").publica().getString("modoCapitaes").orElse(""));
		assertNotNull(preparacao.capitao("J1"));
		assertFalse(preparacao.revelada());
	}

	@Test
	void modoLoteDivideCapitaesIgualmenteEDeixaRestoNaReserva() {
		Catalogo catalogo = Catalogo.carregar();
		Preparacao preparacao = new Preparacao(catalogo, List.of("J1", "J2", "J3", "J4"),
				new AleatoriedadeFixa(0, false), ModoCapitaes.LOTE_ESCOLHA);

		assertEquals(ModoCapitaes.LOTE_ESCOLHA, preparacao.modo());
		Set<String> ids = new HashSet<>();
		for (String jogador : List.of("J1", "J2", "J3", "J4")) {
			List<Capitao> lote = preparacao.loteDe(jogador);
			assertEquals(4, lote.size(), "16 capitães / 4 jogadores = 4 por lote");
			for (Capitao capitao : lote) {
				assertTrue(ids.add(capitao.id()), "capitão repetido entre lotes: " + capitao.id());
			}
			assertEquals(4, preparacao.capitaesRestantesNoLote(jogador));
			assertTrue(preparacao.temCapitaoNoLote(jogador));
			assertNull(preparacao.capitao(jogador), "capitão só é definido após a escolha");
		}
		assertEquals(0, preparacao.capitaesReservaRestantes());
		assertEquals(16, ids.size() + preparacao.capitaesReservaRestantes());

		JsonObject publica = preparacao.visaoPara("J1").publica();
		assertEquals("LOTE_ESCOLHA", publica.getString("modoCapitaes").orElse(""));
		assertEquals(4, publica.getNumber("capitaesPorJogador").map(java.math.BigDecimal::intValue).orElse(0));
		assertEquals(0, publica.getNumber("capitaesNaReserva").map(java.math.BigDecimal::intValue).orElse(-1));
		assertEquals(4, publica.getNumber("jogadores").map(java.math.BigDecimal::intValue).orElse(0));
		assertFalse(publica.contains("capitaes"), "visão pública não revela lotes antes da revelação");

		JsonObject privada = preparacao.visaoPara("J1").privada();
		assertEquals("LOTE_ESCOLHA", privada.getString("modoCapitaes").orElse(""));
		assertEquals(4, privada.getArray("loteCapitaes").orElseThrow().size());
		assertEquals(4, privada.getNumber("capitaesRestantesNoLote")
				.map(java.math.BigDecimal::intValue).orElse(0));
		JsonObject decisao = privada.getObject("decisaoPendente").orElseThrow();
		assertEquals(Preparacao.ID_DECISAO_ESCOLHER_CAPITAO_NAVIO, decisao.getString("id").orElse(""));
		assertEquals(4, decisao.getArray("capitaes").orElseThrow().size());

		Preparacao cinco = new Preparacao(catalogo, List.of("J1", "J2", "J3", "J4", "J5"),
				new AleatoriedadeFixa(0, false), ModoCapitaes.LOTE_ESCOLHA);
		for (String jogador : List.of("J1", "J2", "J3", "J4", "J5")) {
			assertEquals(3, cinco.loteDe(jogador).size(), "16 / 5 = 3 por jogador");
		}
		assertEquals(1, cinco.capitaesReservaRestantes());

		RegraJogoException insuficiente = assertThrows(RegraJogoException.class,
				() -> new Preparacao(catalogo, List.of("J1", "J2", "J3", "J4", "J5", "J6", "J7", "J8", "J9",
						"J10", "J11", "J12", "J13", "J14", "J15", "J16", "J17"),
						new AleatoriedadeFixa(0, false), ModoCapitaes.LOTE_ESCOLHA));
		assertEquals(RegraJogoException.CONTEUDO_INSUFICIENTE, insuficiente.codigo());
	}

	@Test
	void modoLoteExigeCapitaoDoProprioLoteEConfirmaEmbarcacao() {
		Preparacao preparacao = new Preparacao(Catalogo.carregar(), List.of("J1", "J2", "J3", "J4"),
				new AleatoriedadeFixa(0, false), ModoCapitaes.LOTE_ESCOLHA);
		String capJ1 = preparacao.loteDe("J1").get(0).id();
		String capJ2 = preparacao.loteDe("J2").get(0).id();

		RegraJogoException deOutroLote = assertThrows(RegraJogoException.class,
				() -> preparacao.escolherInicial("J1", capJ2, TipoNavio.ESCUNA));
		assertEquals(RegraJogoException.DECISAO_INVALIDA, deOutroLote.codigo());
		RegraJogoException navioInvalido = assertThrows(RegraJogoException.class,
				() -> preparacao.escolherInicial("J1", capJ1, TipoNavio.FRAGATA));
		assertEquals(RegraJogoException.DECISAO_INVALIDA, navioInvalido.codigo());
		RegraJogoException semCapitao = assertThrows(RegraJogoException.class,
				() -> preparacao.escolherInicial("J1", "", TipoNavio.ESCUNA));
		assertEquals(RegraJogoException.DECISAO_INVALIDA, semCapitao.codigo());

		Preparacao.ResultadoEscolha escolha = preparacao.escolherInicial("J1", capJ1, TipoNavio.ESCUNA);
		assertTrue(escolha.aplicado());
		assertFalse(escolha.duplicado());
		assertFalse(escolha.revelou());
		assertEquals(capJ1, preparacao.capitao("J1").id());
		assertEquals(preparacao.zonaDoPorto(preparacao.capitao("J1").portoOrigem()),
				preparacao.posicao("J1").zona());
		assertEquals(3, preparacao.capitaesRestantesNoLote("J1"));

		Preparacao.ResultadoEscolha duplicada = preparacao.escolherInicial("J1", capJ1, TipoNavio.ESCUNA);
		assertFalse(duplicada.aplicado());
		assertTrue(duplicada.duplicado());
		RegraJogoException trocaNavio = assertThrows(RegraJogoException.class,
				() -> preparacao.escolherInicial("J1", capJ1, TipoNavio.CARAVELA));
		assertEquals(RegraJogoException.DECISAO_INVALIDA, trocaNavio.codigo());
		RegraJogoException trocaCapitao = assertThrows(RegraJogoException.class,
				() -> preparacao.escolherInicial("J1", preparacao.loteDe("J1").get(1).id(), TipoNavio.ESCUNA));
		assertEquals(RegraJogoException.DECISAO_INVALIDA, trocaCapitao.codigo());

		assertFalse(preparacao.revelada());
		for (String jogador : List.of("J2", "J3", "J4")) {
			Preparacao.ResultadoEscolha resultado = preparacao.escolherInicial(jogador,
					preparacao.loteDe(jogador).get(0).id(), TipoNavio.CARAVELA);
			assertTrue(resultado.aplicado());
		}
		assertTrue(preparacao.revelada());
		assertNotNull(preparacao.primeiroJogador());
		JsonObject publica = preparacao.visaoPara("J1").publica();
		assertTrue(publica.getBoolean("revelada").orElse(false));
		assertTrue(publica.getObject("capitaes").orElseThrow().contains("J1"));
		assertEquals(capJ1, publica.getObject("capitaes").orElseThrow()
				.getObject("J1").orElseThrow().getString("id").orElse(""));

		var sucessor = preparacao.escolherCapitaoSucessor("J1", preparacao.loteDe("J1").get(1).id());
		assertTrue(sucessor.isPresent());
		assertEquals(2, preparacao.capitaesRestantesNoLote("J1"));
		assertEquals(3, preparacao.capitaesRestantesNoLote("J2"));
		RegraJogoException repetido = assertThrows(RegraJogoException.class,
				() -> preparacao.escolherCapitaoSucessor("J1", sucessor.get().id()));
		assertEquals(RegraJogoException.SUCESSAO_INVALIDA, repetido.codigo());
		RegraJogoException alheio = assertThrows(RegraJogoException.class,
				() -> preparacao.escolherCapitaoSucessor("J1", preparacao.loteDe("J2").get(1).id()));
		assertEquals(RegraJogoException.SUCESSAO_INVALIDA, alheio.codigo());
		assertTrue(preparacao.escolherCapitaoSucessor("J1", preparacao.loteDe("J1").get(2).id()).isPresent());
		assertTrue(preparacao.escolherCapitaoSucessor("J1", preparacao.loteDe("J1").get(3).id()).isPresent());
		assertEquals(0, preparacao.capitaesRestantesNoLote("J1"));
		assertFalse(preparacao.temCapitaoNoLote("J1"));
		assertTrue(preparacao.temCapitaoNoLote("J2"));
	}
}
