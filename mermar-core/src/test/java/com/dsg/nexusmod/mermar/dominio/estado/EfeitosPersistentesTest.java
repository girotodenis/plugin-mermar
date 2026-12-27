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
}
