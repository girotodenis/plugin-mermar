package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class CombateNavalTempestadeDeAcoStressTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();

	private static Carta cartaGloria(String id) {
		return CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals(id))
				.findFirst().orElseThrow();
	}

	private static Capitao capitao(String id) {
		return CATALOGO.capitaes().stream()
				.filter(capitao -> capitao.id().equals(id))
				.findFirst().orElseThrow();
	}

	private static Partida criarPartida(Dado dado) {
		Preparacao preparacao = new Preparacao(CATALOGO, List.of(J1, J2),
				new FixtureFase12.AleatoriedadeNeutra());
		preparacao.escolherNavio(J1, TipoNavio.ESCUNA);
		preparacao.escolherNavio(J2, TipoNavio.ESCUNA);
		preparacao.definirCapitao(J1, capitao("CAP-06"));
		preparacao.definirCapitao(J2, capitao("CAP-01"));
		preparacao.substituirNavio(J1,
				new Navio("NAV-FRAGATA-J1", TipoNavio.FRAGATA, 3, 3, 3, 3, 3, false));
		Navio escuna = new Navio("NAV-ESCUNA-J2", TipoNavio.ESCUNA, 2, 2, 2, 1, 4, false);
		preparacao.substituirNavio(J2, TipoModificacao.VELAS_E_AMARRACOES_AVANCADAS.aplicar(escuna));

		Partida partida = new Partida("M-TC-BN-STRESS-01", List.of(J1, J2), preparacao, dado);
		FixtureFase11.definirModificacoes(partida, J2, TipoModificacao.VELAS_E_AMARRACOES_AVANCADAS);
		FixtureFase11.definirDanos(partida, J1, "CASCO", 2);
		FixtureFase11.definirDanos(partida, J1, "CARGA", 3);
		FixtureFase11.definirDanos(partida, J1, "TRIPULACAO", 1);
		FixtureFase11.definirDanos(partida, J1, "MASTROS", 1);
		FixtureFase11.definirDanos(partida, J2, "CASCO", 1);
		FixtureFase11.definirDanos(partida, J2, "CARGA", 1);
		FixtureFase11.definirDanos(partida, J2, "TRIPULACAO", 1);
		FixtureFase11.definirDanos(partida, J2, "MASTROS", 1);
		FixtureFase11.adicionarEstado(partida, J1, ObjetoJson.builder()
				.put("tripulacaoAtual", BigDecimal.valueOf(2)).build());
		FixtureFase11.adicionarEstado(partida, J2, ObjetoJson.builder()
				.put("tripulacaoAtual", BigDecimal.ONE).build());
		FixtureFase11.definirCarga(partida, J2, new Carga("CARGA-01", "ACUCAR"));
		FixtureFase11.definirArmas(partida, J1, "ARMA-CORRENTE");

		preparacao.adicionarCartaGloria(J1, cartaGloria("CARTA-GLORIA-01"));
		preparacao.adicionarCartaGloria(J2, cartaGloria("CARTA-GLORIA-27"));
		completarMao(partida, J1, 4);
		completarMao(partida, J2, 3);
		return partida;
	}

	private static void completarMao(Partida partida, String jogadorId, int quantidade) {
		while (partida.preparacao().cartasGloria(jogadorId).size() < quantidade) {
			Carta carta = partida.preparacao().comprarCarta(TipoCarta.GLORIA).orElseThrow();
			partida.preparacao().adicionarCartaGloria(jogadorId, carta);
		}
	}

	private static Partida.DecisaoPendente responder(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertTrue(decisao.opcoes().contains(opcao), "opção indisponível: " + opcao);
		assertTrue(FixtureFase11.responder(partida, opcao).aplicado());
		return decisao;
	}

	private static RegraJogoException tentarUsarCarta(Partida partida, String jogadorId, String cartaId) {
		return assertThrows(RegraJogoException.class, () -> partida.aplicarComando(jogadorId,
				partida.ultimaSequencia(jogadorId) + 1,
				ObjetoJson.builder()
						.put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
						.put("carta", cartaId)
						.build()));
	}

	private static void declarar(Partida partida, String acaoA, String acaoB) {
		assertEquals(J1, partida.decisaoPendente().jogadorId());
		responder(partida, acaoA);
		assertEquals(J2, partida.decisaoPendente().jogadorId());
		responder(partida, acaoB);
	}

	private static Dado dadosTempestade() {
		return Dado.comResultadosFixos(
				// Rodada 1: Navegação de J1 e J2.
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2, FaceDado.DOIS,
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.TRES,
				// Impactos: carga, canhões, escolha de J2 e carga de J1.
				FaceDado.UM, FaceDado.QUATRO, FaceDado.SUCESSO_1, FaceDado.UM,
				// Rodada 2: J2 vence, mas não consegue fugir porque J1 teve sucesso.
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.DOIS,
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2, FaceDado.TRES,
				// Canhões destruídos de J2 transferem o impacto ao casco.
				FaceDado.QUATRO);
	}

	@Test
	void tempestadeDeAcoEstressaImpactosFugaAfundamentoEDraft() {
		Partida partida = criarPartida(dadosTempestade());
		int gloriaInicial = partida.gloriaPublica(J1);
		int cartasGloriaAntes = partida.preparacao().cartasGloria(J1).size();
		assertEquals(4, cartasGloriaAntes);
		assertEquals(3, partida.preparacao().navio(J1).canhoes());
		assertEquals(3, partida.preparacao().navio(J1).manobrabilidade());
		assertEquals(5, partida.preparacao().navio(J2).manobrabilidade());
		assertEquals(2, partida.tripulacaoAtual(J1));
		assertEquals(1, partida.tripulacaoAtual(J2));
		assertEquals(1, partida.capacidadeCarga(J2));

		Combate combate = partida.iniciarCombateNaval(J1, J2);
		assertEquals(List.of("ATIRAR"), partida.decisaoPendente().opcoes(),
				"na rodada 1, fugir e abordar ficam indisponíveis");
		declarar(partida, "ATIRAR", "ATIRAR");
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_GLORIA_NAVEGACAO_"));
		responder(partida, Partida.OPCAO_NAO_USAR);
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_ARMA_"));
		assertEquals(List.of("ARMA-CORRENTE", Partida.OPCAO_NAO_USAR),
				partida.decisaoPendente().opcoes());
		responder(partida, Partida.OPCAO_NAO_USAR);

		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_HABILIDADE_"));
		assertTrue(partida.decisaoPendente().opcoes().contains("TRIPULACAO"));
		responder(partida, "TRIPULACAO");
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_LOCAL_"));
		assertEquals(J2, partida.decisaoPendente().jogadorId());
		responder(partida, "TRIPULACAO",
				"o impacto escolhido não destrói os Mastros e permite a tentativa de fuga na rodada 2");

		Combate.ResultadoRodadaNaval primeira = combate.rodadas().get(0);
		assertEquals(J1, primeira.disputa().vencedorId());
		assertEquals(2, primeira.testeAgressor().sucessos());
		assertEquals(1, primeira.testeDefensor().sucessos());
		assertEquals(3, primeira.testeAgressor().quantidadeDados());
		assertEquals(3, primeira.testeDefensor().quantidadeDados(),
				"Navegação 2 + bônus de manobrabilidade 5 contra 3");
		assertEquals(3, primeira.impactosAgressor());
		assertEquals(1, primeira.impactosDefensor());
		assertEquals(1, partida.tripulacaoAtual(J1), "CAP-06 realoca o impacto recebido para Tripulação");
		assertEquals(1, partida.dano(J2, LocalImpacto.CANHOES));
		assertEquals(2, partida.dano(J2, LocalImpacto.TRIPULACAO));
		assertEquals(1, partida.dano(J2, LocalImpacto.MASTROS),
				"J2 escolheu Tripulação no impacto de caveira para preservar Mastros");
		assertTrue(partida.armasEspeciais(J1).contains("ARMA-CORRENTE"),
				"a arma não foi consumida ao escolher não usá-la");
		assertEquals(2, partida.dano(J1, LocalImpacto.CASCO),
				"CAP-06 evita que a transferência da Carga destruída danifique o Casco crítico");

		assertEquals(J1, partida.decisaoPendente().jogadorId());
		responder(partida, "ATIRAR");
		assertEquals(J2, partida.decisaoPendente().jogadorId());
		assertFalse(partida.decisaoPendente().opcoes().contains("ATIRAR"),
				"canhões destruídos bloqueiam Atirar");
		assertTrue(partida.decisaoPendente().opcoes().contains("FUGIR"));
		responder(partida, "FUGIR");
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_GLORIA_NAVEGACAO_"));
		responder(partida, Partida.OPCAO_NAO_USAR);

		assertTrue(combate.encerrado());
		assertEquals(Combate.Desfecho.VITORIA_NAVAL, combate.desfecho());
		assertEquals(J1, combate.vencedorId());
		assertEquals(2, combate.rodadas().size());
		assertEquals(J2, combate.rodadas().get(1).disputa().vencedorId());
		assertFalse(combate.rodadas().get(1).fugaBemSucedida());
		assertTrue(combate.rodadas().get(1).fugaBloqueada(),
				"J2 não foge porque J1 obteve pelo menos um sucesso");
		assertTrue(partida.capitaoMorto(J2));
		assertTrue(partida.saquePendente(J1).isEmpty(), "navio afundado não pode ser reivindicado");
		assertEquals(gloriaInicial + 1, partida.gloriaPublica(J1));
		assertEquals(cartasGloriaAntes + 1, partida.preparacao().cartasGloria(J1).size());
		assertNotNull(partida.decisaoPendente());
		assertTrue(partida.decisaoPendente().id().startsWith("DESCARTE_GLORIA_"));
		assertEquals(5, partida.decisaoPendente().opcoes().size());

		for (Carta carta : partida.preparacao().cartasGloria(J1)) {
			assertEquals(RegraJogoException.AGUARDANDO_DECISAO,
					tentarUsarCarta(partida, J1, carta.id()).codigo(),
					"todas as cartas ficam bloqueadas durante o draft");
		}

		assertTrue(partida.eventos().stream().anyMatch(evento ->
				evento.acao().equals("COMBATE_FUGA_BLOQUEADA")));
		assertTrue(partida.eventos().stream().anyMatch(evento ->
				evento.acao().equals("HABILIDADE_CAPITAO")
						&& evento.detalhePublico().contains("para TRIPULACAO")));
		assertTrue(partida.impactosCombateAtual().stream().anyMatch(impacto ->
				impacto.alvoId().equals(J2)
						&& impacto.localRolado() == LocalImpacto.CANHOES
						&& impacto.localFinal() == LocalImpacto.CASCO
						&& impacto.redirecionadoCasco()));
	}

	@Test
	void cartaRerrolarCanhaoExecutaUmTesteIndependenteDeNavegacao() {
		Partida partida = criarPartida(Dado.comResultadosFixos(
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES));
		partida.rodada();
		partida.definirContextoUso(ContextoUso.COMBATE_NAVAL);
		partida.preparacao().removerTodasCartasGloria(J1);
		partida.preparacao().adicionarCartaGloria(J1, cartaGloria("CARTA-GLORIA-27"));

		Partida.ResultadoComando resultado = partida.aplicarComando(J1,
				partida.ultimaSequencia(J1) + 1,
				ObjetoJson.builder()
						.put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
						.put("carta", "CARTA-GLORIA-27")
						.build());

		assertTrue(resultado.aplicado());
		assertTrue(resultado.resultado().getBoolean("rerrolado").orElse(false));
		TestePericia teste = partida.testesPericia().get(partida.testesPericia().size() - 1);
		assertEquals(Pericia.NAVEGACAO, teste.pericia());
		assertEquals("CARTA_GLORIA", teste.contexto());
		assertEquals(0, teste.sucessos(), "os dados fixos são faces numéricas, sem sucesso");
	}

	private static Partida.DecisaoPendente responder(Partida partida, String opcao, String motivo) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, motivo);
		assertTrue(decisao.opcoes().contains(opcao), motivo);
		assertTrue(FixtureFase11.responder(partida, opcao).aplicado());
		return decisao;
	}
}
