package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class CombateNavalOrdemImpactosTest {

	@Test
	void tcBn01AplicaImpactosNumericosAntesDeAbrirEscolhaDaCaveira() {
		Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.UM, FaceDado.QUATRO, FaceDado.SUCESSO_1));
		FixtureFase11.definirNavios(partida,
				FixtureFase11.navio(3, 3, 3, 3, 4),
				FixtureFase11.navio(3, 1, 1, 1, 4));

		partida.iniciarCombateNaval("J1", "J2");
		assertTrue(FixtureFase11.responder(partida, "ATIRAR").aplicado());
		assertTrue(FixtureFase11.responder(partida, "ATIRAR").aplicado());

		assertNotNull(partida.decisaoPendente());
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_LOCAL_"),
				"a escolha de local da caveira só abre após os impactos numéricos");
		assertEquals("J2", partida.decisaoPendente().jogadorId());
		assertEquals(1, partida.dano("J2", LocalImpacto.CARGA));
		assertEquals(1, partida.dano("J2", LocalImpacto.CANHOES));
		assertEquals(2, partida.impactosCombateAtual().size());
		assertEquals(List.of(LocalImpacto.CARGA, LocalImpacto.CANHOES),
				partida.impactosCombateAtual().stream()
						.map(Partida.ImpactoCombate::localFinal)
						.toList());
		List<Partida.Evento> eventosImpacto = partida.eventos().stream()
				.filter(evento -> evento.acao().equals("COMBATE_IMPACTO"))
				.toList();
		assertEquals(2, eventosImpacto.size());
		assertTrue(eventosImpacto.get(0).detalhePublico().contains("CARGA"));
		assertTrue(eventosImpacto.get(1).detalhePublico().contains("CANHOES"));

		assertTrue(FixtureFase11.responder(partida, "MASTROS").aplicado());
		assertEquals(List.of(LocalImpacto.CARGA, LocalImpacto.CANHOES, LocalImpacto.MASTROS),
				partida.impactosCombateAtual().stream()
						.map(Partida.ImpactoCombate::localFinal)
						.toList());
		assertEquals(1, partida.dano("J2", LocalImpacto.MASTROS));
	}
}
