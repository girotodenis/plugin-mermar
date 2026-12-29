package com.dsg.nexusmod.mermar.dominio.efeito.modificacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.TipoModificacao;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class RegistroModificacoesTest {

	private static final Set<TipoModificacao> TIPOS_COM_COMPORTAMENTO = Set.of(
			TipoModificacao.DORMITORIOS_EXTRAS,
			TipoModificacao.VELAS_E_AMARRACOES_AVANCADAS,
			TipoModificacao.CASCO_REFORCADO,
			TipoModificacao.PORAO_ESTENDIDO,
			TipoModificacao.PUAS,
			TipoModificacao.ABERTURA_PARA_CANHAO_EXTRA,
			TipoModificacao.CANHOES_GIRATORIOS,
			TipoModificacao.ARMAS_DE_LONGO_ALCANCE);

	@Test
	void registroContemSomenteTiposComComportamentoConcreto() {
		RegistroModificacoes registro = RegistroModificacoes.PADRAO;
		assertEquals(TIPOS_COM_COMPORTAMENTO, registro.tipos());
		for (TipoModificacao tipo : TipoModificacao.values()) {
			assertEquals(TIPOS_COM_COMPORTAMENTO.contains(tipo), registro.contem(tipo), tipo.name());
		}
		assertTrue(registro.capacidade(TipoModificacao.CANHOES_GIRATORIOS,
				EfeitoCombateAbordagemModificacao.class).isPresent());
		assertTrue(registro.capacidade(TipoModificacao.ARMAS_DE_LONGO_ALCANCE,
				DisparoAntesPrimeiraRodadaModificacao.class).isPresent());
		assertFalse(registro.contem(null));
		assertTrue(registro.obter(null).isEmpty());
		assertTrue(registro.capacidade(null, AplicacaoNavioModificacao.class).isEmpty());
	}

	@Test
	void capacidadesDeAtributoCobremSomenteOsQuatroTiposEsperados() {
		RegistroModificacoes registro = RegistroModificacoes.PADRAO;
		for (TipoModificacao tipo : List.of(TipoModificacao.DORMITORIOS_EXTRAS,
				TipoModificacao.VELAS_E_AMARRACOES_AVANCADAS,
				TipoModificacao.PORAO_ESTENDIDO,
				TipoModificacao.ABERTURA_PARA_CANHAO_EXTRA)) {
			assertTrue(registro.capacidade(tipo, AplicacaoNavioModificacao.class).isPresent(), tipo.name());
		}
		assertTrue(registro.capacidade(TipoModificacao.CASCO_REFORCADO,
				AplicacaoNavioModificacao.class).isEmpty());
		assertTrue(registro.capacidade(TipoModificacao.PUAS,
				AplicacaoNavioModificacao.class).isEmpty());
		assertEquals(4, registro.capacidades(AplicacaoNavioModificacao.class).size());
	}

	@Test
	void cascoReforcadoExpoeAbsorcaoEReativacaoComParametrosDoCatalogo() {
		RegistroModificacoes registro = RegistroModificacoes.PADRAO;
		AbsorcaoImpactoModificacao absorcao = registro
				.capacidade(TipoModificacao.CASCO_REFORCADO, AbsorcaoImpactoModificacao.class).orElseThrow();
		ReativacaoModificacao reativacao = registro
				.capacidade(TipoModificacao.CASCO_REFORCADO, ReativacaoModificacao.class).orElseThrow();
		Map<String, String> parametrosCatalogo = CatalogoXml.carregar()
				.parametrosModificacao(TipoModificacao.CASCO_REFORCADO);

		assertTrue(reativacao.regraConfirmada(parametrosCatalogo));
		assertTrue(absorcao.ativo(parametrosCatalogo, false));
		assertFalse(absorcao.ativo(parametrosCatalogo, true));
		assertFalse(reativacao.regraConfirmada(Map.of()));
		assertFalse(reativacao.regraConfirmada(Map.of("absorve-impacto", "0")));
		assertFalse(reativacao.regraConfirmada(Map.of("absorve-impacto", "invalido")));
		assertEquals(TipoModificacao.CUSTO_REATIVACAO_CASCO,
				reativacao.custoReativacao(parametrosCatalogo));
		assertEquals(5, reativacao.custoReativacao(Map.of("custo-reativacao", "5")));
		assertEquals(0, reativacao.custoReativacao(Map.of("custo-reativacao", "-2")));
		assertEquals("cascoReforcadoUsado", absorcao.chaveEstadoUsado());
	}

	@Test
	void puasExpoeCapacidadeDeCombateSemRegistrarTiposPendentes() {
		RegistroModificacoes registro = RegistroModificacoes.PADRAO;
		assertTrue(registro.capacidade(TipoModificacao.PUAS, PuasCombateModificacao.class).isPresent());
		assertTrue(registro.capacidadeDeAlguma(
				List.of(TipoModificacao.PORAO_ESTENDIDO, TipoModificacao.PUAS),
				PuasCombateModificacao.class).isPresent());
		assertTrue(registro.capacidadeDeAlguma(
				List.of(TipoModificacao.PORAO_ESTENDIDO),
				PuasCombateModificacao.class).isEmpty());
		assertTrue(registro.capacidadeDeAlguma(null, PuasCombateModificacao.class).isEmpty());
		for (TipoModificacao tipo : TipoModificacao.values()) {
			assertEquals(tipo == TipoModificacao.PUAS,
					registro.capacidade(tipo, PuasCombateModificacao.class).isPresent(), tipo.name());
		}
	}
}
