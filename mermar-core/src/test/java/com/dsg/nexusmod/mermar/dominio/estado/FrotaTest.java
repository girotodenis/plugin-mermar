package com.dsg.nexusmod.mermar.dominio.estado;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;

class FrotaTest {

	@Test
	void posicoesSaoAtualizadasPorOperacoesDeDominioSemExporMapaMutavel() {
		Frota frota = new Frota();
		assertNull(frota.posicao("J1"));

		frota.moverParaPorto("J1", "Z01", "P01");
		assertEquals(PosicaoNavio.emPorto("Z01", "P01"), frota.posicao("J1"));

		frota.moverParaMar("J1", "Z01");
		assertEquals(PosicaoNavio.noMar("Z01"), frota.posicao("J1"));

		PosicaoNavio destino = PosicaoNavio.emPorto("Z02", "P02");
		frota.moverPara("J1", destino);
		assertEquals(PosicaoNavio.emPorto("Z02", "P02"), frota.posicao("J1"));

		Map<String, PosicaoNavio> copia = frota.posicoes();
		assertThrows(UnsupportedOperationException.class, () -> copia.put("J2", PosicaoNavio.noMar("Z03")));
		assertNull(frota.posicao("J2"));

		assertTrue(frota.remover("J1"));
		assertNull(frota.posicao("J1"));
		assertTrue(frota.posicoes().isEmpty());
	}

	@Test
	void posicaoOuInicialSoCriaQuandoAusente() {
		Frota frota = new Frota();
		assertEquals(PosicaoNavio.emPorto("Z01", "P01"),
				frota.posicaoOuInicial("J1", () -> PosicaoNavio.emPorto("Z01", "P01")));
		assertEquals(PosicaoNavio.emPorto("Z01", "P01"),
				frota.posicaoOuInicial("J1", () -> PosicaoNavio.noMar("Z99")));
	}
}
