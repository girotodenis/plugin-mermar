package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/** Garante que os pontos de decisão da Sessão 01 mantêm o padrão atual e distinguem as hipóteses. */
class PoliticasDecisaoTest {

	@Test
	void im05RevelacaoDoPortoTemPadraoAtualEHipoteseAlternativa() {
		assertEquals(PoliticaRevelacaoPorto.REVELAR_DEMANDA_E_MODIFICACAO_AO_ABRIR,
				PoliticaRevelacaoPorto.PADRAO);
		assertTrue(PoliticaRevelacaoPorto.PADRAO.revelarDemandaAoAbrir());
		assertTrue(PoliticaRevelacaoPorto.PADRAO.revelarModificacaoAoAbrir());
		assertFalse(PoliticaRevelacaoPorto.PADRAO.revelarDemandaNaVenda());

		PoliticaRevelacaoPorto alternativa = PoliticaRevelacaoPorto.MANTER_DEMANDA_OCULTA_ATE_VENDA;
		assertFalse(alternativa.revelarDemandaAoAbrir());
		assertTrue(alternativa.revelarModificacaoAoAbrir());
		assertTrue(alternativa.revelarDemandaNaVenda());
	}

	@Test
	void im06DescarteDeCargaExcedenteMantemPrimeirasEPermiteEscolhaManual() {
		assertEquals(PoliticaDescarteCarga.AUTOMATICO_MANTEM_PRIMEIRAS, PoliticaDescarteCarga.PADRAO);
		assertFalse(PoliticaDescarteCarga.PADRAO.exigeEscolhaManual());
		assertEquals(List.of(0, 1), PoliticaDescarteCarga.PADRAO.indicesMantidos(3, 2, null));

		PoliticaDescarteCarga manual = PoliticaDescarteCarga.ESCOLHA_MANUAL;
		assertTrue(manual.exigeEscolhaManual());
		assertThrows(IllegalStateException.class, () -> manual.indicesMantidos(3, 2, null));
		assertEquals(List.of(2, 0), manual.indicesMantidos(3, 2, List.of(2, 0)));
	}

	@Test
	void im10TrocaDeNavioLimitaTripulacaoEAplicaValorPadraoSemExcecoes() {
		assertEquals(PoliticaTrocaNavio.PADRAO_TABELA_8_3, PoliticaTrocaNavio.PADRAO);
		assertTrue(PoliticaTrocaNavio.PADRAO.resolveAutomaticamente());
		assertEquals(2, PoliticaTrocaNavio.PADRAO.tripulacaoTransferida(4, 2));
		assertEquals(2, PoliticaTrocaNavio.PADRAO.tripulacaoTransferida(2, 5));
		assertEquals(6, PoliticaTrocaNavio.PADRAO.valorVendaNavio(5, 2, 1));
		assertEquals(0, PoliticaTrocaNavio.PADRAO.valorVendaNavio(5, 0, 9));

		PoliticaTrocaNavio alternativa = PoliticaTrocaNavio.EXIGIR_REGRA_DE_EXCEDENTE_E_VALOR;
		assertFalse(alternativa.resolveAutomaticamente());
		assertThrows(IllegalStateException.class, () -> alternativa.tripulacaoTransferida(4, 2));
		assertThrows(IllegalStateException.class, () -> alternativa.valorVendaNavio(5, 2, 1));
	}

	@Test
	void im11TripulantesPerdidosDefinemSeVagasContinuamRecrutaveis() {
		assertEquals(PoliticaTripulantesPerdidos.VAGAS_ABERTAS_PARA_RECRUTAMENTO,
				PoliticaTripulantesPerdidos.PADRAO);
		assertTrue(PoliticaTripulantesPerdidos.PADRAO.permitePreencherVagas());
		assertEquals(3, PoliticaTripulantesPerdidos.PADRAO.vagasDisponiveis(4, 1));

		PoliticaTripulantesPerdidos alternativa = PoliticaTripulantesPerdidos.PERDA_BLOQUEIA_RECRUTAMENTO;
		assertFalse(alternativa.permitePreencherVagas());
		assertEquals(0, alternativa.vagasDisponiveis(4, 1));
	}

	@Test
	void im18CargasExcedentesDoAtaqueMercanteMantemOrdemEPermitemEscolhaManual() {
		assertEquals(PoliticaCargasAtaqueMercante.MANTER_PRIMEIRAS_NA_ORDEM,
				PoliticaCargasAtaqueMercante.PADRAO);
		assertFalse(PoliticaCargasAtaqueMercante.PADRAO.exigeEscolhaManual());
		assertEquals(List.of(0, 1), PoliticaCargasAtaqueMercante.PADRAO.indicesMantidos(3, 2, null));

		PoliticaCargasAtaqueMercante manual = PoliticaCargasAtaqueMercante.ESCOLHA_MANUAL;
		assertThrows(IllegalStateException.class, () -> manual.indicesMantidos(3, 2, null));
		assertEquals(List.of(2, 1), manual.indicesMantidos(3, 2, List.of(2, 1)));
	}

	@Test
	void im27GastoDeOuroEnterradoRestritoAoPortoDeOrigemComHipoteseAlternativaBloqueada() {
		assertEquals(PoliticaOuroEnterrado.SOMENTE_PORTO_ORIGEM, PoliticaOuroEnterrado.PADRAO);
		assertTrue(PoliticaOuroEnterrado.PADRAO.usaRegraAtual());
		assertTrue(OuroEnterrado.podeUsarOuroEnterrado("P01", "P01"));
		assertTrue(OuroEnterrado.podeUsarOuroEnterrado("P01", "P01", TipoGastoOuro.COMPRA_CARGA));
		assertTrue(OuroEnterrado.podeUsarOuroEnterrado("P01", "P01", TipoGastoOuro.MODIFICACAO));
		assertTrue(OuroEnterrado.podeUsarOuroEnterrado("P01", "P01", TipoGastoOuro.REPARO));
		assertFalse(OuroEnterrado.podeUsarOuroEnterrado("P02", "P01"));
		assertFalse(OuroEnterrado.podeUsarOuroEnterrado("P02", "P01", TipoGastoOuro.COMPRA_CARGA));
		assertTrue(OuroEnterrado.podeEnterrar("P01", "P01"));
		assertFalse(OuroEnterrado.podeEnterrar("P02", "P01"));

		PoliticaOuroEnterrado alternativa = PoliticaOuroEnterrado.EXIGIR_TABELA_LOCAL_E_TIPO;
		assertFalse(alternativa.usaRegraAtual());
		assertThrows(IllegalStateException.class,
				() -> alternativa.permiteGasto("P01", "P01", TipoGastoOuro.COMPRA_CARGA));
		assertThrows(IllegalStateException.class, () -> alternativa.permiteEnterro("P01", "P01"));
	}
}
