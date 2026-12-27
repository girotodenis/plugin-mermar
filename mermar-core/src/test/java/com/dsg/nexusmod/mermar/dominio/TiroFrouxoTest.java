package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoReacaoImpacto;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.TiroFrouxo;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class TiroFrouxoTest {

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
	void estrategiaDeclaraReacaoDeImpactoRefletidoEExcecaoDeCanhoesGiratorios() {
		assertEquals(EfeitoAtaqueMercante.TipoCancelamento.IMPACTO, TiroFrouxo.INSTANCIA.tipoCancelamento());
		assertTrue(TiroFrouxo.INSTANCIA.tiposReacao().contains(EfeitoReacaoImpacto.Tipo.REFLETIR));
		assertFalse(TiroFrouxo.INSTANCIA.tiposReacao().contains(EfeitoReacaoImpacto.Tipo.CANCELAR));
		assertTrue(TiroFrouxo.INSTANCIA.podeReagirEm(LocalImpacto.MASTROS, ContextoUso.COMBATE_NAVAL));
		assertFalse(TiroFrouxo.INSTANCIA.podeReagirEm(LocalImpacto.MASTROS, ContextoUso.ATAQUE_MERCANTE));
		assertFalse(TiroFrouxo.INSTANCIA.reageAPuas());
		assertTrue(TiroFrouxo.INSTANCIA.modificacoesAtacanteImpeditivas()
				.contains(TipoModificacao.CANHOES_GIRATORIOS));
		assertTrue(RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.TIRO_FROUXO, EfeitoReacaoImpacto.class).isPresent());
	}

	@Test
	void tiroFrouxoCancelaImpactoRecebidoERefletesMesmoLocalAoAtacante() {
		Partida partida = partidaCombate(
				navio(4, 2, 2, 1, 4), navio(4, 4, 2, 1, 4),
				// J1 (3 dados): 1 sucesso; J2 (2 dados): 0 sucessos
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				// Localização do impacto de J1 em J2: MASTROS
				FaceDado.DOIS);
		Carta tiroFrouxo = carta("CARTA-GLORIA-31");
		partida.preparacao().adicionarCartaGloria(J2, tiroFrouxo);

		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_REACAO_IMPACTO), decisao.id());
		assertEquals(J2, decisao.jogadorId());
		assertEquals(List.of("CARTA-GLORIA-31@REFLETIR", Partida.OPCAO_NAO_USAR), decisao.opcoes());
		assertTrue(decisao.descricao().contains("Tiro frouxo"), decisao.descricao());
		assertTrue(decisao.descricao().contains("MASTROS"), decisao.descricao());
		assertTrue(decisao.descricao().contains("refleti-lo ao atacante"), decisao.descricao());

		resolver(partida, "CARTA-GLORIA-31@REFLETIR");

		assertEquals(0, partida.dano(J2, LocalImpacto.MASTROS), "impacto cancelado no alvo");
		assertEquals(1, partida.dano(J1, LocalImpacto.MASTROS), "impacto aplicado ao atacante no mesmo local");
		assertTrue(partida.preparacao().cartasGloria(J2).isEmpty(), "carta consumida no uso");
		assertFalse(partida.decisaoPendente() != null
				&& partida.decisaoPendente().id().startsWith(Partida.DECISAO_COMBATE_REACAO_IMPACTO));
		Partida.ImpactoCombate impacto = partida.impactosCombateAtual().get(0);
		assertTrue(impacto.refletido());
		assertEquals(J2, impacto.origemId());
		assertEquals(J1, impacto.alvoId());
		assertEquals(LocalImpacto.MASTROS, impacto.localFinal());
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "COMBATE_REACAO_GLORIA".equals(evento.acao())
						&& evento.detalhePublico().contains("Tiro frouxo")
						&& evento.detalhePublico().contains("refletido ao atacante")
						&& evento.detalhePublico().contains("MASTROS")),
				"evento público da reação refletida");
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "COMBATE_IMPACTO".equals(evento.acao())
						&& evento.detalhePublico().contains("refletido ao atacante")),
				"evento do impacto refletido");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J2.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Tiro frouxo")
						&& mensagem.texto().contains("refletido ao atacante")),
				"mensagem privada da reação");
		assertTrue(partida.visaoPrivadaPara(J2).paraJson().toString().contains("Tiro frouxo"),
				"visão privada registra a resolução da reação");
	}

	@Test
	void reacaoSeAplicaAoImpactoAtualEnaoSoAoPrimeiroPendente() {
		Partida partida = partidaCombate(
				navio(4, 2, 2, 2, 4), navio(4, 4, 2, 1, 4),
				// J1 (3 dados): 2 sucessos; J2 (2 dados): 0 sucessos -> 2 impactos em J2
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				// Localizações: 1º CARGA, 2º MASTROS
				FaceDado.UM, FaceDado.DOIS);
		Carta tiroFrouxo = carta("CARTA-GLORIA-31");
		partida.preparacao().adicionarCartaGloria(J2, tiroFrouxo);

		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");

		Partida.DecisaoPendente primeiro = partida.decisaoPendente();
		assertNotNull(primeiro);
		assertTrue(primeiro.id().startsWith(Partida.DECISAO_COMBATE_REACAO_IMPACTO), primeiro.id());
		assertEquals(J2, primeiro.jogadorId());
		assertTrue(primeiro.descricao().contains("CARGA"), primeiro.descricao());

		resolver(partida, Partida.OPCAO_NAO_USAR);

		assertTrue(partida.preparacao().cartasGloria(J2).contains(tiroFrouxo),
				"recusar não consome a carta");
		Partida.DecisaoPendente segundo = partida.decisaoPendente();
		assertNotNull(segundo);
		assertTrue(segundo.id().startsWith(Partida.DECISAO_COMBATE_REACAO_IMPACTO), segundo.id());
		assertEquals(J2, segundo.jogadorId());
		assertTrue(segundo.descricao().contains("MASTROS"), segundo.descricao());

		resolver(partida, "CARTA-GLORIA-31@REFLETIR");

		assertEquals(1, partida.dano(J2, LocalImpacto.CARGA), "primeiro impacto permanece no alvo");
		assertEquals(0, partida.dano(J2, LocalImpacto.MASTROS), "segundo impacto cancelado no alvo");
		assertEquals(1, partida.dano(J1, LocalImpacto.MASTROS), "segundo impacto refletido ao atacante");
		assertTrue(partida.preparacao().cartasGloria(J2).isEmpty(), "carta consumida no uso");
		List<Partida.ImpactoCombate> impactos = partida.impactosCombateAtual();
		assertEquals(2, impactos.size());
		assertFalse(impactos.get(0).refletido());
		assertEquals(LocalImpacto.CARGA, impactos.get(0).localFinal());
		assertTrue(impactos.get(1).refletido());
		assertEquals(LocalImpacto.MASTROS, impactos.get(1).localFinal());
	}

	@Test
	void atacanteComCanhoesGiratoriosImpedeTiroFrouxoEImpactoOriginalPermanece() {
		Partida partida = partidaCombate(
				navio(4, 2, 2, 1, 4), navio(4, 4, 2, 1, 4),
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.DOIS);
		FixtureFase11.definirModificacoes(partida, J1, TipoModificacao.CANHOES_GIRATORIOS);
		Carta tiroFrouxo = carta("CARTA-GLORIA-31");
		partida.preparacao().adicionarCartaGloria(J2, tiroFrouxo);

		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");

		assertTrue(partida.decisaoPendente() == null
				|| !partida.decisaoPendente().id().startsWith(Partida.DECISAO_COMBATE_REACAO_IMPACTO),
				"a reação não é oferecida contra canhões giratórios");
		assertEquals(1, partida.dano(J2, LocalImpacto.MASTROS), "impacto original permanece no alvo");
		assertEquals(0, partida.dano(J1, LocalImpacto.MASTROS), "nada é refletido ao atacante");
		assertTrue(partida.preparacao().cartasGloria(J2).contains(tiroFrouxo), "carta não consumida");
		assertFalse(partida.impactosCombateAtual().get(0).refletido());
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J2.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("reação impedida")
						&& mensagem.texto().contains("Canhões giratórios")),
				"motivo da indisponibilidade registrado em mensagem privada");
		assertTrue(partida.eventos().stream()
				.noneMatch(evento -> "COMBATE_REACAO_GLORIA".equals(evento.acao())));
	}

	@Test
	void impactoRefletidoRespeitaAfundamentoDoAtacante() {
		Partida partida = partidaCombate(
				navio(4, 2, 2, 1, 4), navio(4, 4, 2, 1, 4),
				// J1 (3 dados): 1 sucesso; J2 (2 dados): 0 sucessos
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				// Localização do impacto: sucesso -> J2 escolhe o local
				FaceDado.SUCESSO_1);
		FixtureFase11.definirDanos(partida, J1, "CASCO", 3);
		partida.preparacao().adicionarCartaGloria(J2, carta("CARTA-GLORIA-31"));

		Combate combate = partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");

		Partida.DecisaoPendente escolhaLocal = partida.decisaoPendente();
		assertNotNull(escolhaLocal);
		assertTrue(escolhaLocal.id().startsWith("COMBATE_LOCAL_"), escolhaLocal.id());
		assertEquals(J2, escolhaLocal.jogadorId());
		resolver(partida, "CASCO");

		Partida.DecisaoPendente reacao = partida.decisaoPendente();
		assertNotNull(reacao);
		assertTrue(reacao.id().startsWith(Partida.DECISAO_COMBATE_REACAO_IMPACTO), reacao.id());
		assertTrue(reacao.descricao().contains("CASCO"), reacao.descricao());
		resolver(partida, "CARTA-GLORIA-31@REFLETIR");

		assertTrue(partida.capitaoMorto(J1), "atacante afundou com a reflexão");
		assertEquals(0, partida.dano(J2, LocalImpacto.CASCO), "alvo não recebeu o impacto cancelado");
		assertTrue(partida.impactosCombateAtual().stream()
				.anyMatch(impacto -> impacto.refletido() && J1.equals(impacto.alvoId())
						&& impacto.localFinal() == LocalImpacto.CASCO),
				"impacto refletido aplicado ao casco do atacante");
		assertTrue(combate.encerrado());
		assertEquals(Combate.Desfecho.VITORIA_NAVAL, combate.desfecho());
		assertEquals(J2, combate.vencedorId());
		assertEquals(J1, combate.perdedorId());
		assertTrue(partida.preparacao().cartasGloria(J2).stream()
				.noneMatch(carta -> "CARTA-GLORIA-31".equals(carta.id())),
				"carta de Tiro frouxo consumida");
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "COMBATE_IMPACTO".equals(evento.acao())
						&& evento.detalhePublico().contains("refletido ao atacante")));
	}

	@Test
	void impactoDePuasNaoAbreReacaoDeTiroFrouxoEAplicaImpactoNormal() {
		Partida partida = partidaCombate(
				navio(4, 2, 2, 1, 4), navio(4, 4, 1, 1, 4),
				FaceDado.UM, FaceDado.DOIS, FaceDado.UM,
				FaceDado.DOIS, FaceDado.UM,
				FaceDado.DOIS);
		FixtureFase11.definirModificacoes(partida, J1, TipoModificacao.PUAS);
		Carta tiroFrouxo = carta("CARTA-GLORIA-31");
		partida.preparacao().adicionarCartaGloria(J2, tiroFrouxo);

		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");
		resolver(partida, "FUGIR");
		resolver(partida, "FUGIR");
		Partida.DecisaoPendente puas = partida.decisaoPendente();
		assertNotNull(puas);
		assertEquals(J1, puas.jogadorId());
		assertEquals(List.of(Partida.OPCAO_USAR_PUAS, Partida.OPCAO_NAO_USAR), puas.opcoes());
		resolver(partida, Partida.OPCAO_USAR_PUAS);

		assertTrue(partida.decisaoPendente() == null
				|| !partida.decisaoPendente().id().startsWith(Partida.DECISAO_COMBATE_REACAO_IMPACTO),
				"impacto de Puas não abre a reação de Tiro frouxo");
		assertEquals(1, partida.dano(J2, LocalImpacto.MASTROS), "impacto de Puas aplicado normalmente");
		assertTrue(partida.preparacao().cartasGloria(J2).contains(tiroFrouxo), "carta permanece na mão");
		assertFalse(partida.eventos().stream()
				.anyMatch(evento -> "COMBATE_REACAO_GLORIA".equals(evento.acao())),
				"nenhuma reação de glória registrada");
		assertTrue(partida.impactosCombateAtual().stream().noneMatch(Partida.ImpactoCombate::refletido),
				"nenhum impacto refletido ao atacante");
	}

	@Test
	void tiroFrouxoContinuaCancelandoIconeDeImpactoNoAtaqueMercante() {
		Partida partida = FixtureFase09.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.DOIS, FaceDado.TRES),
				new FixtureFase09.CargaTeste(2, 2, 0, 0, 2, 0, 0),
				FixtureFase09.CargaTeste.simples(3), FixtureFase09.CargaTeste.simples(4));
		Carta tiroFrouxo = carta("CARTA-GLORIA-31");
		partida.preparacao().adicionarCartaGloria(J1, tiroFrouxo);
		partida.registrarMovimento(J1, "Z01", "");
		assertTrue(enviar(partida, J1, ObjetoJson.builder()
				.put("acao", Partida.ACAO_RASTREAR).put("alvo", "MERCADOR-Z01").build()).aplicado());
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);

		Partida.DecisaoPendente janela = partida.decisaoPendente();
		assertNotNull(janela);
		assertTrue(janela.id().startsWith("MERCANTE_GLORIA_ICONES_"), janela.id());
		assertTrue(janela.opcoes().contains("CARTA-GLORIA-31@MASTROS"), janela.opcoes().toString());

		resolver(partida, "CARTA-GLORIA-31@MASTROS");

		assertEquals(1, partida.dano(J1, LocalImpacto.MASTROS), "um de dois ícones de MASTROS ignorado");
		assertEquals(0, partida.dano(J1, LocalImpacto.CASCO));
		assertTrue(partida.preparacao().cartasGloria(J1).isEmpty(), "carta consumida no ataque mercante");
		Partida.Evento evento = partida.eventos().stream()
				.filter(item -> "ATAQUE_MERCANTE".equals(item.acao()))
				.reduce((anterior, atual) -> atual).orElseThrow();
		assertTrue(evento.detalhePublico().contains("ícones ignorados: MASTROS"),
				evento.detalhePublico());
	}
}
