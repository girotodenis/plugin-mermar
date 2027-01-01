package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

class ModoTestePartidaTest {

	private static Preparacao preparacao(ModoCapitaes modo) {
		Preparacao preparacao = new Preparacao(FixtureFase07.catalogoTeste(), List.of("J1", "J2"),
				new FixtureFase07.AleatoriedadeNeutra(), modo);
		for (String jogador : List.of("J1", "J2")) {
			if (modo == ModoCapitaes.LOTE_ESCOLHA) {
				preparacao.escolherInicial(jogador, preparacao.loteDe(jogador).get(0).id(), TipoNavio.ESCUNA);
			} else {
				preparacao.escolherNavio(jogador, TipoNavio.ESCUNA);
			}
		}
		return preparacao;
	}

	private static Partida partida(boolean modoTeste) {
		return partida(modoTeste, ModoCapitaes.LOTE_ESCOLHA);
	}

	private static Partida partida(boolean modoTeste, ModoCapitaes modo) {
		Partida partida = new Partida("P-TESTE", List.of("J1", "J2"), preparacao(modo),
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
	void semSelecaoManualDeCapitaesEventoESorteadoNormalmenteNoModoTeste() {
		Partida partida = partida(true, ModoCapitaes.SORTEIO_DIRETO);
		assertTrue(partida.modoTeste());
		assertTrue(partida.eventoAtual().isPresent());
		assertTrue(partida.visaoPublicaPara("J1").paraJson().getObject("selecaoEvento").isEmpty());
		assertEquals("J1", partida.jogadorAtivo());

		RegraJogoException erro = assertThrows(RegraJogoException.class, () -> partida.aplicarComando("J1", 1,
				comando(Partida.ACAO_ESCOLHER_EVENTO, "evento", partida.eventoAtual().orElseThrow().id())));
		assertEquals(RegraJogoException.DECISAO_INVALIDA, erro.codigo());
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

	private static ObjetoJson recurso(String tipo, String carta, BigDecimal quantidade) {
		return ObjetoJson.builder().put("acao", Partida.ACAO_ADICIONAR_RECURSO_TESTE)
				.put("tipo", tipo).put("carta", carta).put("quantidade", quantidade).build();
	}

	@Test
	void adicionaOuroECargaDisponivelSemGastarAcoes() {
		Partida partida = partida(true);
		partida.aplicarComando("J1", 1, comando(Partida.ACAO_ESCOLHER_EVENTO, "evento", idsEventos(partida).get(0)));
		int ouro = partida.ouro("J1");
		int acoes = partida.acoesRestantes();
		Carta carta = partida.preparacao().catalogo().cartas(TipoCarta.CARGA).get(0);
		int baralho = partida.preparacao().cartasCargaRestantes();
		partida.aplicarComando("J1", 2, recurso("OURO", "", BigDecimal.TEN));
		partida.aplicarComando("J1", 3, recurso("CARGA", carta.id(), BigDecimal.ONE));
		assertEquals(ouro + 10, partida.ouro("J1"));
		assertEquals(acoes, partida.acoesRestantes());
		assertEquals(carta.id(), partida.carga("J1").get(0).id());
		assertEquals(baralho - 1, partida.preparacao().cartasCargaRestantes());
		assertTrue(partida.aplicarComando("J1", 3, recurso("CARGA", carta.id(), BigDecimal.ONE)).duplicado());
		assertEquals(1, partida.carga("J1").size());
		assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 4, recurso("CARGA", carta.id(), BigDecimal.ONE)));
		assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 5, recurso("CARGA", "INEXISTENTE", BigDecimal.ONE)));
	}

	@Test
	void recursosRecusamModoNormalQuantidadesInvalidasECapacidadeExcedida() {
		Partida normal = partida(false);
		assertThrows(RegraJogoException.class,
				() -> normal.aplicarComando("J1", 1, recurso("OURO", "", BigDecimal.ONE)));
		Partida partida = partida(true);
		partida.aplicarComando("J1", 1, comando(Partida.ACAO_ESCOLHER_EVENTO, "evento", idsEventos(partida).get(0)));
		int ouro = partida.ouro("J1");
		assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 2, recurso("OURO", "", BigDecimal.ZERO)));
		assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 3, recurso("OURO", "", new BigDecimal("1.5"))));
		assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 4, recurso("OURO", "", BigDecimal.valueOf(Integer.MAX_VALUE))));
		assertEquals(ouro, partida.ouro("J1"));
		int capacidade = partida.capacidadeCarga("J1");
		List<Carta> cartas = partida.preparacao().espiarCartasCarga(capacidade + 1);
		assertTrue(cartas.size() > capacidade);
		for (int i = 0; i < capacidade; i++) {
			partida.aplicarComando("J1", 5 + i, recurso("CARGA", cartas.get(i).id(), BigDecimal.ONE));
		}
		assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 5 + capacidade,
						recurso("CARGA", cartas.get(capacidade).id(), BigDecimal.ONE)));
		assertEquals(capacidade, partida.carga("J1").size());
	}

	@Test
	void adicionaCargaQueEstaNoDescarte() {
		Partida partida = partida(true);
		Carta carta = partida.preparacao().comprarCartaCarga().orElseThrow();
		partida.preparacao().descartarCartaCarga(carta);
		partida.aplicarComando("J1", 1, recurso("CARGA", carta.id(), BigDecimal.ONE));
		assertEquals(carta.id(), partida.carga("J1").get(0).id());
		assertEquals(0, partida.preparacao().cargaNoDescarte());
	}
}
