package com.dsg.nexusmod.mermar.dominio.valor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PontosRecompensaTest {

	@Test
	void pontosAceitamNaoNegativosInclusiveAcimaDoLimitePorNacao() {
		assertEquals(0, PontosRecompensa.de(0).value());
		assertEquals(5, PontosRecompensa.de(5).value());
		assertEquals(6, PontosRecompensa.de(6).value(),
				"limite de 5 por nação é regra do agregado, não invariante do valor");
		assertEquals(Integer.MAX_VALUE, PontosRecompensa.de(Integer.MAX_VALUE).value());
	}

	@Test
	void pontosRejeitamNegativoIndicandoTipoEValor() {
		IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
				() -> PontosRecompensa.de(-1));
		assertTrue(erro.getMessage().contains("PontosRecompensa"), erro.getMessage());
		assertTrue(erro.getMessage().contains("-1"), erro.getMessage());
		assertThrows(IllegalArgumentException.class, () -> new PontosRecompensa(-Integer.MAX_VALUE));
	}

	@Test
	void pontosToStringDevolveOValorEPermiteRoundTrip() {
		PontosRecompensa pontos = PontosRecompensa.de(5);
		assertEquals("5", pontos.toString());
		assertEquals(pontos, PontosRecompensa.de(Integer.parseInt(pontos.toString())));
	}

	@Test
	void pontosSomaESubtraiSemMutarAsInstancias() {
		PontosRecompensa cinco = PontosRecompensa.de(5);
		PontosRecompensa dois = PontosRecompensa.de(2);
		assertEquals(PontosRecompensa.de(7), cinco.somar(dois));
		assertEquals(PontosRecompensa.de(3), cinco.subtrair(dois));
		assertEquals(5, cinco.value(), "operação pura não altera a instância original");
		assertEquals(2, dois.value());
	}

	@Test
	void pontosRejeitamResultadoNegativoENuloNasOperacoes() {
		IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
				() -> PontosRecompensa.de(1).subtrair(PontosRecompensa.de(2)));
		assertTrue(erro.getMessage().contains("PontosRecompensa"), erro.getMessage());
		assertTrue(erro.getMessage().contains("-1"), erro.getMessage());
		assertThrows(ArithmeticException.class,
				() -> PontosRecompensa.de(Integer.MAX_VALUE).somar(PontosRecompensa.de(1)));
		assertThrows(NullPointerException.class, () -> PontosRecompensa.de(1).somar(null));
		assertThrows(NullPointerException.class, () -> PontosRecompensa.de(1).subtrair(null));
	}

	@Test
	void pontosComparemPorValorDoRecordSemIgualdadeComIntOuString() {
		PontosRecompensa a = PontosRecompensa.de(3);
		PontosRecompensa b = PontosRecompensa.de(3);
		assertEquals(a, b);
		assertEquals(a.hashCode(), b.hashCode());
		assertNotEquals(a, PontosRecompensa.de(4));
		assertNotEquals(3, a);
		assertFalse(a.equals("3"));
	}
}
