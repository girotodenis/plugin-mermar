package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoEvitarEncontroNpc;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.efeito.contexto.ContextoEfeitoPartida;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.EleFoiPorAli;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class EleFoiPorAliTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();
	private static final String CARTA_52 = "CARTA-GLORIA-52";
	private static final String NAO_USAR = Partida.OPCAO_NAO_USAR;
	private static final String EVITAR = CARTA_52 + "@EVITAR";
	private static final String MOVER_Z02 = CARTA_52 + "@MOVER@Z02";
	private static final String MOVER_Z04 = CARTA_52 + "@MOVER@Z04";

	private static Carta carta52() {
		return CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals(CARTA_52)).findFirst().orElseThrow();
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

	private static Npc npcNaval(String id, String zona) {
		return new Npc(id, "Capitão Naval", CategoriaNpc.NAVAL, Nacao.ESPANHA, TipoNavio.FRAGATA,
				new Pericias(2, 2, 2, 0), zona, false);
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

	private static String zonaPublicaDoNpc(Partida partida, String jogador, String npcId) {
		for (ValorJson valor : partida.visaoPublicaPara(jogador).paraJson().getArray("npcs")
				.orElseThrow().values()) {
			if (valor instanceof ObjetoJson objeto && npcId.equals(objeto.getString("id").orElse(""))) {
				return objeto.getString("zona").orElse("");
			}
		}
		return "";
	}

	private static Partida partidaComNpcAlvo(String idNpc, String zona, Npc... outros) {
		Partida partida = FixtureFase10.partida(dadoSucesso(), FixtureFase10.EVENTO_NEUTRO);
		partida.rodada();
		for (Npc outro : outros) {
			partida.inserirNpc(outro);
		}
		partida.inserirNpc(npcPirata(idNpc, zona));
		partida.preparacao().adicionarCartaGloria(J1, carta52());
		return partida;
	}

	@Test
	void capacidadeRegistradaParaEvitarEncontroNpc() {
		assertTrue(RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.ELE_FOI_POR_ALI, EfeitoEvitarEncontroNpc.class).isPresent());
		assertNotNull(RegistroEfeitos.PADRAO.gloria().obter(EfeitoCarta.ELE_FOI_POR_ALI));
	}

	@Test
	void usoDiretoForaDaJanelaRejeitaSemAlterarEstado() {
		Partida partida = FixtureFase10.partida(dadoSucesso(), FixtureFase10.EVENTO_NEUTRO);
		partida.rodada();
		partida.inserirNpc(npcPirata("NPC-PI", "Z01"));
		partida.preparacao().adicionarCartaGloria(J1, carta52());

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, ObjetoJson.builder()
						.put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
						.put("carta", CARTA_52)
						.build()));

		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(erro.getMessage().contains("Ele foi por ali"), erro.getMessage());
		assertTrue(erro.getMessage().contains("encontrar um NPC"), erro.getMessage());
		assertEquals("Z01", partida.npcPorId("NPC-PI").orElseThrow().zonaId());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_52)), "carta permanece na mão");
		assertNull(partida.decisaoPendente());
	}

	@Test
	void encontroComNpcOfereceDecisaoEConfirmarComDestinoEvitaCombateEMoveSomenteOAlvo() {
		Partida partida = partidaComNpcAlvo("NPC-PI", "Z01", npcNaval("NPC-OUTRO", "Z04"));
		int descarteAntes = partida.preparacao().cartasGloriaNoDescarte();
		int recompensaAntes = recompensaTotal(partida, J1);

		Partida.ResultadoComando movimento = partida.aplicarComando(J1, 1, mover("Z01", ""));

		assertTrue(movimento.aplicado());
		assertTrue(movimento.resultado().getBoolean("movimentoInterrompido").orElse(false));
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "NPC encontrado deve oferecer Ele foi por ali antes do combate");
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_ELE_FOI_POR_ALI), decisao.id());
		assertEquals(J1, decisao.jogadorId());
		assertEquals(NAO_USAR, decisao.opcoes().get(0));
		assertTrue(decisao.opcoes().containsAll(List.of(EVITAR, MOVER_Z02, MOVER_Z04)),
				decisao.opcoes().toString());
		assertTrue(decisao.descricao().contains("Ele foi por ali"), decisao.descricao());
		assertTrue(decisao.descricao().contains("Capitão Pirata"), decisao.descricao());
		assertTrue(decisao.descricao().contains("NPC-PI"), decisao.descricao());
		assertTrue(decisao.descricao().contains("Nassau"), decisao.descricao());
		assertTrue(decisao.descricao().contains("Havana"), decisao.descricao());
		assertTrue(decisao.descricao().contains("Tortuga"), decisao.descricao());
		assertTrue(decisao.dadosSelecionaveis().isEmpty());
		assertFalse(partida.emCombate(), "o combate só inicia após a recusa");
		assertEquals(2, partida.acoesRestantes(), "ação de mover já gasta permanece gasta");
		assertEquals("Z01", partida.posicaoNavio(J1).zonaId());

		resolver(partida, MOVER_Z02);

		assertNull(partida.decisaoPendente());
		assertFalse(partida.emCombate(), "confirmar evita a batalha contra o NPC");
		assertEquals("Z02", partida.npcPorId("NPC-PI").orElseThrow().zonaId(),
				"o NPC alvo deve ser movido para a zona escolhida");
		assertEquals("Z04", partida.npcPorId("NPC-OUTRO").orElseThrow().zonaId(),
				"nenhum outro NPC pode ser movido");
		assertEquals("Z01", partida.posicaoNavio(J1).zonaId(), "o jogador permanece na zona");
		assertFalse(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_52)), "carta consumida");
		assertEquals(descarteAntes + 1, partida.preparacao().cartasGloriaNoDescarte());
		assertEquals(recompensaAntes, recompensaTotal(partida, J1),
				"a batalha evitada não gera recompensa");
		Partida.Evento evento = partida.eventos().stream()
				.filter(item -> Partida.ACAO_USAR_CARTA_GLORIA.equals(item.acao()))
				.findFirst().orElseThrow();
		assertTrue(evento.detalhePublico().contains("Ele foi por ali"), evento.detalhePublico());
		assertTrue(evento.detalhePublico().contains("evitada"), evento.detalhePublico());
		assertTrue(evento.detalhePublico().contains("NPC-PI"), evento.detalhePublico());
		assertTrue(evento.detalhePublico().contains("Nassau"), evento.detalhePublico());
		assertTrue(evento.detalhePublico().contains("Havana"), evento.detalhePublico());
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Ele foi por ali")
						&& mensagem.texto().contains("Havana")),
				"mensagem privada registra o movimento");
		String privada = partida.visaoPrivadaPara(J1).paraJson().toString();
		assertTrue(privada.contains("resolucaoGloria"), "projeção privada expõe a resolução");
		assertTrue(privada.contains("Ele foi por ali"), "projeção privada traz o detalhe");
		assertEquals("Z02", zonaPublicaDoNpc(partida, J1, "NPC-PI"),
				"projeção pública deve refletir a nova posição do NPC");
		assertEquals("Z04", zonaPublicaDoNpc(partida, J2, "NPC-OUTRO"));
		assertEquals(partida.visaoPublicaPara(J1).paraJson().get("eventos"),
				partida.visaoPublicaPara(J2).paraJson().get("eventos"),
				"eventos públicos devem ser iguais entre jogadores");
	}

	@Test
	void confirmarSemMoverEvitaCombateEMantemNpcNaZona() {
		Partida partida = partidaComNpcAlvo("NPC-PI", "Z01");

		partida.aplicarComando(J1, 1, mover("Z01", ""));
		assertTrue(partida.decisaoPendente().id().startsWith(Partida.DECISAO_GLORIA_ELE_FOI_POR_ALI));

		resolver(partida, EVITAR);

		assertNull(partida.decisaoPendente());
		assertFalse(partida.emCombate(), "confirmar evita a batalha sem mover o NPC");
		assertEquals("Z01", partida.npcPorId("NPC-PI").orElseThrow().zonaId());
		assertFalse(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_52)));
		Partida.Evento evento = partida.eventos().stream()
				.filter(item -> Partida.ACAO_USAR_CARTA_GLORIA.equals(item.acao()))
				.findFirst().orElseThrow();
		assertTrue(evento.detalhePublico().contains("permaneceu na zona"), evento.detalhePublico());
	}

	@Test
	void recusaMantemCartaEIniciaCombateNormal() {
		Partida partida = partidaComNpcAlvo("NPC-PI", "Z01");

		partida.aplicarComando(J1, 1, mover("Z01", ""));
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_ELE_FOI_POR_ALI));

		resolver(partida, NAO_USAR);

		assertTrue(partida.emCombate(), "recusar inicia o combate com o NPC");
		assertEquals("NPC-PI", partida.combateAtual().orElseThrow().oponenteDe(J1));
		assertEquals("Z01", partida.npcPorId("NPC-PI").orElseThrow().zonaId());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_52)), "recusar mantém a carta");
		assertFalse(partida.eventos().stream()
				.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())));
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Ele foi por ali")
						&& mensagem.texto().contains("recusada")));
	}

	@Test
	void semCartaNaoAbreOfertaECombateOcorreNormalmente() {
		Partida partida = FixtureFase10.partida(dadoSucesso(), FixtureFase10.EVENTO_NEUTRO);
		partida.rodada();
		partida.inserirNpc(npcPirata("NPC-PI", "Z01"));

		partida.aplicarComando(J1, 1, mover("Z01", ""));

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertFalse(decisao.id().startsWith(Partida.DECISAO_GLORIA_ELE_FOI_POR_ALI),
				"sem a carta a oferta não é aberta: " + decisao.id());
		assertTrue(partida.emCombate());
		assertEquals("NPC-PI", partida.combateAtual().orElseThrow().oponenteDe(J1));
	}

	@Test
	void semZonaAdjacenteConfirmarApenasEvitaBatalhaSemMover() {
		Npc isolado = npcPirata("NPC-ISOLADO", "Z99");
		ZonaMaritima zonaIsolada = new ZonaMaritima("Z99", "Zona Isolada", List.of(), false, false);
		List<String> movimentos = new ArrayList<>();
		ContextoEfeitoGloria contexto = (ContextoEfeitoGloria) Proxy.newProxyInstance(
				ContextoEfeitoGloria.class.getClassLoader(), new Class<?>[] { ContextoEfeitoGloria.class },
				(proxy, method, args) -> switch (method.getName()) {
					case "possuiTabuleiro" -> true;
					case "npcs" -> List.of(isolado);
					case "zona" -> "Z99".equals(args[0]) ? Optional.of(zonaIsolada) : Optional.empty();
					case "moverNpc" -> {
						movimentos.add(String.valueOf(args[1]));
						yield null;
					}
					default -> throw new UnsupportedOperationException(method.getName());
				});
		Gloria gloria = new Gloria(carta52());
		EleFoiPorAli estrategia = EleFoiPorAli.INSTANCIA;

		EfeitoEvitarEncontroNpc.Alvo alvo = estrategia.alvo(contexto, J1, gloria, "NPC-ISOLADO").orElseThrow();
		assertTrue(alvo.destinos().isEmpty(), "zona sem vizinhas não oferece destinos");
		String descricao = estrategia.descricaoOferta(gloria, alvo);
		assertTrue(descricao.contains("Não há zona marítima adjacente válida"), descricao);

		EfeitoEvitarEncontroNpc.Evitacao evitacao = estrategia.evitar(contexto, J1, gloria, "NPC-ISOLADO", "");

		assertFalse(evitacao.movido());
		assertTrue(evitacao.detalhe().contains("permaneceu na zona Zona Isolada"), evitacao.detalhe());
		assertTrue(movimentos.isEmpty(), "sem destino o NPC não deve ser movido");
		assertEquals("Z99", isolado.zonaId());
	}

	@Test
	void destinoNaoAdjacenteERejeitadoSemMoverNpc() {
		Partida partida = partidaComNpcAlvo("NPC-PI", "Z01");
		Gloria gloria = new Gloria(carta52());

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> EleFoiPorAli.INSTANCIA.evitar(new ContextoEfeitoPartida(partida), J1, gloria, "NPC-PI",
						"Z03"));

		assertEquals(RegraJogoException.MOVIMENTO_INVALIDO, erro.codigo());
		assertEquals("Z01", partida.npcPorId("NPC-PI").orElseThrow().zonaId());
	}

	@Test
	void rastreioDeNpcComCartaOfereceDecisaoEMoverAlvoEvitaCombate() {
		Partida partida = FixtureFase09.partida(dadoSucesso());
		partida.registrarMovimento(J1, "Z01", "");
		partida.inserirNpc(npcNaval("NPC-OUTRO", "Z04"));
		partida.inserirNpc(npcPirata("NPC-PI", "Z01"));
		partida.preparacao().adicionarCartaGloria(J1, carta52());

		Partida.ResultadoComando rastreio = enviar(partida, J1, rastrear("NPC-PI"));

		assertTrue(rastreio.aplicado());
		assertTrue(rastreio.resultado().getBoolean("escolhaPendente").orElse(false));
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "rastrear NPC deve oferecer Ele foi por ali antes do combate");
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_ELE_FOI_POR_ALI), decisao.id());
		assertEquals(J1, decisao.jogadorId());
		assertTrue(decisao.opcoes().containsAll(List.of(NAO_USAR, EVITAR, MOVER_Z02, MOVER_Z04)),
				decisao.opcoes().toString());
		assertFalse(partida.emCombate(), "o combate só inicia após a recusa");
		assertEquals(2, partida.acoesRestantes(), "ação de Rastrear já gasta permanece gasta");

		resolver(partida, MOVER_Z04);

		assertNull(partida.decisaoPendente());
		assertFalse(partida.emCombate(), "confirmar evita a batalha contra o NPC");
		assertEquals("Z04", partida.npcPorId("NPC-PI").orElseThrow().zonaId());
		assertEquals("Z04", partida.npcPorId("NPC-OUTRO").orElseThrow().zonaId(),
				"o outro NPC não é alvo e não se move");
		assertEquals("Z01", partida.posicaoNavio(J1).zonaId());
		assertFalse(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_52)));
	}

	@Test
	void rastreioDeNpcComRecusaIniciaCombateEMantemCarta() {
		Partida partida = FixtureFase09.partida(dadoSucesso());
		partida.registrarMovimento(J1, "Z01", "");
		partida.inserirNpc(npcPirata("NPC-PI", "Z01"));
		partida.preparacao().adicionarCartaGloria(J1, carta52());
		enviar(partida, J1, rastrear("NPC-PI"));
		assertNotNull(partida.decisaoPendente());

		resolver(partida, NAO_USAR);

		assertTrue(partida.emCombate(), "recusar inicia o combate com o NPC");
		assertEquals("NPC-PI", partida.combateAtual().orElseThrow().oponenteDe(J1));
		assertEquals("Z01", partida.npcPorId("NPC-PI").orElseThrow().zonaId());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_52)), "carta mantida");
	}

	@Test
	void inicioDeTurnoComNpcHostilTambemDisparaOfertaEMoveNpc() {
		Partida partida = FixtureFase10.partida(dadoSucesso(), FixtureFase10.EVENTO_NEUTRO);
		partida.rodada();
		partida.registrarMovimento(J1, "Z02", "");
		partida.inserirNpc(npcPirata("NPC-PI", "Z02"));
		partida.preparacao().adicionarCartaGloria(J1, carta52());

		partida.aplicarComando(J1, 1, ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build());
		partida.aplicarComando(J2, 1, ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build());

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "NPC hostil na mesma zona no início do turno oferece a carta");
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_ELE_FOI_POR_ALI), decisao.id());
		assertEquals(J1, decisao.jogadorId());
		assertFalse(partida.emCombate());

		resolver(partida, CARTA_52 + "@MOVER@Z01");

		assertNull(partida.decisaoPendente());
		assertFalse(partida.emCombate());
		assertEquals("Z01", partida.npcPorId("NPC-PI").orElseThrow().zonaId());
		assertFalse(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_52)));
	}
}
