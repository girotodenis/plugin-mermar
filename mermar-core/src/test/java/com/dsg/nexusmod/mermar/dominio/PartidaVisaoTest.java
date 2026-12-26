package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class PartidaVisaoTest {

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

	private record Cenario(Preparacao preparacao, Partida partida) {
	}

	private static Cenario cenarioRevelado() {
		Preparacao preparacao = new Preparacao(CatalogoXml.carregar(), List.of("J1", "J2"),
				new AleatoriedadeFixa());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		assertTrue(preparacao.revelada());
		return new Cenario(preparacao, new Partida("M-05", List.of("J1", "J2"), preparacao));
	}

	private static ObjetoJson navioDe(ObjetoJson publica, String jogador) {
		for (ValorJson valor : publica.getArray("navios").orElseThrow().values()) {
			if (valor instanceof ObjetoJson navio && jogador.equals(navio.getString("jogador").orElse(""))) {
				return navio;
			}
		}
		throw new AssertionError("navio ausente para " + jogador);
	}

	private static ObjetoJson portoDe(ObjetoJson publica, String portoId) {
		for (ValorJson valor : publica.getArray("portos").orElseThrow().values()) {
			if (valor instanceof ObjetoJson porto && portoId.equals(porto.getString("id").orElse(""))) {
				return porto;
			}
		}
		throw new AssertionError("porto ausente: " + portoId);
	}

	@Test
	void visaoPublicaEIdenticaEVisaoPrivadaIsolaRecursosMensagensEOuroEnterrado() {
		Cenario cenario = cenarioRevelado();
		Preparacao preparacao = cenario.preparacao();
		Partida partida = cenario.partida();

		ObjetoJson privadoJ1 = ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(47))
				.put("carga", ListaJson.ofStrings(List.of("CARGA_SECRETA_A")))
				.put("missao", "MISSAO_SECRETA_A")
				.put("rumor", "RUMOR_SECRETO_A")
				.put("segredo", "SEGREDO_RECURSO_A")
				.build();
		ObjetoJson privadoJ2 = ObjetoJson.builder()
				.put("missao", "MISSAO_SECRETA_B")
				.put("segredo", "SEGREDO_RECURSO_B")
				.build();
		partida.definirEstadoPrivado("J1", privadoJ1);
		partida.definirEstadoPrivado("J2", privadoJ2);
		for (String jogador : List.of("J1", "J2")) {
			Carta carta = preparacao.comprarCarta(TipoCarta.GLORIA).orElseThrow();
			preparacao.adicionarCartaGloria(jogador, carta);
		}
		partida.registrarMensagemPrivada("J1", "MENSAGEM_SO_J1");
		partida.registrarMensagemPrivada("J2", "MENSAGEM_SO_J2");
		partida.anunciarEnterroOuro("J1", 12345);
		partida.registrarEventoPublico("J1", "VENDA", "vendeu três cargas na demanda");

		VisaoPublica publicaJ1 = partida.visaoPublicaPara("J1");
		VisaoPublica publicaJ2 = partida.visaoPublicaPara("J2");
		assertEquals(publicaJ1.paraJson(), publicaJ2.paraJson(),
				"a visão pública deve ser idêntica para todos os participantes");
		String publicaTexto = publicaJ1.paraJson().toString();

		assertEquals(partida.rodada(), publicaJ1.paraJson().getNumber("rodada")
				.map(BigDecimal::intValue).orElse(0));
		assertEquals(1, partida.rodada());
		assertEquals(preparacao.primeiroJogador(), publicaJ1.paraJson().getString("jogadorAtivo").orElse(""));
		assertEquals(3, publicaJ1.paraJson().getNumber("acoesRestantes")
				.map(BigDecimal::intValue).orElse(0));
		assertEquals(17, publicaJ1.paraJson().getArray("zonas").map(ListaJson::size).orElse(0));
		assertEquals(16, publicaJ1.paraJson().getArray("portos").map(ListaJson::size).orElse(0));
		assertEquals(2, publicaJ1.paraJson().getArray("navios").map(ListaJson::size).orElse(0));
		assertFalse(publicaJ1.paraJson().getBoolean("mapaPlaceholder").orElse(true));
		assertEquals("", publicaJ1.paraJson().getString("avisoMapa").orElse("x"));

		String demandaPublica = preparacao.demandaPorPorto().get("P02").id();
		String modificacaoOculta = preparacao.modificacaoPorPorto().get("P02").id();
		String cartaGloriaJ1 = preparacao.cartasGloria("J1").get(0).id();
		String cartaGloriaJ2 = preparacao.cartasGloria("J2").get(0).id();
		for (String segredo : List.of("CARGA_SECRETA_A", "MISSAO_SECRETA_A", "RUMOR_SECRETO_A",
				"SEGREDO_RECURSO_A", "SEGREDO_RECURSO_B", "MENSAGEM_SO_J1", "MENSAGEM_SO_J2", "12345",
				modificacaoOculta, cartaGloriaJ1, cartaGloriaJ2)) {
			assertFalse(publicaTexto.contains(segredo), "visão pública vazou: " + segredo);
		}
		assertTrue(publicaTexto.contains(demandaPublica), "demanda é sempre pública");

		ObjetoJson eventos = publicaJ1.paraJson().getArray("eventos").orElseThrow().values().stream()
				.filter(ObjetoJson.class::isInstance).map(ObjetoJson.class::cast)
				.filter(evento -> "ENTERRO_OURO".equals(evento.getString("acao").orElse("")))
				.findFirst().orElseThrow();
		assertFalse(eventos.toString().contains("12345"));
		assertTrue(eventos.getString("detalhe").orElse("").contains("quantia não revelada"));
		assertTrue(publicaTexto.contains("VENDA"));

		VisaoPrivada privadaJ1 = partida.visaoPrivadaPara("J1");
		VisaoPrivada privadaJ2 = partida.visaoPrivadaPara("J2");
		String privadaTextoJ1 = privadaJ1.paraJson().toString();
		String privadaTextoJ2 = privadaJ2.paraJson().toString();
		for (String segredo : List.of("CARGA_SECRETA_A", "MISSAO_SECRETA_A", "RUMOR_SECRETO_A",
				"SEGREDO_RECURSO_A", "MENSAGEM_SO_J1")) {
			assertTrue(privadaTextoJ1.contains(segredo), "visão privada do dono perdeu: " + segredo);
			assertFalse(privadaTextoJ2.contains(segredo), "visão privada alheia vazou: " + segredo);
		}
		assertTrue(privadaTextoJ2.contains("SEGREDO_RECURSO_B"));
		assertTrue(privadaTextoJ2.contains("MENSAGEM_SO_J2"));
		assertFalse(privadaTextoJ1.contains("MENSAGEM_SO_J2"));

		ObjetoJson recursosJ1 = privadaJ1.paraJson().getObject("recursos").orElseThrow();
		assertEquals(12345, recursosJ1.getNumber("ouroEnterrado").map(BigDecimal::intValue).orElse(0));
		assertEquals(47, recursosJ1.getNumber("ouro").map(BigDecimal::intValue).orElse(0));
		assertTrue(recursosJ1.getObject("capitao").isPresent());
		assertTrue(recursosJ1.getObject("navio").isPresent());
		assertTrue(recursosJ1.getObject("danos").isPresent());
		assertEquals("CARGA_SECRETA_A", recursosJ1.getArray("carga").orElseThrow().get(0).toJavaObject());
		assertFalse(privadaTextoJ2.contains("12345"));
		assertEquals(0, privadaJ2.paraJson().getObject("recursos")
				.flatMap(recursos -> recursos.getNumber("ouroEnterrado"))
				.map(BigDecimal::intValue).orElse(-1));
	}

	@Test
	void movimentoERevelacaoAtualizamVisaoPublicaSemRevelarSegredos() {
		Cenario cenario = cenarioRevelado();
		Preparacao preparacao = cenario.preparacao();
		Partida partida = cenario.partida();
		String demandaP01 = preparacao.demandaPorPorto().get("P01").id();

		ObjetoJson publicaInicial = partida.visaoPublicaPara("J1").paraJson();
		assertTrue(publicaInicial.toString().contains(demandaP01), "demanda é sempre pública");
		assertEquals("PORTO", navioDe(publicaInicial, "J1").getObject("posicao")
				.flatMap(posicao -> posicao.getString("local")).orElse(""));
		assertTrue(navioDe(publicaInicial, "J1").getObject("posicao")
				.flatMap(posicao -> posicao.getBoolean("emPorto")).orElse(false));

		long versaoAntes = partida.versao();
		partida.registrarMovimento("J2", "Z02", "");
		ObjetoJson aposMar = partida.visaoPublicaPara("J2").paraJson();
		ObjetoJson posicaoMar = navioDe(aposMar, "J2").getObject("posicao").orElseThrow();
		assertEquals("MAR", posicaoMar.getString("local").orElse(""));
		assertEquals("Z02", posicaoMar.getString("zona").orElse(""));
		assertEquals("", posicaoMar.getString("porto").orElse(""));
		assertFalse(posicaoMar.getBoolean("emPorto").orElse(true));
		assertTrue(partida.versao() > versaoAntes);

		partida.registrarMovimento("J2", "Z02", "P02");
		ObjetoJson aposPorto = partida.visaoPublicaPara("J1").paraJson();
		ObjetoJson posicaoPorto = navioDe(aposPorto, "J2").getObject("posicao").orElseThrow();
		assertEquals("PORTO", posicaoPorto.getString("local").orElse(""));
		assertEquals("P02", posicaoPorto.getString("porto").orElse(""));
		assertEquals("Z02", posicaoPorto.getString("zona").orElse(""));
		assertTrue(posicaoPorto.getBoolean("emPorto").orElse(false));
		assertTrue(aposPorto.toString().contains("MOVER"));

		RegraJogoException portoInvalido = assertThrows(RegraJogoException.class,
				() -> partida.registrarMovimento("J2", "Z03", "P02"));
		assertEquals(RegraJogoException.COMANDO_INVALIDO, portoInvalido.codigo());
		assertThrows(RegraJogoException.class, () -> partida.registrarMovimento("J2", "Z99", ""));

		ObjetoJson publicaDemanda = partida.visaoPublicaPara("J1").paraJson();
		assertTrue(publicaDemanda.toString().contains(demandaP01), "demanda é sempre pública");
		assertEquals(demandaP01, portoDe(publicaDemanda, "P01").getObject("demanda")
				.flatMap(demanda -> demanda.getString("id")).orElse(""));
		assertFalse(portoDe(publicaDemanda, "P01").getObject("demanda")
				.flatMap(demanda -> demanda.getBoolean("viradaParaBaixo")).orElse(true));
		partida.revelarDemanda("P01");
		ObjetoJson publicaRevelada = partida.visaoPublicaPara("J1").paraJson();
		assertEquals(demandaP01, portoDe(publicaRevelada, "P01").getObject("demanda")
				.flatMap(demanda -> demanda.getString("id")).orElse(""));

		partida.revelarModificacao("P01");
		ObjetoJson publicaModificada = partida.visaoPublicaPara("J2").paraJson();
		assertTrue(portoDe(publicaModificada, "P01").getObject("modificacao")
				.flatMap(modificacao -> modificacao.getBoolean("revelada")).orElse(false));
	}

	@Test
	void visaoPublicaSincronizaParesDeNacoesEmGuerra() {
		Partida partida = cenarioRevelado().partida();
		partida.definirGuerra(Nacao.INGLATERRA, Nacao.FRANCA);

		ObjetoJson publicaJ1 = partida.visaoPublicaPara("J1").paraJson();
		ObjetoJson publicaJ2 = partida.visaoPublicaPara("J2").paraJson();
		ListaJson guerras = publicaJ1.getArray("guerras").orElseThrow();
		assertEquals(publicaJ1.getArray("guerras"), publicaJ2.getArray("guerras"));
		assertEquals(1, guerras.size());
		ObjetoJson guerra = (ObjetoJson) guerras.get(0);
		assertEquals("INGLATERRA", guerra.getString("primeira").orElse(""));
		assertEquals("FRANCA", guerra.getString("segunda").orElse(""));

		partida.encerrarGuerra(Nacao.INGLATERRA, Nacao.FRANCA);
		assertEquals(0, partida.visaoPublicaPara("J1").paraJson()
				.getArray("guerras").orElseThrow().size());
	}

	@Test
	void decisaoPendenteIndicaQuemDeveAgirESoPermiteOpcoesLegais() {
		Cenario cenario = cenarioRevelado();
		Partida partida = cenario.partida();
		partida.definirDecisaoPendente("D1", "J1", "Escolher efeito secreto",
				List.of("OPCAO_SECRETA_A", "OPCAO_SECRETA_B"));

		ObjetoJson publicaJ2 = partida.visaoPublicaPara("J2").paraJson();
		assertEquals("J1", publicaJ2.getString("aguardandoDecisaoDe").orElse(""));
		assertFalse(publicaJ2.toString().contains("Escolher efeito secreto"));
		assertFalse(publicaJ2.toString().contains("OPCAO_SECRETA_A"));
		assertFalse(partida.visaoPrivadaPara("J2").paraJson().toString()
				.contains("Escolher efeito secreto"));
		ObjetoJson decisaoJ1 = partida.visaoPrivadaPara("J1").paraJson()
				.getObject("decisaoPendente").orElseThrow();
		assertEquals("D1", decisaoJ1.getString("id").orElse(""));
		assertEquals(2, decisaoJ1.getArray("opcoes").map(ListaJson::size).orElse(0));

		RegraJogoException outroJogador = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J2", 1, ObjetoJson.builder()
						.put("acao", Partida.ACAO_RESOLVER_DECISAO).put("decisaoId", "D1")
						.put("opcao", "OPCAO_SECRETA_A").build()));
		assertEquals(RegraJogoException.AGUARDANDO_DECISAO, outroJogador.codigo());
		assertNotNull(partida.decisaoPendente());

		RegraJogoException opcaoIlegal = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 1, ObjetoJson.builder()
						.put("acao", Partida.ACAO_RESOLVER_DECISAO).put("decisaoId", "D1")
						.put("opcao", "OPCAO_FORA_DAS_LEGAIS").build()));
		assertEquals(RegraJogoException.DECISAO_INVALIDA, opcaoIlegal.codigo());
		assertNotNull(partida.decisaoPendente());

		Partida.ResultadoComando resolvido = partida.aplicarComando("J1", 2, ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO).put("decisaoId", "D1")
				.put("opcao", "OPCAO_SECRETA_B").build());
		assertTrue(resolvido.aplicado());
		assertEquals("OPCAO_SECRETA_B", resolvido.resultado().getString("opcao").orElse(""));
		assertEquals(null, partida.decisaoPendente());
		assertEquals("", partida.visaoPublicaPara("J2").paraJson()
				.getString("aguardandoDecisaoDe").orElse(""));
	}
}
