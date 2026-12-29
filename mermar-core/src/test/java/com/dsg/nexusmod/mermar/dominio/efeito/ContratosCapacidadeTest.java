package com.dsg.nexusmod.mermar.dominio.efeito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.TipoEspecialista;
import com.dsg.nexusmod.mermar.dominio.TipoModificacao;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.EfeitoPosBatalhaEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.EfeitoVendaEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.ImunidadeEfeitoEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.ImunidadeMalandragemEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.RegistroEspecialistas;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.OPerito;
import com.dsg.nexusmod.mermar.dominio.efeito.modificacao.AbsorcaoImpactoModificacao;
import com.dsg.nexusmod.mermar.dominio.efeito.modificacao.EfeitoCombateAbordagemModificacao;
import com.dsg.nexusmod.mermar.dominio.efeito.modificacao.RegistroModificacoes;

class ContratosCapacidadeTest {

	@Test
	void registroDeGloriaResolveCapacidadesExistentesEDeclaraAusentesComoVazio() {
		var gloria = RegistroEfeitos.PADRAO.gloria();
		assertTrue(gloria.obter(EfeitoCarta.TIRO_FROUXO, EfeitoAtaqueMercante.class).isPresent());
		assertTrue(gloria.obter(EfeitoCarta.NEBLINA, EfeitoInicioCombate.class).isPresent());
		assertTrue(gloria.obter(EfeitoCarta.PRESA_FACIL, EfeitoMitigacaoAtaqueMercante.class).isPresent());
		assertTrue(gloria.obter(EfeitoCarta.PRESA_FACIL, EfeitoAtaqueMercante.class).isEmpty());
		EfeitoMitigacaoAtaqueMercante mitigacaoPresa = gloria
				.obter(EfeitoCarta.PRESA_FACIL, EfeitoMitigacaoAtaqueMercante.class).orElseThrow();
		assertEquals(5, mitigacaoPresa.limiteDados());
		assertEquals(3, mitigacaoPresa.dadosMitigacao(3));
		assertEquals(5, mitigacaoPresa.dadosMitigacao(7));
		assertTrue(gloria.obter(EfeitoCarta.CONTRABANDO, EfeitoVenda.class).isPresent());
		assertTrue(gloria.obter(EfeitoCarta.MOTIM, EfeitoRecebimentoOuro.class).isPresent());
		EfeitoPosBatalha diario = gloria
				.obter(EfeitoCarta.DIARIO_DO_CAPITAO, EfeitoPosBatalha.class).orElseThrow();
		assertEquals(Set.of(EfeitoPosBatalha.Momento.APOS_ATAQUE_MERCANTE,
				EfeitoPosBatalha.Momento.APOS_COMBATE_TRIPULACAO,
				EfeitoPosBatalha.Momento.AO_RECEBER_CARTA), diario.momentosDisponiveis());
		assertTrue(gloria.obter(EfeitoCarta.DIARIO_DO_CAPITAO, EfeitoMovimentoNavalGloria.class).isPresent());
		assertTrue(gloria.obter(EfeitoCarta.ESCOLTA, EfeitoEscoltaGloria.class).isPresent());
		assertTrue(gloria.obter(EfeitoCarta.SUBORNO_NO_MAR, EfeitoSubornoNpc.class).isPresent());
		assertEquals(5, EfeitoSubornoNpc.CUSTO);
		assertTrue(gloria.obter(EfeitoCarta.ELE_FOI_POR_ALI, EfeitoEvitarEncontroNpc.class).isPresent());
		assertTrue(gloria.obter(EfeitoCarta.VITIMA_DE_INFLUENCIA,
				EfeitoRecompensaVitoriaGloria.class).isPresent());
		assertTrue(gloria.obter(EfeitoCarta.NAVIO_COM_UMA_HISTORIA,
				EfeitoPreservacaoNavio.class).isPresent());
		assertTrue(gloria.obter(EfeitoCarta.TRAIDO, EfeitoReacaoAcaoPorto.class).isPresent());
		assertTrue(gloria.obter(EfeitoCarta.BRINDEM_RAPAZES, EfeitoReacaoAcaoPorto.class).isPresent());
		EfeitoReacaoTeste reacaoExploracao = gloria
				.obter(EfeitoCarta.EXPLORACAO_HABIL, EfeitoReacaoTeste.class).orElseThrow();
		assertEquals(Set.of(Pericia.RASTREAR), reacaoExploracao.periciasReagidas());
		assertTrue(reacaoExploracao.somenteEmFalha());
		EfeitoReacaoImpacto reacaoTiroFrouxo = gloria
				.obter(EfeitoCarta.TIRO_FROUXO, EfeitoReacaoImpacto.class).orElseThrow();
		assertTrue(reacaoTiroFrouxo.tiposReacao().contains(EfeitoReacaoImpacto.Tipo.REFLETIR));
		assertTrue(reacaoTiroFrouxo.modificacoesAtacanteImpeditivas().contains(TipoModificacao.CANHOES_GIRATORIOS));
		assertTrue(reacaoTiroFrouxo.podeReagirEm(LocalImpacto.MASTROS, ContextoUso.COMBATE_NAVAL));
		assertFalse(reacaoTiroFrouxo.podeReagirEm(LocalImpacto.MASTROS, ContextoUso.ATAQUE_MERCANTE));
	}

