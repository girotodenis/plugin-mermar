package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoCombateNavioMissao;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/** Covers the CARTA-MISSAO-10 "Reunir poder" mission and the "Alerta Pirata" combat ship. */
class ReunirPoderTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final String MISSAO_ID = "CARTA-MISSAO-10";
	private static final String NPC_PIRATA = "NPC-PI";

	private static Aleatoriedade ordenarMissao(String missaoPrimeira) {
		return new Aleatoriedade() {
			@Override
			public <T> void embaralhar(List<T> lista) {
				if (lista.isEmpty() || !(lista.get(0) instanceof Carta primeira)) {
					return;
				}
				List<Carta> originais = new ArrayList<>();
				for (T item : lista) {
					originais.add((Carta) item);
				}
				List<Carta> reordenadas = new ArrayList<>();
				if (primeira.tipo() == TipoCarta.MISSAO && missaoPrimeira != null) {
					originais.stream().filter(carta -> carta.id().equals(missaoPrimeira)).findFirst()
							.ifPresent(reordenadas::add);
				}
				for (Carta carta : originais) {
					if (!reordenadas.contains(carta)) {
						reordenadas.add(carta);
					}
				}
				@SuppressWarnings("unchecked")
				List<Carta> destino = (List<Carta>) lista;
				destino.clear();
				destino.addAll(reordenadas);
			}

			@Override
			public int proximoInt(int limite) {
				return 0;
			}
		};
	}

	private static Partida partida(Dado dado) {
		Preparacao preparacao = new Preparacao(CatalogoXml.carregar(), List.of(J1, J2),
				ordenarMissao(MISSAO_ID));
		preparacao.escolherNavio(J1, TipoNavio.ESCUNA);
		preparacao.escolherNavio(J2, TipoNavio.CARAVELA);
		return new Partida("M-REUNIR-PODER", List.of(J1, J2), preparacao, dado);
	}

	private static Partida partida() {
		return partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1));
	}

	private static Navio navio(int rigidez, int carga, int tripulacao, int canhoes, int manobrabilidade) {
		return FixtureFase11.navio(rigidez, carga, tripulacao, canhoes, manobrabilidade);
	}

	private static ObjetoJson comandoMissao() {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("missao", MISSAO_ID)
				.build();
	}

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static void ativarMissao(Partida partida) {
		partida.definirRecompensa(J1, Nacao.INGLATERRA, 1);
		partida.registrarMovimento(J1, "Z04", "P04");
		assertTrue(enviar(partida, J1, comandoMissao()).aplicado(), "reivindicação com recompensa deveria aplicar");
		assertEquals(MISSAO_ID, partida.missaoDoJogador(J1).orElseThrow().id());
	}

	private static Npc npcPirata(String id, String zona, int navegacao) {
		return npcPirata(id, zona, navegacao, TipoNavio.ESCUNA);
	}

	private static Npc npcPirata(String id, String zona, int navegacao, TipoNavio embarcacao) {
		return new Npc(id, "Capitão " + id, CategoriaNpc.PIRATA, Nacao.DESCONHECIDA, embarcacao,
				new Pericias(navegacao, 2, 2, 0), zona, false);
	}

	private static void declararCombate(Partida partida) {
		partida.registrarMovimento(J1, "Z01", "");
		partida.registrarMovimento(J2, "Z01", "");
	}

	private static void avancarAte(Partida partida, BooleanSupplier parada) {
		int passos = 0;
		while (partida.decisaoPendente() != null && passos++ < 200) {
			if (parada.getAsBoolean()) {
				return;
			}
			Partida.DecisaoPendente decisao = partida.decisaoPendente();
			String escolha;
			if (decisao.id().startsWith("COMBATE_DECLARACAO_") && decisao.opcoes().contains("ATIRAR")) {
				escolha = "ATIRAR";
			} else if (decisao.opcoes().contains("CASCO")) {
				escolha = "CASCO";
			} else if (decisao.opcoes().contains(Partida.OPCAO_NAO_USAR)) {
				escolha = Partida.OPCAO_NAO_USAR;
			} else {
				escolha = decisao.opcoes().get(0);
			}
			assertTrue(FixtureFase11.responder(partida, escolha).aplicado(),
					"resposta deveria aplicar: " + escolha);
		}
	}

	private static Map<String, ObjetoJson> participantesDoCombate(Partida partida, String visualizadorId) {
		ObjetoJson combate = partida.visaoPublicaPara(visualizadorId).paraJson().getObject("combate")
				.orElseThrow();
		Map<String, ObjetoJson> participantes = new LinkedHashMap<>();
		for (ValorJson valor : combate.getArray("participantes").orElse(ListaJson.empty()).values()) {
			if (valor instanceof ObjetoJson objeto) {
				participantes.put(objeto.getString("id").orElse(""), objeto);
			}
		}
		return participantes;
	}

	private static Missao.Status status(Partida partida, String missaoId) {
		return partida.missoes().stream().filter(missao -> missao.id().equals(missaoId)).findFirst()
				.orElseThrow().status();
	}

	@Test
	void reivindicacaoExigeAoMenosUmaRecompensaSemTesteDePericia() {
		Partida partida = partida();
		partida.registrarMovimento(J1, "Z04", "P04");

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, comandoMissao()));
		assertEquals(RegraJogoException.RECOMPENSA_INVALIDA, erro.codigo());
		assertTrue(partida.missaoDoJogador(J1).isEmpty(), "sem recompensa a missão não é reivindicada");
		assertTrue(partida.testesPericia().isEmpty(), "a reivindicação rejeitada não rola dados");

		partida.definirRecompensa(J1, Nacao.ESPANHA, 1);
		Partida.ResultadoComando reivindicou = enviar(partida, J1, comandoMissao());

		assertTrue(reivindicou.aplicado());
		assertEquals(MISSAO_ID, partida.missaoDoJogador(J1).orElseThrow().id());
		assertEquals(0, partida.testesPericia().size(), "Reunir poder não testa perícia na reivindicação");
		String efeitoAtivo = reivindicou.resultado().getString("efeitoAtivoTexto").orElse("");
		assertTrue(efeitoAtivo.contains("Reunir poder"), efeitoAtivo);
		assertTrue(efeitoAtivo.contains("Alerta Pirata"), efeitoAtivo);
		assertTrue(partida.visaoPrivadaPara(J1).paraJson().toString().contains("Reunir poder ativo"));
	}

	@Test
	void semMissaoAtivaNaoOfereceAlertaPirata() {
		Partida partida = partida();
		declararCombate(partida);
		partida.inserirNpc(npcPirata(NPC_PIRATA, "Z01", 2));

		partida.iniciarCombateNaval(J1, J2);

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertFalse(decisao.id().startsWith(Partida.DECISAO_COMBATE_NAVIO_MISSAO), decisao.id());
		assertTrue(decisao.id().startsWith("COMBATE_DECLARACAO_"), decisao.id());
		assertFalse(partida.npcEmNavioMissaoAtiva(NPC_PIRATA));
	}

	@Test
	void alertaPirataEmZonaAdjacenteEhMovidoParaAZonaDoJogador() {
		Partida partida = partida();
		ativarMissao(partida);
		partida.registrarMovimento(J1, "Z01", "");
		partida.registrarMovimento(J2, "Z01", "");
		partida.inserirNpc(npcPirata(NPC_PIRATA, "Z02", 2));

		partida.iniciarCombateNaval(J1, J2);

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_NAVIO_MISSAO), decisao.id());
		assertEquals(J1, decisao.jogadorId());
		String opcaoUsar = EfeitoCombateNavioMissao.opcaoUsar(NPC_PIRATA);
		assertEquals(List.of(Partida.OPCAO_NAO_USAR, opcaoUsar), decisao.opcoes());
		assertTrue(decisao.descricao().contains("Reunir poder"), decisao.descricao());
		assertTrue(decisao.descricao().contains("Alerta Pirata"), decisao.descricao());
		assertTrue(partida.visaoPrivadaPara(J1).paraJson().toString().contains("Reunir poder ativo"));
		assertEquals(participantesDoCombate(partida, J1).toString(),
				participantesDoCombate(partida, J2).toString(),
				"visão pública dos participantes igual entre jogadores");

		assertTrue(FixtureFase11.responder(partida, opcaoUsar).aplicado());

		assertEquals("Z01", partida.npcPorId(NPC_PIRATA).orElseThrow().zonaId(),
				"Alerta Pirata é movido para a zona do jogador");
		assertTrue(partida.npcEmNavioMissaoAtiva(NPC_PIRATA));
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "COMBATE_ALERTA_PIRATA".equals(evento.acao())
						&& evento.detalhePublico().contains("Reunir poder")
						&& evento.detalhePublico().contains("Alerta Pirata")));
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Reunir poder")
						&& mensagem.texto().contains("Alerta Pirata")));
		assertNotNull(partida.decisaoPendente());
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
				partida.decisaoPendente().id());
	}

	@Test
	void alertaPirataEmZonaNaoAdjacenteNaoEhOferecido() {
		Partida partida = partida();
		ativarMissao(partida);
		partida.registrarMovimento(J1, "Z01", "");
		partida.registrarMovimento(J2, "Z01", "");
		partida.inserirNpc(npcPirata(NPC_PIRATA, "Z05", 2));

		partida.iniciarCombateNaval(J1, J2);

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith("COMBATE_DECLARACAO_"), decisao.id());
		assertFalse(partida.npcEmNavioMissaoAtiva(NPC_PIRATA));
		assertEquals("Z05", partida.npcPorId(NPC_PIRATA).orElseThrow().zonaId());
	}

	@Test
	void oponenteNpcPirataNaoEhOferecidoComoAlertaPirata() {
		Partida partida = partida();
		ativarMissao(partida);
		partida.registrarMovimento(J1, "Z01", "");
		partida.inserirNpc(npcPirata("NPC-OPONENTE", "Z01", 2));

		partida.iniciarCombateNaval(J1, "NPC-OPONENTE");

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertFalse(decisao.id().startsWith(Partida.DECISAO_COMBATE_NAVIO_MISSAO), decisao.id());
		assertTrue(decisao.id().startsWith("COMBATE_DECLARACAO_"), decisao.id());

		Partida outra = partida();
		ativarMissao(outra);
		outra.registrarMovimento(J1, "Z01", "");
		outra.inserirNpc(npcPirata("NPC-OPONENTE", "Z01", 2, TipoNavio.FRAGATA));
		outra.inserirNpc(npcPirata(NPC_PIRATA, "Z02", 2, TipoNavio.ESCUNA));
		outra.iniciarCombateNaval(J1, "NPC-OPONENTE");
		Partida.DecisaoPendente oferta = outra.decisaoPendente();
		assertNotNull(oferta);
		assertTrue(oferta.id().startsWith(Partida.DECISAO_COMBATE_NAVIO_MISSAO), oferta.id());
		assertTrue(oferta.opcoes().contains(EfeitoCombateNavioMissao.opcaoUsar(NPC_PIRATA)),
				oferta.opcoes().toString());
		assertFalse(oferta.opcoes().contains(EfeitoCombateNavioMissao.opcaoUsar("NPC-OPONENTE")));
	}

	@Test
	void recusarAlertaPirataSegueComONavioProprio() {
		Partida partida = partida();
		FixtureFase11.definirNavios(partida, navio(2, 2, 1, 1, 1), navio(4, 2, 2, 2, 5));
		ativarMissao(partida);
		declararCombate(partida);
		partida.inserirNpc(npcPirata(NPC_PIRATA, "Z01", 0));

		partida.iniciarCombateNaval(J1, J2);
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_NAVIO_MISSAO), decisao.id());

		assertTrue(FixtureFase11.responder(partida, Partida.OPCAO_NAO_USAR).aplicado());

		assertFalse(partida.npcEmNavioMissaoAtiva(NPC_PIRATA), "recusar não usa o Alerta Pirata");
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
				partida.decisaoPendente().id());
		ObjetoJson participanteJ1 = participantesDoCombate(partida, J1).get(J1);
		assertEquals("JOGADOR", participanteJ1.getString("tipo").orElse(""));
	}

	@Test
	void alertaPirataNaMesmaZonaLutaNoLugarDoJogadorEDerrotadoContinuaComNavioProprio() {
		Partida partida = partida();
		FixtureFase11.definirNavios(partida, navio(2, 2, 1, 1, 1), navio(4, 2, 2, 2, 5));
		ativarMissao(partida);
		declararCombate(partida);
		partida.inserirNpc(npcPirata(NPC_PIRATA, "Z01", 0));

		Combate combate = partida.iniciarCombateNaval(J1, J2);
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_NAVIO_MISSAO), decisao.id());
		String opcaoUsar = EfeitoCombateNavioMissao.opcaoUsar(NPC_PIRATA);

		assertTrue(FixtureFase11.responder(partida, opcaoUsar).aplicado());

		assertTrue(partida.npcEmNavioMissaoAtiva(NPC_PIRATA));
		assertFalse(combate.encerrado());
		// A visão pública mostra o navio do NPC no lugar do navio do jogador e é igual para todos.
		ObjetoJson participanteJ1 = participantesDoCombate(partida, J1).get(J1);
		assertEquals(0, participanteJ1.getNumber("navegacao").orElseThrow().intValue(),
				"o teste de Navegação usa a navegação do NPC");
		assertEquals(participantesDoCombate(partida, J1).toString(),
				participantesDoCombate(partida, J2).toString(),
				"visão pública dos participantes igual entre jogadores");

		avancarAte(partida, () -> partida.npcPorId(NPC_PIRATA).isEmpty());

		assertTrue(partida.npcPorId(NPC_PIRATA).isEmpty(), "o Alerta Pirata derrotado é removido");
		assertFalse(partida.npcEmNavioMissaoAtiva(NPC_PIRATA), "estado temporário limpo");
		assertFalse(combate.encerrado(), "derrotar o Alerta Pirata não encerra o combate");
		assertFalse(partida.capitaesMortos().contains(J1), "o jogador não é eliminado");
		for (LocalImpacto local : LocalImpacto.values()) {
			assertEquals(0, partida.dano(J1, local), "o navio próprio não sofre dano: " + local);
		}
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "COMBATE_ALERTA_PIRATA_DERROTADO".equals(evento.acao())
						&& evento.detalhePublico().contains("combate continua com o seu navio")),
				"evento público informa que o combate continua com o navio próprio");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Alerta Pirata")
						&& mensagem.texto().contains("derrotado")),
				"mensagem privada informa a derrota do Alerta Pirata");
		assertTrue(partida.saquePendente(J1).isEmpty(), "o Alerta Pirata não vaza para o saque do jogador");
		assertFalse(partida.eventos().stream()
				.anyMatch(evento -> "PREMIO".equals(evento.acao())
						&& evento.detalhePublico().contains(NPC_PIRATA)),
				"o Alerta Pirata não é tratado como NPC hostil");
		assertNotNull(partida.decisaoPendente(), "o combate continua com o navio próprio");
	}

	@Test
	void alertaPirataDerrotadoNaAbordagemContinuaCombateComNavioProprio() {
		Partida partida = partida();
		FixtureFase11.definirNavios(partida, navio(2, 2, 1, 1, 1), navio(4, 4, 2, 0, 5));
		ativarMissao(partida);
		declararCombate(partida);
		// Sem Liderança: a tripulação do Alerta Pirata perde o combate de tripulação da abordagem.
		partida.inserirNpc(new Npc(NPC_PIRATA, "Capitão " + NPC_PIRATA, CategoriaNpc.PIRATA,
				Nacao.DESCONHECIDA, TipoNavio.ESCUNA, new Pericias(4, 2, 0, 0), "Z01", false));

		Combate combate = partida.iniciarCombateNaval(J1, J2);
		assertTrue(partida.decisaoPendente().id().startsWith(Partida.DECISAO_COMBATE_NAVIO_MISSAO));
		assertTrue(FixtureFase11.responder(partida,
				EfeitoCombateNavioMissao.opcaoUsar(NPC_PIRATA)).aplicado());

		int passos = 0;
		while (partida.decisaoPendente() != null && passos++ < 120
				&& !partida.npcPorId(NPC_PIRATA).isEmpty()) {
			Partida.DecisaoPendente decisao = partida.decisaoPendente();
			String escolha;
			if (decisao.id().startsWith("COMBATE_DECLARACAO_")) {
				if (J1.equals(decisao.jogadorId())) {
					escolha = combate.rodada() > 1 && decisao.opcoes().contains("ABORDAR")
							? "ABORDAR" : "ATIRAR";
				} else {
					escolha = decisao.opcoes().contains("ATIRAR") ? "ATIRAR"
							: (decisao.opcoes().contains("ABORDAR") ? "ABORDAR"
									: decisao.opcoes().get(0));
				}
			} else if (decisao.opcoes().contains("CASCO")) {
				escolha = "CASCO";
			} else if (decisao.opcoes().contains(Partida.OPCAO_NAO_USAR)) {
				escolha = Partida.OPCAO_NAO_USAR;
			} else {
				escolha = decisao.opcoes().get(0);
			}
			assertTrue(FixtureFase11.responder(partida, escolha).aplicado(),
					"resposta deveria aplicar: " + escolha);
		}

		assertTrue(partida.npcPorId(NPC_PIRATA).isEmpty(),
				"o Alerta Pirata é removido ao perder o combate de tripulação");
		assertFalse(partida.npcEmNavioMissaoAtiva(NPC_PIRATA), "estado temporário limpo");
		assertFalse(combate.encerrado(), "o combate continua com o navio próprio na mesma batalha");
		assertFalse(partida.capitaesMortos().contains(J1), "o jogador não é eliminado");
		for (LocalImpacto local : LocalImpacto.values()) {
			assertEquals(0, partida.dano(J1, local), "o navio próprio não sofre dano: " + local);
		}
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "COMBATE_ALERTA_PIRATA_DERROTADO".equals(evento.acao())));
		assertNotNull(partida.decisaoPendente(), "o combate segue com o navio próprio");
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
				partida.decisaoPendente().id());
	}

	@Test
	void vitoriaComAlertaPirataConcluiMissaoEMantemGloriaDoDerrotado() {
		Partida partida = partida();
		FixtureFase11.definirNavios(partida, navio(2, 2, 1, 1, 1), navio(1, 2, 1, 1, 1));
		ativarMissao(partida);
		declararCombate(partida);
		partida.inserirNpc(npcPirata(NPC_PIRATA, "Z01", 4));

		Combate combate = partida.iniciarCombateNaval(J1, J2);
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_NAVIO_MISSAO), decisao.id());
		assertTrue(FixtureFase11.responder(partida,
				EfeitoCombateNavioMissao.opcaoUsar(NPC_PIRATA)).aplicado());

		avancarAte(partida, combate::encerrado);
		while (partida.decisaoPendente() != null) {
			avancarAte(partida, () -> false);
		}

		assertTrue(combate.encerrado());
		assertEquals(Combate.Desfecho.VITORIA_NAVAL, combate.desfecho());
		assertEquals(J1, combate.vencedorId());
		assertEquals(J2, combate.perdedorId());
		assertEquals(Missao.Status.CONCLUIDA, status(partida, MISSAO_ID),
				"vitória usando o Alerta Pirata conclui a missão");
		assertTrue(partida.gloriaPublica(J1) >= 2, "glória da missão e do combate aplicadas");
		assertTrue(partida.capitaesMortos().contains(J2));
		assertFalse(partida.npcEmNavioMissaoAtiva(NPC_PIRATA), "estado temporário limpo ao fim do combate");
		assertFalse(partida.emCombate());
		assertTrue(partida.npcPorId(NPC_PIRATA).isPresent(), "Alerta Pirata sobrevivente permanece no mapa");
		assertNull(partida.decisaoPendente());
	}
}
