package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class PreparacaoDraftTest {

	private static Preparacao draft(int jogadores) {
		List<String> ids = java.util.stream.IntStream.rangeClosed(1, jogadores)
				.mapToObj(i -> "J" + i).toList();
		return new Preparacao(CatalogoXml.carregar(), ids, limite -> 0,
				ModoCapitaes.LOTE_ESCOLHA, true);
	}

	@Test
	void doisJogadoresDrafamAteCompletarReservas() {
		Preparacao preparacao = draft(2);

		assertTrue(preparacao.draftAtivo());
		assertEquals(1, preparacao.rodadaDraft());
		assertEquals(3, preparacao.totalRodadasDraft());
		assertEquals(3, preparacao.maoDraft("J1").size());
		assertEquals(3, preparacao.maoDraft("J2").size());

		int confirmacoes = 0;
		while (preparacao.draftAtivo() && confirmacoes < 100) {
			for (String jogador : List.of("J1", "J2")) {
				if (!preparacao.draftPendentePara(jogador)) {
					continue;
				}
				Capitao carta = preparacao.primeiraCartaDraft(jogador).orElse(null);
				assertTrue(carta != null);
				assertTrue(preparacao.escolherCapitaoDraft(jogador, carta.id()));
				confirmacoes++;
			}
		}

		assertFalse(preparacao.draftAtivo());
		assertEquals(8, preparacao.loteDe("J1").size());
		assertEquals(8, preparacao.loteDe("J2").size());
		assertEquals(8, preparacao.capitaesRestantesNoLote("J1"));
		assertEquals(8, preparacao.capitaesRestantesNoLote("J2"));
		assertEquals(confirmacoes, confirmacoes);
	}

	@Test
	void excedenteFicaNaReservaGlobalENaoVazaParaOsLotes() {
		Preparacao preparacao = draft(3);

		while (preparacao.draftAtivo()) {
			for (String jogador : List.of("J1", "J2", "J3")) {
				Capitao carta = preparacao.primeiraCartaDraft(jogador).orElse(null);
				if (carta != null && preparacao.draftPendentePara(jogador)) {
					preparacao.escolherCapitaoDraft(jogador, carta.id());
				}
			}
		}

		assertEquals(5, preparacao.loteDe("J1").size());
		assertEquals(5, preparacao.loteDe("J2").size());
		assertEquals(5, preparacao.loteDe("J3").size());
		assertEquals(1, preparacao.capitaesReservaRestantes());
	}

	@Test
	void duplicidadeECartaInvalidaSaoRejeitadas() {
		Preparacao preparacao = draft(2);
		Capitao carta = preparacao.primeiraCartaDraft("J1").orElseThrow();

		org.junit.jupiter.api.Assertions.assertThrows(RegraJogoException.class,
				() -> preparacao.escolherCapitaoDraft("J1", "CAP-NAO-EXISTE"));
		assertTrue(preparacao.escolherCapitaoDraft("J1", carta.id()));
		assertFalse(preparacao.escolherCapitaoDraft("J1", carta.id()));
	}

	@Test
	void draftDesligadoMantemDistribuicaoTradicional() {
		Preparacao preparacao = new Preparacao(CatalogoXml.carregar(),
				List.of("J1", "J2"), limite -> 0,
				ModoCapitaes.LOTE_ESCOLHA, false);

		assertFalse(preparacao.draftAtivo());
		assertEquals(8, preparacao.loteDe("J1").size());
		assertEquals(8, preparacao.loteDe("J2").size());
	}
}
