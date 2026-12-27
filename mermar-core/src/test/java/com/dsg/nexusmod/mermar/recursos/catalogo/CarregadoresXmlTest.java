package com.dsg.nexusmod.mermar.recursos.catalogo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.MapaCatalogo;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class CarregadoresXmlTest {

	@Test
	void carregadoresPorArquivoReproduzemCadaComponenteDoCatalogo() {
		ClassLoader classLoader = Catalogo.class.getClassLoader();
		Catalogo catalogo = CatalogoXml.carregar(classLoader);
		Consumer<String> ignorar = aviso -> {
		};

		MapaCatalogo mapa = CarregadorMapaXml.carregar(classLoader, ignorar);
		assertEquals(catalogo.mapa(), mapa);

		CarregadorCapitaesXml.Resultado capitaes = CarregadorCapitaesXml.carregar(classLoader, mapa, ignorar);
		assertEquals(catalogo.quantidadeOficialCapitaes(), capitaes.quantidadeOficial());
		assertEquals(catalogo.capitaes(), capitaes.capitaes());

		CarregadorNaviosXml.Resultado navios = CarregadorNaviosXml.carregar(classLoader, ignorar);
		assertEquals(catalogo.quantidadeOficialNavios(), navios.quantidadeOficial());
		assertEquals(catalogo.navios(), navios.navios());

		CarregadorCartasXml.Resultado cartas = CarregadorCartasXml.carregar(classLoader, ignorar);
		assertEquals(catalogo.cartas(), cartas.cartas());
		assertEquals(catalogo.quantidadesOficiaisCartas(), cartas.quantidades());
		assertEquals(catalogo.dados().mercadoriaPorCarta(), cartas.mercadoriaPorCarta());
		assertEquals(catalogo.dados().modificacaoPorCarta(), cartas.modificacaoPorCarta());

		CarregadorFichasXml.Resultado fichas = CarregadorFichasXml.carregar(classLoader,
				Set.copyOf(cartas.mercadoriaPorCarta().values()), ignorar);
		assertEquals(catalogo.fichas(), fichas.fichas());
		assertEquals(catalogo.quantidadesOficiaisFichas(), fichas.quantidades());
		assertEquals(catalogo.dados().mercadoriaPorFicha(), fichas.mercadoriaPorFicha());
	}
}
