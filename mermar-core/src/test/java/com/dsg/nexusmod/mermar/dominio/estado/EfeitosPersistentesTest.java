package com.dsg.nexusmod.mermar.dominio.estado;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EfeitosPersistentesTest {

	@Test
	void protecaoSobreviventeEConsumidaUmaVez() {
		EfeitosPersistentes efeitos = new EfeitosPersistentes();
		efeitos.adicionarSobreviventeProtegido("J1");

		assertTrue(efeitos.removerSobreviventeProtegido("J1"));
		assertFalse(efeitos.removerSobreviventeProtegido("J1"));
	}

	@Test
	void bonusContrabandoEConsumidoNaPrimeiraVenda() {
		EfeitosPersistentes efeitos = new EfeitosPersistentes();
		efeitos.definirBonusContrabando("J1", 2);

		assertEquals(2, efeitos.removerBonusContrabando("J1"));
		assertNull(efeitos.removerBonusContrabando("J1"));
	}

	@Test
	void permissaoDeAcumularOuroPodeSerRevogada() {
		EfeitosPersistentes efeitos = new EfeitosPersistentes();
		efeitos.permitirAcumularOuroQualquerPorto("J1");

		assertTrue(efeitos.possuiAcumularOuroQualquerPorto("J1"));
		efeitos.removerAcumularOuroQualquerPorto("J1");
		assertFalse(efeitos.possuiAcumularOuroQualquerPorto("J1"));
	}

	@Test
	void retornoPortoOrigemESconsumidoUmaVez() {
		EfeitosPersistentes efeitos = new EfeitosPersistentes();
		efeitos.registrarRetornoPortoOrigem("J1", "P02");

		assertTrue(efeitos.possuiRetornoPortoOrigem("J1"));
		assertEquals("P02", efeitos.retornoPortoOrigem("J1").orElseThrow().portoOrigem());
		assertTrue(efeitos.removerRetornoPortoOrigem("J1"));
		assertFalse(efeitos.possuiRetornoPortoOrigem("J1"));
		assertFalse(efeitos.removerRetornoPortoOrigem("J1"));
		assertTrue(efeitos.retornoPortoOrigem("J1").isEmpty());
	}
}
