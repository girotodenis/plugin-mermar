package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoEscoltaGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class EscoltaTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final String NPC_ESCOLTA = "NPC-NAV";
	private static final String NPC_PIRATA = "NPC-PI";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();

	private static Carta carta(String id) {
		return CATALOGO.cartas(TipoCarta.GLORIA).stream().filter(c -> c.id().equals(id)).findFirst()
				.orElseThrow();
	}

	private static Npc npcNaval(String id, String zona, TipoNavio tipo, Pericias pericias) {
		return new Npc(id, "Capitão " + id, CategoriaNpc.NAVAL, Nacao.ESPANHA, tipo, pericias, zona, false);
	}

	private static Navio navio(int rigidez, int carga, int tripulacao, int canhoes, int manobrabilidade) {
		return FixtureFase11.navio(rigidez, carga, tripulacao, canhoes, manobrabilidade);
	}

	private static Partida partida(FaceDado... faces) {
		Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(faces));
		FixtureFase11.definirNavios(partida, navio(2, 2, 1, 1, 1), navio(4, 2, 2, 1, 4));
		return partida;
	}

	private static void definirOuro(Partida partida, String jogador, int ouro) {
		FixtureFase11.adicionarEstado(partida, jogador,
				ObjetoJson.builder().put("ouro", BigDecimal.valueOf(ouro)).build());
	}

	private static void responder(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertTrue(decisao.opcoes().contains(opcao), "opção indisponível: " + opcao + " em " + decisao.opcoes());
		assertTrue(FixtureFase11.responder(partida, opcao).aplicado(), "resposta deveria aplicar: " + opcao);
	}

	private static void declarar(Partida partida, String opcaoJ1, String opcaoJ2) {
		assertNotNull(partida.decisaoPendente());
		assertEquals(J1, partida.decisaoPendente().jogadorId(), partida.decisaoPendente().id());
		FixtureFase11.responder(partida, opcaoJ1);
		assertNotNull(partida.decisaoPendente());
		assertEquals(J2, partida.decisaoPendente().jogadorId(), partida.decisaoPendente().id());
		FixtureFase11.responder(partida, opcaoJ2);
	}

	private static Partida partidaPvpComEscolta(String cartaId, int ouro, boolean comRecompensa,
			boolean navalNaZona) {
		Partida partida = partida();
		definirOuro(partida, J1, ouro);
		if (comRecompensa) {
			partida.adicionarRecompensa(J1, Nacao.INGLATERRA, 1, "teste");
		}
		partida.registrarMovimento(J1, "Z01", "");
		partida.inserirNpc(npcNaval(NPC_ESCOLTA, navalNaZona ? "Z01" : "Z02", TipoNavio.FRAGATA,
				new Pericias(2, 2, 2, 0)));
		partida.preparacao().adicionarCartaGloria(J1, carta(cartaId));
		return partida;
	}

	@Test
	void escolta13PvpPaga5ConsomeCartaERegistraProjecao() {
		verificarEscoltaPvpPagaERegistra("CARTA-GLORIA-13");
	}

	@Test
	void escolta19PvpPaga5ConsomeCartaERegistraProjecao() {
		verificarEscoltaPvpPagaERegistra("CARTA-GLORIA-19");
	}

	private static void verificarEscoltaPvpPagaERegistra(String cartaId) {
		Partida partida = partidaPvpComEscolta(cartaId, 10, false, true);
		Combate combate = partida.iniciarCombateNaval(J1, J2);

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "Escolta deveria ser oferecida no início do combate");
		assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_ESCOLTA), decisao.id());
		assertEquals(J1, decisao.jogadorId());
		assertEquals(EfeitoEscoltaGloria.OPCAO_NAO_USAR, decisao.opcoes().get(0));
		String opcao = cartaId + "@LUTAR@" + NPC_ESCOLTA;
		assertTrue(decisao.opcoes().contains(opcao), decisao.opcoes().toString());
		assertTrue(decisao.descricao().contains("Escolta"), decisao.descricao());
		assertTrue(decisao.descricao().contains("lutar no lugar"), decisao.descricao());
		assertTrue(decisao.descricao().contains("Capitão " + NPC_ESCOLTA), decisao.descricao());
		assertTrue(decisao.opcoesIndisponiveis().isEmpty());

		responder(partida, opcao);

		assertEquals(5, partida.ouro(J1), "Escolta debita 5 ouros");
		assertFalse(partida.preparacao().cartasGloria(J1).stream().anyMatch(c -> c.id().equals(cartaId)),
				"carta consumida ao confirmar");
		assertFalse(combate.encerrado(), "o combate continua com o navio naval no lugar do jogador");
		assertTrue(partida.eventos().stream()
				.anyMatch(e -> "COMBATE_ESCOLTA".equals(e.acao()) && e.detalhePublico().contains("luta no lugar")),
				"evento público da escolta");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(m -> J1.equals(m.destinatarioId()) && m.texto().contains("Escolta")),
				"mensagem privada da escolta");
		assertTrue(partida.visaoPrivadaPara(J1).paraJson().toString().contains("Escolta"),
				"projeção privada registra a resolução da carta");
		assertNotNull(partida.decisaoPendente());
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
				partida.decisaoPendente().id());
	}

	@Test
	void escoltaUsaValoresDoNpcNavalEJogadorNaoSofreDano() {
		Partida partida = partida(FaceDado.UM, FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.TRES, FaceDado.TRES);
		FixtureFase11.definirNavios(partida, navio(2, 2, 1, 1, 1), navio(4, 2, 2, 2, 5));
		definirOuro(partida, J1, 10);
		partida.registrarMovimento(J1, "Z01", "");
		// Navio naval distinto do navio do jogador: Navegação 1, tripulação 3, canhões 3.
		partida.inserirNpc(npcNaval(NPC_ESCOLTA, "Z01", TipoNavio.FRAGATA, new Pericias(1, 2, 2, 0)));
		partida.preparacao().adicionarCartaGloria(J1, carta("CARTA-GLORIA-13"));

		partida.iniciarCombateNaval(J1, J2);
		responder(partida, "CARTA-GLORIA-13@LUTAR@" + NPC_ESCOLTA);
		declarar(partida, "ATIRAR", "ATIRAR");

		TestePericia testeJ1 = partida.testesPericia().stream()
				.filter(t -> t.jogadorId().equals(J1) && t.pericia() == Pericia.NAVEGACAO)
				.reduce((a, b) -> b).orElseThrow();
		assertEquals(1, testeJ1.quantidadeDados(),
				"o teste de Navegação usa a navegação do NPC naval, não a do capitão do jogador");

		int tripulacaoJ1Antes = 1;
		int tripulacaoNpcAntes = 3;
		assertEquals(tripulacaoJ1Antes, partida.tripulacaoAtual(J1), "jogador não perde tripulação");
		Npc npc = partida.npcPorId(NPC_ESCOLTA).orElseThrow();
		assertEquals(tripulacaoNpcAntes - 2, npc.tripulacaoAtual(),
				"os impactos de tripulação são aplicados ao navio naval escoltado");
		for (LocalImpacto local : LocalImpacto.values()) {
			assertEquals(0, partida.dano(J1, local), "jogador não sofre dano no local " + local);
		}
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
				partida.decisaoPendente().id());
	}

	@Test
	void escoltaPerdidaNaoMataJogadorERemoveNpcComEstadoLimpo() {
		Partida partida = partida(FaceDado.UM,
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.SUCESSO_1);
		FixtureFase11.definirNavios(partida, navio(2, 2, 1, 1, 1), navio(4, 2, 2, 3, 5));
		definirOuro(partida, J1, 10);
		partida.registrarMovimento(J1, "Z01", "");
		partida.inserirNpc(npcNaval(NPC_ESCOLTA, "Z01", TipoNavio.FRAGATA, new Pericias(1, 2, 2, 0)));
		partida.preparacao().adicionarCartaGloria(J1, carta("CARTA-GLORIA-13"));

		Combate combate = partida.iniciarCombateNaval(J1, J2);
		responder(partida, "CARTA-GLORIA-13@LUTAR@" + NPC_ESCOLTA);
		declarar(partida, "ATIRAR", "ATIRAR");

		int protecoes = 0;
		while (partida.decisaoPendente() != null && protecoes++ < 10) {
			Partida.DecisaoPendente decisao = partida.decisaoPendente();
			String escolha = decisao.opcoes().contains("CASCO") ? "CASCO" : decisao.opcoes().get(0);
			FixtureFase11.responder(partida, escolha);
		}

		assertTrue(combate.encerrado(), "o casco do navio naval afundou e o combate encerrou");
		assertEquals(Combate.Desfecho.VITORIA_NAVAL, combate.desfecho());
		assertEquals(J2, combate.vencedorId());
		assertEquals(J1, combate.perdedorId());
		assertFalse(partida.capitaesMortos().contains(J1), "o jogador escoltado não é morto");
		for (LocalImpacto local : LocalImpacto.values()) {
			assertEquals(0, partida.dano(J1, local), "navio do jogador permanece intacto: " + local);
		}
		assertTrue(partida.npcs().stream().noneMatch(n -> n.id().equals(NPC_ESCOLTA)),
				"navio naval derrotado é removido sem duplicação");
		assertFalse(partida.npcEmEscoltaAtiva(NPC_ESCOLTA), "estado de escolta limpo ao final");
		assertFalse(partida.emCombate());
		assertNull(partida.decisaoPendente());
	}

	@Test
	void escoltaVencedoraEntregaPremioDoPirataJogadorAoJogador() {
		Partida partida = partida(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.SUCESSO_1,
				FaceDado.UM, FaceDado.UM,
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.SUCESSO_1);
		FixtureFase11.definirNavios(partida, navio(2, 2, 1, 1, 1), navio(1, 2, 1, 1, 1));
		definirOuro(partida, J1, 10);
		partida.registrarMovimento(J1, "Z01", "");
		partida.adicionarRecompensa(J2, Nacao.INGLATERRA, 1, "pirata de teste");
		partida.inserirNpc(npcNaval(NPC_ESCOLTA, "Z01", TipoNavio.FRAGATA, new Pericias(4, 2, 2, 0)));
		partida.preparacao().adicionarCartaGloria(J1, carta("CARTA-GLORIA-19"));

		Combate combate = partida.iniciarCombateNaval(J1, J2);
		responder(partida, "CARTA-GLORIA-19@LUTAR@" + NPC_ESCOLTA);
		declarar(partida, "ATIRAR", "ATIRAR");

		int protecoes = 0;
		while (partida.decisaoPendente() != null && protecoes++ < 10) {
			Partida.DecisaoPendente decisao = partida.decisaoPendente();
			String escolha = decisao.opcoes().contains("CASCO") ? "CASCO" : decisao.opcoes().get(0);
			FixtureFase11.responder(partida, escolha);
		}

		assertTrue(combate.encerrado());
		assertEquals(Combate.Desfecho.VITORIA_NAVAL, combate.desfecho());
		assertEquals(J1, combate.vencedorId());
		assertEquals(J2, combate.perdedorId());
		assertTrue(partida.capitaesMortos().contains(J2), "o capitão pirata derrotado é removido");
		// 10 - 5 (custo) + 5 (prêmio de 1 nível de recompensa) = 10.
		assertEquals(10, partida.ouro(J1),
				"o jogador recebe o prêmio do pirata derrotado pelo navio naval");
		assertTrue(partida.eventos().stream()
				.anyMatch(e -> "PREMIO".equals(e.acao()) && e.detalhePublico().contains(J2)),
				"evento público do prêmio");
		for (LocalImpacto local : LocalImpacto.values()) {
			assertEquals(0, partida.dano(J1, local), "jogador não sofre dano: " + local);
		}
		assertFalse(partida.npcEmEscoltaAtiva(NPC_ESCOLTA));
		assertTrue(partida.npcPorId(NPC_ESCOLTA).isPresent(), "navio naval vencedor permanece no mapa");
	}

	@Test
	void escoltaVencedoraPorAbordagemEntregaSaqueDoJogadorDerrotado() {
		Partida partida = partida(
				// rodada 1: J1 (NPC escoltado, Navegação 4) e J2 sem sucessos
				FaceDado.UM, FaceDado.UM, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.UM,
				// rodada 2: J1 vence a Navegação e declara ABORDAR
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.UM,
				// combate de tripulação: liderança do NPC escoltado vence
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.UM, FaceDado.UM);
		FixtureFase11.definirNavios(partida, navio(2, 2, 1, 1, 1), navio(4, 4, 1, 1, 4));
		definirOuro(partida, J1, 10);
		definirOuro(partida, J2, 7);
		partida.registrarMovimento(J1, "Z01", "");
		partida.inserirNpc(npcNaval(NPC_ESCOLTA, "Z01", TipoNavio.FRAGATA, new Pericias(4, 2, 2, 0)));
		partida.preparacao().adicionarCartaGloria(J1, carta("CARTA-GLORIA-13"));

		Combate combate = partida.iniciarCombateNaval(J1, J2);
		responder(partida, "CARTA-GLORIA-13@LUTAR@" + NPC_ESCOLTA);
		declarar(partida, "ATIRAR", "ATIRAR");
		declarar(partida, "ABORDAR", "ATIRAR");

		assertTrue(combate.encerrado(), "a abordagem encerrou o combate");
		assertEquals(Combate.Desfecho.VITORIA_TRIPULACAO, combate.desfecho());
		assertEquals(J1, combate.vencedorId());
		assertEquals(J2, combate.perdedorId());
		assertTrue(partida.capitaoMorto(J2), "o jogador derrotado é capturado");
		assertFalse(partida.capitaoMorto(J1), "o jogador escoltado não é morto");
		Saque.Oportunidade saque = partida.saquePendente(J1).orElseThrow(
				() -> new AssertionError("o jogador vencedor recebe o saque do derrotado"));
		assertEquals(J2, saque.alvoId());
		assertEquals(7, saque.ouroDisponivel(), "o espólio do jogador derrotado vai para o jogador");
		assertTrue(saque.permiteSaque());
		assertTrue(partida.saquePendente(J2).isEmpty());
		assertEquals(5, partida.ouro(J1), "apenas o custo de 5 ouros foi debitado");
		for (LocalImpacto local : LocalImpacto.values()) {
			assertEquals(0, partida.dano(J1, local), "jogador não sofre dano: " + local);
		}
		assertFalse(partida.npcEmEscoltaAtiva(NPC_ESCOLTA));
		assertTrue(partida.npcPorId(NPC_ESCOLTA).isPresent(), "navio naval vencedor permanece no mapa");
		for (LocalImpacto local : LocalImpacto.values()) {
			assertEquals(0, partida.npcPorId(NPC_ESCOLTA).orElseThrow().dano(local),
					"danos do navio naval são restaurados ao final: " + local);
		}
	}

	@Test
	void escoltaEvitaBatalhaContraNpcPirataSemConsumirTurnoDeBatalha() {
		verificarEscoltaEvitaPirata("CARTA-GLORIA-13");
	}

	@Test
	void escolta19EvitaBatalhaContraNpcPirataSemConsumirTurnoDeBatalha() {
		verificarEscoltaEvitaPirata("CARTA-GLORIA-19");
	}

	private static void verificarEscoltaEvitaPirata(String cartaId) {
		Partida partida = partida();
		definirOuro(partida, J1, 10);
		partida.registrarMovimento(J1, "Z01", "");
		partida.inserirNpc(npcNaval(NPC_ESCOLTA, "Z01", TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0)));
		partida.inserirNpc(FixtureFase11.npcPirata(NPC_PIRATA, "Z01"));
		partida.preparacao().adicionarCartaGloria(J1, carta(cartaId));

		Combate combate = partida.iniciarCombateNaval(NPC_PIRATA, J1);

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_ESCOLTA), decisao.id());
		assertEquals(J1, decisao.jogadorId());
		String opcao = cartaId + "@EVITAR@" + NPC_ESCOLTA;
		assertTrue(decisao.opcoes().contains(opcao), decisao.opcoes().toString());
		assertTrue(decisao.descricao().contains("evitar a batalha"), decisao.descricao());

		responder(partida, opcao);

		assertTrue(combate.encerrado(), "o encontro/batalha é cancelado sem rodadas");
		assertEquals(Combate.Desfecho.SEM_VENCEDOR, combate.desfecho());
		assertFalse(partida.emCombate());
		assertTrue(partida.testesPericia().isEmpty(), "nenhum teste de combate é rolado");
		assertEquals(5, partida.ouro(J1));
		assertFalse(partida.preparacao().cartasGloria(J1).stream().anyMatch(c -> c.id().equals(cartaId)));
		assertTrue(partida.npcPorId(NPC_PIRATA).isPresent(), "o NPC pirata permanece no mapa");
		assertEquals(1, partida.npcs().stream().filter(n -> n.id().equals(NPC_ESCOLTA)).count(),
				"o navio naval não é duplicado");
		assertTrue(partida.eventos().stream()
				.anyMatch(e -> "COMBATE_ESCOLTA".equals(e.acao()) && e.detalhePublico().contains("evita a batalha")),
				"evento público da batalha evitada");
		assertTrue(partida.visaoPrivadaPara(J1).paraJson().toString().contains("Escolta"));
		assertNull(partida.decisaoPendente());
	}

	@Test
	void recusarEscoltaMantemCartaEOuroESegueCombate() {
		Partida partida = partidaPvpComEscolta("CARTA-GLORIA-13", 10, false, true);
		partida.iniciarCombateNaval(J1, J2);
		assertTrue(partida.decisaoPendente().id().startsWith(Partida.DECISAO_COMBATE_ESCOLTA));

		responder(partida, EfeitoEscoltaGloria.OPCAO_NAO_USAR);

		assertEquals(10, partida.ouro(J1));
		assertTrue(partida.preparacao().cartasGloria(J1).stream().anyMatch(c -> c.id().equals("CARTA-GLORIA-13")));
		assertNotNull(partida.decisaoPendente());
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
				partida.decisaoPendente().id());
	}

	@Test
	void semCartaOCombateNaoAbreDecisaoDeEscolta() {
		Partida partida = partida();
		definirOuro(partida, J1, 10);
		partida.registrarMovimento(J1, "Z01", "");
		partida.inserirNpc(npcNaval(NPC_ESCOLTA, "Z01", TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0)));

		partida.iniciarCombateNaval(J1, J2);

		assertNotNull(partida.decisaoPendente());
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
				partida.decisaoPendente().id());
	}

	@Test
	void semOuroSemNavioOuComRecompensaExibeOpcaoDesabilitadaComMotivoERejeitaUsoDireto() {
		Partida semOuro = partidaPvpComEscolta("CARTA-GLORIA-13", 4, false, true);
		semOuro.iniciarCombateNaval(J1, J2);
		verificarIndisponivel(semOuro, "CARTA-GLORIA-13", "5 ouros");

		Partida semNavio = partidaPvpComEscolta("CARTA-GLORIA-13", 10, false, false);
		semNavio.iniciarCombateNaval(J1, J2);
		verificarIndisponivel(semNavio, "CARTA-GLORIA-13", "mesma zona");

		Partida comRecompensa = partidaPvpComEscolta("CARTA-GLORIA-13", 10, true, true);
		comRecompensa.iniciarCombateNaval(J1, J2);
		verificarIndisponivel(comRecompensa, "CARTA-GLORIA-13", "recompensas");

		verificarRejeicaoUsoDireto("CARTA-GLORIA-13", 4, false, true,
				RegraJogoException.OURO_INSUFICIENTE, "5 ouros");
		verificarRejeicaoUsoDireto("CARTA-GLORIA-19", 10, false, false,
				RegraJogoException.ALVO_INVALIDO, "mesma zona");
		verificarRejeicaoUsoDireto("CARTA-GLORIA-13", 10, true, true,
				RegraJogoException.RECOMPENSA_INVALIDA, "recompensas");
	}

	private static void verificarIndisponivel(Partida partida, String cartaId, String trechoMotivo) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		String opcaoIndisponivel = cartaId + "@" + EfeitoEscoltaGloria.SUFIXO_INDISPONIVEL;
		assertTrue(decisao.opcoes().contains(opcaoIndisponivel), decisao.opcoes().toString());
		String motivo = decisao.opcoesIndisponiveis().get(opcaoIndisponivel);
		assertNotNull(motivo, "motivo da opção desabilitada");
		assertTrue(motivo.contains(trechoMotivo), motivo);
		assertTrue(decisao.descricao().contains("indisponível"), decisao.descricao());
		// Selecionar a opção desabilitada não gasta ouro nem consome a carta.
		int ouroAntes = partida.ouro(J1);
		FixtureFase11.responder(partida, opcaoIndisponivel);
		assertEquals(ouroAntes, partida.ouro(J1));
		assertTrue(partida.preparacao().cartasGloria(J1).stream().anyMatch(c -> c.id().equals(cartaId)));
		// O combate segue normalmente.
		assertNotNull(partida.decisaoPendente());
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
				partida.decisaoPendente().id());
	}

	private static void verificarRejeicaoUsoDireto(String cartaId, int ouro, boolean comRecompensa,
			boolean navalNaZona, String codigoEsperado, String trechoMotivo) {
		Partida partida = partidaPvpComEscolta(cartaId, ouro, comRecompensa, navalNaZona);
		int ouroAntes = partida.ouro(J1);
		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando(J1, partida.ultimaSequencia(J1) + 1,
						ObjetoJson.builder().put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
								.put("carta", cartaId).build()));
		assertEquals(codigoEsperado, erro.codigo());
		assertTrue(erro.getMessage().contains(trechoMotivo), erro.getMessage());
		assertEquals(ouroAntes, partida.ouro(J1), "rejeição não gasta ouro");
		assertTrue(partida.preparacao().cartasGloria(J1).stream().anyMatch(c -> c.id().equals(cartaId)),
				"rejeição mantém a carta na mão");
	}

	@Test
	void registroExpõeCapacidadeDeEscolta() {
		assertTrue(RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.ESCOLTA, EfeitoEscoltaGloria.class).isPresent());
	}
}
