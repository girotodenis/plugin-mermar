package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.aplicacao.previsao.ContextoOperacaoPorto;
import com.dsg.nexusmod.mermar.aplicacao.previsao.Disponibilidade;
import com.dsg.nexusmod.mermar.aplicacao.previsao.PrevisaoCombate;
import com.dsg.nexusmod.mermar.aplicacao.previsao.PrevisaoEstaleiro;
import com.dsg.nexusmod.mermar.aplicacao.previsao.PrevisaoMissao;
import com.dsg.nexusmod.mermar.aplicacao.previsao.PrevisaoPorto;
import com.dsg.nexusmod.mermar.aplicacao.previsao.PrevisaoRumor;

class PrevisoesTest {

	private static ContextoOperacaoPorto contexto(boolean conectado, boolean encerrada, String meuId,
			String jogadorAtivo, int acoes, boolean acaoPortoAberta, String aguardando,
			boolean decisaoPendente, boolean emPorto, Set<String> atividades, boolean compraEmAndamento,
			boolean vendasBloqueadas, int ouro, int capacidade, int carga) {
		return new ContextoOperacaoPorto(conectado, encerrada, meuId, jogadorAtivo, acoes,
				acaoPortoAberta, aguardando, decisaoPendente, emPorto, "P01", atividades,
				compraEmAndamento, vendasBloqueadas, ouro, capacidade, carga);
	}

	private static ContextoOperacaoPorto valido() {
		return contexto(true, false, "J1", "J1", 3, false, "", false, true, Set.of(),
				false, false, 10, 3, 1);
	}

	private static void assertBloqueado(Disponibilidade disponibilidade, String codigo) {
		assertFalse(disponibilidade.disponivel());
		assertEquals(codigo, disponibilidade.codigo());
		assertFalse(disponibilidade.motivo().isBlank());
	}

