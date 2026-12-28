package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;

class TelaFeedbackEventoTest {

	private static JsonObject payloadRastreio(boolean confirmado) {
		JsonObject dado = JsonObject.builder()
				.put("face", "UM")
				.put("sucesso", false)
				.put("valorNumerico", BigDecimal.ONE)
				.build();
		JsonObject teste = JsonObject.builder()
				.put("id", "T1")
				.put("pericia", "RASTREAR")
				.put("dados", JsonArray.of(dado, dado))
				.build();
		JsonObject feedback = JsonObject.builder()
				.put("id", "FB2")
				.put("tipo", "RASTREIO_MERCADOR")
				.put("titulo", "Rastreio de mercador falhou")
				.put("descricao", "O teste de RASTREAR contra o mercador MERCADOR-Z01 falhou")
				.put("jogadorAfetado", "J1")
				.put("pericia", "RASTREAR")
				.put("resultado", "FALHA no teste de RASTREAR — mercador não encontrado")
				.put("intensidade", BigDecimal.ZERO)
				.put("escapou", false)
				.put("locaisDano", JsonArray.empty())
				.put("confirmado", confirmado)
				.put("teste", teste)
				.build();
		return JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.build())
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("feedbackEvento", feedback)
						.build())
				.build();
	}

	private static JsonObject payload(boolean escapou, JsonArray locais, boolean confirmado) {
		JsonObject dado = JsonObject.builder()
				.put("face", "UM")
				.put("sucesso", false)
				.put("valorNumerico", BigDecimal.ONE)
				.build();
		JsonObject teste = JsonObject.builder()
				.put("id", "T1")
				.put("pericia", "NAVEGACAO")
				.put("dados", JsonArray.of(dado, dado))
				.build();
		JsonObject feedback = JsonObject.builder()
				.put("id", "FB1")
				.put("tipo", "TEMPESTADE")
				.put("titulo", "Tempestade")
				.put("descricao", escapou
						? "Tempestade (intensidade 3): o jogador J1 escapou sem sofrer dano"
						: "Tempestade (intensidade 3): o jogador J1 sofreu 2 dano(s)")
				.put("jogadorAfetado", "J1")
				.put("pericia", "NAVEGACAO")
				.put("intensidade", BigDecimal.valueOf(3))
				.put("escapou", escapou)
				.put("locaisDano", locais)
				.put("confirmado", confirmado)
				.put("teste", teste)
				.build();
		return JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.build())
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("feedbackEvento", feedback)
						.build())
				.build();
	}

	private static void pintar(TelaFeedbackEvento tela) {
		tela.setSize(1180, 760);
		BufferedImage imagem = new BufferedImage(1180, 760, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			tela.paint(g);
		} finally {
			g.dispose();
		}
	}

	@Test
	void telaExibeRolagemEDanoEConfirmaAoPressionarOk() {
		List<Boolean> confirmacoes = new ArrayList<>();
		TelaFeedbackEvento tela = new TelaFeedbackEvento(() -> confirmacoes.add(true));
		tela.iniciar(ModelosTeste.visao(payload(false, JsonArray.ofStrings(List.of("CASCO", "MASTROS")), false)));

		assertEquals("FB1", tela.feedbackId());
		assertTrue(tela.resumoTexto().contains("Tempestade"));
		assertTrue(tela.resumoTexto().contains("sofreu 2 dano(s)"));
		assertTrue(tela.botaoConfirmar().isEnabled());
		assertEquals("OK", tela.botaoConfirmar().getText());
		pintar(tela);

		tela.botaoConfirmar().doClick();
		assertEquals(1, confirmacoes.size());
	}

	@Test
	void telaMostraEscapouSemDanoEConfirmaApenasUmaVez() {
		List<Boolean> confirmacoes = new ArrayList<>();
		TelaFeedbackEvento tela = new TelaFeedbackEvento(() -> confirmacoes.add(true));
		tela.iniciar(ModelosTeste.visao(payload(true, JsonArray.empty(), false)));
		assertTrue(tela.resumoTexto().contains("escapou sem sofrer dano"));
		pintar(tela);
		tela.botaoConfirmar().doClick();
		tela.botaoConfirmar().doClick();
		assertEquals(1, confirmacoes.size());
	}

	@Test
	void feedbackJaConfirmadoDesabilitaOBotao() {
		TelaFeedbackEvento tela = new TelaFeedbackEvento(() -> {
		});
		tela.iniciar(ModelosTeste.visao(payload(false, JsonArray.ofStrings(List.of("CASCO")), true)));
		assertFalse(tela.botaoConfirmar().isEnabled());
	}

	@Test
	void feedbackDePosBatalhaDoMedicoExibeTesteERecuperacao() {
		List<Boolean> confirmacoes = new ArrayList<>();
		TelaFeedbackEvento tela = new TelaFeedbackEvento(() -> confirmacoes.add(true));
		JsonObject dado = JsonObject.builder()
				.put("face", "SUCESSO_1").put("sucesso", true).put("valorNumerico", BigDecimal.ZERO)
				.build();
		JsonObject teste = JsonObject.builder()
				.put("id", "T7").put("pericia", "LIDERANCA")
				.put("dados", JsonArray.of(dado, dado))
				.build();
		JsonObject feedback = JsonObject.builder()
				.put("id", "FB7")
				.put("tipo", "ESPECIALISTA_POS_BATALHA")
				.put("titulo", "Médico do navio — pós-batalha")
				.put("descricao", "Médico do navio: teste de Liderança com 2 sucesso(s); recuperou 1 "
						+ "tripulação(ões) (tripulação 2/3 → 3/3)")
				.put("jogadorAfetado", "J1")
				.put("pericia", "LIDERANCA")
				.put("resultado", "Recuperou 1 tripulação(ões)")
				.put("intensidade", BigDecimal.ZERO)
				.put("escapou", true)
				.put("locaisDano", JsonArray.empty())
				.put("confirmado", false)
				.put("teste", teste)
				.build();
		JsonObject payload = JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.build())
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("feedbackEvento", feedback)
						.build())
				.build();

		tela.iniciar(ModelosTeste.visao(payload));

		assertTrue(tela.resumoTexto().contains("Médico do navio"), tela.resumoTexto());
		assertTrue(tela.resumoTexto().contains("Liderança"), tela.resumoTexto());
		assertTrue(tela.resumoTexto().contains("Recuperou 1 tripulação"), tela.resumoTexto());
		assertEquals("OK", tela.botaoConfirmar().getText());
		pintar(tela);
		tela.botaoConfirmar().doClick();
		assertEquals(1, confirmacoes.size());
	}

	@Test
	void feedbackDeImunidadeDaPragaExibeProtecaoDoMedico() {
		TelaFeedbackEvento tela = new TelaFeedbackEvento(() -> { });
		JsonObject feedback = JsonObject.builder()
				.put("id", "FB8")
				.put("tipo", "PRAGA")
				.put("titulo", "Praga")
				.put("descricao", "Praga: Médico do navio protegeu a tripulação de J1 no porto bloqueado Porto Teste.")
				.put("jogadorAfetado", "J1")
				.put("pericia", "")
				.put("resultado", "IMUNE à Praga — nenhum impacto em tripulação")
				.put("intensidade", BigDecimal.ZERO)
				.put("escapou", true)
				.put("locaisDano", JsonArray.empty())
				.put("confirmado", false)
				.build();
		JsonObject payload = JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.build())
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("feedbackEvento", feedback)
						.build())
				.build();

		tela.iniciar(ModelosTeste.visao(payload));

		assertTrue(tela.resumoTexto().contains("Praga"), tela.resumoTexto());
		assertTrue(tela.resumoTexto().contains("Médico do navio"), tela.resumoTexto());
		assertTrue(tela.resumoTexto().contains("IMUNE à Praga"), tela.resumoTexto());
		pintar(tela);
	}

	@Test
	void feedbackDeFalhaDeRastreioInformaFalhaEDadosComBotaoProsseguir() {
		List<Boolean> confirmacoes = new ArrayList<>();
		TelaFeedbackEvento tela = new TelaFeedbackEvento(() -> confirmacoes.add(true));
		tela.iniciar(ModelosTeste.visao(payloadRastreio(false)));

		assertEquals("FB2", tela.feedbackId());
		assertTrue(tela.resumoTexto().contains("Rastreio de mercador falhou"));
		assertTrue(tela.resumoTexto().contains("FALHA"));
		assertEquals("PROSSEGUIR", tela.botaoConfirmar().getText());
		assertTrue(tela.botaoConfirmar().isEnabled());
		pintar(tela);

		tela.botaoConfirmar().doClick();
		assertEquals(1, confirmacoes.size());
	}
}
