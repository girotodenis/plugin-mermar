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

class EventoNpcTest {

	private static Npc naval(String id, Nacao nacao, String zona) {
		return new Npc(id, "Capitão " + id, CategoriaNpc.NAVAL, nacao, TipoNavio.FRAGATA,
				new Pericias(2, 2, 2, 0), zona, false);
	}

	private static Npc naval(String id, Nacao nacao, String zona, int rastrear) {
		return new Npc(id, "Capitão " + id, CategoriaNpc.NAVAL, nacao, TipoNavio.FRAGATA,
				new Pericias(2, rastrear, 2, 0), zona, false);
	}

	private static Npc pirata(String id, TipoNavio embarcacao, String zona) {
		return new Npc(id, "Capitão " + id, CategoriaNpc.PIRATA, Nacao.DESCONHECIDA, embarcacao,
				new Pericias(2, 2, 2, 0), zona, false);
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

	private static ObjetoJson passar() {
		return ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build();
	}

	private static ObjetoJson perdao(String evento, String nacao) {
		return ObjetoJson.builder().put("acao", Partida.ACAO_PAGAR_PERDAO)
				.put("evento", evento).put("nacao", nacao).build();
	}

	private static void posicionarNoMar(Partida partida, String jogador, String zona) {
		partida.registrarMovimento(jogador, zona, "");
	}

	private static void definirEstado(Partida partida, String jogador, int ouro, List<Carga> cargas) {
		ListaJson cargasJson = ListaJson.of(cargas.stream().map(Carga::paraJson).toArray(com.dsg.nexusmod.mermar.dominio.json.ValorJson[]::new));
		partida.definirEstadoPrivado(jogador, ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(ouro))
				.put("carga", cargasJson)
				.build());
	}

	private static List<Partida.Evento> eventosComAcao(Partida partida, String acao) {
		return partida.eventos().stream().filter(evento -> acao.equals(evento.acao())).toList();
	}

	@Test
	void eventoAtivaNpcsNaOrdemDosIconesERegistraResolucao() {
		String evento = FixtureFase10.evento("EV-ATIV", EfeitoCarta.FORTE_NO_CRIME, "", String.join("\n",
				FixtureFase10.ativacaoNaval(Nacao.FRANCA, Direcao.LESTE),
				FixtureFase10.ativacaoNaval(Nacao.INGLATERRA, Direcao.OESTE),
				FixtureFase10.ativacaoPirata(TipoNavio.ESCUNA, Direcao.NORTE),
				FixtureFase10.ativacaoNaval(Nacao.HOLANDA, Direcao.SUL)));
		Partida partida = FixtureFase10.partida(evento);
		partida.inserirNpc(naval("NPC-FR", Nacao.FRANCA, "Z01"));
		partida.inserirNpc(naval("NPC-EN", Nacao.INGLATERRA, "Z01"));
		partida.inserirNpc(pirata("NPC-PI", TipoNavio.ESCUNA, "Z01"));

		partida.rodada();

		assertEquals("Z04", partida.npcPorId("NPC-FR").orElseThrow().zonaId(),
				"LESTE a partir de Nassau usa a fronteira SUDESTE para Tortuga");
		assertEquals("Z02", partida.npcPorId("NPC-EN").orElseThrow().zonaId(),
				"OESTE a partir de Nassau usa a fronteira SUDOESTE para Havana");
		assertEquals("Z01", partida.npcPorId("NPC-PI").orElseThrow().zonaId(),
				"alvo no porto da mesma zona influencia a perseguição sem ataque automático");
		assertEquals(List.of("NPC-FR:Z04", "NPC-EN:Z02", "NPC-PI:Z01"),
				partida.ultimaResolucaoEvento().orElseThrow().ativacoes());
		assertEquals("EV-ATIV", partida.ultimaResolucaoEvento().orElseThrow().eventoId());
		List<Partida.Evento> movimentos = eventosComAcao(partida, "NPC_MOVIMENTO");
		assertEquals(3, movimentos.size());
		assertTrue(movimentos.get(0).detalhePublico().contains("NPC-FR"));
		assertTrue(movimentos.get(1).detalhePublico().contains("NPC-EN"));
		assertTrue(movimentos.get(2).detalhePublico().contains("NPC-PI"));
		assertNotNull(partida.rodadaAtual().etapas().stream()
				.filter(etapa -> etapa.etapa() == Rodada.Etapa.ATIVAR_NPCS)
				.findFirst().orElseThrow().detalhe());
	}

	@Test
	void eventoNaoConfirmadoAplicaEfeitoProvisorioEstruturado() {
		String evento = FixtureFase10.eventoNaoConfirmado("EV-PEND", EfeitoCarta.GUERRA_E_PAZ, null);
		Partida partida = FixtureFase10.partida(evento);

		partida.rodada();

		Partida.ResolucaoEvento resolucao = partida.ultimaResolucaoEvento().orElseThrow();
		assertEquals("EV-PEND", resolucao.eventoId());
		assertFalse(resolucao.placeholderBloqueado());
		assertFalse(resolucao.confirmado());
		assertTrue(resolucao.aplicado());
		assertTrue(partida.emGuerra(Nacao.ESPANHA, Nacao.INGLATERRA));
		assertFalse(eventosComAcao(partida, "GUERRA").isEmpty());
		assertEquals("J1", partida.jogadorAtivo());
	}

