package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.TextoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

class VitoriaEncerramentoTest {

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static RegraJogoException recusar(Partida partida, String jogador, ObjetoJson comando) {
		return assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando));
	}

	private static ObjetoJson passar() {
		return ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build();
	}

	private static ObjetoJson declarar() {
		return ObjetoJson.builder().put("acao", Partida.ACAO_DECLARAR_VITORIA).build();
	}

	private static ObjetoJson enterrar(int quantidade) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ENTERRAR_OURO)
				.put("quantidade", BigDecimal.valueOf(quantidade))
				.build();
	}

	private static ObjetoJson atividade(String atividade) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", atividade)
				.build();
	}

	private static Dado dadoSucesso() {
		return Dado.comSorteio(() -> FaceDado.SUCESSO_1);
	}

	private static Partida partidaSemEvento(int gloriaJ1, int enterradoJ1, int gloriaJ2, int enterradoJ2) {
		Preparacao preparacao = FixtureFase12.preparacaoRevelada(5);
		while (preparacao.comprarCarta(TipoCarta.EVENTO).isPresent()) {
			// esgota o baralho de eventos para forçar o encerramento imediato
		}
		Partida partida = new Partida("M-13", List.of("J1", "J2"), preparacao, dadoSucesso());
		partida.tabuleiro().adicionarGloria("J1", gloriaJ1);
		partida.tabuleiro().adicionarGloria("J2", gloriaJ2);
		if (enterradoJ1 > 0) {
			partida.anunciarEnterroOuro("J1", enterradoJ1);
		}
		if (enterradoJ2 > 0) {
			partida.anunciarEnterroOuro("J2", enterradoJ2);
		}
		partida.visaoPublicaPara("J1");
		return partida;
	}

	private static Partida.ResultadoPartida resultadoDe(Partida partida) {
		return partida.resultadoFinal().orElseThrow();
	}

	private static void concluirRodadaComJ1Declarando(Partida partida) {
		partida.visaoPublicaPara("J1");
		assertTrue(enviar(partida, "J1", declarar()).aplicado());
		assertFalse(partida.encerrada(), "declaração não encerra antes dos demais turnos");
		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertFalse(partida.encerrada());
		assertTrue(enviar(partida, "J2", passar()).aplicado());
		assertTrue(partida.encerrada());
	}

	@Test
	void metaConfiguravelERebaralhamentoDeEventosFicamNaPartida() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		partida.definirMetaVitoria(7);
		partida.definirRebaralharEventosAoEsgotar(true);

		assertEquals(7, partida.metaVitoria());
		assertTrue(partida.rebaralharEventosAoEsgotar());

		assertThrows(IllegalArgumentException.class, () -> partida.definirMetaVitoria(0));
		assertEquals(7, partida.metaVitoria());
	}

	@Test
	void ouroEnterradoCalculaGruposDeDezComLimiteDeCincoPontos() {
		assertEquals(0, OuroEnterrado.pontosSecretos(0));
		assertEquals(0, OuroEnterrado.pontosSecretos(9));
		assertEquals(1, OuroEnterrado.pontosSecretos(10));
		assertEquals(1, OuroEnterrado.pontosSecretos(19));
		assertEquals(2, OuroEnterrado.pontosSecretos(20));
		assertEquals(4, OuroEnterrado.pontosSecretos(49));
		assertEquals(5, OuroEnterrado.pontosSecretos(50));
		assertEquals(5, OuroEnterrado.pontosSecretos(60));
		assertEquals(5, OuroEnterrado.pontosSecretos(100));

		assertFalse(DeclaracaoVitoria.elegivel(9, 9));
		assertTrue(DeclaracaoVitoria.elegivel(9, 10));
		assertTrue(DeclaracaoVitoria.elegivel(8, 20));
	}

	@Test
	void enterrarSomenteNoPortoDeOrigemAnunciaSemValorERecalculaPontos() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		FixtureFase12.definirOuro(partida, "J1", 60);

		assertTrue(enviar(partida, "J1", enterrar(10)).aplicado());
		assertEquals(50, partida.ouro("J1"));
		assertEquals(10, partida.ouroEnterrado("J1"));
		assertEquals(1, partida.pontosSecretos("J1"));
		assertEquals(0, partida.gloriaPublica("J1"), "enterro não move pontos para a trilha pública");

		ObjetoJson publica = partida.visaoPublicaPara("J2").paraJson();
		ObjetoJson evento = publica.getArray("eventos").orElseThrow().values().stream()
				.filter(ObjetoJson.class::isInstance).map(ObjetoJson.class::cast)
				.filter(valor -> "ENTERRO_OURO".equals(valor.getString("acao").orElse("")))
				.findFirst().orElseThrow();
		assertTrue(evento.getString("detalhe").orElse("").contains("quantia não revelada"));
		assertFalse(evento.toString().contains("10"), "valor enterrado não é revelado no anúncio público");
		assertFalse(publica.toString().contains("quantidadeEnterrada"));
		assertFalse(publica.toString().contains("\"ouroEnterrado\":10"));

		ObjetoJson privadaJ1 = partida.visaoPrivadaPara("J1").paraJson().getObject("recursos").orElseThrow();
		assertEquals(10, privadaJ1.getNumber("ouroEnterrado").orElseThrow().intValue());
		assertEquals(1, privadaJ1.getNumber("pontosSecretos").orElseThrow().intValue());
		assertEquals(0, partida.visaoPrivadaPara("J2").paraJson().getObject("recursos").orElseThrow()
				.getNumber("ouroEnterrado").orElseThrow().intValue());

		partida.anunciarEnterroOuro("J1", 50);
		assertEquals(60, partida.ouroEnterrado("J1"));
		assertEquals(5, partida.pontosSecretos("J1"), "limite de cinco pontos secretos");

		OuroEnterrado.Gasto gasto = partida.gastarOuroNoPortoOrigem("J1", 11, true);
		assertEquals(11, gasto.usadoEnterrado());
		assertEquals(49, partida.ouroEnterrado("J1"));
		assertEquals(4, partida.pontosSecretos("J1"), "pontuação secreta recalculada após variação");
	}

	@Test
	void enterroRecusadoForaDoPortoDeOrigemOuNoMar() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		partida.registrarMovimento("J1", "Z02", "P02");

		RegraJogoException outroPorto = recusar(partida, "J1", enterrar(5));
		assertEquals(RegraJogoException.OURO_ENTERRO_INVALIDO, outroPorto.codigo());
		assertEquals(0, partida.ouroEnterrado("J1"));
		assertEquals(10, partida.ouro("J1"));
		assertEquals(3, partida.acoesRestantes(), "tentativa recusada não consome ação");

		partida.registrarMovimento("J1", "Z01", "");
		RegraJogoException noMar = recusar(partida, "J1", enterrar(5));
		assertEquals(RegraJogoException.ACAO_PORTO_INVALIDA, noMar.codigo(),
				"ação de porto exige estar em um porto confirmado");
		assertEquals(0, partida.ouroEnterrado("J1"));
	}

	@Test
	void gastarOuroEnterradoSomenteNoPortoDeOrigemRecalculaPontos() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		FixtureFase12.definirOuro(partida, "J1", 0);
		partida.anunciarEnterroOuro("J1", 20);

		assertTrue(enviar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR)).aplicado());
		assertEquals(0, partida.ouro("J1"));
		assertEquals(18, partida.ouroEnterrado("J1"), "gasto de 2 ouros veio do ouro enterrado");
		assertEquals(1, partida.pontosSecretos("J1"), "pontuação secreta recalculada");

		Partida outra = FixtureFase12.partida(5, dadoSucesso());
		FixtureFase12.definirOuro(outra, "J1", 5);
		outra.anunciarEnterroOuro("J1", 10);
		assertTrue(enviar(outra, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_RUMOR)
				.put("fonteOuro", "ENTERRADO")
				.build()).aplicado());
		assertEquals(5, outra.ouro("J1"), "preferência pelo ouro enterrado preserva o saldo a bordo");
		assertEquals(8, outra.ouroEnterrado("J1"));

		Partida foraDoPorto = FixtureFase12.partida(5, dadoSucesso());
		FixtureFase12.definirOuro(foraDoPorto, "J1", 0);
		foraDoPorto.anunciarEnterroOuro("J1", 10);
		foraDoPorto.registrarMovimento("J1", "Z02", "P02");
		RegraJogoException semSaldo = recusar(foraDoPorto, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR));
		assertEquals(RegraJogoException.OURO_INSUFICIENTE, semSaldo.codigo());
		assertEquals(10, foraDoPorto.ouroEnterrado("J1"));
	}

	@Test
	void gastoDeOuroEnterradoRespeitaPreferenciaEPreservaSaldoForaDoPortoOrigem() {
		OuroEnterrado.Gasto aBordoPrimeiro = OuroEnterrado.gastar(3, 10, 5, true, false);
		assertEquals(3, aBordoPrimeiro.usadoABordo());
		assertEquals(2, aBordoPrimeiro.usadoEnterrado());
		assertEquals(0, aBordoPrimeiro.ouroABordoRestante());
		assertEquals(8, aBordoPrimeiro.ouroEnterradoRestante());

		OuroEnterrado.Gasto preferiuEnterrado = OuroEnterrado.gastar(3, 10, 5, true, true);
		assertEquals(0, preferiuEnterrado.usadoABordo());
		assertEquals(5, preferiuEnterrado.usadoEnterrado());
		assertEquals(3, preferiuEnterrado.ouroABordoRestante());
		assertEquals(5, preferiuEnterrado.ouroEnterradoRestante());

		assertThrows(IllegalArgumentException.class,
				() -> OuroEnterrado.gastar(3, 10, 5, false, true),
				"fora do porto de origem o ouro enterrado não pode ser usado");

		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		FixtureFase12.definirOuro(partida, "J1", 5);
		partida.anunciarEnterroOuro("J1", 10);
		partida.registrarMovimento("J1", "Z02", "P02");
		assertTrue(enviar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR)).aplicado());
		assertEquals(3, partida.ouro("J1"));
		assertEquals(10, partida.ouroEnterrado("J1"), "fora do porto de origem só usa ouro a bordo");
	}

	@Test
	void declaracaoExigeMetaRevelaNecessarioESoConcluiNoFimDaRodada() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		partida.visaoPublicaPara("J1");
		partida.tabuleiro().adicionarGloria("J1", 8);
		partida.anunciarEnterroOuro("J1", 20);
		partida.tabuleiro().adicionarGloria("J2", 7);
		partida.anunciarEnterroOuro("J2", 50);

		assertTrue(partida.podeDeclararVitoria("J1"));
		assertTrue(enviar(partida, "J1", declarar()).aplicado());
		assertFalse(partida.encerrada(), "a partida não encerra antes dos demais turnos");
		assertEquals("J1", partida.jogadorAtivo());
		assertEquals(3, partida.acoesRestantes(), "declaração não consome ação principal");
		assertEquals(1, partida.declaracoesVitoria().size());
		assertEquals(20, partida.declaracoesVitoria().get(0).ouroEnterrado());

		ObjetoJson publica = partida.visaoPublicaPara("J2").paraJson();
		ObjetoJson declaracao = publica.getObject("declaracaoVitoria").orElseThrow();
		assertEquals("J1", declaracao.getString("jogador").orElse(""));
		assertEquals(8, declaracao.getNumber("gloriaPublica").orElseThrow().intValue());
		assertEquals(20, declaracao.getNumber("ouroEnterrado").orElseThrow().intValue());
		assertEquals(2, declaracao.getNumber("pontosSecretos").orElseThrow().intValue());
		assertEquals(10, declaracao.getNumber("pontosTotais").orElseThrow().intValue());
		assertTrue(declaracao.getBoolean("verificada").orElse(false));
		assertTrue(publica.getObject("resultado").isEmpty(), "resultado só aparece ao final da rodada");
		assertEquals(1, publica.getArray("declaracoesVitoria").orElseThrow().size());

		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertFalse(partida.encerrada());
		assertEquals("J2", partida.jogadorAtivo());
		assertTrue(enviar(partida, "J2", passar()).aplicado());

		assertTrue(partida.encerrada());
		Partida.ResultadoPartida resultado = resultadoDe(partida);
		assertEquals(Partida.CONDICAO_DECLARACAO_VITORIA, resultado.condicaoEncerramento());
		assertEquals("GLORIA_PUBLICA", resultado.desempate());
		assertEquals(List.of("J1"), resultado.vencedores(),
				"A vence pela glória pública (8 > 7), mesmo com total menor que B (10 < 12)");
		assertEquals(10, resultado.pontuacoes().stream().filter(p -> p.jogadorId().equals("J1"))
				.findFirst().orElseThrow().pontosTotais());
		assertEquals(12, resultado.pontuacoes().stream().filter(p -> p.jogadorId().equals("J2"))
				.findFirst().orElseThrow().pontosTotais());
		assertEquals("GLORIA_PUBLICA", partida.desempateUtilizado());

		ObjetoJson publicaFinal = partida.visaoPublicaPara("J2").paraJson();
		assertEquals("ENCERRADA", publicaFinal.getString("estado").orElse(""));
		assertEquals(Partida.CONDICAO_DECLARACAO_VITORIA,
				publicaFinal.getString("condicaoEncerramento").orElse(""));
		assertEquals("GLORIA_PUBLICA", publicaFinal.getString("desempateUtilizado").orElse(""));
		ObjetoJson resultadoJson = publicaFinal.getObject("resultado").orElseThrow();
		assertEquals("GLORIA_PUBLICA", resultadoJson.getString("desempate").orElse(""));
		assertEquals(List.of("J1"), resultadoJson.getArray("vencedores").orElseThrow().values().stream()
				.map(valor -> valor instanceof TextoJson texto ? texto.value() : "").toList());

		RegraJogoException aposFim = recusar(partida, "J1", passar());
		assertEquals(RegraJogoException.PARTIDA_ENCERRADA, aposFim.codigo());
	}

	@Test
	void declaracaoInvalidaComNovePontosEAceitaComDez() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		partida.visaoPublicaPara("J1");
		partida.tabuleiro().adicionarGloria("J1", 9);
		partida.anunciarEnterroOuro("J1", 9);
		assertFalse(partida.podeDeclararVitoria("J1"));

		RegraJogoException nove = recusar(partida, "J1", declarar());
		assertEquals(RegraJogoException.DECLARACAO_INVALIDA, nove.codigo());

		partida.anunciarEnterroOuro("J1", 1);
		assertEquals(10, partida.pontuacaoTotal("J1"));
		assertTrue(partida.podeDeclararVitoria("J1"));
		assertTrue(enviar(partida, "J1", declarar()).aplicado());
		assertEquals(1, partida.declaracoesVitoria().size());
	}

	@Test
	void declaracaoDesempataPorOuroEnterradoEDepoisDeclaraVencedoresConjuntos() {
		Partida porOuro = FixtureFase12.partida(5, dadoSucesso());
		porOuro.tabuleiro().adicionarGloria("J1", 8);
		porOuro.tabuleiro().adicionarGloria("J2", 8);
		porOuro.anunciarEnterroOuro("J1", 20);
		porOuro.anunciarEnterroOuro("J2", 29);
		concluirRodadaComJ1Declarando(porOuro);
		Partida.ResultadoPartida resultadoOuro = resultadoDe(porOuro);
		assertEquals("OURO_ENTERRADO", resultadoOuro.desempate());
		assertEquals(List.of("J2"), resultadoOuro.vencedores(),
				"29 ouros enterrados desempatam mesmo com os mesmos 2 pontos secretos de 20");

		Partida conjunta = FixtureFase12.partida(5, dadoSucesso());
		conjunta.tabuleiro().adicionarGloria("J1", 8);
		conjunta.tabuleiro().adicionarGloria("J2", 8);
		conjunta.anunciarEnterroOuro("J1", 20);
		conjunta.anunciarEnterroOuro("J2", 20);
		concluirRodadaComJ1Declarando(conjunta);
		Partida.ResultadoPartida resultadoConjunto = resultadoDe(conjunta);
		assertEquals("VENCEDORES_CONJUNTOS", resultadoConjunto.desempate());
		assertEquals(List.of("J1", "J2"), resultadoConjunto.vencedores());
		assertEquals(Partida.CONDICAO_DECLARACAO_VITORIA, resultadoConjunto.condicaoEncerramento());
	}

	@Test
	void encerramentoImediatoSemCartaDeEventoComparaTotalEDepoisDesempata() {
		Partida total = partidaSemEvento(8, 50, 10, 20);
		assertTrue(total.encerrada());
		assertEquals(Partida.MOTIVO_SEM_EVENTO, total.motivoEncerramento());
		Partida.ResultadoPartida resultadoTotal = resultadoDe(total);
		assertEquals("SEM_CARTA_EVENTO", resultadoTotal.condicaoEncerramento());
		assertEquals("NENHUM", resultadoTotal.desempate());
		assertEquals(List.of("J1"), resultadoTotal.vencedores(),
				"13 pontos totais superam 12 pontos totais do adversário");
		assertEquals(13, resultadoTotal.pontuacoes().stream()
				.filter(p -> p.jogadorId().equals("J1")).findFirst().orElseThrow().pontosTotais());
		assertEquals(12, resultadoTotal.pontuacoes().stream()
				.filter(p -> p.jogadorId().equals("J2")).findFirst().orElseThrow().pontosTotais());
		RegraJogoException aposFim = recusar(total, "J1", passar());
		assertEquals(RegraJogoException.PARTIDA_ENCERRADA, aposFim.codigo());
		assertThrows(RegraJogoException.class, () -> total.enterrarOuro("J1", 1));

		Partida porPublica = partidaSemEvento(8, 30, 9, 20);
		Partida.ResultadoPartida resultadoPublica = resultadoDe(porPublica);
		assertEquals("GLORIA_PUBLICA", resultadoPublica.desempate());
		assertEquals(List.of("J2"), resultadoPublica.vencedores(),
				"totais 11 x 11: J2 vence pela glória pública (9 > 8)");

		Partida porEnterrado = partidaSemEvento(8, 29, 8, 20);
		Partida.ResultadoPartida resultadoEnterrado = resultadoDe(porEnterrado);
		assertEquals("OURO_ENTERRADO", resultadoEnterrado.desempate());
		assertEquals(List.of("J1"), resultadoEnterrado.vencedores(),
				"totais 10 x 10 e pública 8 x 8: J1 vence pelos 29 ouros enterrados");

		Partida conjunta = partidaSemEvento(8, 20, 8, 20);
		Partida.ResultadoPartida resultadoConjunto = resultadoDe(conjunta);
		assertEquals("VENCEDORES_CONJUNTOS", resultadoConjunto.desempate());
		assertEquals(List.of("J1", "J2"), resultadoConjunto.vencedores());
	}

	@Test
	void encerramentoImediatoPorMorteSemSubstitutoCalculaResultadoEBloqueiaAcoes() {
		Partida partida = FixtureFase12.partida(2, dadoSucesso());
		partida.tabuleiro().adicionarGloria("J1", 7); // +1 pela vitória em combate antes do encerramento
		partida.anunciarEnterroOuro("J1", 50);
		partida.tabuleiro().adicionarGloria("J2", 10);
		partida.anunciarEnterroOuro("J2", 20);

		partida.iniciarCombateTripulacaoEntreJogadores("J1", "J2");

		assertTrue(partida.encerrada());
		assertEquals(Partida.MOTIVO_SEM_CAPITAO_SUBSTITUTO, partida.motivoEncerramento());
		Partida.ResultadoPartida resultado = resultadoDe(partida);
		assertEquals("SEM_CAPITAO_SUBSTITUTO", resultado.condicaoEncerramento());
		assertEquals("NENHUM", resultado.desempate());
		assertEquals(List.of("J1"), resultado.vencedores());
		assertEquals(13, resultado.pontuacoes().stream().filter(p -> p.jogadorId().equals("J1"))
				.findFirst().orElseThrow().pontosTotais());
		assertEquals(12, resultado.pontuacoes().stream().filter(p -> p.jogadorId().equals("J2"))
				.findFirst().orElseThrow().pontosTotais());
		assertNotNull(partida.visaoPublicaPara("J1").paraJson().getObject("resultado").orElse(null));
		assertEquals("SEM_CAPITAO_SUBSTITUTO", partida.visaoPublicaPara("J2").paraJson()
				.getString("condicaoEncerramento").orElse(""));

		RegraJogoException aposFim = recusar(partida, "J1", passar());
		assertEquals(RegraJogoException.PARTIDA_ENCERRADA, aposFim.codigo());
		RegraJogoException combateAposFim = assertThrows(RegraJogoException.class,
				() -> partida.iniciarCombateTripulacaoEntreJogadores("J1", "J2"));
		assertEquals(RegraJogoException.PARTIDA_ENCERRADA, combateAposFim.codigo());
	}
}
