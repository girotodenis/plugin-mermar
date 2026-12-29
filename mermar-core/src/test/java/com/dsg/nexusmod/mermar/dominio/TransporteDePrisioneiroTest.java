package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.especialista.EfeitoMitigacaoImpactoEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.PrisioneiroLibertado;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.RegistroEspecialistas;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

class TransporteDePrisioneiroTest {

	private static final String J1 = "J1";

	private static void darEspecialista(Partida partida, String jogador) {
		Carta carta = PrisioneiroLibertado.cartaMissao();
		partida.acessoEfeitos().definirEspecialistas(jogador,
				List.of(new Especialista(jogador, carta, carta.detalhes())));
	}

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static void resolver(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertTrue(decisao.opcoes().contains(opcao), "opção indisponível: " + opcao + " em " + decisao.opcoes());
		assertTrue(enviar(partida, decisao.jogadorId(), ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build()).aplicado());
	}

	private static Partida partidaTripulacao(FaceDado... faces) {
		Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(faces));
		FixtureFase11.definirNavios(partida, FixtureFase11.navio(4, 2, 3, 2, 4),
				FixtureFase11.navio(4, 4, 2, 1, 4));
		return partida;
	}

	@Test
	void estrategiaRegistradaMitigaTripulacaoEmCombateDeTripulacaoEAtaqueMercante() {
		assertTrue(RegistroEspecialistas.PADRAO.contem(TipoEspecialista.PRISIONEIRO_LIBERTADO));
		EfeitoMitigacaoImpactoEspecialista mitigacao = RegistroEspecialistas.PADRAO
				.capacidade(TipoEspecialista.PRISIONEIRO_LIBERTADO,
						EfeitoMitigacaoImpactoEspecialista.class)
				.orElseThrow();
		assertEquals("Prisioneiro libertado", mitigacao.rotuloMitigacaoImpacto());
		assertTrue(mitigacao.podeMitigarImpactoEm(LocalImpacto.TRIPULACAO,
				ContextoUso.COMBATE_TRIPULACAO));
		assertTrue(mitigacao.podeMitigarImpactoEm(LocalImpacto.TRIPULACAO,
				ContextoUso.ATAQUE_MERCANTE));
		assertFalse(mitigacao.podeMitigarImpactoEm(LocalImpacto.TRIPULACAO,
				ContextoUso.COMBATE_NAVAL));
		assertFalse(mitigacao.podeMitigarImpactoEm(LocalImpacto.TRIPULACAO,
				ContextoUso.FORA_COMBATE));
		assertFalse(mitigacao.podeMitigarImpactoEm(LocalImpacto.CANHOES,
				ContextoUso.COMBATE_TRIPULACAO));
		assertEquals(TipoEspecialista.PRISIONEIRO_LIBERTADO, PrisioneiroLibertado.tipo());
		Carta carta = PrisioneiroLibertado.cartaMissao();
		assertTrue(carta.detalhes().possuiEfeitoConfirmado());
		assertEquals("Prisioneiro libertado", carta.detalhes().nome());
		assertTrue(new Especialista(J1, carta, carta.detalhes()).efeitoProvisorioAplicavel());
	}

	@Test
	void especialistaAnulaUmImpactoNaTripulacaoPorBatalhaERenovaNoCombateSeguinte() {
		// Combate 1 (2 rodadas): J1 (Liderança 2) e adversário (tripulação 2, Liderança 2)
		// têm 1 sucesso cada rodada; o primeiro impacto em J1 é mitigado, o segundo não.
		// Combate 2 (1 rodada): o uso é renovado e o único impacto é mitigado.
		Partida comEspecialista = partidaTripulacao(
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.SUCESSO_1, FaceDado.UM);
		darEspecialista(comEspecialista, J1);

		Tripulacao primeiro = comEspecialista.iniciarCombateTripulacao(J1, "GRUPO-1", 2, 2);

		assertTrue(primeiro.encerrado());
		assertEquals(J1, primeiro.vencedorId());
		assertEquals(2, comEspecialista.tripulacaoAtual(J1),
				"de 2 impactos, apenas 1 é mitigado no combate");
		assertTrue(comEspecialista.eventos().stream()
				.anyMatch(evento -> "COMBATE_ESPECIALISTA".equals(evento.acao())
						&& evento.detalhePublico().contains("Prisioneiro libertado")
						&& evento.detalhePublico().contains("1 impacto na tripulação cancelado")),
				"evento público do cancelamento");

		Tripulacao segundo = comEspecialista.iniciarCombateTripulacao(J1, "GRUPO-2", 1, 2);

		assertTrue(segundo.encerrado());
		assertEquals(J1, segundo.vencedorId());
		assertEquals(2, comEspecialista.tripulacaoAtual(J1),
				"o uso por batalha é renovado no combate seguinte");

		Partida semEspecialista = partidaTripulacao(
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.SUCESSO_1, FaceDado.UM);
		semEspecialista.iniciarCombateTripulacao(J1, "GRUPO-1", 2, 2);
		assertEquals(1, semEspecialista.tripulacaoAtual(J1),
				"sem o especialista os 2 impactos são aplicados");
	}

	@Test
	void especialistaAnulaUmImpactoNaTripulacaoNoAtaqueMercante() {
		Partida partida = FixtureFase09.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.DOIS, FaceDado.TRES),
				new FixtureFase09.CargaTeste(2, 0, 0, 0, 0, 1, 0),
				new FixtureFase09.CargaTeste(2, 0, 0, 0, 0, 1, 0),
				FixtureFase09.CargaTeste.simples(3));
		darEspecialista(partida, J1);

		iniciarAtaque(partida);

		Partida.DecisaoPendente janela = partida.decisaoPendente();
		assertNotNull(janela);
		assertTrue(janela.id().startsWith(Partida.DECISAO_MERCANTE_ESPECIALISTA_IMPACTO), janela.id());
		assertEquals(J1, janela.jogadorId());
		assertEquals(List.of(Partida.OPCAO_USAR_ESPECIALISTA_IMPACTO, Partida.OPCAO_NAO_USAR),
				janela.opcoes());
		assertTrue(janela.descricao().contains("Prisioneiro libertado"), janela.descricao());
		assertTrue(janela.descricao().contains("tripulação"), janela.descricao());
		assertTrue(janela.descricao().contains("1 uso por ataque mercante"), janela.descricao());

		resolver(partida, Partida.OPCAO_USAR_ESPECIALISTA_IMPACTO);

		assertEquals(1, partida.dano(J1, LocalImpacto.TRIPULACAO),
				"de 2 impactos na tripulação, 1 é cancelado uma única vez no ataque");
		assertNull(partida.decisaoPendente());
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "ESPECIALISTA".equals(evento.acao())
						&& evento.detalhePublico().contains("Prisioneiro libertado")
						&& evento.detalhePublico().contains("ataque mercante")),
				"evento público do uso no ataque mercante");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Prisioneiro libertado")
						&& mensagem.texto().contains("cancelado")),
				"mensagem privada do uso no ataque mercante");
	}

	@Test
	void ataqueMercanteSemImpactoEmTripulacaoNaoOfereceCancelamento() {
		Partida partida = FixtureFase09.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.DOIS, FaceDado.TRES),
				new FixtureFase09.CargaTeste(2, 0, 0, 0, 1, 0, 0),
				new FixtureFase09.CargaTeste(2, 0, 0, 0, 1, 0, 0),
				FixtureFase09.CargaTeste.simples(3));
		darEspecialista(partida, J1);

		iniciarAtaque(partida);

		assertNull(partida.decisaoPendente(), "sem impacto em TRIPULACAO a janela não abre");
		assertEquals(0, partida.dano(J1, LocalImpacto.TRIPULACAO));
		assertEquals(2, partida.dano(J1, LocalImpacto.MASTROS));
		assertTrue(partida.eventos().stream()
				.noneMatch(evento -> "ESPECIALISTA".equals(evento.acao())));
	}

	private static void iniciarAtaque(Partida partida) {
		partida.registrarMovimento(J1, "Z01", "");
		assertTrue(enviar(partida, J1, ObjetoJson.builder()
				.put("acao", Partida.ACAO_RASTREAR)
				.put("alvo", "MERCADOR-Z01")
				.build()).aplicado());
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);
	}
}
