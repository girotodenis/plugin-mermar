package com.dsg.nexusmod.mermar.dominio.preparacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.Aleatoriedade;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Ficha;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class MesaInicialTest {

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

	@Test
	void distribuiMesaEConsultasSaoImutaveis() {
		Catalogo catalogo = CatalogoXml.carregar();
		Baralhos baralhos = new Baralhos(catalogo, new AleatoriedadeInvertida());
		List<String> portos = List.of("P01", "P02");
		List<String> zonas = List.of("Z01", "Z02");
		MesaInicial mesa = new MesaInicial(baralhos, portos, zonas, 2);

		assertEquals(portos, List.copyOf(mesa.demandaPorPorto().keySet()));
		assertEquals(portos, List.copyOf(mesa.modificacaoPorPorto().keySet()));
		assertEquals(zonas, List.copyOf(mesa.mercadorPorZona().keySet()));
		assertEquals(2, mesa.missoesReveladas().size());
		assertEquals(catalogo.cartas(TipoCarta.MISSAO).size() - 2, baralhos.cartasRestantes(TipoCarta.MISSAO));
		assertThrows(UnsupportedOperationException.class, () -> mesa.demandaPorPorto().clear());
		assertThrows(UnsupportedOperationException.class, () -> mesa.missoesReveladas().add(null));
	}

	@Test
	void trocaDemandaRevelaMissaoERemoveModificacao() {
		Catalogo catalogo = CatalogoXml.carregar();
		Baralhos baralhos = new Baralhos(catalogo, new AleatoriedadeInvertida());
		MesaInicial mesa = new MesaInicial(baralhos, List.of("P01", "P02"), List.of("Z01", "Z02"), 2);

		Ficha antiga = mesa.demandaPorPorto().get("P01");
		Ficha nova = mesa.trocarDemandaDoPorto("P01", baralhos).orElseThrow();
		assertNotEquals(antiga.id(), nova.id());
		assertEquals(nova.id(), mesa.demandaPorPorto().get("P01").id());

		while (mesa.trocarDemandaDoPorto("P01", baralhos).isPresent()) {
			// esgota a reserva de demandas
		}
		assertFalse(mesa.demandaPorPorto().containsKey("P01"));

		mesa.removerModificacaoDoPorto("P01");
		assertFalse(mesa.modificacaoPorPorto().containsKey("P01"));

		Carta missao = mesa.revelarMissao(baralhos).orElseThrow();
		assertEquals(3, mesa.missoesReveladas().size());
		assertEquals(missao.id(), mesa.missoesReveladas().get(2).id());
	}
}
