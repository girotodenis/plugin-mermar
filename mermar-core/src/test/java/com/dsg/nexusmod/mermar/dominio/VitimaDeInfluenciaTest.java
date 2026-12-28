package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoRecompensaVitoriaGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.VitimaDeInfluencia;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class VitimaDeInfluenciaTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final String J3 = "J3";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();
	private static final String CARTA_39 = "CARTA-GLORIA-39";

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

	private static Partida partidaOficial(String nome, List<String> jogadores) {
		Preparacao preparacao = new Preparacao(CATALOGO, jogadores, new AleatoriedadeNeutra());
		for (String jogador : jogadores) {
			preparacao.escolherNavio(jogador, J1.equals(jogador) ? TipoNavio.CARAVELA : TipoNavio.ESCUNA);
		}
		return new Partida(nome, jogadores, preparacao, Dado.comSorteio(() -> FaceDado.SUCESSO_1));
	}

	private static Partida partidaOficial(String nome) {
		return partidaOficial(nome, List.of(J1, J2));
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

	private static Npc npcNaval(String id, Nacao nacao, String zona) {
		return new Npc(id, "Capitão Naval", CategoriaNpc.NAVAL, nacao, TipoNavio.FRAGATA,
				new Pericias(2, 2, 2, 0), zona, false);
	}

	private static Npc npcPirata(String id, String zona) {
		return new Npc(id, "Capitão Pirata", CategoriaNpc.PIRATA, Nacao.DESCONHECIDA, TipoNavio.ESCUNA,
				new Pericias(2, 2, 2, 0), zona, false);
	}

	/** Retira todas as cartas oficiais de glória do baralho para isolar o gatilho testado. */
	private static void esvaziarBaralhoGloria(Partida partida) {
		for (Carta carta : CATALOGO.cartas(TipoCarta.GLORIA)) {
			partida.preparacao().retirarCarta(TipoCarta.GLORIA, carta.id());
		}
	}

	private static Partida partidaComCartaNoDono(String nome, String dono) {
		Partida partida = partidaOficial(nome);
		esvaziarBaralhoGloria(partida);
		partida.preparacao().adicionarCartaGloria(dono, cartaOficial(CARTA_39));
		return partida;
	}

	private static void derrotarNpcNaval(Partida partida, Npc npc) {
		partida.inserirNpc(npc);
		partida.iniciarCombateTripulacao(J1, npc.id(), 1, 1);
	}

	private static ObjetoJson rastrear(String alvo) {
		return ObjetoJson.builder().put("acao", Partida.ACAO_RASTREAR).put("alvo", alvo).build();
	}

	private static Dado dadoRastreioSucessoNavegacaoSemSucessos() {
		return Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES);
	}

	@Test
	void capacidadeRegistradaEUsaMotivoProprio() {
		EfeitoRecompensaVitoriaGloria capacidade = RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.VITIMA_DE_INFLUENCIA, EfeitoRecompensaVitoriaGloria.class).orElseThrow();

		assertTrue(capacidade == VitimaDeInfluencia.INSTANCIA);
		assertEquals("GLORIA_VITIMA_DE_INFLUENCIA", EfeitoRecompensaVitoriaGloria.MOTIVO_RECOMPENSA);
		assertEquals("navio naval NPC", EfeitoRecompensaVitoriaGloria.Origem.NAVIO_NAVAL_NPC.rotulo());
		assertEquals("ataque mercante", EfeitoRecompensaVitoriaGloria.Origem.ATAQUE_MERCANTE.rotulo());
	}

	@Test
	void usoDiretoForaDoGatilhoRejeitaSemAlterarEstado() {
		Partida partida = partidaOficial("M-VITIMA-DIRETO");
		partida.rodada();
		partida.registrarMovimento(J2, "Z01", "");
		esvaziarBaralhoGloria(partida);
		partida.preparacao().adicionarCartaGloria(J1, cartaOficial(CARTA_39));

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, ObjetoJson.builder()
						.put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
						.put("carta", CARTA_39)
						.build()));

		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(erro.getMessage().contains("Vítima de influência"), erro.getMessage());
		assertEquals(0, partida.tabuleiro().recompensa(J2, Nacao.ESPANHA));
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_39)), "carta deve permanecer na mão");
		assertNull(partida.decisaoPendente());
	}

	@Test
	void outroJogadorVenceNavioNavalNpcRecebeDecisaoEAtribuicaoConsomeCarta() {
		Partida partida = partidaComCartaNoDono("M-VITIMA-NPC", J2);
		int descarteAntes = partida.preparacao().cartasGloriaNoDescarte();

		derrotarNpcNaval(partida, npcNaval("NPC-NAV", Nacao.ESPANHA, "Z01"));

		assertEquals(1, partida.tabuleiro().recompensa(J1, Nacao.ESPANHA),
				"derrota naval normal concede a recompensa base");
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "outro jogador deve receber a decisão de Vítima de influência");
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_VITIMA), decisao.id());
		assertEquals(J2, decisao.jogadorId(), "decisão pertence ao dono da carta, não ao vencedor");
		assertEquals(List.of(EfeitoRecompensaVitoriaGloria.OPCAO_NAO_USAR,
				EfeitoRecompensaVitoriaGloria.OPCAO_ATRIBUIR), decisao.opcoes());
		assertTrue(decisao.dadosSelecionaveis().isEmpty());
		assertTrue(decisao.descricao().contains("Vítima de influência"), decisao.descricao());
		assertTrue(decisao.descricao().contains(J1), decisao.descricao());
		assertTrue(decisao.descricao().contains("ESPANHA"), decisao.descricao());
		assertTrue(decisao.descricao().contains("navio naval NPC"), decisao.descricao());
		assertTrue(decisao.descricao().contains("nível 1 → 2"), decisao.descricao());

		resolver(partida, EfeitoRecompensaVitoriaGloria.OPCAO_ATRIBUIR);

		assertNull(partida.decisaoPendente());
		assertEquals(2, partida.tabuleiro().recompensa(J1, Nacao.ESPANHA),
				"vencedor recebe +1 recompensa da nação da embarcação derrotada");
		assertEquals(0, partida.tabuleiro().recompensa(J2, Nacao.ESPANHA));
		assertFalse(partida.preparacao().cartasGloria(J2).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_39)), "confirmar consome a carta");
		assertTrue(partida.preparacao().cartasGloriaNoDescarte() > descarteAntes);
		String detalheEsperado = "Vítima de influência: J1 recebeu +1 nível de recompensa da nação ESPANHA "
				+ "por navio naval NPC (nível 2)";
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())
						&& detalheEsperado.equals(evento.detalhePublico())),
				"evento público deve registrar a atribuição");
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "RECOMPENSA".equals(evento.acao())
						&& evento.detalhePublico().contains("GLORIA_VITIMA_DE_INFLUENCIA")),
				"trilha deve registrar o motivo próprio da carta");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J2.equals(mensagem.destinatarioId())
						&& detalheEsperado.equals(mensagem.texto())),
				"mensagem privada deve registrar a resolução ao dono da carta");
		assertTrue(partida.visaoPrivadaPara(J2).paraJson().toString().contains(detalheEsperado),
				"projeção privada deve registrar a resolução");
		assertEquals(partida.visaoPublicaPara(J1).paraJson().get("eventos"),
				partida.visaoPublicaPara(J2).paraJson().get("eventos"),
				"eventos públicos devem ser iguais entre jogadores");
	}

	@Test
	void recusarMantemCartaERecompensaInalterada() {
		Partida partida = partidaComCartaNoDono("M-VITIMA-RECUSA", J2);

		derrotarNpcNaval(partida, npcNaval("NPC-NAV", Nacao.FRANCA, "Z01"));
		resolver(partida, EfeitoRecompensaVitoriaGloria.OPCAO_NAO_USAR);

		assertNull(partida.decisaoPendente());
		assertEquals(1, partida.tabuleiro().recompensa(J1, Nacao.FRANCA));
		assertTrue(partida.preparacao().cartasGloria(J2).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_39)), "recusar mantém a carta");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J2.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Vítima de influência")
						&& mensagem.texto().contains("recusada")),
				"recusa deve ser registrada em mensagem privada");
		assertFalse(partida.eventos().stream()
				.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())));
	}

	@Test
	void donoComoVencedorNaoRecebeOfertaNemAlteracaoExtra() {
		Partida partida = partidaComCartaNoDono("M-VITIMA-DONO", J1);

		derrotarNpcNaval(partida, npcNaval("NPC-NAV", Nacao.HOLANDA, "Z01"));

		assertNull(partida.decisaoPendente(), "o dono da carta sendo o vencedor não dispara a oferta");
		assertEquals(1, partida.tabuleiro().recompensa(J1, Nacao.HOLANDA));
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_39)));
	}

	@Test
	void semCartaNoDonoNaoAbreJanela() {
		Partida partida = partidaOficial("M-VITIMA-SEM-CARTA");
		esvaziarBaralhoGloria(partida);

		derrotarNpcNaval(partida, npcNaval("NPC-NAV", Nacao.INGLATERRA, "Z01"));

		assertNull(partida.decisaoPendente());
		assertEquals(1, partida.tabuleiro().recompensa(J1, Nacao.INGLATERRA));
	}

	@Test
	void vitoriaSobreNpcPirataNaoDisparaGatilho() {
		Partida partida = partidaComCartaNoDono("M-VITIMA-PIRATA", J2);

		derrotarNpcNaval(partida, npcPirata("NPC-PIRATA", "Z01"));

		assertNull(partida.decisaoPendente());
		assertTrue(partida.preparacao().cartasGloria(J2).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_39)));
	}

	@Test
	void limiteDaTrilhaNaoDisparaOfertaQuandoJaEstaNoMaximo() {
		Partida partida = partidaComCartaNoDono("M-VITIMA-MAX", J2);
		partida.definirRecompensa(J1, Nacao.ESPANHA, Partida.LIMITE_RECOMPENSA_POR_NACAO);

		derrotarNpcNaval(partida, npcNaval("NPC-NAV", Nacao.ESPANHA, "Z01"));

		assertNull(partida.decisaoPendente(),
				"trilha já no máximo não deve oferecer consumo de carta sem efeito");
		assertEquals(Partida.LIMITE_RECOMPENSA_POR_NACAO, partida.tabuleiro().recompensa(J1, Nacao.ESPANHA));
		assertTrue(partida.preparacao().cartasGloria(J2).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_39)));
	}

	@Test
	void multiplosJogadoresSomenteVencedorDoGatilhoRecebe() {
		Partida partida = partidaOficial("M-VITIMA-MULTI", List.of(J1, J2, J3));
		esvaziarBaralhoGloria(partida);
		partida.preparacao().adicionarCartaGloria(J2, cartaOficial(CARTA_39));
		partida.registrarMovimento(J3, "Z02", "");
		partida.definirRecompensa(J3, Nacao.ESPANHA, 1);

		derrotarNpcNaval(partida, npcNaval("NPC-NAV", Nacao.ESPANHA, "Z01"));

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertEquals(J2, decisao.jogadorId());
		resolver(partida, EfeitoRecompensaVitoriaGloria.OPCAO_ATRIBUIR);

		assertEquals(2, partida.tabuleiro().recompensa(J1, Nacao.ESPANHA),
				"somente o vencedor do gatilho recebe a recompensa adicional");
		assertEquals(0, partida.tabuleiro().recompensa(J2, Nacao.ESPANHA),
				"o dono da carta não recebe recompensa");
		assertEquals(1, partida.tabuleiro().recompensa(J3, Nacao.ESPANHA),
				"outro jogador no mar não recebe recompensa");
	}

	@Test
	void ataqueMercanteConcluidoPorOutroJogadorAtribuiRecompensaDaNacaoDoMercador() {
		Partida partida = FixtureFase09.partida(dadoRastreioSucessoNavegacaoSemSucessos(),
				FixtureFase09.CargaTeste.simples(4), FixtureFase09.CargaTeste.simples(4),
				FixtureFase09.CargaTeste.simples(4));
		partida.preparacao().adicionarCartaGloria(J2, cartaOficial(CARTA_39));
		partida.preparacao().substituirNavio(J1, FixtureFase11.navio(4, 4, 3, 2, 4));
		partida.registrarMovimento(J1, "Z01", "");

		assertTrue(enviar(partida, J1, rastrear("MERCADOR-Z01")).aplicado());
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "ataque mercante bem-sucedido de outro jogador deve abrir a oferta");
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_VITIMA), decisao.id());
		assertEquals(J2, decisao.jogadorId());
		assertTrue(decisao.descricao().contains("ataque mercante"), decisao.descricao());
		Nacao nacaoMercador = nacaoComNivel(partida, J1, 1);
		assertNotNull(nacaoMercador, "ataque bem-sucedido gera a recompensa base da nação do mercador");
		assertTrue(decisao.descricao().contains(nacaoMercador.name()), decisao.descricao());
		assertTrue(decisao.descricao().contains("nível 1 → 2"), decisao.descricao());

		resolver(partida, EfeitoRecompensaVitoriaGloria.OPCAO_ATRIBUIR);

		assertNull(partida.decisaoPendente());
		assertEquals(2, partida.tabuleiro().recompensa(J1, nacaoMercador),
				"vencedor recebe +1 nível da nação do mercador");
		assertEquals(0, partida.tabuleiro().recompensa(J2, nacaoMercador));
		assertFalse(partida.preparacao().cartasGloria(J2).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_39)), "confirmar consome a carta");
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())
						&& evento.detalhePublico().contains("Vítima de influência")
						&& evento.detalhePublico().contains(nacaoMercador.name())
						&& evento.detalhePublico().contains("ataque mercante")),
				"evento público deve registrar nação e origem do gatilho");
	}

	@Test
	void ataqueMercanteComDonoComoVencedorNaoDispara() {
		Partida partida = FixtureFase09.partida(dadoRastreioSucessoNavegacaoSemSucessos(),
				FixtureFase09.CargaTeste.simples(4), FixtureFase09.CargaTeste.simples(4),
				FixtureFase09.CargaTeste.simples(4));
		partida.preparacao().adicionarCartaGloria(J1, cartaOficial(CARTA_39));
		partida.preparacao().substituirNavio(J1, FixtureFase11.navio(4, 4, 3, 2, 4));
		partida.registrarMovimento(J1, "Z01", "");

		assertTrue(enviar(partida, J1, rastrear("MERCADOR-Z01")).aplicado());
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);

		assertNull(partida.decisaoPendente(), "o dono vencedor do ataque não dispara a oferta");
		Nacao nacaoMercador = nacaoComNivel(partida, J1, 1);
		assertNotNull(nacaoMercador);
		assertEquals(1, partida.tabuleiro().recompensa(J1, nacaoMercador));
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_39)));
	}

	private static Nacao nacaoComNivel(Partida partida, String jogadorId, int nivel) {
		for (Nacao nacao : Nacao.values()) {
			if (nacao != Nacao.DESCONHECIDA
					&& partida.tabuleiro().recompensa(jogadorId, nacao) == nivel) {
				return nacao;
			}
		}
		return null;
	}

	private static void definirDanos(Partida partida, String jogador, LocalImpacto local, int pontos) {
		ObjetoJson atual = partida.estadoPrivado(jogador);
		ObjetoJson.Builder estado = ObjetoJson.builder();
		if (atual != null) {
			for (String chave : atual.keys()) {
				estado.put(chave, atual.get(chave));
			}
		}
		ObjetoJson danosAtuais = atual == null || atual.getObject("danos").isEmpty()
				? ObjetoJson.empty()
				: atual.getObject("danos").orElse(ObjetoJson.empty());
		ObjetoJson.Builder danos = ObjetoJson.builder();
		for (String chave : danosAtuais.keys()) {
			danos.put(chave, danosAtuais.get(chave));
		}
		danos.put(local.name().toLowerCase(java.util.Locale.ROOT),
				java.math.BigDecimal.valueOf(pontos));
		estado.put("danos", danos.build());
		partida.definirEstadoPrivado(jogador, estado.build());
	}

	@Test
	void vitoriaNavalSobreNpcNavalAfundadoDisparaOfertaEAtribui() {
		Partida partida = partidaComCartaNoDono("M-VITIMA-NAVAL", J2);
		Npc npc = npcNaval("NPC-NAV", Nacao.ESPANHA, "Z01");
		npc.aplicarDano(LocalImpacto.CASCO, 100);
		partida.inserirNpc(npc);

		partida.iniciarCombateNaval(J1, "NPC-NAV");

		assertFalse(partida.emCombate(), "combate encerrado com o navio naval NPC afundado");
		assertEquals(1, partida.tabuleiro().recompensa(J1, Nacao.ESPANHA));
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "vitória naval contra NPC deve oferecer Vítima de influência ao dono");
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_VITIMA), decisao.id());
		assertEquals(J2, decisao.jogadorId());

		resolver(partida, EfeitoRecompensaVitoriaGloria.OPCAO_ATRIBUIR);

		assertNull(partida.decisaoPendente());
		assertEquals(2, partida.tabuleiro().recompensa(J1, Nacao.ESPANHA));
		assertFalse(partida.preparacao().cartasGloria(J2).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_39)));
	}

	@Test
	void aposVitimaNaVitoriaNavalOfereceCartaPosBatalhaAdiadaDoVencedor() {
		Partida partida = partidaOficial("M-VITIMA-NAVAL-CADEIA");
		esvaziarBaralhoGloria(partida);
		partida.preparacao().adicionarCartaGloria(J2, cartaOficial(CARTA_39));
		partida.preparacao().adicionarCartaGloria(J1, cartaOficial("CARTA-GLORIA-46"));
		definirDanos(partida, J1, LocalImpacto.CASCO, 2);
		Npc npc = npcNaval("NPC-NAV", Nacao.FRANCA, "Z01");
		npc.aplicarDano(LocalImpacto.CASCO, 100);
		partida.inserirNpc(npc);

		partida.iniciarCombateNaval(J1, "NPC-NAV");

		Partida.DecisaoPendente vitima = partida.decisaoPendente();
		assertNotNull(vitima);
		assertTrue(vitima.id().startsWith(Partida.DECISAO_GLORIA_VITIMA), vitima.id());
		assertEquals(J2, vitima.jogadorId());
		resolver(partida, EfeitoRecompensaVitoriaGloria.OPCAO_ATRIBUIR);

		Partida.DecisaoPendente posBatalha = partida.decisaoPendente();
		assertNotNull(posBatalha, "após a Vítima de influência o vencedor ainda recebe sua oferta pós-batalha");
		assertTrue(posBatalha.id().startsWith(Partida.DECISAO_GLORIA_REPARO), posBatalha.id());
		assertEquals(J1, posBatalha.jogadorId());
		assertTrue(posBatalha.opcoes().contains("CASCO"), posBatalha.opcoes().toString());
		resolver(partida, Partida.OPCAO_NAO_USAR);

		assertNull(partida.decisaoPendente());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-46")), "recusa mantém a carta do vencedor");
		assertEquals(2, partida.dano(J1, LocalImpacto.CASCO));
	}
}
