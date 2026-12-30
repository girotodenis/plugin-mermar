package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

class ComercioPortoTest {

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static RegraJogoException recusar(Partida partida, String jogador, ObjetoJson comando) {
		return assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando));
	}

	private static void definir(Partida partida, String jogador, List<String> cargas, Integer ouro) {
		ObjetoJson.Builder builder = ObjetoJson.builder();
		if (cargas != null) {
			builder.put("carga", ListaJson.ofStrings(cargas));
		}
		if (ouro != null) {
			builder.put("ouro", BigDecimal.valueOf(ouro));
		}
		partida.definirEstadoPrivado(jogador, builder.build());
	}

	private static void posicionarEm(Partida partida, String jogador, String porto) {
		partida.registrarMovimento(jogador, partida.preparacao().zonaDoPorto(porto), porto);
	}

	private static ObjetoJson vender(String... ids) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
				.put("cargas", ListaJson.ofStrings(List.of(ids)))
				.build();
	}

	private static ObjetoJson abrirPorto() {
		return ObjetoJson.builder().put("acao", Partida.ACAO_PORTO).build();
	}

	private static ObjetoJson abrirCompra() {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
				.build();
	}

	private static ObjetoJson selecionarCompra(String... ids) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
				.put("cargas", ListaJson.ofStrings(List.of(ids)))
				.build();
	}

	private static ObjetoJson mover(String zona, String porto) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("acao", Partida.ACAO_MOVER)
				.put("zona", zona);
		if (porto != null && !porto.isBlank()) {
			builder.put("porto", porto);
		}
		return builder.build();
	}

	private static int totalOferta(ObjetoJson resultado) {
		return resultado.getArray("oferta").map(ListaJson::size).orElse(-1);
	}

	private static List<String> mercadoriasOferta(ObjetoJson resultado) {
		List<String> itens = new ArrayList<>();
		for (ValorJson valor : resultado.getArray("oferta").orElseThrow().values()) {
			if (valor instanceof ObjetoJson item) {
				itens.add(item.getString("mercadoria").orElse(""));
			}
		}
		return itens;
	}

	private static List<String> idsOferta(ObjetoJson resultado) {
		List<String> itens = new ArrayList<>();
		for (ValorJson valor : resultado.getArray("oferta").orElseThrow().values()) {
			if (valor instanceof ObjetoJson item) {
				itens.add(item.getString("id").orElse(""));
			}
		}
		return itens;
	}

	@Test
	void politicaDeRevelacaoDoPortoMantemPadraoEIsolaHipoteseAlternativa() {
		Partida padrao = FixtureFase07.partida();
		assertEquals(PoliticaRevelacaoPorto.PADRAO, padrao.politicaRevelacaoPorto());
		assertTrue(padrao.tabuleiro().demandaRevelada("P01"), "demanda é pública desde o início");
		assertTrue(enviar(padrao, "J1", abrirPorto()).aplicado());
		assertTrue(padrao.tabuleiro().demandaRevelada("P01"));
		assertTrue(padrao.tabuleiro().modificacaoRevelada("P01"));

		Partida oculta = FixtureFase07.partida();
		oculta.definirPoliticaRevelacaoPorto(PoliticaRevelacaoPorto.MANTER_DEMANDA_OCULTA_ATE_VENDA);
		assertTrue(enviar(oculta, "J1", abrirPorto()).aplicado());
		assertTrue(oculta.tabuleiro().demandaRevelada("P01"),
				"regra do plugin-mermar mantém a demanda pública mesmo na hipótese alternativa");
		assertTrue(oculta.tabuleiro().modificacaoRevelada("P01"));
		definir(oculta, "J1", List.of("CARGA-05"), 10);
		assertTrue(enviar(oculta, "J1", vender("CARGA-05")).aplicado());
		assertTrue(oculta.tabuleiro().demandaRevelada("P01"));
	}

	@Test
	void reposicaoDaDemandaEntraSempreViradaParaCimaMesmoComPoliticaOculta() {
		Partida partida = FixtureFase07.partida();
		partida.definirPoliticaRevelacaoPorto(PoliticaRevelacaoPorto.MANTER_DEMANDA_OCULTA_ATE_VENDA);
		definir(partida, "J1", List.of("CARGA-01"), 10);
		assertTrue(partida.tabuleiro().demandaRevelada("P01"), "demanda é pública desde o início");
		String demandaAntiga = partida.tabuleiro().demandaDe("P01").id();
		assertTrue(enviar(partida, "J1", abrirPorto()).aplicado());

		assertTrue(enviar(partida, "J1", vender("CARGA-01")).aplicado());
		String demandaNova = partida.tabuleiro().demandaDe("P01").id();
		assertFalse(demandaAntiga.equals(demandaNova), "ficha de demanda deve ser substituída");
		assertTrue(partida.tabuleiro().demandaRevelada("P01"), "ficha reposta sempre virada para cima");
		assertTrue(partida.visaoPublicaPara("J2").paraJson().toString().contains(demandaNova),
				"ficha reposta é pública na visão de todos");
	}

	@Test
	void vendaNormalPagaTresPorCartaENaoGeraGloria() {
		Partida partida = FixtureFase07.partida();
		posicionarEm(partida, "J1", "P05");
		definir(partida, "J1", List.of("CARGA-05", "CARGA-06"), null);

		Partida.ResultadoComando venda = enviar(partida, "J1", vender("CARGA-05", "CARGA-06"));
		assertTrue(venda.aplicado());
		assertEquals(16, partida.ouro("J1"));
		assertTrue(partida.carga("J1").isEmpty());
		assertEquals(6, venda.resultado().getNumber("totalOuros").orElseThrow().intValue());
		assertEquals(0, venda.resultado().getNumber("cartasEmDemanda").orElseThrow().intValue());
		assertFalse(venda.resultado().getBoolean("gloriaGanha").orElse(true));
		assertFalse(venda.resultado().getBoolean("demandaTrocada").orElse(true));
		assertEquals(0, partida.gloriaPublica("J1"));
		assertEquals(2, partida.acoesRestantes());
		assertEquals("FICHA-DEMANDA-01", partida.tabuleiro().demandaDe("P01").id());

		RegraJogoException repetida = recusar(partida, "J1", vender("CARGA-01"));
		assertEquals(RegraJogoException.ATIVIDADE_REPETIDA, repetida.codigo());

		String publico = partida.visaoPublicaPara("J1").paraJson().getArray("eventos").orElseThrow().toString();
		assertTrue(publico.contains("Vendeu"), "transação pública anunciada no histórico");
	}

	@Test
	void vendaEmDemandaPagaSeisTrocaFichaDaGloriaABloqueiaNovasVendas() {
		Partida partida = FixtureFase07.partida();
		definir(partida, "J1", List.of("CARGA-01", "CARGA-02", "CARGA-03", "CARGA-05"), null);
		String demandaAntiga = partida.tabuleiro().demandaDe("P01").id();
		int reservaAntes = partida.preparacao().demandasReserva().size();
		int cartasGloriaAntes = partida.preparacao().cartasGloria("J1").size();

		Partida.ResultadoComando venda = enviar(partida, "J1", vender("CARGA-01", "CARGA-02", "CARGA-03"));
		assertTrue(venda.aplicado());
		assertEquals(28, partida.ouro("J1"), "3 cartas em demanda × 6 ouros");
		assertEquals(18, venda.resultado().getNumber("totalOuros").orElseThrow().intValue());
		assertEquals(3, venda.resultado().getNumber("cartasEmDemanda").orElseThrow().intValue());
		assertTrue(venda.resultado().getBoolean("gloriaGanha").orElse(false));
		assertTrue(venda.resultado().getBoolean("demandaTrocada").orElse(false));
		assertEquals(1, partida.gloriaPublica("J1"));
		assertEquals(cartasGloriaAntes + 1, partida.preparacao().cartasGloria("J1").size());
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().toString().contains("Glória"),
				"glória registrada");

		String demandaNova = partida.tabuleiro().demandaDe("P01").id();
		assertNotNull(demandaNova);
		assertFalse(demandaAntiga.equals(demandaNova), "ficha de demanda deve ser substituída pela reserva");
		assertEquals(reservaAntes - 1, partida.preparacao().demandasReserva().size());
		assertEquals(1, partida.preparacao().demandasNoDescarte());
		assertTrue(partida.tabuleiro().demandaRevelada("P01"), "nova demanda entra virada para cima (pública)");
		assertTrue(partida.visaoPublicaPara("J2").paraJson().toString().contains(demandaNova),
				"nova ficha de demanda é pública na visão de todos");
		String mercadoriaNova = partida.preparacao().catalogo().mercadoriaDaFicha(demandaNova).orElse("");
		assertFalse(mercadoriaNova.isBlank(), "ficha reposta mantém a mercadoria estruturada");
		assertTrue(partida.visaoPublicaPara("J2").paraJson().toString().contains(mercadoriaNova),
				"mercadoria da nova demanda é pública");

		RegraJogoException bloqueada = recusar(partida, "J1", vender("CARGA-05"));
		assertEquals(RegraJogoException.VENDAS_BLOQUEADAS, bloqueada.codigo());
		assertEquals(28, partida.ouro("J1"));
		assertEquals(List.of("CARGA-05"), partida.carga("J1").stream().map(Carga::id).toList());
	}

	@Test
	void duasCartasEmDemandaTrocamFichaMasNaoGeramGloria() {
		Partida partida = FixtureFase07.partida();
		definir(partida, "J1", List.of("CARGA-01", "CARGA-02"), null);
		String demandaAntiga = partida.tabuleiro().demandaDe("P01").id();

		Partida.ResultadoComando venda = enviar(partida, "J1", vender("CARGA-01", "CARGA-02"));
		assertTrue(venda.aplicado());
		assertEquals(22, partida.ouro("J1"));
		assertFalse(venda.resultado().getBoolean("gloriaGanha").orElse(true));
		assertEquals(0, partida.gloriaPublica("J1"));
		assertFalse(demandaAntiga.equals(partida.tabuleiro().demandaDe("P01").id()));
	}

	@Test
	void vendaDeveSerPrimeiraAtividadeMasOutrasPodemVirDepois() {
		Partida partida = FixtureFase07.partida();
		definir(partida, "J1", List.of("CARGA-05"), null);

		assertTrue(enviar(partida, "J1", abrirCompra()).aplicado());
		assertTrue(enviar(partida, "J1", selecionarCompra()).aplicado(),
				"consulta concluída descartando a oferta");
		RegraJogoException foraDeOrdem = recusar(partida, "J1", vender("CARGA-05"));
		assertEquals(RegraJogoException.VENDA_NAO_PRIMEIRA, foraDeOrdem.codigo());
		assertEquals(List.of("CARGA-05"), partida.carga("J1").stream().map(Carga::id).toList());

		Partida outra = FixtureFase07.partida();
		definir(outra, "J1", List.of("CARGA-05"), null);
		assertTrue(enviar(outra, "J1", vender("CARGA-05")).aplicado());
		assertTrue(enviar(outra, "J1", abrirCompra()).aplicado(),
				"outras atividades continuam permitidas depois da venda");
	}

	@Test
	void consultaDeCompraEConsultaSecretaENaoVazaAoAdversario() {
		Partida partida = FixtureFase07.partida();
		definir(partida, "J1", List.of(), 100);

		Partida.ResultadoComando consulta = enviar(partida, "J1", abrirCompra());
		assertTrue(consulta.aplicado());
		ObjetoJson resultado = consulta.resultado();
		assertEquals(6, totalOferta(resultado));
		assertEquals(List.of("RUM", "RUM", "RUM", "CAFE", "CAFE", "CACAU"), mercadoriasOferta(resultado));
		assertEquals(List.of("CARGA-05", "CARGA-06", "CARGA-07", "CARGA-08", "CARGA-09", "CARGA-10"),
				idsOferta(resultado));
		assertTrue(idsOferta(resultado).stream().noneMatch(id -> id.equals("CARGA-01")),
				"cartas da mercadoria em demanda são descartadas e substituídas");

		ObjetoJson publicaJ1 = partida.visaoPublicaPara("J1").paraJson();
		ObjetoJson publicaJ2 = partida.visaoPublicaPara("J2").paraJson();
		assertEquals(publicaJ1, publicaJ2, "visão pública idêntica para todos");
		for (String segredo : List.of("CARGA-05", "CARGA-06", "CARGA-07", "CARGA-08", "CARGA-09", "CARGA-10")) {
			assertFalse(publicaJ1.toString().contains(segredo), "visão pública vazou oferta: " + segredo);
		}
		ObjetoJson privadaJ1 = partida.visaoPrivadaPara("J1").paraJson();
		ObjetoJson privadaJ2 = partida.visaoPrivadaPara("J2").paraJson();
		assertTrue(privadaJ1.getObject("porto").flatMap(porto -> porto.getBoolean("compraEmAndamento"))
				.orElse(false));
		assertEquals(6, privadaJ1.getObject("porto").flatMap(porto -> porto.getArray("oferta"))
				.map(ListaJson::size).orElse(0));
		assertTrue(privadaJ1.toString().contains("CARGA-05"));
		assertFalse(privadaJ2.toString().contains("CARGA-05"), "visão privada alheia não recebe a oferta");
		assertFalse(privadaJ2.toString().contains("compraEmAndamento"));
		assertTrue(partida.visaoPara("J1").toString().contains("CARGA-05"));
		assertFalse(partida.visaoPara("J2").toString().contains("CARGA-05"));

		RegraJogoException durante = recusar(partida, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_RECRUTAR)
				.build());
		assertEquals(RegraJogoException.ATIVIDADE_EM_ANDAMENTO, durante.codigo());
	}

	@Test
	void precoDaCompraPadraoUsaQuantidadeComprada() {
		Partida oferta = FixtureFase07.partida();
		posicionarEm(oferta, "J1", "P05");
		assertEquals(InterpretacaoPrecoCompra.COMPRA, oferta.interpretacaoPrecoCompra(),
				"COMPRA é o padrão: o desconto usa a quantidade escolhida");
		definir(oferta, "J1", List.of(), 100);
		assertTrue(enviar(oferta, "J1", abrirCompra()).aplicado());
		Partida.ResultadoComando compraOferta = enviar(oferta, "J1", selecionarCompra("CARGA-05"));
		assertEquals(3, compraOferta.resultado().getNumber("totalOuros").orElseThrow().intValue(),
				"COMPRA padrão: comprar 1 carta custa 3 ouros");
		assertEquals(97, oferta.ouro("J1"));

		Partida compra = FixtureFase07.partida();
		posicionarEm(compra, "J1", "P05");
		compra.definirInterpretacaoPrecoCompra(InterpretacaoPrecoCompra.COMPRA);
		definir(compra, "J1", List.of(), 100);
		assertTrue(enviar(compra, "J1", abrirCompra()).aplicado());
		Partida.ResultadoComando compraUma = enviar(compra, "J1", selecionarCompra("CARGA-05"));
		assertEquals(3, compraUma.resultado().getNumber("totalOuros").orElseThrow().intValue(),
				"COMPRA: comprar 1 de uma oferta de 3 → 3 ouros");
		assertEquals(97, compra.ouro("J1"));
	}

	@Test
	void tabelaDePrecosTresDoisUmFuncionaPorQuantidadeComprada() {
		Partida oferta = FixtureFase07.partida();
		posicionarEm(oferta, "J1", "P05");
		definir(oferta, "J1", List.of(), 100);
		assertTrue(enviar(oferta, "J1", abrirCompra()).aplicado());
		// Compra padrão: uma carta custa 3 ouros, independentemente da quantidade na oferta.
		Partida.ResultadoComando cafe = enviar(oferta, "J1", selecionarCompra("CARGA-08"));
		assertEquals(3, cafe.resultado().getNumber("totalOuros").orElseThrow().intValue());
		assertEquals(97, oferta.ouro("J1"));

		Partida cacau = FixtureFase07.partida();
		posicionarEm(cacau, "J1", "P05");
		definir(cacau, "J1", List.of(), 100);
		assertTrue(enviar(cacau, "J1", abrirCompra()).aplicado());
		Partida.ResultadoComando uma = enviar(cacau, "J1", selecionarCompra("CARGA-10"));
		assertEquals(3, uma.resultado().getNumber("totalOuros").orElseThrow().intValue());

		Partida compra = FixtureFase07.partida();
		posicionarEm(compra, "J1", "P05");
		compra.definirInterpretacaoPrecoCompra(InterpretacaoPrecoCompra.COMPRA);
		definir(compra, "J1", List.of(), 100);
		assertTrue(enviar(compra, "J1", abrirCompra()).aplicado());
		Partida.ResultadoComando duas = enviar(compra, "J1", selecionarCompra("CARGA-05", "CARGA-06"));
		assertEquals(4, duas.resultado().getNumber("totalOuros").orElseThrow().intValue(),
				"COMPRA: 2 cartas × 2 ouros");
		assertEquals(96, compra.ouro("J1"));

		Preparacao preparacaoTres = new Preparacao(FixtureFase07.catalogoTeste(), List.of("J1", "J2"),
				new FixtureFase07.AleatoriedadeNeutra());
		preparacaoTres.escolherNavio("J1", TipoNavio.CARAVELA);
		preparacaoTres.escolherNavio("J2", TipoNavio.ESCUNA);
		Partida tres = new Partida("M-07", List.of("J1", "J2"), preparacaoTres,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		posicionarEm(tres, "J1", "P05");
		tres.definirInterpretacaoPrecoCompra(InterpretacaoPrecoCompra.COMPRA);
		definir(tres, "J1", List.of(), 100);
		assertTrue(enviar(tres, "J1", abrirCompra()).aplicado());
		Partida.ResultadoComando compraTres = enviar(tres, "J1",
				selecionarCompra("CARGA-05", "CARGA-06", "CARGA-07"));
		assertEquals(3, compraTres.resultado().getNumber("totalOuros").orElseThrow().intValue(),
				"COMPRA: 3 cartas × 1 ouro");
		assertEquals(97, tres.ouro("J1"));
	}

	@Test
	void compraComOuroInsuficienteERecusadaSemAlterarEstado() {
		Partida partida = FixtureFase07.partida();
		posicionarEm(partida, "J1", "P05");
		partida.definirInterpretacaoPrecoCompra(InterpretacaoPrecoCompra.COMPRA);
		definir(partida, "J1", List.of(), 2);
		assertTrue(enviar(partida, "J1", abrirCompra()).aplicado());

		RegraJogoException semOuro = recusar(partida, "J1", selecionarCompra("CARGA-05"));
		assertEquals(RegraJogoException.OURO_INSUFICIENTE, semOuro.codigo());
		assertEquals(2, partida.ouro("J1"));
		assertTrue(partida.carga("J1").isEmpty());
		assertTrue(partida.acaoPortoAtual().compraEmAndamento(), "consulta permanece aberta para nova escolha");

		assertTrue(enviar(partida, "J1", selecionarCompra()).aplicado(),
				"descartar toda a oferta conclui a atividade sem custo");
		assertFalse(partida.acaoPortoAtual().compraEmAndamento());
		assertEquals(2, partida.ouro("J1"));
	}

	@Test
	void compraNoMesmoPortoEmTurnosConsecutivosConsultaTresCartas() {
		Partida partida = FixtureFase07.partida();
		definir(partida, "J1", List.of(), 100);
		assertTrue(enviar(partida, "J1", abrirCompra()).aplicado());
		assertTrue(enviar(partida, "J1", selecionarCompra("CARGA-05")).aplicado());
		assertTrue(enviar(partida, "J1", ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build())
				.aplicado());
		assertTrue(enviar(partida, "J2", ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build())
				.aplicado());
		assertEquals("J1", partida.jogadorAtivo());
		assertEquals(PosicaoNavio.emPorto("Z01", "P01"), partida.posicaoNavio("J1"));

		Partida.ResultadoComando segunda = enviar(partida, "J1", abrirCompra());
		assertTrue(segunda.aplicado());
		assertEquals(3, totalOferta(segunda.resultado()),
				"turno subsequente no mesmo porto consulta apenas três cartas");
		assertEquals(3, segunda.resultado().getNumber("tamanhoOferta").orElseThrow().intValue());
	}

	@Test
	void compraNaoPodeExcederCapacidadeDeCargaDoNavio() {
		Partida partida = FixtureFase07.partida();
		definir(partida, "J1", List.of(), 100);
		assertTrue(enviar(partida, "J1", abrirCompra()).aplicado());

		RegraJogoException excedeu = recusar(partida, "J1",
				selecionarCompra("CARGA-05", "CARGA-06", "CARGA-07"));
		assertEquals(RegraJogoException.COMPRA_INVALIDA, excedeu.codigo());
		assertEquals(100, partida.ouro("J1"), "compra recusada não cobra ouro");
		assertTrue(partida.carga("J1").isEmpty(), "compra recusada não embarca carga");
		assertTrue(partida.acaoPortoAtual().compraEmAndamento(),
				"consulta permanece aberta para nova escolha dentro da capacidade");

		assertTrue(enviar(partida, "J1", selecionarCompra("CARGA-05", "CARGA-06")).aplicado());
		assertEquals(2, partida.carga("J1").size(), "compra respeita a capacidade de 2 da escuna");

		Partida cheia = FixtureFase07.partida();
		definir(cheia, "J1", List.of("CARGA-05", "CARGA-06"), 100);
		assertTrue(enviar(cheia, "J1", abrirCompra()).aplicado());
		RegraJogoException semEspaco = recusar(cheia, "J1", selecionarCompra("CARGA-07"));
		assertEquals(RegraJogoException.COMPRA_INVALIDA, semEspaco.codigo(),
				"mesmo uma carta extra é recusada com o porão cheio");
	}

	@Test
	void cargaExcedenteAoSairDoPortoContinuaSendoDescartada() {
		Partida partida = FixtureFase07.partida();
		definir(partida, "J1", List.of("CARGA-05", "CARGA-06", "CARGA-07"), 100);

		Partida.ResultadoComando saida = enviar(partida, "J1", mover("Z01", ""));
		assertTrue(saida.aplicado());
		assertEquals(2, partida.carga("J1").size(), "ao sair do porto o excedente é descartado");
		assertEquals(1, saida.resultado().getNumber("cargaDescartada").orElseThrow().intValue());
		assertEquals(PosicaoNavio.noMar("Z01"), partida.posicaoNavio("J1"));
	}

	@Test
	void descarteDeCargaReembaralhaQuandoOBaralhoAcaba() {
		Preparacao preparacao = FixtureFase07.preparacaoRevelada();
		List<Carta> todas = new ArrayList<>();
		Optional<Carta> carta;
		while ((carta = preparacao.comprarCartaCarga()).isPresent()) {
			todas.add(carta.get());
		}
		assertEquals(64, todas.size());
		assertTrue(preparacao.comprarCartaCarga().isEmpty(), "sem baralho nem descarte");

		Carta primeira = todas.get(0);
		Carta segunda = todas.get(1);
		preparacao.descartarCartaCarga(primeira);
		preparacao.descartarCartaCarga(segunda);
		assertEquals(2, preparacao.cargaNoDescarte());
		assertEquals(primeira.id(), preparacao.comprarCartaCarga().orElseThrow().id(),
				"descarte embaralhado forma o novo baralho");
		assertEquals(segunda.id(), preparacao.comprarCartaCarga().orElseThrow().id());
		assertTrue(preparacao.comprarCartaCarga().isEmpty());
	}

	@Test
	void esgotamentoDaReservaDeDemandaRemoveADemandaDoPorto() {
		Preparacao preparacao = FixtureFase07.preparacaoRevelada();
		assertEquals(8, preparacao.demandasReserva().size());
		for (int i = 0; i < 8; i++) {
			assertTrue(preparacao.trocarDemandaDoPorto("P01").isPresent());
		}
		assertTrue(preparacao.demandasReserva().isEmpty());
		assertTrue(preparacao.trocarDemandaDoPorto("P01").isEmpty());
		assertFalse(preparacao.demandaPorPorto().containsKey("P01"));
		assertEquals(9, preparacao.demandasNoDescarte());
	}
}
