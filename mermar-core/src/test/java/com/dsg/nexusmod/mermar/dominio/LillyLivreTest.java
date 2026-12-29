package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/** Covers CARTA-MISSAO-20 "Lilly livre" (D-61): admiral choice, rounds and interruption. */
class LillyLivreTest {

	private static final String MISSAO_ID = "CARTA-MISSAO-20";

	private static final class DadoAlternavel implements Dado.Sorteio {
		private final FaceDado antes;
		private final FaceDado depois;
		private final AtomicBoolean alternar = new AtomicBoolean(false);

		DadoAlternavel(FaceDado antes, FaceDado depois) {
			this.antes = antes;
			this.depois = depois;
		}

		void alternar() {
			alternar.set(true);
		}

		@Override
		public FaceDado sortear() {
			return alternar.get() ? depois : antes;
		}
	}

	private static Aleatoriedade ordenarMissao(String missaoPrimeira) {
		return new Aleatoriedade() {
			@Override
			public <T> void embaralhar(List<T> lista) {
				if (lista.isEmpty() || !(lista.get(0) instanceof Carta primeira)) {
					return;
				}
				List<T> originais = new ArrayList<>(lista);
				List<T> reordenadas = new ArrayList<>();
				if (primeira.tipo() == TipoCarta.MISSAO && missaoPrimeira != null) {
					for (T item : originais) {
						if (item instanceof Carta carta && carta.id().equals(missaoPrimeira)) {
							reordenadas.add(item);
						}
					}
				}
				for (T item : originais) {
					if (!reordenadas.contains(item)) {
						reordenadas.add(item);
					}
				}
				lista.clear();
				lista.addAll(reordenadas);
			}

			@Override
			public int proximoInt(int limite) {
				return 0;
			}
		};
	}

	private static Partida partida(String capitaoJ1, String capitaoJ2, Dado dado) {
		Aleatoriedade base = ordenarMissao(MISSAO_ID);
		Aleatoriedade ordenada = new Aleatoriedade() {
			@Override
			public <T> void embaralhar(List<T> lista) {
				if (!lista.isEmpty() && lista.get(0) instanceof Capitao) {
					List<T> originais = new ArrayList<>(lista);
					List<T> reordenados = new ArrayList<>();
					for (String id : List.of(capitaoJ1, capitaoJ2)) {
						for (T item : originais) {
							if (item instanceof Capitao capitao && capitao.id().equals(id)) {
								reordenados.add(item);
							}
						}
					}
					for (T item : originais) {
						if (!reordenados.contains(item)) {
							reordenados.add(item);
						}
					}
					lista.clear();
					lista.addAll(reordenados);
					return;
				}
				base.embaralhar(lista);
			}

			@Override
			public int proximoInt(int limite) {
				return base.proximoInt(limite);
			}
		};
		Preparacao preparacao = new Preparacao(CatalogoXml.carregar(), List.of("J1", "J2"), ordenada);
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return new Partida("M-LILLY", List.of("J1", "J2"), preparacao, dado);
	}

