package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.especialista.EfeitoPosBatalhaEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.ImunidadeEfeitoEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.MedicoDoNavio;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.RegistroEspecialistas;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class MedicoDoNavioTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();
	private static final List<String> CARTAS_57_60 = List.of("CARTA-GLORIA-57", "CARTA-GLORIA-60");

	private static Carta carta(String id) {
		return CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals(id)).findFirst().orElseThrow();
	}

	private static void darMedico(Partida partida, String jogador, String cartaId) {
		Carta carta = carta(cartaId);
		partida.acessoEfeitos().definirEspecialistas(jogador,
				List.of(new Especialista(jogador, carta, carta.detalhes())));
	}

	private static void definirTripulacaoAtual(Partida partida, String jogador, int valor) {
		FixtureFase11.adicionarEstado(partida, jogador,
				ObjetoJson.builder().put("tripulacaoAtual", BigDecimal.valueOf(valor)).build());
	}

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static void responder(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertTrue(decisao.opcoes().contains(opcao),
				"opção indisponível: " + opcao + " em " + decisao.opcoes());
		assertTrue(enviar(partida, decisao.jogadorId(), ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build()).aplicado());
	}

	private static void confirmarFeedback(Partida partida, String jogador) {
		Partida.FeedbackEvento feedback = partida.feedbackPendentePara(jogador);
		assertNotNull(feedback, "esperava feedback pendente para " + jogador);
		assertTrue(enviar(partida, jogador, ObjetoJson.builder()
				.put("acao", Partida.ACAO_CONFIRMAR_FEEDBACK)
				.put("feedbackId", feedback.id())
				.build()).aplicado());
	}

	private static void declararCombate(Partida partida, String opcaoJ1, String opcaoJ2) {
		assertNotNull(partida.decisaoPendente());
		assertEquals(J1, partida.decisaoPendente().jogadorId());
		FixtureFase11.responder(partida, opcaoJ1);
		assertNotNull(partida.decisaoPendente());
		assertEquals(J2, partida.decisaoPendente().jogadorId());
		FixtureFase11.responder(partida, opcaoJ2);
	}

	private static Navio navio(int rigidez, int carga, int tripulacao, int canhoes, int manobrabilidade) {
		return FixtureFase11.navio(rigidez, carga, tripulacao, canhoes, manobrabilidade);
	}

	@Test
	void estrategiaRegistradaDeclaraPosBatalhaEImunidadeAPraga() {
		assertTrue(RegistroEspecialistas.PADRAO.contem(TipoEspecialista.MEDICO_DO_NAVIO));
		EfeitoPosBatalhaEspecialista posBatalha = RegistroEspecialistas.PADRAO
				.capacidade(TipoEspecialista.MEDICO_DO_NAVIO, EfeitoPosBatalhaEspecialista.class)
				.orElseThrow();
		ImunidadeEfeitoEspecialista imunidade = RegistroEspecialistas.PADRAO
				.capacidade(TipoEspecialista.MEDICO_DO_NAVIO, ImunidadeEfeitoEspecialista.class)
				.orElseThrow();
		assertEquals(LocalImpacto.TRIPULACAO, posBatalha.localRecuperado());
		assertEquals("Médico do navio", posBatalha.rotuloPosBatalha());
		assertEquals(java.util.Set.of(EfeitoCarta.PRAGA), imunidade.efeitosImunizados());
		assertEquals("Médico do navio", imunidade.rotuloImunidade());
		assertEquals(TipoEspecialista.MEDICO_DO_NAVIO, MedicoDoNavio.tipo());
		for (String id : CARTAS_57_60) {
			Carta carta = carta(id);
			assertEquals(TipoEspecialista.MEDICO_DO_NAVIO, carta.detalhes().especialista(), id);
			assertTrue(carta.texto().contains("Médico"), id);
		}
	}

	@Test
	void batalhaNavalComMedicoTestaLiderancaERecuperaTripulacaoAteOMaximo() {
		for (String cartaId : CARTAS_57_60) {
			Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(
					// Rodada 1: J1 2 sucessos, J2 1 sucesso -> J1 causa 2 impactos em J2 e sofre 1 em J1
					FaceDado.SUCESSO_1, FaceDado.SUCESSO_2, FaceDado.UM,
					FaceDado.SUCESSO_1, FaceDado.DOIS,
					// Localizações dos impactos: CARGA e MASTROS em J2; TRIPULACAO em J1
					FaceDado.UM, FaceDado.DOIS, FaceDado.TRES,
					// Rodada 2: ambos fogem (encerra sem disputa)
					// Liderança do Médico após a batalha: 2 sucessos, mas só há 1 vaga (2/3)
					FaceDado.SUCESSO_1, FaceDado.SUCESSO_2));
			FixtureFase11.definirNavios(partida, navio(4, 2, 3, 2, 4), navio(4, 4, 1, 1, 4));
			darMedico(partida, J1, cartaId);

			Combate combate = partida.iniciarCombateNaval(J1, J2);
			declararCombate(partida, "ATIRAR", "ATIRAR");
			assertEquals(2, partida.tripulacaoAtual(J1), cartaId);
			declararCombate(partida, "FUGIR", "FUGIR");

			assertTrue(combate.encerrado(), cartaId);
			assertEquals(Combate.Desfecho.FUGA_DUPLA, combate.desfecho(), cartaId);
			assertEquals(3, partida.tripulacaoAtual(J1),
					cartaId + ": 2 sucessos recuperariam 2, mas o máximo do navio é 3");
			TestePericia teste = partida.testesPericia().stream()
					.filter(item -> J1.equals(item.jogadorId())
							&& MedicoDoNavio.CONTEXTO_POS_BATALHA.equals(item.contexto()))
					.findFirst().orElseThrow();
			assertEquals(Pericia.LIDERANCA, teste.pericia(), cartaId);
			assertEquals(2, teste.sucessos(), cartaId);
			assertTrue(partida.eventos().stream()
					.anyMatch(evento -> "ESPECIALISTA".equals(evento.acao())
							&& evento.detalhePublico().contains("Médico do navio")
							&& evento.detalhePublico().contains("recuperou 1 tripulação")
							&& evento.detalhePublico().contains("2/3 → 3/3")),
					cartaId + ": evento público do pós-batalha");
			assertTrue(partida.mensagensPrivadas().stream()
					.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
							&& mensagem.texto().contains("Médico do navio")
							&& mensagem.texto().contains("recuperou 1 tripulação")),
					cartaId + ": mensagem privada do pós-batalha");
			Partida.FeedbackEvento feedback = partida.feedbackPendentePara(J1);
			assertNotNull(feedback, cartaId);
			assertEquals("ESPECIALISTA_POS_BATALHA", feedback.tipo(), cartaId);
			assertEquals("LIDERANCA", feedback.pericia(), cartaId);
			assertNotNull(feedback.teste(), cartaId);
			assertEquals("Recuperou 1 tripulação(ões)", feedback.resultado(), cartaId);
			assertTrue(feedback.descricao().contains("Médico do navio"), cartaId);
			assertNull(partida.feedbackPendentePara(J2), cartaId);
			String privada = partida.visaoPrivadaPara(J1).paraJson().toString();
			assertTrue(privada.contains("feedbackEvento"), cartaId);
			assertTrue(privada.contains("ESPECIALISTA_POS_BATALHA"), cartaId);
			assertFalse(partida.visaoPrivadaPara(J2).paraJson().toString().contains("feedbackEvento"),
					cartaId + ": feedback é privado do jogador com o Médico");
			confirmarFeedback(partida, J1);
		}
	}

	@Test
	void semMedicoOuSemBatalhaNaoExecutaTesteNemRecuperacao() {
		Partida semMedico = FixtureFase11.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2, FaceDado.UM,
				FaceDado.SUCESSO_1, FaceDado.DOIS,
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES));
		FixtureFase11.definirNavios(semMedico, navio(4, 2, 3, 2, 4), navio(4, 4, 1, 1, 4));
		Combate combate = semMedico.iniciarCombateNaval(J1, J2);
		declararCombate(semMedico, "ATIRAR", "ATIRAR");
		declararCombate(semMedico, "FUGIR", "FUGIR");
		assertTrue(combate.encerrado());
		assertEquals(2, semMedico.tripulacaoAtual(J1));
		assertTrue(semMedico.testesPericia().stream()
				.noneMatch(teste -> MedicoDoNavio.CONTEXTO_POS_BATALHA.equals(teste.contexto())));
		assertTrue(semMedico.eventos().stream().noneMatch(evento -> "ESPECIALISTA".equals(evento.acao())));
		assertNull(semMedico.feedbackEventoPendente());

		Partida semBatalha = FixtureFase11.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		darMedico(semBatalha, J1, "CARTA-GLORIA-57");
		semBatalha.rodada();
		assertTrue(semBatalha.testesPericia().stream()
				.noneMatch(teste -> MedicoDoNavio.CONTEXTO_POS_BATALHA.equals(teste.contexto())));
		assertTrue(semBatalha.eventos().stream()
				.noneMatch(evento -> "ESPECIALISTA".equals(evento.acao())));
		assertNull(semBatalha.feedbackEventoPendente());
	}

	@Test
	void combateDeTripulacaoComMedicoTambemTestaERecupera() {
		Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(
				// J1: 1 sucesso contra 0 sucessos do adversário -> vence em 1 rodada
				FaceDado.SUCESSO_1, FaceDado.UM,
				// Liderança do Médico após o combate: 2 sucessos, mas só há 1 vaga (2/3)
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2));
		FixtureFase11.definirNavios(partida, navio(4, 2, 3, 2, 4), navio(4, 4, 1, 1, 4));
		definirTripulacaoAtual(partida, J1, 2);
		darMedico(partida, J1, "CARTA-GLORIA-57");

		Tripulacao tripulacao = partida.iniciarCombateTripulacao(J1, "GRUPO", 1, 0);

		assertTrue(tripulacao.encerrado());
		assertEquals(J1, tripulacao.vencedorId());
		assertEquals(3, partida.tripulacaoAtual(J1));
		assertTrue(partida.testesPericia().stream()
				.anyMatch(teste -> J1.equals(teste.jogadorId())
						&& MedicoDoNavio.CONTEXTO_POS_BATALHA.equals(teste.contexto())
						&& teste.pericia() == Pericia.LIDERANCA));
		Partida.FeedbackEvento feedback = partida.feedbackPendentePara(J1);
		assertNotNull(feedback);
		assertEquals("ESPECIALISTA_POS_BATALHA", feedback.tipo());
		assertTrue(feedback.resultado().contains("Recuperou 1"));
	}

	@Test
	void ataqueMercanteComMedicoTestaLiderancaERecuperaAteOMaximo() {
		Partida partida = FixtureFase09.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1),
				FixtureFase09.CargaTeste.simples(4), FixtureFase09.CargaTeste.simples(4),
				FixtureFase09.CargaTeste.simples(4));
		int maximo = partida.preparacao().navio(J1).tripulacao();
		int alvo = Math.max(0, maximo - 1);
		definirTripulacaoAtual(partida, J1, alvo);
		darMedico(partida, J1, "CARTA-GLORIA-57");
		partida.registrarMovimento(J1, "Z01", "");
		enviar(partida, J1, ObjetoJson.builder()
				.put("acao", Partida.ACAO_RASTREAR)
				.put("alvo", "MERCADOR-Z01")
				.build());

		int guarda = 0;
		while (partida.decisaoPendente() != null && guarda++ < 12) {
			Partida.DecisaoPendente decisao = partida.decisaoPendente();
			assertTrue(decisao.id().startsWith("MERCANTE_"), decisao.id());
			String opcao;
			if (decisao.id().startsWith("MERCANTE_ATAQUE")) {
				opcao = Partida.OPCAO_ATACAR_MERCANTE;
			} else if (decisao.opcoes().contains(Partida.OPCAO_PARAR)) {
				opcao = Partida.OPCAO_PARAR;
			} else if (decisao.opcoes().contains(Partida.OPCAO_NAO_USAR)) {
				opcao = Partida.OPCAO_NAO_USAR;
			} else {
				opcao = decisao.opcoes().get(0);
			}
			responder(partida, opcao);
		}

		assertEquals(maximo, partida.tripulacaoAtual(J1),
				"ataque mercante com Médico recupera 1 tripulação por sucesso até o máximo");
		TestePericia teste = partida.testesPericia().stream()
				.filter(item -> J1.equals(item.jogadorId())
						&& MedicoDoNavio.CONTEXTO_POS_BATALHA.equals(item.contexto()))
				.findFirst().orElseThrow();
		assertEquals(Pericia.LIDERANCA, teste.pericia());
		assertTrue(teste.sucessos() >= 1);
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "ESPECIALISTA".equals(evento.acao())
						&& evento.detalhePublico().contains("Médico do navio")
						&& evento.detalhePublico().contains("recuperou 1 tripulação")));
		Partida.FeedbackEvento feedback = partida.feedbackPendentePara(J1);
		assertNotNull(feedback);
		assertEquals("ESPECIALISTA_POS_BATALHA", feedback.tipo());
		assertEquals("LIDERANCA", feedback.pericia());
		assertTrue(feedback.resultado().contains("Recuperou 1"));
		confirmarFeedback(partida, J1);
	}

	@Test
	void eventoPragaComMedicoNaoAplicaImpactoNemBloqueiaPorto() {
		String praga = FixtureFase10.evento("EV-PRAGA", EfeitoCarta.PRAGA,
				"momento=\"DURANTE_TURNOS\"", FixtureFase10.parametro("fichas", "4"));
		Partida partida = FixtureFase10.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1), praga);
		darMedico(partida, J1, "CARTA-GLORIA-57");

		partida.rodada();

		assertEquals(0, partida.dano(J1, LocalImpacto.TRIPULACAO),
				"jogador com Médico não sofre o impacto da Praga");
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "EVENTO".equals(evento.acao())
						&& evento.detalhePublico().contains("Médico do navio")
						&& evento.detalhePublico().contains("imunidade")));
		Partida.FeedbackEvento feedback = partida.feedbackPendentePara(J1);
		assertNotNull(feedback, "imunidade da Praga aparece no feedback de evento");
		assertEquals("PRAGA", feedback.tipo());
		assertTrue(feedback.descricao().contains("Médico do navio"));
		assertTrue(feedback.resultado().contains("IMUNE"));
		assertNull(partida.feedbackPendentePara(J2));
		assertEquals(partida.visaoPublicaPara(J1).paraJson(), partida.visaoPublicaPara(J2).paraJson(),
				"visão pública permanece igual entre os jogadores");
		confirmarFeedback(partida, J1);

		assertTrue(enviar(partida, J1, ObjetoJson.builder().put("acao", Partida.ACAO_MOVER)
				.put("zona", "Z01").put("porto", "").build()).aplicado());
		assertTrue(enviar(partida, J1, ObjetoJson.builder().put("acao", Partida.ACAO_MOVER)
				.put("zona", "Z01").put("porto", "P01").build()).aplicado(),
				"imunidade à Praga permite entrar no porto bloqueado");
	}

	@Test
	void eventoPragaSemMedicoAplicaImpactoNormal() {
		String praga = FixtureFase10.evento("EV-PRAGA", EfeitoCarta.PRAGA,
				"momento=\"DURANTE_TURNOS\"", FixtureFase10.parametro("fichas", "4"));
		Partida partida = FixtureFase10.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1), praga);

		partida.rodada();

		assertEquals(1, partida.dano(J1, LocalImpacto.TRIPULACAO));
		assertNull(partida.feedbackEventoPendente());
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "EVENTO".equals(evento.acao())
						&& evento.detalhePublico().contains("Praga: impacto em tripulação")));
	}
}
