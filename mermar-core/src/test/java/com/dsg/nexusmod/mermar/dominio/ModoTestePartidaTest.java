package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

class ModoTestePartidaTest {

	private static Partida partida(boolean modoTeste) {
		Preparacao preparacao = new Preparacao(FixtureFase07.catalogoTeste(), List.of("J1", "J2"),
				new FixtureFase07.AleatoriedadeNeutra());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.ESCUNA);
		Partida partida = new Partida("P-TESTE", List.of("J1", "J2"), preparacao,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		partida.definirModoTeste(modoTeste);
		partida.jogadorAtivo();
		return partida;
	}

	private static List<String> idsEventos(Partida partida) {
		ObjetoJson selecao = partida.visaoPublicaPara("J1").paraJson()
				.getObject("selecaoEvento").orElseThrow();
		List<String> ids = new ArrayList<>();
		for (ValorJson valor : selecao.getArray("opcoes").orElse(ListaJson.empty()).values()) {
			if (valor instanceof ObjetoJson opcao) {
				ids.add(opcao.getString("id").orElse(""));
			}
		}
		return ids;
	}

	private static ObjetoJson comando(String acao, String chave, String valor) {
		return ObjetoJson.builder().put("acao", acao).put(chave, valor).build();
	}

	@Test
	void eventosNaoSaoAleatoriosEAguardamEscolhaManual() {
		Partida partida = partida(true);
		assertTrue(partida.modoTeste());
		assertEquals("", partida.jogadorAtivo());
		ObjetoJson selecao = partida.visaoPublicaPara("J1").paraJson()
				.getObject("selecaoEvento").orElseThrow();
		assertTrue(selecao.getBoolean("pendente").orElse(false));
		assertEquals("J1", selecao.getString("responsavel").orElse(""));
		List<String> ids = idsEventos(partida);
		assertEquals(partida.preparacao().cartasEventoDisponiveis().stream().map(Carta::id).toList(), ids);
		assertTrue(ids.size() > 1);

		String escolhido = ids.get(0);
		Partida.ResultadoComando resultado = partida.aplicarComando("J1", 1,
				comando(Partida.ACAO_ESCOLHER_EVENTO, "evento", escolhido));
		assertTrue(resultado.aplicado());
		assertEquals(escolhido, partida.eventoAtual().orElseThrow().id());
		assertEquals("J1", partida.jogadorAtivo());
		assertTrue(partida.preparacao().eventosUtilizados().contains(escolhido));
		assertFalse(partida.preparacao().cartasEventoDisponiveis().stream()
				.anyMatch(carta -> carta.id().equals(escolhido)));
		assertTrue(partida.visaoPublicaPara("J1").paraJson().getObject("selecaoEvento").isEmpty());
	}

	@Test
	void proximaRodadaExcluiEventosJaUtilizadosEDepoisSelecaoDeEvento() {
		Partida partida = partida(true);
		String primeiro = idsEventos(partida).get(0);
		partida.aplicarComando("J1", 1, comando(Partida.ACAO_ESCOLHER_EVENTO, "evento", primeiro));
		partida.aplicarComando("J1", 2, ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build());
		partida.aplicarComando("J2", 1, ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build());

		assertEquals("", partida.jogadorAtivo());
		List<String> ids = idsEventos(partida);
		assertFalse(ids.contains(primeiro), "evento já utilizado não deve aparecer na seleção");
		assertEquals(1, partida.preparacao().eventosUtilizados().size());
		assertThrows(RegraJogoException.class, () -> partida.aplicarComando("J1", 3,
				comando(Partida.ACAO_ESCOLHER_EVENTO, "evento", primeiro)));
	}

	@Test
	void escolhaDeEventoExigeModoTesteEAnfitriao() {
		Partida normal = partida(false);
		assertEquals("J1", normal.jogadorAtivo());
		RegraJogoException foraDoModo = assertThrows(RegraJogoException.class,
				() -> normal.aplicarComando("J1", 1,
						comando(Partida.ACAO_ESCOLHER_EVENTO, "evento", "EVENTO-01")));
		assertEquals(RegraJogoException.COMANDO_INVALIDO, foraDoModo.codigo());

		Partida partida = partida(true);
		String id = idsEventos(partida).get(0);
		assertThrows(RegraJogoException.class, () -> partida.aplicarComando("J2", 1,
				comando(Partida.ACAO_ESCOLHER_EVENTO, "evento", id)));
	}

	@Test
	void modoTesteAdicionaMissaoGloriaERumorAoInventario() {
		Partida partida = partida(true);
		String evento = idsEventos(partida).get(0);
		partida.aplicarComando("J1", 1, comando(Partida.ACAO_ESCOLHER_EVENTO, "evento", evento));
		List<Carta> missoes = partida.preparacao().catalogo().cartas(TipoCarta.MISSAO);
		List<Carta> glorias = partida.preparacao().catalogo().cartas(TipoCarta.GLORIA);
		List<Carta> rumores = partida.preparacao().catalogo().cartas(TipoCarta.RUMOR);

		long sequencia = 2;
		partida.aplicarComando("J1", sequencia++, ObjetoJson.builder()
				.put("acao", Partida.ACAO_ADICIONAR_CARTA_TESTE)
				.put("tipo", TipoCarta.MISSAO.name())
				.put("carta", missoes.get(0).id())
				.build());
		partida.aplicarComando("J1", sequencia++, ObjetoJson.builder()
				.put("acao", Partida.ACAO_ADICIONAR_CARTA_TESTE)
				.put("tipo", TipoCarta.GLORIA.name())
				.put("carta", glorias.get(0).id())
				.build());
		partida.aplicarComando("J1", sequencia++, ObjetoJson.builder()
				.put("acao", Partida.ACAO_ADICIONAR_CARTA_TESTE)
				.put("tipo", TipoCarta.RUMOR.name())
				.put("carta", rumores.get(0).id())
				.build());

		ObjetoJson recursos = partida.visaoPrivadaPara("J1").paraJson()
				.getObject("recursos").orElseThrow();
		assertEquals(missoes.get(0).id(), recursos.getObject("missao").orElseThrow()
				.getString("id").orElse(""));
		assertEquals(rumores.get(0).id(), recursos.getObject("rumor").orElseThrow()
				.getString("id").orElse(""));
		List<String> cartas = new ArrayList<>();
		for (ValorJson valor : recursos.getArray("cartas").orElse(ListaJson.empty()).values()) {
			if (valor instanceof ObjetoJson carta) {
				cartas.add(carta.getString("id").orElse(""));
			}
		}
		assertTrue(cartas.contains(glorias.get(0).id()));
	}

	@Test
	void adicionarCartaTesteRecusaForaDoModoTeste() {
		Partida normal = partida(false);
		String missao = normal.preparacao().catalogo().cartas(TipoCarta.MISSAO).get(0).id();
		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> normal.aplicarComando("J1", 1, ObjetoJson.builder()
						.put("acao", Partida.ACAO_ADICIONAR_CARTA_TESTE)
						.put("tipo", TipoCarta.MISSAO.name())
						.put("carta", missao)
						.build()));
		assertEquals(RegraJogoException.COMANDO_INVALIDO, erro.codigo());
	}
}
