package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class HabilidadeCapitaoTest {

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static Partida.ResultadoComando responder(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		return enviar(partida, decisao.jogadorId(), ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build());
	}

	private static ObjetoJson reparar(String local, int pontos) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_REPARAR)
				.put("local", local)
				.put("pontos", BigDecimal.valueOf(pontos))
				.build();
	}

	private static ObjetoJson estaleiroModificacao() {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_MODIFICACAO)
				.build();
	}

	private static ObjetoJson passar() {
		return ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build();
	}

	private static Capitao capitaoComHabilidade(String id, String codigo, Map<String, String> parametros) {
		return new Capitao(id, "Capitão " + id, Nacao.INGLATERRA, "P01", new Pericias(3, 2, 2, 2),
				"Habilidade de teste", true,
				new HabilidadeCapitao(codigo, parametros, false));
	}

	private static void definirCapitao(Partida partida, String jogador, Capitao capitao) {
		partida.preparacao().definirCapitao(jogador, capitao);
	}

	private static Map<String, String> parametros(String... chaveValor) {
		Map<String, String> mapa = new LinkedHashMap<>();
		for (int i = 0; i + 1 < chaveValor.length; i += 2) {
			mapa.put(chaveValor[i], chaveValor[i + 1]);
		}
		return mapa;
	}

	private static void definirEstado(Partida partida, String jogador, ObjetoJson estado) {
		partida.definirEstadoPrivado(jogador, estado);
	}

	@Test
	void catalogoClassificaDezesseisHabilidadesProvisoriasSemPendentes() {
		Catalogo catalogo = CatalogoXml.carregar();
		long aplicaveis = catalogo.capitaes().stream()
				.filter(capitao -> capitao.habilidade().efeitoProvisorioAplicavel())
				.count();
		long pendentes = catalogo.capitaes().stream()
				.filter(capitao -> !capitao.habilidade().efeitoProvisorioAplicavel())
				.count();
		assertEquals(16, aplicaveis);
		assertEquals(0, pendentes);
		for (Capitao capitao : catalogo.capitaes()) {
			assertFalse(capitao.habilidade().bloqueada(),
					"catálogo consolidado: " + capitao.id());
			assertFalse(capitao.habilidade().pendenteConfirmacao(),
					"decisões das 7 habilidades pendentes já foram registradas: " + capitao.id());
			assertEquals("PROVISORIA_APLICADA", capitao.habilidade().statusProvisorio());
			assertEquals("", capitao.habilidade().motivoPlaceholder());
		}
		Capitao ignorarTempestades = catalogo.capitaes().stream()
				.filter(capitao -> HabilidadeCapitao.IGNORAR_TEMPESTADES
						.equals(capitao.habilidade().codigo()))
				.findFirst().orElseThrow();
		assertTrue(ignorarTempestades.habilidade().efeitoProvisorioAplicavel(),
				"CAP-14 não exige parâmetros");
	}

	@Test
	void cap01CompraModificacaoPorUmOuro() {
		Partida partida = FixtureFase07.partida();
		definirCapitao(partida, "J1", capitaoComHabilidade("CAP-HAB-01",
				HabilidadeCapitao.MODIFICACOES_POR_UM_OURO, parametros("custo", "1")));
		definirEstado(partida, "J1", ObjetoJson.builder().put("ouro", BigDecimal.valueOf(20)).build());

		Partida.ResultadoComando compra = enviar(partida, "J1", estaleiroModificacao());

		assertTrue(compra.aplicado());
		assertEquals(19, partida.ouro("J1"));
		assertEquals(1, compra.resultado().getNumber("custo").orElseThrow().intValue());
		assertEquals(HabilidadeCapitao.MODIFICACOES_POR_UM_OURO,
				compra.resultado().getString("habilidade").orElse(""));
		assertEquals(List.of(TipoModificacao.PORAO_ESTENDIDO), partida.modificacoes("J1"));
	}

	@Test
	void cap02AplicaCargaAdicionalEMunicoesIniciaisUmaUnicaVez() {
		Partida partida = FixtureFase07.partida();
		definirCapitao(partida, "J1", capitaoComHabilidade("CAP-HAB-02",
				HabilidadeCapitao.CARGA_ADICIONAL_E_MUNICOES_INICIAIS,
				parametros("cargaAdicional", "1", "municaoCorrente", "1", "municaoEstilhacos", "1")));

		partida.rodada();
		assertEquals(3, partida.capacidadeCarga("J1"), "escuna 2 + carga adicional 1");
		assertEquals(List.of(ArmasEspeciais.Tipo.TIROS_DE_CORRENTE.name(),
				ArmasEspeciais.Tipo.TIROS_DE_ESTILHACOS.name()), partida.armasEspeciais("J1"));

		partida.visaoPrivadaPara("J1");
		partida.visaoPrivadaPara("J1");
		assertEquals(2, partida.armasEspeciais("J1").size(), "reconexão não duplica munições iniciais");
		assertEquals(3, partida.capacidadeCarga("J1"));
	}

	@Test
	void cap03ReparoGratuitoSoEmPortoIngles() {
		Partida ingles = FixtureFase07.partida();
		definirCapitao(ingles, "J1", capitaoComHabilidade("CAP-HAB-03",
				HabilidadeCapitao.REPARO_GRATUITO_PORTO_INGLES,
				parametros("nacao", "INGLATERRA", "pontos", "1")));
		definirEstado(ingles, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(10))
				.put("danos", ObjetoJson.builder().put("casco", BigDecimal.valueOf(2)).build())
				.build());

		Partida.ResultadoComando reparo = enviar(ingles, "J1", reparar("CASCO", 2));
		assertTrue(reparo.aplicado());
		assertEquals(8, ingles.ouro("J1"), "um ponto gratuito e um ponto por 2 ouros");
		assertEquals(0, ingles.dano("J1", LocalImpacto.CASCO));
		assertEquals(1, reparo.resultado().getNumber("pontosGratuitos").orElseThrow().intValue());

		Partida espanhol = FixtureFase07.partida();
		definirCapitao(espanhol, "J1", capitaoComHabilidade("CAP-HAB-03B",
				HabilidadeCapitao.REPARO_GRATUITO_PORTO_INGLES,
				parametros("nacao", "INGLATERRA", "pontos", "1")));
		espanhol.registrarMovimento("J1", "Z02", "P02");
		definirEstado(espanhol, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(10))
				.put("danos", ObjetoJson.builder().put("casco", BigDecimal.valueOf(1)).build())
				.build());

		Partida.ResultadoComando semGratuidade = enviar(espanhol, "J1", reparar("CASCO", 1));
		assertTrue(semGratuidade.aplicado());
		assertEquals(8, espanhol.ouro("J1"), "Havana é espanhola; cobra 2 ouros");
		assertTrue(semGratuidade.resultado().getNumber("pontosGratuitos").isEmpty());

		Partida multiplos = FixtureFase07.partida();
		definirCapitao(multiplos, "J1", capitaoComHabilidade("CAP-HAB-03C",
				HabilidadeCapitao.REPARO_GRATUITO_PORTO_INGLES,
				parametros("nacao", "INGLATERRA", "pontos", "1")));
		definirEstado(multiplos, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(10))
				.put("danos", ObjetoJson.builder()
						.put("casco", BigDecimal.valueOf(1))
						.put("mastros", BigDecimal.valueOf(1))
						.build())
				.build());

		Partida.ResultadoComando primeiro = enviar(multiplos, "J1", reparar("CASCO", 1));
		assertTrue(primeiro.aplicado());
		assertEquals(10, multiplos.ouro("J1"), "ponto gratuito vale na primeira reparação da ação");
		assertEquals(1, primeiro.resultado().getNumber("pontosGratuitos").orElseThrow().intValue());
		Partida.ResultadoComando segundo = enviar(multiplos, "J1", reparar("MASTROS", 1));
		assertTrue(segundo.aplicado());
		assertEquals(8, multiplos.ouro("J1"), "a segunda reparação já cobra 2 ouros");
		assertTrue(segundo.resultado().getNumber("pontosGratuitos").isEmpty());
		assertEquals(0, multiplos.dano("J1", LocalImpacto.CASCO));
		assertEquals(0, multiplos.dano("J1", LocalImpacto.MASTROS));
	}

	@Test
	void cap04PermiteEnterrarERecuperarOuroEmPortosAdicionais() {
		Partida partida = FixtureFase07.partida();
		definirCapitao(partida, "J1", capitaoComHabilidade("CAP-HAB-04",
				HabilidadeCapitao.OURO_ENTERRADO_PORTO_ADICIONAL,
				parametros("portos", "Curaçao,Caracas,Cartagena,Trinidad")));
		partida.registrarMovimento("J1", "Z12", "P12");
		definirEstado(partida, "J1", ObjetoJson.builder().put("ouro", BigDecimal.valueOf(10)).build());

		partida.enterrarOuro("J1", 4);
		assertEquals(4, partida.ouroEnterrado("J1"));
		assertEquals(6, partida.ouro("J1"));
		assertTrue(partida.podeUsarOuroEnterrado("J1"));
		OuroEnterrado.Gasto gasto = partida.gastarOuroNoPortoOrigem("J1", 2, true);
		assertEquals(2, gasto.usadoEnterrado());
		assertEquals(2, partida.ouroEnterrado("J1"));
		assertEquals(6, partida.ouro("J1"));

		Partida outroPorto = FixtureFase07.partida();
		definirCapitao(outroPorto, "J1", capitaoComHabilidade("CAP-HAB-04B",
				HabilidadeCapitao.OURO_ENTERRADO_PORTO_ADICIONAL,
				parametros("portos", "Curaçao,Caracas,Cartagena,Trinidad")));
		outroPorto.registrarMovimento("J1", "Z02", "P02");
		definirEstado(outroPorto, "J1", ObjetoJson.builder().put("ouro", BigDecimal.valueOf(10)).build());
		RegraJogoException recusa = assertThrows(RegraJogoException.class,
				() -> outroPorto.enterrarOuro("J1", 1));
		assertEquals(RegraJogoException.OURO_ENTERRO_INVALIDO, recusa.codigo());
	}

	@Test
	void cap05DaDadoAdicionalDeNavegacaoEmAtaqueMercante() {
		Partida partida = FixtureFase09.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		definirCapitao(partida, "J1", capitaoComHabilidade("CAP-HAB-05",
				HabilidadeCapitao.DADO_ADICIONAL_NAVEGACAO_NAO_PIRATAS,
				parametros("pericia", "NAVEGACAO", "dados", "1", "alvo", "nao-piratas",
						"ataqueMercante", "true")));
		partida.registrarMovimento("J1", "Z01", "");

		assertTrue(enviar(partida, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_RASTREAR)
				.put("alvo", "MERCADOR-Z01")
				.build()).aplicado());
		responder(partida, Partida.OPCAO_ATACAR_MERCANTE);

		TestePericia teste = partida.testesPericia().stream()
				.filter(t -> Partida.CONTEXTO_ATAQUE_MERCANTE.equals(t.contexto()))
				.findFirst().orElseThrow();
		assertEquals(4, teste.quantidadeDados(), "Navegação 3 do capitão + 1 dado da habilidade");
		assertEquals(1, teste.totalModificadores());
		assertTrue(teste.modificadores().stream()
				.anyMatch(mod -> mod.descricao().contains(
						HabilidadeCapitao.DADO_ADICIONAL_NAVEGACAO_NAO_PIRATAS)));
	}

	@Test
	void cap06MudaLocalDeUmImpactoRecebidoUmaVezPorBatalha() {
		Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES,
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES));
		FixtureFase11.definirNavios(partida,
				FixtureFase11.navio(4, 2, 3, 2, 4), FixtureFase11.navio(4, 4, 3, 2, 4));
		definirCapitao(partida, "J1", capitaoComHabilidade("CAP-HAB-06",
				HabilidadeCapitao.MUDAR_LOCAL_IMPACTO_UMA_VEZ_POR_BATALHA,
				parametros("usos", "1", "ataqueMercante", "false")));

		partida.iniciarCombateNaval("J1", "J2");
		responder(partida, "ATIRAR");
		responder(partida, "ATIRAR");

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith("COMBATE_HABILIDADE_"));
		assertEquals("J1", decisao.jogadorId());
		assertTrue(decisao.opcoes().contains(Partida.OPCAO_NAO_USAR));
		assertTrue(decisao.opcoes().contains("CASCO"));

		responder(partida, "CASCO");
		assertEquals(1, partida.dano("J1", LocalImpacto.CASCO), "impacto redirecionado pela habilidade");
		assertEquals(0, partida.dano("J1", LocalImpacto.TRIPULACAO));
		Partida.ImpactoCombate impactoHabilidade = partida.impactosCombateAtual().stream()
				.filter(impacto -> "J1".equals(impacto.alvoId()))
				.findFirst().orElseThrow();
		assertEquals(LocalImpacto.TRIPULACAO, impactoHabilidade.localRolado());
		assertEquals(LocalImpacto.CASCO, impactoHabilidade.localFinal());
		assertEquals(HabilidadeCapitao.MUDAR_LOCAL_IMPACTO_UMA_VEZ_POR_BATALHA,
				impactoHabilidade.habilidade());

		// Segunda rodada: a habilidade já foi usada na batalha e não é oferecida novamente.
		responder(partida, "ATIRAR");
		responder(partida, "ATIRAR");
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"));
		assertEquals(1, partida.dano("J1", LocalImpacto.TRIPULACAO),
				"segundo impacto em tripulação não é redirecionado pela habilidade");
	}

	@Test
	void cap10EvitaImpactoDePirataUmaVezPorBatalhaAntesDosLocais() {
		Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES));
		FixtureFase11.definirNavios(partida,
				FixtureFase11.navio(4, 2, 3, 2, 4), FixtureFase11.navio(4, 4, 3, 2, 4));
		definirCapitao(partida, "J1", capitaoComHabilidade("CAP-HAB-10",
				HabilidadeCapitao.EVITAR_IMPACTO_CANHAO_PIRATA_UMA_VEZ_POR_BATALHA,
				parametros("usos", "1", "origem", "pirata")));
		partida.inserirNpc(FixtureFase11.npcPirata("NPC-PI", "Z01"));

		partida.iniciarCombateNaval("NPC-PI", "J1");
		responder(partida, "ATIRAR");
		responder(partida, "ATIRAR");

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith("COMBATE_HABILIDADE_"));
		assertEquals("J1", decisao.jogadorId());
		assertEquals(List.of(Partida.OPCAO_USAR_HABILIDADE, Partida.OPCAO_NAO_USAR), decisao.opcoes());

		responder(partida, Partida.OPCAO_USAR_HABILIDADE);
		assertEquals(2, partida.impactosCombateAtual().size(),
				"o impacto do pirata foi evitado antes de rolar os locais");
		assertTrue(partida.impactosCombateAtual().stream()
				.allMatch(impacto -> "NPC-PI".equals(impacto.alvoId())));
		for (LocalImpacto local : LocalImpacto.values()) {
			assertEquals(0, partida.dano("J1", local));
		}

		// Segunda rodada contra o mesmo pirata: a habilidade já foi usada na batalha.
		responder(partida, "ATIRAR");
		responder(partida, "ATIRAR");
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"));
		int danoJ1 = 0;
		for (LocalImpacto local : LocalImpacto.values()) {
			danoJ1 += partida.dano("J1", local);
		}
		assertEquals(1, danoJ1, "o segundo impacto de canhão do pirata é aplicado normalmente");
	}

	@Test
	void cap11ComecaSemCartasEContinuaSemLimiteDeMao() {
		Preparacao preparacao = new Preparacao(FixtureFase07.catalogoTeste(), List.of("J1", "J2"),
				new FixtureFase07.AleatoriedadeNeutra());
		preparacao.definirCapitao("J1", capitaoComHabilidade("CAP-HAB-11",
				HabilidadeCapitao.DUAS_CARTAS_GLORIA_SEM_LIMITE_MAO,
				parametros("cartasGloriaIniciais", "2", "limiteMao", "sem-limite")));
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);

		assertTrue(preparacao.cartasGloria("J1").isEmpty());
		assertTrue(preparacao.cartasGloria("J2").isEmpty());

		Partida partida = new Partida("M-CAP11", List.of("J1", "J2"), preparacao,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		partida.rodada();
		partida.concederGloriaPublica("J1", MotivoGloria.COMBATE_VENCIDO);
		partida.concederGloriaPublica("J1", MotivoGloria.COMBATE_VENCIDO);
		partida.concederGloriaPublica("J1", MotivoGloria.COMBATE_VENCIDO);

		assertEquals(3, partida.preparacao().cartasGloria("J1").size());
		assertNull(partida.decisaoPendente(), "sem-limite não abre descarte obrigatório");
	}

	@Test
	void cap14IgnoraReducaoDeAcaoEImpactosDeTempestade() {
		String tempestade = FixtureFase10.evento("EV-TEMP", EfeitoCarta.TEMPESTADE,
				"momento=\"DURANTE_TURNOS\"", FixtureFase10.parametro("intensidade", "3"));
		Partida partida = FixtureFase10.partida(
				Dado.comResultadosFixos(FaceDado.UM, FaceDado.DOIS, FaceDado.TRES),
				FixtureFase10.EVENTO_NEUTRO, tempestade);
		definirCapitao(partida, "J1", capitaoComHabilidade("CAP-HAB-14",
				HabilidadeCapitao.IGNORAR_TEMPESTADES, parametros()));

		assertTrue(enviar(partida, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_MOVER)
				.put("zona", "Z01")
				.build()).aplicado());
		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertTrue(enviar(partida, "J2", passar()).aplicado());

		assertEquals(2, partida.rodada());
		assertEquals(3, partida.acoesRestantes(), "tempestade não reduz ações do capitão CAP-14");
		assertTrue(enviar(partida, "J1", passar()).aplicado());
		int danoTotal = 0;
		for (LocalImpacto local : LocalImpacto.values()) {
			danoTotal += partida.dano("J1", local);
		}
		assertEquals(0, danoTotal, "tempestade não aplica impactos no fim do turno");
		ObjetoJson publica = partida.visaoPublicaPara("J1").paraJson();
		assertTrue(publica.getArray("eventos").orElse(ListaJson.empty()).toString()
				.contains(HabilidadeCapitao.IGNORAR_TEMPESTADES));
	}

	@Test
	void sucessaoPreservaHabilidadeDoNovoCapitaoEAplicaCartasIniciais() {
		Partida partida = FixtureFase12.partida(5, Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		while (partida.preparacao().temCapitaoReserva()) {
			partida.preparacao().retirarCapitaoReserva();
		}
		Capitao sucessor = capitaoComHabilidade("CAP-HAB-SUC",
				HabilidadeCapitao.DUAS_CARTAS_GLORIA_SEM_LIMITE_MAO,
				parametros("cartasGloriaIniciais", "2", "limiteMao", "sem-limite"));
		partida.preparacao().devolverCapitaoReserva(sucessor);

		partida.iniciarCombateTripulacaoEntreJogadores("J1", "J2");
		assertEquals(sucessor.id(), partida.capitaoSucessor("J2").orElseThrow().id());
		assertTrue(enviar(partida, "J1", passar()).aplicado());

		assertEquals(sucessor.id(), partida.preparacao().capitao("J2").id());
		assertTrue(partida.preparacao().capitao("J2").habilidade().efeitoProvisorioAplicavel());
		assertEquals(HabilidadeCapitao.DUAS_CARTAS_GLORIA_SEM_LIMITE_MAO,
				partida.preparacao().capitao("J2").habilidade().codigo());
		assertEquals(2, partida.preparacao().cartasGloria("J2").size(),
				"novo capitão CAP-11 recebe duas cartas iniciais");
	}
}
