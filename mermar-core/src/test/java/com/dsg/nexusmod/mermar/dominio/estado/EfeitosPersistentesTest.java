package com.dsg.nexusmod.mermar.dominio.estado;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

	@Test
	void navioPreservadoPodeSerConfirmadoERemovidoUmaVez() {
		EfeitosPersistentes efeitos = new EfeitosPersistentes();
		efeitos.registrarNavioPreservado("J1", "CARTA-GLORIA-37", com.dsg.nexusmod.mermar.dominio.TipoNavio.CARAVELA,
				java.util.Map.of(com.dsg.nexusmod.mermar.dominio.LocalImpacto.CASCO, 2),
				com.dsg.nexusmod.mermar.dominio.PosicaoNavio.noMar("Z01"));

		assertTrue(efeitos.possuiNavioPreservado("J1"));
		EfeitosPersistentes.NavioPreservado pendente = efeitos.navioPreservado("J1").orElseThrow();
		assertFalse(pendente.confirmado());
		assertEquals("CARTA-GLORIA-37", pendente.cartaId());
		assertEquals(2, pendente.danos().get(com.dsg.nexusmod.mermar.dominio.LocalImpacto.CASCO).intValue());
		assertTrue(efeitos.confirmarNavioPreservado("J1"));
		assertTrue(efeitos.navioPreservado("J1").orElseThrow().confirmado());
		assertTrue(efeitos.removerNavioPreservado("J1"));
		assertFalse(efeitos.possuiNavioPreservado("J1"));
		assertFalse(efeitos.removerNavioPreservado("J1"));
		assertFalse(efeitos.confirmarNavioPreservado("J1"));
	}

	@Test
	void zonasTestadasMissaoNaoRepetemELimpamAoEncerrar() {
		EfeitosPersistentes efeitos = new EfeitosPersistentes();
		assertTrue(efeitos.registrarZonaTestadaMissao("J1", "M1", "Z02"));
		assertFalse(efeitos.registrarZonaTestadaMissao("J1", "M1", "Z02"));
		assertTrue(efeitos.registrarZonaTestadaMissao("J1", "M1", "Z01"));
		assertEquals(java.util.List.of("Z02", "Z01"),
				new java.util.ArrayList<>(efeitos.zonasTestadasMissao("J1", "M1")));
		assertTrue(efeitos.zonasTestadasMissao("J1", "M2").isEmpty());

		efeitos.limparZonasTestadasMissao("J1", "M1");

		assertTrue(efeitos.zonasTestadasMissao("J1", "M1").isEmpty());
		assertTrue(efeitos.registrarZonaTestadaMissao("J1", "M1", "Z02"));
	}
}
