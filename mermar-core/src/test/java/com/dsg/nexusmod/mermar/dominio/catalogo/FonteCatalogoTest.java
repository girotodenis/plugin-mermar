package com.dsg.nexusmod.mermar.dominio.catalogo;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.Capitao;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.MapaCatalogo;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Pericias;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoFicha;

class FonteCatalogoTest {

	private static final String AVISO_PROVISORIO = "Catálogo Mermar em perfil provisório de jogo: "
			+ "perícias 2/2/2/2 apenas em capitães placeholder sem perícias (valores não oficiais)";

	private static Catalogo catalogoBase() {
		Capitao placeholderSemPericias = new Capitao("CAP-01", "Placeholder", Nacao.DESCONHECIDA, "P01",
				Pericias.desconhecidas(), "Habilidade", true, null);
		Capitao confirmado = new Capitao("CAP-02", "Confirmado", Nacao.INGLATERRA, "P02",
				new Pericias(3, 2, 4, 1), "Habilidade", false, null);
		Capitao placeholderComPericias = new Capitao("CAP-03", "Placeholder conhecido", Nacao.DESCONHECIDA, "P03",
				new Pericias(1, 1, 1, 1), "Habilidade", true, null);
		Map<TipoCarta, Integer> quantidadesCartas = new EnumMap<>(TipoCarta.class);
		quantidadesCartas.put(TipoCarta.GLORIA, 0);
		Map<TipoFicha, Integer> quantidadesFichas = new EnumMap<>(TipoFicha.class);
		quantidadesFichas.put(TipoFicha.DEMANDA, 0);
		return Catalogo.de(new Catalogo.Dados(3, 0,
				List.of(placeholderSemPericias, confirmado, placeholderComPericias), List.of(), List.of(), List.of(),
				quantidadesCartas, quantidadesFichas, Map.of(), Map.of(), Map.of(),
				new MapaCatalogo(List.of(), true, "")));
	}

	@Test
	void carregarSemAvisosDelegaAoMetodoComConsumer() {
		List<String> avisos = new ArrayList<>();
		FonteCatalogo fonte = log -> {
			log.accept("carregado");
			return catalogoBase();
		};

		fonte.carregar();
		assertTrue(avisos.isEmpty(), "carregar() sem argumentos usa consumidor no-op");

		Catalogo catalogo = fonte.carregar(avisos::add);
		assertEquals(3, catalogo.capitaes().size());
		assertEquals(List.of("carregado"), avisos);
	}

	@Test
	void perfilProvisorioPreencheApenasPlaceholderSemPericiasEPreservaAvisos() {
		List<String> avisos = new ArrayList<>();
		FonteCatalogo fonte = log -> {
			log.accept("Catálogo Mermar carregado com 3 itens em placeholder");
			return catalogoBase();
		};

		Catalogo provisorio = fonte.carregarProvisorio(avisos::add);

		assertEquals(List.of("Catálogo Mermar carregado com 3 itens em placeholder", AVISO_PROVISORIO), avisos);
		assertEquals(new Pericias(2, 2, 2, 2), provisorio.capitaes().get(0).pericias());
		assertTrue(provisorio.capitaes().get(0).placeholder());
		assertEquals(new Pericias(3, 2, 4, 1), provisorio.capitaes().get(1).pericias());
		assertFalse(provisorio.capitaes().get(1).placeholder());
		assertEquals(new Pericias(1, 1, 1, 1), provisorio.capitaes().get(2).pericias());
		assertEquals(Pericias.desconhecidas(), catalogoBase().capitaes().get(0).pericias(),
				"o catálogo carregado pela fonte não é mutado");
	}

	@Test
	void perfilProvisorioSemAvisosEAvisosNulosFuncionaSemLog() {
		FonteCatalogo fonte = log -> {
			log.accept("carregado");
			return catalogoBase();
		};

		Catalogo semAvisos = fonte.carregarProvisorio();
		assertEquals(new Pericias(2, 2, 2, 2), semAvisos.capitaes().get(0).pericias());
		Catalogo comAvisosNulos = assertDoesNotThrow(() -> fonte.carregarProvisorio(null));
		assertEquals(new Pericias(2, 2, 2, 2), comAvisosNulos.capitaes().get(0).pericias());
	}
}
