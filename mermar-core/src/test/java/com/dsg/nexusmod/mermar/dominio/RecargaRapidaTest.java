package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoRecargaRapida;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.RecargaRapida;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class RecargaRapidaTest {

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

	@Test
	void capacidadeDeclaraLimiteDeCincoDadosPorImpactoRecémCausado() {
		RecargaRapida estrategia = RecargaRapida.INSTANCIA;
		assertEquals(5, estrategia.limiteDados());
		assertEquals(0, estrategia.dadosRecarga(0));
		assertEquals(0, estrategia.dadosRecarga(-1));
		assertEquals(1, estrategia.dadosRecarga(1));
		assertEquals(2, estrategia.dadosRecarga(2));
		assertEquals(5, estrategia.dadosRecarga(5));
		assertEquals(5, estrategia.dadosRecarga(9));
		assertTrue(estrategia.podeUsarEm(ContextoUso.COMBATE_NAVAL));
		assertFalse(estrategia.podeUsarEm(ContextoUso.ATAQUE_MERCANTE));
		assertFalse(estrategia.podeUsarEm(ContextoUso.COMBATE_TRIPULACAO));
		assertFalse(estrategia.podeUsarEm(ContextoUso.FORA_COMBATE));
		assertTrue(RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.RECARGA_RAPIDA, EfeitoRecargaRapida.class).isPresent());
	}

	@Test
	void doisImpactosCausadosUmSucessoSorteiaNovoImpactoENaoAplicaDanoDiretoNoCasco() {
		Partida partida = partidaCombate(
				navio(4, 2, 2, 2, 4), navio(4, 4, 2, 1, 4),
				// J1 (3 dados): 2 sucessos; J2 (2 dados): 0 sucessos -> J1 causa 2 impactos
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				// Localizações dos 2 impactos: CARGA e MASTROS
				FaceDado.UM, FaceDado.DOIS,
				// Recarga (cópia 28): 2 dados (1 por impacto) -> 1 sucesso
				FaceDado.SUCESSO_1, FaceDado.UM,
				// Nova localização do impacto da recarga: CANHOES
				FaceDado.QUATRO);
		Carta recarga = carta("CARTA-GLORIA-28");
		partida.preparacao().adicionarCartaGloria(J1, recarga);

		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_RECARGA_RAPIDA), decisao.id());
		assertEquals(J1, decisao.jogadorId());
		assertEquals(List.of("CARTA-GLORIA-28@GERAR_IMPACTOS", Partida.OPCAO_NAO_USAR), decisao.opcoes());
		assertTrue(decisao.descricao().contains("Recarga rápida"), decisao.descricao());
		assertTrue(decisao.descricao().contains("2 impacto(s) de canhão"), decisao.descricao());
		assertTrue(decisao.descricao().contains("rolar 2 dado(s)"), decisao.descricao());

		resolver(partida, "CARTA-GLORIA-28@GERAR_IMPACTOS");

		assertEquals(0, partida.dano(J2, LocalImpacto.CASCO), "recarga não aplica dano direto no casco");
		assertEquals(1, partida.dano(J2, LocalImpacto.CARGA));
		assertEquals(1, partida.dano(J2, LocalImpacto.MASTROS));
		assertEquals(1, partida.dano(J2, LocalImpacto.CANHOES));
		List<Partida.ImpactoCombate> impactos = partida.impactosCombateAtual();
		assertEquals(3, impactos.size());
		Partida.ImpactoCombate novo = impactos.get(2);
		assertEquals(J1, novo.origemId());
		assertEquals(J2, novo.alvoId());
		assertEquals(LocalImpacto.CANHOES, novo.localFinal());
		assertTrue(partida.preparacao().cartasGloria(J1).isEmpty(), "carta descartada ao confirmar");
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "COMBATE_RECARGA_RAPIDA".equals(evento.acao())
						&& evento.detalhePublico().contains("Recarga rápida")
						&& evento.detalhePublico().contains("2 dado(s) rolado(s)")
						&& evento.detalhePublico().contains("1 sucesso(s)")
						&& evento.detalhePublico().contains("1 novo(s) impacto(s)")
						&& evento.detalhePublico().contains("CANHOES")),
				"evento público da recarga");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Recarga rápida")
						&& mensagem.texto().contains("CANHOES")),
				"mensagem privada da recarga");
		assertTrue(partida.visaoPrivadaPara(J1).paraJson().toString().contains("Recarga rápida"),
				"visão privada registra a resolução da recarga");
		assertNotNull(partida.decisaoPendente());
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
				"sem encadeamento de recarga; segue para a próxima rodada");
	}

	@Test
	void zeroSucessosNaoGeraImpactoExtraEDescartaCarta() {
		Partida partida = partidaCombate(
				navio(4, 2, 2, 2, 4), navio(4, 4, 2, 1, 4),
				// J1 causa 2 impactos
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.UM, FaceDado.DOIS,
				// Recarga (cópia 30): 2 dados -> 0 sucessos
				FaceDado.UM, FaceDado.DOIS);
		partida.preparacao().adicionarCartaGloria(J1, carta("CARTA-GLORIA-30"));

		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_RECARGA_RAPIDA), decisao.id());
		assertEquals(List.of("CARTA-GLORIA-30@GERAR_IMPACTOS", Partida.OPCAO_NAO_USAR), decisao.opcoes());

		resolver(partida, "CARTA-GLORIA-30@GERAR_IMPACTOS");

		List<Partida.ImpactoCombate> impactos = partida.impactosCombateAtual();
		assertEquals(2, impactos.size(), "nenhum impacto extra");
		assertEquals(LocalImpacto.CARGA, impactos.get(0).localFinal());
		assertEquals(LocalImpacto.MASTROS, impactos.get(1).localFinal());
		assertEquals(0, partida.dano(J2, LocalImpacto.CANHOES));
		assertTrue(partida.preparacao().cartasGloria(J1).isEmpty(), "carta descartada mesmo sem sucessos");
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "COMBATE_RECARGA_RAPIDA".equals(evento.acao())
						&& evento.detalhePublico().contains("0 sucesso(s)")
						&& evento.detalhePublico().contains("nenhum novo impacto gerado")),
				"evento registra ausência de sucessos");
	}

	@Test
	void limitaRecargaACincoDadosQuandoCausaCincoImpactos() {
		Partida partida = partidaCombate(
				navio(4, 2, 2, 5, 4), navio(4, 4, 2, 1, 4),
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				// Localizações dos 5 impactos
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES, FaceDado.QUATRO, FaceDado.UM);
		partida.preparacao().adicionarCartaGloria(J1, carta("CARTA-GLORIA-28"));

		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_RECARGA_RAPIDA), decisao.id());
		assertTrue(decisao.descricao().contains("5 impacto(s) de canhão"), decisao.descricao());
		assertTrue(decisao.descricao().contains("rolar 5 dado(s)"), decisao.descricao());
	}

	@Test
	void canhoesGiratoriosAntesDoCombateDeTripulacaoDisparaRecargaDeUmDado() {
		Partida partida = partidaCombate(
				navio(4, 2, 2, 1, 4), navio(4, 4, 1, 1, 4),
				// Rodada 1: J1 vence a navegação e causa 1 impacto
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.DOIS,
				// Rodada 2: J1 vence a navegação e aborda
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				// Canhões giratórios de J1: 2 dados
				FaceDado.UM, FaceDado.DOIS,
				// Recarga disparada pelo impacto de Canhões giratórios: 1 dado -> 1 sucesso
				FaceDado.SUCESSO_1,
				// Nova localização do impacto da recarga: MASTROS
				FaceDado.DOIS);
		FixtureFase11.definirModificacoes(partida, J1, TipoModificacao.CANHOES_GIRATORIOS);

		Combate combate = partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");
		Partida.DecisaoPendente proxima = partida.decisaoPendente();
		assertNotNull(proxima);
		assertTrue(proxima.id().startsWith("COMBATE_DECLARACAO_"), proxima.id());
		partida.preparacao().adicionarCartaGloria(J1, carta("CARTA-GLORIA-28"));

		declarar(partida, "ABORDAR", "ATIRAR");

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_RECARGA_RAPIDA), decisao.id());
		assertEquals(J1, decisao.jogadorId());
		assertEquals(List.of("CARTA-GLORIA-28@GERAR_IMPACTOS", Partida.OPCAO_NAO_USAR), decisao.opcoes());
		assertTrue(decisao.descricao().contains("1 impacto(s) de canhão"), decisao.descricao());
		assertTrue(decisao.descricao().contains("rolar 1 dado(s)"), decisao.descricao());

		resolver(partida, "CARTA-GLORIA-28@GERAR_IMPACTOS");

		assertTrue(combate.encerrado());
		assertEquals(Combate.Desfecho.VITORIA_TRIPULACAO, combate.desfecho());
		assertEquals(J1, combate.vencedorId());
		assertEquals(0, partida.tripulacaoAtual(J2), "Canhões giratórios zeram a tripulação");
		List<Partida.ImpactoCombate> impactos = partida.impactosCombateAtual();
		assertEquals(1, impactos.size());
		Partida.ImpactoCombate impactoRecarga = impactos.get(0);
		assertEquals(J1, impactoRecarga.origemId());
		assertEquals(J2, impactoRecarga.alvoId());
		assertEquals(LocalImpacto.MASTROS, impactoRecarga.localFinal());
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "COMBATE_RECARGA_RAPIDA".equals(evento.acao())
						&& evento.detalhePublico().contains("1 dado(s) rolado(s)")
						&& evento.detalhePublico().contains("1 novo(s) impacto(s)")
						&& evento.detalhePublico().contains("MASTROS")),
				"recarga disparada por Canhões giratórios");
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.noneMatch(carta -> "CARTA-GLORIA-28".equals(carta.id())),
				"carta da recarga descartada; a carta ganha pela vitória no combate não conta");
	}

	@Test
	void armasDeLongoAlcanceTambemDisparamRecarga() {
		Partida partida = partidaCombate(
				navio(4, 2, 2, 3, 4), navio(4, 4, 2, 1, 4),
				// Armas de longo alcance de J1 (3 dados): 2 sucessos
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM,
				// Localizações dos 2 impactos antecipados: MASTROS
				FaceDado.DOIS, FaceDado.DOIS,
				// Recarga (cópia 30): 2 dados -> 1 sucesso
				FaceDado.SUCESSO_1, FaceDado.UM,
				// Nova localização: TRIPULACAO
				FaceDado.TRES);
		FixtureFase11.definirModificacoes(partida, J1, TipoModificacao.ARMAS_DE_LONGO_ALCANCE);
		partida.preparacao().adicionarCartaGloria(J1, carta("CARTA-GLORIA-30"));

		Combate combate = partida.iniciarCombateNaval(J1, J2);

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_RECARGA_RAPIDA), decisao.id());
		assertEquals(J1, decisao.jogadorId());
		assertEquals(List.of("CARTA-GLORIA-30@GERAR_IMPACTOS", Partida.OPCAO_NAO_USAR), decisao.opcoes());
		assertTrue(decisao.descricao().contains("2 impacto(s) de canhão"), decisao.descricao());
		assertTrue(decisao.descricao().contains("rolar 2 dado(s)"), decisao.descricao());

		resolver(partida, "CARTA-GLORIA-30@GERAR_IMPACTOS");

		assertEquals(1, combate.rodada(), "impactos antecedem a primeira rodada");
		List<Partida.ImpactoCombate> impactos = partida.impactosCombateAtual();
		assertEquals(3, impactos.size());
		assertEquals(LocalImpacto.TRIPULACAO, impactos.get(2).localFinal());
		assertEquals(J1, impactos.get(2).origemId());
		assertEquals(J2, impactos.get(2).alvoId());
		assertTrue(partida.preparacao().cartasGloria(J1).isEmpty(), "carta descartada");
		assertNotNull(partida.decisaoPendente());
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"));
	}

	@Test
	void impactosGeradosNaoEncadeiamNovaRecargaNemGeramNovaOfertaDaOutraCopia() {
		Partida partida = partidaCombate(
				navio(4, 2, 2, 2, 4), navio(4, 4, 2, 1, 4),
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.QUATRO);
		partida.preparacao().adicionarCartaGloria(J1, carta("CARTA-GLORIA-28"));
		partida.preparacao().adicionarCartaGloria(J1, carta("CARTA-GLORIA-30"));

		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertEquals(List.of("CARTA-GLORIA-28@GERAR_IMPACTOS", "CARTA-GLORIA-30@GERAR_IMPACTOS",
				Partida.OPCAO_NAO_USAR), decisao.opcoes());

		resolver(partida, "CARTA-GLORIA-28@GERAR_IMPACTOS");

		assertEquals(1, partida.preparacao().cartasGloria(J1).size(), "a outra cópia permanece na mão");
		assertEquals("CARTA-GLORIA-30", partida.preparacao().cartasGloria(J1).get(0).id());
		assertNotNull(partida.decisaoPendente());
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
				"impactos gerados não reabrem recarga");
		long eventosRecarga = partida.eventos().stream()
				.filter(evento -> "COMBATE_RECARGA_RAPIDA".equals(evento.acao())).count();
		assertEquals(1, eventosRecarga);
		assertEquals(3, partida.impactosCombateAtual().size());
	}

	@Test
	void ataqueMercanteRejeitaRecargaRapidaComIndisponibilidadeExplicita() {
		Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(FaceDado.UM));
		partida.rodada();
		partida.definirContextoUso(ContextoUso.ATAQUE_MERCANTE);
		Carta recarga = carta("CARTA-GLORIA-28");
		partida.preparacao().adicionarCartaGloria(J1, recarga);

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, ObjetoJson.builder()
						.put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
						.put("carta", "CARTA-GLORIA-28")
						.build()));

		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(erro.getMessage().contains("não se aplica ao ataque mercante"), erro.getMessage());
		assertTrue(partida.preparacao().cartasGloria(J1).contains(recarga),
				"carta não é consumida na rejeição");
	}
}
