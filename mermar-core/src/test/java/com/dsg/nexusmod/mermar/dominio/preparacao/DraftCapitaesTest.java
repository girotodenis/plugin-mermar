package com.dsg.nexusmod.mermar.dominio.preparacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.Capitao;
import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class DraftCapitaesTest {

	@Test
	void sorteioDiretoPreservaOrdemEValidaNaSequencia() {
		List<Capitao> disponiveis = CatalogoXml.carregar().capitaes();
		List<String> validados = new ArrayList<>();
		DraftCapitaes draft = DraftCapitaes.distribuir(List.of("J1", "J2"), disponiveis,
				ModoCapitaes.SORTEIO_DIRETO, false, capitao -> validados.add(capitao.id()));

		assertEquals(disponiveis.get(0).id(), draft.capitao("J1").id());
		assertEquals(disponiveis.get(1).id(), draft.capitao("J2").id());
		assertEquals(disponiveis.stream().map(Capitao::id).toList(), validados);
		assertEquals(disponiveis.size() - 2, draft.capitaesReservaRestantes());
		assertFalse(draft.draftAtivo());
		assertThrows(UnsupportedOperationException.class, () -> draft.capitaesPorJogador().clear());
	}

	@Test
	void draftConcluiRodadasEPreencheLotesParaSucessao() {
		List<Capitao> disponiveis = CatalogoXml.carregar().capitaes();
		DraftCapitaes draft = DraftCapitaes.distribuir(List.of("J1", "J2"), disponiveis,
				ModoCapitaes.LOTE_ESCOLHA, true, null);

		assertTrue(draft.draftAtivo());
		int confirmacoes = 0;
		while (draft.draftAtivo() && confirmacoes < 100) {
			for (String jogador : List.of("J1", "J2")) {
				if (!draft.draftPendentePara(jogador)) {
					continue;
				}
				Capitao carta = draft.primeiraCartaDraft(jogador).orElseThrow();
				assertTrue(draft.escolherCapitaoDraft(jogador, carta.id()));
				confirmacoes++;
			}
		}

		assertFalse(draft.draftAtivo());
		assertEquals(disponiveis.size() / 2, draft.loteDe("J1").size());
		assertEquals(disponiveis.size() / 2, draft.loteDe("J2").size());
		String escolhido = draft.capitaesDisponiveisSucessao("J1").get(0).id();
		assertTrue(draft.escolherCapitaoSucessor("J1", escolhido).isPresent());
		assertEquals(disponiveis.size() / 2 - 1, draft.capitaesRestantesNoLote("J1"));
	}
}
