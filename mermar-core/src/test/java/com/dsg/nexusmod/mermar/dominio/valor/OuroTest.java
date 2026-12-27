package com.dsg.nexusmod.mermar.dominio.valor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OuroTest {

	@Test
	void ouroAceitaZeroEPositivosAteOLimiteDoInt() {
		assertEquals(0, Ouro.de(0).value());
		assertEquals(10, Ouro.de(10).value());
		assertEquals(Integer.MAX_VALUE, Ouro.de(Integer.MAX_VALUE).value());
	}

	@Test
	void ouroRejeitaNegativoIndicandoTipoEValor() {
		IllegalArgumentException erro = assertThrows(IllegalArgumentException.class, () -> Ouro.de(-1));
		assertTrue(erro.getMessage().contains("Ouro"), erro.getMessage());
		assertTrue(erro.getMessage().contains("-1"), erro.getMessage());
		assertThrows(IllegalArgumentException.class, () -> new Ouro(-Integer.MAX_VALUE));
	}

	@Test
	void ouroToStringDevolveOValorEPermiteRoundTrip() {
		Ouro ouro = Ouro.de(47);
		assertEquals("47", ouro.toString());
		assertEquals(ouro, Ouro.de(Integer.parseInt(ouro.toString())));
	}

	@Test
	void ouroSomaESubtraiSemMutarAsInstancias() {
		Ouro dez = Ouro.de(10);
		Ouro cinco = Ouro.de(5);
		assertEquals(Ouro.de(15), dez.somar(cinco));
		assertEquals(Ouro.de(5), dez.subtrair(cinco));
		assertEquals(10, dez.value(), "operação pura não altera a instância original");
		assertEquals(5, cinco.value());
	}

	@Test
	void ouroRejeitaResultadoNegativoENuloNasOperacoes() {
		IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
				() -> Ouro.de(2).subtrair(Ouro.de(5)));
		assertTrue(erro.getMessage().contains("Ouro"), erro.getMessage());
		assertTrue(erro.getMessage().contains("-3"), erro.getMessage());
		assertThrows(ArithmeticException.class, () -> Ouro.de(Integer.MAX_VALUE).somar(Ouro.de(1)));
		assertThrows(NullPointerException.class, () -> Ouro.de(1).somar(null));
		assertThrows(NullPointerException.class, () -> Ouro.de(1).subtrair(null));
	}

	@Test
	void ouroComparaPorValorDoRecordSemIgualdadeComIntOuString() {
		Ouro a = Ouro.de(7);
		Ouro b = Ouro.de(7);
		assertEquals(a, b);
		assertEquals(a.hashCode(), b.hashCode());
		assertNotEquals(a, Ouro.de(8));
		assertNotEquals(7, a);
		assertFalse(a.equals("7"));
	}
}
