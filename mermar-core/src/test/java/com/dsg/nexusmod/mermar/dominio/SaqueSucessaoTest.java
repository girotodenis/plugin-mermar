package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

class SaqueSucessaoTest {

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

	private static ObjetoJson aposentar() {
		return ObjetoJson.builder().put("acao", Partida.ACAO_APOSENTAR).build();
	}

	private static ObjetoJson mover(String zona) {
		return ObjetoJson.builder().put("acao", Partida.ACAO_MOVER).put("zona", zona).build();
	}

	private static ObjetoJson atividade(String atividade) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", atividade);
		return builder.build();
	}

	private static Carta cartaGloria(Catalogo catalogo, String id) {
		return catalogo.cartas(TipoCarta.GLORIA).stream().filter(carta -> carta.id().equals(id))
				.findFirst().orElseThrow();
	}

	private static int cartasGloriaEmJogo(Partida partida) {
		return partida.preparacao().cartasGloria("J1").size()
				+ partida.preparacao().cartasGloria("J2").size()
				+ partida.preparacao().cartasRestantes(TipoCarta.GLORIA)
				+ partida.preparacao().cartasGloriaNoDescarte();
	}

	private static Dado dadoSucesso() {
		return Dado.comSorteio(() -> FaceDado.SUCESSO_1);
	}

	@Test
	void saquePorAbordagemTransfereItensRespeitaLimitesEDescartaRestos() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		FixtureFase12.definirOuro(partida, "J2", 7);
		FixtureFase12.definirCarga(partida, "J1", new Carga("CARGA-10", "ACUCAR"));
		FixtureFase12.definirCarga(partida, "J2", new Carga("CARGA-01", "ACUCAR"),
				new Carga("CARGA-02", "RUM"));
		FixtureFase12.definirArmas(partida, "J2", "ARMA-01");
		Carta cartaInicialJ2 = partida.preparacao().comprarCarta(TipoCarta.GLORIA).orElseThrow();
		partida.preparacao().adicionarCartaGloria("J2", cartaInicialJ2);
		String cartaJ2 = cartaInicialJ2.id();

		Tripulacao tripulacao = partida.iniciarCombateTripulacaoEntreJogadores("J1", "J2");
		assertEquals("J1", tripulacao.vencedorId());
		assertTrue(partida.capitaoMorto("J2"));
		assertTrue(partida.capitaoEmSucessao("J2"));
		assertEquals(0, partida.ouro("J2"));
		assertTrue(partida.carga("J2").isEmpty());
		assertTrue(partida.armasEspeciais("J2").isEmpty());

		Saque.Oportunidade oportunidade = partida.saquePendente("J1").orElseThrow();
		assertEquals(Saque.TipoAlvo.JOGADOR, oportunidade.tipoAlvo());
		assertTrue(oportunidade.porAbordagem());
		assertEquals(7, oportunidade.ouroDisponivel());
		assertEquals(2, oportunidade.cargas().size());
		assertEquals(List.of("ARMA-01"), oportunidade.armas());
		assertTrue(oportunidade.cartasGloria().stream().anyMatch(carta -> carta.id().equals(cartaJ2)));
		assertTrue(oportunidade.podeCapturarNavio());

		RegraJogoException excesso = assertThrows(RegraJogoException.class,
				() -> partida.aplicarSaque("J1", new Saque.Escolha(7,
						List.of("CARGA-01", "CARGA-02"), List.of(), false, List.of(), List.of(), false)));
		assertEquals(RegraJogoException.SAQUE_INVALIDO, excesso.codigo());

		Saque.Resultado resultado = partida.aplicarSaque("J1", new Saque.Escolha(5,
				List.of("CARGA-01"), List.of(cartaJ2), false, List.of("ARMA-01"), List.of(), false));
		assertEquals(5, resultado.ouroRecebido());
		assertEquals(List.of("CARGA-01"), resultado.cargasRecebidas());
		assertEquals(List.of(cartaJ2), resultado.cartasRecebidas());
		assertEquals(List.of("ARMA-01"), resultado.armasRecebidas());
		assertEquals(15, partida.ouro("J1"), "10 iniciais + 5 saqueados");
		assertEquals(List.of("CARGA-10", "CARGA-01"),
				partida.carga("J1").stream().map(Carga::id).toList());
		assertEquals(2, partida.preparacao().cartasGloria("J1").size(),
				"glória do combate + carta saqueada");
		assertTrue(partida.armasEspeciais("J1").contains("ARMA-01"));
		assertTrue(partida.saquePendente("J1").isEmpty());
		assertTrue(partida.preparacao().cargaNoDescarte() >= 1,
				"carga não reivindicada é descartada");
		assertTrue(resultado.descartados().contains("CARGA:CARGA-02"));
	}

	@Test
	void comandoDeSaqueAplicaModoEscolhidoSemConsumirAcao() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		FixtureFase12.definirOuro(partida, "J2", 7);
		FixtureFase12.definirCarga(partida, "J2", new Carga("CARGA-01", "ACUCAR"));
		FixtureFase12.definirArmas(partida, "J2", "ARMA-01");
		Carta cartaJ2 = partida.preparacao().comprarCarta(TipoCarta.GLORIA).orElseThrow();
		partida.preparacao().adicionarCartaGloria("J2", cartaJ2);
		int ouroTotalAntes = partida.ouro("J1") + partida.ouro("J2");
		int cargaTotalAntes = partida.carga("J1").size() + partida.carga("J2").size()
				+ partida.preparacao().cartasRestantes(TipoCarta.CARGA)
				+ partida.preparacao().cargaNoDescarte();
		int armasTotalAntes = partida.armasEspeciais("J1").size() + partida.armasEspeciais("J2").size();
		int cartasGloriaTotalAntes = cartasGloriaEmJogo(partida);
		int ouroAntes = partida.ouro("J1");
		partida.iniciarCombateTripulacaoEntreJogadores("J1", "J2");
		assertTrue(partida.saquePendente("J1").isPresent());
		int acoesAntes = partida.acoesRestantes();
		long sequencia = partida.ultimaSequencia("J1") + 1;
		ObjetoJson comandoSaque = ObjetoJson.builder()
				.put("acao", Partida.ACAO_APLICAR_SAQUE)
				.put("modo", "TUDO")
				.build();

		Partida.ResultadoComando resultado = partida.aplicarComando("J1", sequencia, comandoSaque);
		assertTrue(resultado.aplicado());
		assertEquals(ouroAntes + 7, partida.ouro("J1"));
		assertEquals(List.of("CARGA-01"), partida.carga("J1").stream().map(Carga::id).toList());
		assertEquals(List.of("ARMA-01"), partida.armasEspeciais("J1"));
		assertEquals(ouroTotalAntes, partida.ouro("J1") + partida.ouro("J2"));
		assertEquals(cargaTotalAntes, partida.carga("J1").size() + partida.carga("J2").size()
				+ partida.preparacao().cartasRestantes(TipoCarta.CARGA)
				+ partida.preparacao().cargaNoDescarte());
		assertEquals(armasTotalAntes, partida.armasEspeciais("J1").size()
				+ partida.armasEspeciais("J2").size());
		assertEquals(cartasGloriaTotalAntes, cartasGloriaEmJogo(partida));
		assertTrue(partida.saquePendente("J1").isEmpty());
		assertEquals(acoesAntes, partida.acoesRestantes(), "saque não consome ação do turno");

		Partida.ResultadoComando repetido = partida.aplicarComando("J1", sequencia, comandoSaque);
		assertTrue(repetido.duplicado(), "reenvio do mesmo comando não aplica o saque uma segunda vez");
		assertEquals(ouroAntes + 7, partida.ouro("J1"));
		assertEquals(List.of("CARGA-01"), partida.carga("J1").stream().map(Carga::id).toList());
		assertEquals(List.of("ARMA-01"), partida.armasEspeciais("J1"));
		assertEquals(ouroTotalAntes, partida.ouro("J1") + partida.ouro("J2"));
		assertEquals(cargaTotalAntes, partida.carga("J1").size() + partida.carga("J2").size()
				+ partida.preparacao().cartasRestantes(TipoCarta.CARGA)
				+ partida.preparacao().cargaNoDescarte());
		assertEquals(armasTotalAntes, partida.armasEspeciais("J1").size()
				+ partida.armasEspeciais("J2").size());
		assertEquals(cartasGloriaTotalAntes, cartasGloriaEmJogo(partida));
		assertEquals(acoesAntes, partida.acoesRestantes());

		RegraJogoException semSaque = recusar(partida, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_APLICAR_SAQUE)
				.put("modo", "TUDO")
				.build());
		assertEquals(RegraJogoException.SEM_SAQUE, semSaque.codigo());
	}

	@Test
	void comandoDeSaqueSelecionaItensIndividualmenteERespeitaLimites() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		FixtureFase12.definirOuro(partida, "J2", 7);
		FixtureFase12.definirCarga(partida, "J1", new Carga("CARGA-10", "ACUCAR"));
		FixtureFase12.definirCarga(partida, "J2", new Carga("CARGA-01", "ACUCAR"),
				new Carga("CARGA-02", "RUM"));
		FixtureFase12.definirArmas(partida, "J2", "ARMA-01");
		Carta cartaInicialJ2 = partida.preparacao().comprarCarta(TipoCarta.GLORIA).orElseThrow();
		partida.preparacao().adicionarCartaGloria("J2", cartaInicialJ2);
		String cartaJ2 = cartaInicialJ2.id();
		partida.iniciarCombateTripulacaoEntreJogadores("J1", "J2");
		int ouroAntes = partida.ouro("J1");

		Partida.ResultadoComando comando = enviar(partida, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_APLICAR_SAQUE)
				.put("modo", "SELECAO")
				.put("ouro", BigDecimal.valueOf(3))
				.put("cargas", ListaJson.ofStrings(List.of("CARGA-02")))
				.put("cartas", ListaJson.ofStrings(List.of(cartaJ2)))
				.put("armas", ListaJson.ofStrings(List.of("ARMA-01")))
				.put("rumor", false)
				.put("capturarNavio", false)
				.build());
		assertTrue(comando.aplicado());
		assertEquals(ouroAntes + 3, partida.ouro("J1"));
		assertEquals(List.of("CARGA-10", "CARGA-02"),
				partida.carga("J1").stream().map(Carga::id).toList());
		assertTrue(partida.armasEspeciais("J1").contains("ARMA-01"));
		assertTrue(partida.preparacao().cartasGloria("J1").stream()
				.anyMatch(carta -> carta.id().equals(cartaJ2)));
		assertTrue(partida.saquePendente("J1").isEmpty());
		ObjetoJson saque = comando.resultado().getObject("saque").orElseThrow();
		assertEquals(3, saque.getNumber("ouroRecebido").orElseThrow().intValue());
		assertTrue(saque.getArray("descartados").orElseThrow().toString().contains("CARGA:CARGA-01"),
				"itens não selecionados são descartados");
	}

	@Test
	void comandoDeSaqueRejeitaSelecaoInvalidaEMantemSaquePendente() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		FixtureFase12.definirOuro(partida, "J2", 7);
		partida.iniciarCombateTripulacaoEntreJogadores("J1", "J2");

		RegraJogoException ouroExcedente = recusar(partida, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_APLICAR_SAQUE)
				.put("modo", "SELECAO")
				.put("ouro", BigDecimal.valueOf(99))
				.build());
		assertEquals(RegraJogoException.SAQUE_INVALIDO, ouroExcedente.codigo());
		assertTrue(partida.saquePendente("J1").isPresent());

		RegraJogoException cargaInexistente = recusar(partida, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_APLICAR_SAQUE)
				.put("cargas", ListaJson.ofStrings(List.of("CARGA-999")))
				.build());
		assertEquals(RegraJogoException.SAQUE_INVALIDO, cargaInexistente.codigo());
		assertTrue(partida.saquePendente("J1").isPresent(), "seleção inválida não consome o saque");
	}

	@Test
	void saquePendenteFicaSomenteNaVisaoPrivadaDoVencedor() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		FixtureFase12.definirOuro(partida, "J2", 7);
		FixtureFase12.definirCarga(partida, "J2", new Carga("CARGA-01", "ACUCAR"));
		partida.iniciarCombateTripulacaoEntreJogadores("J1", "J2");

		ObjetoJson publica = partida.visaoPublicaPara("J2").paraJson();
		assertFalse(publica.toString().contains("saquePendente"));
		assertFalse(partida.visaoPrivadaPara("J2").paraJson().toString().contains("saquePendente"));
		assertFalse(partida.visaoPara("J2").toString().contains("saquePendente"));
		ObjetoJson saque = partida.visaoPrivadaPara("J1").paraJson()
				.getObject("saquePendente").orElseThrow();
		assertEquals(7, saque.getNumber("ouroDisponivel").orElseThrow().intValue());
		assertEquals(1, saque.getArray("cargas").orElseThrow().size());
	}

	@Test
	void saqueLimitaUmaArmaEspecialPorTipoClassificado() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		FixtureFase12.definirArmas(partida, "J1", "ARMA-GANCHOS-1");
		FixtureFase12.definirArmas(partida, "J2", "ARMA-GANCHOS-2", "ARMA-CORRENTE-1");
		partida.iniciarCombateTripulacaoEntreJogadores("J1", "J2");

		RegraJogoException conflito = assertThrows(RegraJogoException.class,
				() -> partida.aplicarSaque("J1", new Saque.Escolha(0, List.of(), List.of(), false,
						List.of("ARMA-GANCHOS-2", "ARMA-CORRENTE-1"), List.of(), false)));
		assertEquals(RegraJogoException.SAQUE_INVALIDO, conflito.codigo());
		assertTrue(partida.saquePendente("J1").isPresent());

		Saque.Resultado resultado = partida.saquearTudo("J1");
		assertEquals(List.of("ARMA-CORRENTE-1"), resultado.armasRecebidas(),
				"arma de tipo já possuído não é transferida");
		assertEquals(List.of("ARMA-GANCHOS-1", "ARMA-CORRENTE-1"), partida.armasEspeciais("J1"));
		assertTrue(resultado.descartados().contains("ARMA:ARMA-GANCHOS-2"));
	}

	@Test
	void saquePreservaTipoClassificadoPeloCatalogo() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		FixtureFase12.definirArmas(partida, "J1", "ARMA-01");
		FixtureFase12.definirArmas(partida, "J2", "ARMA-04");
		partida.iniciarCombateTripulacaoEntreJogadores("J1", "J2");

		RegraJogoException conflito = assertThrows(RegraJogoException.class,
				() -> partida.aplicarSaque("J1", new Saque.Escolha(0, List.of(), List.of(), false,
						List.of("ARMA-04"), List.of(), false)));
		assertEquals(RegraJogoException.SAQUE_INVALIDO, conflito.codigo(),
				"ARMA-01 e ARMA-04 são GANCHOS pelo metadado arma-tipo do catálogo");

		Saque.Resultado resultado = partida.saquearTudo("J1");
		assertTrue(resultado.armasRecebidas().isEmpty(),
				"arma de tipo já possuído não é transferida");
		assertEquals(List.of("ARMA-01"), partida.armasEspeciais("J1"));
	}

	@Test
	void definirNavioSucessaoSobrepoeEscolhaInicialERecusaNavioInvalido() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		assertTrue(enviar(partida, "J1", aposentar()).aplicado());
		assertTrue(partida.capitaoEmSucessao("J1"));

		RegraJogoException navioInvalido = assertThrows(RegraJogoException.class,
				() -> partida.definirNavioSucessao("J1", TipoNavio.FRAGATA));
		assertEquals(RegraJogoException.SUCESSAO_INVALIDA, navioInvalido.codigo());

		partida.definirNavioSucessao("J1", TipoNavio.CARAVELA);
		enviar(partida, "J2", passar());
		assertEquals(TipoNavio.CARAVELA, partida.preparacao().navio("J1").tipo(),
				"o navio definido na sucessão substitui a escolha inicial anterior");
		assertFalse(partida.preparacao().navio("J1").placeholder(),
				"navio da sucessão deriva do catálogo consolidado");
		assertNull(partida.preparacao().navio("J1").miniaturas());
		assertEquals(4, partida.preparacao().navio("J1").carga());
		RegraJogoException semPendencia = assertThrows(RegraJogoException.class,
				() -> partida.definirNavioSucessao("J1", TipoNavio.ESCUNA));
		assertEquals(RegraJogoException.SUCESSAO_INVALIDA, semPendencia.codigo());
	}

	@Test
	void saqueDeJogadorDescartaMissaoRecompensasEPreservaGloriaPublica() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		partida.tabuleiro().adicionarGloria("J2", 3);
		partida.adicionarRecompensa("J2", Nacao.ESPANHA, 2, "teste");

		Carta especialista = cartaGloria(partida.preparacao().catalogo(), "GLORIA-10");
		partida.preparacao().adicionarCartaGloria("J2", especialista);

		// J1 passa; J2 contrata especialista, depois obtém rumor e reivindica missão.
		enviar(partida, "J1", passar());
		assertTrue(enviar(partida, "J2", ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESPECIALISTA)
				.put("carta", "GLORIA-10")
				.build()).aplicado());
		assertEquals(1, partida.especialistasDe("J2").size());
		enviar(partida, "J2", passar());

		enviar(partida, "J1", passar());
		assertTrue(enviar(partida, "J2", atividade(AcaoPorto.ATIVIDADE_RUMOR)).aplicado());
		assertTrue(partida.rumorDe("J2").isPresent());
		String rumorId = partida.rumorDe("J2").orElseThrow().id();
		enviar(partida, "J2", passar());

		enviar(partida, "J1", passar());
		assertTrue(enviar(partida, "J2", ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "REIVINDICAR")
				.put("missao", "MISSAO-02")
				.build()).aplicado());
		assertTrue(partida.missaoDoJogador("J2").isPresent());

		partida.iniciarCombateTripulacaoEntreJogadores("J1", "J2");

		Saque.Oportunidade oportunidade = partida.saquePendente("J1").orElseThrow();
		assertEquals(rumorId, oportunidade.rumor().id());
		assertEquals(1, oportunidade.especialistas().size());
		assertEquals("GLORIA-10", oportunidade.especialistas().get(0).id());

		Saque.Resultado resultado = partida.aplicarSaque("J1", new Saque.Escolha(0,
				List.of(), List.of(), true, List.of(), List.of("GLORIA-10"), false));
		assertEquals(rumorId, resultado.rumorRecebido());
		assertEquals(List.of("GLORIA-10"), resultado.especialistasRecebidos());
		assertEquals(rumorId, partida.rumorDe("J1").orElseThrow().id());
		assertEquals(TipoEspecialista.OBSERVADOR, partida.especialistasDe("J1").get(0).tipo());
		assertTrue(partida.rumorDe("J2").isEmpty());
		assertTrue(partida.especialistasDe("J2").isEmpty());
		assertTrue(partida.missaoDoJogador("J2").isEmpty());
		assertTrue(partida.missoes().stream()
				.anyMatch(missao -> missao.id().equals("MISSAO-02")
						&& missao.status() == Missao.Status.DESCARTADA));
		assertEquals(3, partida.gloriaPublica("J2"), "glória pública é mantida após a morte");
		assertEquals(0, partida.tabuleiro().recompensa("J2", Nacao.ESPANHA),
				"recompensas do capitão morto são descartadas");
		assertTrue(partida.preparacao().cartasGloria("J2").isEmpty());
	}

	@Test
	void capturaTrocaDeNavioSemTransferirModificacoesENuncaDoisNavios() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		FixtureFase12.definirModificacoes(partida, "J1", TipoModificacao.DORMITORIOS_EXTRAS);
		FixtureFase12.definirModificacoes(partida, "J2", TipoModificacao.PORAO_ESTENDIDO);
		FixtureFase12.definirCarga(partida, "J2", new Carga("CARGA-01", "ACUCAR"));

		partida.iniciarCombateTripulacaoEntreJogadores("J1", "J2");
		Saque.Resultado resultado = partida.aplicarSaque("J1", new Saque.Escolha(0,
				List.of("CARGA-01"), List.of(), false, List.of(), List.of(), true));

		assertTrue(resultado.navioCapturado());
		assertEquals(TipoNavio.CARAVELA.name(), resultado.navioCapturadoTipo());
		assertEquals(TipoNavio.CARAVELA, partida.preparacao().navio("J1").tipo());
		assertEquals("NAVIO-J1", partida.preparacao().navio("J1").id(),
				"a captura substitui o navio do vencedor, sem dois navios");
		assertFalse(partida.preparacao().navio("J1").placeholder(),
				"captura usa o catálogo consolidado");
		assertNull(partida.preparacao().navio("J1").miniaturas(),
				"captura não inventa miniaturas");
		assertEquals(3, partida.preparacao().navio("J1").rigidez());
		assertEquals(4, partida.preparacao().navio("J1").carga());
		assertEquals(1, partida.preparacao().navio("J1").tripulacao());
		assertEquals(1, partida.preparacao().navio("J1").canhoes());
		assertEquals(2, partida.preparacao().navio("J1").manobrabilidade());
		assertEquals(1, partida.preparacao().naviosPorJogador().values().stream()
				.filter(navio -> navio.id().equals("NAVIO-J1")).count());
		assertTrue(partida.modificacoes("J1").isEmpty(),
				"modificações do navio abandonado não são transferidas");
		assertTrue(partida.modificacoes("J2").isEmpty(),
				"modificações do navio capturado não são transferidas");
		assertEquals(List.of("CARGA-01"), partida.carga("J1").stream().map(Carga::id).toList());
		assertEquals(1, partida.tripulacaoAtual("J1"),
				"tripulação sobrevivente transferida para o navio capturado");
	}

	@Test
	void embarcacaoNavalCompraTresCargasDescartaPorImpactoEPermiteCapturar() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		partida.inserirNpc(new Npc("NPC-NAV", "Capitão Naval", CategoriaNpc.NAVAL, Nacao.ESPANHA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), "Z01", false));
		partida.npcPorId("NPC-NAV").orElseThrow().aplicarDano(LocalImpacto.CARGA, 1);

		partida.iniciarCombateTripulacao("J1", "NPC-NAV", 1, 1);

		Saque.Oportunidade oportunidade = partida.saquePendente("J1").orElseThrow();
		assertEquals(Saque.TipoAlvo.EMBARCACAO_NAVAL, oportunidade.tipoAlvo());
		assertEquals(6, oportunidade.ouroDisponivel(), "valores de saque das 3 cargas: 1 + 2 + 3");
		assertEquals(1, oportunidade.impactosCarga());
		assertEquals(List.of("CARGA-02", "CARGA-03"),
				oportunidade.cargas().stream().map(Carga::id).toList(),
				"um impacto em carga descarta uma carga aleatória");
		assertTrue(oportunidade.podeCapturarNavio());
		assertEquals(1, partida.tabuleiro().recompensa("J1", Nacao.ESPANHA),
				"derrotar embarcação naval gera recompensa da nação");

		Saque.Resultado resultado = partida.aplicarSaque("J1", new Saque.Escolha(6,
				List.of("CARGA-02", "CARGA-03"), List.of(), false, List.of(), List.of(), true));
		assertEquals(6, resultado.ouroRecebido());
		assertEquals(16, partida.ouro("J1"));
		assertEquals(TipoNavio.FRAGATA, partida.preparacao().navio("J1").tipo());
		assertEquals(2, partida.carga("J1").size());
		assertTrue(partida.npcPorId("NPC-NAV").isEmpty(), "NPC derrotado é removido");
	}

	@Test
	void manOWarNaoCompravelPodeSerObtidoPorCapturaDeNpcNaval() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		partida.inserirNpc(new Npc("NPC-MOW", "Capitão Naval", CategoriaNpc.NAVAL, Nacao.ESPANHA,
				TipoNavio.MAN_O_WAR, new Pericias(2, 2, 2, 0), "Z01", false));

		partida.iniciarCombateTripulacao("J1", "NPC-MOW", 1, 1);

		Saque.Oportunidade oportunidade = partida.saquePendente("J1").orElseThrow();
		assertTrue(oportunidade.podeCapturarNavio());
		assertEquals(TipoNavio.MAN_O_WAR, oportunidade.navio().tipo());
		assertFalse(oportunidade.navio().placeholder());

		Saque.Resultado resultado = partida.aplicarSaque("J1", new Saque.Escolha(0,
				List.of(), List.of(), false, List.of(), List.of(), true));
		assertTrue(resultado.navioCapturado());
		Navio navio = partida.preparacao().navio("J1");
		assertEquals(TipoNavio.MAN_O_WAR, navio.tipo());
		assertEquals(5, navio.rigidez());
		assertEquals(3, navio.carga());
		assertEquals(5, navio.tripulacao());
		assertEquals(5, navio.canhoes());
		assertEquals(2, navio.manobrabilidade());
		assertFalse(navio.placeholder());
		assertNull(navio.miniaturas());
	}

	@Test
	void npcPirataNaoPossuiOuroOuCargaERendePremio() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		partida.inserirNpc(FixtureFase11.npcPirata("NPC-PI", "Z02"));

		partida.iniciarCombateTripulacao("J1", "NPC-PI", 1, 1);

		assertEquals(15, partida.ouro("J1"), "10 iniciais + 5 de prêmio por escuna pirata");
		Saque.Oportunidade oportunidade = partida.saquePendente("J1").orElseThrow();
		assertEquals(Saque.TipoAlvo.NPC_PIRATA, oportunidade.tipoAlvo());
		assertEquals(0, oportunidade.ouroDisponivel());
		assertTrue(oportunidade.cargas().isEmpty());
		assertTrue(oportunidade.armas().isEmpty());
		assertTrue(oportunidade.especialistas().isEmpty());
		assertTrue(partida.npcPorId("NPC-PI").isEmpty());
	}

	@Test
	void afundarNaoPermiteSaqueMasAplicaPremioDePirata() {
		Partida partida = FixtureFase12.partida(5, Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2,
				FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.SUCESSO_1));
		FixtureFase12.definirDanosCasco(partida, "J2", 1);
		partida.definirRecompensa("J2", Nacao.ESPANHA, 2);
		partida.preparacao().substituirNavio("J2", FixtureFase11.navio(2, 4, 1, 1, 2));

		Combate combate = partida.iniciarCombateNaval("J1", "J2");
		// J1 vence a navegação (2 sucessos contra 0) e o impacto de sucesso escolhe CASCO.
		enviarResposta(partida, "ATIRAR");
		enviarResposta(partida, "ATIRAR");
		assertNotNull(partida.decisaoPendente());
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_LOCAL_"));
		enviarResposta(partida, "CASCO");
		assertEquals(Combate.Desfecho.VITORIA_NAVAL, combate.desfecho());
		assertTrue(partida.capitaoMorto("J2"));
		assertTrue(partida.saquePendente("J1").isEmpty(),
				"afundar não é vitória por abordagem para fins de saque");
		assertEquals(Saque.afundarPermiteSaque(), false);
		assertEquals(20, partida.ouro("J1"), "prêmio de 10 ouros por 2 níveis de recompensa");
	}

	@Test
	void sucessaoPorMorteSemOuroEnterradoDaDezOuroEVoltaNoProximoTurno() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		partida.tabuleiro().adicionarGloria("J2", 2);
		FixtureFase12.definirOuro(partida, "J2", 7);
		partida.adicionarRecompensa("J2", Nacao.INGLATERRA, 1, "teste");

		partida.iniciarCombateTripulacaoEntreJogadores("J1", "J2");
		assertEquals("CAP-12-03", partida.capitaoSucessor("J2").orElseThrow().id());
		assertEquals("P03", partida.portoOuroEnterrado("J2").orElseThrow());
		assertEquals(0, partida.ouro("J2"));

		enviar(partida, "J1", passar());
		assertEquals("J2", partida.jogadorAtivo());
		assertEquals("CAP-12-03", partida.preparacao().capitao("J2").id());
		assertEquals(10, partida.ouro("J2"), "sem ouro enterrado recebe 10 ouros");
		assertEquals(0, partida.ouroEnterrado("J2"));
		assertEquals("P03", partida.posicaoNavio("J2").portoId());
		assertEquals(TipoNavio.CARAVELA, partida.preparacao().navio("J2").tipo());
		assertEquals(1, partida.preparacao().cartasGloria("J2").size(), "nova carta inicial");
		assertEquals(2, partida.gloriaPublica("J2"), "glória pública preservada");
		assertEquals(0, partida.tabuleiro().recompensa("J2", Nacao.INGLATERRA));
		assertFalse(partida.capitaoMorto("J2"));
	}

	@Test
	void sucessaoComMenosDeDezEnterradosPegaTudoERecebeDiferenca() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		partida.anunciarEnterroOuro("J2", 6);
		partida.iniciarCombateTripulacaoEntreJogadores("J1", "J2");

		enviar(partida, "J1", passar());

		assertEquals(10, partida.ouro("J2"));
		assertEquals(0, partida.ouroEnterrado("J2"), "ouro enterrado foi resgatado");
		assertEquals(10, partida.preparacao().ouro("J2"));
	}

	@Test
	void sucessaoComDezOuMaisEnterradosNaoRecebeDezIniciais() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		partida.anunciarEnterroOuro("J2", 15);
		partida.iniciarCombateTripulacaoEntreJogadores("J1", "J2");

		enviar(partida, "J1", passar());

		assertEquals(0, partida.ouro("J2"), "não recebe os 10 ouros iniciais");
		assertEquals(15, partida.ouroEnterrado("J2"));
		assertEquals("P03", partida.portoOuroEnterrado("J2").orElseThrow());
	}

	@Test
	void mortoSemSubstitutoEncerraPartidaImediatamente() {
		Partida partida = FixtureFase12.partida(2, dadoSucesso());
		partida.iniciarCombateTripulacaoEntreJogadores("J1", "J2");

		assertTrue(partida.encerrada());
		assertEquals(Partida.MOTIVO_SEM_CAPITAO_SUBSTITUTO, partida.motivoEncerramento());
		assertTrue(partida.capitaoMorto("J2"));
		assertFalse(partida.capitaoEmSucessao("J2"));
		assertEquals("CAP-12-02", partida.preparacao().capitao("J2").id());
	}

	@Test
	void sucessaoSorteaOutroCapitaoSeHouverNpcPirataNaZonaDeOrigem() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		partida.inserirNpc(FixtureFase11.npcPirata("NPC-P-Z03", "Z03"));

		partida.iniciarCombateTripulacaoEntreJogadores("J1", "J2");

		assertEquals("CAP-12-04", partida.capitaoSucessor("J2").orElseThrow().id(),
				"capitão de origem em zona com pirata é sorteado novamente");
		assertEquals("P04", partida.portoOuroEnterrado("J2").orElseThrow());
	}

	@Test
	void aposentadoriaValidaNoInicioDoTurnoEmPortoEComecaSucessao() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		Partida.ResultadoComando resultado = enviar(partida, "J1", aposentar());

		assertTrue(resultado.aplicado());
		assertEquals("J2", partida.jogadorAtivo(), "aposentadoria encerra o turno");
		assertTrue(partida.capitaoEmSucessao("J1"));
		assertFalse(partida.capitaoMorto("J1"));
		assertEquals("CAP-12-03", partida.capitaoSucessor("J1").orElseThrow().id());

		enviar(partida, "J2", passar());
		assertEquals("J1", partida.jogadorAtivo());
		assertEquals("CAP-12-03", partida.preparacao().capitao("J1").id());
		assertEquals(10, partida.ouro("J1"));
		assertEquals("P03", partida.posicaoNavio("J1").portoId());
		assertTrue(partida.preparacao().cartasGloria("J1").size() >= 1);
	}

	@Test
	void aposentadoriaProibidaNoMar() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		assertTrue(enviar(partida, "J1", mover("Z01")).aplicado());

		RegraJogoException noMar = recusar(partida, "J1", aposentar());
		assertEquals(RegraJogoException.APOSENTADORIA_INVALIDA, noMar.codigo());
		assertEquals("J1", partida.jogadorAtivo());
		assertFalse(partida.capitaoEmSucessao("J1"));
	}

	@Test
	void aposentadoriaProibidaAposExecutarAcao() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		assertTrue(enviar(partida, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.build()).aplicado());

		RegraJogoException aposAgir = recusar(partida, "J1", aposentar());
		assertEquals(RegraJogoException.APOSENTADORIA_INVALIDA, aposAgir.codigo());
		assertEquals("J1", partida.jogadorAtivo());
		assertFalse(partida.capitaoEmSucessao("J1"));
	}

	private static void enviarResposta(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertTrue(partida.aplicarComando(decisao.jogadorId(),
				partida.ultimaSequencia(decisao.jogadorId()) + 1,
				ObjetoJson.builder()
						.put("acao", Partida.ACAO_RESOLVER_DECISAO)
						.put("decisaoId", decisao.id())
						.put("opcao", opcao)
						.build()).aplicado());
	}
}
