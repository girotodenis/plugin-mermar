package com.dsg.nexusmod.mermar.dominio.efeito.npc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.CategoriaNpc;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;

class RegistroNpcsTest {

	@Test
	void registroCobreAsDuasCategoriasComCapacidadesConcretas() {
		RegistroNpcs registro = RegistroNpcs.PADRAO;
		assertEquals(Set.of(CategoriaNpc.NAVAL, CategoriaNpc.PIRATA), registro.categorias());
		for (CategoriaNpc categoria : CategoriaNpc.values()) {
			assertTrue(registro.contem(categoria), categoria.name());
			assertTrue(registro.obter(categoria).isPresent(), categoria.name());
			assertTrue(registro.capacidade(categoria, ComportamentoAlvoNpc.class).isPresent(), categoria.name());
			assertTrue(registro.capacidade(categoria, EncontroRastreioNpc.class).isPresent(), categoria.name());
			assertTrue(registro.capacidade(categoria, DerrotaNpc.class).isPresent(), categoria.name());
		}
		assertTrue(registro.capacidade(CategoriaNpc.NAVAL, EmbarcacaoNpc.class).isPresent());
		assertTrue(registro.capacidade(CategoriaNpc.PIRATA, EmbarcacaoNpc.class).isEmpty());
		assertTrue(registro.capacidade(CategoriaNpc.PIRATA, PresencaNpc.class).isPresent());
		assertTrue(registro.capacidade(CategoriaNpc.NAVAL, PresencaNpc.class).isEmpty());
		assertFalse(registro.contem(null));
		assertTrue(registro.obter(null).isEmpty());
		assertTrue(registro.capacidade(null, ComportamentoAlvoNpc.class).isEmpty());
	}

	@Test
	void constantesDeRegrasAcompanhamAsDoAgregado() {
		assertEquals(Partida.ZONA_NASSAU, RegrasNpc.ZONA_NASSAU);
		assertEquals(Partida.ZONA_TORTUGA, RegrasNpc.ZONA_TORTUGA);
		assertEquals(Partida.ZONA_BASSE_TERRE, RegrasNpc.ZONA_BASSE_TERRE);
		assertEquals(Partida.ZONA_TRINIDAD, RegrasNpc.ZONA_TRINIDAD);
		assertEquals(Partida.NPC_ALERTA_PIRATA, RegrasNpc.NPC_ALERTA_PIRATA);
		assertEquals(Partida.VALOR_PREMIO_NPC_ESCUNA, PirataNpc.VALOR_PREMIO_ESCUNA);
		assertEquals(Partida.VALOR_PREMIO_NPC_FRAGATA, PirataNpc.VALOR_PREMIO_FRAGATA);
	}

	@Test
	void premioPirataDependeDaEmbarcacao() {
		assertEquals(PirataNpc.VALOR_PREMIO_ESCUNA, PirataNpc.INSTANCIA.premioDerrota(TipoNavio.ESCUNA));
		assertEquals(PirataNpc.VALOR_PREMIO_FRAGATA, PirataNpc.INSTANCIA.premioDerrota(TipoNavio.FRAGATA));
		assertEquals(0, PirataNpc.INSTANCIA.premioDerrota(TipoNavio.CARAVELA));
		assertEquals(0, NavalNpc.INSTANCIA.premioDerrota(TipoNavio.ESCUNA));
	}
}