	@Test
	void guerraEPazDeclaraEncerraGuerraConverteNavaisEProibePortoInimigo() {
		String evento = FixtureFase10.evento("EV-GUERRA", EfeitoCarta.GUERRA_E_PAZ, "", "");
		Partida partida = FixtureFase10.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1), evento,
				FixtureFase10.evento("EV-GUERRA2", EfeitoCarta.GUERRA_E_PAZ, "", ""));
		partida.inserirNpc(naval("NPC-ES", Nacao.ESPANHA, "Z01"));
		partida.inserirNpc(naval("NPC-EN", Nacao.INGLATERRA, "Z01"));
		partida.inserirNpc(naval("NPC-FR", Nacao.FRANCA, "Z01"));
		partida.tabuleiro().definirNacaoPorto("P02", Nacao.INGLATERRA);

		partida.rodada();

		assertTrue(partida.emGuerra(Nacao.ESPANHA, Nacao.INGLATERRA));
		assertEquals(TipoNavio.MAN_O_WAR, partida.npcPorId("NPC-ES").orElseThrow().embarcacao());
		assertEquals(TipoNavio.MAN_O_WAR, partida.npcPorId("NPC-EN").orElseThrow().embarcacao());
		assertEquals(TipoNavio.FRAGATA, partida.npcPorId("NPC-FR").orElseThrow().embarcacao());

		posicionarNoMar(partida, "J1", "Z02");
		RegraJogoException bloqueado = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 1, mover("Z02", "P02")));
		assertEquals(RegraJogoException.PORTO_PROIBIDO, bloqueado.codigo());

		assertTrue(partida.aplicarComando("J1", 2, passar()).aplicado());
		assertTrue(partida.aplicarComando("J2", 1, passar()).aplicado());
		assertEquals(2, partida.rodada());
		assertFalse(partida.emGuerra(Nacao.ESPANHA, Nacao.INGLATERRA));
		assertEquals(TipoNavio.FRAGATA, partida.npcPorId("NPC-ES").orElseThrow().embarcacao());
		assertEquals(TipoNavio.FRAGATA, partida.npcPorId("NPC-EN").orElseThrow().embarcacao());
	}

	@Test
	void guerraAtualizaEmbarcacoesNavaisTambemNaPilhaDeNpcs() {
		String evento = FixtureFase10.evento("EV-GUERRA", EfeitoCarta.GUERRA_E_PAZ, "", "");
		Partida partida = FixtureFase10.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1), evento,
				FixtureFase10.evento("EV-GUERRA2", EfeitoCarta.GUERRA_E_PAZ, "", ""));
		partida.inserirNpc(naval("NPC-ES-1", Nacao.ESPANHA, "Z01"));
		partida.inserirNpc(naval("NPC-ES-2", Nacao.ESPANHA, "Z02"));

		partida.rodada();

		assertTrue(partida.emGuerra(Nacao.ESPANHA, Nacao.INGLATERRA));
		assertEquals(TipoNavio.MAN_O_WAR, partida.npcPorChave("NAVAL:ESPANHA").orElseThrow().embarcacao());
		assertEquals(1, partida.pilhaNpc("NAVAL:ESPANHA").size());
		assertEquals(TipoNavio.MAN_O_WAR, partida.pilhaNpc("NAVAL:ESPANHA").get(0).embarcacao(),
				"guerra também converte o naval preservado na pilha");

		assertTrue(partida.aplicarComando("J1", 1, passar()).aplicado());
		assertTrue(partida.aplicarComando("J2", 1, passar()).aplicado());
		assertEquals(2, partida.rodada());
		assertFalse(partida.emGuerra(Nacao.ESPANHA, Nacao.INGLATERRA));
		assertEquals(TipoNavio.FRAGATA, partida.npcPorChave("NAVAL:ESPANHA").orElseThrow().embarcacao());
		assertEquals(TipoNavio.FRAGATA, partida.pilhaNpc("NAVAL:ESPANHA").get(0).embarcacao());
	}

	@Test
	void forteNoCrimeAumentaRecompensasExistentesDeInglaterraEHOLANDA() {
		String evento = FixtureFase10.evento("EV-CRIME", EfeitoCarta.FORTE_NO_CRIME, "", "");
		Partida partida = FixtureFase10.partida(evento);
		partida.definirRecompensa("J1", Nacao.INGLATERRA, 1);
		partida.definirRecompensa("J1", Nacao.HOLANDA, 5);
		partida.definirRecompensa("J2", Nacao.FRANCA, 1);

		partida.rodada();

		assertEquals(2, partida.tabuleiro().recompensa("J1", Nacao.INGLATERRA));
		assertEquals(5, partida.tabuleiro().recompensa("J1", Nacao.HOLANDA));
		assertEquals(1, partida.tabuleiro().recompensa("J2", Nacao.FRANCA));
		assertEquals(0, partida.tabuleiro().recompensa("J2", Nacao.INGLATERRA));
	}

	@Test
	void tempestadeReduzAcaoNoMarEAplicaImpactosNoFimDoTurno() {
		String tempestade = FixtureFase10.evento("EV-TEMP", EfeitoCarta.TEMPESTADE,
				"momento=\"DURANTE_TURNOS\"", FixtureFase10.parametro("intensidade", "3"));
		Partida partida = FixtureFase10.partida(
				Dado.comResultadosFixos(FaceDado.UM, FaceDado.DOIS, FaceDado.TRES,
						FaceDado.UM, FaceDado.DOIS, FaceDado.TRES),
				FixtureFase10.EVENTO_NEUTRO, tempestade);

		assertEquals(1, partida.rodada());
		assertTrue(partida.aplicarComando("J1", 1, mover("Z01", "")).aplicado());
		assertTrue(partida.aplicarComando("J1", 2, passar()).aplicado());
		assertTrue(partida.aplicarComando("J2", 1, passar()).aplicado());

		assertEquals(2, partida.rodada());
		assertEquals(2, partida.acoesRestantes(), "tempestade reduz uma ação de capitão no mar");
		assertTrue(partida.aplicarComando("J1", 3, passar()).aplicado());
		int danoTotal = 0;
		for (LocalImpacto local : LocalImpacto.values()) {
			danoTotal += partida.dano("J1", local);
		}
		assertEquals(3, danoTotal, "sem sucessos de Navegação, todos os impactos da tempestade são aplicados");
		assertFalse(eventosComAcao(partida, "TEMPESTADE").isEmpty());
	}

	@Test
	void tempestadeReduzImpactosPorSucessosDeNavegacao() {
		String tempestade = FixtureFase10.evento("EV-TEMP5", EfeitoCarta.TEMPESTADE,
				"momento=\"DURANTE_TURNOS\"", FixtureFase10.parametro("intensidade", "5"));
		Partida partida = FixtureFase10.partida(
				Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.SUCESSO_1),
				FixtureFase10.EVENTO_NEUTRO, tempestade);

		assertTrue(partida.aplicarComando("J1", 1, mover("Z01", "")).aplicado());
		assertTrue(partida.aplicarComando("J1", 2, passar()).aplicado());
		assertTrue(partida.aplicarComando("J2", 1, passar()).aplicado());
		assertEquals(2, partida.rodada());
		assertTrue(partida.aplicarComando("J1", 3, passar()).aplicado());

		int danoTotal = 0;
		for (LocalImpacto local : LocalImpacto.values()) {
			danoTotal += partida.dano("J1", local);
		}
		assertEquals(2, danoTotal, "intensidade 5 menos 3 sucessos de Navegação");
		TestePericia teste = partida.testesPericia().stream()
				.filter(t -> t.pericia() == Pericia.NAVEGACAO && "TEMPESTADE".equals(t.contexto()))
				.findFirst().orElseThrow();
		assertEquals(3, teste.sucessos());
	}

	@Test
	void entradaSubstituicaoLimiteEPilhaDeNpcs() {
		Partida partida = FixtureFase10.partida(FixtureFase10.EVENTO_NEUTRO);
		partida.rodada();
		partida.inserirNpc(naval("NPC-FR-1", Nacao.FRANCA, "Z01"));
		partida.inserirNpc(naval("NPC-FR-2", Nacao.FRANCA, "Z02"));
		assertEquals("NPC-FR-2", partida.npcPorChave("NAVAL:FRANCA").orElseThrow().id());
		assertEquals(1, partida.pilhaNpc("NAVAL:FRANCA").size());
		assertEquals("NPC-FR-1", partida.pilhaNpc("NAVAL:FRANCA").get(0).id());
		assertEquals("Z01", partida.pilhaNpc("NAVAL:FRANCA").get(0).zonaId());

		partida.inserirNpc(pirata("NPC-PI-1", TipoNavio.ESCUNA, "Z03"));
		partida.inserirNpc(pirata("NPC-PI-2", TipoNavio.ESCUNA, "Z04"));
		partida.inserirNpc(pirata("NPC-PF-1", TipoNavio.FRAGATA, "Z05"));
		long piratas = partida.npcs().stream().filter(npc -> npc.categoria() == CategoriaNpc.PIRATA).count();
		assertEquals(2, piratas, "máximo de dois NPCs piratas: uma escuna e uma fragata");
		assertEquals("NPC-PI-2", partida.npcPorChave("PIRATA:ESCUNA").orElseThrow().id());
		assertEquals(1, partida.pilhaNpc("PIRATA:ESCUNA").size());
		assertEquals(1, partida.npcs().stream().filter(npc -> npc.categoria() == CategoriaNpc.NAVAL).count(),
				"máximo de um NPC naval por nação");

		assertTrue(partida.removerNpcDerrotado("NPC-FR-2"));
		assertEquals("NPC-FR-1", partida.npcPorChave("NAVAL:FRANCA").orElseThrow().id());
		assertTrue(partida.pilhaNpc("NAVAL:FRANCA").isEmpty());
		assertEquals("Z01", partida.npcPorChave("NAVAL:FRANCA").orElseThrow().zonaId(),
				"pilha preserva o estado anterior para retorno");
	}

	@Test
	void eventoDeNpcAgendaEntradaNoFimDaRodadaEPrespeitaGuerra() {
		String npcEvento = FixtureFase10.evento("EV-NPC", EfeitoCarta.NPC_ENTRADA, "", String.join("\n",
				FixtureFase10.npcFilho("NPC-NOVO", "Novo Capitão", CategoriaNpc.NAVAL, Nacao.FRANCA,
						TipoNavio.FRAGATA, "Z05", 3, 2, 2, 1),
				FixtureFase10.parametro("intensidade", "0")));
		Partida partida = FixtureFase10.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1),
				npcEvento, FixtureFase10.EVENTO_NEUTRO);
		partida.definirGuerra(Nacao.FRANCA, Nacao.HOLANDA);

		partida.rodada();
		assertTrue(partida.npcPorId("NPC-NOVO").isEmpty(), "entrada agendada ocorre só no fim da rodada");

		assertTrue(partida.aplicarComando("J1", 1, passar()).aplicado());
		assertTrue(partida.aplicarComando("J2", 1, passar()).aplicado());
		assertEquals(2, partida.rodada());
		Npc npc = partida.npcPorId("NPC-NOVO").orElseThrow();
		assertEquals("Z05", npc.zonaId());
		assertEquals(TipoNavio.MAN_O_WAR, npc.embarcacao(), "naval entra como Man-o-War se a nação está em guerra");
		assertNotNull(partida.npcPorChave("NAVAL:FRANCA").orElse(null));
	}

	@Test
	void prioridadeNavalComparaRecompensasEGuerraComDesempateAleatorio() {
		Partida partida = FixtureFase10.partidaCom4Jogadores(Dado.comSorteio(() -> FaceDado.SUCESSO_1),
				FixtureFase10.EVENTO_NEUTRO);
		partida.rodada();
		partida.inserirNpc(naval("NPC-FR", Nacao.FRANCA, "Z01"));
		for (String jogador : List.of("J1", "J2", "J3", "J4")) {
			posicionarNoMar(partida, jogador, "Z01");
		}
		partida.definirRecompensa("J1", Nacao.FRANCA, 2);
		partida.definirRecompensa("J2", Nacao.INGLATERRA, 1);
		partida.definirGuerra(Nacao.FRANCA, Nacao.HOLANDA);
		partida.definirAleatoriedade(new FixtureFase10.AleatoriedadeNeutra());

		assertEquals(List.of("J1", "J2", "J4"), partida.alvosEmPrioridade("NPC-FR"));
		Partida.ResultadoAtivacaoNpc mov = partida.ativarNpc("NPC-FR", Direcao.LESTE);
		assertEquals("J1", mov.alvoPerseguido());
		assertEquals("Z01", mov.zonaDestino());

		// Empate completo entre J1 e J2: o desempate usa a aleatoriedade injetada.
		partida.definirRecompensa("J2", Nacao.FRANCA, 2);
		partida.definirRecompensa("J2", Nacao.INGLATERRA, 0);
		partida.definirGuerra(Nacao.FRANCA, Nacao.HOLANDA);
		partida.definirAleatoriedade(new FixtureFase10.AleatoriedadeNeutra());
		assertEquals(List.of("J1", "J2"), partida.alvosEmPrioridade("NPC-FR").subList(0, 2));
		partida.definirAleatoriedade(new FixtureFase10.AleatoriedadeInversa());
		assertEquals(List.of("J2", "J1"), partida.alvosEmPrioridade("NPC-FR").subList(0, 2));
	}

	@Test
	void prioridadePirataComparaOuroECargaSemRevelarSegredos() {
		Partida partida = FixtureFase10.partidaCom4Jogadores(Dado.comSorteio(() -> FaceDado.SUCESSO_1),
				FixtureFase10.EVENTO_NEUTRO);
		partida.rodada();
		partida.inserirNpc(pirata("NPC-PI", TipoNavio.ESCUNA, "Z01"));
		for (String jogador : List.of("J1", "J2", "J3", "J4")) {
			posicionarNoMar(partida, jogador, "Z01");
		}
		definirEstado(partida, "J1", 0, List.of());
		definirEstado(partida, "J2", 10, List.of());
		definirEstado(partida, "J3", 10, List.of(new Carga("CARGA-01", "ACUCAR")));
		partida.definirRecompensa("J4", Nacao.FRANCA, 1);
		partida.definirAleatoriedade(new FixtureFase10.AleatoriedadeNeutra());

		List<String> prioridade = partida.alvosEmPrioridade("NPC-PI");
		assertEquals(List.of("J3", "J2", "J1"), prioridade);
		assertFalse(prioridade.contains("J4"), "NPC pirata não persegue capitão pirata");

		Partida.ResultadoAtivacaoNpc mov = partida.ativarNpc("NPC-PI", Direcao.LESTE);
		assertEquals("J3", mov.alvoPerseguido());
		String publica = partida.visaoPublicaPara("J1").paraJson().toString();
		assertFalse(publica.contains("\"ouro\":10"));
		assertFalse(publica.contains("CARGA-01"));
	}

	@Test
	void movimentoUsaFallbackHorarioQuandoDirecaoIndisponivelEPerseguicaoVenceDirecao() {
		Partida partida = FixtureFase10.partida(FixtureFase10.EVENTO_NEUTRO);
		partida.rodada();
		partida.inserirNpc(naval("NPC-FR", Nacao.FRANCA, "Z01"));

		Partida.ResultadoAtivacaoNpc fallback = partida.ativarNpc("NPC-FR", Direcao.NORTE);
		assertEquals(Direcao.LESTE, fallback.direcaoUsada());
		assertEquals("Z04", fallback.zonaDestino());
		assertNull(fallback.alvoPerseguido());

		partida.inserirNpc(naval("NPC-FR", Nacao.FRANCA, "Z01"));
		partida.definirRecompensa("J1", Nacao.FRANCA, 2);
		posicionarNoMar(partida, "J1", "Z02");
		Partida.ResultadoAtivacaoNpc perseguicao = partida.ativarNpc("NPC-FR", Direcao.LESTE);
		assertEquals("J1", perseguicao.alvoPerseguido());
		assertEquals("Z02", perseguicao.zonaDestino(), "perseguição tem prioridade sobre a direção");
		assertNull(perseguicao.direcaoUsada());
	}

	@Test
	void rastreioNavalUsaMaiorEntrePericiaERecompensaEExcecoesDeMultiplosNpcs() {
		Dado dado = Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.SUCESSO_2,
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1);
		Partida partida = FixtureFase10.partida(dado, FixtureFase10.EVENTO_NEUTRO);
		partida.rodada();
		partida.inserirNpc(naval("NPC-FR", Nacao.FRANCA, "Z01", 1));
		partida.definirRecompensa("J1", Nacao.FRANCA, 3);

		assertTrue(partida.aplicarComando("J1", 1, mover("Z01", "")).aplicado());
		assertEquals(1, partida.testesPericia().size());
		TestePericia teste = partida.testesPericia().get(0);
		assertEquals("NPC:NPC-FR", teste.jogadorId());
		assertEquals(Pericia.RASTREAR, teste.pericia());
		assertEquals(3, teste.valorPericia(), "maior entre Rastrear (1) e recompensa (3)");
		assertEquals(3, teste.quantidadeDados());
		assertEquals(1, partida.encontrosNpc().size());
		assertEquals("NPC-FR", partida.encontrosNpc().get(0).npcId());

		Partida segunda = FixtureFase10.partida(
				Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.SUCESSO_1),
				FixtureFase10.EVENTO_NEUTRO);
		segunda.rodada();
		segunda.inserirNpc(naval("NPC-FR", Nacao.FRANCA, "Z01", 2));
		segunda.definirRecompensa("J1", Nacao.FRANCA, 1);
		assertTrue(segunda.aplicarComando("J1", 1, mover("Z01", "")).aplicado());
		assertEquals(2, segunda.testesPericia().get(0).valorPericia(),
				"maior entre Rastrear (2) e recompensa (1)");
		assertEquals(2, segunda.testesPericia().get(0).quantidadeDados());

		Partida pirata = FixtureFase10.partida(Dado.comResultadosFixos(), FixtureFase10.EVENTO_NEUTRO);
		pirata.rodada();
		pirata.inserirNpc(naval("NPC-FR", Nacao.FRANCA, "Z01"));
		pirata.inserirNpc(pirata("NPC-PI", TipoNavio.ESCUNA, "Z01"));
		assertTrue(pirata.aplicarComando("J1", 1, mover("Z01", "")).aplicado());
		assertTrue(pirata.testesPericia().isEmpty(),
				"NPC pirata não rastreia em zona compartilhada com navio naval");

		Partida manOWar = FixtureFase10.partida(Dado.comResultadosFixos(), FixtureFase10.EVENTO_NEUTRO);
		manOWar.definirGuerra(Nacao.FRANCA, Nacao.INGLATERRA);
		manOWar.rodada();
		manOWar.inserirNpc(new Npc("NPC-FR", "Francês", CategoriaNpc.NAVAL, Nacao.FRANCA, TipoNavio.MAN_O_WAR,
				new Pericias(2, 2, 2, 0), "Z01", false));
		manOWar.inserirNpc(new Npc("NPC-EN", "Inglês", CategoriaNpc.NAVAL, Nacao.INGLATERRA, TipoNavio.MAN_O_WAR,
				new Pericias(2, 2, 2, 0), "Z01", false));
		manOWar.definirRecompensa("J1", Nacao.FRANCA, 2);
		manOWar.definirRecompensa("J1", Nacao.INGLATERRA, 2);
		assertTrue(manOWar.aplicarComando("J1", 1, mover("Z01", "")).aplicado());
		assertTrue(manOWar.testesPericia().isEmpty(),
				"dois Man-o-Wars associados à guerra na mesma zona não rastreiam");
	}

	@Test
	void entradaEmZonaComPirataQueRastreiaSinalizaInterrupcaoDoMovimento() {
		Partida partida = FixtureFase10.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1),
				FixtureFase10.EVENTO_NEUTRO);
		partida.rodada();
		partida.inserirNpc(pirata("NPC-PI", TipoNavio.ESCUNA, "Z01"));

		Partida.ResultadoComando movimento = partida.aplicarComando("J1", 1, mover("Z01", ""));

		assertTrue(movimento.resultado().getBoolean("movimentoInterrompido").orElse(false));
		assertTrue(partida.emCombate());
		assertEquals("Z01", partida.posicaoNavio("J1").zonaId());
		assertEquals(2, partida.acoesRestantes());
	}

	@Test
	void ordemDasBatalhasDeVariosNpcsHostisUEscolhidaAleatoriamente() {
		String[] cenarios = { "NEUTRA", "INVERSA" };
		for (String cenario : cenarios) {
			Partida partida = FixtureFase10.partida(Dado.comResultadosFixos(FaceDado.SUCESSO_1,
					FaceDado.SUCESSO_1, FaceDado.SUCESSO_2, FaceDado.SUCESSO_2), FixtureFase10.EVENTO_NEUTRO);
			partida.rodada();
			partida.inserirNpc(naval("NPC-FR", Nacao.FRANCA, "Z01"));
			partida.inserirNpc(naval("NPC-EN", Nacao.INGLATERRA, "Z01"));
			partida.definirRecompensa("J1", Nacao.FRANCA, 1);
			partida.definirRecompensa("J1", Nacao.INGLATERRA, 1);
			partida.definirAleatoriedade("INVERSA".equals(cenario)
					? new FixtureFase10.AleatoriedadeInversa()
					: new FixtureFase10.AleatoriedadeNeutra());

			assertTrue(partida.aplicarComando("J1", 1, mover("Z01", "")).aplicado());
			List<String> ordem = partida.encontrosNpc().stream().map(Partida.EncontroNpc::npcId).toList();
			List<String> esperada = "INVERSA".equals(cenario) ? List.of("NPC-EN", "NPC-FR")
					: List.of("NPC-FR", "NPC-EN");
			assertEquals(esperada, ordem, "ordem das batalhas é sorteada (" + cenario + ")");
			assertEquals(List.of(1, 2), partida.encontrosNpc().stream().map(Partida.EncontroNpc::ordem).toList());
		}
	}

	@Test
	void controleDeNpcPorOutroJogadorValidaFugaDesconexaoERestauraDano() {
		Partida partida = FixtureFase10.partida(FixtureFase10.EVENTO_NEUTRO);
		partida.rodada();
		partida.inserirNpc(pirata("NPC-PI", TipoNavio.ESCUNA, "Z01"));

		ControleNpc controle = partida.designarControleNpc("NPC-PI", "J2", "J1");
		assertEquals("J2", controle.controladorId());
		assertEquals("J1", controle.oponenteId());
		RegraJogoException oponente = assertThrows(RegraJogoException.class,
				() -> partida.designarControleNpc("NPC-PI", "J1", "J1"));
		assertEquals(RegraJogoException.CONTROLADOR_INVALIDO, oponente.codigo());

		partida.validarEscolhaNpc("NPC-PI", ControleNpc.ACAO_FUGIR, 1, 5);
		RegraJogoException fugaProibida = assertThrows(RegraJogoException.class,
				() -> partida.validarEscolhaNpc("NPC-PI", ControleNpc.ACAO_FUGIR, 1, 1));
		assertEquals(RegraJogoException.FUGA_NPC_PROIBIDA, fugaProibida.codigo());

		partida.marcarControladorNpcDesconectado("NPC-PI");
		RegraJogoException aguardando = assertThrows(RegraJogoException.class,
				() -> partida.validarEscolhaNpc("NPC-PI", ControleNpc.ACAO_ATIRAR, 1, 5));
		assertEquals(RegraJogoException.AGUARDANDO_CONTROLADOR, aguardando.codigo());
		assertEquals("NPC-PI", partida.controleNpc("NPC-PI").orElseThrow().npcId(),
				"desconexão não reatribui automaticamente nem cria bot");
		partida.reconectarControladorNpc("NPC-PI");
		partida.validarEscolhaNpc("NPC-PI", ControleNpc.ACAO_ATIRAR, 1, 5);

		Npc npc = partida.npcPorId("NPC-PI").orElseThrow();
		npc.aplicarDano(LocalImpacto.CANHOES, 1);
		assertEquals(0, npc.canhoesAtuais());
		partida.restaurarDanosNpcSobrevivente("NPC-PI");
		assertEquals(1, npc.canhoesAtuais(), "dano do NPC sobrevivente é restaurado para o próximo combate");
	}

	@Test
	void pragaSorteiaDemandasEBloqueiaPortoCorrespondente() {
		String praga = FixtureFase10.evento("EV-PRAGA", EfeitoCarta.PRAGA,
				"momento=\"DURANTE_TURNOS\"", FixtureFase10.parametro("fichas", "4"));
		Partida partida = FixtureFase10.partida(praga);
		int reservaAntes = partida.preparacao().demandasReserva().size();

		partida.rodada();

		Partida.ResolucaoEvento resolucao = partida.ultimaResolucaoEvento().orElseThrow();
		assertTrue(resolucao.aplicado());
		assertTrue(partida.eventoAtual().orElseThrow().confirmado());
		assertEquals(reservaAntes - 4, partida.preparacao().demandasReserva().size(),
				"fichas sorteadas ficam fora da reserva durante o efeito");
		assertEquals(1, partida.dano("J1", LocalImpacto.TRIPULACAO),
				"capitão já no porto bloqueado recebe impacto em tripulação no início do turno");
		assertFalse(partida.visaoPublicaPara("J1").paraJson().toString().contains("FICHA-DEMANDA-17"));

		assertTrue(partida.aplicarComando("J1", 1, mover("Z01", "")).aplicado());
		RegraJogoException bloqueio = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 2, mover("Z01", "P01")));
		assertEquals(RegraJogoException.PORTO_BLOQUEADO, bloqueio.codigo());

		assertTrue(partida.aplicarComando("J1", 3, passar()).aplicado());
		assertTrue(partida.aplicarComando("J2", 1, passar()).aplicado());
		assertEquals(2, partida.rodada());
		assertEquals(reservaAntes, partida.preparacao().demandasReserva().size(),
				"fichas sorteadas retornam à reserva ao fim do efeito");
	}

	@Test
	void pragaComTripulacaoJaDestruidaNaoReduzAbaixoDeZero() {
		String praga = FixtureFase10.evento("EV-PRAGA", EfeitoCarta.PRAGA,
				"momento=\"DURANTE_TURNOS\"", FixtureFase10.parametro("fichas", "4"));
		Partida partida = FixtureFase10.partida(praga);
		partida.definirEstadoPrivado("J1",
				ObjetoJson.builder().put("tripulacaoAtual", BigDecimal.ZERO).build());

		partida.rodada();

		assertEquals(0, partida.tripulacaoAtual("J1"));
		assertTrue(eventosComAcao(partida, "EVENTO").stream()
				.anyMatch(evento -> evento.detalhePublico().contains("tripulação já destruída")));
	}

	@Test
	void clemenciaPorComandoEhPrivadaGratuitaEmAcoesEIdempotente() {
		String evento = FixtureFase10.evento("EV-CLEM", EfeitoCarta.CLEMENCIA,
				"momento=\"DURANTE_TURNOS\"", "");
		Partida partida = FixtureFase10.partida(evento, FixtureFase10.EVENTO_NEUTRO);
		partida.definirRecompensa("J1", Nacao.INGLATERRA, 1);
		partida.definirRecompensa("J1", Nacao.FRANCA, 1);
		partida.definirRecompensa("J2", Nacao.HOLANDA, 1);
		partida.rodada();
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().getObject("clemencia").orElseThrow()
				.getBoolean("disponivel").orElseThrow());
		assertFalse(partida.visaoPrivadaPara("J2").paraJson().getObject("clemencia").orElseThrow()
				.getBoolean("disponivel").orElseThrow());
		assertFalse(partida.visaoPublicaPara("J1").paraJson().contains("clemencia"));
		int acoes = partida.acoesRestantes();
		ObjetoJson comando = perdao("EV-CLEM", "INGLATERRA");
		assertTrue(partida.aplicarComando("J1", 1, comando).aplicado());
		assertTrue(partida.aplicarComando("J1", 1, comando).duplicado());
		assertEquals(acoes, partida.acoesRestantes());
		assertEquals(5, partida.ouro("J1"));
		assertEquals(0, partida.tabuleiro().recompensa("J1", Nacao.INGLATERRA));
		assertEquals(1, partida.tabuleiro().recompensa("J1", Nacao.FRANCA));
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().getObject("clemencia").orElseThrow()
				.getBoolean("usado").orElseThrow());
		assertEquals(RegraJogoException.EVENTO_INVALIDO,
				assertThrows(RegraJogoException.class,
						() -> partida.aplicarComando("J1", 2, perdao("EV-CLEM", "FRANCA"))).codigo());
		assertTrue(partida.aplicarComando("J1", 3, passar()).aplicado());
		assertTrue(partida.aplicarComando("J2", 1, perdao("EV-CLEM", "HOLANDA")).aplicado());
		assertEquals(5, partida.ouro("J2"));
		assertEquals(0, partida.tabuleiro().recompensa("J2", Nacao.HOLANDA));
	}

	@Test
	void clemenciaPorComandoRecusaTurnoInvalidoRecompensaInvalidaESaldoInsuficiente() {
		String evento = FixtureFase10.evento("EV-CLEM", EfeitoCarta.CLEMENCIA,
				"momento=\"DURANTE_TURNOS\"", "");
		Partida partida = FixtureFase10.partida(evento, FixtureFase10.EVENTO_NEUTRO);
		partida.definirRecompensa("J1", Nacao.INGLATERRA, 1);
		partida.definirRecompensa("J1", Nacao.FRANCA, 2);
		partida.definirRecompensa("J2", Nacao.HOLANDA, 1);
		partida.rodada();
		assertEquals(RegraJogoException.FORA_DO_TURNO, assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J2", 1, perdao("EV-CLEM", "HOLANDA"))).codigo());
		int sequencia = 1;
		for (String nacao : List.of("FRANCA", "ESPANHA", "INVALIDA")) {
			int numeroComando = sequencia++;
			assertEquals(RegraJogoException.RECOMPENSA_INVALIDA, assertThrows(RegraJogoException.class,
					() -> partida.aplicarComando("J1", numeroComando, perdao("EV-CLEM", nacao))).codigo());
		}
		assertEquals(RegraJogoException.EVENTO_INVALIDO, assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 4, perdao("EVENTO-ANTERIOR", "INGLATERRA"))).codigo());
		definirEstado(partida, "J1", 4, List.of());
		posicionarNoMar(partida, "J1", "Z01");
		assertFalse(partida.visaoPrivadaPara("J1").paraJson().getObject("clemencia").orElseThrow()
				.getBoolean("saldoSuficiente").orElseThrow());
		assertEquals(RegraJogoException.OURO_INSUFICIENTE, assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 5, perdao("EV-CLEM", "INGLATERRA"))).codigo());
		assertEquals(4, partida.ouro("J1"));
		assertEquals(1, partida.tabuleiro().recompensa("J1", Nacao.INGLATERRA));
		assertTrue(partida.aplicarComando("J1", 6, passar()).aplicado());
		assertTrue(partida.aplicarComando("J2", 2, passar()).aplicado());
		assertFalse(partida.visaoPrivadaPara("J1").paraJson().getObject("clemencia").isPresent());
		assertEquals(RegraJogoException.EVENTO_INVALIDO, assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 7, perdao("EV-CLEM", "INGLATERRA"))).codigo());
	}

	@Test
	void clemenciaPermiteUmPerdaoPorJogadorComCustoECondicaoDeRecompensa() {
		String clemencia = FixtureFase10.evento("EV-CLEM", EfeitoCarta.CLEMENCIA,
				"momento=\"DURANTE_TURNOS\"", "");
		Partida partida = FixtureFase10.partida(clemencia);
		partida.definirRecompensa("J1", Nacao.INGLATERRA, 1);
		partida.definirRecompensa("J2", Nacao.FRANCA, 2);

		partida.rodada();

		partida.pagarPerdao("J1", Nacao.INGLATERRA);
		assertEquals(0, partida.tabuleiro().recompensa("J1", Nacao.INGLATERRA));
		assertEquals(5, partida.ouro("J1"), "perdão custa 5 ouros");
		RegraJogoException repetido = assertThrows(RegraJogoException.class,
				() -> partida.pagarPerdao("J1", Nacao.INGLATERRA));
		assertEquals(RegraJogoException.EVENTO_INVALIDO, repetido.codigo());

		assertTrue(partida.aplicarComando("J1", 1, passar()).aplicado());
		RegraJogoException doisNiveis = assertThrows(RegraJogoException.class,
				() -> partida.pagarPerdao("J2", Nacao.FRANCA));
		assertEquals(RegraJogoException.RECOMPENSA_INVALIDA, doisNiveis.codigo());

		Partida semRecompensa = FixtureFase10.partida(clemencia);
		semRecompensa.rodada();
		semRecompensa.pagarPerdao("J1", Nacao.HOLANDA);
		assertEquals(0, semRecompensa.tabuleiro().recompensa("J1", Nacao.HOLANDA),
				"zero recompensas é aceito pela regra 'no máximo uma' e não altera a trilha");
		assertEquals(5, semRecompensa.ouro("J1"), "perdão custa 5 ouros mesmo sem recompensa");
		RegraJogoException repetidoSemRecompensa = assertThrows(RegraJogoException.class,
				() -> semRecompensa.pagarPerdao("J1", Nacao.HOLANDA));
		assertEquals(RegraJogoException.EVENTO_INVALIDO, repetidoSemRecompensa.codigo());
	}

	@Test
	void ataqueEmSanJuanTrocaControleDoPortoEDeslocaCapitaoNoInicioDoTurno() {
		String sanJuan = FixtureFase10.evento("EV-SANJUAN", EfeitoCarta.ATAQUE_SAN_JUAN,
				"momento=\"IMEDIATO\" local=\"P01\"", "");
		Partida partida = FixtureFase10.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1), sanJuan,
				FixtureFase10.EVENTO_NEUTRO);
		Nacao nacaoAnterior = partida.tabuleiro().porto("P01").nacao();

		partida.rodada();

		assertEquals(Nacao.INGLATERRA, partida.tabuleiro().porto("P01").nacao());
		assertEquals(PosicaoNavio.noMar("Z01"), partida.posicaoNavio("J1"),
				"capitão no porto é deslocado para o mar da zona no início do turno");

		assertTrue(partida.aplicarComando("J1", 1, mover("Z01", "P01")).aplicado(),
				"a carta permite retornar ao porto no próprio turno");
		assertEquals(PosicaoNavio.emPorto("Z01", "P01"), partida.posicaoNavio("J1"));
		assertTrue(partida.aplicarComando("J1", 2, passar()).aplicado());
		assertTrue(partida.aplicarComando("J2", 1, passar()).aplicado());
		assertEquals(2, partida.rodada());
		assertEquals(nacaoAnterior, partida.tabuleiro().porto("P01").nacao(),
				"controle temporário é restaurado ao fim da rodada");
	}

	@Test
	void muitoQuietoCompraDoisEventosEAplicaSoATempestadeMaisForte() {
		String muitoQuieto = FixtureFase10.evento("EV-QUIETO", EfeitoCarta.MUITO_QUIETO, "", "");
		String tempestade1 = FixtureFase10.evento("EV-T1", EfeitoCarta.TEMPESTADE,
				"momento=\"DURANTE_TURNOS\"", FixtureFase10.parametro("intensidade", "1"));
		String tempestade3 = FixtureFase10.evento("EV-T3", EfeitoCarta.TEMPESTADE,
				"momento=\"DURANTE_TURNOS\"", FixtureFase10.parametro("intensidade", "3"));
		Partida partida = FixtureFase10.partida(
				Dado.comResultadosFixos(FaceDado.UM, FaceDado.DOIS, FaceDado.TRES),
				muitoQuieto, tempestade1, tempestade3, FixtureFase10.EVENTO_NEUTRO);

		partida.rodada();

		List<Partida.ResolucaoEvento> resolucoes = partida.resolucoesEvento();
		assertTrue(resolucoes.stream().anyMatch(r -> "EV-T3".equals(r.eventoId()) && r.aplicado()));
		assertTrue(resolucoes.stream().anyMatch(r -> "EV-T1".equals(r.eventoId()) && !r.aplicado()));
		assertEquals(31, partida.preparacao().cartasRestantes(TipoCarta.EVENTO),
				"evento principal + dois comprados");

		assertTrue(partida.aplicarComando("J1", 1, mover("Z01", "")).aplicado());
		assertTrue(partida.aplicarComando("J1", 2, passar()).aplicado());
		int danoTotal = 0;
		for (LocalImpacto local : LocalImpacto.values()) {
			danoTotal += partida.dano("J1", local);
		}
		assertEquals(3, danoTotal, "apenas a tempestade de intensidade 3 é aplicada");
	}

	@Test
	void muitoQuietoAninhadoCompraEResolveNovosEventos() {
		String muitoQuieto = FixtureFase10.evento("EV-QUIETO", EfeitoCarta.MUITO_QUIETO, "", "");
		String aninhado = FixtureFase10.evento("EV-ANINHADO", EfeitoCarta.MUITO_QUIETO, "", "");
		String tempestade = FixtureFase10.evento("EV-T1", EfeitoCarta.TEMPESTADE,
				"momento=\"DURANTE_TURNOS\"", FixtureFase10.parametro("intensidade", "1"));
		Partida partida = FixtureFase10.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1),
				muitoQuieto, aninhado, tempestade, FixtureFase10.EVENTO_NEUTRO);

		partida.rodada();

		List<Partida.ResolucaoEvento> resolucoes = partida.resolucoesEvento();
		assertTrue(resolucoes.stream().anyMatch(r -> "EV-ANINHADO".equals(r.eventoId()) && r.aplicado()));
		assertTrue(resolucoes.stream().anyMatch(r -> "EV-T1".equals(r.eventoId()) && r.aplicado()));
		assertTrue(resolucoes.stream().anyMatch(r -> "EV-NEUTRO".equals(r.eventoId()) && r.aplicado()),
				"Muito quieto aninhado compra e resolve os dois eventos seguintes");
		assertEquals(29, partida.preparacao().cartasRestantes(TipoCarta.EVENTO),
				"evento principal + dois comprados por cada Muito quieto");
	}

	@Test
	void muitoQuietoResolvePrimeiroEventoQuandoBaralhoEsgotaEntreCompras() {
		String muitoQuieto = FixtureFase10.evento("EV-QUIETO", EfeitoCarta.MUITO_QUIETO, "", "");
		String tempestade = FixtureFase10.evento("EV-T1", EfeitoCarta.TEMPESTADE,
				"momento=\"DURANTE_TURNOS\"", FixtureFase10.parametro("intensidade", "1"));
		List<String> cartas = new ArrayList<>();
		for (int i = 1; i <= 32; i++) {
			cartas.add("<item id=\"EV-PH-" + i
					+ "\" data-placeholder=\"true\"><texto>[fixture] placeholder</texto></item>");
		}
		cartas.add(muitoQuieto);
		cartas.add(tempestade);
		Preparacao preparacao = FixtureFase10.preparacaoRevelada(List.of("J1", "J2"),
				cartas.toArray(String[]::new));
		while (preparacao.cartasRestantes(TipoCarta.EVENTO) > 2) {
			preparacao.comprarCarta(TipoCarta.EVENTO).orElseThrow();
		}
		Partida partida = new Partida("M-10", List.of("J1", "J2"), preparacao,
				Dado.comResultadosFixos(FaceDado.UM, FaceDado.DOIS, FaceDado.TRES));

		partida.rodada();

		List<Partida.ResolucaoEvento> resolucoes = partida.resolucoesEvento();
		assertTrue(resolucoes.stream().anyMatch(r -> "EV-QUIETO".equals(r.eventoId()) && r.aplicado()
				&& r.detalhe().contains("esgotado")));
		assertTrue(resolucoes.stream().anyMatch(r -> "EV-T1".equals(r.eventoId()) && r.aplicado()));
		assertEquals(0, preparacao.cartasRestantes(TipoCarta.EVENTO));
	}

	@Test
	void muitoQuietoAplicaAmbasTempestadesDeMesmaIntensidade() {
		String muitoQuieto = FixtureFase10.evento("EV-QUIETO", EfeitoCarta.MUITO_QUIETO, "", "");
		String tempestadeA = FixtureFase10.evento("EV-T2A", EfeitoCarta.TEMPESTADE,
				"momento=\"DURANTE_TURNOS\"", FixtureFase10.parametro("intensidade", "2"));
		String tempestadeB = FixtureFase10.evento("EV-T2B", EfeitoCarta.TEMPESTADE,
				"momento=\"DURANTE_TURNOS\"", FixtureFase10.parametro("intensidade", "2"));
		Partida partida = FixtureFase10.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1),
				muitoQuieto, tempestadeA, tempestadeB, FixtureFase10.EVENTO_NEUTRO);

		partida.rodada();

		List<Partida.ResolucaoEvento> resolucoes = partida.resolucoesEvento();
		assertTrue(resolucoes.stream().anyMatch(r -> "EV-T2A".equals(r.eventoId()) && r.aplicado()));
		assertTrue(resolucoes.stream().anyMatch(r -> "EV-T2B".equals(r.eventoId()) && r.aplicado()));
	}

	@Test
	void eventoMantidoPermaneceAtivoEEncerradoVaiParaODescarte() {
		String manter = FixtureFase10.evento("EV-MANTER", EfeitoCarta.TEMPESTADE,
				"momento=\"DURANTE_TURNOS\" manter=\"true\"", FixtureFase10.parametro("intensidade", "1"));
		Partida mantida = FixtureFase10.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1), manter,
				FixtureFase10.EVENTO_NEUTRO);
		mantida.rodada();
		assertTrue(mantida.aplicarComando("J1", 1, passar()).aplicado());
		assertTrue(mantida.aplicarComando("J2", 1, passar()).aplicado());
		assertEquals(2, mantida.rodada());
		assertTrue(mantida.eventosAtivos().stream().anyMatch(e -> e.id().equals("EV-MANTER")));
		assertEquals(0, mantida.preparacao().cartasEventoNoDescarte());

		String descartar = FixtureFase10.evento("EV-DESCARTAR", EfeitoCarta.FORTE_NO_CRIME, "", "");
		Partida descartada = FixtureFase10.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1), descartar,
				FixtureFase10.EVENTO_NEUTRO);
		descartada.rodada();
		assertTrue(descartada.aplicarComando("J1", 1, passar()).aplicado());
		assertTrue(descartada.aplicarComando("J2", 1, passar()).aplicado());
		assertTrue(descartada.eventosAtivos().isEmpty());
		assertEquals(1, descartada.preparacao().cartasEventoNoDescarte());
	}

	@Test
	void tempestadeExigeConfirmacaoDeTodosOsJogadoresAntesDeAvancarTurno() {
		String tempestade = FixtureFase10.evento("EV-TEMP-FEEDBACK", EfeitoCarta.TEMPESTADE,
				"momento=\"DURANTE_TURNOS\"", FixtureFase10.parametro("intensidade", "3"));
		Partida partida = FixtureFase10.partida(
				Dado.comResultadosFixos(FaceDado.UM, FaceDado.DOIS, FaceDado.TRES,
						FaceDado.UM, FaceDado.DOIS, FaceDado.TRES),
				FixtureFase10.EVENTO_NEUTRO, tempestade);

		assertTrue(partida.aplicarComando("J1", 1, mover("Z01", "")).aplicado());
		assertTrue(partida.aplicarComando("J1", 2, passar()).aplicado());
		assertTrue(partida.aplicarComando("J2", 1, passar()).aplicado());
		assertEquals(2, partida.rodada());
		assertTrue(partida.aplicarComando("J1", 3, passar()).aplicado());

		Partida.FeedbackEvento feedback = partida.feedbackEventoPendente();
		assertNotNull(feedback, "tempestade deve abrir feedback com rolagem");
		assertEquals("TEMPESTADE", feedback.tipo());
		assertFalse(feedback.escapou());
		assertEquals(3, feedback.locaisDano().size());
		assertNotNull(feedback.teste(), "rolagem de Navegação preservada");
		assertEquals("J1", feedback.jogadorAfetado());
		assertEquals(2, partida.rodada());
		assertEquals("J1", partida.jogadorAtivo(), "turno aguarda as confirmações");
		for (String jogador : List.of("J1", "J2")) {
			ObjetoJson privada = partida.visaoPrivadaPara(jogador).paraJson();
			ObjetoJson fb = privada.getObject("feedbackEvento").orElseThrow();
			assertEquals(feedback.id(), fb.getString("id").orElse(""));
			assertEquals("TEMPESTADE", fb.getString("tipo").orElse(""));
			assertEquals(3, fb.getObject("teste").orElseThrow().getArray("dados").orElseThrow().size());
		}
		assertThrows(RegraJogoException.class, () -> partida.aplicarComando("J2", 2, passar()),
				"comando comum é recusado enquanto o feedback está pendente");

		Partida.ResultadoComando confirmouJ1 = partida.aplicarComando("J1", 4,
				ObjetoJson.builder().put("acao", Partida.ACAO_CONFIRMAR_FEEDBACK)
						.put("feedbackId", feedback.id()).build());
		assertTrue(confirmouJ1.aplicado());
		assertFalse(confirmouJ1.resultado().getBoolean("todosConfirmaram").orElse(true));
		assertNotNull(partida.feedbackEventoPendente(), "aguarda os demais jogadores");
		assertNull(partida.feedbackPendentePara("J1"));
		assertNotNull(partida.feedbackPendentePara("J2"));
		assertEquals("J1", partida.jogadorAtivo(), "turno ainda não avançou");

		Partida.ResultadoComando confirmouJ2 = partida.aplicarComando("J2", 3,
				ObjetoJson.builder().put("acao", Partida.ACAO_CONFIRMAR_FEEDBACK)
						.put("feedbackId", feedback.id()).build());
		assertTrue(confirmouJ2.aplicado());
		assertTrue(confirmouJ2.resultado().getBoolean("todosConfirmaram").orElse(false));
		assertNull(partida.feedbackEventoPendente());
		assertEquals("J2", partida.jogadorAtivo(), "após a última confirmação o turno avança");
	}

}