	private static ObjetoJson comandoMissao(String operacao) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("missao", MISSAO_ID);
		if (operacao != null) {
			builder.put("operacao", operacao);
		}
		return builder.build();
	}

	private static ObjetoJson passar() {
		return ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build();
	}

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static void reivindicar(Partida partida) {
		partida.registrarMovimento("J1", partida.preparacao().zonaDoPorto("P15"), "P15");
		assertTrue(enviar(partida, "J1", comandoMissao(null)).aplicado());
		assertEquals(MISSAO_ID, partida.missaoDoJogador("J1").orElseThrow().id());
	}

	private static void avancarTurno(Partida partida) {
		enviar(partida, "J1", passar());
		if (!"J1".equals(partida.jogadorAtivo())) {
			enviar(partida, "J2", passar());
		}
		assertEquals("J1", partida.jogadorAtivo());
	}

	private static Npc naval(String id, String zona, TipoNavio tipo, int lideranca) {
		return new Npc(id, "Capitão Naval", CategoriaNpc.NAVAL, Nacao.ESPANHA, tipo,
				new Pericias(2, 2, lideranca, 1), zona, false);
	}

	private static Partida.ResultadoComando resolver(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		return enviar(partida, decisao.jogadorId(), ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build());
	}

	private static Missao.Status status(Partida partida, String missaoId) {
		return partida.missoes().stream().filter(missao -> missao.id().equals(missaoId)).findFirst()
				.orElseThrow().status();
	}

	@Test
	void conclusaoSemNpcNavalAtivoRecusaComMotivoLegivel() {
		Partida partida = partida("CAP-01", "CAP-02", Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		reivindicar(partida);
		avancarTurno(partida);

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, "J1", comandoMissao("CONCLUIR")));

		assertEquals(RegraJogoException.MISSAO_INDISPONIVEL, erro.codigo());
		assertTrue(erro.getMessage().contains("Lilly livre")
				&& erro.getMessage().contains("NPC naval"), erro.getMessage());
		assertEquals(Missao.Status.REIVINDICADA, status(partida, MISSAO_ID));
		assertEquals(null, partida.decisaoPendente());
	}

	@Test
	void conclusaoOfereceAlmiranteEInterromperConcluiCom15Ouros() {
		DadoAlternavel sorteio = new DadoAlternavel(FaceDado.SUCESSO_1, FaceDado.UM);
		Partida partida = partida("CAP-01", "CAP-02", Dado.comSorteio(sorteio));
		reivindicar(partida);
		avancarTurno(partida);
		String zona = partida.preparacao().zonaDoPorto("P15");
		partida.inserirNpc(naval("NPC-NAV-ES", zona, TipoNavio.FRAGATA, 2));
		partida.inserirNpc(new Npc("NPC-PI", "Pirata", CategoriaNpc.PIRATA, Nacao.DESCONHECIDA,
				TipoNavio.ESCUNA, new Pericias(2, 2, 2, 1), zona, false));
		int tripulacaoNpcAntes = partida.npcPorId("NPC-NAV-ES").orElseThrow().tripulacaoAtual();
		int ouroAntes = partida.ouro("J1");

		Partida.ResultadoComando escolha = enviar(partida, "J1", comandoMissao("CONCLUIR"));

		assertTrue(escolha.aplicado());
		assertTrue(escolha.resultado().getBoolean("escolhaPendente").orElse(false));
		Partida.DecisaoPendente decisaoAlmirante = partida.decisaoPendente();
		assertNotNull(decisaoAlmirante);
		assertTrue(decisaoAlmirante.id().startsWith(Partida.DECISAO_MISSAO_COMBATE_TRIPULACAO_ALMIRANTE),
				decisaoAlmirante.id());
		assertEquals(1, decisaoAlmirante.opcoes().size(),
				"apenas NPCs navais ativos são oferecidos");
		String opcaoAlmirante = decisaoAlmirante.opcoes().get(0);
		assertTrue(opcaoAlmirante.contains("Capitão Naval") && opcaoAlmirante.contains("Fragata"),
				opcaoAlmirante);
		assertTrue(decisaoAlmirante.descricao().contains("Lilly livre"), decisaoAlmirante.descricao());
		assertTrue(decisaoAlmirante.descricao().contains("almirante"), decisaoAlmirante.descricao());
		assertTrue(decisaoAlmirante.descricao().contains("tripulação 3"), decisaoAlmirante.descricao());
		assertTrue(decisaoAlmirante.descricao().contains("Liderança 2"), decisaoAlmirante.descricao());
		assertTrue(decisaoAlmirante.descricao().contains("1 rodada"), decisaoAlmirante.descricao());
		assertTrue(decisaoAlmirante.descricao().contains("interromper"), decisaoAlmirante.descricao());

		sorteio.alternar();
		Partida.ResultadoComando aposAlmirante = resolver(partida, opcaoAlmirante);

		assertTrue(aposAlmirante.aplicado());
		Partida.DecisaoPendente decisaoInterromper = partida.decisaoPendente();
		assertNotNull(decisaoInterromper, "após sobreviver a 1 rodada deve oferecer interromper/continuar");
		assertTrue(decisaoInterromper.id().startsWith(Partida.DECISAO_COMBATE_TRIPULACAO_MISSAO),
				decisaoInterromper.id());
		assertTrue(decisaoInterromper.opcoes().contains(EfeitoMissao.OPCAO_CONTINUAR_COMBATE_TRIPULACAO));
		assertTrue(decisaoInterromper.opcoes().contains(EfeitoMissao.OPCAO_INTERROMPER_COMBATE_TRIPULACAO));
		assertTrue(decisaoInterromper.descricao().contains("Lilly livre"), decisaoInterromper.descricao());
		assertTrue(decisaoInterromper.descricao().contains("rodadas sobrevividas: 1"),
				decisaoInterromper.descricao());
		assertTrue(decisaoInterromper.descricao().contains("Capitão Naval"),
				decisaoInterromper.descricao());
		Tripulacao tripulacao = partida.tripulacaoCombateAtual().orElseThrow();
		assertEquals(1, tripulacao.numeroRodada());
		assertEquals(opcaoAlmirante, tripulacao.segundoId());
		assertEquals(3, tripulacao.tripulacaoDe(opcaoAlmirante),
				"combate usa a tripulação do NPC escolhido");
		assertEquals(2, tripulacao.liderancaDe(opcaoAlmirante),
				"combate usa a Liderança do NPC escolhido");

		Partida.ResultadoComando interrompeu = resolver(partida,
				EfeitoMissao.OPCAO_INTERROMPER_COMBATE_TRIPULACAO);

		assertTrue(interrompeu.aplicado());
		assertTrue(interrompeu.resultado().getBoolean("missaoConcluida").orElse(false));
		assertEquals(1, interrompeu.resultado().getNumber("rodadasSobrevividas").orElseThrow().intValue());
		assertEquals("interromper/fugir", interrompeu.resultado().getString("decisao").orElse(""));
		assertTrue(interrompeu.resultado().getString("desfechoCombateTexto").orElse("")
				.contains("interrompido"));
		assertEquals(Missao.Status.CONCLUIDA, status(partida, MISSAO_ID));
		assertEquals(ouroAntes + 15, partida.ouro("J1"));
		assertFalse(partida.capitaoMorto("J1"));
		assertTrue(partida.tripulacaoCombateAtual().isEmpty(), "estado temporário limpo");
		assertEquals(null, partida.decisaoPendente());
		assertEquals(tripulacaoNpcAntes, partida.npcPorId("NPC-NAV-ES").orElseThrow().tripulacaoAtual(),
				"o NPC no tabuleiro não é alterado pelo combate da missão");
		assertTrue(partida.eventos().stream().anyMatch(evento -> "MISSAO".equals(evento.acao())
				&& evento.detalhePublico().contains("Lilly livre")
				&& evento.detalhePublico().contains("interrompido")
				&& evento.detalhePublico().contains("rodadas sobrevividas: 1")
				&& evento.detalhePublico().contains("decisão: interromper/fugir")),
				"evento público registra desfecho com nome, adversário, rodadas e decisão: "
						+ partida.eventos());
		assertTrue(partida.mensagensPrivadas().stream().anyMatch(mensagem -> "J1".equals(mensagem.destinatarioId())
				&& mensagem.texto().contains("Lilly livre")
				&& mensagem.texto().contains("interrompido")
				&& mensagem.texto().contains("Capitão Naval")),
				"mensagem privada registra o desfecho");
		assertFalse(partida.eventos().stream().anyMatch(evento -> evento.detalhePublico()
				.contains(EfeitoCarta.LILLY_LIVRE)), "evento não expõe código cru da carta");
	}

	@Test
	void vitoriaTambemConcluiCom15OurosERegistraDesfecho() {
		Partida partida = partida("CAP-01", "CAP-02", Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		reivindicar(partida);
		avancarTurno(partida);
		String zona = partida.preparacao().zonaDoPorto("P15");
		Npc fragata = naval("NPC-NAV-ES", zona, TipoNavio.FRAGATA, 1);
		fragata.aplicarDano(LocalImpacto.TRIPULACAO, 1);
		partida.inserirNpc(fragata);
		int ouroAntes = partida.ouro("J1");

		Partida.ResultadoComando escolha = enviar(partida, "J1", comandoMissao("CONCLUIR"));
		assertTrue(escolha.aplicado());
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		Partida.ResultadoComando venceu = resolver(partida, decisao.opcoes().get(0));

		assertTrue(venceu.aplicado());
		assertTrue(venceu.resultado().getBoolean("vitoria").orElse(false),
				"resultado do combate: " + venceu.resultado());
		assertTrue(venceu.resultado().getBoolean("missaoConcluida").orElse(false));
		assertEquals(1, venceu.resultado().getNumber("rodadasSobrevividas").orElseThrow().intValue());
		assertEquals(Missao.Status.CONCLUIDA, status(partida, MISSAO_ID));
		assertEquals(ouroAntes + 15, partida.ouro("J1"));
		assertEquals(null, partida.decisaoPendente());
		assertTrue(partida.eventos().stream().anyMatch(evento -> "MISSAO".equals(evento.acao())
				&& evento.detalhePublico().contains("Lilly livre")
				&& evento.detalhePublico().contains("vitória no combate de tripulação")
				&& evento.detalhePublico().contains("rodadas sobrevividas: 1")
				&& evento.detalhePublico().contains("decisão: combate até o fim")),
				"evento público registra vitória com rodadas e decisão");
	}

	@Test
	void derrotaMataCapitaoEDescartaMissao() {
		Partida partida = partida("CAP-14", "CAP-01", Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		reivindicar(partida);
		avancarTurno(partida);
		String zona = partida.preparacao().zonaDoPorto("P15");
		partida.inserirNpc(naval("NPC-NAV-ES", zona, TipoNavio.FRAGATA, 5));

		Partida.ResultadoComando escolha = enviar(partida, "J1", comandoMissao("CONCLUIR"));
		assertTrue(escolha.aplicado());
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		Partida.ResultadoComando perdeu = resolver(partida, decisao.opcoes().get(0));

		assertTrue(perdeu.aplicado());
		assertTrue(perdeu.resultado().getBoolean("derrota").orElse(false));
		assertTrue(perdeu.resultado().getBoolean("capitaoMorto").orElse(false));
		assertTrue(partida.capitaoMorto("J1"));
		assertTrue(partida.missaoDoJogador("J1").isEmpty(), "morte descarta a missão");
		assertTrue(partida.eventos().stream().anyMatch(evento -> "MISSAO".equals(evento.acao())
				&& evento.detalhePublico().contains("Lilly livre")
				&& evento.detalhePublico().contains("derrota no combate de tripulação")
				&& evento.detalhePublico().contains("decisão: combate até o fim")
				&& evento.detalhePublico().contains("capitão morreu")),
				"evento público registra a derrota com rodadas e decisão");
	}

	@Test
	void semMissaoAtivaCombateAvulsoNaoMudaNadaDaCarta() {
		Partida partida = partida("CAP-01", "CAP-02", Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		int ouroAntes = partida.ouro("J1");

		Tripulacao tripulacao = partida.iniciarCombateTripulacao("J1", "Adversário", 1, 1);

		assertEquals("J1", tripulacao.vencedorId());
		assertEquals(ouroAntes, partida.ouro("J1"));
		assertEquals(Missao.Status.DISPONIVEL, status(partida, MISSAO_ID));
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
	}
}
