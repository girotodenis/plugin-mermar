package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.AcaoPorto;

class AjudaContextualTest {

	private static AjudaContextual.Contexto contexto(AjudaContextual.Tela tela,
			AjudaContextual.EstadoPreparacao preparacao, AjudaContextual.EstadoPorto porto) {
		return new AjudaContextual.Contexto(false, false, false, tela, preparacao, false, "", "", false,
				"", true, true, 3, porto, "J2");
	}

	private static AjudaContextual.EstadoPorto portoAberto(int aba, boolean... flags) {
		boolean acaoUtilizada = flags.length > 0 && flags[0];
		boolean vendasBloqueadas = flags.length > 1 && flags[1];
		boolean compraEmAndamento = flags.length > 2 && flags[2];
		return new AjudaContextual.EstadoPorto(true, true, aba, acaoUtilizada, vendasBloqueadas,
				compraEmAndamento, List.of(), "Z01", "P01");
	}

	@Test
	void antesDaPartidaExplicaComoComecar() {
		AjudaContextual.Contexto c = new AjudaContextual.Contexto(false, true, false,
				AjudaContextual.Tela.TABULEIRO, null, false, "", "", false, "", false, false, 0, null, "");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(c);
		assertEquals("Antes da partida", conteudo.topico());
		assertTrue(conteudo.oQueFazer().contains("Sala de rede local"));
		assertTrue(conteudo.regra().contains("10 ouros"));
	}

	@Test
	void preparacaoEmLotePedeCapitaoEEmbarcacao() {
		AjudaContextual.EstadoPreparacao prep = new AjudaContextual.EstadoPreparacao(true, false, true,
				true, false, false);
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(contexto(
				AjudaContextual.Tela.TABULEIRO, prep, AjudaContextual.EstadoPorto.mar("")));
		assertEquals("Preparação — capitão e embarcação", conteudo.topico());
		assertTrue(conteudo.oQueFazer().contains("capitão do seu lote"));
		assertTrue(conteudo.oQueFazer().contains("Escuna ou Caravela"));
		assertTrue(conteudo.regra().contains("lote"));
		assertTrue(conteudo.regra().contains("secreta"));
	}

	@Test
	void preparacaoPorSorteioPedeApenasEmbarcacao() {
		AjudaContextual.EstadoPreparacao prep = new AjudaContextual.EstadoPreparacao(true, false, false,
				false, true, false);
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(contexto(
				AjudaContextual.Tela.TABULEIRO, prep, AjudaContextual.EstadoPorto.mar("")));
		assertEquals("Preparação — escolha da embarcação", conteudo.topico());
		assertTrue(conteudo.oQueFazer().contains("Sua embarcação"));
		assertTrue(conteudo.regra().contains("Escuna e Caravela"));
	}

