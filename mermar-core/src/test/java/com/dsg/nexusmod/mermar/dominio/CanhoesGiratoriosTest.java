package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CanhoesGiratoriosTest {

	private static Partida partida(Navio j1, Navio j2, FaceDado... faces) {
		Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(faces));
		FixtureFase11.definirNavios(partida, j1, j2);
		return partida;
	}

	private static Navio navio(int rigidez, int carga, int tripulacao, int canhoes, int manobrabilidade) {
		return FixtureFase11.navio(rigidez, carga, tripulacao, canhoes, manobrabilidade);
	}

	private static void declarar(Partida partida, String opcaoJ1, String opcaoJ2) {
		assertNotNull(partida.decisaoPendente());
		assertEquals("J1", partida.decisaoPendente().jogadorId());
		FixtureFase11.responder(partida, opcaoJ1);
		assertNotNull(partida.decisaoPendente());
		assertEquals("J2", partida.decisaoPendente().jogadorId());
		FixtureFase11.responder(partida, opcaoJ2);
	}

	@Test
	void abordadorComCanhoesGiratoriosZeraTripulacaoInimigaAntesDoCombate() {
		Partida partida = partida(navio(4, 2, 2, 1, 4), navio(4, 4, 1, 1, 4),
				// Rodada 1: J1 vence a navegação (2 sucessos x 0)
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				// Localização do impacto de J1 em J2: MASTROS
				FaceDado.DOIS,
				// Rodada 2: J1 vence a navegação e aborda
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				// Canhões giratórios de J1: 2 dados
				FaceDado.UM, FaceDado.DOIS);
		FixtureFase11.definirModificacoes(partida, "J1", TipoModificacao.CANHOES_GIRATORIOS);

		Combate combate = partida.iniciarCombateNaval("J1", "J2");
		declarar(partida, "ATIRAR", "ATIRAR");
		assertEquals(2, combate.rodada());
		declarar(partida, "ABORDAR", "ATIRAR");

		assertTrue(combate.encerrado());
		assertEquals(Combate.Desfecho.VITORIA_TRIPULACAO, combate.desfecho());
		assertEquals("J1", combate.vencedorId());
		assertEquals(0, partida.tripulacaoAtual("J2"));
		assertEquals(2, partida.tripulacaoAtual("J1"), "Canhões giratórios não ferem o próprio navio");
		Tripulacao tripulacao = partida.combatesTripulacao().get(0);
		assertTrue(tripulacao.encerrado());
		assertTrue(tripulacao.rodadas().isEmpty(),
				"o impacto de Canhões giratórios ocorre antes do combate de tripulação");
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "COMBATE_MODIFICACAO".equals(evento.acao())
						&& evento.detalhePublico().contains("Canhões giratórios")));
	}

	@Test
	void canhoesGiratoriosDoAlvoDaAbordagemTambemDisparaAntesDoCombate() {
		Partida partida = partida(navio(4, 2, 2, 1, 4), navio(4, 4, 2, 1, 4),
				// Rodada 1: J1 vence a navegação (2 sucessos x 0)
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				// Localização do impacto de J1 em J2: MASTROS
				FaceDado.DOIS,
				// Rodada 2: J1 vence a navegação e aborda
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				// Canhões giratórios do alvo (J2): 2 dados
				FaceDado.UM, FaceDado.DOIS,
				// Combate de tripulação: J1 2 dados, J2 2 dados
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2,
				FaceDado.UM, FaceDado.DOIS);
		FixtureFase11.definirModificacoes(partida, "J2", TipoModificacao.CANHOES_GIRATORIOS);

		Combate combate = partida.iniciarCombateNaval("J1", "J2");
		declarar(partida, "ATIRAR", "ATIRAR");
		declarar(partida, "ABORDAR", "ATIRAR");

		assertTrue(combate.encerrado());
		Tripulacao tripulacao = partida.combatesTripulacao().get(0);
		assertFalse(tripulacao.rodadas().isEmpty(), "o combate de tripulação acontece após o impacto");
		assertEquals(1, tripulacao.tripulacaoDe("J1"), "J1 perdeu 1 tripulante para Canhões giratórios");
		assertEquals("J1", combate.vencedorId(), "com 1 tripulante restante J1 ainda vence o combate");
		assertEquals(0, partida.tripulacaoAtual("J2"));
	}
}
