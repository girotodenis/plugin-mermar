package com.dsg.nexusmod.mermar.dominio.preparacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.Aleatoriedade;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Ficha;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoFicha;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class BaralhosTest {

	private static final class AleatoriedadeInvertida implements Aleatoriedade {

		@Override
		public <T> void embaralhar(List<T> lista) {
			Collections.reverse(lista);
		}

		@Override
		public int proximoInt(int limite) {
			return 0;
		}
	}

	private static Baralhos baralhos(Catalogo catalogo) {
		return new Baralhos(catalogo, new AleatoriedadeInvertida());
	}

	@Test
	void eventoRecompostoDoDescarteReiniciaAsDisponibilidades() {
		Catalogo catalogo = CatalogoXml.carregar();
		Baralhos baralhos = baralhos(catalogo);
		Carta evento = baralhos.comprarCarta(TipoCarta.EVENTO).orElseThrow();
		assertTrue(baralhos.eventosUtilizados().contains(evento.id()));

		baralhos.descartarCarta(TipoCarta.EVENTO, evento);
		assertEquals(1, baralhos.cartasNoDescarte(TipoCarta.EVENTO));
		assertEquals(1, baralhos.embaralharDescarteEvento());
		assertTrue(baralhos.comprarCartaRecompondoDescarte(TipoCarta.EVENTO).isPresent());
		assertTrue(baralhos.eventosUtilizados().contains(evento.id()));
	}

	@Test
	void cargaRecompoeDoDescarteQuandoOBaralhoVazio() {
		Catalogo catalogo = CatalogoXml.carregar();
		Baralhos baralhos = baralhos(catalogo);
		int total = catalogo.cartas(TipoCarta.CARGA).size();
		List<Carta> compradas = new ArrayList<>();
		for (int i = 0; i < total; i++) {
			compradas.add(baralhos.comprarCartaCarga().orElseThrow());
		}
		assertEquals(0, baralhos.cartasRestantes(TipoCarta.CARGA));
		assertTrue(baralhos.comprarCartaCarga().isEmpty());

		Carta primeira = compradas.get(0);
		baralhos.descartarCarta(TipoCarta.CARGA, primeira);
		assertEquals(1, baralhos.cartasNoDescarte(TipoCarta.CARGA));
		assertEquals(primeira.id(), baralhos.comprarCartaCarga().orElseThrow().id());
		assertEquals(0, baralhos.cartasNoDescarte(TipoCarta.CARGA));
		assertTrue(baralhos.comprarCartaCarga().isEmpty());
	}

	@Test
	void eventoCompradoOuRetiradoFicaRegistradoComoUtilizado() {
		Catalogo catalogo = CatalogoXml.carregar();
		Baralhos baralhos = baralhos(catalogo);
		List<Carta> eventos = catalogo.cartas(TipoCarta.EVENTO);
		Carta comprado = baralhos.comprarCarta(TipoCarta.EVENTO).orElseThrow();
		assertEquals(eventos.size() - 1, baralhos.cartasRestantes(TipoCarta.EVENTO));
		assertTrue(baralhos.eventosUtilizados().contains(comprado.id()));

		Carta alvo = eventos.stream().filter(evento -> !evento.id().equals(comprado.id()))
				.findFirst().orElseThrow();
		assertTrue(baralhos.retirarCarta(TipoCarta.EVENTO, alvo.id()).isPresent());
		assertTrue(baralhos.eventosUtilizados().contains(alvo.id()));
		assertFalse(baralhos.cartasEventoDisponiveis().stream()
				.anyMatch(carta -> baralhos.eventosUtilizados().contains(carta.id())));
	}

	@Test
	void trocaDeDemandaConsomeReservaEDescartaAAntiga() {
		Catalogo catalogo = CatalogoXml.carregar();
		Baralhos baralhos = baralhos(catalogo);
		List<Ficha> demandas = catalogo.fichas(TipoFicha.DEMANDA);
		assertEquals(demandas.size(), baralhos.fichasRestantes(TipoFicha.DEMANDA));

		Ficha antiga = demandas.get(0);
		Ficha nova = baralhos.trocarDemanda(antiga).orElseThrow();
		assertNotEquals(antiga.id(), nova.id());
		assertEquals(demandas.size() - 1, baralhos.fichasRestantes(TipoFicha.DEMANDA));
		assertEquals(1, baralhos.fichasNoDescarte(TipoFicha.DEMANDA));

		Ficha anterior = nova;
		while (baralhos.fichasRestantes(TipoFicha.DEMANDA) > 0) {
			anterior = baralhos.trocarDemanda(anterior).orElseThrow();
		}
		assertTrue(baralhos.trocarDemanda(anterior).isEmpty());
		assertEquals(0, baralhos.fichasRestantes(TipoFicha.DEMANDA));
		assertEquals(demandas.size() + 1, baralhos.fichasNoDescarte(TipoFicha.DEMANDA));
	}

	@Test
	void descarteDeGloriaVoltaAoBaralhoEmbaralhado() {
		Catalogo catalogo = CatalogoXml.carregar();
		Baralhos baralhos = baralhos(catalogo);
		int total = catalogo.cartas(TipoCarta.GLORIA).size();
		Carta carta = baralhos.comprarCarta(TipoCarta.GLORIA).orElseThrow();
		assertEquals(total - 1, baralhos.cartasRestantes(TipoCarta.GLORIA));

		baralhos.descartarCarta(TipoCarta.GLORIA, carta);
		assertEquals(1, baralhos.cartasNoDescarte(TipoCarta.GLORIA));
		assertEquals(1, baralhos.embaralharDescarteGloria());
		assertEquals(0, baralhos.cartasNoDescarte(TipoCarta.GLORIA));
		assertEquals(total, baralhos.cartasRestantes(TipoCarta.GLORIA));
		assertEquals(0, baralhos.embaralharDescarteGloria());
	}
}
