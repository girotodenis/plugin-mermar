package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

class RegraAcoesTurnoTest {

	private static final String PORTO_ZONA_J1 = "Z01";
	private static final String PORTO_J1 = "P01";
	private static final String MERCADOR_Z01 = "MERCADOR-Z01";

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static RegraJogoException recusar(Partida partida, String jogador, ObjetoJson comando) {
		return assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando));
	}

	private static void definirCargaEOuro(Partida partida, String jogador, List<String> cargas, Integer ouro) {
		ObjetoJson.Builder builder = ObjetoJson.builder();
		if (cargas != null) {
			builder.put("carga", ListaJson.ofStrings(cargas));
		}
		if (ouro != null) {
			builder.put("ouro", BigDecimal.valueOf(ouro));
		}
		partida.definirEstadoPrivado(jogador, builder.build());
	}

	private static ObjetoJson comando(String acao) {
		return ObjetoJson.builder().put("acao", acao).build();
	}

	private static ObjetoJson mover(String zona, String porto) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("acao", Partida.ACAO_MOVER)
				.put("zona", zona);
		if (porto != null && !porto.isBlank()) {
			builder.put("porto", porto);
		}
		return builder.build();
	}

	private static ObjetoJson aportar() {
		return comando(Partida.ACAO_PORTO);
	}

	private static ObjetoJson comprar() {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
				.build();
	}

	private static ObjetoJson concluirCompraSemCargas() {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
				.put("cargas", ListaJson.ofStrings(List.of()))
				.build();
	}

	private static ObjetoJson vender(String... ids) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
				.put("cargas", ListaJson.ofStrings(List.of(ids)))
				.build();
	}

	private static ObjetoJson rastrear(String alvo) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_RASTREAR)
				.put("alvo", alvo)
				.build();
	}

	private static ObjetoJson passar() {
		return comando(Partida.ACAO_PASSAR);
	}

	private static Partida.ResultadoComando confirmarFeedback(Partida partida, String jogador) {
		Partida.FeedbackEvento feedback = partida.feedbackPendentePara(jogador);
		assertNotNull(feedback, "esperava feedback pendente para " + jogador);
		return enviar(partida, jogador, ObjetoJson.builder()
				.put("acao", Partida.ACAO_CONFIRMAR_FEEDBACK)
				.put("feedbackId", feedback.id())
				.build());
	}

	@Test
	void inicioDeTurnoRestauraTresAcoesELimpaTravasTemporarias() {
		Partida partida = FixtureFase07.partida();
		assertEquals("J1", partida.jogadorAtivo());
		assertEquals(3, partida.acoesRestantes());
		assertFalse(partida.turnoAtual().acaoPortoUtilizada());
		assertNull(partida.acaoPortoAtual());
		assertFalse(partida.turnoAtual().alvoRastreado(MERCADOR_Z01));

		assertTrue(enviar(partida, "J1", aportar()).aplicado());
		assertTrue(partida.turnoAtual().acaoPortoUtilizada());
		assertNotNull(partida.acaoPortoAtual());
		assertTrue(enviar(partida, "J1", comprar()).aplicado());
		assertTrue(enviar(partida, "J1", concluirCompraSemCargas()).aplicado());
		assertEquals(2, partida.acoesRestantes(), "aportar custa uma ação; atividades são gratuitas");
		assertTrue(partida.acaoPortoAtual().utilizada(AcaoPorto.ATIVIDADE_COMPRAR));
		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertTrue(enviar(partida, "J2", passar()).aplicado());

		assertEquals("J1", partida.jogadorAtivo());
		assertEquals(3, partida.acoesRestantes(), "novo turno restaura as três ações");
		assertFalse(partida.turnoAtual().acaoPortoUtilizada(), "porto aportado é limpo no novo turno");
		assertNull(partida.acaoPortoAtual(), "sessão de aportar é limpa no novo turno");
		assertFalse(partida.turnoAtual().alvoRastreado(MERCADOR_Z01),
				"alvos rastreados são limpos no novo turno");

		assertTrue(enviar(partida, "J1", aportar()).aplicado());
		assertTrue(enviar(partida, "J1", comprar()).aplicado());
		assertTrue(enviar(partida, "J1", concluirCompraSemCargas()).aplicado(),
				"atividade concluída no turno anterior pode ser repetida no novo turno");
	}

	@Test
	void alvoRastreadoBloqueiaRepeticaoNoTurnoELiberaNoProximoTurno() {
		Partida partida = FixtureFase09.partida(Dado.comSorteio(() -> FaceDado.UM));
		assertTrue(partida.posicaoNavio("J1").emPorto());

		assertTrue(enviar(partida, "J1", mover(PORTO_ZONA_J1, "")).aplicado());
		assertTrue(enviar(partida, "J1", rastrear(MERCADOR_Z01)).aplicado());
		assertTrue(partida.turnoAtual().alvoRastreado(MERCADOR_Z01));
		assertTrue(confirmarFeedback(partida, "J1").aplicado(),
				"falha no rastreio do mercador exige confirmação do feedback");

		RegraJogoException repetido = recusar(partida, "J1", rastrear(MERCADOR_Z01));
		assertEquals(RegraJogoException.ALVO_REPETIDO, repetido.codigo());
		assertEquals(1, partida.acoesRestantes(), "recusa não consome ação");

		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertTrue(enviar(partida, "J2", passar()).aplicado());
		assertEquals("J1", partida.jogadorAtivo());
		assertEquals(3, partida.acoesRestantes());
		assertFalse(partida.turnoAtual().alvoRastreado(MERCADOR_Z01),
				"alvo rastreado no turno anterior é liberado no novo turno");

		assertTrue(enviar(partida, "J1", rastrear(MERCADOR_Z01)).aplicado(),
				"mesmo alvo pode ser rastreado novamente no turno seguinte");
		assertEquals(2, partida.acoesRestantes());
	}

	@Test
	void aportarComoUltimaAcaoMantemSessaoParaConcluirAtividadesGratuitas() {
		Partida partida = FixtureFase07.partida();
		definirCargaEOuro(partida, "J1", List.of("CARGA-05"), null);

		assertTrue(enviar(partida, "J1", mover(PORTO_ZONA_J1, "")).aplicado());
		assertEquals(2, partida.acoesRestantes());
		assertTrue(enviar(partida, "J1", mover(PORTO_ZONA_J1, PORTO_J1)).aplicado());
		assertEquals(1, partida.acoesRestantes());
		assertTrue(enviar(partida, "J1", aportar()).aplicado());

		assertEquals(0, partida.acoesRestantes());
		assertEquals("J1", partida.jogadorAtivo(),
				"com a sessão de Aportar aberta o turno não encerra ao zerar ações");
		assertNotNull(partida.acaoPortoAtual());
		assertTrue(partida.turnoAtual().acaoPortoUtilizada());

		RegraJogoException movimentoSemAcao = recusar(partida, "J1", mover(PORTO_ZONA_J1, ""));
		assertEquals(RegraJogoException.SEM_ACOES, movimentoSemAcao.codigo());
		RegraJogoException rastreioSemAcao = recusar(partida, "J1", rastrear(MERCADOR_Z01));
		assertEquals(RegraJogoException.SEM_ACOES, rastreioSemAcao.codigo());

		assertTrue(enviar(partida, "J1", vender("CARGA-05")).aplicado(),
				"atividade portuária não custa ação extra mesmo com 0 ações restantes");
		assertEquals(0, partida.acoesRestantes());
		assertEquals(12, partida.ouro("J1"), "Nassau: venda inicial de 2 ouros");
		RegraJogoException repetida = recusar(partida, "J1", vender("CARGA-05"));
		assertEquals(RegraJogoException.ATIVIDADE_REPETIDA, repetida.codigo());

		assertTrue(enviar(partida, "J1", comprar()).aplicado());
		assertTrue(enviar(partida, "J1", concluirCompraSemCargas()).aplicado());
		assertEquals(0, partida.acoesRestantes());

		assertTrue(enviar(partida, "J1", passar()).aplicado(),
				"jogador encerra o turno manualmente depois de concluir as atividades");
		assertEquals("J2", partida.jogadorAtivo());
		assertEquals(3, partida.acoesRestantes());
		assertNull(partida.acaoPortoAtual());
	}

	@Test
	void sairDoPortoEncerraSessaoDeAportarEMantemLimiteDeUmAportePorTurno() {
		Partida partida = FixtureFase07.partida();

		assertTrue(enviar(partida, "J1", aportar()).aplicado());
		assertNotNull(partida.acaoPortoAtual());
		RegraJogoException segundoAporte = recusar(partida, "J1", aportar());
		assertEquals(RegraJogoException.ACAO_PORTO_LIMITE, segundoAporte.codigo());

		assertTrue(enviar(partida, "J1", mover(PORTO_ZONA_J1, "")).aplicado());
		assertNull(partida.acaoPortoAtual(), "sair do porto encerra a sessão de Aportar");
		RegraJogoException atividadeForaDoPorto = recusar(partida, "J1", comprar());
		assertEquals(RegraJogoException.ACAO_PORTO_INVALIDA, atividadeForaDoPorto.codigo());
		assertEquals(1, partida.acoesRestantes(), "atividade recusada não consome ação");
	}
}
