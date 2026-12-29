package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoCombate;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.ImunidadeEfeitoEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.RerrolarCombateDeTripulacao;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.NumeroJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class RerrolarCombateDeTripulacaoTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();
	private static final List<String> COPIAS = List.of("CARTA-GLORIA-17", "CARTA-GLORIA-18",
			"CARTA-GLORIA-21");

	private static Carta carta(String id) {
		return CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals(id)).findFirst().orElseThrow();
	}

	private static Dado dadoFixo(FaceDado... faces) {
		int[] indice = {0};
		return Dado.comSorteio(() -> indice[0] < faces.length ? faces[indice[0]++] : FaceDado.UM);
	}

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static Partida.ResultadoComando responder(Partida partida, String opcao, List<Integer> dados) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertTrue(decisao.opcoes().contains(opcao), "opção indisponível: " + opcao);
		ObjetoJson.Builder comando = ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao);
		if (dados != null && !dados.isEmpty()) {
			comando.put("dados", ListaJson.of(dados.stream()
					.map(indice -> (ValorJson) new NumeroJson(BigDecimal.valueOf(indice)))
					.toArray(ValorJson[]::new)));
		}
		Partida.ResultadoComando resultado = enviar(partida, decisao.jogadorId(), comando.build());
		assertTrue(resultado.aplicado(), "comando não aplicado");
		return resultado;
	}

	private static Partida partidaTripulacao(Dado dado, String cartaId) {
		Partida partida = FixtureFase11.partida(dado);
		FixtureFase11.definirNavios(partida,
				FixtureFase11.navio(4, 2, 1, 1, 4),
				FixtureFase11.navio(4, 2, 1, 1, 4));
		partida.preparacao().adicionarCartaGloria(J1, carta(cartaId));
		return partida;
	}

	private static Partida partidaMercante(String cartaId, FixtureFase09.CargaTeste... cargas) {
		Partida partida = FixtureFase09.partida(dadoFixo(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES), cargas);
		partida.preparacao().substituirNavio(J1,
				new Navio("NAV-TRIP", TipoNavio.ESCUNA, 5, 5, 5, 5, 4, false));
		partida.preparacao().adicionarCartaGloria(J1, carta(cartaId));
		return partida;
	}

	private static void resolver(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertTrue(decisao.opcoes().contains(opcao), "opção indisponível: " + opcao);
		assertTrue(enviar(partida, decisao.jogadorId(), ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build()).aplicado());
	}

	private static void iniciarAtaque(Partida partida) {
		partida.registrarMovimento(J1, "Z01", "");
		assertTrue(enviar(partida, J1, ObjetoJson.builder()
				.put("acao", Partida.ACAO_RASTREAR).put("alvo", "MERCADOR-Z01").build()).aplicado());
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);
	}

	@Test
	void estrategiaDeclaraCapacidadesDeCombateEAtaqueMercanteRestritoATripulacao() {
		assertEquals(EfeitoAtaqueMercante.TipoCancelamento.IMPACTO,
				RerrolarCombateDeTripulacao.INSTANCIA.tipoCancelamento());
		assertTrue(RerrolarCombateDeTripulacao.INSTANCIA.podeCancelarImpactoEm(LocalImpacto.TRIPULACAO));
		assertFalse(RerrolarCombateDeTripulacao.INSTANCIA.podeCancelarImpactoEm(LocalImpacto.CASCO));
		assertFalse(RerrolarCombateDeTripulacao.INSTANCIA.podeCancelarImpactoEm(LocalImpacto.MASTROS));
		assertFalse(RerrolarCombateDeTripulacao.INSTANCIA.podeCancelarImpactoEm(LocalImpacto.CANHOES));
		assertFalse(RerrolarCombateDeTripulacao.INSTANCIA.podeCancelarImpactoEm(LocalImpacto.CARGA));
		assertTrue(RerrolarCombateDeTripulacao.INSTANCIA.podeRerrolarEm(ContextoUso.COMBATE_TRIPULACAO));
		assertFalse(RerrolarCombateDeTripulacao.INSTANCIA.podeRerrolarEm(ContextoUso.COMBATE_NAVAL));
		assertFalse(RerrolarCombateDeTripulacao.INSTANCIA.podeRerrolarEm(ContextoUso.ATAQUE_MERCANTE));
		assertFalse(RerrolarCombateDeTripulacao.INSTANCIA.repeteTodoOTeste());
		assertTrue(RerrolarCombateDeTripulacao.INSTANCIA.permiteForcarOponente());
		assertTrue(RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.RERROLAR_COMBATE_DE_TRIPULACAO, EfeitoCombate.class).isPresent());
		assertTrue(RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.RERROLAR_COMBATE_DE_TRIPULACAO, EfeitoAtaqueMercante.class).isPresent());
	}

	@Test
	void imunidadeDoMestreDasArmasEstaPreparadaParaBloquearForcarOponente() {
		ImunidadeEfeitoEspecialista mestreDasArmasSimulado = () -> Set
				.of(EfeitoCarta.RERROLAR_COMBATE_DE_TRIPULACAO);
		assertTrue(ImunidadeEfeitoEspecialista.algumaImuneA(List.of(mestreDasArmasSimulado),
				EfeitoCarta.RERROLAR_COMBATE_DE_TRIPULACAO));
		assertFalse(ImunidadeEfeitoEspecialista.algumaImuneA(List.of(mestreDasArmasSimulado),
				EfeitoCarta.RERROLAR_CANHAO));
		assertFalse(ImunidadeEfeitoEspecialista.algumaImuneA(List.of(),
				EfeitoCarta.RERROLAR_COMBATE_DE_TRIPULACAO));
	}

	@Test
	void tripulacaoPermiteRepetirProprioTesteAlterandoSucessosEConsomeCarta() {
		for (String cartaId : COPIAS) {
			// J1: 0 sucesso; J2: 1 sucesso -> sem a carta J2 venceria.
			// Rerrolagem dos 2 dados de J1 vira 2 sucessos -> J1 vence o desempate.
			Partida partida = partidaTripulacao(dadoFixo(
					FaceDado.UM, FaceDado.UM,
					FaceDado.SUCESSO_1, FaceDado.DOIS,
					FaceDado.SUCESSO_1, FaceDado.SUCESSO_1), cartaId);

			Tripulacao tripulacao = partida.iniciarCombateTripulacaoEntreJogadores(J1, J2);

			assertFalse(tripulacao.encerrado(), "o combate pausa para a janela da carta: " + cartaId);
			Partida.DecisaoPendente janela = partida.decisaoPendente();
			assertNotNull(janela, cartaId);
			assertTrue(janela.id().startsWith(Partida.DECISAO_COMBATE_TRIPULACAO_GLORIA), janela.id());
			assertEquals(J1, janela.jogadorId());
			assertTrue(janela.opcoes().contains(cartaId + "@PROPRIO"), janela.opcoes().toString());
			assertTrue(janela.opcoes().contains(cartaId + "@OPONENTE"), janela.opcoes().toString());
			assertTrue(janela.opcoes().contains(Partida.OPCAO_NAO_USAR), janela.opcoes().toString());
			assertTrue(janela.descricao().contains("Rerrolar combate de tripulação"), janela.descricao());

			responder(partida, cartaId + "@PROPRIO", List.of());

			Partida.DecisaoPendente dados = partida.decisaoPendente();
			assertNotNull(dados, cartaId);
			assertTrue(dados.id().startsWith(
					Partida.DECISAO_COMBATE_TRIPULACAO_GLORIA_DADOS + "PROPRIO_"), dados.id());
			assertEquals(List.of(0, 1), dados.dadosSelecionaveis());
			assertTrue(dados.descricao().contains("Rerrolar combate de tripulação"), dados.descricao());
			assertTrue(dados.descricao().contains("J1"), dados.descricao());

			responder(partida, Partida.ACAO_USAR_CARTA_GLORIA, List.of(0, 1));

			assertNull(partida.decisaoPendente(), cartaId);
			Tripulacao finalizada = partida.combatesTripulacao()
					.get(partida.combatesTripulacao().size() - 1);
			assertTrue(finalizada.encerrado(), cartaId);
			assertEquals(Tripulacao.Desfecho.VITORIA_PRIMEIRO, finalizada.desfecho(), cartaId);
			assertEquals(J1, finalizada.vencedorId(), cartaId);
			assertEquals(2, finalizada.rodadas().get(0).testePrimeiro().sucessos(), cartaId);
			assertEquals(1, finalizada.rodadas().get(0).testeSegundo().sucessos(), cartaId);
			assertEquals(List.of(1, 1), finalizada.rodadas().get(0).testePrimeiro().rolagem().dados()
					.stream().map(face -> face.sucesso() ? 1 : 0).toList(), cartaId);
			assertTrue(partida.tripulacaoCombateAtual().isEmpty(), cartaId);
			assertEquals(ContextoUso.FORA_COMBATE, partida.contextoUso(), cartaId);

			assertFalse(partida.preparacao().cartasGloria(J1).stream()
					.anyMatch(item -> item.id().equals(cartaId)), "carta consumida: " + cartaId);
			assertTrue(partida.preparacao().cartasGloriaNoDescarte() >= 1,
					"carta descartada: " + cartaId);

			assertTrue(partida.testesPericia().stream()
					.anyMatch(teste -> Partida.CONTEXTO_COMBATE_TRIPULACAO.equals(teste.contexto())
							&& J1.equals(teste.jogadorId()) && teste.sucessos() == 2),
					"novo teste de Liderança registrado: " + cartaId);
			assertTrue(partida.eventos().stream()
					.anyMatch(evento -> "COMBATE_TRIPULACAO_RERROLAGEM".equals(evento.acao())
							&& evento.detalhePublico().contains("Rerrolar combate de tripulação")
							&& evento.detalhePublico().contains("dados 1, 2")
							&& evento.detalhePublico().contains("2 dado(s) repetido(s)")
							&& evento.detalhePublico().contains("0→2")
							&& evento.detalhePublico().contains("rolagem [")),
					"evento registra alvo, dados e rolagem: " + cartaId);
			assertTrue(partida.mensagensPrivadas().stream()
					.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
							&& mensagem.texto().contains("Rerrolar combate de tripulação")
							&& mensagem.texto().contains("dados 1, 2")
							&& mensagem.texto().contains("2 dado(s) repetido(s)")
							&& mensagem.texto().contains("0→2")
							&& mensagem.texto().contains("rolagem [")),
					"mensagem privada registra a rerrolagem: " + cartaId);
			assertTrue(partida.visaoPrivadaPara(J1).paraJson().toString()
					.contains("Rerrolar combate de tripulação: repetiu o próprio teste de Liderança"),
					"resolução de glória registra o alvo: " + cartaId);
		}
	}

	@Test
	void tripulacaoPermiteRepetirSubconjuntoDosDadosDoOponente() {
		// Sem rerrolagem: J1 e J2 com 1 sucesso e soma 1 -> empate sem vencedor.
		// Rerrolar 1 dado de J2 (SUCESSO_1 -> UM) zera J2; J1 vence por sucessos.
		Partida partida = partidaTripulacao(dadoFixo(
				FaceDado.UM, FaceDado.SUCESSO_1,
				FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.UM), "CARTA-GLORIA-17");

		partida.iniciarCombateTripulacaoEntreJogadores(J1, J2);
		responder(partida, "CARTA-GLORIA-17@OPONENTE", List.of());

		Partida.DecisaoPendente dados = partida.decisaoPendente();
		assertNotNull(dados);
		assertTrue(dados.id().startsWith(
				Partida.DECISAO_COMBATE_TRIPULACAO_GLORIA_DADOS + "OPONENTE_"), dados.id());
		assertEquals(List.of(0, 1), dados.dadosSelecionaveis());
		assertTrue(dados.descricao().contains("J2"), dados.descricao());

		responder(partida, Partida.ACAO_USAR_CARTA_GLORIA, List.of(0));

		Tripulacao finalizada = partida.combatesTripulacao()
				.get(partida.combatesTripulacao().size() - 1);
		assertEquals(Tripulacao.Desfecho.VITORIA_PRIMEIRO, finalizada.desfecho());
		assertEquals(J1, finalizada.vencedorId());
		assertEquals(0, finalizada.rodadas().get(0).testeSegundo().sucessos(),
				"apenas o dado selecionado foi repetido");
		assertEquals(1, finalizada.rodadas().get(0).testePrimeiro().sucessos());
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "COMBATE_TRIPULACAO_RERROLAGEM".equals(evento.acao())
						&& evento.detalhePublico().contains("teste de Liderança de J2")
						&& evento.detalhePublico().contains("1 dado(s) repetido(s)")
						&& evento.detalhePublico().contains("1→0")));
	}

	@Test
	void tripulacaoSemUsarCartaMantemResultadoECartaNaMao() {
		Partida partida = partidaTripulacao(dadoFixo(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.UM, FaceDado.UM), "CARTA-GLORIA-18");

		partida.iniciarCombateTripulacaoEntreJogadores(J1, J2);
		responder(partida, Partida.OPCAO_NAO_USAR, List.of());

		assertNull(partida.decisaoPendente());
		Tripulacao finalizada = partida.combatesTripulacao()
				.get(partida.combatesTripulacao().size() - 1);
		assertEquals(Tripulacao.Desfecho.VITORIA_PRIMEIRO, finalizada.desfecho());
		assertEquals(J1, finalizada.vencedorId());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(item -> item.id().equals("CARTA-GLORIA-18")));
		assertTrue(partida.eventos().stream()
				.noneMatch(evento -> "COMBATE_TRIPULACAO_RERROLAGEM".equals(evento.acao())));
	}

	@Test
	void ataqueMercanteCancelaUmImpactoDeTripulacaoPorUsoEConsomeCarta() {
		for (String cartaId : COPIAS) {
			Partida partida = partidaMercante(cartaId,
					new FixtureFase09.CargaTeste(1, 0, 0, 0, 1, 2, 0),
					new FixtureFase09.CargaTeste(1, 0, 0, 0, 0, 1, 0),
					new FixtureFase09.CargaTeste(1, 0, 0, 0, 0, 0, 0));
			iniciarAtaque(partida);

			Partida.DecisaoPendente janela = partida.decisaoPendente();
			assertNotNull(janela, cartaId);
			assertTrue(janela.id().startsWith("MERCANTE_GLORIA_ICONES_"), janela.id());
			assertTrue(janela.opcoes().contains(cartaId + "@TRIPULACAO"), janela.opcoes().toString());
			assertFalse(janela.opcoes().contains(cartaId + "@MASTROS"), janela.opcoes().toString());
			assertFalse(janela.opcoes().contains(cartaId + "@CASCO"), janela.opcoes().toString());
			assertTrue(janela.opcoes().contains(Partida.OPCAO_NAO_USAR), janela.opcoes().toString());
			assertTrue(janela.descricao().contains("Rerrolar combate de tripulação"), janela.descricao());

			responder(partida, cartaId + "@TRIPULACAO", List.of());

			assertNull(partida.decisaoPendente(), cartaId);
			assertEquals(2, partida.dano(J1, LocalImpacto.TRIPULACAO), cartaId + ": 3 - 1 cancelado");
			assertEquals(1, partida.dano(J1, LocalImpacto.MASTROS), cartaId + ": outro local intacto");
			assertFalse(partida.preparacao().cartasGloria(J1).stream()
					.anyMatch(item -> item.id().equals(cartaId)), "carta consumida: " + cartaId);
			assertTrue(partida.eventos().stream()
					.anyMatch(evento -> "USAR_CARTA_GLORIA".equals(evento.acao())
							&& evento.detalhePublico().contains("Rerrolar combate de tripulação")
							&& evento.detalhePublico().contains("Tripulação")),
					"resolução registra o cancelamento com nome legível: " + cartaId);
			assertTrue(partida.eventos().stream()
					.anyMatch(evento -> "ATAQUE_MERCANTE".equals(evento.acao())
							&& evento.detalhePublico().contains("ícones ignorados: TRIPULACAO")),
					cartaId);
			assertTrue(partida.mensagensPrivadas().stream()
					.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
							&& mensagem.texto().contains("Rerrolar combate de tripulação")
							&& mensagem.texto().contains("Tripulação cancelado")),
					"mensagem privada registra o cancelamento: " + cartaId);
		}
	}

	@Test
	void ataqueMercanteSemImpactoDeTripulacaoNaoOfereceJanelaNemConsomeCarta() {
		Partida partida = partidaMercante("CARTA-GLORIA-17",
				new FixtureFase09.CargaTeste(1, 0, 0, 0, 2, 0, 0),
				new FixtureFase09.CargaTeste(1, 0, 0, 0, 0, 0, 0),
				new FixtureFase09.CargaTeste(1, 0, 0, 0, 0, 0, 0));
		iniciarAtaque(partida);

		assertTrue(partida.decisaoPendente() == null
				|| !partida.decisaoPendente().id().startsWith("MERCANTE_GLORIA_ICONES_"),
				"sem impacto de tripulação a janela não é aberta");
		assertEquals(0, partida.dano(J1, LocalImpacto.TRIPULACAO));
		assertEquals(2, partida.dano(J1, LocalImpacto.MASTROS));
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(item -> item.id().equals("CARTA-GLORIA-17")));
	}

	private static void declarar(Partida partida, String opcaoJ1, String opcaoJ2) {
		Partida.DecisaoPendente primeira = partida.decisaoPendente();
		assertNotNull(primeira);
		assertEquals(J1, primeira.jogadorId());
		FixtureFase11.responder(partida, opcaoJ1);
		Partida.DecisaoPendente segunda = partida.decisaoPendente();
		assertNotNull(segunda);
		assertEquals(J2, segunda.jogadorId());
		FixtureFase11.responder(partida, opcaoJ2);
	}

	@Test
	void abordagemOfereceRerrolarLiderancaEEncerraCombateNavalComoVitoriaDeTripulacao() {
		Partida partida = FixtureFase11.partida(dadoFixo(
				// Rodada 1: J1 vence a navegação e atira (localização DOIS)
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.DOIS,
				// Rodada 2: J1 vence a navegação escolhendo abordar
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				// Combate de tripulação: J1 0 sucesso x J2 1 sucesso
				FaceDado.UM, FaceDado.UM,
				FaceDado.SUCESSO_1, FaceDado.DOIS,
				// Rerrolagem dos 2 dados de J1: 2 sucessos
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1));
		FixtureFase11.definirNavios(partida,
				FixtureFase11.navio(4, 2, 1, 1, 4),
				FixtureFase11.navio(4, 4, 1, 1, 4));
		partida.preparacao().adicionarCartaGloria(J1, carta("CARTA-GLORIA-17"));

		Combate combate = partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");
		declarar(partida, "ABORDAR", "ATIRAR");

		Partida.DecisaoPendente janela = partida.decisaoPendente();
		assertNotNull(janela, "abordagem pausa para a janela da carta");
		assertTrue(janela.id().startsWith(Partida.DECISAO_COMBATE_TRIPULACAO_GLORIA), janela.id());
		assertEquals(J1, janela.jogadorId());
		assertTrue(janela.opcoes().contains("CARTA-GLORIA-17@PROPRIO"), janela.opcoes().toString());
		assertFalse(combate.encerrado(), "o combate naval aguarda o fim do combate de tripulação");

		responder(partida, "CARTA-GLORIA-17@PROPRIO", List.of());
		responder(partida, Partida.ACAO_USAR_CARTA_GLORIA, List.of(0, 1));

		assertTrue(combate.encerrado());
		assertEquals(Combate.Desfecho.VITORIA_TRIPULACAO, combate.desfecho());
		assertEquals(J1, combate.vencedorId());
		assertNull(partida.decisaoPendente());
		assertTrue(partida.tripulacaoCombateAtual().isEmpty());
		assertFalse(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(item -> item.id().equals("CARTA-GLORIA-17")));
		assertEquals(1, partida.combatesTripulacao().size());
		assertEquals(Tripulacao.Desfecho.VITORIA_PRIMEIRO,
				partida.combatesTripulacao().get(0).desfecho());
	}
}