	@Test
	void noMarMostraMovimentoAtracarEDesatracar() {
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(contexto(AjudaContextual.Tela.TABULEIRO,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z10")));
		assertEquals("No mapa (mar)", conteudo.topico());
		assertTrue(conteudo.oQueFazer().contains("Z10"));
		assertTrue(conteudo.oQueFazer().contains("Mover"));
		assertTrue(conteudo.regra().contains("Mover"));
		assertTrue(conteudo.regra().contains("Atracar"));
		assertTrue(conteudo.regra().contains("Desatracar"));
	}

	@Test
	void atracadoSemAcaoAbertaListaAcoesDePortoERegras() {
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(contexto(AjudaContextual.Tela.TABULEIRO,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.atracado("Z01", "P01")));
		assertEquals("No porto", conteudo.topico());
		assertTrue(conteudo.oQueFazer().contains("P01"));
		assertTrue(conteudo.oQueFazer().contains("Abrir ação de porto"));
		assertTrue(conteudo.oQueFazer().contains("Vender, Comprar"));
		assertTrue(conteudo.regra().contains("1 ação de porto por turno"));
		assertTrue(conteudo.regra().contains("Desatracar"));
	}

	@Test
	void abaVenderExplicaPrecosEDemanda() {
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(contexto(AjudaContextual.Tela.TABULEIRO,
				AjudaContextual.EstadoPreparacao.nenhuma(),
				portoAberto(AjudaContextual.ABA_PORTO_VENDER)));
		assertEquals("Vender mercadoria", conteudo.topico());
		assertTrue(conteudo.oQueFazer().contains("Vender selecionadas"));
		assertTrue(conteudo.regra().contains("6 ouros"));
		assertTrue(conteudo.regra().contains("troca a demanda"));
	}

	@Test
	void abaComprarExplicaConsultaDeOferta() {
		AjudaContextual.Conteudo semConsulta = AjudaContextual.para(contexto(AjudaContextual.Tela.TABULEIRO,
				AjudaContextual.EstadoPreparacao.nenhuma(),
				portoAberto(AjudaContextual.ABA_PORTO_COMPRAR)));
		assertEquals("Comprar mercadoria", semConsulta.topico());
		assertTrue(semConsulta.oQueFazer().contains("Consultar oferta"));
		assertTrue(semConsulta.regra().contains("oferta secreta"));

		AjudaContextual.Conteudo comConsulta = AjudaContextual.para(contexto(AjudaContextual.Tela.TABULEIRO,
				AjudaContextual.EstadoPreparacao.nenhuma(),
				portoAberto(AjudaContextual.ABA_PORTO_COMPRAR, false, false, true)));
		assertTrue(comConsulta.oQueFazer().contains("oferta já está aberta"));
		assertTrue(comConsulta.oQueFazer().contains("Comprar selecionadas"));
	}

	@Test
	void abaTripulacaoRumorExplicaObterRumor() {
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(contexto(AjudaContextual.Tela.TABULEIRO,
				AjudaContextual.EstadoPreparacao.nenhuma(),
				portoAberto(AjudaContextual.ABA_PORTO_TRIPULACAO)));
		assertEquals("Tripulação, missão e rumor", conteudo.topico());
		assertTrue(conteudo.oQueFazer().contains("Obter rumor"));
		assertTrue(conteudo.regra().contains("2 ouros"));
		assertTrue(conteudo.regra().contains("Influência"));
		assertTrue(conteudo.regra().contains("limite"));
	}

	@Test
	void telaObterRumorTemAjudaPropria() {
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(contexto(
				AjudaContextual.Tela.OBTER_RUMOR, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.atracado("Z01", "P01")));
		assertEquals("Obter rumor", conteudo.topico());
		assertTrue(conteudo.oQueFazer().contains("MANTER RUMOR ATUAL"));
		assertTrue(conteudo.regra().contains("2 ouros"));
	}

	@Test
	void telasDedicadasDeCompraEVendaTemAjudaPropria() {
		AjudaContextual.Conteudo compra = AjudaContextual.para(contexto(
				AjudaContextual.Tela.COMPRA, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.atracado("Z01", "P01")));
		assertEquals("Comprar mercadoria", compra.topico());
		assertTrue(compra.oQueFazer().contains("CONFIRMAR COMPRA"));

		AjudaContextual.Conteudo venda = AjudaContextual.para(contexto(
				AjudaContextual.Tela.VENDA, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.atracado("Z01", "P01")));
		assertEquals("Vender mercadoria", venda.topico());
		assertTrue(venda.oQueFazer().contains("CONFIRMAR VENDA"));
	}

	@Test
	void decisaoSaqueEEncerramentoMudamOContexto() {
		AjudaContextual.Contexto decisao = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true, "COMBATE_DECLARACAO", "Declare uma ação",
				false, "", true, true, 3, AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		AjudaContextual.Conteudo conteudoDecisao = AjudaContextual.para(decisao);
		assertEquals("Decisão pendente", conteudoDecisao.topico());
		assertTrue(conteudoDecisao.regra().contains("Combate naval"));

		AjudaContextual.Contexto saque = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, false, "", "", true, "", true, true, 3,
				AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		assertEquals("Saque pendente", AjudaContextual.para(saque).topico());

		AjudaContextual.Contexto encerrada = new AjudaContextual.Contexto(false, false, true,
				AjudaContextual.Tela.TABULEIRO, null, false, "", "", false, "", false, false, 0, null, "");
		assertEquals("Partida encerrada", AjudaContextual.para(encerrada).topico());
	}

	@Test
	void aguardandoDecisaoDeOutroJogadorExplicaBloqueio() {
		AjudaContextual.Contexto c = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, false, "", "", false, "J3", false, false, 0,
				AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(c);
		assertTrue(conteudo.topico().contains("J3"));
		assertTrue(conteudo.oQueFazer().contains("J3"));
		assertTrue(conteudo.regra().contains("não são aceitos"));
	}

	@Test
	void atividadeJaUsadaNoPortoAlteraOrientacao() {
		AjudaContextual.EstadoPorto porto = new AjudaContextual.EstadoPorto(true, true,
				AjudaContextual.ABA_PORTO_VENDER, false, false, false,
				List.of(AcaoPorto.ATIVIDADE_VENDER), "Z01", "P01");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(contexto(
				AjudaContextual.Tela.TABULEIRO, AjudaContextual.EstadoPreparacao.nenhuma(), porto));
		assertTrue(conteudo.oQueFazer().contains("já foi usada nesta ação de porto"));
	}
}
