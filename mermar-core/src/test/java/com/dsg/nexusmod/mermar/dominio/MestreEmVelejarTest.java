package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.NumeroJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class MestreEmVelejarTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";

	private static Carta cartaOficial(String id) {
		return CatalogoXml.carregar().cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals(id)).findFirst().orElseThrow();
	}

	private static void darMestreEmVelejar(Partida partida, String jogador) {
		Carta carta = cartaOficial("CARTA-GLORIA-58");
		partida.acessoEfeitos().definirEspecialistas(jogador,
				List.of(new Especialista(jogador, carta, carta.detalhes())));
	}

	private static Partida partidaCombate(Navio j1, Navio j2, FaceDado... faces) {
		Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(faces));
		FixtureFase11.definirNavios(partida, j1, j2);
		return partida;
	}

	private static Navio navio(int rigidez, int carga, int tripulacao, int canhoes, int manobrabilidade) {
		return FixtureFase11.navio(rigidez, carga, tripulacao, canhoes, manobrabilidade);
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
					.map(indice -> new NumeroJson(BigDecimal.valueOf(indice)))
					.toArray(com.dsg.nexusmod.mermar.dominio.json.ValorJson[]::new)));
		}
		return partida.aplicarComando(decisao.jogadorId(), partida.ultimaSequencia(decisao.jogadorId()) + 1,
				comando.build());
	}

	@Test
	void combateNavalOfereceMestreEmVelejarERepeteApenasUmaVezPorBatalha() {
		Partida partida = partidaCombate(navio(4, 2, 2, 1, 4), navio(4, 4, 2, 1, 4),
				// Rodada 1: J1 3 dados (soma 4), J2 2 dados (soma 3) -> J1 vence por soma
				FaceDado.UM, FaceDado.DOIS, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				// Rerrolagem do Mestre em velejar: dado 0 de J1 vira sucesso
				FaceDado.SUCESSO_1,
				// Localização do impacto de J1 em J2: MASTROS
				FaceDado.DOIS,
				// Rodada 2: J2 obtém 1 sucesso e causa 1 impacto em J1
				FaceDado.UM, FaceDado.UM, FaceDado.UM,
				FaceDado.DOIS, FaceDado.SUCESSO_1,
				FaceDado.DOIS,
				// Rodada 3: nenhuma rolagem necessária antes da declaração
				FaceDado.UM, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.UM);
		darMestreEmVelejar(partida, J1);

		Combate combate = partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");

		Partida.DecisaoPendente janela = partida.decisaoPendente();
		assertNotNull(janela);
		assertTrue(janela.id().startsWith("COMBATE_GLORIA_NAVEGACAO_"), janela.id());
		assertTrue(janela.opcoes().contains("ESPECIALISTA@AGRESSOR"));
		assertTrue(janela.opcoes().contains("ESPECIALISTA@DEFENSOR"));
		assertTrue(responder(partida, "ESPECIALISTA@AGRESSOR", List.of()).aplicado());

		Partida.DecisaoPendente dados = partida.decisaoPendente();
		assertNotNull(dados);
		assertTrue(dados.id().startsWith("COMBATE_ESPECIALISTA_DADOS_AGRESSOR_"), dados.id());
		assertEquals(List.of(0, 1, 2), dados.dadosSelecionaveis());
		assertTrue(responder(partida, Partida.ACAO_USAR_CARTA_GLORIA, List.of(0)).aplicado());
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "COMBATE_ESPECIALISTA".equals(evento.acao())
						&& evento.detalhePublico().contains("Mestre em velejar")));

		assertEquals(2, combate.rodada());
		assertEquals(1, partida.dano(J2, LocalImpacto.MASTROS));
		assertEquals(0, partida.dano(J1, LocalImpacto.MASTROS));

		declarar(partida, "ATIRAR", "ATIRAR");
		Partida.DecisaoPendente depoisSegundaRodada = partida.decisaoPendente();
		assertNotNull(depoisSegundaRodada);
		assertTrue(depoisSegundaRodada.id().startsWith("COMBATE_DECLARACAO_"),
				"o Mestre em velejar não deve ser oferecido de novo na mesma batalha: "
						+ depoisSegundaRodada.id());
		assertEquals(3, combate.rodada());
		assertEquals(1, partida.dano(J1, LocalImpacto.MASTROS));
	}

	@Test
	void ataqueMercanteOfereceMestreEmVelejarERepeteDadosSelecionados() {
		Partida partida = FixtureFase09.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1),
				FixtureFase09.CargaTeste.simples(1), FixtureFase09.CargaTeste.simples(2),
				FixtureFase09.CargaTeste.simples(3));
		darMestreEmVelejar(partida, J1);
		partida.registrarMovimento(J1, "Z01", "");
		ObjetoJson rastrear = ObjetoJson.builder().put("acao", Partida.ACAO_RASTREAR)
				.put("alvo", "MERCADOR-Z01").build();
		partida.aplicarComando(J1, partida.ultimaSequencia(J1) + 1, rastrear);
		Partida.DecisaoPendente ataque = partida.decisaoPendente();
		assertNotNull(ataque);
		assertTrue(partida.aplicarComando(J1, partida.ultimaSequencia(J1) + 1,
				ObjetoJson.builder().put("acao", Partida.ACAO_RESOLVER_DECISAO)
						.put("decisaoId", ataque.id())
						.put("opcao", Partida.OPCAO_ATACAR_MERCANTE).build()).aplicado());

		Partida.DecisaoPendente janela = partida.decisaoPendente();
		assertNotNull(janela);
		assertTrue(janela.id().startsWith("MERCANTE_GLORIA_NAVEGACAO_"), janela.id());
		assertTrue(janela.opcoes().contains(Partida.OPCAO_ESPECIALISTA_NAVEGACAO));
		assertEquals(List.of(0, 1, 2), janela.dadosSelecionaveis());

		assertTrue(responder(partida, Partida.OPCAO_ESPECIALISTA_NAVEGACAO, List.of(0)).aplicado());
		Partida.DecisaoPendente proxima = partida.decisaoPendente();
		assertFalse(proxima != null && proxima.id().startsWith("MERCANTE_GLORIA_NAVEGACAO_"),
				"o Mestre em velejar não deve ser oferecido de novo no mesmo ataque");
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "ESPECIALISTA".equals(evento.acao())
						&& evento.detalhePublico().contains("Mestre em velejar")));
	}
}
