package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoSubornoNpc;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class SubornoNoMarTest {

	private static final String J1 = "J1";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();
	private static final String CARTA_42 = "CARTA-GLORIA-42";
	private static final String NAO_USAR = Partida.OPCAO_NAO_USAR;
	private static final String INDISPONIVEL = CARTA_42 + "@INDISPONIVEL";

	private static Carta carta42() {
		return CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals(CARTA_42)).findFirst().orElseThrow();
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

	private static ObjetoJson rastrear(String alvo) {
		return ObjetoJson.builder().put("acao", Partida.ACAO_RASTREAR).put("alvo", alvo).build();
	}

	private static ObjetoJson mover(String zona, String porto) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("acao", Partida.ACAO_MOVER)
				.put("zona", zona);
		if (porto != null && !porto.isBlank()) {
			builder.put("porto", porto);
		}
		return builder.build();
	}

	private static Dado dadoSucesso() {
		return Dado.comSorteio(() -> FaceDado.SUCESSO_1);
	}

	private static Npc npcPirata(String id, String zona) {
		return new Npc(id, "Capitão Pirata", CategoriaNpc.PIRATA, Nacao.DESCONHECIDA, TipoNavio.ESCUNA,
				new Pericias(2, 2, 2, 0), zona, false);
	}

	private static Npc npcNaval(String id, Nacao nacao, String zona) {
		return new Npc(id, "Capitão Naval", CategoriaNpc.NAVAL, nacao, TipoNavio.FRAGATA,
				new Pericias(2, 2, 2, 0), zona, false);
	}

	private static Partida partidaNpcHostil() {
		Partida partida = FixtureFase10.partida(dadoSucesso(), FixtureFase10.EVENTO_NEUTRO);
		partida.rodada();
		partida.inserirNpc(npcPirata("NPC-PI", "Z01"));
		partida.preparacao().adicionarCartaGloria(J1, carta42());
		return partida;
	}

	private static int recompensaTotal(Partida partida, String jogador) {
		int total = 0;
		for (Nacao nacao : Nacao.values()) {
			if (nacao != Nacao.DESCONHECIDA) {
				total += partida.tabuleiro().recompensa(jogador, nacao);
			}
		}
		return total;
	}

	private static int gloriaPublica(Partida partida, String jogador) {
		return partida.visaoPublicaPara(jogador).paraJson().getObject("gloriaPublica")
				.map(objeto -> objeto.getNumber(jogador).orElseThrow().intValue()).orElse(-1);
	}

	@Test
	void capacidadesRegistradasParaSubornoContraNpc() {
		assertTrue(RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.SUBORNO_NO_MAR, EfeitoSubornoNpc.class).isPresent());
		assertNotNull(RegistroEfeitos.PADRAO.gloria().obter(EfeitoCarta.SUBORNO_NO_MAR));
		assertEquals(5, EfeitoSubornoNpc.CUSTO);
	}

	@Test
	void npcHostilEncontraComCartaEOuroOfereceDecisaoEPagarEvitaCombate() {
		Partida partida = partidaNpcHostil();
		int descarteAntes = partida.preparacao().cartasGloriaNoDescarte();
		int recompensaAntes = recompensaTotal(partida, J1);
		int gloriaAntes = gloriaPublica(partida, J1);

		Partida.ResultadoComando movimento = partida.aplicarComando(J1, 1, mover("Z01", ""));

		assertTrue(movimento.aplicado());
		assertTrue(movimento.resultado().getBoolean("movimentoInterrompido").orElse(false));
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "NPC hostil deve oferecer o suborno antes do combate");
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_SUBORNO), decisao.id());
		assertEquals(J1, decisao.jogadorId(), "o dono da carta que vai combater decide");
		assertEquals(List.of(NAO_USAR, CARTA_42), decisao.opcoes());
		assertTrue(decisao.descricao().contains("Suborno no mar"), decisao.descricao());
		assertTrue(decisao.descricao().contains("pagar 5 ouros"), decisao.descricao());
		assertTrue(decisao.descricao().contains("NPC hostil NPC-PI"), decisao.descricao());
		assertTrue(decisao.descricao().contains("recompensa"), decisao.descricao());
		assertTrue(decisao.descricao().contains("glória extra"), decisao.descricao());
		assertTrue(decisao.dadosSelecionaveis().isEmpty());
		assertFalse(partida.emCombate(), "o combate só inicia após a recusa");
		assertEquals(2, partida.acoesRestantes(), "ação de mover já gasta permanece gasta");
		assertEquals("Z01", partida.posicaoNavio(J1).zonaId());

		resolver(partida, CARTA_42);

		assertNull(partida.decisaoPendente());
		assertFalse(partida.emCombate(), "pagar evita a batalha contra o NPC");
		assertEquals(5, partida.ouro(J1), "suborno debita 5 ouros");
		assertFalse(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_42)), "usar consome a carta");
		assertEquals(descarteAntes + 1, partida.preparacao().cartasGloriaNoDescarte());
		assertEquals("Z01", partida.posicaoNavio(J1).zonaId(), "jogador permanece na zona");
		assertEquals("Z01", partida.npcPorId("NPC-PI").orElseThrow().zonaId(),
				"o NPC hostil permanece na zona");
		assertEquals(recompensaAntes, recompensaTotal(partida, J1),
				"a batalha evitada não gera recompensa");
		assertEquals(gloriaAntes, gloriaPublica(partida, J1),
				"a batalha evitada não gera glória extra");
		Partida.Evento evento = partida.eventos().stream()
				.filter(item -> Partida.ACAO_USAR_CARTA_GLORIA.equals(item.acao()))
				.findFirst().orElseThrow();
		assertTrue(evento.detalhePublico().contains("Suborno no mar"), evento.detalhePublico());
		assertTrue(evento.detalhePublico().contains("pagou 5 ouros"), evento.detalhePublico());
		assertTrue(evento.detalhePublico().contains("evitou a batalha"), evento.detalhePublico());
		assertTrue(evento.detalhePublico().contains("NPC hostil NPC-PI"), evento.detalhePublico());
		assertTrue(evento.detalhePublico().contains("permanece na zona"), evento.detalhePublico());
		assertTrue(evento.detalhePublico().contains("não há recompensa nem glória extra"),
				evento.detalhePublico());
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Suborno no mar")
						&& mensagem.texto().contains("pagou 5 ouros")),
				"mensagem privada registra o suborno");
		String privada = partida.visaoPrivadaPara(J1).paraJson().toString();
		assertTrue(privada.contains("resolucaoGloria"), "projeção privada expõe a resolução");
		assertTrue(privada.contains("Suborno no mar"), "projeção privada traz o detalhe");
		assertEquals(partida.visaoPublicaPara(J1).paraJson().get("eventos"),
				partida.visaoPublicaPara("J2").paraJson().get("eventos"),
				"eventos públicos devem ser iguais entre jogadores");
	}

	@Test
	void npcHostilEncontradoComRecusaIniciaCombateEMantemCarta() {
		Partida partida = partidaNpcHostil();

		partida.aplicarComando(J1, 1, mover("Z01", ""));
		assertNotNull(partida.decisaoPendente());
		assertTrue(partida.decisaoPendente().id().startsWith(Partida.DECISAO_GLORIA_SUBORNO));

		resolver(partida, NAO_USAR);

		assertTrue(partida.emCombate(), "recusar inicia o combate com o NPC");
		assertEquals("NPC-PI", partida.combateAtual().orElseThrow().oponenteDe(J1));
		assertEquals(10, partida.ouro(J1), "recusa não debita ouro");
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_42)), "recusar mantém a carta");
		assertFalse(partida.eventos().stream()
				.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())));
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Suborno no mar")
						&& mensagem.texto().contains("recusada")));
	}

	@Test
	void semCincoOurosMostraMotivoEMantemCartaSeguindoCombate() {
		Partida partida = partidaNpcHostil();
		partida.acessoEfeitos().definirOuro(J1, 4);

		partida.aplicarComando(J1, 1, mover("Z01", ""));

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "a oferta é exibida mesmo sem saldo");
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_SUBORNO), decisao.id());
		assertEquals(List.of(NAO_USAR, INDISPONIVEL), decisao.opcoes());
		assertTrue(decisao.opcoesIndisponiveis().containsKey(INDISPONIVEL));
		assertTrue(decisao.opcoesIndisponiveis().get(INDISPONIVEL).contains("5 ouros"),
				decisao.opcoesIndisponiveis().get(INDISPONIVEL));
		assertTrue(decisao.descricao().contains("Suborno no mar indisponível"), decisao.descricao());
		assertTrue(decisao.descricao().contains("exige 5 ouros"), decisao.descricao());

		resolver(partida, INDISPONIVEL);

		assertTrue(partida.emCombate(), "sem saldo o combate ocorre normalmente");
		assertEquals(4, partida.ouro(J1), "saldo insuficiente não é debitado");
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_42)), "carta permanece na mão");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("indisponível")
						&& mensagem.texto().contains("5 ouros")));
	}

	@Test
	void semCartaNaoAbreOfertaECombateOcorreNormalmente() {
		Partida partida = FixtureFase10.partida(dadoSucesso(), FixtureFase10.EVENTO_NEUTRO);
		partida.rodada();
		partida.inserirNpc(npcPirata("NPC-PI", "Z01"));

		partida.aplicarComando(J1, 1, mover("Z01", ""));

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "o combate abre a decisão de declaração");
		assertFalse(decisao.id().startsWith(Partida.DECISAO_GLORIA_SUBORNO),
				"sem a carta o suborno não é oferecido: " + decisao.id());
		assertTrue(partida.emCombate(), "sem a carta o combate ocorre normalmente");
		assertEquals("NPC-PI", partida.combateAtual().orElseThrow().oponenteDe(J1));
		assertEquals(10, partida.ouro(J1));
	}

	@Test
	void npcNavalHostilTambemDisparaOferta() {
		Partida partida = FixtureFase10.partida(dadoSucesso(), FixtureFase10.EVENTO_NEUTRO);
		partida.rodada();
		partida.inserirNpc(npcNaval("NPC-NAV", Nacao.FRANCA, "Z01"));
		partida.definirRecompensa(J1, Nacao.FRANCA, 1);
		partida.preparacao().adicionarCartaGloria(J1, carta42());

		partida.aplicarComando(J1, 1, mover("Z01", ""));

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "NPC naval hostil deve oferecer o suborno");
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_SUBORNO), decisao.id());
		assertTrue(decisao.descricao().contains("NPC hostil NPC-NAV"), decisao.descricao());

		resolver(partida, CARTA_42);

		assertFalse(partida.emCombate(), "pagar evita a batalha contra o NPC naval");
		assertEquals("Z01", partida.npcPorId("NPC-NAV").orElseThrow().zonaId());
		assertEquals(5, partida.ouro(J1));
	}

	@Test
	void inicioDeTurnoComNpcHostilTambemDisparaOferta() {
		Partida partida = FixtureFase10.partida(dadoSucesso(), FixtureFase10.EVENTO_NEUTRO);
		partida.rodada();
		partida.registrarMovimento(J1, "Z02", "");
		partida.inserirNpc(npcPirata("NPC-PI", "Z02"));
		partida.preparacao().adicionarCartaGloria(J1, carta42());

		partida.aplicarComando(J1, 1,
				ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build());
		partida.aplicarComando("J2", 1,
				ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build());

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "NPC hostil na mesma zona no início do turno oferece o suborno");
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_SUBORNO), decisao.id());
		assertEquals(J1, decisao.jogadorId());
		assertFalse(partida.emCombate(), "o combate só inicia após a recusa");

		resolver(partida, CARTA_42);

		assertFalse(partida.emCombate());
		assertEquals(5, partida.ouro(J1));
		assertEquals("Z02", partida.npcPorId("NPC-PI").orElseThrow().zonaId());
	}

	@Test
	void rastreioDeNpcComCartaOfereceSubornoEPagarEvitaCombate() {
		Partida partida = FixtureFase09.partida(dadoSucesso());
		partida.registrarMovimento(J1, "Z01", "");
		partida.inserirNpc(npcPirata("NPC-PI", "Z01"));
		partida.preparacao().adicionarCartaGloria(J1, carta42());

		Partida.ResultadoComando rastreio = enviar(partida, J1, rastrear("NPC-PI"));

		assertTrue(rastreio.aplicado());
		assertTrue(rastreio.resultado().getBoolean("escolhaPendente").orElse(false));
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "rastrear NPC deve oferecer o suborno antes do combate");
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_SUBORNO), decisao.id());
		assertEquals(J1, decisao.jogadorId());
		assertEquals(List.of(NAO_USAR, CARTA_42), decisao.opcoes());
		assertFalse(partida.emCombate(), "o combate só inicia após a recusa");
		assertEquals(2, partida.acoesRestantes(), "ação de Rastrear já gasta permanece gasta");

		resolver(partida, CARTA_42);

		assertNull(partida.decisaoPendente());
		assertFalse(partida.emCombate(), "pagar evita a batalha contra o NPC");
		assertEquals(5, partida.ouro(J1));
		assertFalse(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_42)), "carta consumida");
		assertEquals("Z01", partida.npcPorId("NPC-PI").orElseThrow().zonaId());
		assertEquals("Z01", partida.posicaoNavio(J1).zonaId());
	}

	@Test
	void rastreioDeNpcComRecusaIniciaCombateEMantemCarta() {
		Partida partida = FixtureFase09.partida(dadoSucesso());
		partida.registrarMovimento(J1, "Z01", "");
		partida.inserirNpc(npcPirata("NPC-PI", "Z01"));
		partida.preparacao().adicionarCartaGloria(J1, carta42());
		enviar(partida, J1, rastrear("NPC-PI"));
		assertNotNull(partida.decisaoPendente());

		resolver(partida, NAO_USAR);

		assertTrue(partida.emCombate(), "recusar inicia o combate com o NPC");
		assertEquals("NPC-PI", partida.combateAtual().orElseThrow().oponenteDe(J1));
		assertEquals(10, partida.ouro(J1));
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_42)), "carta mantida");
	}

	@Test
	void ataqueMercanteNaoDisparaOfertaDeSuborno() {
		Partida partida = FixtureFase09.partida(dadoSucesso());
		partida.preparacao().adicionarCartaGloria(J1, carta42());
		partida.registrarMovimento(J1, "Z01", "");

		enviar(partida, J1, rastrear("MERCADOR-Z01"));

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertFalse(decisao.id().startsWith(Partida.DECISAO_GLORIA_SUBORNO),
				"ataque mercante não é NPC: " + decisao.id());
		if (decisao.id().startsWith("MERCANTE_NACIONALIDADE_")) {
			resolver(partida, decisao.opcoes().get(0));
			decisao = partida.decisaoPendente();
		}
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith("MERCANTE_ATAQUE_"), decisao.id());
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);
		Partida.DecisaoPendente aposAtaque = partida.decisaoPendente();
		if (aposAtaque != null) {
			assertFalse(aposAtaque.id().startsWith(Partida.DECISAO_GLORIA_SUBORNO),
					"ataque mercante não dispara a oferta: " + aposAtaque.id());
		}
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_42)), "carta permanece na mão");
	}

	@Test
	void usoDiretoDaCartaForaDaJanelaERejeitadoComMotivo() {
		Partida partida = FixtureFase09.partida(dadoSucesso());
		partida.preparacao().adicionarCartaGloria(J1, carta42());

		RegraJogoException erro = assertThrows(RegraJogoException.class, () -> enviar(partida, J1,
				ObjetoJson.builder().put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
						.put("carta", CARTA_42).build()));

		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(erro.getMessage().contains("Suborno no mar"), erro.getMessage());
		assertTrue(erro.getMessage().contains("antes do combate"), erro.getMessage());
		assertEquals(10, partida.ouro(J1), "uso direto rejeitado não gasta ouro");
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_42)), "carta permanece na mão");
	}
}
