package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

class PartidaTest {

	private static Partida partida() {
		return new Partida("M-1", List.of("J1", "J2"));
	}

	private static ObjetoJson comando(String acao) {
		return ObjetoJson.builder().put("acao", acao).build();
	}

	@Test
	void aplicaComandosEmOrdemEUmaUnicaVezPorSequencia() {
		Partida partida = partida();
		Partida.ResultadoComando primeiro = partida.aplicarComando("J1", 1, comando("MOVER"));

		assertTrue(primeiro.aplicado());
		assertFalse(primeiro.duplicado());
		assertEquals(1, partida.totalEventos());
		assertEquals(1, partida.ultimaSequencia("J1"));

		Partida.ResultadoComando repetido = partida.aplicarComando("J1", 1, comando("MOVER"));
		assertFalse(repetido.aplicado());
		assertTrue(repetido.duplicado());
		assertEquals(primeiro.resultado(), repetido.resultado());
		assertEquals(1, partida.totalEventos());

		RegraJogoException foraDeOrdem = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 3, comando("MOVER")));
		assertEquals(RegraJogoException.FORA_DE_ORDEM, foraDeOrdem.codigo());
		assertEquals(1, partida.totalEventos());
		assertEquals(1, partida.ultimaSequencia("J1"));

		assertTrue(partida.aplicarComando("J1", 2, comando("PORT0")).aplicado());
		assertTrue(partida.aplicarComando("J2", 1, comando("RASTREAR")).aplicado());
		assertEquals(3, partida.totalEventos());
		assertEquals(List.of(1L, 2L), partida.eventos().stream()
				.filter(evento -> evento.jogadorId().equals("J1")).map(Partida.Evento::sequencia).toList());
	}

	@Test
	void decisaoPendenteAguardaSemAvancarEConsomeSequenciaRecusada() {
		Partida partida = partida();
		partida.definirDecisaoPendente("D1", "J1", "Escolher rota", List.of("Norte", "Sul"));
		assertTrue(partida.visaoPara("J1").contains("decisaoPendente"));
		assertFalse(partida.visaoPara("J2").contains("decisaoPendente"));
		assertEquals("J1", partida.visaoPara("J2").getString("aguardandoJogador").orElseThrow());

		RegraJogoException bloqueado = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J2", 1, comando("MOVER")));
		assertEquals(RegraJogoException.AGUARDANDO_DECISAO, bloqueado.codigo());
		assertEquals(0, partida.totalEventos());
		assertNotNull(partida.decisaoPendente());

		RegraJogoException decisaoErrada = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 1,
						ObjetoJson.builder().put("acao", Partida.ACAO_RESOLVER_DECISAO)
								.put("decisaoId", "D-ERRADA").build()));
		assertEquals(RegraJogoException.AGUARDANDO_DECISAO, decisaoErrada.codigo());

		Partida.ResultadoComando resolvido = partida.aplicarComando("J1", 2,
				ObjetoJson.builder().put("acao", Partida.ACAO_RESOLVER_DECISAO).put("decisaoId", "D1").build());
		assertTrue(resolvido.aplicado());
		assertNull(partida.decisaoPendente());
		assertEquals(1, partida.totalEventos());

		assertTrue(partida.aplicarComando("J2", 2, comando("MOVER")).aplicado());
		assertEquals(2, partida.totalEventos());
	}

	@Test
	void resolverDecisaoValidaAlvo() {
		Partida partida = partida();
		partida.definirDecisaoPendente("D1", "J1", "Escolher", List.of("A", "B"));
		assertThrows(RegraJogoException.class, () -> partida.resolverDecisao("D2", "J1"));
		assertThrows(RegraJogoException.class, () -> partida.resolverDecisao("D1", "J2"));
		partida.resolverDecisao("D1", "J1");
		assertNull(partida.decisaoPendente());
	}

	@Test
	void visaoAutorizadaExpoeSomenteOPrivadoDoProprioJogador() {
		Partida partida = partida();
		partida.definirEstadoPrivado("J1", ObjetoJson.builder().put("ouro", "99").put("segredo", "SEGREDO_A").build());
		partida.definirEstadoPrivado("J2", ObjetoJson.builder().put("carta", "SEGREDO_B").build());
		partida.aplicarComando("J1", 1,
				ObjetoJson.builder().put("acao", "X").put("segredo", "NAO_VAZAR_NO_EVENTO").build());

		String visaoJ1 = partida.visaoPara("J1").toString();
		String visaoJ2 = partida.visaoPara("J2").toString();
		assertTrue(visaoJ1.contains("SEGREDO_A"));
		assertFalse(visaoJ1.contains("SEGREDO_B"));
		assertTrue(visaoJ2.contains("SEGREDO_B"));
		assertFalse(visaoJ2.contains("SEGREDO_A"));
		assertFalse(visaoJ1.contains("NAO_VAZAR_NO_EVENTO"));
		assertFalse(visaoJ2.contains("NAO_VAZAR_NO_EVENTO"));
		assertEquals(ObjetoJson.builder().put("ouro", "99").put("segredo", "SEGREDO_A").build(),
				partida.visaoPara("J1").getObject("privado").orElseThrow());
	}

	@Test
	void rejeitaJogadorDesconhecidoESequenciaInvalida() {
		Partida partida = partida();
		RegraJogoException jogador = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J9", 1, comando("MOVER")));
		assertEquals(RegraJogoException.JOGADOR_DESCONHECIDO, jogador.codigo());
		RegraJogoException sequencia = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 0, comando("MOVER")));
		assertEquals(RegraJogoException.COMANDO_INVALIDO, sequencia.codigo());
	}
}
