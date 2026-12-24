package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.Test;

class ModeloDominioTest {

	@Test
	void periciasAceitamAteCincoERejeitamForaDoLimite() {
		Pericias validas = new Pericias(5, 1, 4, 0);
		assertEquals(5, validas.valor(Pericia.NAVEGACAO));
		assertEquals(1, validas.valor(Pericia.RASTREAR));
		assertEquals(4, validas.valor(Pericia.LIDERANCA));
		assertEquals(0, validas.valor(Pericia.INFLUENCIA));

		assertThrows(IllegalArgumentException.class, () -> new Pericias(6, 1, 1, 1));
		assertThrows(IllegalArgumentException.class, () -> new Pericias(1, -1, 1, 1));
		assertEquals(Pericias.desconhecidas(), new Pericias(0, 0, 0, 0));
	}

	@Test
	void navioAceitaValorMaximoECobreLocaisDeImpacto() {
		Navio navio = new Navio("NAV-TESTE", TipoNavio.GALEAO, 4, 5, 4, 4, 2, false);
		assertEquals(4, navio.valorInicial(LocalImpacto.CASCO));
		assertEquals(4, navio.valorInicial(LocalImpacto.MASTROS));
		assertEquals(5, navio.valorInicial(LocalImpacto.CARGA));
		assertEquals(4, navio.valorInicial(LocalImpacto.TRIPULACAO));
		assertEquals(4, navio.valorInicial(LocalImpacto.CANHOES));

		Navio noLimite = new Navio("NAV-LIMITE", TipoNavio.MAN_O_WAR, 5, 5, 5, 5, 5, false);
		assertEquals(5, noLimite.manobrabilidade());

		assertThrows(IllegalArgumentException.class,
				() -> new Navio("NAV-EXCEDE", TipoNavio.ESCUNA, 6, 2, 2, 1, 4, false));
		assertThrows(IllegalArgumentException.class,
				() -> new Navio("NAV-EXCEDE", TipoNavio.ESCUNA, 2, 2, 2, 1, 6, false));
		assertThrows(IllegalArgumentException.class,
				() -> new Navio("NAV-NEGATIVO", TipoNavio.ESCUNA, 2, -1, 2, 1, 4, false));
	}

	@Test
	void enumsCobremOsComponentesOficiais() {
		assertEquals(EnumSet.of(Pericia.NAVEGACAO, Pericia.RASTREAR, Pericia.LIDERANCA, Pericia.INFLUENCIA),
				EnumSet.allOf(Pericia.class));
		assertEquals(EnumSet.of(LocalImpacto.CASCO, LocalImpacto.CARGA, LocalImpacto.MASTROS,
				LocalImpacto.TRIPULACAO, LocalImpacto.CANHOES), EnumSet.allOf(LocalImpacto.class));
		assertTrue(EnumSet.allOf(TipoNavio.class).containsAll(EnumSet.of(TipoNavio.ESCUNA, TipoNavio.CARAVELA,
				TipoNavio.FRAGATA, TipoNavio.GALEAO, TipoNavio.MAN_O_WAR)));
		assertTrue(TipoNavio.ESCUNA.escolhaInicial());
		assertTrue(TipoNavio.CARAVELA.escolhaInicial());
		assertFalse(TipoNavio.FRAGATA.escolhaInicial());
		assertEquals(EnumSet.of(TipoCarta.EVENTO, TipoCarta.GLORIA, TipoCarta.MISSAO, TipoCarta.RUMOR,
				TipoCarta.CARGA, TipoCarta.MODIFICACAO, TipoCarta.ARMA_ESPECIAL), EnumSet.allOf(TipoCarta.class));
		assertEquals(EnumSet.of(TipoFicha.DEMANDA, TipoFicha.MERCADOR, TipoFicha.RECOMPENSA, TipoFicha.MODIFICACAO,
				TipoFicha.ARMA_ESPECIAL), EnumSet.allOf(TipoFicha.class));
	}

	@Test
	void zonaMaritimaEPortoFormamEsqueletoImutavel() {
		List<String> adjacentes = new ArrayList<>(List.of("Z02", "Z03"));
		ZonaMaritima zona = new ZonaMaritima("Z01", "Zona placeholder", adjacentes, true, true);
		adjacentes.add("Z04");

		assertEquals(2, zona.adjacentes().size());
		assertTrue(zona.adjacenteA("Z02"));
		assertFalse(zona.adjacenteA("Z04"));
		assertThrows(UnsupportedOperationException.class, () -> zona.adjacentes().add("Z05"));

		Porto porto = new Porto("P01", "Porto placeholder", zona.id(), Nacao.DESCONHECIDA, true);
		assertEquals("Z01", porto.zonaId());
		assertEquals(Nacao.DESCONHECIDA, porto.nacao());
	}
}
