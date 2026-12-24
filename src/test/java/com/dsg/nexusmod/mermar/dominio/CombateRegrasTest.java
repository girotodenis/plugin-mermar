package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class CombateRegrasTest {

	private static TestePericia teste(String id, String jogador, Pericia pericia, int valor, FaceDado... faces) {
		return TestePericia.executar(id, jogador, pericia, valor, List.of(),
				TestePericia.Criterio.QUANTIDADE_SUCESSOS, "TESTE", Dado.comResultadosFixos(faces));
	}

	@Test
	void primeiroRoundSoPermiteAtirarEAgressorDeclaraPrimeiro() {
		assertEquals(List.of(Combate.Acao.ATIRAR), Combate.acoesLegais(1, false, false, true));
		assertEquals(List.of(Combate.Acao.ATIRAR, Combate.Acao.ABORDAR, Combate.Acao.FUGIR),
				Combate.acoesLegais(2, false, false, true));
		assertEquals(List.of(Combate.Acao.ATIRAR), Combate.acoesLegais(2, true, false, true));
		assertEquals(List.of(Combate.Acao.ATIRAR, Combate.Acao.FUGIR),
				Combate.acoesLegais(2, false, true, true));
		assertEquals(List.of(Combate.Acao.ATIRAR, Combate.Acao.ABORDAR),
				Combate.acoesLegais(2, false, false, false));

		Combate combate = new Combate("J1", "J2");
		assertEquals("J1", combate.proximoDeclarante());
		RegraJogoException foraDeOrdem = assertThrows(RegraJogoException.class,
				() -> combate.declarar("J2", Combate.Acao.ATIRAR));
		assertEquals(RegraJogoException.DECISAO_INVALIDA, foraDeOrdem.codigo());
		RegraJogoException ilegal = assertThrows(RegraJogoException.class,
				() -> combate.declarar("J1", Combate.Acao.ABORDAR));
		assertEquals(RegraJogoException.DECISAO_INVALIDA, ilegal.codigo());

		combate.declarar("J1", Combate.Acao.ATIRAR);
		assertEquals("J2", combate.proximoDeclarante());
		combate.declarar("J2", Combate.Acao.ATIRAR);
		assertNull(combate.proximoDeclarante());
		assertEquals(Combate.Acao.ATIRAR, combate.acaoDe("J1"));
		assertEquals(Combate.Acao.ATIRAR, combate.acaoDe("J2"));
	}

	@Test
	void comparacaoDeNavegacaoUsaSucessosESomaNumericaComEmpateSemVencedor() {
		TestePericia zeroA = teste("A", "J1", Pericia.NAVEGACAO, 2, FaceDado.UM, FaceDado.DOIS);
		TestePericia zeroB = teste("B", "J2", Pericia.NAVEGACAO, 1, FaceDado.TRES);
		assertTrue(Combate.compararTestes(zeroA, zeroB, "J1", "J2").semVencedor());

		TestePericia maisSucessos = teste("A", "J1", Pericia.NAVEGACAO, 2,
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2);
		TestePericia menosSucessos = teste("B", "J2", Pericia.NAVEGACAO, 2,
				FaceDado.SUCESSO_1, FaceDado.QUATRO);
		Combate.DesfechoDisputa vitoria = Combate.compararTestes(maisSucessos, menosSucessos, "J1", "J2");
		assertEquals("J1", vitoria.vencedorId());
		assertEquals("J2", vitoria.perdedorId());
		assertFalse(vitoria.semVencedor());

		TestePericia somaMaior = teste("A", "J1", Pericia.NAVEGACAO, 2,
				FaceDado.SUCESSO_1, FaceDado.QUATRO);
		TestePericia somaMenor = teste("B", "J2", Pericia.NAVEGACAO, 2,
				FaceDado.SUCESSO_1, FaceDado.DOIS);
		assertEquals("J1", Combate.compararTestes(somaMaior, somaMenor, "J1", "J2").vencedorId());
		assertEquals("J2", Combate.compararTestes(somaMenor, somaMaior, "J1", "J2").vencedorId());

		TestePericia empateA = teste("A", "J1", Pericia.NAVEGACAO, 2,
				FaceDado.SUCESSO_1, FaceDado.TRES);
		TestePericia empateB = teste("B", "J2", Pericia.NAVEGACAO, 2,
				FaceDado.SUCESSO_2, FaceDado.TRES);
		Combate.DesfechoDisputa empate = Combate.compararTestes(empateA, empateB, "J1", "J2");
		assertTrue(empate.semVencedor());
		assertNull(empate.vencedorId());
	}

	@Test
	void impactosDeTiroSeguemRegraDoVencedorEPerdedorLimitadoACanhoes() {
		assertEquals(3, Combate.impactosDeTiro(Combate.Acao.ATIRAR, 3, 1, true));
		assertEquals(1, Combate.impactosDeTiro(Combate.Acao.ATIRAR, 3, 1, false));
		assertEquals(3, Combate.impactosDeTiro(Combate.Acao.ATIRAR, 3, 5, false),
				"perdedor é limitado ao número de canhões");
		assertEquals(0, Combate.impactosDeTiro(Combate.Acao.ABORDAR, 3, 3, true));
		assertEquals(0, Combate.impactosDeTiro(Combate.Acao.FUGIR, 3, 3, false));
	}

	@Test
	void manobrabilidadeComDoisPontosDeVantagemConcedeDadoAdicional() {
		Combate.CombatenteNaval rapido = new Combate.CombatenteNaval("J1", 2, 4, 1, 2, false);
		Combate.CombatenteNaval lento = new Combate.CombatenteNaval("J2", 2, 2, 1, 2, false);
		Dado dado = Dado.comSorteio(() -> FaceDado.UM);
		TestePericia testeRapido = Combate.executarTesteNavegacao("T1", rapido, lento, dado, "COMBATE_NAVAL");
		TestePericia testeLento = Combate.executarTesteNavegacao("T2", lento, rapido, dado, "COMBATE_NAVAL");
		assertEquals(3, testeRapido.quantidadeDados(), "perícia 2 + 1 pela manobrabilidade +2");
		assertEquals(2, testeLento.quantidadeDados());
		assertTrue(testeRapido.modificadores().stream()
				.anyMatch(m -> m.descricao().contains("Manobrabilidade")));

		Combate.CombatenteNaval quaseIgual = new Combate.CombatenteNaval("J3", 2, 3, 1, 2, false);
		TestePericia semBonus = Combate.executarTesteNavegacao("T3", quaseIgual, lento, dado, "COMBATE_NAVAL");
		assertEquals(2, semBonus.quantidadeDados(), "diferença de 1 não concede dado adicional");
		assertEquals(1, Combate.bonusManobrabilidade(4, 2));
		assertEquals(1, Combate.bonusManobrabilidade(5, 3));
		assertEquals(0, Combate.bonusManobrabilidade(2, 4), "desvantagem não concede bônus");
	}

	@Test
	void mastrosDestruidosReduzemNumeroDeDadosParaUm() {
		Combate.CombatenteNaval destroçado = new Combate.CombatenteNaval("J1", 4, 5, 2, 2, true);
		Combate.CombatenteNaval oponente = new Combate.CombatenteNaval("J2", 1, 1, 1, 1, false);
		TestePericia teste = Combate.executarTesteNavegacao("T1", destroçado, oponente,
				Dado.comSorteio(() -> FaceDado.UM), "COMBATE_NAVAL");
		assertEquals(1, teste.quantidadeDados(), "mastros destruídos: apenas um dado no embate");
		assertTrue(teste.modificadores().stream().anyMatch(m -> m.descricao().contains("Mastros destruídos")));
	}

	@Test
	void localizacaoDanoMapeiaFacesNumericasESucessoExigeEscolha() {
		assertEquals(LocalImpacto.CARGA, LocalizacaoDano.porValorNumerico(1));
		assertEquals(LocalImpacto.MASTROS, LocalizacaoDano.porValorNumerico(2));
		assertEquals(LocalImpacto.TRIPULACAO, LocalizacaoDano.porValorNumerico(3));
		assertEquals(LocalImpacto.CANHOES, LocalizacaoDano.porValorNumerico(4));
		assertThrows(IllegalArgumentException.class, () -> LocalizacaoDano.porValorNumerico(5));

		LocalizacaoDano.RolagemLocal numerica = LocalizacaoDano.rolar(Dado.comResultadosFixos(FaceDado.TRES), 1);
		assertFalse(numerica.escolhaDoAlvo());
		assertEquals(LocalImpacto.TRIPULACAO, numerica.local());

		LocalizacaoDano.RolagemLocal sucesso = LocalizacaoDano.rolar(Dado.comResultadosFixos(FaceDado.SUCESSO_2), 2);
		assertTrue(sucesso.escolhaDoAlvo());
		assertNull(sucesso.local());
		assertEquals(LocalImpacto.CASCO, LocalizacaoDano.resolverEscolha(LocalImpacto.CASCO, sucesso));
		assertEquals(List.of(LocalImpacto.CASCO, LocalImpacto.CARGA, LocalImpacto.MASTROS,
				LocalImpacto.TRIPULACAO, LocalImpacto.CANHOES), LocalizacaoDano.locaisDeEscolha());
	}

	@Test
	void localDestruidoRedirecionaAoCascoSalvoExcecaoDaArma() {
		assertEquals(LocalImpacto.MASTROS, LocalizacaoDano.destinoEfetivo(LocalImpacto.MASTROS, false, true));
		assertEquals(LocalImpacto.CASCO, LocalizacaoDano.destinoEfetivo(LocalImpacto.MASTROS, true, false));
		assertNull(LocalizacaoDano.destinoEfetivo(LocalImpacto.MASTROS, true, true),
				"exceção da arma impede transferir ao casco");
		assertEquals(LocalImpacto.CASCO, LocalizacaoDano.destinoEfetivo(LocalImpacto.CASCO, true, true));
	}

	@Test
	void armasEspeciaisClassificamTextoEExecutamRepeticaoParcialDeDados() {
		assertEquals(ArmasEspeciais.Tipo.GANCHOS, ArmasEspeciais.classificarId("ARMA-GANCHOS").orElseThrow());
		assertEquals(ArmasEspeciais.Tipo.TIROS_DE_CORRENTE,
				ArmasEspeciais.classificarId("TIROS_DE_CORRENTE").orElseThrow());
		assertEquals(ArmasEspeciais.Tipo.TIROS_DE_ESTILHACOS,
				ArmasEspeciais.classificarId("tiros de estilhaços").orElseThrow());
		assertEquals(LocalImpacto.MASTROS, ArmasEspeciais.Tipo.TIROS_DE_CORRENTE.localRedirecionado());
		assertEquals(LocalImpacto.TRIPULACAO, ArmasEspeciais.Tipo.TIROS_DE_ESTILHACOS.localRedirecionado());
		assertNull(ArmasEspeciais.Tipo.GANCHOS.localRedirecionado());
		assertTrue(ArmasEspeciais.classificarId("ARMA-01").isEmpty());
		Carta legadoPorId = new Carta("ARMA-GANCHOS", TipoCarta.ARMA_ESPECIAL, "texto legado", false, true);
		assertEquals(ArmasEspeciais.Tipo.GANCHOS, ArmasEspeciais.classificar(legadoPorId).orElseThrow());
		assertFalse(ArmasEspeciais.possuiDadosProvisorios(legadoPorId),
				"prontidão provisória considera apenas o metadado estruturado, sem fallback por id/texto");
		assertFalse(ArmasEspeciais.possuiDadosProvisorios(
				new Carta("ARMA-01", TipoCarta.ARMA_ESPECIAL, "texto sem tipo", false, true)));

		TestePericia original = teste("T1", "J1", Pericia.NAVEGACAO, 3,
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.DOIS);
		TestePericia repetido = ArmasEspeciais.repetirDados(original, List.of(1, 2),
				Dado.comResultadosFixos(FaceDado.TRES, FaceDado.SUCESSO_2));
		assertEquals(FaceDado.SUCESSO_1, repetido.rolagem().dados().get(0), "dado não escolhido permanece");
		assertEquals(FaceDado.TRES, repetido.rolagem().dados().get(1));
		assertEquals(FaceDado.SUCESSO_2, repetido.rolagem().dados().get(2));
		assertEquals(2, repetido.sucessos());
		assertEquals(3, repetido.somaNumerica());
		assertEquals(original.id(), repetido.id());
	}

	@Test
	void tripulacaoAplicaDanoSimultaneoLimitadoEDesempataSucessosDepoisSoma() {
		Tripulacao.Rodada limitada = Tripulacao.calcularRodada(1, "J1", 3, 2, "J2", 2, 2,
				teste("A", "J1", Pericia.LIDERANCA, 3, FaceDado.SUCESSO_1, FaceDado.SUCESSO_2,
						FaceDado.SUCESSO_1),
				teste("B", "J2", Pericia.LIDERANCA, 2, FaceDado.SUCESSO_1, FaceDado.UM));
		assertEquals(3, limitada.impactosPrimeiro(), "cada sucesso causa impacto");
		assertEquals(1, limitada.impactosSegundo());
		assertEquals(2, limitada.tripulacaoDepoisPrimeiro());
		assertEquals(0, limitada.tripulacaoDepoisSegundo(), "dano limitado à tripulação antes da rodada");
		assertEquals("J1", limitada.vencedorId());
		assertEquals("J2", limitada.perdedorId());

		Tripulacao.Rodada sucessos = Tripulacao.calcularRodada(1, "J1", 1, 2, "J2", 1, 2,
				teste("A", "J1", Pericia.LIDERANCA, 2, FaceDado.SUCESSO_1, FaceDado.SUCESSO_2),
				teste("B", "J2", Pericia.LIDERANCA, 2, FaceDado.SUCESSO_1, FaceDado.UM));
		assertEquals("J1", sucessos.vencedorId(), "perda simultânea: vence quem obteve mais sucessos");

		Tripulacao.Rodada soma = Tripulacao.calcularRodada(1, "J1", 1, 2, "J2", 1, 2,
				teste("A", "J1", Pericia.LIDERANCA, 2, FaceDado.SUCESSO_1, FaceDado.QUATRO),
				teste("B", "J2", Pericia.LIDERANCA, 2, FaceDado.SUCESSO_1, FaceDado.DOIS));
		assertEquals("J1", soma.vencedorId(), "empate de sucessos desempata pela soma das faces numéricas");

		Tripulacao.Rodada empate = Tripulacao.calcularRodada(1, "J1", 1, 2, "J2", 1, 2,
				teste("A", "J1", Pericia.LIDERANCA, 2, FaceDado.SUCESSO_1, FaceDado.UM),
				teste("B", "J2", Pericia.LIDERANCA, 2, FaceDado.SUCESSO_2, FaceDado.UM));
		assertTrue(empate.semVencedor());
		assertNull(empate.vencedorId());
		assertNull(empate.perdedorId());
	}
}
