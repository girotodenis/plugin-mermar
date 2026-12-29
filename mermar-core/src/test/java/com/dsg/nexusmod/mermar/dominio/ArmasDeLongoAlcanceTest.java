package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.modificacao.ArmasDeLongoAlcance;

class ArmasDeLongoAlcanceTest {

	private static Partida partida(Navio j1, Navio j2, FaceDado... faces) {
		Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(faces));
		FixtureFase11.definirNavios(partida, j1, j2);
		return partida;
	}

	private static Navio navio(int rigidez, int carga, int tripulacao, int canhoes, int manobrabilidade) {
		return FixtureFase11.navio(rigidez, carga, tripulacao, canhoes, manobrabilidade);
	}

	@Test
	void disparoAntesDaPrimeiraRodadaInfligeUmImpactoPorSucesso() {
		Partida partida = partida(navio(4, 2, 2, 3, 4), navio(4, 4, 2, 1, 4),
				// 3 dados (1 por Canhão): 2 sucessos
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM,
				// 2 localizações de impacto: MASTROS
				FaceDado.DOIS, FaceDado.DOIS);
		FixtureFase11.definirModificacoes(partida, "J1", TipoModificacao.ARMAS_DE_LONGO_ALCANCE);

		Combate combate = partida.iniciarCombateNaval("J1", "J2");

		assertEquals(1, combate.rodada(), "os impactos antecedem a primeira rodada");
		assertEquals(2, partida.dano("J2", LocalImpacto.MASTROS));
		assertNotNull(partida.decisaoPendente());
		assertEquals("J1", partida.decisaoPendente().jogadorId());
		assertTrue(partida.decisaoPendente().opcoes().contains("ATIRAR"));
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "COMBATE_MODIFICACAO".equals(evento.acao())
						&& evento.detalhePublico().contains("Armas de longo alcance")));
	}

	@Test
	void semModificacaoNaoHaImpactoAntesDaPrimeiraRodada() {
		Partida partida = partida(navio(4, 2, 2, 3, 4), navio(4, 4, 2, 1, 4));

		Combate combate = partida.iniciarCombateNaval("J1", "J2");

		assertEquals(1, combate.rodada());
		assertEquals(0, partida.dano("J2", LocalImpacto.MASTROS));
		assertEquals(0, partida.dano("J2", LocalImpacto.TRIPULACAO));
		assertEquals("J1", partida.decisaoPendente().jogadorId());
	}

	@Test
	void estrategiaNaoDisparaEmAtaqueMercanteEBaneTiroDeCorrenteEEstilHacos() {
		ArmasDeLongoAlcance estrategia = ArmasDeLongoAlcance.INSTANCIA;
		assertTrue(estrategia.podeDispararAntes(ContextoUso.COMBATE_NAVAL));
		assertFalse(estrategia.podeDispararAntes(ContextoUso.ATAQUE_MERCANTE));
		assertFalse(estrategia.podeDispararAntes(ContextoUso.COMBATE_TRIPULACAO));
		assertEquals(4, estrategia.dadosDisparo(4));
		assertEquals(0, estrategia.dadosDisparo(-1));
		assertEquals(Set.of(ArmasEspeciais.Tipo.TIROS_DE_CORRENTE.name(),
				ArmasEspeciais.Tipo.TIROS_DE_ESTILHACOS.name()), estrategia.armasEspeciaisBanidas());
	}
}
