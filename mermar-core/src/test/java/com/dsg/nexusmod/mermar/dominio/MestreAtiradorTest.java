package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.especialista.EfeitoMitigacaoImpactoEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.ImunidadeEfeitoEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.MestreAtirador;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.RegistroEspecialistas;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class MestreAtiradorTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();
	private static final List<String> CARTAS_65_66 = List.of("CARTA-GLORIA-65", "CARTA-GLORIA-66");

	private static Carta carta(String id) {
		return CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals(id)).findFirst().orElseThrow();
	}

	private static Navio navio(int rigidez, int carga, int tripulacao, int canhoes, int manobrabilidade) {
		return FixtureFase11.navio(rigidez, carga, tripulacao, canhoes, manobrabilidade);
	}

	private static Partida partidaCombate(Navio j1, Navio j2, FaceDado... faces) {
		Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(faces));
		FixtureFase11.definirNavios(partida, j1, j2);
		return partida;
	}

	private static void darMestreAtirador(Partida partida, String jogador, String cartaId) {
		Carta carta = carta(cartaId);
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

	private static void declarar(Partida partida, String opcaoJ1, String opcaoJ2) {
		assertNotNull(partida.decisaoPendente());
		assertEquals(J1, partida.decisaoPendente().jogadorId());
		FixtureFase11.responder(partida, opcaoJ1);
		assertNotNull(partida.decisaoPendente());
		assertEquals(J2, partida.decisaoPendente().jogadorId());
		FixtureFase11.responder(partida, opcaoJ2);
	}

	@Test
	void estrategiaRegistradaDeclaraMitigacaoEmCanhoesEImunidades() {
		assertTrue(RegistroEspecialistas.PADRAO.contem(TipoEspecialista.MESTRE_ATIRADOR));
		EfeitoMitigacaoImpactoEspecialista mitigacao = RegistroEspecialistas.PADRAO
				.capacidade(TipoEspecialista.MESTRE_ATIRADOR, EfeitoMitigacaoImpactoEspecialista.class)
				.orElseThrow();
		ImunidadeEfeitoEspecialista imunidade = RegistroEspecialistas.PADRAO
				.capacidade(TipoEspecialista.MESTRE_ATIRADOR, ImunidadeEfeitoEspecialista.class)
				.orElseThrow();
		assertEquals(Set.of(EfeitoCarta.RERROLAR_CANHAO, EfeitoCarta.TIRO_FROUXO),
				imunidade.efeitosImunizados());
		assertEquals("Mestre atirador", imunidade.rotuloImunidade());
		assertEquals("Mestre atirador", mitigacao.rotuloMitigacaoImpacto());
		assertTrue(mitigacao.podeMitigarImpactoEm(LocalImpacto.CANHOES, ContextoUso.COMBATE_NAVAL));
		assertTrue(mitigacao.podeMitigarImpactoEm(LocalImpacto.CANHOES, ContextoUso.ATAQUE_MERCANTE));
		assertFalse(mitigacao.podeMitigarImpactoEm(LocalImpacto.MASTROS, ContextoUso.COMBATE_NAVAL));
		assertFalse(mitigacao.podeMitigarImpactoEm(LocalImpacto.CANHOES, ContextoUso.FORA_COMBATE));
		assertEquals(TipoEspecialista.MESTRE_ATIRADOR, MestreAtirador.tipo());
		for (String id : CARTAS_65_66) {
			assertEquals(TipoEspecialista.MESTRE_ATIRADOR, carta(id).detalhes().especialista(), id);
		}
	}

	@Test
	void impactoEmCanhoesCancelaUmaVezPorBatalhaESegundoImpactoNaoCancela() {
		for (String cartaId : CARTAS_65_66) {
			Partida partida = partidaCombate(
					navio(4, 2, 2, 2, 4), navio(4, 4, 2, 1, 4),
					// J1 (3 dados): 1 sucesso; J2 (2 dados): 0 sucessos -> J1 vence e causa 2 impactos
					FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
					FaceDado.UM, FaceDado.DOIS,
					// Localizações: CANHOES, CANHOES
					FaceDado.QUATRO, FaceDado.QUATRO);
			darMestreAtirador(partida, J2, cartaId);

			partida.iniciarCombateNaval(J1, J2);
			declarar(partida, "ATIRAR", "ATIRAR");

			Partida.DecisaoPendente decisao = partida.decisaoPendente();
			assertNotNull(decisao, cartaId);
			assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_ESPECIALISTA_IMPACTO), decisao.id());
			assertEquals(J2, decisao.jogadorId());
			assertEquals(List.of(Partida.OPCAO_USAR_ESPECIALISTA_IMPACTO, Partida.OPCAO_NAO_USAR),
					decisao.opcoes());
			assertTrue(decisao.descricao().contains("Mestre atirador"), decisao.descricao());
			assertTrue(decisao.descricao().contains("1 uso por batalha"), decisao.descricao());
			assertTrue(decisao.descricao().contains("uso restante: 1"), decisao.descricao());
			assertTrue(decisao.descricao().contains("imune a Rerrolar canhão e Tiro frouxo"),
					decisao.descricao());
			assertTrue(decisao.descricao().contains("Canhões"), decisao.descricao());
			assertTrue(decisao.descricao().contains(J1), decisao.descricao());
			assertTrue(decisao.descricao().contains(J2), decisao.descricao());
			String publica = partida.visaoPublicaPara(J1).paraJson().toString();
			assertFalse(publica.contains("uso restante: 1"),
					cartaId + ": descrição da decisão é privada do alvo");
			assertFalse(publica.contains("cancelar o impacto"),
					cartaId + ": decisão não expõe opções ao oponente");
			assertTrue(partida.visaoPrivadaPara(J2).paraJson().toString().contains("uso restante: 1"),
					cartaId + ": visão privada do alvo traz a decisão");

			resolver(partida, Partida.OPCAO_USAR_ESPECIALISTA_IMPACTO);

			assertEquals(1, partida.dano(J2, LocalImpacto.CANHOES),
					cartaId + ": primeiro impacto cancelado, segundo aplicado");
			List<Partida.ImpactoCombate> impactos = partida.impactosCombateAtual();
			assertEquals(2, impactos.size(), cartaId);
			assertTrue(impactos.get(0).anulado(), cartaId + ": primeiro impacto anulado");
			assertEquals(LocalImpacto.CANHOES, impactos.get(1).localFinal(), cartaId);
			assertFalse(impactos.get(1).anulado(), cartaId);
			assertNotNull(partida.decisaoPendente(), cartaId);
			assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
					cartaId + ": o segundo impacto não oferece novo cancelamento: "
							+ partida.decisaoPendente().id());
			assertEquals(1, partida.eventos().stream()
					.filter(evento -> "COMBATE_ESPECIALISTA".equals(evento.acao())).count(), cartaId);
			assertTrue(partida.eventos().stream()
					.anyMatch(evento -> "COMBATE_ESPECIALISTA".equals(evento.acao())
							&& evento.detalhePublico().contains("Mestre atirador")
							&& evento.detalhePublico().contains("cancelado")),
					cartaId + ": evento público do uso");
			assertTrue(partida.eventos().stream()
					.anyMatch(evento -> "COMBATE_IMPACTO".equals(evento.acao())
							&& evento.detalhePublico().contains("cancelado por Mestre atirador")
							&& evento.detalhePublico().contains("CANHOES")),
					cartaId + ": evento público do impacto cancelado");
			assertTrue(partida.mensagensPrivadas().stream()
					.anyMatch(mensagem -> J2.equals(mensagem.destinatarioId())
							&& mensagem.texto().contains("Mestre atirador")
							&& mensagem.texto().contains("cancelado")),
					cartaId + ": mensagem privada do uso");
		}
	}

	@Test
	void recusarCancelamentoMantemImpactoEMantemUsoParaOProximoImpacto() {
		Partida partida = partidaCombate(
				navio(4, 2, 2, 2, 4), navio(4, 4, 2, 1, 4),
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.QUATRO, FaceDado.QUATRO);
		darMestreAtirador(partida, J2, "CARTA-GLORIA-65");

		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");

		assertTrue(partida.decisaoPendente().id().startsWith(Partida.DECISAO_COMBATE_ESPECIALISTA_IMPACTO));
		resolver(partida, Partida.OPCAO_NAO_USAR);

		assertEquals(1, partida.dano(J2, LocalImpacto.CANHOES), "recusar aplica o primeiro impacto");
		Partida.DecisaoPendente segundo = partida.decisaoPendente();
		assertNotNull(segundo);
		assertTrue(segundo.id().startsWith(Partida.DECISAO_COMBATE_ESPECIALISTA_IMPACTO),
				"recusar não consome o uso por batalha: " + segundo.id());

		resolver(partida, Partida.OPCAO_USAR_ESPECIALISTA_IMPACTO);

		assertEquals(1, partida.dano(J2, LocalImpacto.CANHOES), "segundo impacto cancelado");
		assertTrue(partida.impactosCombateAtual().get(1).anulado());
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"));
	}

	@Test
	void impactoEmOutroLocalNaoOfereceCancelamento() {
		for (String cartaId : CARTAS_65_66) {
			Partida partida = partidaCombate(
					navio(4, 2, 2, 1, 4), navio(4, 4, 2, 1, 4),
					FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
					FaceDado.UM, FaceDado.DOIS,
					FaceDado.DOIS);
			darMestreAtirador(partida, J2, cartaId);

			partida.iniciarCombateNaval(J1, J2);
			declarar(partida, "ATIRAR", "ATIRAR");

			assertEquals(1, partida.dano(J2, LocalImpacto.MASTROS), cartaId);
			assertEquals(0, partida.dano(J2, LocalImpacto.CANHOES), cartaId);
			assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"));
			assertTrue(partida.eventos().stream()
					.noneMatch(evento -> "COMBATE_ESPECIALISTA".equals(evento.acao())), cartaId);
		}
	}

	@Test
	void semEspecialistaImpactoEmCanhoesAplicaNormalmente() {
		Partida partida = partidaCombate(
				navio(4, 2, 2, 1, 4), navio(4, 4, 2, 1, 4),
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.QUATRO);
		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");

		assertEquals(1, partida.dano(J2, LocalImpacto.CANHOES));
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"));
		assertTrue(partida.eventos().stream()
				.noneMatch(evento -> "COMBATE_ESPECIALISTA".equals(evento.acao())));
	}

	@Test
	void novaBatalhaRestauraOUsoDoMestreAtirador() {
		Partida partida = partidaCombate(
				navio(4, 2, 2, 1, 4), navio(4, 4, 2, 1, 4),
				// Batalha 1, rodada 1: J1 causa 1 impacto em CANHOES de J2
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.QUATRO,
				// Batalha 2, rodada 1: J1 causa 1 impacto em CANHOES de J2
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.QUATRO);
		darMestreAtirador(partida, J2, "CARTA-GLORIA-66");

		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");
		assertTrue(partida.decisaoPendente().id().startsWith(Partida.DECISAO_COMBATE_ESPECIALISTA_IMPACTO));
		resolver(partida, Partida.OPCAO_USAR_ESPECIALISTA_IMPACTO);
		assertEquals(0, partida.dano(J2, LocalImpacto.CANHOES), "batalha 1: impacto cancelado");

		declarar(partida, "FUGIR", "FUGIR");
		assertNull(partida.decisaoPendente(), "dupla fuga encerra a primeira batalha");
		assertFalse(partida.emCombate(), "primeira batalha encerrada");

		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");
		Partida.DecisaoPendente segunda = partida.decisaoPendente();
		assertNotNull(segunda, "nova batalha deve reabrir o uso do Mestre atirador");
		assertTrue(segunda.id().startsWith(Partida.DECISAO_COMBATE_ESPECIALISTA_IMPACTO), segunda.id());
		resolver(partida, Partida.OPCAO_USAR_ESPECIALISTA_IMPACTO);
		assertEquals(0, partida.dano(J2, LocalImpacto.CANHOES), "batalha 2: impacto cancelado de novo");
	}

	@Test
	void cascoReforcadoAbsorveAntesDoMestreAtiradorSemDuplicarMitigacao() {
		Partida partida = partidaCombate(
				navio(4, 2, 2, 1, 4), navio(4, 4, 2, 1, 4),
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.QUATRO);
		FixtureFase11.definirModificacoes(partida, J2, TipoModificacao.CASCO_REFORCADO);
		darMestreAtirador(partida, J2, "CARTA-GLORIA-65");

		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");

		Partida.DecisaoPendente casco = partida.decisaoPendente();
		assertNotNull(casco);
		assertTrue(casco.id().startsWith("COMBATE_CASCO_"), casco.id());
		resolver(partida, Partida.OPCAO_USAR_CASCO_REFORCADO);

		assertEquals(0, partida.dano(J2, LocalImpacto.CANHOES));
		assertTrue(partida.impactosCombateAtual().get(0).absorvido());
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
				"casco absorveu: o Mestre atirador não deve ser oferecido no mesmo impacto");
		assertTrue(partida.eventos().stream()
				.noneMatch(evento -> "COMBATE_ESPECIALISTA".equals(evento.acao())));
	}

	@Test
	void recusarCascoPermiteCancelarComMestreAtiradorSemDuplicarMitigacao() {
		Partida partida = partidaCombate(
				navio(4, 2, 2, 1, 4), navio(4, 4, 2, 1, 4),
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.QUATRO);
		FixtureFase11.definirModificacoes(partida, J2, TipoModificacao.CASCO_REFORCADO);
		darMestreAtirador(partida, J2, "CARTA-GLORIA-65");

		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_CASCO_"));
		resolver(partida, Partida.OPCAO_NAO_USAR);

		Partida.DecisaoPendente mestre = partida.decisaoPendente();
		assertNotNull(mestre);
		assertTrue(mestre.id().startsWith(Partida.DECISAO_COMBATE_ESPECIALISTA_IMPACTO), mestre.id());
		resolver(partida, Partida.OPCAO_USAR_ESPECIALISTA_IMPACTO);

		assertEquals(0, partida.dano(J2, LocalImpacto.CANHOES));
		Partida.ImpactoCombate impacto = partida.impactosCombateAtual().get(0);
		assertTrue(impacto.anulado());
		assertFalse(impacto.absorvido(), "o casco reforçado não absórve o mesmo impacto já cancelado");
		assertFalse(partida.estadoPrivado(J2).getBoolean("cascoReforcadoUsado").orElse(false),
				"casco reforçado permanece ativo porque não foi consumido");
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"));
	}

	@Test
	void mestreAtiradorImpedeForcarOponenteComRerrolarCanhaoEMantemProprioTeste() {
		for (String cartaId : CARTAS_65_66) {
			Partida partida = partidaCombate(
					navio(4, 2, 2, 1, 4), navio(4, 4, 2, 1, 4),
					FaceDado.UM, FaceDado.UM, FaceDado.UM,
					FaceDado.UM, FaceDado.UM);
			darMestreAtirador(partida, J2, cartaId);
			partida.preparacao().adicionarCartaGloria(J1, carta("CARTA-GLORIA-27"));

			partida.iniciarCombateNaval(J1, J2);
			declarar(partida, "ATIRAR", "ATIRAR");

			Partida.DecisaoPendente janela = partida.decisaoPendente();
			assertNotNull(janela, cartaId);
			assertTrue(janela.id().startsWith("COMBATE_GLORIA_NAVEGACAO_"), janela.id());
			assertEquals(J1, janela.jogadorId());
			assertTrue(janela.opcoes().contains("CARTA-GLORIA-27@AGRESSOR"), janela.opcoes().toString());
			assertFalse(janela.opcoes().contains("CARTA-GLORIA-27@DEFENSOR"),
					cartaId + ": forçar o oponente imune deve ser omitido: " + janela.opcoes());
			assertTrue(janela.descricao().contains("imune a Rerrolar canhão"), janela.descricao());
			assertTrue(janela.descricao().contains("Mestre atirador"), janela.descricao());
			assertTrue(janela.descricao().contains("só é possível repetir o próprio teste"),
					janela.descricao());

			resolver(partida, Partida.OPCAO_NAO_USAR);
		}
	}

	@Test
	void mestreAtiradorImpedeTiroFrouxoContraOPortadorEExplicaOMotivo() {
		for (String cartaId : CARTAS_65_66) {
			Partida partida = partidaCombate(
					navio(4, 2, 2, 1, 4), navio(4, 4, 2, 1, 4),
					// J1 vence e causa 1 impacto em CANHOES de J2
					FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
					FaceDado.UM, FaceDado.DOIS,
					FaceDado.QUATRO);
			darMestreAtirador(partida, J1, cartaId);
			partida.preparacao().adicionarCartaGloria(J2, carta("CARTA-GLORIA-31"));

			partida.iniciarCombateNaval(J1, J2);
			declarar(partida, "ATIRAR", "ATIRAR");

			assertEquals(1, partida.dano(J2, LocalImpacto.CANHOES), cartaId);
			assertEquals(0, partida.dano(J1, LocalImpacto.CANHOES), cartaId);
			assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
					cartaId + ": a reação contra o portador imune não é oferecida");
			assertTrue(partida.preparacao().cartasGloria(J2).stream()
					.anyMatch(carta -> "CARTA-GLORIA-31".equals(carta.id())),
					cartaId + ": carta não consumida");
			assertTrue(partida.mensagensPrivadas().stream()
					.anyMatch(mensagem -> J2.equals(mensagem.destinatarioId())
							&& mensagem.texto().contains("reação impedida")
							&& mensagem.texto().contains("imune a Tiro frouxo")
							&& mensagem.texto().contains("Mestre atirador")),
					cartaId + ": motivo da indisponibilidade registrado");
			assertTrue(partida.eventos().stream()
					.noneMatch(evento -> "COMBATE_REACAO_GLORIA".equals(evento.acao())), cartaId);
		}
	}

	@Test
	void ataqueMercanteCancelaUmImpactoEmCanhoesUmaVezPorAtaque() {
		for (String cartaId : CARTAS_65_66) {
			Partida partida = FixtureFase09.partida(Dado.comResultadosFixos(
					FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.DOIS, FaceDado.TRES),
					new FixtureFase09.CargaTeste(2, 0, 0, 0, 0, 0, 1),
					new FixtureFase09.CargaTeste(2, 0, 0, 0, 0, 0, 1),
					FixtureFase09.CargaTeste.simples(3));
			darMestreAtirador(partida, J1, cartaId);
			iniciarAtaque(partida);

			Partida.DecisaoPendente janela = partida.decisaoPendente();
			assertNotNull(janela, cartaId);
			assertTrue(janela.id().startsWith(Partida.DECISAO_MERCANTE_ESPECIALISTA_IMPACTO), janela.id());
			assertEquals(J1, janela.jogadorId());
			assertEquals(List.of(Partida.OPCAO_USAR_ESPECIALISTA_IMPACTO, Partida.OPCAO_NAO_USAR),
					janela.opcoes());
			assertTrue(janela.descricao().contains("Mestre atirador"), janela.descricao());
			assertTrue(janela.descricao().contains("1 uso por ataque mercante"), janela.descricao());
			assertTrue(janela.descricao().contains("uso restante: 1"), janela.descricao());
			assertTrue(janela.descricao().contains("imune a Rerrolar canhão e Tiro frouxo"),
					janela.descricao());

			resolver(partida, Partida.OPCAO_USAR_ESPECIALISTA_IMPACTO);

			assertEquals(1, partida.dano(J1, LocalImpacto.CANHOES),
					cartaId + ": 2 impactos, 1 cancelado uma única vez no ataque");
			assertNull(partida.decisaoPendente(), cartaId + ": ataque resolvido sem nova janela");
			assertTrue(partida.eventos().stream()
					.anyMatch(evento -> "ESPECIALISTA".equals(evento.acao())
							&& evento.detalhePublico().contains("Mestre atirador")
							&& evento.detalhePublico().contains("ataque mercante")),
					cartaId + ": evento público do uso");
			assertTrue(partida.mensagensPrivadas().stream()
					.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
							&& mensagem.texto().contains("Mestre atirador")
							&& mensagem.texto().contains("cancelado")),
					cartaId + ": mensagem privada do uso");
		}
	}

	@Test
	void ataqueMercanteSemImpactoEmCanhoesNaoOfereceCancelamento() {
		Partida partida = FixtureFase09.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.DOIS, FaceDado.TRES),
				new FixtureFase09.CargaTeste(2, 0, 0, 0, 1, 0, 0),
				new FixtureFase09.CargaTeste(2, 0, 0, 0, 1, 0, 0),
				FixtureFase09.CargaTeste.simples(3));
		darMestreAtirador(partida, J1, "CARTA-GLORIA-65");
		iniciarAtaque(partida);

		assertNull(partida.decisaoPendente(), "sem impacto em CANHOES a janela não abre");
		assertEquals(2, partida.dano(J1, LocalImpacto.MASTROS));
		assertEquals(0, partida.dano(J1, LocalImpacto.CANHOES));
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
