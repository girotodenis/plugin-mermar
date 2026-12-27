package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoEvitarAbordagem;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.EvitarAbordagem;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class EvitarAbordagemTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();
	private static final String OPCAO_CANCELAR = "CARTA-GLORIA-32@"
			+ Partida.OPCAO_TIPO_CANCELAR_ABORDAGEM;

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

	private static void declarar(Partida partida, String opcaoJ1, String opcaoJ2) {
		assertNotNull(partida.decisaoPendente());
		assertEquals(J1, partida.decisaoPendente().jogadorId());
		FixtureFase11.responder(partida, opcaoJ1);
		assertNotNull(partida.decisaoPendente());
		assertEquals(J2, partida.decisaoPendente().jogadorId());
		FixtureFase11.responder(partida, opcaoJ2);
	}

	private static void resolver(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertTrue(decisao.opcoes().contains(opcao), "opção indisponível: " + opcao + " em " + decisao.opcoes());
		assertTrue(FixtureFase11.responder(partida, opcao).aplicado());
	}

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static Partida partidaMercanteComFuga() {
		return FixtureFase09.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.DOIS, FaceDado.TRES),
				new FixtureFase09.CargaTeste(2, 4, 0, 0, 0, 0, 0),
				FixtureFase09.CargaTeste.simples(3), FixtureFase09.CargaTeste.simples(4));
	}

	@Test
	void estrategiaDeclaraCapacidadeDeEvitarAbordagemEExcecaoDeGanchos() {
		Gloria gloria = new Gloria(carta("CARTA-GLORIA-32"));
		assertEquals(EfeitoAtaqueMercante.TipoCancelamento.FUGA, EvitarAbordagem.INSTANCIA.tipoCancelamento());
		assertTrue(EvitarAbordagem.INSTANCIA.podeEvitarAbordagemEm(ContextoUso.COMBATE_NAVAL));
		assertFalse(EvitarAbordagem.INSTANCIA.podeEvitarAbordagemEm(ContextoUso.ATAQUE_MERCANTE));
		assertTrue(EvitarAbordagem.INSTANCIA.impedidoPorGanchosDoAbordador());
		assertTrue(gloria.podeSerUsadaEm(ContextoUso.COMBATE_NAVAL));
		assertTrue(gloria.podeSerUsadaEm(ContextoUso.ATAQUE_MERCANTE));
		assertTrue(RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.EVITAR_ABORDAGEM, EfeitoEvitarAbordagem.class).isPresent());
	}

	@Test
	void evitarAbordagemCancelaAbordagemBemSucedidaEMantemCombateNaval() {
		Partida partida = partidaCombate(navio(4, 2, 2, 1, 4), navio(4, 4, 2, 1, 4),
				// Rodada 1: J1 vence a navegação (1 sucesso x 0) e atira 1 impacto em J2
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				// Localização do impacto de J1 em J2: MASTROS
				FaceDado.DOIS,
				// Rodada 2: J1 vence a navegação escolhendo abordar
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS);
		Carta carta = carta("CARTA-GLORIA-32");
		partida.preparacao().adicionarCartaGloria(J2, carta);

		Combate combate = partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");
		assertEquals(2, combate.rodada());
		declarar(partida, "ABORDAR", "ATIRAR");

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_EVITAR_ABORDAGEM), decisao.id());
		assertEquals(J2, decisao.jogadorId());
		assertEquals(List.of(OPCAO_CANCELAR, Partida.OPCAO_NAO_USAR), decisao.opcoes());
		assertTrue(decisao.descricao().contains("Evitar abordagem"), decisao.descricao());
		assertTrue(decisao.descricao().contains("cancelar a abordagem bem-sucedida"), decisao.descricao());
		assertTrue(decisao.descricao().contains("J1"), decisao.descricao());
		assertTrue(decisao.descricao().contains("J2"), decisao.descricao());
		assertTrue(partida.combatesTripulacao().isEmpty(), "abordagem ainda não iniciou o combate de tripulação");
		assertFalse(combate.encerrado());

		resolver(partida, OPCAO_CANCELAR);

		assertFalse(combate.encerrado(), "o combate naval continua");
		assertEquals(Combate.Desfecho.EM_ANDAMENTO, combate.desfecho());
		assertTrue(partida.combatesTripulacao().isEmpty(), "o combate de tripulação não inicia");
		assertTrue(partida.preparacao().cartasGloria(J2).isEmpty(), "carta é consumida ao cancelar a abordagem");
		assertNotNull(partida.decisaoPendente());
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
				partida.decisaoPendente().id());
		assertEquals(J1, partida.decisaoPendente().jogadorId());
		assertTrue(partida.decisaoPendente().descricao().contains("rodada 3"),
				partida.decisaoPendente().descricao());
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "COMBATE_ABORDAGEM_CANCELADA".equals(evento.acao())
						&& evento.detalhePublico().contains("Evitar abordagem")
						&& evento.detalhePublico().contains("cancelada")),
				"evento público da abordagem cancelada");
		assertTrue(partida.eventos().stream()
				.noneMatch(evento -> "COMBATE_ABORDAGEM_GANCHOS".equals(evento.acao())));
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J2.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Evitar abordagem")),
				"mensagem privada do cancelamento");
		assertTrue(partida.visaoPrivadaPara(J2).paraJson().toString().contains("Evitar abordagem"),
				"visão privada registra a resolução da carta");
	}

	@Test
	void recusarEvitarAbordagemMantemCartaEIniciaCombateDeTripulacao() {
		Partida partida = partidaCombate(navio(4, 2, 2, 1, 4), navio(4, 4, 1, 1, 4),
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.DOIS,
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				// Combate de tripulação: Liderança de J1 e J2
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2,
				FaceDado.UM, FaceDado.DOIS);
		Carta carta = carta("CARTA-GLORIA-32");
		partida.preparacao().adicionarCartaGloria(J2, carta);

		Combate combate = partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");
		declarar(partida, "ABORDAR", "ATIRAR");
		assertTrue(partida.decisaoPendente().id().startsWith(Partida.DECISAO_COMBATE_EVITAR_ABORDAGEM));

		resolver(partida, Partida.OPCAO_NAO_USAR);

		assertTrue(combate.encerrado());
		assertEquals(Combate.Desfecho.VITORIA_TRIPULACAO, combate.desfecho());
		assertEquals(J1, combate.vencedorId());
		assertEquals(1, partida.combatesTripulacao().size());
		assertTrue(partida.registrosGloriaDe(J2).isEmpty(), "recusar não usa a carta");
		assertTrue(partida.eventos().stream()
				.noneMatch(evento -> "COMBATE_ABORDAGEM_CANCELADA".equals(evento.acao())));
	}

	@Test
	void ganchosDoAbordadorImpedemEvitarAbordagemECombateDeTripulacaoOcorre() {
		Partida partida = partidaCombate(navio(4, 2, 2, 1, 4), navio(4, 4, 1, 1, 4),
				// Rodada 1: ambos sem sucesso na navegação, sem impactos
				FaceDado.UM, FaceDado.DOIS, FaceDado.UM,
				FaceDado.DOIS, FaceDado.UM,
				// Rodada 2: J1 escolhe abordar e J1/J2 empatam sem sucesso antes dos Ganchos
				FaceDado.UM, FaceDado.UM, FaceDado.DOIS,
				FaceDado.UM, FaceDado.DOIS,
				// Ganchos de J1: rerrolagem dos 3 dados obtém 2 sucessos
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2, FaceDado.UM,
				// Combate de tripulação: Liderança de J1 e J2
				FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS);
		FixtureFase11.definirArmas(partida, J1, "ARMA-GANCHOS");
		Carta carta = carta("CARTA-GLORIA-32");
		partida.preparacao().adicionarCartaGloria(J2, carta);

		Combate combate = partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");
		declarar(partida, "ABORDAR", "ATIRAR");
		Partida.DecisaoPendente ganchos = partida.decisaoPendente();
		assertNotNull(ganchos);
		assertTrue(ganchos.id().startsWith("COMBATE_GANCHOS_"), ganchos.id());
		assertEquals(J1, ganchos.jogadorId());
		assertEquals(List.of(Partida.OPCAO_USAR_GANCHOS, Partida.OPCAO_NAO_USAR), ganchos.opcoes());

		resolver(partida, Partida.OPCAO_USAR_GANCHOS);

		assertTrue(combate.encerrado());
		assertEquals(Combate.Desfecho.VITORIA_TRIPULACAO, combate.desfecho());
		assertEquals(1, partida.combatesTripulacao().size(), "o combate de tripulação ocorre normalmente");
		assertTrue(partida.registrosGloriaDe(J2).isEmpty(),
				"carta não é usada quando impedida por Ganchos");
		assertNull(partida.decisaoPendente());
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "COMBATE_ABORDAGEM_GANCHOS".equals(evento.acao())
						&& evento.detalhePublico().contains("Ganchos")),
				"evento público da exceção de Ganchos");
		assertTrue(partida.eventos().stream()
				.noneMatch(evento -> "COMBATE_ABORDAGEM_CANCELADA".equals(evento.acao())));
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J2.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Evitar abordagem")
						&& mensagem.texto().contains("Ganchos")),
				"motivo da exceção registrado em mensagem privada");
	}

	@Test
	void puasEOImpactoAntesDaAbordagemRespeitamAOrdemEMantemCancelamento() {
		Partida partida = partidaCombate(navio(4, 2, 2, 1, 4), navio(4, 4, 1, 1, 4),
				// Rodada 1: ambos sem sucesso, sem impactos
				FaceDado.UM, FaceDado.DOIS, FaceDado.UM,
				FaceDado.DOIS, FaceDado.UM,
				// Puas de J1 contra a fuga de J2: impacto em MASTROS de J2
				FaceDado.DOIS,
				// Rodada 2: J1 vence a navegação escolhendo abordar contra a fuga de J2
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS);
		FixtureFase11.definirModificacoes(partida, J1, TipoModificacao.PUAS);
		Carta carta = carta("CARTA-GLORIA-32");
		partida.preparacao().adicionarCartaGloria(J2, carta);

		Combate combate = partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");
		declarar(partida, "ABORDAR", "FUGIR");

		Partida.DecisaoPendente puas = partida.decisaoPendente();
		assertNotNull(puas);
		assertTrue(puas.id().startsWith("COMBATE_PUAS_"), puas.id());
		assertEquals(J1, puas.jogadorId());
		resolver(partida, Partida.OPCAO_USAR_PUAS);

		assertEquals(1, partida.dano(J2, LocalImpacto.MASTROS),
				"Puas é aplicada antes da resolução da navegação e da abordagem");
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_EVITAR_ABORDAGEM), decisao.id());
		assertEquals(J2, decisao.jogadorId());

		resolver(partida, OPCAO_CANCELAR);

		assertFalse(combate.encerrado());
		assertTrue(partida.combatesTripulacao().isEmpty());
		assertTrue(partida.preparacao().cartasGloria(J2).isEmpty());
		assertEquals(1, partida.dano(J2, LocalImpacto.MASTROS), "impacto de Puas permanece");
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
				partida.decisaoPendente().id());
	}

	@Test
	void canhoesGiratoriosNaoDisparamQuandoAbordagemECancelada() {
		Partida partida = partidaCombate(navio(4, 2, 2, 1, 4), navio(4, 4, 1, 1, 4),
				FaceDado.UM, FaceDado.DOIS, FaceDado.UM,
				FaceDado.DOIS, FaceDado.UM,
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS);
		FixtureFase11.definirModificacoes(partida, J1, TipoModificacao.CANHOES_GIRATORIOS);
		partida.preparacao().adicionarCartaGloria(J2, carta("CARTA-GLORIA-32"));

		Combate combate = partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");
		declarar(partida, "ABORDAR", "ATIRAR");
		assertTrue(partida.decisaoPendente().id().startsWith(Partida.DECISAO_COMBATE_EVITAR_ABORDAGEM));

		resolver(partida, OPCAO_CANCELAR);

		assertFalse(combate.encerrado());
		assertEquals(1, partida.tripulacaoAtual(J2), "Canhões giratórios não disparam sem combate de tripulação");
		assertTrue(partida.eventos().stream()
				.noneMatch(evento -> "COMBATE_MODIFICACAO".equals(evento.acao())));
	}

	@Test
	void cartaValeContraAbordagemDeNpc() {
		Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(
				// Rodada 1: NPC (2 dados) e J1 (3 dados) sem sucesso, sem impactos
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.UM, FaceDado.DOIS, FaceDado.UM,
				// Rodada 2: NPC vence a navegação escolhendo abordar
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.UM, FaceDado.DOIS, FaceDado.UM));
		FixtureFase11.definirNavios(partida, navio(4, 2, 2, 1, 4), navio(4, 4, 2, 1, 4));
		partida.inserirNpc(FixtureFase11.npcPirata("NPC-PI", "Z01"));
		Carta carta = carta("CARTA-GLORIA-32");
		partida.preparacao().adicionarCartaGloria(J1, carta);

		Combate combate = partida.iniciarCombateNaval("NPC-PI", J1);
		assertTrue(FixtureFase11.responder(partida, "ATIRAR").aplicado());
		assertTrue(FixtureFase11.responder(partida, "ATIRAR").aplicado());
		assertTrue(FixtureFase11.responder(partida, "ABORDAR").aplicado());
		assertTrue(FixtureFase11.responder(partida, "ATIRAR").aplicado());

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_EVITAR_ABORDAGEM), decisao.id());
		assertEquals(J1, decisao.jogadorId());
		assertTrue(decisao.descricao().contains("NPC-PI"), decisao.descricao());

		resolver(partida, OPCAO_CANCELAR);

		assertFalse(combate.encerrado());
		assertTrue(partida.combatesTripulacao().isEmpty(), "abordagem de NPC cancelada não inicia combate");
		assertTrue(partida.preparacao().cartasGloria(J1).isEmpty(), "carta consumida");
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
				partida.decisaoPendente().id());
	}

	@Test
	void ataqueMercanteCancelaUmIconeDeFugaComCartaESemCartaNadaMuda() {
		Partida comCarta = partidaMercanteComFuga();
		comCarta.preparacao().adicionarCartaGloria(J1, carta("CARTA-GLORIA-32"));
		comCarta.registrarMovimento(J1, "Z01", "");
		assertTrue(enviar(comCarta, J1, ObjetoJson.builder()
				.put("acao", Partida.ACAO_RASTREAR).put("alvo", "MERCADOR-Z01").build()).aplicado());
		resolver(comCarta, Partida.OPCAO_ATACAR_MERCANTE);

		Partida.DecisaoPendente janela = comCarta.decisaoPendente();
		assertNotNull(janela);
		assertTrue(janela.id().startsWith("MERCANTE_GLORIA_ICONES_"), janela.id());
		assertTrue(janela.opcoes().contains("CARTA-GLORIA-32@FUGA"), janela.opcoes().toString());
		resolver(comCarta, "CARTA-GLORIA-32@FUGA");

		assertTrue(comCarta.preparacao().cartasGloria(J1).isEmpty(), "carta consumida no ataque mercante");
		assertEquals(19, comCarta.ouro(J1), "cancelar a fuga permite receber o saque");
		assertTrue(comCarta.eventos().stream()
				.filter(evento -> "ATAQUE_MERCANTE".equals(evento.acao()))
				.anyMatch(evento -> evento.detalhePublico().contains("ignorados")
						&& evento.detalhePublico().contains("FUGA")),
				"registro indica o ícone de fuga ignorado");

		Partida semCarta = partidaMercanteComFuga();
		semCarta.registrarMovimento(J1, "Z01", "");
		assertTrue(enviar(semCarta, J1, ObjetoJson.builder()
				.put("acao", Partida.ACAO_RASTREAR).put("alvo", "MERCADOR-Z01").build()).aplicado());
		resolver(semCarta, Partida.OPCAO_ATACAR_MERCANTE);

		assertNull(semCarta.decisaoPendente(), "sem carta não abre janela de ícones");
		assertEquals(10, semCarta.ouro(J1), "sem carta a fuga impede o saque e nada muda");
	}
}
