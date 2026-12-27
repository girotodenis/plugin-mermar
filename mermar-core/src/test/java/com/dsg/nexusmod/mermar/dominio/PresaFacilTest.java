package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMitigacaoAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.PresaFacil;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class PresaFacilTest {

	private static final String J1 = "J1";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();

	private static Carta carta(String id) {
		return CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals(id)).findFirst().orElseThrow();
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

	private static Dado dado(int dadosMitigacao, FaceDado... facesMitigacao) {
		List<FaceDado> faces = new ArrayList<>(List.of(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES));
		for (FaceDado face : facesMitigacao) {
			faces.add(face);
		}
		for (int i = 0; i < dadosMitigacao && facesMitigacao.length == 0; i++) {
			faces.add(FaceDado.SUCESSO_1);
		}
		return Dado.comResultadosFixos(faces.toArray(FaceDado[]::new));
	}

	private static void definirTotalRecompensas(Partida partida, int total) {
		int restante = total;
		for (Nacao nacao : List.of(Nacao.FRANCA, Nacao.ESPANHA, Nacao.HOLANDA)) {
			if (restante <= 0) {
				break;
			}
			int nivel = Math.min(Partida.LIMITE_RECOMPENSA_POR_NACAO, restante);
			partida.definirRecompensa(J1, nacao, nivel);
			restante -= nivel;
		}
	}

	private static Partida prepararPartida(Dado dado, FixtureFase09.CargaTeste... cargas) {
		Partida partida = FixtureFase09.partida(dado, cargas);
		partida.preparacao().substituirNavio(J1,
				new Navio("NAV-PRESA-FACIL", TipoNavio.ESCUNA, 5, 5, 5, 5, 4, false));
		return partida;
	}

	private static void iniciarAtaque(Partida partida) {
		partida.registrarMovimento(J1, "Z01", "");
		assertTrue(enviar(partida, J1, rastrear("MERCADOR-Z01")).aplicado());
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);
	}

	private static String opcaoDeIcones(Partida.DecisaoPendente decisao) {
		return decisao.opcoes().stream()
				.filter(opcao -> !Partida.OPCAO_NAO_USAR.equals(opcao))
				.findFirst().orElseThrow();
	}

	@Test
	void estrategiaDeclaraMitigacaoComLimiteDeCincoDados() {
		assertEquals(5, PresaFacil.INSTANCIA.limiteDados());
		assertEquals(0, PresaFacil.INSTANCIA.dadosMitigacao(-1));
		assertEquals(3, PresaFacil.INSTANCIA.dadosMitigacao(3));
		assertEquals(5, PresaFacil.INSTANCIA.dadosMitigacao(7));
		assertTrue(RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.PRESA_FACIL, EfeitoMitigacaoAtaqueMercante.class).isPresent());
		assertTrue(RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.PRESA_FACIL, EfeitoAtaqueMercante.class).isEmpty());
	}

	@Test
	void presaFacilRolaMinCincoPorRecompensaIgnoraUmImpactoPorSucesso() {
		for (int recompensas = 1; recompensas <= 7; recompensas++) {
			for (String cartaId : recompensas % 2 == 0
					? List.of("CARTA-GLORIA-20") : List.of("CARTA-GLORIA-16")) {
				int dadosEsperados = Math.min(5, recompensas);
				Partida partida = prepararPartida(dado(dadosEsperados),
						new FixtureFase09.CargaTeste(1, 0, 0, 0, 2, 0, 0),
						new FixtureFase09.CargaTeste(1, 0, 0, 0, 2, 0, 0),
						new FixtureFase09.CargaTeste(1, 0, 0, 0, 1, 0, 0));
				Carta presaFacil = carta(cartaId);
				partida.preparacao().adicionarCartaGloria(J1, presaFacil);
				definirTotalRecompensas(partida, recompensas);
				iniciarAtaque(partida);

				Partida.DecisaoPendente janela = partida.decisaoPendente();
				assertNotNull(janela, "recompensas " + recompensas + " carta " + cartaId);
				assertTrue(janela.id().startsWith(Partida.DECISAO_MERCANTE_MITIGACAO_GLORIA), janela.id());
				assertTrue(janela.descricao().contains(dadosEsperados + " dado(s)"), janela.descricao());
				assertTrue(janela.descricao().contains(dadosEsperados + " sucesso(s)"), janela.descricao());
				assertTrue(janela.opcoes().contains(Partida.OPCAO_NAO_USAR));
				String opcao = opcaoDeIcones(janela);
				assertTrue(opcao.startsWith(cartaId + "@"), opcao);
				int ignorados = Math.min(dadosEsperados, 5);
				assertEquals(ignorados, opcao.substring(opcao.indexOf('@') + 1).split(",").length, opcao);

				resolver(partida, opcao);

				assertEquals(5 - ignorados, partida.dano(J1, LocalImpacto.MASTROS),
						"recompensas " + recompensas + " carta " + cartaId);
				assertFalse(partida.preparacao().cartasGloria(J1).contains(presaFacil));
				assertNull(partida.decisaoPendente());
				assertTrue(partida.visaoPublicaPara(J1).paraJson().getObject("ataqueMercante").isEmpty());
				Partida.Evento evento = partida.eventos().stream()
						.filter(item -> "ATAQUE_MERCANTE".equals(item.acao()))
						.reduce((anterior, atual) -> atual).orElseThrow();
				assertTrue(evento.detalhePublico().contains("ícones ignorados: MASTROS"),
						evento.detalhePublico());
				assertTrue(partida.eventos().stream()
						.anyMatch(item -> "USAR_CARTA_GLORIA".equals(item.acao())
								&& item.detalhePublico().contains(dadosEsperados + " dado(s)")
								&& item.detalhePublico().contains(dadosEsperados + " sucesso(s)")
								&& item.detalhePublico().contains("Presa fácil")),
						"o evento público deve registrar rolagem e sucessos");
				assertTrue(partida.mensagensPrivadas().stream()
						.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
								&& mensagem.texto().contains(dadosEsperados + " dado(s) rolado(s)")
								&& mensagem.texto().contains("Presa fácil")),
						"a mensagem privada deve registrar a rolagem");
				assertTrue(partida.visaoPrivadaPara(J1).paraJson().toString()
						.contains("Presa fácil: " + dadosEsperados + " dado(s) rolado(s)"));
			}
		}
	}

	@Test
	void semRecompensasRolaZeroENaoConsomeCarta() {
		Partida partida = prepararPartida(dado(0),
				new FixtureFase09.CargaTeste(1, 0, 0, 0, 2, 0, 0),
				new FixtureFase09.CargaTeste(1, 0, 0, 0, 2, 0, 0),
				new FixtureFase09.CargaTeste(1, 0, 0, 0, 0, 0, 0));
		Carta presaFacil = carta("CARTA-GLORIA-16");
		partida.preparacao().adicionarCartaGloria(J1, presaFacil);
		iniciarAtaque(partida);

		assertNull(partida.decisaoPendente(), "sem recompensas a janela não abre");
		assertTrue(partida.preparacao().cartasGloria(J1).contains(presaFacil));
		assertEquals(4, partida.dano(J1, LocalImpacto.MASTROS));
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("0 dado(s) rolado(s)")
						&& mensagem.texto().contains("nenhum impacto ignorado")));
	}

	@Test
	void semSucessosIgnoraZeroENaoConsomeCarta() {
		Partida partida = prepararPartida(dado(2, FaceDado.UM, FaceDado.DOIS),
				new FixtureFase09.CargaTeste(1, 0, 0, 0, 2, 0, 0),
				new FixtureFase09.CargaTeste(1, 0, 0, 0, 2, 0, 0),
				new FixtureFase09.CargaTeste(1, 0, 0, 0, 0, 0, 0));
		Carta presaFacil = carta("CARTA-GLORIA-20");
		partida.preparacao().adicionarCartaGloria(J1, presaFacil);
		definirTotalRecompensas(partida, 2);
		iniciarAtaque(partida);

		assertNull(partida.decisaoPendente(), "sem sucessos a janela não abre");
		assertTrue(partida.preparacao().cartasGloria(J1).contains(presaFacil));
		assertEquals(4, partida.dano(J1, LocalImpacto.MASTROS));
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("2 dado(s) rolado(s)")
						&& mensagem.texto().contains("0 sucesso(s)")
						&& mensagem.texto().contains("nenhum impacto ignorado")));
		assertTrue(partida.eventos().stream()
				.noneMatch(item -> "USAR_CARTA_GLORIA".equals(item.acao())),
				"com 0 sucessos a carta não é usada");
	}

	@Test
	void usoComOutraCartaDaJanelaNaoCancelaOMesmoIconeDuasVezes() {
		for (String outraCartaId : List.of("CARTA-GLORIA-31", "CARTA-GLORIA-12")) {
			Partida partida = prepararPartida(dado(2),
					new FixtureFase09.CargaTeste(1, 0, 0, 0, 2, 0, 0),
					new FixtureFase09.CargaTeste(1, 0, 1, 0, 0, 0, 0),
					new FixtureFase09.CargaTeste(1, 0, 0, 0, 0, 0, 0));
			Carta presaFacil = carta("CARTA-GLORIA-16");
			Carta outra = carta(outraCartaId);
			partida.preparacao().adicionarCartaGloria(J1, presaFacil);
			partida.preparacao().adicionarCartaGloria(J1, outra);
			definirTotalRecompensas(partida, 2);
			iniciarAtaque(partida);

			Partida.DecisaoPendente janela = partida.decisaoPendente();
			assertNotNull(janela, outraCartaId);
			assertTrue(janela.id().startsWith(Partida.DECISAO_MERCANTE_MITIGACAO_GLORIA));
			String opcao = janela.opcoes().stream()
					.filter(item -> item.contains("@CASCO,MASTROS"))
					.findFirst().orElseThrow();
			resolver(partida, opcao);

			assertFalse(partida.preparacao().cartasGloria(J1).contains(presaFacil));
			assertTrue(partida.preparacao().cartasGloria(J1).contains(outra));
			ObjetoJson ataque = partida.visaoPublicaPara(J1).paraJson().getObject("ataqueMercante")
					.orElseThrow();
			ObjetoJson cancelados = ataque.getObject("impactosCancelados").orElseThrow();
			assertEquals(1, cancelados.getNumber("CASCO").orElseThrow().intValue());
			assertEquals(1, cancelados.getNumber("MASTROS").orElseThrow().intValue());

			Partida.DecisaoPendente icones = partida.decisaoPendente();
			assertNotNull(icones, outraCartaId);
			assertTrue(icones.id().startsWith("MERCANTE_GLORIA_ICONES_"));
			assertTrue(icones.opcoes().contains(outraCartaId + "@MASTROS"), icones.opcoes().toString());
			assertFalse(icones.opcoes().contains(outraCartaId + "@CASCO"), icones.opcoes().toString());
			assertTrue(icones.opcoes().stream().noneMatch(op -> op.startsWith("CARTA-GLORIA-16@")));

			resolver(partida, outraCartaId + "@MASTROS");

			assertEquals(0, partida.dano(J1, LocalImpacto.CASCO), outraCartaId);
			assertEquals(0, partida.dano(J1, LocalImpacto.MASTROS), outraCartaId);
			assertTrue(partida.preparacao().cartasGloria(J1).isEmpty(), outraCartaId);
			Partida.Evento evento = partida.eventos().stream()
					.filter(item -> "ATAQUE_MERCANTE".equals(item.acao()))
					.reduce((anterior, atual) -> atual).orElseThrow();
			assertTrue(evento.detalhePublico().contains("ícones ignorados: CASCO"), evento.detalhePublico());
			assertTrue(evento.detalhePublico().contains("MASTROS, MASTROS"), evento.detalhePublico());
		}
	}
}
