package com.dsg.nexusmod.mermar.dominio.valor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.function.Function;

import org.junit.jupiter.api.Test;

class IdentificadoresTest {

	private record CasoId(String tipo, Function<String, Object> de, Function<Object, String> value) {

		Object criar(String texto) {
			return de.apply(texto);
		}

		String valor(Object id) {
			return value.apply(id);
		}
	}

	private static final List<CasoId> CASOS = List.of(
			new CasoId("JogadorId", JogadorId::de, id -> ((JogadorId) id).value()),
			new CasoId("PartidaId", PartidaId::de, id -> ((PartidaId) id).value()),
			new CasoId("CartaId", CartaId::de, id -> ((CartaId) id).value()),
			new CasoId("PortoId", PortoId::de, id -> ((PortoId) id).value()),
			new CasoId("ZonaId", ZonaId::de, id -> ((ZonaId) id).value()),
			new CasoId("CapitaoId", CapitaoId::de, id -> ((CapitaoId) id).value()),
			new CasoId("NpcId", NpcId::de, id -> ((NpcId) id).value()),
			new CasoId("DecisaoId", DecisaoId::de, id -> ((DecisaoId) id).value()),
			new CasoId("EventoId", EventoId::de, id -> ((EventoId) id).value()));

	@Test
	void construtoresCanonicosProduzemOsMesmosValoresDasFabricas() {
		assertEquals(JogadorId.de("J1"), new JogadorId("J1"));
		assertEquals(PartidaId.de("M1"), new PartidaId("M1"));
		assertEquals(CartaId.de("C1"), new CartaId("C1"));
		assertEquals(PortoId.de("P1"), new PortoId("P1"));
		assertEquals(ZonaId.de("Z1"), new ZonaId("Z1"));
		assertEquals(CapitaoId.de("CAP1"), new CapitaoId("CAP1"));
		assertEquals(NpcId.de("NPC1"), new NpcId("NPC1"));
		assertEquals(DecisaoId.de("D1"), new DecisaoId("D1"));
		assertEquals(EventoId.de("E1"), new EventoId("E1"));
	}

	@Test
	void idsPreservamOValorSemTrimESaoRoundTripStringVoString() {
		for (CasoId caso : CASOS) {
			String original = " valor-" + caso.tipo() + " ";
			Object id = caso.criar(original);
			assertEquals(original, caso.valor(id), caso.tipo());
			assertEquals(original, id.toString(), caso.tipo());
			assertEquals(id, caso.criar(id.toString()), caso.tipo());
		}
	}

	@Test
	void idsRejeitamNuloEBrancoIndicandoTipoEValor() {
		for (CasoId caso : CASOS) {
			IllegalArgumentException nulo = assertThrows(IllegalArgumentException.class,
					() -> caso.criar(null), caso.tipo());
			assertTrue(nulo.getMessage().contains(caso.tipo()), nulo.getMessage());
			assertTrue(nulo.getMessage().contains("null"), nulo.getMessage());

			for (String branco : List.of("", " ", "\t\n")) {
				IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
						() -> caso.criar(branco), caso.tipo());
				assertTrue(erro.getMessage().contains(caso.tipo()), erro.getMessage());
				assertTrue(erro.getMessage().contains("\"" + branco + "\""), erro.getMessage());
			}
		}
	}

	@Test
	void idsComparemPorValorDoRecordSemIgualdadeComString() {
		for (CasoId caso : CASOS) {
			Object primeiro = caso.criar("id-1");
			Object igual = caso.criar("id-1");
			Object outro = caso.criar("id-2");
			assertEquals(primeiro, igual, caso.tipo());
			assertEquals(primeiro.hashCode(), igual.hashCode(), caso.tipo());
			assertNotEquals(primeiro, outro, caso.tipo());
			assertNotEquals("id-1", primeiro, caso.tipo());
			assertFalse(primeiro.equals("id-1"), caso.tipo());
		}
	}
}
