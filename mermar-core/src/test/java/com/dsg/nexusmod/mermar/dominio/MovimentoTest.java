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
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

class MovimentoTest {

	private static ObjetoJson mover(String zona, String porto) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("acao", Partida.ACAO_MOVER)
				.put("zona", zona);
		if (porto != null && !porto.isBlank()) {
			builder.put("porto", porto);
		}
		return builder.build();
	}

	private static ObjetoJson comando(String acao) {
		return ObjetoJson.builder().put("acao", acao).build();
	}

	private static PosicaoNavio posicaoPublica(ObjetoJson publica, String jogador) {
		return parsePosicao(publica.getObject("posicoes").orElseThrow().getObject(jogador).orElseThrow());
	}

	private static PosicaoNavio parsePosicao(ObjetoJson posicao) {
		return new PosicaoNavio(posicao.getString("zona").orElse(""), posicao.getString("porto").orElse(""),
				posicao.getString("local").orElse(""));
	}

	private static ObjetoJson portoPublico(ObjetoJson publica, String portoId) {
		for (ValorJson valor : publica.getArray("portos").orElseThrow().values()) {
			if (valor instanceof ObjetoJson porto && portoId.equals(porto.getString("id").orElse(""))) {
				return porto;
			}
		}
		throw new AssertionError("porto ausente na visão pública: " + portoId);
	}

	@Test
	void sequenciaPortoMarZonaPortoCustaTresAcoesEEncerraTurno() {
		Partida partida = FixtureFase06.partida();
		assertEquals(PosicaoNavio.emPorto("Z01", "P01"), partida.posicaoNavio("J1"));
		assertEquals("J1", partida.jogadorAtivo());
		assertEquals(3, partida.acoesRestantes());

		Partida.ResultadoComando primeira = partida.aplicarComando("J1", 1, mover("Z01", ""));
		assertTrue(primeira.aplicado());
		assertEquals(PosicaoNavio.noMar("Z01"), partida.posicaoNavio("J1"));
		assertEquals(2, partida.acoesRestantes());
		assertEquals("J1", partida.jogadorAtivo());

		assertTrue(partida.aplicarComando("J1", 2, mover("Z02", "")).aplicado());
		assertEquals(PosicaoNavio.noMar("Z02"), partida.posicaoNavio("J1"));
		assertEquals(1, partida.acoesRestantes());

		Partida.ResultadoComando terceira = partida.aplicarComando("J1", 3, mover("Z02", "P02"));
		assertTrue(terceira.aplicado());
		assertEquals(PosicaoNavio.emPorto("Z02", "P02"), partida.posicaoNavio("J1"));
		assertEquals("J2", partida.jogadorAtivo(), "três ações encerram o turno automaticamente");
		assertEquals(3, partida.acoesRestantes());
		assertEquals("J2", terceira.resultado().getString("jogadorAtivo").orElse(""));
		assertEquals(3, terceira.resultado().getNumber("acoesRestantes").orElseThrow().intValue());

		ObjetoJson publica = partida.visaoPublicaPara("J1").paraJson();
		assertEquals(PosicaoNavio.emPorto("Z02", "P02"), posicaoPublica(publica, "J1"));
		assertFalse(publica.toString().contains("CARGA"));
	}

	@Test
	void modificacoesDosPortosIniciaisJaEstaoReveladasParaTodosOsJogadores() {
		Partida partida = FixtureFase07.partida();
		Carta modificacaoP01 = partida.preparacao().modificacaoPorPorto().get("P01");
		Carta modificacaoP02 = partida.preparacao().modificacaoPorPorto().get("P02");
		Carta modificacaoP04 = partida.preparacao().modificacaoPorPorto().get("P04");
		assertNotNull(modificacaoP01);
		assertNotNull(modificacaoP02);
		assertNotNull(modificacaoP04);

		for (String jogador : List.of("J1", "J2")) {
			ObjetoJson publica = partida.visaoPublicaPara(jogador).paraJson();
			assertModificacaoRevelada(publica, "P01", modificacaoP01);
			assertModificacaoRevelada(publica, "P02", modificacaoP02);
			ObjetoJson oculta = portoPublico(publica, "P04").getObject("modificacao").orElseThrow();
			assertFalse(oculta.getBoolean("revelada").orElse(true));
			assertTrue(oculta.getBoolean("viradaParaBaixo").orElse(false));
			assertTrue(oculta.getString("id").orElse("").isEmpty());
		}
	}

	@Test
	void atracarNoPortoRevelaModificacaoParaTodosOsJogadores() {
		Partida partida = FixtureFase07.partida();
		Carta modificacaoP04 = partida.preparacao().modificacaoPorPorto().get("P04");
		assertNotNull(modificacaoP04);
		assertFalse(partida.tabuleiro().modificacaoRevelada("P04"));
		for (String jogador : List.of("J1", "J2")) {
			ObjetoJson publica = partida.visaoPublicaPara(jogador).paraJson();
			assertFalse(publica.toString().contains(modificacaoP04.id()));
			ObjetoJson modificacao = portoPublico(publica, "P04").getObject("modificacao").orElseThrow();
			assertFalse(modificacao.getBoolean("revelada").orElse(true));
			assertTrue(modificacao.getBoolean("viradaParaBaixo").orElse(false));
			assertTrue(modificacao.getString("id").orElse("").isEmpty());
		}

		assertTrue(partida.aplicarComando("J1", 1, mover("Z01", "")).aplicado());
		assertTrue(partida.aplicarComando("J1", 2, mover("Z04", "")).aplicado());
		assertTrue(partida.aplicarComando("J1", 3, mover("Z04", "P04")).aplicado());

		assertEquals(PosicaoNavio.emPorto("Z04", "P04"), partida.posicaoNavio("J1"));
		assertTrue(partida.tabuleiro().modificacaoRevelada("P04"));
		for (String jogador : List.of("J1", "J2")) {
			ObjetoJson publica = partida.visaoPublicaPara(jogador).paraJson();
			assertTrue(publica.toString().contains(modificacaoP04.id()),
					"modificação revelada para todos os jogadores assim que alguém atraca no porto");
			assertModificacaoRevelada(publica, "P04", modificacaoP04);
		}
	}

	private static void assertModificacaoRevelada(ObjetoJson publica, String portoId, Carta modificacao) {
		ObjetoJson json = portoPublico(publica, portoId).getObject("modificacao").orElseThrow();
		assertTrue(json.getBoolean("revelada").orElse(false));
		assertFalse(json.getBoolean("viradaParaBaixo").orElse(true));
		assertEquals(modificacao.id(), json.getString("id").orElse(""));
		assertFalse(json.getString("rotulo").orElse("").isBlank());
	}

	@Test
	void destinosDisponiveisRespeitamRestricoesSemConsumirSequencia() {
		Partida partida = partidaSemGuerraDoEvento();
		partida.definirRecompensa("J1", Nacao.ESPANHA, 2);
		assertEquals(List.of(PosicaoNavio.noMar("Z01")), partida.destinosMovimento("J1"));
		assertTrue(partida.aplicarComando("J1", 1, mover("Z01", "")).aplicado());
		assertTrue(partida.aplicarComando("J1", 2, mover("Z02", "")).aplicado());
		assertFalse(partida.destinosMovimento("J1").contains(PosicaoNavio.emPorto("Z02", "P02")));
		assertEquals(2, partida.ultimaSequencia("J1"));
		assertTrue(partida.destinosMovimento("J1").contains(PosicaoNavio.noMar("Z01")));
	}

	@Test
	void destinosInvalidosSaoRecusadosSemConsumirAcaoNemMover() {
		Partida partida = FixtureFase06.partida();

		RegraJogoException naoAdjacente = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 1, mover("Z03", "")));
		assertEquals(RegraJogoException.MOVIMENTO_INVALIDO, naoAdjacente.codigo());
		assertEquals(PosicaoNavio.emPorto("Z01", "P01"), partida.posicaoNavio("J1"));
		assertEquals(3, partida.acoesRestantes());

		RegraJogoException portoParaOutraZona = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 2, mover("Z02", "")));
		assertEquals(RegraJogoException.MOVIMENTO_INVALIDO, portoParaOutraZona.codigo());

		RegraJogoException portoParaPorto = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 3, mover("Z02", "P02")));
		assertEquals(RegraJogoException.MOVIMENTO_INVALIDO, portoParaPorto.codigo());

		RegraJogoException zonaDesconhecida = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 4, mover("Z99", "")));
		assertEquals(RegraJogoException.MOVIMENTO_INVALIDO, zonaDesconhecida.codigo());

		assertTrue(partida.aplicarComando("J1", 5, mover("Z01", "")).aplicado());
		assertEquals(2, partida.acoesRestantes());

		RegraJogoException mesmaZona = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 6, mover("Z01", "")));
		assertEquals(RegraJogoException.MOVIMENTO_INVALIDO, mesmaZona.codigo());

		RegraJogoException naoAdjacenteNoMar = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 7, mover("Z05", "")));
		assertEquals(RegraJogoException.MOVIMENTO_INVALIDO, naoAdjacenteNoMar.codigo());

		RegraJogoException portoDeOutraZona = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 8, mover("Z02", "P02")));
		assertEquals(RegraJogoException.MOVIMENTO_INVALIDO, portoDeOutraZona.codigo());
		assertEquals(PosicaoNavio.noMar("Z01"), partida.posicaoNavio("J1"));
		assertEquals(2, partida.acoesRestantes());

		assertTrue(partida.aplicarComando("J1", 9, mover("Z02", "")).aplicado());
		assertEquals(PosicaoNavio.noMar("Z02"), partida.posicaoNavio("J1"));
		assertEquals(1, partida.acoesRestantes());
		assertTrue(partida.aplicarComando("J1", 10, mover("Z02", "P02")).aplicado());
		assertEquals(PosicaoNavio.emPorto("Z02", "P02"), partida.posicaoNavio("J1"));
		assertEquals("J2", partida.jogadorAtivo());
	}

	@Test
	void portoProibidoPorRecompensaRespeitaOrigemEExcecaoConfigurada() {
		Partida origem = partidaSemGuerraDoEvento();
		origem.definirRecompensa("J1", Nacao.INGLATERRA, 2);
		assertEquals(2, origem.tabuleiro().recompensa("J1", Nacao.INGLATERRA));
		assertTrue(origem.aplicarComando("J1", 1, mover("Z01", "")).aplicado());
		Partida.ResultadoComando voltouOrigem = origem.aplicarComando("J1", 2, mover("Z01", "P01"));
		assertTrue(voltouOrigem.aplicado(), "porto de origem é exceção à proibição");
		assertEquals(PosicaoNavio.emPorto("Z01", "P01"), origem.posicaoNavio("J1"));

		Partida partida = partidaSemGuerraDoEvento();
		partida.definirRecompensa("J1", Nacao.ESPANHA, 2);
		assertTrue(partida.aplicarComando("J1", 1, mover("Z01", "")).aplicado());
		assertTrue(partida.aplicarComando("J1", 2, mover("Z02", "")).aplicado());
		RegraJogoException proibido = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 3, mover("Z02", "P02")));
		assertEquals(RegraJogoException.PORTO_PROIBIDO, proibido.codigo());
		assertEquals(PosicaoNavio.noMar("Z02"), partida.posicaoNavio("J1"));
		assertEquals(1, partida.acoesRestantes());

		Partida comExcecao = partidaSemGuerraDoEvento();
		comExcecao.definirRecompensa("J1", Nacao.ESPANHA, 1);
		comExcecao.definirGanchos(new GanchosPartida() {
			@Override
			public boolean excecaoPortoProibido(Partida p, String jogadorId, Porto porto) {
				return "P02".equals(porto.id());
			}
		});
		assertTrue(comExcecao.aplicarComando("J1", 1, mover("Z01", "")).aplicado());
		assertTrue(comExcecao.aplicarComando("J1", 2, mover("Z02", "")).aplicado());
		assertTrue(comExcecao.aplicarComando("J1", 3, mover("Z02", "P02")).aplicado());
		assertEquals(PosicaoNavio.emPorto("Z02", "P02"), comExcecao.posicaoNavio("J1"));
	}

	@Test
	void cargaExcedenteEDescartadaAoSairDoPorto() {
		Partida partida = FixtureFase06.partida();
		partida.definirEstadoPrivado("J1", ObjetoJson.builder()
				.put("carga", ListaJson.ofStrings(List.of("CARGA_A", "CARGA_B", "CARGA_C")))
				.put("segredo", "NAO_VAZAR")
				.build());
		assertEquals(2, partida.preparacao().navio("J1").carga(), "escuna tem capacidade 2");

		Partida.ResultadoComando saida = partida.aplicarComando("J1", 1, mover("Z01", ""));
		assertTrue(saida.aplicado());
		assertEquals(1, saida.resultado().getNumber("cargaDescartada").orElseThrow().intValue());
		ListaJson carga = partida.estadoPrivado("J1").getArray("carga").orElseThrow();
		assertEquals(2, carga.size());
		assertEquals("CARGA_A", carga.get(0).toJavaObject());
		assertEquals("CARGA_B", carga.get(1).toJavaObject());
		assertTrue(partida.estadoPrivado("J1").getString("segredo").isPresent());

		ObjetoJson publica = partida.visaoPublicaPara("J1").paraJson();
		assertFalse(publica.toString().contains("CARGA_A"));
		assertFalse(publica.toString().contains("CARGA_C"));
		assertFalse(publica.toString().contains("NAO_VAZAR"));
		assertTrue(publica.getArray("eventos").orElseThrow().toString().contains("carga excedente descartada: 1"));
		assertFalse(partida.visaoPublicaPara("J2").paraJson().toString().contains("CARGA_A"));

		assertTrue(partida.aplicarComando("J1", 2, mover("Z02", "")).aplicado());
		assertEquals(2, partida.estadoPrivado("J1").getArray("carga").orElseThrow().size(),
				"mar não altera carga sem saída de porto");
	}

	@Test
	void rastrearAplicaPericiaModificadoresERegistraTesteAuditavel() {
		Dado dado = Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.DOIS);
		Partida partida = FixtureFase06.partida(dado);
		partida.definirGanchos(new GanchosPartida() {
			@Override
			public List<TestePericia.Modificador> modificadoresTeste(Partida p, String jogadorId, Pericia pericia,
					String contexto) {
				return List.of(new TestePericia.Modificador("vantagem", 1));
			}
		});
		assertEquals(2, partida.preparacao().capitao("J1").valor(Pericia.RASTREAR));
		partida.registrarMovimento("J1", "Z01", "");
		partida.definirEstadoPrivado("J1", ObjetoJson.builder()
				.put("segredo", "SEGREDO_TESTE")
				.put("carga", ListaJson.ofStrings(List.of("CARGA_PRIVADA")))
				.build());

		Partida.ResultadoComando resultado = partida.aplicarComando("J1", 1, ObjetoJson.builder()
				.put("acao", Partida.ACAO_RASTREAR)
				.put("alvo", "MERCADOR-Z01")
				.build());
		assertTrue(resultado.aplicado());
		assertEquals(2, partida.acoesRestantes());
		assertEquals(1, partida.testesPericia().size());
		TestePericia teste = partida.testesPericia().get(0);
		assertEquals(3, teste.quantidadeDados(), "perícia 2 + modificador 1");
		assertEquals(2, teste.valorPericia());
		assertEquals(1, teste.totalModificadores());
		assertEquals(1, teste.sucessos());
		assertEquals(3, teste.somaNumerica());
		assertTrue(teste.sucesso());

		ObjetoJson publica = partida.visaoPublicaPara("J1").paraJson();
		ObjetoJson testeJson = publica.getArray("testesPericia").orElseThrow().values().stream()
				.filter(ObjetoJson.class::isInstance).map(ObjetoJson.class::cast).findFirst().orElseThrow();
		assertEquals(3, testeJson.getNumber("quantidadeDados").orElseThrow().intValue());
		assertEquals(1, testeJson.getNumber("sucessos").orElseThrow().intValue());
		assertEquals(3, testeJson.getArray("dados").orElseThrow().size());
		assertTrue(publica.getArray("eventos").orElseThrow().toString().contains("SUCESSO"));
		assertFalse(publica.toString().contains("SEGREDO_TESTE"));
		assertFalse(publica.toString().contains("CARGA_PRIVADA"));
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().toString().contains("SEGREDO_TESTE"));

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "encontro mercante provisório abre decisão de ataque");
		assertTrue(decisao.id().startsWith("MERCANTE_ATAQUE_"));
		assertTrue(partida.aplicarComando("J1", 2, ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", Partida.OPCAO_DEIXAR_PARTIR_MERCANTE)
				.build()).aplicado());

		RegraJogoException repetido = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 3, ObjetoJson.builder()
						.put("acao", Partida.ACAO_RASTREAR)
						.put("alvo", "MERCADOR-Z01")
						.build()));
		assertEquals(RegraJogoException.ALVO_REPETIDO, repetido.codigo());
		assertEquals(1, partida.testesPericia().size());

		Partida falha = FixtureFase06.partida(Dado.comResultadosFixos(FaceDado.UM, FaceDado.DOIS));
		falha.registrarMovimento("J1", "Z01", "");
		Partida.ResultadoComando resultadoFalha = falha.aplicarComando("J1", 1, comando(Partida.ACAO_RASTREAR));
		assertTrue(resultadoFalha.aplicado(), "falha no teste ainda consome a ação");
		assertEquals(2, falha.acoesRestantes());
		assertFalse(falha.testesPericia().get(0).sucesso());
		assertEquals(0, falha.testesPericia().get(0).sucessos());
	}

	@Test
	void entradaNoMarSuspendeNoPontoCertoERetomaSemRepetirAcao() {
		List<String> retomada = new ArrayList<>();
		Partida partida = FixtureFase06.partida();
		partida.definirGanchos(new GanchosPartida() {
			@Override
			public Optional<JanelaSuspensao> aoEntrarNoMar(Partida p, String jogadorId, PosicaoNavio origem,
					PosicaoNavio destino) {
				return Optional.of(new JanelaSuspensao("NPC-1", "J2", "Decidir rastreio do NPC",
						List.of("RASTREAR", "IGNORAR"), retomada::add));
			}
		});

		Partida.ResultadoComando movimento = partida.aplicarComando("J1", 1, mover("Z01", ""));
		assertTrue(movimento.aplicado());
		assertTrue(movimento.resultado().getBoolean("movimentoInterrompido").orElse(false));
		assertEquals(PosicaoNavio.noMar("Z01"), partida.posicaoNavio("J1"));
		assertEquals(2, partida.acoesRestantes());
		assertNotNull(partida.decisaoPendente());
		assertEquals("J2", partida.decisaoPendente().jogadorId());
		assertEquals("NPC-1", partida.decisaoPendente().id());
		assertTrue(retomada.isEmpty());

		RegraJogoException bloqueado = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 2, mover("Z02", "")));
		assertEquals(RegraJogoException.AGUARDANDO_DECISAO, bloqueado.codigo());

		partida.aplicarComando("J2", 1, ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", "NPC-1")
				.put("opcao", "IGNORAR")
				.build());
		assertNull(partida.decisaoPendente());
		assertEquals(List.of("IGNORAR"), retomada);
		assertEquals("J1", partida.jogadorAtivo());
		assertEquals(2, partida.acoesRestantes());
		assertEquals(PosicaoNavio.noMar("Z01"), partida.posicaoNavio("J1"));

		assertTrue(partida.aplicarComando("J1", 3, mover("Z02", "")).aplicado());
		assertEquals(PosicaoNavio.noMar("Z02"), partida.posicaoNavio("J1"));
	}

	@Test
	void rastrearNaTerceiraAcaoComSuspensaoSoAvancaTurnoDepoisDeResolver() {
		Dado dado = Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.SUCESSO_2);
		Partida partida = FixtureFase06.partida(dado);
		List<String> retomada = new ArrayList<>();
		partida.definirGanchos(new GanchosPartida() {
			@Override
			public Optional<JanelaSuspensao> aoRastrear(Partida p, String jogadorId, TestePericia teste) {
				return Optional.of(new JanelaSuspensao("COMBATE-1", "J2", "Escolher resposta ao rastreio",
						List.of("LUTAR", "FUGIR"), retomada::add));
			}
		});

		assertTrue(partida.aplicarComando("J1", 1, mover("Z01", "")).aplicado());
		assertTrue(partida.aplicarComando("J1", 2, mover("Z02", "")).aplicado());
		Partida.ResultadoComando rastreio = partida.aplicarComando("J1", 3, comando(Partida.ACAO_RASTREAR));
		assertTrue(rastreio.aplicado());
		assertEquals(0, partida.acoesRestantes());
		assertEquals("J1", partida.jogadorAtivo(), "turno suspenso não avança antes da escolha");
		assertEquals(1, partida.testesPericia().size());
		assertNotNull(partida.decisaoPendente());
		assertTrue(retomada.isEmpty());

		partida.aplicarComando("J2", 1, ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", "COMBATE-1")
				.put("opcao", "FUGIR")
				.build());
		assertEquals(List.of("FUGIR"), retomada);
		assertEquals(1, partida.testesPericia().size(), "rolagem não é repetida na retomada");
		assertEquals("J2", partida.jogadorAtivo());
		assertEquals(3, partida.acoesRestantes());
		assertEquals(2, partida.testesPericia().get(0).sucessos());

		// nenhum resultado fixo restante no Dado: qualquer nova rolagem falharia,
		// confirmando que a retomada não repetiu a rolagem já registrada
		partida.registrarMovimento("J2", "Z01", "");
		assertThrows(IllegalStateException.class,
				() -> partida.aplicarComando("J2", 2, comando(Partida.ACAO_RASTREAR)));
	}

	private static Partida partidaSemGuerraDoEvento() {
		Partida partida = FixtureFase06.partida();
		partida.rodada();
		partida.encerrarGuerra(Nacao.ESPANHA, Nacao.INGLATERRA);
		return partida;
	}
}
