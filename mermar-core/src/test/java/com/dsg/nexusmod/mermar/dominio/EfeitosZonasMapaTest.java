package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/**
 * Cobre as habilidades provisórias das zonas do mapa oficial: cada zona deve
 * aplicar seu efeito no estado da partida quando o jogador está nela.
 */
class EfeitosZonasMapaTest {

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static RegraJogoException recusar(Partida partida, String jogador, ObjetoJson comando) {
		return assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando));
	}

	private static ObjetoJson passar() {
		return ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build();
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

	private static ObjetoJson atividade(String atividade) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", atividade)
				.build();
	}

	private static ObjetoJson vender(String... ids) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
				.put("cargas", ListaJson.ofStrings(List.of(ids)))
				.build();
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

	private static ObjetoJson rerrolarCompra() {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
				.put("rerrolar", true)
				.build();
	}

	private static ObjetoJson estaleiro(String servico) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", servico)
				.build();
	}

	private static ObjetoJson reparar(String local, Integer pontos) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_REPARAR)
				.put("local", local);
		if (pontos != null) {
			builder.put("pontos", BigDecimal.valueOf(pontos));
		}
		return builder.build();
	}

	private static ObjetoJson comprarNavio(TipoNavio tipo) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_COMPRAR_NAVIO)
				.put("navio", tipo.name())
				.build();
	}

	private static ObjetoJson comprarArma(String id) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_ARMA_ESPECIAL)
				.put("operacao", "COMPRAR")
				.put("arma", id)
				.build();
	}

	private static ObjetoJson recrutar() {
		return atividade(AcaoPorto.ATIVIDADE_RECRUTAR);
	}

	private static ObjetoJson rastrear(String alvo) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_RASTREAR)
				.put("alvo", alvo)
				.build();
	}

	private static ObjetoJson enterrar(int quantidade) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ENTERRAR_OURO)
				.put("quantidade", BigDecimal.valueOf(quantidade))
				.build();
	}

	private static void definir(Partida partida, String jogador, ObjetoJson estado) {
		partida.definirEstadoPrivado(jogador, estado);
	}

	private static ObjetoJson estado(Integer ouro, List<String> cargas) {
		ObjetoJson.Builder builder = ObjetoJson.builder();
		if (ouro != null) {
			builder.put("ouro", BigDecimal.valueOf(ouro));
		}
		if (cargas != null) {
			builder.put("carga", ListaJson.ofStrings(cargas));
		}
		return builder.build();
	}

	private static void posicionarNoPorto(Partida partida, String jogador, String porto) {
		partida.registrarMovimento(jogador, partida.preparacao().zonaDoPorto(porto), porto);
	}

	private static void posicionarNoMar(Partida partida, String jogador, String zona) {
		partida.registrarMovimento(jogador, zona, "");
	}

	private static void resolver(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertTrue(enviar(partida, decisao.jogadorId(), ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build()).aplicado());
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

	private static Npc naval(String id, Nacao nacao, String zona, int rastrear) {
		return new Npc(id, "Capitão " + id, CategoriaNpc.NAVAL, nacao, TipoNavio.FRAGATA,
				new Pericias(2, rastrear, 2, 0), zona, false);
	}

	private static Npc pirata(String id, String zona) {
		return new Npc(id, "Capitão " + id, CategoriaNpc.PIRATA, Nacao.DESCONHECIDA, TipoNavio.ESCUNA,
				new Pericias(2, 2, 2, 0), zona, false);
	}

	@Test
	void zona01NassauCobraPrecoInicial2EExigeDoisSucessosRastrear() {
		Partida venda = FixtureFase07.partida();
		definir(venda, "J1", estado(10, List.of("CARGA-05")));
		Partida.ResultadoComando vendaResultado = enviar(venda, "J1", vender("CARGA-05"));
		assertTrue(vendaResultado.aplicado());
		assertEquals(2, vendaResultado.resultado().getNumber("totalOuros").orElseThrow().intValue(),
				"Nassau fixa o preço inicial de venda em 2 ouros");
		assertEquals(12, venda.ouro("J1"));

		Partida compra = FixtureFase07.partida();
		definir(compra, "J1", estado(100, List.of()));
		assertTrue(enviar(compra, "J1", abrirCompra()).aplicado());
		Partida.ResultadoComando compraResultado = enviar(compra, "J1", selecionarCompra("CARGA-10"));
		assertEquals(2, compraResultado.resultado().getNumber("totalOuros").orElseThrow().intValue(),
				"Nassau fixa o preço inicial de compra em 2 ouros");

		Partida umSucesso = FixtureFase10.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1),
				FixtureFase10.EVENTO_NEUTRO);
		umSucesso.rodada();
		umSucesso.definirRecompensa("J1", Nacao.INGLATERRA, 1);
		umSucesso.inserirNpc(naval("NPC-EN", Nacao.INGLATERRA, "Z01", 1));
		assertTrue(enviar(umSucesso, "J1", mover("Z01", "")).aplicado());
		assertTrue(umSucesso.encontrosNpc().isEmpty(),
				"com um sucesso em Rastrear o navio naval não encontra o jogador em Nassau");

		Partida doisSucessos = FixtureFase10.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_2),
				FixtureFase10.EVENTO_NEUTRO);
		doisSucessos.rodada();
		doisSucessos.definirRecompensa("J1", Nacao.INGLATERRA, 1);
		doisSucessos.inserirNpc(naval("NPC-EN", Nacao.INGLATERRA, "Z01", 2));
		assertTrue(enviar(doisSucessos, "J1", mover("Z01", "")).aplicado());
		assertEquals(1, doisSucessos.encontrosNpc().size(),
				"com dois sucessos em Rastrear o navio naval encontra o jogador em Nassau");
	}

	@Test
	void zona02HavanaVendeDemandaPor7EPuxaQuartaCartaContraMercadorEspanhol() {
		Partida venda = FixtureFase07.partida();
		posicionarNoPorto(venda, "J1", "P02");
		definir(venda, "J1", estado(0, List.of("CARGA-05")));
		Partida.ResultadoComando resultadoVenda = enviar(venda, "J1", vender("CARGA-05"));
		assertEquals(7, resultadoVenda.resultado().getNumber("totalOuros").orElseThrow().intValue(),
				"não-pirata vende mercadoria em demanda por 7 ouros em Havana");
		assertEquals(7, venda.ouro("J1"));

		Partida ataque = FixtureFase09.partidaComFichasPorZona(
				Dado.comSorteio(() -> FaceDado.SUCESSO_1),
				FixtureFase09.CargaTeste.simples(4), FixtureFase09.CargaTeste.simples(4),
				FixtureFase09.CargaTeste.simples(4), FixtureFase09.CargaTeste.comFuga(0, 0, 1, 0, 0));
		posicionarNoMar(ataque, "J1", "Z02");
		ataque.tabuleiro().definirNacaoPorto("P02", Nacao.ESPANHA);
		ataque.tabuleiro().definirNacaoZona("Z02", Nacao.ESPANHA);
		assertTrue(enviar(ataque, "J1", rastrear("MERCADOR-Z02")).aplicado());
		resolver(ataque, Partida.OPCAO_ATACAR_MERCANTE);
		ObjetoJson ataqueJson = ataque.visaoPublicaPara("J2").paraJson()
				.getObject("ataqueMercante").orElseThrow();
		assertEquals(4, ataqueJson.getArray("cartas").orElseThrow().size(),
				"ataque contra mercador espanhol em Havana revela a quarta carta de carga");
	}

	@Test
	void zona03OldProvidenceDaArmaPor1EReparoGratisComRecompensaEspanhola() {
		Partida arma = FixtureFase07.partida();
		posicionarNoPorto(arma, "J1", "P03");
		definir(arma, "J1", estado(10, List.of()));
		arma.adicionarRecompensa("J1", Nacao.ESPANHA, 1, "teste-zona");
		Partida.ResultadoComando compra = enviar(arma, "J1", comprarArma("ARMA-01"));
		assertTrue(compra.aplicado());
		assertEquals(1, compra.resultado().getNumber("custo").orElseThrow().intValue());
		assertEquals(9, arma.ouro("J1"));

		Partida reparo = FixtureFase07.partida();
		posicionarNoPorto(reparo, "J1", "P03");
		reparo.adicionarRecompensa("J1", Nacao.ESPANHA, 1, "teste-zona");
		definir(reparo, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.ZERO)
				.put("danos", ObjetoJson.builder().put("casco", BigDecimal.ONE).build())
				.build());
		Partida.ResultadoComando reparado = enviar(reparo, "J1", reparar("CASCO", 1));
		assertTrue(reparado.aplicado());
		assertEquals(0, reparado.resultado().getNumber("custo").orElseThrow().intValue());
		assertEquals(0, reparo.dano("J1", LocalImpacto.CASCO));
		assertEquals(0, reparo.ouro("J1"));
	}

	@Test
	void zona04TortugaIgnoraTempestadeEEscondePiratasDaMarinhaFrancesa() {
		String tempestade = FixtureFase10.evento("EV-TEMP-Z04", EfeitoCarta.TEMPESTADE,
				"momento=\"DURANTE_TURNOS\"", FixtureFase10.parametro("intensidade", "3"));
		Partida tempestadePartida = FixtureFase10.partida(
				Dado.comSorteio(() -> FaceDado.SUCESSO_1), FixtureFase10.EVENTO_NEUTRO, tempestade);
		posicionarNoMar(tempestadePartida, "J1", "Z04");
		assertTrue(enviar(tempestadePartida, "J1", passar()).aplicado());
		assertTrue(enviar(tempestadePartida, "J2", passar()).aplicado());
		assertEquals(2, tempestadePartida.rodada());
		assertEquals(3, tempestadePartida.acoesRestantes(),
				"Tortuga ignora a redução de ação da tempestade");
		assertTrue(enviar(tempestadePartida, "J1", passar()).aplicado());
		int danoTotal = 0;
		for (LocalImpacto local : LocalImpacto.values()) {
			danoTotal += tempestadePartida.dano("J1", local);
		}
		assertEquals(0, danoTotal, "Tortuga ignora os impactos da tempestade");

		Partida pirata = FixtureFase10.partida(FixtureFase10.EVENTO_NEUTRO);
		pirata.rodada();
		posicionarNoMar(pirata, "J1", "Z04");
		pirata.adicionarRecompensa("J1", Nacao.ESPANHA, 1, "teste-zona");
		pirata.inserirNpc(naval("NPC-FR", Nacao.FRANCA, "Z04", 2));
		assertFalse(pirata.alvosEmPrioridade("NPC-FR").contains("J1"),
				"pirata sem recompensa francesa é invisível para navio naval francês em Tortuga");
		pirata.adicionarRecompensa("J1", Nacao.FRANCA, 1, "teste-zona");
		assertTrue(pirata.alvosEmPrioridade("NPC-FR").contains("J1"),
				"recompensa francesa torna o pirata visível");

		Partida rastreio = FixtureFase10.partidaCom4Jogadores(
				Dado.comSorteio(() -> FaceDado.SUCESSO_1), FixtureFase10.EVENTO_NEUTRO);
		posicionarNoMar(rastreio, "J3", "Z04");
		rastreio.inserirNpc(pirata("NPC-PI", "Z04"));
		assertTrue(rastreio.alvosEmPrioridade("NPC-PI").contains("J3"));
		assertTrue(enviar(rastreio, "J1", passar()).aplicado());
		assertTrue(enviar(rastreio, "J2", passar()).aplicado());
		assertEquals("J3", rastreio.jogadorAtivo());
		assertTrue(rastreio.testesPericia().stream()
				.noneMatch(teste -> teste.jogadorId().equals("NPC:NPC-PI")),
				"pirata NPC não rastreia capitão francês em Tortuga");
		assertTrue(rastreio.encontrosNpc().isEmpty());
	}

	@Test
	void zona05PetiteGoaveBloqueiaPiratasEMercadoresRecrutamEReparamGratis() {
		Partida pirata = FixtureFase07.partida();
		posicionarNoPorto(pirata, "J1", "P05");
		pirata.adicionarRecompensa("J1", Nacao.ESPANHA, 1, "teste-zona");
		definir(pirata, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.TEN)
				.put("tripulacaoAtual", BigDecimal.ZERO)
				.put("danos", ObjetoJson.builder().put("casco", BigDecimal.ONE).build())
				.build());
		assertEquals(RegraJogoException.ACAO_PORTO_INVALIDA,
				recusar(pirata, "J1", recrutar()).codigo());
		assertEquals(RegraJogoException.REPARO_INVALIDO,
				recusar(pirata, "J1", reparar("CASCO", 1)).codigo());

		Partida recrutamento = FixtureFase07.partida(Dado.comResultadosFixos(FaceDado.UM, FaceDado.DOIS));
		posicionarNoPorto(recrutamento, "J1", "P05");
		definir(recrutamento, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.ZERO)
				.put("tripulacaoAtual", BigDecimal.ZERO)
				.build());
		Partida.ResultadoComando recrutou = enviar(recrutamento, "J1", recrutar());
		assertTrue(recrutou.aplicado());
		assertEquals(2, recrutou.resultado().getNumber("contratados").orElseThrow().intValue());
		assertEquals(0, recrutou.resultado().getNumber("custo").orElseThrow().intValue());
		assertEquals(0, recrutamento.ouro("J1"));

		Partida reparo = FixtureFase07.partida();
		posicionarNoPorto(reparo, "J1", "P05");
		definir(reparo, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.ZERO)
				.put("danos", ObjetoJson.builder().put("casco", BigDecimal.ONE).build())
				.build());
		Partida.ResultadoComando reparado = enviar(reparo, "J1", reparar("CASCO", 1));
		assertTrue(reparado.aplicado());
		assertEquals(0, reparado.resultado().getNumber("custo").orElseThrow().intValue());
		assertEquals(0, reparo.dano("J1", LocalImpacto.CASCO));
	}

	@Test
	void zona06BasseTerreMarinhaFrancesaRerrolaRastrear() {
		Partida partida = FixtureFase10.partida(
				Dado.comResultadosFixos(FaceDado.UM, FaceDado.SUCESSO_1), FixtureFase10.EVENTO_NEUTRO);
		posicionarNoMar(partida, "J1", "Z06");
		partida.definirRecompensa("J1", Nacao.FRANCA, 1);
		partida.inserirNpc(naval("NPC-FR", Nacao.FRANCA, "Z06", 1));
		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertTrue(enviar(partida, "J2", passar()).aplicado());
		assertEquals(1, partida.encontrosNpc().size());
		assertEquals(2, partida.testesPericia().stream()
				.filter(teste -> teste.jogadorId().equals("NPC:NPC-FR")).count(),
				"a marinha francesa rerrola uma vez o teste de Rastrear em Basse-Terre");
	}

	@Test
	void zona07SantoDomingoPermiteRerrolarOfertaPor1OuroUmaVez() {
		Partida partida = FixtureFase07.partida();
		posicionarNoPorto(partida, "J1", "P07");
		definir(partida, "J1", estado(10, List.of()));
		assertTrue(enviar(partida, "J1", abrirCompra()).aplicado());
		Partida.ResultadoComando rerolada = enviar(partida, "J1", rerrolarCompra());
		assertTrue(rerolada.aplicado());
		assertTrue(rerolada.resultado().getBoolean("rerolada").orElse(false));
		assertEquals(1, rerolada.resultado().getNumber("custoRerrolar").orElseThrow().intValue());
		assertEquals(9, partida.ouro("J1"));
		assertEquals(6, rerolada.resultado().getNumber("tamanhoOferta").orElseThrow().intValue());
		assertEquals(RegraJogoException.COMPRA_INVALIDA,
				recusar(partida, "J1", rerrolarCompra()).codigo());
	}

	@Test
	void zona08SanJuanDaBonusDe3OurosAoAtacarMercadorEspanhol() {
		Partida partida = FixtureFase09.partidaComFichasPorZona(
				Dado.comSorteio(() -> FaceDado.SUCESSO_1),
				FixtureFase09.CargaTeste.simples(4), FixtureFase09.CargaTeste.simples(4),
				FixtureFase09.CargaTeste.simples(4));
		posicionarNoMar(partida, "J1", "Z08");
		partida.tabuleiro().definirNacaoPorto("P08", Nacao.ESPANHA);
		partida.tabuleiro().definirNacaoZona("Z08", Nacao.ESPANHA);
		assertTrue(enviar(partida, "J1", rastrear("MERCADOR-Z08")).aplicado());
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);
		if (partida.decisaoPendente() != null
				&& partida.decisaoPendente().id().startsWith("MERCANTE_CARGA_")) {
			resolver(partida, Partida.OPCAO_PARAR);
		}
		assertEquals(25, partida.ouro("J1"), "10 iniciais + 12 de saque + 3 da zona Z08");
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "ATAQUE_MERCANTE".equals(evento.acao())
						&& evento.detalhePublico().contains("bônus da zona Z08 +3 ouros")));
	}

	@Test
	void zona09PortRoyalPirataRecrutaSemCusto() {
		Partida partida = FixtureFase07.partida(Dado.comResultadosFixos(FaceDado.UM, FaceDado.DOIS));
		posicionarNoPorto(partida, "J1", "P09");
		partida.adicionarRecompensa("J1", Nacao.ESPANHA, 1, "teste-zona");
		definir(partida, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.ZERO)
				.put("tripulacaoAtual", BigDecimal.ZERO)
				.build());
		Partida.ResultadoComando resultado = enviar(partida, "J1", recrutar());
		assertTrue(resultado.aplicado());
		assertFalse(resultado.resultado().getBoolean("sucesso").orElse(true));
		assertEquals(2, resultado.resultado().getNumber("contratados").orElseThrow().intValue());
		assertEquals(0, resultado.resultado().getNumber("custo").orElseThrow().intValue());
		assertEquals(0, partida.ouro("J1"));
		assertEquals("Z09", resultado.resultado().getString("efeitoZona").orElse(""));
	}

	@Test
	void zona10CartagenaDaDescontoNaCompraDe3EDispensaEspiarMercadorEspanhol() {
		// Caravela tem capacidade de carga suficiente para 3 mercadorias.
		Preparacao preparacao = new Preparacao(FixtureFase07.catalogoTeste(), List.of("J1", "J2"),
				new FixtureFase07.AleatoriedadeNeutra());
		preparacao.escolherNavio("J1", TipoNavio.CARAVELA);
		preparacao.escolherNavio("J2", TipoNavio.ESCUNA);
		Partida compra = new Partida("M-10-Z10", List.of("J1", "J2"), preparacao,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		posicionarNoPorto(compra, "J1", "P10");
		definir(compra, "J1", estado(100, List.of()));
		Partida.ResultadoComando consulta = enviar(compra, "J1", abrirCompra());
		List<String> ids = idsOferta(consulta.resultado()).stream().limit(3).toList();
		assertEquals(3, ids.size());
		Partida.ResultadoComando resultado = enviar(compra, "J1",
				selecionarCompra(ids.toArray(String[]::new)));
		int soma = 0;
		int maior = 0;
		for (ValorJson valor : resultado.resultado().getArray("cargasCompradas").orElseThrow().values()) {
			int preco = ((ObjetoJson) valor).getNumber("precoUnitario").orElseThrow().intValue();
			soma += preco;
			maior = Math.max(maior, preco);
		}
		assertEquals(soma - maior, resultado.resultado().getNumber("totalOuros").orElseThrow().intValue(),
				"a compra de 3 mercadorias concede a mais cara gratuitamente");
		assertEquals(maior, resultado.resultado().getNumber("descontoZona").orElseThrow().intValue());
		assertEquals("Z10", resultado.resultado().getString("efeitoZona").orElse(""));

		Partida espiar = FixtureFase09.partida(
				Dado.comResultadosFixos(FaceDado.UM, FaceDado.DOIS),
				FixtureFase09.CargaTeste.simples(4), FixtureFase09.CargaTeste.simples(4),
				FixtureFase09.CargaTeste.simples(4));
		posicionarNoMar(espiar, "J1", "Z10");
		espiar.tabuleiro().definirNacaoZona("Z10", Nacao.ESPANHA);
		Partida.ResultadoComando rastreio = enviar(espiar, "J1", rastrear("MERCADOR-Z10"));
		assertTrue(rastreio.aplicado());
		assertTrue(rastreio.resultado().getBoolean("espiarDispensado").orElse(false));
		assertTrue(rastreio.resultado().getBoolean("sucesso").orElse(false));
		assertEquals("Z10", rastreio.resultado().getString("efeitoZona").orElse(""));
	}

	@Test
	void zona11CaracasPuxaOitoCartasDeCarga() {
		Partida partida = FixtureFase07.partida();
		posicionarNoPorto(partida, "J1", "P11");
		definir(partida, "J1", estado(10, List.of()));
		Partida.ResultadoComando consulta = enviar(partida, "J1", abrirCompra());
		assertEquals(8, consulta.resultado().getNumber("tamanhoOferta").orElseThrow().intValue());
	}

	@Test
	void zona12CuracaoDaRumorGratisEFragataGaleaoPor30() {
		Partida rumor = FixtureFase08.partida();
		posicionarNoPorto(rumor, "J1", "P12");
		assertTrue(enviar(rumor, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR)).aplicado());
		assertEquals(10, rumor.ouro("J1"), "rumor em Curaçao não custa ouro");
		assertTrue(rumor.rumorDe("J1").isPresent());

		Partida navio = FixtureFase07.partida();
		posicionarNoPorto(navio, "J1", "P12");
		definir(navio, "J1", estado(50, List.of()));
		Partida.ResultadoComando compra = enviar(navio, "J1", comprarNavio(TipoNavio.FRAGATA));
		assertTrue(compra.aplicado());
		assertEquals(30, compra.resultado().getNumber("valorCompra").orElseThrow().intValue());
		assertEquals(25, navio.ouro("J1"));
		assertEquals("Z12", compra.resultado().getString("efeitoZona").orElse(""));

		Partida galeao = FixtureFase07.partida();
		posicionarNoPorto(galeao, "J1", "P12");
		definir(galeao, "J1", estado(50, List.of()));
		Partida.ResultadoComando compraGaleao = enviar(galeao, "J1", comprarNavio(TipoNavio.GALEAO));
		assertTrue(compraGaleao.aplicado());
		assertEquals(30, compraGaleao.resultado().getNumber("valorCompra").orElseThrow().intValue());
	}

	@Test
	void zona13StMaartenPuxa7Ou8CartasEEscondeOuroComTaxa5() {
		Partida naoHolandes = FixtureFase07.partida();
		posicionarNoPorto(naoHolandes, "J1", "P13");
		definir(naoHolandes, "J1", estado(10, List.of()));
		assertEquals(7, enviar(naoHolandes, "J1", abrirCompra()).resultado()
				.getNumber("tamanhoOferta").orElseThrow().intValue());

		Partida holandes = FixtureFase10.partidaCom4Jogadores(
				Dado.comSorteio(() -> FaceDado.SUCESSO_1), FixtureFase10.EVENTO_NEUTRO);
		assertEquals(Nacao.HOLANDA, holandes.preparacao().capitao("J4").nacionalidade());
		posicionarNoPorto(holandes, "J4", "P13");
		assertTrue(enviar(holandes, "J1", passar()).aplicado());
		assertTrue(enviar(holandes, "J2", passar()).aplicado());
		assertTrue(enviar(holandes, "J3", passar()).aplicado());
		assertEquals("J4", holandes.jogadorAtivo());
		assertEquals(8, enviar(holandes, "J4", abrirCompra()).resultado()
				.getNumber("tamanhoOferta").orElseThrow().intValue());

		Partida esconder = FixtureFase07.partida();
		posicionarNoPorto(esconder, "J1", "P13");
		definir(esconder, "J1", estado(20, List.of()));
		Partida.ResultadoComando enterro = enviar(esconder, "J1", enterrar(10));
		assertTrue(enterro.aplicado());
		assertEquals(10, esconder.ouroEnterrado("J1"));
		assertEquals(5, esconder.ouro("J1"), "20 - 10 enterrados - 5 de taxa de St. Maarten");
		assertEquals(5, enterro.resultado().getNumber("taxaZona").orElseThrow().intValue());
		assertEquals("Z13", enterro.resultado().getString("efeitoZona").orElse(""));
	}

	@Test
	void zona14BridgetownDanaCascoDeFragataQueFalhaEmNavegacao() {
		Partida partida = FixtureFase07.partida(Dado.comResultadosFixos(
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES));
		partida.preparacao().substituirNavio("J1",
				NaviosIniciais.criarDoTipo("NAVIO-J1", TipoNavio.FRAGATA, partida.preparacao().catalogo()));
		posicionarNoMar(partida, "J1", "Z14");
		Partida.ResultadoComando movimento = enviar(partida, "J1", mover("Z14", "P14"));
		assertTrue(movimento.aplicado());
		assertEquals(1, partida.dano("J1", LocalImpacto.CASCO));
		assertTrue(movimento.resultado().getBoolean("danoCasco").orElse(false));
		assertEquals("Z14", movimento.resultado().getString("efeitoZona").orElse(""));

		Partida comSucesso = FixtureFase07.partida(
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		comSucesso.preparacao().substituirNavio("J1", NaviosIniciais.criarDoTipo(
				"NAVIO-J1", TipoNavio.FRAGATA, comSucesso.preparacao().catalogo()));
		posicionarNoMar(comSucesso, "J1", "Z14");
		Partida.ResultadoComando movimentoComSucesso = enviar(comSucesso, "J1", mover("Z14", "P14"));
		assertTrue(movimentoComSucesso.aplicado());
		assertEquals(0, comSucesso.dano("J1", LocalImpacto.CASCO),
				"sucesso em Navegação evita o dano de Bridgetown");
	}

	@Test
	void zona15StJohnCobra1PorModificacaoETransfereModificacoesAoComprarNavio() {
		Partida modificacao = FixtureFase07.partida();
		posicionarNoPorto(modificacao, "J1", "P15");
		definir(modificacao, "J1", estado(10, List.of()));
		Partida.ResultadoComando comprou = enviar(modificacao, "J1", estaleiro(AcaoPorto.SERVICO_MODIFICACAO));
		assertTrue(comprou.aplicado());
		assertEquals(1, comprou.resultado().getNumber("custo").orElseThrow().intValue());
		assertEquals(9, modificacao.ouro("J1"));
		assertEquals("Z15", comprou.resultado().getString("efeitoZona").orElse(""));

		Partida transferencia = FixtureFase07.partida();
		posicionarNoPorto(transferencia, "J1", "P15");
		definir(transferencia, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(100))
				.put("modificacoes", ListaJson.ofStrings(List.of("PORAO_ESTENDIDO")))
				.build());
		Partida.ResultadoComando navio = enviar(transferencia, "J1", comprarNavio(TipoNavio.CARAVELA));
		assertTrue(navio.aplicado());
		assertEquals(1, navio.resultado().getNumber("custoTransferenciaModificacoes")
				.orElseThrow().intValue());
		assertEquals(1, navio.resultado().getNumber("modificacoesTransferidas").orElseThrow().intValue());
		assertEquals("Z15", navio.resultado().getString("efeitoZona").orElse(""));
		assertTrue(transferencia.modificacoes("J1").contains(TipoModificacao.PORAO_ESTENDIDO));
		assertEquals(TipoNavio.CARAVELA, transferencia.preparacao().navio("J1").tipo());
		assertEquals(100 - navio.resultado().getNumber("custoLiquido").orElseThrow().intValue(),
				transferencia.ouro("J1"));
	}

	@Test
	void zona16TrinidadTornaCapitaesInvisiveisParaNaviosNavais() {
		Partida partida = FixtureFase10.partida(FixtureFase10.EVENTO_NEUTRO);
		partida.rodada();
		partida.adicionarRecompensa("J1", Nacao.ESPANHA, 1, "teste-zona");
		partida.inserirNpc(naval("NPC-ES", Nacao.ESPANHA, "Z16", 2));
		posicionarNoMar(partida, "J1", "Z16");
		assertFalse(partida.alvosEmPrioridade("NPC-ES").contains("J1"),
				"capitão em Trinidad é invisível para navios navais");
		posicionarNoMar(partida, "J1", "Z11");
		assertTrue(partida.alvosEmPrioridade("NPC-ES").contains("J1"),
				"fora de Trinidad o mesmo capitão é alvo elegível");
	}

	@Test
	void zona17MarDoCaribeNaoPossuiPortoNemHabilidade() {
		Partida partida = FixtureFase07.partida();
		ZonaMaritima zona = partida.tabuleiro().zona("Z17");
		assertNotNull(zona);
		assertFalse(zona.possuiPorto());
		assertNull(partida.tabuleiro().portoDaZona("Z17"));
		ZonaMapa catalogo = partida.preparacao().catalogo().mapa().zona("Z17").orElseThrow();
		assertFalse(catalogo.possuiPorto());
		assertTrue(catalogo.efeitoLocal().contains("não possui habilidade de porto"));
	}
}
