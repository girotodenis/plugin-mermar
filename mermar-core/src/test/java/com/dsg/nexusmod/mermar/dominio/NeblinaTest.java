package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoInicioCombate;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.Neblina;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class NeblinaTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();

	private static Carta carta(String id) {
		return CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals(id)).findFirst().orElseThrow();
	}

	private static Navio navio(int rigidez, int carga, int tripulacao, int canhoes, int manobrabilidade) {
		return FixtureFase11.navio(rigidez, carga, tripulacao, canhoes, manobrabilidade);
	}

	private static Partida partidaCombate(Dado dado) {
		Partida partida = FixtureFase11.partida(dado);
		FixtureFase11.definirNavios(partida, navio(4, 2, 2, 3, 4), navio(4, 4, 2, 1, 4));
		return partida;
	}

	private static ObjetoJson rastrear(String alvo) {
		return ObjetoJson.builder().put("acao", Partida.ACAO_RASTREAR).put("alvo", alvo).build();
	}

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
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

	@Test
	void estrategiaDeclaraProtecaoDeInicioCombateEIconeLivreNoMercante() {
		assertEquals(EfeitoAtaqueMercante.TipoCancelamento.ICONE_LIVRE,
				Neblina.INSTANCIA.tipoCancelamento());
		assertTrue(Neblina.INSTANCIA.atuaEm(EfeitoInicioCombate.Momento.ANTES_PRIMEIRA_RODADA_NAVAL,
				ContextoUso.COMBATE_NAVAL));
		assertFalse(Neblina.INSTANCIA.atuaEm(EfeitoInicioCombate.Momento.ANTES_COMBATE_TRIPULACAO,
				ContextoUso.COMBATE_TRIPULACAO));
		assertTrue(Neblina.INSTANCIA.bloqueiaArmasLongoAlcance());
		assertTrue(Neblina.INSTANCIA.protecoes().contains(EfeitoInicioCombate.Protecao.ARMAS_LONGO_ALCANCE));
		assertTrue(Neblina.INSTANCIA.protecoes().contains(EfeitoInicioCombate.Protecao.ACAO_COMBATE));
		assertTrue(RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.NEBLINA, EfeitoInicioCombate.class).isPresent());
		assertTrue(RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.NEBLINA, EfeitoAtaqueMercante.class).isPresent());
	}

	@Test
	void neblinaNoInicioDoCombateBloqueiaArmasDeLongoAlcanceContraProtegidoELimpaAoFinal() {
		for (String cartaId : List.of("CARTA-GLORIA-12", "CARTA-GLORIA-36")) {
			Partida partida = partidaCombate(Dado.comSorteio(() -> FaceDado.UM));
			FixtureFase11.definirModificacoes(partida, J1, TipoModificacao.ARMAS_DE_LONGO_ALCANCE);
			Carta neblina = carta(cartaId);
			partida.preparacao().adicionarCartaGloria(J2, neblina);

			Combate combate = partida.iniciarCombateNaval(J1, J2);

			Partida.DecisaoPendente decisao = partida.decisaoPendente();
			assertNotNull(decisao, cartaId);
			assertTrue(decisao.id().startsWith("COMBATE_INICIO_GLORIA_"), decisao.id());
			assertEquals(J2, decisao.jogadorId());
			assertTrue(decisao.descricao().contains("Neblina"), decisao.descricao());
			assertTrue(decisao.opcoes().containsAll(List.of("ATIRAR", "ABORDAR", "FUGIR",
					Partida.OPCAO_NAO_USAR)));

			resolver(partida, "ATIRAR");

			assertFalse(partida.preparacao().cartasGloria(J2).contains(neblina),
					"a carta usada deve ser consumida");
			assertEquals(0, partida.dano(J2, LocalImpacto.CASCO));
			assertEquals(0, partida.dano(J2, LocalImpacto.MASTROS));
			assertTrue(partida.eventos().stream()
					.anyMatch(evento -> "COMBATE_MODIFICACAO".equals(evento.acao())
							&& evento.detalhePublico().contains("Neblina: proteção ativa")
							&& evento.detalhePublico().contains("bloqueadas")),
					"o bloqueio das armas de longo alcance deve ser registrado");
			String combateJson = partida.visaoPublicaPara(J1).paraJson()
					.getObject("combate").orElseThrow().toString();
			assertTrue(combateJson.contains("protecoesInicioCombate"));
			assertTrue(partida.mensagensPrivadas().stream()
					.anyMatch(mensagem -> J2.equals(mensagem.destinatarioId())
							&& mensagem.texto().contains("Neblina: proteção ativa")));
			assertNotNull(partida.decisaoPendente());
			assertEquals(J1, partida.decisaoPendente().jogadorId());

			// Encerra o combate com dupla fuga na rodada 2 para verificar a limpeza do estado.
			FixtureFase11.responder(partida, "ATIRAR");
			FixtureFase11.responder(partida, "ATIRAR");
			assertEquals(2, combate.rodada());
			FixtureFase11.responder(partida, "FUGIR");
			FixtureFase11.responder(partida, "FUGIR");

			assertTrue(combate.encerrado());
			assertNull(partida.decisaoPendente());
			String publicoDepois = partida.visaoPublicaPara(J1).paraJson()
					.getObject("combate").orElseThrow().toString();
			assertFalse(publicoDepois.contains("protecoesInicioCombate"),
					"a proteção deve ser limpa ao finalizar o combate");
		}
	}

	@Test
	void neblinaRecusadaMantemCartaEPermiteArmasDeLongoAlcance() {
		Partida partida = partidaCombate(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.DOIS, FaceDado.DOIS, FaceDado.DOIS));
		FixtureFase11.definirModificacoes(partida, J1, TipoModificacao.ARMAS_DE_LONGO_ALCANCE);
		Carta neblina = carta("CARTA-GLORIA-12");
		partida.preparacao().adicionarCartaGloria(J2, neblina);

		partida.iniciarCombateNaval(J1, J2);
		resolver(partida, Partida.OPCAO_NAO_USAR);

		assertTrue(partida.preparacao().cartasGloria(J2).contains(neblina));
		assertEquals(3, partida.dano(J2, LocalImpacto.MASTROS));
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "COMBATE_MODIFICACAO".equals(evento.acao())
						&& evento.detalhePublico().contains("Armas de longo alcance")));
		assertFalse(partida.visaoPublicaPara(J1).paraJson().getObject("combate").orElseThrow()
				.toString().contains("protecoesInicioCombate"));
	}

	@Test
	void neblinaNoAtaqueMercanteIgnoraQualquerIconeDisponivelEMarcaNoResumo() {
		for (String cartaId : List.of("CARTA-GLORIA-12", "CARTA-GLORIA-36")) {
			Partida partida = FixtureFase09.partida(Dado.comResultadosFixos(
					FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.DOIS, FaceDado.TRES),
					new FixtureFase09.CargaTeste(2, 2, 0, 0, 2, 0, 0),
					FixtureFase09.CargaTeste.simples(3), FixtureFase09.CargaTeste.simples(4));
			Carta neblina = carta(cartaId);
			partida.preparacao().adicionarCartaGloria(J1, neblina);
			partida.registrarMovimento(J1, "Z01", "");
			enviar(partida, J1, rastrear("MERCADOR-Z01"));
			resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);

			Partida.DecisaoPendente janela = partida.decisaoPendente();
			assertNotNull(janela, cartaId);
			assertTrue(janela.id().startsWith("MERCANTE_GLORIA_ICONES_"), janela.id());
			assertTrue(janela.opcoes().contains(cartaId + "@MASTROS"), cartaId);
			assertTrue(janela.opcoes().contains(cartaId + "@FUGA"), cartaId);
			assertFalse(janela.opcoes().contains(cartaId + "@CASCO"), cartaId);

			resolver(partida, cartaId + "@MASTROS");

			assertEquals(1, partida.dano(J1, LocalImpacto.MASTROS), cartaId);
			assertFalse(partida.preparacao().cartasGloria(J1).contains(neblina), cartaId);
			Partida.Evento evento = partida.eventos().stream()
					.filter(item -> "ATAQUE_MERCANTE".equals(item.acao()))
					.reduce((anterior, atual) -> atual).orElseThrow();
			assertTrue(evento.detalhePublico().contains("ícones ignorados: MASTROS"),
					evento.detalhePublico());
			assertTrue(partida.mensagensPrivadas().stream()
					.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
							&& mensagem.texto().contains("ícones ignorados: MASTROS")),
					"a mensagem privada deve registrar os ícones ignorados");
			assertTrue(partida.visaoPublicaPara(J1).paraJson().getObject("ataqueMercante").isEmpty(),
					"o ataque mercante deve ser limpo ao final");
			assertTrue(partida.visaoPrivadaPara(J1).paraJson().getObject("ataqueMercante").isEmpty());
		}
	}
}
