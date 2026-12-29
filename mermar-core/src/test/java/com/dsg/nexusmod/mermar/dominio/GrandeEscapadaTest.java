package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoFugaAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoFugaEncontro;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class GrandeEscapadaTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();
	private static final String CARTA_43 = "CARTA-GLORIA-43";
	private static final String NAO_USAR = Partida.OPCAO_NAO_USAR;

	private static Carta carta43() {
		return CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals(CARTA_43)).findFirst().orElseThrow();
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

	private static Partida partidaRastreioJogador() {
		Partida partida = FixtureFase09.partida(dadoSucesso());
		partida.registrarMovimento(J1, "Z01", "");
		partida.registrarMovimento(J2, "Z01", "");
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

	private static Npc npcPirataRastreavel(String id, String zona) {
		return new Npc(id, "Capitão Pirata", CategoriaNpc.PIRATA, Nacao.DESCONHECIDA, TipoNavio.ESCUNA,
				new Pericias(2, 2, 2, 0), zona, false);
	}

	private static void iniciarAtaqueAteDecisaoDeCarga(Partida partida) {
		partida.registrarMovimento(J1, "Z01", "");
		assertTrue(enviar(partida, J1, rastrear("MERCADOR-Z01")).aplicado());
		Partida.DecisaoPendente nacionalidade = partida.decisaoPendente();
		assertNotNull(nacionalidade);
		if (nacionalidade.id().startsWith("MERCANTE_NACIONALIDADE_")) {
			resolver(partida, nacionalidade.opcoes().get(0));
		}
		Partida.DecisaoPendente ataque = partida.decisaoPendente();
		assertNotNull(ataque);
		assertTrue(ataque.id().startsWith("MERCANTE_ATAQUE_"), ataque.id());
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);
	}

	@Test
	void capacidadesRegistradasParaRastreioEAtaqueMercante() {
		assertTrue(RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.GRANDE_ESCAPADA, EfeitoFugaEncontro.class).isPresent());
		assertTrue(RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.GRANDE_ESCAPADA, EfeitoFugaAtaqueMercante.class).isPresent());
		assertNotNull(RegistroEfeitos.PADRAO.gloria().obter(EfeitoCarta.GRANDE_ESCAPADA));
	}

	@Test
	void rastreioContraJogadorComCartaOfereceFugaEFugirEvitaCombate() {
		Partida partida = partidaRastreioJogador();
		partida.preparacao().adicionarCartaGloria(J2, carta43());
		int descarteAntes = partida.preparacao().cartasGloriaNoDescarte();
		int recompensaJ2Antes = recompensaTotal(partida, J2);

		Partida.ResultadoComando rastreio = enviar(partida, J1, rastrear(J2));

		assertTrue(rastreio.aplicado());
		assertTrue(rastreio.resultado().getBoolean("escolhaPendente").orElse(false));
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "encontro deve oferecer a fuga");
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_FUGA_ENCONTRO), decisao.id());
		assertEquals(J2, decisao.jogadorId(), "decisão pertence ao jogador encontrado");
		assertEquals(List.of(NAO_USAR, CARTA_43), decisao.opcoes());
		assertTrue(decisao.descricao().contains("Grande escapada"), decisao.descricao());
		assertTrue(decisao.descricao().contains("Fugir antes do combate"), decisao.descricao());
		assertTrue(decisao.descricao().contains(J1), decisao.descricao());
		assertTrue(decisao.dadosSelecionaveis().isEmpty());
		assertTrue(partida.combateAtual().isEmpty(), "combate só inicia após a recusa");
		assertEquals(2, partida.acoesRestantes(), "ação de Rastrear já gasta permanece gasta");
		assertEquals("Z01", partida.posicaoNavio(J2).zonaId());

		resolver(partida, CARTA_43);

		assertNull(partida.decisaoPendente());
		assertTrue(partida.combateAtual().isEmpty(), "fugir evita o combate");
		assertFalse(partida.preparacao().cartasGloria(J2).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_43)), "usar consome a carta");
		assertEquals(descarteAntes + 1, partida.preparacao().cartasGloriaNoDescarte());
		assertEquals("Z01", partida.posicaoNavio(J2).zonaId(), "jogador permanece na zona");
		assertEquals(recompensaJ2Antes, recompensaTotal(partida, J2), "a fuga não gera recompensa");
		Partida.Evento eventoUso = partida.eventos().stream()
				.filter(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao()))
				.findFirst().orElseThrow();
		assertTrue(eventoUso.detalhePublico().contains("Grande escapada"), eventoUso.detalhePublico());
		assertTrue(eventoUso.detalhePublico().contains("fugiu antes do combate"),
				eventoUso.detalhePublico());
		assertTrue(eventoUso.detalhePublico().contains("perdeu o encontro"), eventoUso.detalhePublico());
		assertTrue(eventoUso.detalhePublico().contains("permanece na zona"), eventoUso.detalhePublico());
		assertTrue(eventoUso.detalhePublico().contains("não gera recompensa"),
				eventoUso.detalhePublico());
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J2.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Grande escapada")
						&& mensagem.texto().contains("fugiu antes do combate")),
				"mensagem privada registra a fuga");
		String privada = partida.visaoPrivadaPara(J2).paraJson().toString();
		assertTrue(privada.contains("resolucaoGloria"), "projeção privada expõe a resolução");
		assertTrue(privada.contains("Grande escapada"), "projeção privada traz o detalhe");
		assertEquals(partida.visaoPublicaPara(J1).paraJson().get("eventos"),
				partida.visaoPublicaPara(J2).paraJson().get("eventos"),
				"eventos públicos devem ser iguais entre jogadores");
	}

	@Test
	void rastreioContraJogadorComRecusaIniciaCombateEMantemCarta() {
		Partida partida = partidaRastreioJogador();
		partida.preparacao().adicionarCartaGloria(J2, carta43());

		enviar(partida, J1, rastrear(J2));
		assertNotNull(partida.decisaoPendente());

		resolver(partida, NAO_USAR);

		Combate combate = partida.combateAtual().orElseThrow();
		assertEquals(J2, combate.oponenteDe(J1));
		assertTrue(partida.preparacao().cartasGloria(J2).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_43)), "recusar mantém a carta");
		assertFalse(partida.eventos().stream()
				.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())));
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J2.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Grande escapada")
						&& mensagem.texto().contains("recusada")));
	}

	@Test
	void rastreioContraJogadorSemCartaIniciaCombateNormal() {
		Partida partida = partidaRastreioJogador();

		enviar(partida, J1, rastrear(J2));

		assertTrue(partida.combateAtual().isPresent(), "sem a carta o combate ocorre normalmente");
		assertEquals(J2, partida.combateAtual().orElseThrow().oponenteDe(J1));
		assertFalse(partida.eventos().stream()
				.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())));
	}

	@Test
	void npcHostilEncontraJogadorComCartaOfereceFugaEFugirEvitaCombate() {
		Partida partida = FixtureFase10.partida(dadoSucesso(), FixtureFase10.EVENTO_NEUTRO);
		partida.rodada();
		partida.inserirNpc(npcPirataRastreavel("NPC-PI", "Z01"));
		partida.preparacao().adicionarCartaGloria(J1, carta43());
		int recompensaAntes = recompensaTotal(partida, J1);

		Partida.ResultadoComando movimento = partida.aplicarComando(J1, 1, mover("Z01", ""));

		assertTrue(movimento.aplicado());
		assertTrue(movimento.resultado().getBoolean("movimentoInterrompido").orElse(false));
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "NPC hostil deve oferecer a fuga antes do combate");
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_FUGA_ENCONTRO), decisao.id());
		assertEquals(J1, decisao.jogadorId());
		assertEquals(List.of(NAO_USAR, CARTA_43), decisao.opcoes());
		assertTrue(decisao.descricao().contains("NPC hostil NPC-PI"), decisao.descricao());
		assertFalse(partida.emCombate());
		assertEquals(2, partida.acoesRestantes(), "ação de mover já gasta permanece gasta");
		assertEquals("Z01", partida.posicaoNavio(J1).zonaId());

		resolver(partida, CARTA_43);

		assertNull(partida.decisaoPendente());
		assertFalse(partida.emCombate(), "fugir evita o combate com o NPC");
		assertFalse(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_43)), "usar consome a carta");
		assertEquals("Z01", partida.posicaoNavio(J1).zonaId(), "jogador permanece na zona");
		assertEquals(recompensaAntes, recompensaTotal(partida, J1), "a fuga não gera recompensa");
		Partida.Evento evento = partida.eventos().stream()
				.filter(item -> Partida.ACAO_USAR_CARTA_GLORIA.equals(item.acao()))
				.findFirst().orElseThrow();
		assertTrue(evento.detalhePublico().contains("NPC hostil NPC-PI"), evento.detalhePublico());
		assertTrue(evento.detalhePublico().contains("perdeu o encontro"), evento.detalhePublico());
	}

	@Test
	void npcHostilEncontraJogadorComRecusaIniciaCombateEMantemCarta() {
		Partida partida = FixtureFase10.partida(dadoSucesso(), FixtureFase10.EVENTO_NEUTRO);
		partida.rodada();
		partida.inserirNpc(npcPirataRastreavel("NPC-PI", "Z01"));
		partida.preparacao().adicionarCartaGloria(J1, carta43());

		partida.aplicarComando(J1, 1, mover("Z01", ""));
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_FUGA_ENCONTRO), decisao.id());

		resolver(partida, NAO_USAR);

		assertTrue(partida.emCombate(), "recusar inicia o combate com o NPC");
		assertEquals("NPC-PI", partida.combateAtual().orElseThrow().oponenteDe(J1));
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_43)), "recusar mantém a carta");
	}

	@Test
	void ataqueMercanteComCartasCompradasDescartaTudoEEncerraAtaque() {
		Partida partida = FixtureFase09.partida(dadoSucesso());
		partida.preparacao().adicionarCartaGloria(J1, carta43());
		int descarteGloriaAntes = partida.preparacao().cartasGloriaNoDescarte();
		int descarteCargaAntes = partida.preparacao().cargaNoDescarte();
		iniciarAtaqueAteDecisaoDeCarga(partida);

		Partida.DecisaoPendente carga = partida.decisaoPendente();
		assertNotNull(carga);
		assertTrue(carga.id().startsWith("MERCANTE_CARGA_"), carga.id());
		String nacionalidade = partida.visaoPublicaPara(J1).paraJson().getObject("ataqueMercante")
				.orElseThrow().getString("nacionalidade").orElseThrow();
		int recompensaAntes = partida.tabuleiro().recompensa(J1, Nacao.valueOf(nacionalidade));
		assertEquals(1, recompensaAntes, "recompensa do ataque já disparada deve permanecer");
		resolver(partida, Partida.OPCAO_PARAR);

		Partida.DecisaoPendente fuga = partida.decisaoPendente();
		assertNotNull(fuga, "ataque mercante deve oferecer a Grande escapada");
		assertTrue(fuga.id().startsWith(Partida.DECISAO_MERCANTE_FUGA_GLORIA), fuga.id());
		assertEquals(J1, fuga.jogadorId());
		assertEquals(List.of(NAO_USAR, CARTA_43), fuga.opcoes());
		assertTrue(fuga.descricao().contains("Grande escapada"), fuga.descricao());
		assertTrue(fuga.descricao().contains("3 carta(s) comprada(s)"), fuga.descricao());
		assertTrue(fuga.descricao().contains("encerrar o ataque"), fuga.descricao());
		assertTrue(fuga.descricao().contains("efeitos já disparados"), fuga.descricao());

		resolver(partida, CARTA_43);

		assertNull(partida.decisaoPendente());
		assertTrue(partida.visaoPublicaPara(J1).paraJson().getObject("ataqueMercante").isEmpty(),
				"ataque mercante deve ser encerrado");
		assertFalse(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_43)), "usar consome a carta");
		assertEquals(descarteGloriaAntes + 1, partida.preparacao().cartasGloriaNoDescarte());
		assertEquals(descarteCargaAntes + 3, partida.preparacao().cargaNoDescarte(),
				"todas as cartas compradas vão para o descarte");
		assertEquals(10, partida.ouro(J1), "a fuga não gera saque");
		assertTrue(partida.carga(J1).isEmpty());
		assertEquals(0, partida.dano(J1, LocalImpacto.CASCO));
		assertEquals(recompensaAntes,
				partida.tabuleiro().recompensa(J1, Nacao.valueOf(nacionalidade)),
				"recompensa já disparada é mantida");
		Partida.Evento evento = partida.eventos().stream()
				.filter(item -> Partida.ACAO_USAR_CARTA_GLORIA.equals(item.acao()))
				.findFirst().orElseThrow();
		assertTrue(evento.detalhePublico().contains("Grande escapada"), evento.detalhePublico());
		assertTrue(evento.detalhePublico().contains("ataque mercante encerrado"),
				evento.detalhePublico());
		assertTrue(evento.detalhePublico().contains("3 carta(s) descartada(s)"),
				evento.detalhePublico());
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("ataque mercante encerrado")),
				"mensagem privada registra o encerramento");
		String privada = partida.visaoPrivadaPara(J1).paraJson().toString();
		assertTrue(privada.contains("resolucaoGloria"), "projeção privada expõe a resolução");
		assertTrue(privada.contains("ataque mercante encerrado"), privada);
	}

	@Test
	void ataqueMercanteSemCartasEncerraSemErro() {
		Dado dado = Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.SUCESSO_1);
		Partida partida = FixtureFase09.partida(dado);
		partida.preparacao().adicionarCartaGloria(J1, carta43());
		int descarteCargaAntes = partida.preparacao().cargaNoDescarte();
		iniciarAtaqueAteDecisaoDeCarga(partida);

		for (int i = 0; i < 3; i++) {
			Partida.DecisaoPendente carga = partida.decisaoPendente();
			assertNotNull(carga, "esperava decisão de carga");
			assertTrue(carga.id().startsWith("MERCANTE_CARGA_"), carga.id());
			String idCarta = partida.visaoPublicaPara(J1).paraJson().getObject("ataqueMercante")
					.orElseThrow().getArray("cartas").orElseThrow().values().stream()
					.map(valor -> ((ObjetoJson) valor).getString("id").orElseThrow())
					.findFirst().orElseThrow();
			resolver(partida, Partida.OPCAO_DESCARTAR_CARGA + idCarta);
		}
		assertEquals(descarteCargaAntes + 3, partida.preparacao().cargaNoDescarte());

		Partida.DecisaoPendente fuga = partida.decisaoPendente();
		assertNotNull(fuga, "com zero cartas a oferta ainda encerra o ataque");
		assertTrue(fuga.id().startsWith(Partida.DECISAO_MERCANTE_FUGA_GLORIA), fuga.id());
		assertTrue(fuga.descricao().contains("0 carta(s) comprada(s)"), fuga.descricao());

		resolver(partida, CARTA_43);

		assertNull(partida.decisaoPendente());
		assertTrue(partida.visaoPublicaPara(J1).paraJson().getObject("ataqueMercante").isEmpty());
		assertTrue(partida.eventos().stream()
				.anyMatch(item -> Partida.ACAO_USAR_CARTA_GLORIA.equals(item.acao())
						&& item.detalhePublico().contains("0 carta(s) descartada(s)")));
	}

	@Test
	void ataqueMercanteComRecusaMantemCartaEResolveAtaqueNormal() {
		Partida partida = FixtureFase09.partida(dadoSucesso());
		partida.preparacao().adicionarCartaGloria(J1, carta43());
		iniciarAtaqueAteDecisaoDeCarga(partida);
		resolver(partida, Partida.OPCAO_PARAR);
		Partida.DecisaoPendente fuga = partida.decisaoPendente();
		assertNotNull(fuga);
		assertTrue(fuga.id().startsWith(Partida.DECISAO_MERCANTE_FUGA_GLORIA), fuga.id());

		resolver(partida, NAO_USAR);

		assertNull(partida.decisaoPendente());
		assertTrue(partida.visaoPublicaPara(J1).paraJson().getObject("ataqueMercante").isEmpty(),
				"ataque resolve normalmente após a recusa");
		assertEquals(22, partida.ouro(J1), "saque normal de 12 ouros");
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_43)), "recusar mantém a carta");
		assertFalse(partida.eventos().stream()
				.anyMatch(item -> Partida.ACAO_USAR_CARTA_GLORIA.equals(item.acao())));
	}

	@Test
	void ataqueMercanteSemCartaNaoAbreOfertaDeFuga() {
		Partida partida = FixtureFase09.partida(dadoSucesso());
		iniciarAtaqueAteDecisaoDeCarga(partida);
		assertTrue(partida.decisaoPendente().id().startsWith("MERCANTE_CARGA_"));
		resolver(partida, Partida.OPCAO_PARAR);

		assertNull(partida.decisaoPendente(), "sem a carta o ataque resolve normalmente");
		assertTrue(partida.visaoPublicaPara(J1).paraJson().getObject("ataqueMercante").isEmpty());
	}
}
