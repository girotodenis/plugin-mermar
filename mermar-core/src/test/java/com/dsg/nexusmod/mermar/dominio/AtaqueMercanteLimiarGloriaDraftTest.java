package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class AtaqueMercanteLimiarGloriaDraftTest {

	private static final String J1 = "J1";

	private static Partida.ResultadoComando enviar(Partida partida, ObjetoJson comando) {
		return partida.aplicarComando(J1, partida.ultimaSequencia(J1) + 1, comando);
	}

	private static Partida.DecisaoPendente resolver(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertTrue(decisao.opcoes().contains(opcao), "opção indisponível: " + opcao);
		assertTrue(enviar(partida, ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build()).aplicado());
		return decisao;
	}

	private static Partida criarPartida() {
		Preparacao preparacao = new Preparacao(FixtureFase09.catalogoTeste(
				new FixtureFase09.CargaTeste(6, 0, 0, 0, 0, 0, 1, "ESPECIARIAS"),
				FixtureFase09.CargaTeste.simples(3),
				FixtureFase09.CargaTeste.simples(3),
				FixtureFase09.CargaTeste.simples(6)), List.of(J1, "J2"),
				new FixtureFase09.AleatoriedadeNeutra());
		preparacao.escolherNavio(J1, TipoNavio.CARAVELA);
		preparacao.escolherNavio("J2", TipoNavio.ESCUNA);
		preparacao.substituirNavio(J1,
				new Navio("NAV-CARAVELA-TESTE", TipoNavio.CARAVELA, 3, 4, 1, 1, 3, false));
		preparacao.definirOuroInicial(J1, 20);
		Partida partida = new Partida("M-ATAQUE-MERCANTE-GLORIA", List.of(J1, "J2"), preparacao,
				Dado.comResultadosFixos(
						FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
						FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.DOIS));
		partida.tabuleiro().adicionarGloria(J1, 1);

		Carta cartaParaUsarDepois = CatalogoXml.carregar().cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals("CARTA-GLORIA-01"))
				.findFirst().orElseThrow();
		preparacao.adicionarCartaGloria(J1, cartaParaUsarDepois);
		while (preparacao.cartasGloria(J1).size() < 4) {
			Carta carta = preparacao.comprarCarta(TipoCarta.GLORIA).orElseThrow();
			preparacao.adicionarCartaGloria(J1, carta);
		}
		return partida;
	}

	private static ObjetoJson rastrear() {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_RASTREAR)
				.put("alvo", "MERCADOR-Z01")
				.build();
	}

	private static ObjetoJson usarCarta(String id) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
				.put("carta", id)
				.build();
	}

	@Test
	void saqueExatoDeDozeConcedeGloriaEExigeDraftAntesDeUsarCartas() {
		Partida partida = criarPartida();
		String cartaMantidaNaMao = "CARTA-GLORIA-01";
		int cartasGloriaNoBaralhoAntes = partida.preparacao().cartasRestantes(TipoCarta.GLORIA);

		assertEquals(TipoNavio.CARAVELA, partida.preparacao().navio(J1).tipo());
		assertEquals(3, partida.preparacao().navio(J1).manobrabilidade());
		assertEquals(1, partida.preparacao().navio(J1).canhoes());
		assertEquals(4, partida.capacidadeCarga(J1));
		assertEquals(20, partida.ouro(J1));
		assertEquals(1, partida.gloriaPublica(J1));
		assertEquals(4, partida.preparacao().cartasGloria(J1).size());

		partida.registrarMovimento(J1, "Z01", "");
		assertTrue(enviar(partida, rastrear()).aplicado());
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);

		Partida.DecisaoPendente operacaoCarga = partida.decisaoPendente();
		assertNotNull(operacaoCarga);
		assertEquals(1, partida.visaoPublicaPara(J1).paraJson()
				.getObject("ataqueMercante").orElseThrow()
				.getNumber("sucessosRestantes").orElseThrow().intValue());
		assertTrue(operacaoCarga.opcoes().contains(Partida.OPCAO_TROCAR_CARGA + "CARGA-01"));
		resolver(partida, Partida.OPCAO_TROCAR_CARGA + "CARGA-01");

		assertEquals(12, partida.ouro(J1) - 20, "o saque consolidado deve ser exatamente 12 ouros");
		assertEquals(2, partida.gloriaPublica(J1));
		assertEquals(1, partida.registrosGloriaDe(J1).size());
		assertEquals(MotivoGloria.SAQUE_MERCANTE, partida.registrosGloriaDe(J1).get(0).motivo());
		assertTrue(partida.registrosGloriaDe(J1).get(0).cartaConcedida());
		assertEquals(cartasGloriaNoBaralhoAntes - 1,
				partida.preparacao().cartasRestantes(TipoCarta.GLORIA));
		assertEquals(5, partida.preparacao().cartasGloria(J1).size());
		assertEquals(3, partida.carga(J1).size(), "as três cargas cabem no porão da Caravela");
		assertEquals(List.of("CARGA-04", "CARGA-02", "CARGA-03"),
				partida.carga(J1).stream().map(Carga::id).toList());
		assertEquals(64, partida.preparacao().cartasCargaRestantes()
				+ partida.preparacao().cargaNoDescarte() + partida.carga(J1).size());
		assertEquals(0, partida.dano(J1, LocalImpacto.CANHOES));
		assertEquals(0, partida.dano(J1, LocalImpacto.CASCO));

		Partida.DecisaoPendente draft = partida.decisaoPendente();
		assertNotNull(draft);
		assertTrue(draft.id().startsWith("DESCARTE_GLORIA_"));
		assertEquals(5, draft.opcoes().size());
		assertTrue(partida.visaoPrivadaPara(J1).paraJson().getObject("decisaoPendente").isPresent());
		for (Carta carta : partida.preparacao().cartasGloria(J1)) {
			assertEquals(RegraJogoException.AGUARDANDO_DECISAO,
					assertThrows(RegraJogoException.class,
							() -> enviar(partida, usarCarta(carta.id()))).codigo(),
					"nenhuma carta pode ser usada enquanto o draft da quinta carta estiver pendente");
		}
		assertEquals(5, partida.preparacao().cartasGloria(J1).size());

		String descartar = draft.opcoes().stream()
				.filter(id -> !id.equals(cartaMantidaNaMao))
				.findFirst().orElseThrow();
		int descartesAntes = partida.preparacao().cartasGloriaNoDescarte();
		resolver(partida, descartar);

		assertEquals(4, partida.preparacao().cartasGloria(J1).size());
		assertEquals(descartesAntes + 1, partida.preparacao().cartasGloriaNoDescarte());
		assertFalse(partida.visaoPrivadaPara(J1).paraJson().getObject("decisaoPendente").isPresent());
		assertEquals(RegraJogoException.EVENTO_INVALIDO,
				assertThrows(RegraJogoException.class,
						() -> enviar(partida, usarCarta(cartaMantidaNaMao))).codigo(),
				"após o draft, a tentativa passa a ser avaliada pelas regras normais da carta");

		Partida.Evento evento = partida.eventos().stream()
				.filter(item -> "ATAQUE_MERCANTE".equals(item.acao()))
				.reduce((anterior, atual) -> atual)
				.orElseThrow();
		assertTrue(evento.detalhePublico().contains("SAQUE com sucesso, 12 ouros e 3 carga(s) guardada(s)"),
				evento.detalhePublico());
		assertTrue(evento.detalhePublico().contains("fuga 0 (manobrabilidade 3)"), evento.detalhePublico());
		assertTrue(evento.detalhePublico().contains("trocada ESPECIARIAS (CARGA-01)"),
				evento.detalhePublico());
	}
}
