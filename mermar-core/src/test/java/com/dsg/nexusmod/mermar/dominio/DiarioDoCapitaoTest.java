package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMovimentoNavalGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoPosBatalha;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.efeito.contexto.ContextoEfeitoPartida;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.DiarioDoCapitao;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class DiarioDoCapitaoTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();
	private static final String CARTA_41 = "CARTA-GLORIA-41";
	private static final String CARTA_45 = "CARTA-GLORIA-45";

	private static final class AleatoriedadeNeutra implements Aleatoriedade {

		@Override
		public <T> void embaralhar(List<T> lista) {
		}

		@Override
		public int proximoInt(int limite) {
			return 0;
		}
	}

	private static Carta cartaOficial(String id) {
		return CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals(id)).findFirst().orElseThrow();
	}

	private static Partida partidaOficial() {
		Preparacao preparacao = new Preparacao(CATALOGO, List.of(J1, J2), new AleatoriedadeNeutra());
		preparacao.escolherNavio(J1, TipoNavio.CARAVELA);
		preparacao.escolherNavio(J2, TipoNavio.ESCUNA);
		return new Partida("M-DIARIO", List.of(J1, J2), preparacao,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
	}

	private static Partida partidaComDiarioNoBaralho(String nome, String cartaId) {
		Preparacao preparacao = new Preparacao(CATALOGO, List.of(J1, J2), new AleatoriedadeNeutra());
		preparacao.escolherNavio(J1, TipoNavio.CARAVELA);
		preparacao.escolherNavio(J2, TipoNavio.ESCUNA);
		for (Carta carta : CATALOGO.cartas(TipoCarta.GLORIA)) {
			if (!cartaId.equals(carta.id())) {
				preparacao.retirarCarta(TipoCarta.GLORIA, carta.id());
			}
		}
		return new Partida(nome, List.of(J1, J2), preparacao, Dado.comSorteio(() -> FaceDado.SUCESSO_1));
	}

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static Partida.ResultadoComando resolver(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertTrue(decisao.opcoes().contains(opcao),
				"opção indisponível: " + opcao + " em " + decisao.opcoes());
		return enviar(partida, decisao.jogadorId(), ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build());
	}

	private static Npc npcNaval(String id, String capitao, Nacao nacao, String zona) {
		return new Npc(id, capitao, CategoriaNpc.NAVAL, nacao, TipoNavio.FRAGATA,
				new Pericias(2, 2, 2, 0), zona, false);
	}

	private static Npc npcPirata(String id, String zona) {
		return new Npc(id, "Capitão Pirata", CategoriaNpc.PIRATA, Nacao.DESCONHECIDA,
				TipoNavio.ESCUNA, new Pericias(2, 2, 2, 0), zona, false);
	}

	private static void removerTodasGloriasDoBaralho(Partida partida) {
		for (Carta carta : CATALOGO.cartas(TipoCarta.GLORIA)) {
			partida.preparacao().retirarCarta(TipoCarta.GLORIA, carta.id());
		}
	}

	private static ObjetoJson rastrear(String alvo) {
		return ObjetoJson.builder().put("acao", Partida.ACAO_RASTREAR).put("alvo", alvo).build();
	}

	private static Dado dadoRastreioSucessoNavegacaoSemSucessos() {
		return Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES);
	}

	@Test
	void capacidadeDeclaraMomentosEMapeiaOefeito() {
		EfeitoPosBatalha posBatalha = RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.DIARIO_DO_CAPITAO, EfeitoPosBatalha.class).orElseThrow();
		assertEquals(Set.of(EfeitoPosBatalha.Momento.APOS_ATAQUE_MERCANTE,
				EfeitoPosBatalha.Momento.APOS_COMBATE_TRIPULACAO,
				EfeitoPosBatalha.Momento.AO_RECEBER_CARTA), posBatalha.momentosDisponiveis());
		assertTrue(RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.DIARIO_DO_CAPITAO, EfeitoMovimentoNavalGloria.class).isPresent());
	}

	@Test
	void usoDiretoForaDaJanelaRejeitaSemAlterarEstado() {
		Partida partida = partidaOficial();
		partida.rodada();
		partida.registrarMovimento(J1, "Z01", "");
		partida.inserirNpc(npcNaval("NPC-NAV", "Capitão Naval", Nacao.ESPANHA, "Z04"));
		partida.preparacao().adicionarCartaGloria(J1, cartaOficial(CARTA_41));
		partida.definirContextoUso(ContextoUso.COMBATE_TRIPULACAO);

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, ObjetoJson.builder()
						.put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
						.put("carta", CARTA_41)
						.build()));

		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(erro.getMessage().contains("Diário do capitão"), erro.getMessage());
		assertEquals("Z04", partida.npcPorId("NPC-NAV").orElseThrow().zonaId());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_41)), "carta deve permanecer na mão");
		assertNull(partida.decisaoPendente());
	}

	@Test
	void aoReceberCartaAbreJanelaImediataERecusarMantemCarta() {
		Partida partida = partidaComDiarioNoBaralho("M-DIARIO-RECEBER", CARTA_41);
		partida.rodada();
		partida.registrarMovimento(J1, "Z01", "");
		partida.inserirNpc(npcNaval("NPC-NAV", "Capitão Naval", Nacao.ESPANHA, "Z04"));

		assertTrue(partida.concederGloriaPublica(J1, MotivoGloria.COMBATE_VENCIDO));

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "ao receber a carta a janela deve abrir imediatamente");
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_DIARIO), decisao.id());
		assertEquals(J1, decisao.jogadorId());
		assertTrue(decisao.descricao().contains("Diário do capitão"), decisao.descricao());
		assertTrue(decisao.descricao().contains("Capitão Naval"), decisao.descricao());
		assertTrue(decisao.descricao().contains("Tortuga"), decisao.descricao());
		assertTrue(decisao.descricao().contains("Havana"), decisao.descricao());
		assertEquals(Partida.OPCAO_NAO_USAR, decisao.opcoes().get(0));
		assertTrue(decisao.opcoes().containsAll(List.of("Z02", "Z09")), decisao.opcoes().toString());
		assertTrue(decisao.dadosSelecionaveis().isEmpty());

		resolver(partida, Partida.OPCAO_NAO_USAR);

		assertNull(partida.decisaoPendente());
		assertEquals("Z04", partida.npcPorId("NPC-NAV").orElseThrow().zonaId());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_41)), "recusar mantém a carta");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Diário do capitão")
						&& mensagem.texto().contains("recusada")),
				"recusa deve ser registrada em mensagem privada");
	}

	@Test
	void aoReceberCartaAceitarMoveUmaZonaRegistraEConsomeCarta() {
		Partida partida = partidaComDiarioNoBaralho("M-DIARIO-MOVER", CARTA_41);
		partida.rodada();
		partida.registrarMovimento(J1, "Z01", "");
		partida.inserirNpc(npcNaval("NPC-NAV", "Capitão Naval", Nacao.ESPANHA, "Z04"));
		int descarteAntes = partida.preparacao().cartasGloriaNoDescarte();

		assertTrue(partida.concederGloriaPublica(J1, MotivoGloria.COMBATE_VENCIDO));
		resolver(partida, "Z02");

		assertNull(partida.decisaoPendente());
		assertEquals("Z02", partida.npcPorId("NPC-NAV").orElseThrow().zonaId());
		assertEquals(descarteAntes + 1, partida.preparacao().cartasGloriaNoDescarte(),
				"confirmar consome e descarta a carta");
		assertFalse(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_41)), "carta deve ser consumida");
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())
						&& evento.detalhePublico().contains("Diário do capitão")
						&& evento.detalhePublico().contains("Capitão Naval")
						&& evento.detalhePublico().contains("Tortuga")
						&& evento.detalhePublico().contains("Havana")),
				"evento público deve registrar o movimento com nomes legíveis");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Diário do capitão")
						&& mensagem.texto().contains("Tortuga")
						&& mensagem.texto().contains("Havana")),
				"mensagem privada deve registrar o movimento");
		assertTrue(partida.visaoPrivadaPara(J1).paraJson().toString()
				.contains("Diário do capitão: o navio naval de Capitão Naval moveu de Tortuga para Havana"),
				"projeção privada deve registrar a resolução");
		assertEquals(partida.visaoPublicaPara(J1).paraJson().get("eventos"),
				partida.visaoPublicaPara(J2).paraJson().get("eventos"),
				"eventos públicos devem ser iguais entre jogadores");
	}

	@Test
	void semNpcNavalNaoAbreJanelaNemAlteraEstado() {
		Partida partida = partidaComDiarioNoBaralho("M-DIARIO-SEM-NPC", CARTA_41);
		partida.rodada();
		partida.registrarMovimento(J1, "Z01", "");
		partida.inserirNpc(npcPirata("NPC-PIRATA", "Z01"));
		int eventosAntes = partida.eventos().size();

		assertTrue(partida.concederGloriaPublica(J1, MotivoGloria.COMBATE_VENCIDO));

		assertNull(partida.decisaoPendente(), "sem NPC naval não há opção de movimento");
		assertEquals("Z01", partida.npcPorId("NPC-PIRATA").orElseThrow().zonaId());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_41)), "carta mantida na mão");
		assertFalse(partida.eventos().stream().skip(eventosAntes)
				.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())));
		assertTrue(partida.visaoPrivadaPara(J1).paraJson().toString().contains("Glória +1"),
				"apenas a glória pública é registrada");
	}

	@Test
	void navioNavalMaisProximoConsideraDistanciaNoMapaEDesempataPorId() {
		Partida partida = partidaOficial();
		partida.rodada();
		partida.registrarMovimento(J1, "Z01", "");
		partida.inserirNpc(npcPirata("NPC-PIRATA", "Z01"));
		partida.inserirNpc(npcNaval("NPC-LONGE", "Capitão Longe", Nacao.FRANCA, "Z03"));
		partida.inserirNpc(npcNaval("NPC-B", "Capitão B", Nacao.ESPANHA, "Z02"));
		partida.inserirNpc(npcNaval("NPC-A", "Capitão A", Nacao.INGLATERRA, "Z04"));
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(partida);
		Gloria gloria = new Gloria(cartaOficial(CARTA_41));

		EfeitoMovimentoNavalGloria.Alvo alvo = DiarioDoCapitao.INSTANCIA.alvo(contexto, J1, gloria)
				.orElseThrow();

		assertEquals("NPC-A", alvo.npcId(), "desempate por identificador entre navios à mesma distância");
		assertEquals("Z04", alvo.origem());
		assertEquals("Tortuga", alvo.origemNome());
		assertTrue(alvo.destinos().containsAll(List.of("Z01", "Z02", "Z09")), alvo.destinos().toString());
	}

	@Test
	void moverValidaAdjacenciaEMoveExatamenteUmaZona() {
		Partida partida = partidaOficial();
		partida.rodada();
		partida.registrarMovimento(J1, "Z01", "");
		partida.inserirNpc(npcNaval("NPC-NAV", "Capitão Naval", Nacao.ESPANHA, "Z04"));
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(partida);
		Gloria gloria = new Gloria(cartaOficial(CARTA_41));

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> DiarioDoCapitao.INSTANCIA.mover(contexto, J1, gloria, "NPC-NAV", "Z03"));

		assertEquals(RegraJogoException.MOVIMENTO_INVALIDO, erro.codigo());
		assertEquals("Z04", partida.npcPorId("NPC-NAV").orElseThrow().zonaId());
	}

	@Test
	void vitoriaEmCombateDeTripulacaoOfereceDiarioEMoveNavioNaval() {
		Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.UM));
		FixtureFase11.definirNavios(partida, FixtureFase11.navio(4, 2, 3, 2, 4),
				FixtureFase11.navio(4, 4, 1, 1, 4));
		removerTodasGloriasDoBaralho(partida);
		partida.preparacao().adicionarCartaGloria(J1, cartaOficial(CARTA_41));
		partida.registrarMovimento(J1, "Z01", "");
		partida.inserirNpc(npcNaval("NPC-NAV", "Capitão Naval", Nacao.ESPANHA, "Z04"));

		Tripulacao tripulacao = partida.iniciarCombateTripulacao(J1, "GRUPO", 1, 0);

		assertEquals(J1, tripulacao.vencedorId());
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "vitória em combate de tripulação deve oferecer Diário do capitão");
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_DIARIO), decisao.id());
		assertTrue(decisao.opcoes().contains("Z01"), decisao.opcoes().toString());

		resolver(partida, "Z01");

		assertNull(partida.decisaoPendente());
		assertEquals("Z01", partida.npcPorId("NPC-NAV").orElseThrow().zonaId());
		assertFalse(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_41)));
	}

	@Test
	void vitoriaNoAtaqueMercanteOfereceDiarioEMoveNavioNaval() {
		Partida partida = FixtureFase09.partida(dadoRastreioSucessoNavegacaoSemSucessos(),
				FixtureFase09.CargaTeste.simples(4), FixtureFase09.CargaTeste.simples(4),
				FixtureFase09.CargaTeste.simples(4));
		removerTodasGloriasDoBaralho(partida);
		partida.preparacao().adicionarCartaGloria(J1, cartaOficial(CARTA_41));
		partida.preparacao().substituirNavio(J1, FixtureFase11.navio(4, 4, 3, 2, 4));
		partida.registrarMovimento(J1, "Z01", "");
		partida.inserirNpc(npcNaval("NPC-NAV", "Capitão Naval", Nacao.ESPANHA, "Z04"));

		assertTrue(enviar(partida, J1, rastrear("MERCADOR-Z01")).aplicado());
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "ataque mercante vencido deve oferecer Diário do capitão");
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_DIARIO), decisao.id());

		resolver(partida, "Z02");

		assertNull(partida.decisaoPendente());
		assertEquals("Z02", partida.npcPorId("NPC-NAV").orElseThrow().zonaId());
		assertFalse(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_41)));
	}

	@Test
	void semNpcNavalNoPosBatalhaNaoOfereceDiarioEMantemCarta() {
		Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.UM));
		FixtureFase11.definirNavios(partida, FixtureFase11.navio(4, 2, 3, 2, 4),
				FixtureFase11.navio(4, 4, 1, 1, 4));
		removerTodasGloriasDoBaralho(partida);
		partida.preparacao().adicionarCartaGloria(J1, cartaOficial(CARTA_41));

		Tripulacao tripulacao = partida.iniciarCombateTripulacao(J1, "GRUPO", 1, 0);

		assertEquals(J1, tripulacao.vencedorId());
		assertNull(partida.decisaoPendente(), "sem NPC naval não há oferta");
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_41)));
	}

	@Test
	void ambasAsCopiasOferecemAJanelaEMovemONavio() {
		for (String cartaId : List.of(CARTA_41, CARTA_45)) {
			Partida partida = partidaComDiarioNoBaralho("M-DIARIO-COPIA-" + cartaId, cartaId);
			partida.rodada();
			partida.registrarMovimento(J1, "Z01", "");
			partida.inserirNpc(npcNaval("NPC-NAV", "Capitão Naval", Nacao.ESPANHA, "Z04"));

			assertTrue(partida.concederGloriaPublica(J1, MotivoGloria.COMBATE_VENCIDO));
			Partida.DecisaoPendente decisao = partida.decisaoPendente();
			assertNotNull(decisao, "carta " + cartaId + " deve abrir a janela");
			assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_DIARIO), decisao.id());
			assertTrue(decisao.descricao().contains("Diário do capitão"), decisao.descricao());

			resolver(partida, "Z02");

			assertEquals("Z02", partida.npcPorId("NPC-NAV").orElseThrow().zonaId(),
					"carta " + cartaId + " deve mover o navio");
			assertFalse(partida.preparacao().cartasGloria(J1).stream()
					.anyMatch(carta -> carta.id().equals(cartaId)));
		}
	}
}
