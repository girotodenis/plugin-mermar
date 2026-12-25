package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.FixtureMapaOficial;

class RecompensaPremioTest {

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static RegraJogoException recusar(Partida partida, String jogador, ObjetoJson comando) {
		return assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando));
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

	@Test
	void recompensaPorNacaoLimitaEmCincoEDiferenciaAcaoHostilDePremio() {
		Partida partida = FixtureFase09.partida();
		assertEquals(1, partida.registrarRecompensaPorAcaoHostil("J1", "J2", Nacao.ESPANHA),
				"combate contra não pirata gera recompensa");
		assertEquals(1, partida.tabuleiro().recompensa("J1", Nacao.ESPANHA));
		assertTrue(partida.ehPirata("J1"));

		assertEquals(1, partida.adicionarRecompensa("J2", Nacao.FRANCA, 1, "teste"));
		assertTrue(partida.ehPirata("J2"));
		assertEquals(1, partida.registrarRecompensaPorAcaoHostil("J1", "J2", Nacao.ESPANHA),
				"pirata não gera nova recompensa por iniciar combate");
		assertEquals(1, partida.tabuleiro().recompensa("J1", Nacao.ESPANHA));
		assertEquals(2, partida.registrarRecompensaPorDerrotaNaval("J1", Nacao.ESPANHA),
				"derrotar embarcação naval gera outra recompensa mesmo após a do início do combate");

		for (int i = 0; i < 7; i++) {
			partida.registrarRecompensaPorDerrotaNaval("J1", Nacao.INGLATERRA);
		}
		assertEquals(Partida.LIMITE_RECOMPENSA_POR_NACAO, partida.tabuleiro().recompensa("J1", Nacao.INGLATERRA));
		ObjetoJson publica = partida.visaoPublicaPara("J1").paraJson();
		ObjetoJson trilha = publica.getObject("trilhaRecompensas").orElseThrow();
		assertTrue(trilha.getBoolean("implementado").orElse(false));
		assertEquals(5, trilha.getNumber("maximoPorNacao").orElseThrow().intValue());
		assertTrue(trilha.getObject("porJogador").orElseThrow().toString()
				.contains("INGLATERRA=5"));

		assertEquals(0, partida.removerRecompensa("J1", Nacao.INGLATERRA, 5));
		assertEquals(0, partida.tabuleiro().recompensa("J1", Nacao.INGLATERRA));
		assertTrue(partida.ehPirata("J1"), "ainda possui recompensa espanhola");
		partida.removerRecompensa("J1", Nacao.ESPANHA, 2);
		assertFalse(partida.ehPirata("J1"), "ao chegar a zero a recompensa é retirada");
	}

	@Test
	void proibicaoDePortoPorRecompensaRespeitaOrigemEPortRoyal() {
		Partida bloqueada = FixtureFase09.partida();
		bloqueada.tabuleiro().definirNacaoPorto("P02", Nacao.INGLATERRA);
		bloqueada.adicionarRecompensa("J1", Nacao.INGLATERRA, 1, "teste");
		assertTrue(enviar(bloqueada, "J1", mover("Z01", "")).aplicado());
		assertTrue(enviar(bloqueada, "J1", mover("Z02", "")).aplicado());
		RegraJogoException proibido = recusar(bloqueada, "J1", mover("Z02", "P02"));
		assertEquals(RegraJogoException.PORTO_PROIBIDO, proibido.codigo());
		assertEquals(PosicaoNavio.noMar("Z02"), bloqueada.posicaoNavio("J1"));
		assertEquals(1, bloqueada.acoesRestantes());

		Partida portRoyal = FixtureFase09.partida();
		portRoyal.tabuleiro().definirNacaoPorto("P02", Nacao.INGLATERRA);
		portRoyal.tabuleiro().definirNomePorto("P02", "Port Royal");
		portRoyal.adicionarRecompensa("J1", Nacao.INGLATERRA, 1, "teste");
		assertTrue(enviar(portRoyal, "J1", mover("Z01", "")).aplicado());
		assertTrue(enviar(portRoyal, "J1", mover("Z02", "")).aplicado());
		assertTrue(enviar(portRoyal, "J1", mover("Z02", "P02")).aplicado(),
				"Port Royal é exceção à proibição por recompensa");
		assertEquals(PosicaoNavio.emPorto("Z02", "P02"), portRoyal.posicaoNavio("J1"));

		Partida origem = FixtureFase09.partida();
		origem.tabuleiro().definirNacaoPorto("P01", Nacao.FRANCA);
		origem.adicionarRecompensa("J1", Nacao.FRANCA, 1, "teste");
		assertTrue(enviar(origem, "J1", mover("Z01", "")).aplicado());
		assertTrue(enviar(origem, "J1", mover("Z01", "P01")).aplicado(),
				"porto de origem é exceção confirmada");
	}

	@Test
	void proibicaoDePortoPorRecompensaConsomeNacionalidadeOficialDoMapa() {
		Partida partida = new Partida("M-02-MAPA", List.of("J1", "J2"),
				FixtureMapaOficial.preparacaoRevelada(
						FixtureMapaOficial.catalogoComCapitaesConfirmados("P01")));
		assertEquals(Nacao.ESPANHA, partida.tabuleiro().porto("P02").nacao());
		assertFalse(partida.tabuleiro().porto("P02").placeholder());
		partida.adicionarRecompensa("J1", Nacao.ESPANHA, 1, "teste");
		assertTrue(enviar(partida, "J1", mover("Z01", "")).aplicado());
		assertTrue(enviar(partida, "J1", mover("Z02", "")).aplicado());
		RegraJogoException proibido = recusar(partida, "J1", mover("Z02", "P02"));
		assertEquals(RegraJogoException.PORTO_PROIBIDO, proibido.codigo());

		Partida origem = new Partida("M-02-MAPA-ORIGEM", List.of("J1", "J2"),
				FixtureMapaOficial.preparacaoRevelada(
						FixtureMapaOficial.catalogoComCapitaesConfirmados("P01")));
		origem.adicionarRecompensa("J1", Nacao.ESPANHA, 1, "teste");
		assertTrue(enviar(origem, "J1", mover("Z01", "")).aplicado());
		assertTrue(enviar(origem, "J1", mover("Z01", "P01")).aplicado(),
				"porto de origem continua sendo exceção com o mapa oficial");
	}

	@Test
	void premioPorDerrotarJogadorPirataRespeitaNiveisNacaoEPirata() {
		Partida partida = FixtureFase09.partida();
		partida.definirRecompensa("J2", Nacao.ESPANHA, 2);
		partida.definirRecompensa("J2", Nacao.INGLATERRA, 1);
		assertTrue(partida.ehPirata("J2"));
		assertEquals(15, partida.concederPremioDerrotaJogadorPirata("J1", "J2"));
		assertEquals(25, partida.ouro("J1"), "10 iniciais + 15 de prêmio (3 níveis x 5)");
		assertEquals(2, partida.tabuleiro().recompensa("J2", Nacao.ESPANHA),
				"prêmio é distinto de receber/reduzir recompensa");

		Partida naoPirata = FixtureFase09.partida();
		assertEquals(0, naoPirata.concederPremioDerrotaJogadorPirata("J1", "J2"));
		assertEquals(10, naoPirata.ouro("J1"));
	}

	@Test
	void premioElegivelRespeitaGuerraEmVigor() {
		Partida partida = FixtureFase09.partida();
		partida.definirRecompensa("J2", Nacao.ESPANHA, 2);
		partida.definirRecompensa("J2", Nacao.INGLATERRA, 1);
		partida.definirGuerra(Nacao.ESPANHA, Nacao.INGLATERRA);
		assertTrue(partida.emGuerra(Nacao.ESPANHA, Nacao.INGLATERRA));
		assertEquals(10, partida.concederPremioDerrotaJogadorPirata("J1", "J2"),
				"nível inglês inelegível para vencedor espanhol em guerra com a Inglaterra");
		assertEquals(20, partida.ouro("J1"));

		partida.encerrarGuerra(Nacao.ESPANHA, Nacao.INGLATERRA);
		assertFalse(partida.emGuerra(Nacao.ESPANHA, Nacao.INGLATERRA));
		partida.definirRecompensa("J2", Nacao.ESPANHA, 2);
		partida.definirRecompensa("J2", Nacao.INGLATERRA, 1);
		assertEquals(15, partida.concederPremioDerrotaJogadorPirata("J1", "J2"));
	}

	@Test
	void premioPorNpcPirataDependeDoTipoEDaCondicaoDeNaoPirata() {
		Partida partida = FixtureFase09.partida();
		assertEquals(5, partida.concederPremioDerrotaNpcPirata("J1", TipoNavio.ESCUNA));
		assertEquals(15, partida.concederPremioDerrotaNpcPirata("J1", TipoNavio.FRAGATA));
		assertEquals(30, partida.ouro("J1"));
		assertEquals(0, partida.concederPremioDerrotaNpcPirata("J1", TipoNavio.CARAVELA));
		assertEquals(0, partida.concederPremioDerrotaNpcPirata("J1", TipoNavio.GALEAO));

		partida.adicionarRecompensa("J1", Nacao.FRANCA, 1, "teste");
		assertTrue(partida.ehPirata("J1"));
		assertEquals(0, partida.concederPremioDerrotaNpcPirata("J1", TipoNavio.ESCUNA),
				"pirata não recebe prêmio por NPC pirata");
	}
}
