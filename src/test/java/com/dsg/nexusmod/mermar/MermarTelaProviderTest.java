package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.ui.ScreenDefinition;

class MermarTelaProviderTest {

	@Test
	void expoeSalaJogoCapitaesECatalogosNoGrupoMermar() {
		MermarTelaProvider provider = new MermarTelaProvider();
		List<ScreenDefinition> screens = provider.screens();

		assertEquals(9, screens.size());
		Map<String, ScreenDefinition> porId = screens.stream()
				.collect(Collectors.toMap(ScreenDefinition::id, Function.identity()));

		ScreenDefinition sala = porId.get("mermar.sala");
		assertEquals("Sala de rede local", sala.title());
		assertEquals("Mermar", sala.group());
		assertEquals(5, sala.order());
		assertInstanceOf(MermarSalaController.class, sala.create());

		ScreenDefinition jogo = porId.get("mermar.jogo");
		assertEquals("Jogo", jogo.title());
		assertEquals("Mermar", jogo.group());
		assertEquals(10, jogo.order());
		assertInstanceOf(MermarTelaController.class, jogo.create());
		assertTrue(!porId.containsKey("mermar.demanda"), "Demanda saiu do menu e virou aba de Ações da partida");

		ScreenDefinition capitaes = porId.get("mermar.capitaes");
		assertEquals("Capitães", capitaes.title());
		assertEquals("Mermar", capitaes.group());
		assertEquals(15, capitaes.order());
		assertInstanceOf(MermarCapitaesController.class, capitaes.create());
	}

	@Test
	void expoeUmItemDeMenuParaCadaTipoDeCartaEBarcos() {
		MermarTelaProvider provider = new MermarTelaProvider();
		Map<String, ScreenDefinition> porId = provider.screens().stream()
				.collect(Collectors.toMap(ScreenDefinition::id, Function.identity()));

		assertTelaCatalogo(porId, "mermar.eventos", "Eventos", 20, 34);
		assertTelaCatalogo(porId, "mermar.gloria", "Glória", 25, 70);
		assertTelaCatalogo(porId, "mermar.carga", "Carga", 30, 64);
		assertTelaCatalogo(porId, "mermar.missoes", "Missões", 35, 25);
		assertTelaCatalogo(porId, "mermar.rumores", "Rumores", 40, 25);
		assertTelaCatalogo(porId, "mermar.barcos", "Barcos", 45, 20);
	}

	private static void assertTelaCatalogo(Map<String, ScreenDefinition> porId, String id, String titulo, int ordem,
			int totalCartoes) {
		ScreenDefinition definicao = porId.get(id);
		assertEquals(titulo, definicao.title());
		assertEquals("Mermar", definicao.group());
		assertEquals(ordem, definicao.order());
		MermarCartasCatalogoController controller = assertInstanceOf(MermarCartasCatalogoController.class,
				definicao.create());
		assertEquals(totalCartoes, controller.cartasPanel().totalCartoes());
	}
}