	@Test
	void disponibilidadeDoPortoDistinguePrevisaoDeValidacaoFinal() {
		assertTrue(PrevisaoPorto.operacao(valido()).disponivel());
		assertTrue(PrevisaoPorto.operacao(contexto(true, false, "J1", "J1", 0, true, "", false, true,
				Set.of(), false, false, 10, 3, 1)).disponivel(),
				"a ação de porto já aberta continua prevista disponível sem ações restantes");

		assertBloqueado(PrevisaoPorto.operacao(null), "SEM_ESTADO");
		assertBloqueado(PrevisaoPorto.operacao(contexto(false, false, "J1", "J1", 3, false, "", false,
				true, Set.of(), false, false, 10, 3, 1)), "SEM_CONEXAO");
		assertBloqueado(PrevisaoPorto.operacao(contexto(true, true, "J1", "J1", 3, false, "", false,
				true, Set.of(), false, false, 10, 3, 1)), "PARTIDA_ENCERRADA");
		assertBloqueado(PrevisaoPorto.operacao(contexto(true, false, "", "J1", 3, false, "", false,
				true, Set.of(), false, false, 10, 3, 1)), "AGUARDANDO_ESTADO");
		assertBloqueado(PrevisaoPorto.operacao(contexto(true, false, "J1", "J1", 3, false, "", true,
				true, Set.of(), false, false, 10, 3, 1)), "DECISAO_PENDENTE");
		assertBloqueado(PrevisaoPorto.operacao(contexto(true, false, "J1", "J2", 3, false, "", false,
				true, Set.of(), false, false, 10, 3, 1)), "FORA_DO_TURNO");
		assertBloqueado(PrevisaoPorto.operacao(contexto(true, false, "J1", "J1", 3, false, "", false,
				false, Set.of(), false, false, 10, 3, 1)), "FORA_DO_PORTO");

		assertBloqueado(PrevisaoPorto.venda(contexto(true, false, "J1", "J1", 3, false, "", false,
				true, Set.of(), false, true, 10, 3, 1)), "VENDAS_BLOQUEADAS");
		assertBloqueado(PrevisaoPorto.venda(contexto(true, false, "J1", "J1", 3, false, "", false,
				true, Set.of(), true, false, 10, 3, 1)), "COMPRA_EM_ANDAMENTO");
		assertBloqueado(PrevisaoPorto.venda(contexto(true, false, "J1", "J1", 3, false, "", false,
				true, Set.of(AcaoPorto.ATIVIDADE_VENDER), false, false, 10, 3, 1)), "ATIVIDADE_REPETIDA");

		assertBloqueado(PrevisaoPorto.consultaCompra(contexto(true, false, "J1", "J1", 3, false, "", false,
				true, Set.of(AcaoPorto.ATIVIDADE_COMPRAR), false, false, 10, 3, 1)), "ATIVIDADE_REPETIDA");
		assertBloqueado(PrevisaoPorto.consultaCompra(contexto(true, false, "J1", "J1", 3, false, "", false,
				true, Set.of(), true, false, 10, 3, 1)), "OFERTA_JA_CONSULTADA");
		assertBloqueado(PrevisaoPorto.confirmarCompra(valido()), "OFERTA_NAO_CONSULTADA");

		assertBloqueado(PrevisaoPorto.adicionarCargaCompra(valido(), false, 3, 0, 0, 1),
				"OFERTA_NAO_CONSULTADA");
		assertBloqueado(PrevisaoPorto.adicionarCargaCompra(valido(), true, 2, 2, 2, 1), "LIMITE_OFERTA");
		assertBloqueado(PrevisaoPorto.adicionarCargaCompra(valido(), true, 3, 0, 2, 1), "PORAO_CHEIO");
		assertTrue(PrevisaoPorto.adicionarCargaCompra(valido(), true, 3, 2, 2, -1).disponivel(),
				"reduzir seleção não exige espaço livre");
		assertTrue(PrevisaoPorto.temMercadoriaParaVender(List.of("CARGA-01")));
		assertFalse(PrevisaoPorto.temMercadoriaParaVender(List.of(" ")));
		assertFalse(PrevisaoPorto.temMercadoriaParaVender(null));

		// A previsão orienta a tela, mas o agregado continua recusando a venda sem carga.
		Partida partida = FixtureFase07.partida();
		assertTrue(PrevisaoPorto.operacao(valido()).disponivel());
		RegraJogoException recusa = org.junit.jupiter.api.Assertions.assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 1, ComandoJogo.de(
						com.dsg.nexusmod.mermar.dominio.json.ObjetoJson.builder()
								.put("acao", Partida.ACAO_PORTO)
								.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
								.put("cargas", com.dsg.nexusmod.mermar.dominio.json.ListaJson.ofStrings(
										List.of("CARGA-01")))
								.build())));
		assertEquals(RegraJogoException.VENDA_INVALIDA, recusa.codigo());
	}

	@Test
	void regrasDeComercioEMenuSaoCompartilhadas() {
		assertEquals(3, PrevisaoPorto.precoVendaUnitario(false));
		assertEquals(6, PrevisaoPorto.precoVendaUnitario(true));
		assertEquals(RegrasComercioPorto.PRECO_VENDA_BASE, PrevisaoPorto.precoVendaUnitario(false));
		assertEquals(9, PrevisaoPorto.custoCompra(3, 3));
		assertEquals(12, PrevisaoPorto.totalVenda(2, true));
		assertEquals(3, PrevisaoPorto.precoCompraUnitario(InterpretacaoPrecoCompra.OFERTA, 1, 1));
		assertEquals(2, PrevisaoPorto.precoCompraUnitario(InterpretacaoPrecoCompra.OFERTA, 2, 1));
		assertEquals(1, PrevisaoPorto.precoCompraUnitario(InterpretacaoPrecoCompra.COMPRA, 1, 3));

		assertBloqueado(PrevisaoPorto.venderNoMenu(true, true), "ATIVIDADE_REPETIDA");
		assertBloqueado(PrevisaoPorto.venderNoMenu(false, false), "PORAO_VAZIO");
		assertTrue(PrevisaoPorto.venderNoMenu(false, true).disponivel());
		assertBloqueado(PrevisaoPorto.recrutarNoMenu(true, true, 2, 1), "ATIVIDADE_REPETIDA");
		assertBloqueado(PrevisaoPorto.recrutarNoMenu(false, true, 2, 2), "TRIPULACAO_COMPLETA");
		assertTrue(PrevisaoPorto.recrutarNoMenu(false, false, 2, 2).disponivel());
		assertBloqueado(PrevisaoPorto.reivindicarMissaoNoMenu(true, 1), "ATIVIDADE_REPETIDA");
		assertBloqueado(PrevisaoPorto.reivindicarMissaoNoMenu(false, 0), "SEM_MISSAO");
		assertTrue(PrevisaoPorto.reivindicarMissaoNoMenu(false, 1).disponivel());
	}

	@Test
	void estaleiroReutilizaFormulasEClassificacoesAutoritativas() {
		assertEquals(RegrasEstaleiro.CUSTO_REPARO_POR_PONTO, PrevisaoEstaleiro.custoReparoPorPonto());
		assertEquals(4, PrevisaoEstaleiro.custoReparo(3, 1));
		assertEquals(0, PrevisaoEstaleiro.custoReparo(1, 2));
		assertEquals(6, PrevisaoEstaleiro.custoReparo(3, 0));
		assertEquals(RegrasEstaleiro.CUSTO_MODIFICACAO_PADRAO, PrevisaoEstaleiro.custoModificacaoPadrao());
		assertEquals(RegrasEstaleiro.CUSTO_COMPRA_ARMA_PADRAO, PrevisaoEstaleiro.custoCompraArma());
		assertEquals(RegrasEstaleiro.VALOR_VENDA_ARMA, PrevisaoEstaleiro.valorVendaArma());
		assertEquals(RegrasEstaleiro.limiteModificacoes(), PrevisaoEstaleiro.limiteModificacoes());
		assertEquals(2, PrevisaoEstaleiro.custoRecrutamentoPorTripulante());
		assertEquals(5, RegrasEstaleiro.valorVendaNavio(TipoNavio.ESCUNA, 0, 0));
		assertEquals(6, RegrasEstaleiro.valorVendaNavio(TipoNavio.ESCUNA, 2, 1));
		assertEquals(5, PrevisaoEstaleiro.custoNavio(TipoNavio.CARAVELA, 5));
		assertEquals(0, PrevisaoEstaleiro.custoNavio(TipoNavio.CARAVELA, 99));
		assertEquals(1, RegrasEstaleiro.custoCompraArma(true));
		assertEquals(3, RegrasEstaleiro.custoCompraArma(false));
		assertEquals(4, RegrasEstaleiro.custoRecrutamento(2));
		assertEquals(3, RegrasEstaleiro.custoCompraNavio(5, 5, 3));

		assertBloqueado(PrevisaoEstaleiro.comprarNavio(null, TipoNavio.ESCUNA), "NAVIO_INVALIDO");
		assertBloqueado(PrevisaoEstaleiro.comprarNavio(TipoNavio.MAN_O_WAR, TipoNavio.ESCUNA),
				"NAVIO_NAO_COMPRAVEL");
		assertBloqueado(PrevisaoEstaleiro.comprarNavio(TipoNavio.ESCUNA, TipoNavio.ESCUNA), "NAVIO_ATUAL");
		assertTrue(PrevisaoEstaleiro.comprarNavio(TipoNavio.FRAGATA, TipoNavio.ESCUNA).disponivel());

		assertBloqueado(PrevisaoEstaleiro.modificar(false, null, null, false, false, 0),
				"MODIFICACAO_INVALIDA");
		assertBloqueado(PrevisaoEstaleiro.modificar(true, TipoModificacao.PORAO_ESTENDIDO,
				TipoModificacao.PORAO_ESTENDIDO, true, false, 0), "MODIFICACAO_DUPLICADA");
		assertBloqueado(PrevisaoEstaleiro.modificar(false, null, TipoModificacao.PORAO_ESTENDIDO,
				false, false, 0), "MODIFICACAO_INDISPONIVEL");
		assertBloqueado(PrevisaoEstaleiro.modificar(true, TipoModificacao.PORAO_ESTENDIDO,
				TipoModificacao.PORAO_ESTENDIDO, false, true, 0), "LIMITE_ATRIBUTO");
		assertBloqueado(PrevisaoEstaleiro.modificar(true, TipoModificacao.PORAO_ESTENDIDO,
				TipoModificacao.PORAO_ESTENDIDO, false, false, 999), "LIMITE_MODIFICACOES");
		assertTrue(PrevisaoEstaleiro.modificar(true, TipoModificacao.PORAO_ESTENDIDO,
				TipoModificacao.PORAO_ESTENDIDO, false, false, 0).disponivel());
	}

	@Test
	void combateRumorEMissaoReutilizamRegrasAutoritativas() {
		assertEquals(List.of("ATIRAR"), PrevisaoCombate.acoesLegais(1, false, false, true, 2));
		assertEquals(List.of("ATIRAR", "ABORDAR", "FUGIR"),
				PrevisaoCombate.acoesLegais(2, false, false, true, 2));
		assertEquals(List.of("ATIRAR"), PrevisaoCombate.acoesLegais(2, true, true, false, 1));
		assertTrue(PrevisaoCombate.acao("atirar", 1, false, false, true, 0).disponivel());
		assertBloqueado(PrevisaoCombate.acao("ATIRAR", 2, false, false, true, 0), "COMBATE_SEM_CANHOES");
		assertBloqueado(PrevisaoCombate.acao("ABORDAR", 1, false, false, true, 2),
				"COMBATE_PRIMEIRA_RODADA");
		assertBloqueado(PrevisaoCombate.acao("FUGIR", 2, true, false, true, 2),
				"COMBATE_MASTROS_DESTRUIDOS");
		assertBloqueado(PrevisaoCombate.acao("ABORDAR", 2, false, true, true, 2),
				"COMBATE_SEM_TRIPULACAO");
		assertBloqueado(PrevisaoCombate.acao("FUGIR", 2, false, false, false, 2),
				"COMBATE_FUGA_PROIBIDA");
		assertBloqueado(PrevisaoCombate.acao("DANÇAR", 2, false, false, true, 2),
				"COMBATE_ACAO_INVALIDA");

		assertBloqueado(PrevisaoCombate.resolverDecisao(null, "J1", "J1", false), "SEM_DECISAO_COMBATE");
		assertBloqueado(PrevisaoCombate.resolverDecisao("D-1", "J1", "J1", false), "SEM_DECISAO_COMBATE");
		assertBloqueado(PrevisaoCombate.resolverDecisao("COMBATE_1", "J1", "J1", true),
				"COMBATE_ENCERRADO");
		assertBloqueado(PrevisaoCombate.resolverDecisao("COMBATE_1", "J2", "J1", false),
				"NAO_E_MINHA_DECISAO");
		assertTrue(PrevisaoCombate.resolverDecisao("COMBATE_1", "J1", "J1", false).disponivel());
		assertTrue(PrevisaoCombate.resolverDecisao("COMBATE_1", "", "", false).disponivel());

		assertEquals(RegrasRumor.CUSTO_RUMOR, PrevisaoRumor.custoObterRumor(false, false, false));
		assertEquals(0, PrevisaoRumor.custoObterRumor(true, false, false));
		assertEquals(0, PrevisaoRumor.custoObterRumor(false, true, false));
		assertEquals(0, PrevisaoRumor.custoObterRumor(false, false, true));
		assertBloqueado(PrevisaoRumor.obterRumor(true, false, true, false, true, 10, 2, false),
				"PARTIDA_ENCERRADA");
		assertBloqueado(PrevisaoRumor.obterRumor(true, false, true, true, false, 10, 2, false),
				"DECISAO_PENDENTE");
		assertBloqueado(PrevisaoRumor.obterRumor(true, false, false, false, false, 10, 2, false),
				"FORA_DO_TURNO");
		assertBloqueado(PrevisaoRumor.obterRumor(false, false, true, false, false, 10, 2, false),
				"FORA_DO_PORTO");
		assertBloqueado(PrevisaoRumor.obterRumor(true, true, true, false, false, 10, 2, false),
				"ATIVIDADE_REPETIDA");
		assertBloqueado(PrevisaoRumor.obterRumor(true, false, true, false, false, 10, 2, true),
				"CONTEUDO_INSUFICIENTE");
		assertBloqueado(PrevisaoRumor.obterRumor(true, false, true, false, false, 1, 2, false),
				"OURO_INSUFICIENTE");
		assertTrue(PrevisaoRumor.obterRumor(true, false, true, false, false, 2, 2, false).disponivel());
		assertTrue(PrevisaoRumor.investigaRastreando(" rastrear "));
		assertFalse(PrevisaoRumor.investigaRastreando("INVESTIGAR"));
		assertEquals("RASTREAR", PrevisaoRumor.operacaoInvestigacaoRumor("RASTREAR"));
		assertEquals("INVESTIGAR", PrevisaoRumor.operacaoInvestigacaoRumor(null));

		assertTrue(PrevisaoMissao.usaRastrearNoMar("rastrear_no_mar"));
		assertFalse(PrevisaoMissao.usaRastrearNoMar("CONCLUIR"));
		assertEquals("PROGRESSO", PrevisaoMissao.operacaoPorto("PROGRESSO_EM_PORTOS", 1, 3));
		assertEquals("CONCLUIR", PrevisaoMissao.operacaoPorto("PROGRESSO_EM_PORTOS", 3, 3));
		assertEquals("CONCLUIR", PrevisaoMissao.operacaoPorto("OUTRA", 0, 3));
	}
}