	@Test
	void registroDeModificacoesResolveCapacidadesExistentesEDeclaraNovasComoVazio() {
		assertTrue(RegistroModificacoes.PADRAO
				.capacidade(TipoModificacao.CASCO_REFORCADO, AbsorcaoImpactoModificacao.class).isPresent());
		assertTrue(RegistroModificacoes.PADRAO.contem(TipoModificacao.CANHOES_GIRATORIOS));
		assertTrue(RegistroModificacoes.PADRAO
				.capacidade(TipoModificacao.CANHOES_GIRATORIOS, EfeitoCombateAbordagemModificacao.class)
				.isPresent());
		assertTrue(RegistroModificacoes.PADRAO
				.capacidade(TipoModificacao.ARMAS_DE_LONGO_ALCANCE,
						com.dsg.nexusmod.mermar.dominio.efeito.modificacao
								.DisparoAntesPrimeiraRodadaModificacao.class)
				.isPresent());
	}

	@Test
	void registroDeEspecialistasResolveCapacidadesExistentesEDeclaraNovasComoVazio() {
		assertTrue(RegistroEspecialistas.PADRAO
				.capacidade(TipoEspecialista.COMISSARIO_DE_BORDO, ImunidadeMalandragemEspecialista.class)
				.isPresent());
		assertTrue(RegistroEspecialistas.PADRAO
				.capacidade(TipoEspecialista.COMISSARIO_DE_BORDO, EfeitoVendaEspecialista.class)
				.isPresent());
		assertTrue(RegistroEspecialistas.PADRAO
				.capacidade(TipoEspecialista.COMISSARIO_DE_BORDO,
						com.dsg.nexusmod.mermar.dominio.efeito.especialista
								.ImunidadeGloriaCargaOuroEspecialista.class)
				.isPresent());
		assertTrue(RegistroEspecialistas.PADRAO
				.capacidade(TipoEspecialista.MEDICO_DO_NAVIO, EfeitoPosBatalhaEspecialista.class).isPresent());
		assertTrue(RegistroEspecialistas.PADRAO
				.capacidade(TipoEspecialista.MEDICO_DO_NAVIO, ImunidadeEfeitoEspecialista.class).isPresent());
		assertTrue(RegistroEspecialistas.PADRAO
				.capacidade(TipoEspecialista.OBSERVADOR,
						com.dsg.nexusmod.mermar.dominio.efeito.especialista.EfeitoReacaoTesteEspecialista.class)
				.isPresent());
		assertTrue(RegistroEspecialistas.PADRAO
				.capacidade(TipoEspecialista.OBSERVADOR, ImunidadeEfeitoEspecialista.class).isPresent());
	}

	@Test
	void capacidadesNovasTemComportamentoPadraoNeutro() {
		EfeitoInicioCombate inicio = (momento, contexto) -> momento == EfeitoInicioCombate.Momento.ANTES_COMBATE_TRIPULACAO;
		assertTrue(inicio.atuaEm(EfeitoInicioCombate.Momento.ANTES_COMBATE_TRIPULACAO,
				ContextoUso.COMBATE_TRIPULACAO));
		assertFalse(inicio.bloqueiaArmasLongoAlcance());
		assertFalse(inicio.atuaSobreLocal(LocalImpacto.TRIPULACAO));

		EfeitoMitigacaoAtaqueMercante mitigacao = () -> 5;
		assertEquals(3, mitigacao.dadosMitigacao(3));
		assertEquals(5, mitigacao.dadosMitigacao(9));
		assertEquals(0, mitigacao.dadosMitigacao(-1));

		EfeitoVenda venda = (contexto, jogadorId, gloria, dadosVenda) -> new EfeitoVenda.Resultado("", null);
		assertEquals(EfeitoVenda.NOME_CARTA_PADRAO, venda.nomeCarta(null));
		EfeitoVenda.Venda dadosVenda = new EfeitoVenda.Venda("P01", List.of());
		assertEquals(List.of(EfeitoVenda.OPCAO_NAO_USAR, EfeitoVenda.OPCAO_USAR),
				venda.opcoesOferta(null, "J1", null, dadosVenda));
		assertTrue(venda.descricaoOferta(null, "J1", null, dadosVenda)
				.contains(EfeitoVenda.NOME_CARTA_PADRAO));
		assertEquals(0, dadosVenda.cargasVendidas());
		assertEquals(0, dadosVenda.totalOuros());

		com.dsg.nexusmod.mermar.dominio.efeito.especialista.EfeitoVendaEspecialista vendaEspecialista =
				(contexto, jogadorId, especialista) -> 0;
		assertEquals("Especialista", vendaEspecialista.rotuloVenda());

		EfeitoReacaoTeste reacaoTeste = () -> Set.of(Pericia.RASTREAR);
		assertTrue(reacaoTeste.somenteEmFalha());
		assertEquals(Set.of(Pericia.RASTREAR), reacaoTeste.periciasReagidas());

		EfeitoImunidade imunidade = () -> Set.of(EfeitoCarta.NEBLINA);
		assertTrue(imunidade.imuneA(EfeitoCarta.NEBLINA));
		assertFalse(imunidade.imuneA(EfeitoCarta.ESCOLTA));
		assertFalse(imunidade.imuneA(null));

		EfeitoPosBatalha posBatalha = () -> Set.of(EfeitoPosBatalha.Momento.APOS_ATAQUE_MERCANTE);
		assertTrue(posBatalha.momentosDisponiveis().contains(EfeitoPosBatalha.Momento.APOS_ATAQUE_MERCANTE));
	}

	@Test
	void hooksNovosDeMissaoSaoNeutrosPorPadrao() {
		EfeitoMissao missao = OPerito.INSTANCIA;
		assertEquals(0, missao.prioridadeEncontroPirata(null, "J1", null));
		assertEquals(4, missao.capacidadeCargaMissao(null, "J1", null, 4));
		missao.aoEntrarEmZonaMaritima(null, "J1", null, "Z01");
		missao.aoTerminarAcaoPorto(null, "J1", null, "P01", "VENDER");
		missao.aoSairDoPorto(null, "J1", null, "P01");
	}
}
