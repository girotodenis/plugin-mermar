package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CombateTripulacaoCompletoTest {

	private static TestePericia rolar(String id, String jogador, int lideranca, FaceDado... faces) {
		return Tripulacao.executarTesteLideranca(id, jogador, lideranca,
				Dado.comResultadosFixos(faces), Combate.CONTEXTO_TRIPULACAO);
	}

	@Test
	void francesVenceCombateAposAbordagemComRerrolagensEDesempatePorSoma() {
		Tripulacao combate = new Tripulacao("Felipe", 3, 2, "Frances", 2, 3);

		Tripulacao.Rodada primeira = combate.resolverRodadaComTestes(
				rolar("R1-FELIPE", "Felipe", 2, FaceDado.SUCESSO_1, FaceDado.UM),
				rolar("R1-FRANCES", "Frances", 3,
						FaceDado.SUCESSO_1, FaceDado.SUCESSO_2, FaceDado.SUCESSO_1));

		assertEquals(1, primeira.testePrimeiro().sucessos());
		assertEquals(3, primeira.testeSegundo().sucessos());
		assertEquals(2, primeira.impactosSegundo(),
				"o dano de Frances é limitado aos dois tripulantes que tinha antes da rolagem");
		assertEquals(1, primeira.tripulacaoDepoisPrimeiro());
		assertEquals(1, primeira.tripulacaoDepoisSegundo());
		assertFalse(primeira.semVencedor());
		assertEquals(1, combate.rodadas().size());
		assertFalse(combate.encerrado());

		TestePericia rolagemInicialFelipe = rolar("R2-FELIPE", "Felipe", 2,
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2);
		TestePericia rolagemFrances = rolar("R2-FRANCES", "Frances", 3,
				FaceDado.SUCESSO_1, FaceDado.DOIS, FaceDado.TRES);
		assertEquals(2, rolagemInicialFelipe.sucessos());
		assertEquals(1, rolagemFrances.sucessos());
		assertEquals(5, rolagemFrances.somaNumerica());
		Tripulacao.Rodada resultadoProvisorio = Tripulacao.calcularRodada(2,
				"Felipe", 1, 2, "Frances", 1, 3, rolagemInicialFelipe, rolagemFrances);
		assertEquals(0, resultadoProvisorio.tripulacaoDepoisPrimeiro());
		assertEquals(0, resultadoProvisorio.tripulacaoDepoisSegundo());
		assertEquals("Felipe", resultadoProvisorio.vencedorId(),
				"antes das cartas, Felipe venceria pelo maior número de sucessos");

		// Frances rerrola a liderança de Felipe; Aprendiz Rápido copia a rerrolagem.
		TestePericia rerrolagemFelipePorFrances = rolar("R2-FELIPE-RERROLAGEM", "Felipe", 2,
				FaceDado.UM, FaceDado.UM);
		assertEquals(0, rerrolagemFelipePorFrances.sucessos());
		TestePericia rerrolagemFelipeFinal = rolar("R2-FELIPE-APRENDIZ", "Felipe", 2,
				FaceDado.SUCESSO_1, FaceDado.DOIS);
		assertEquals(1, rerrolagemFelipeFinal.sucessos());
		assertEquals(2, rerrolagemFelipeFinal.somaNumerica());

		Tripulacao.Rodada segunda = combate.resolverRodadaComTestes(rerrolagemFelipeFinal, rolagemFrances);

		assertEquals(1, segunda.testePrimeiro().sucessos());
		assertEquals(1, segunda.testeSegundo().sucessos());
		assertEquals(1, segunda.impactosPrimeiro());
		assertEquals(1, segunda.impactosSegundo());
		assertEquals(0, segunda.tripulacaoDepoisPrimeiro());
		assertEquals(0, segunda.tripulacaoDepoisSegundo());
		assertEquals(2, combate.rodadas().size());
		assertTrue(combate.encerrado());
		assertEquals(Tripulacao.Desfecho.VITORIA_SEGUNDO, combate.desfecho());
		assertEquals("Frances", combate.vencedorId());
		assertEquals("Felipe", combate.perdedorId());
		assertEquals(5, segunda.testeSegundo().somaNumerica());
		assertEquals(2, segunda.testePrimeiro().somaNumerica());
		assertTrue(TestePericia.compararParaDesempate(
				segunda.testeSegundo(), segunda.testePrimeiro()) > 0,
				"com a mesma quantidade de sucessos, Frances vence pela soma numérica maior");
	}
}
