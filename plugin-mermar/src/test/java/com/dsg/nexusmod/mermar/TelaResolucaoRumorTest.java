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
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class TelaResolucaoRumorTest {

	private static JsonObject rumor(String acao, String local, boolean manterVisivel) {
		return JsonObject.builder()
				.put("id", "RUMOR-01")
				.put("nome", "Rumor verdadeiro de porto")
				.put("texto", "[placeholder] O rumor verdadeiro fala de um tesouro em P01.")
				.put("placeholder", true)
				.put("efeitoResolvido", false)
				.put("efeitoConfirmado", false)
				.put("dadosProvisorios", true)
				.put("recompensaOuro", BigDecimal.valueOf(5))
				.put("revelarAoInvestigar", true)
				.put("manterVisivel", manterVisivel)
				.put("permiteOutroRumor", false)
				.put("local", local)
				.put("acao", acao)
				.put("pericia", "PORTO".equals(acao) ? "INFLUENCIA" : "RASTREAR")
				.put("efeitoCodigo", "RUMOR_PADRAO")
				.build();
	}

	private static JsonObject posicao(boolean emPorto, String local) {
		return emPorto
				? JsonObject.builder().put("zona", "Z01").put("porto", local).put("local", "PORTO").build()
				: JsonObject.builder().put("zona", local).put("porto", "").put("local", "MAR").build();
	}

	private static JsonObject payload(boolean emPorto, String local) {
		JsonObject publica = JsonObject.builder()
				.put("estado", "EM_ANDAMENTO")
				.put("jogadorAtivo", "J1")
				.put("acoesRestantes", BigDecimal.valueOf(2))
				.put("posicoes", JsonObject.builder().put("J1", posicao(emPorto, local)).build())
				.put("tabuleiro", JsonObject.builder()
						.put("portos", JsonArray.of(JsonObject.builder()
								.put("id", "P01").put("nome", "Nassau").build()))
						.put("zonas", JsonArray.of(JsonObject.builder()
								.put("id", "Z01").put("nome", "Nassau").build()))
						.build())
				.build();
		JsonObject privada = JsonObject.builder()
				.put("jogador", "J1")
				.put("recursos", JsonObject.builder()
						.put("capitao", JsonObject.builder().put("nome", "Edward Taylor").build())
						.put("navio", JsonObject.builder()
								.put("tipoRotulo", "Galeão").put("nome", "Vingança").build())
						.put("ouro", BigDecimal.valueOf(37))
						.build())
				.build();
		return JsonObject.builder()
				.put("visaoPublica", publica)
				.put("visaoPrivada", privada)
				.build();
	}

	private static JsonObject dado(String face, boolean sucesso, int valor) {
		return JsonObject.builder()
				.put("face", face)
				.put("sucesso", sucesso)
				.put("valorNumerico", BigDecimal.valueOf(valor))
				.build();
	}

	private static JsonObject testeSucesso() {
		return JsonObject.builder()
				.put("pericia", "INFLUENCIA")
				.put("quantidadeDados", BigDecimal.valueOf(4))
				.put("sucessos", BigDecimal.valueOf(2))
				.put("sucesso", true)
				.put("dados", JsonArray.of(
						dado("SUCESSO_1", true, 0),
						dado("SUCESSO_2", true, 0),
						dado("UM", false, 1),
						dado("DOIS", false, 2)))
				.build();
	}

	private static JsonObject testeFalha() {
		return JsonObject.builder()
				.put("pericia", "INFLUENCIA")
				.put("quantidadeDados", BigDecimal.valueOf(2))
				.put("sucessos", BigDecimal.valueOf(0))
				.put("sucesso", false)
				.put("dados", JsonArray.of(
						dado("UM", false, 1),
						dado("DOIS", false, 2)))
				.build();
	}

	private static Envelope resultado(boolean sucesso, JsonObject teste, boolean cartaMantida,
			boolean cartaDescartada, boolean gloriaGanha, boolean cartaGloriaConcedida, int ouroRecebido,
			String efeitoDetalhe, boolean escolhaPendente, JsonObject rumor) {
		JsonObject.Builder resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR)
				.put("operacao", "INVESTIGAR")
				.put("sucesso", sucesso)
				.put("cartaMantida", cartaMantida)
				.put("cartaDescartada", cartaDescartada)
				.put("gloriaGanha", gloriaGanha)
				.put("cartaGloriaConcedida", cartaGloriaConcedida)
				.put("ouroRecebido", BigDecimal.valueOf(ouroRecebido));
		if (teste != null) {
			resultado.put("teste", teste);
		}
		if (efeitoDetalhe != null && !efeitoDetalhe.isBlank()) {
			resultado.put("efeitoDetalhe", efeitoDetalhe);
		}
		if (escolhaPendente) {
			resultado.put("escolhaPendente", true);
		}
		if (rumor != null) {
			resultado.put("rumor", rumor);
		}
		JsonObject resposta = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", resultado.build())
				.build();
		return new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, resposta);
	}

	@FunctionalInterface
	private interface EnviadorFake extends TelaResolucaoRumor.Enviador {
	}

	private static TelaResolucaoRumor tela(EnviadorFake enviador, BarramentoRede barramento,
			List<Boolean> voltou) {
		return new TelaResolucaoRumor(CatalogoXml.carregar(), enviador, ModelosTeste.fonte(barramento), () -> voltou.add(true));
	}

	private static void pintar(TelaResolucaoRumor tela) {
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
	void telaDePortoMostraCabecalhoCartaRequisitoEPericiaAntesDoResultado() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<Boolean> voltou = new ArrayList<>();
		TelaResolucaoRumor tela = tela(comando -> {
		}, barramento, voltou);
		JsonObject rumor = rumor("PORTO", "P01", false);
		tela.iniciar(ModelosTeste.visao(payload(true, "P01")), ModelosTeste.objeto(rumor));

		assertEquals("PORTO DE NASSAU - RESOLVER RUMOR", tela.tituloTela());
		assertEquals("Rumor verdadeiro de porto", tela.tituloRumor());
		assertEquals("CAPITÃO EDWARD TAYLOR", tela.textoCapitao());
		assertEquals("NAVIO GALEÃO \"Vingança\"", tela.textoNavio());
		assertEquals("OURO DISPONÍVEL: 37", tela.textoOuro());
		assertEquals("AÇÕES RESTANTES: 2/3", tela.textoAcoesRestantes());
		assertTrue(tela.textoRequisito().contains("Aportar em Nassau"));
		assertTrue(tela.textoRequisito().contains("Teste de Influência"));
		assertTrue(tela.textoRecompensa().contains("5 Ouros"));
		assertTrue(tela.textoRecompensa().contains("+1 Ponto de Glória"));
		assertTrue(tela.textoRecompensa().contains("Carta de Glória"));
		assertEquals("Descartar após resolver", tela.textoNota());
		assertEquals("Influência", tela.periciaTeste());
		assertEquals("AGUARDANDO", tela.textoVeredito());
		assertTrue(tela.rumorPlaceholder());
		assertTrue(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("Aguardando")));
		assertEquals("Rolando os dados...", tela.textoFeedback());
		pintar(tela);
	}

	@Test
	void telaDeMarUsaTituloDaZonaERequisitoDeRastrear() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoRumor tela = tela(comando -> {
		}, barramento, new ArrayList<>());
		JsonObject rumor = rumor("RASTREAR", "Z01", false);
		tela.iniciar(ModelosTeste.visao(payload(false, "Z01")), ModelosTeste.objeto(rumor));

		assertEquals("MAR DE NASSAU - RESOLVER RUMOR", tela.tituloTela());
		assertTrue(tela.textoRequisito().contains("Rastrear no mar de Nassau"));
		assertTrue(tela.textoRequisito().contains("Teste de Rastrear"));
		assertEquals("Rastrear", tela.periciaTeste());
	}

	@Test
	void resultadoDeSucessoExibeDadosVereditoEDesfechoEConfirmaUmaVez() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<Boolean> voltou = new ArrayList<>();
		TelaResolucaoRumor tela = tela(comando -> {
		}, barramento, voltou);
		JsonObject rumor = rumor("PORTO", "P01", true);
		tela.iniciar(ModelosTeste.visao(payload(true, "P01")), ModelosTeste.objeto(rumor));
		assertEquals("NÃO descartar se bem-sucedido", tela.textoNota());

		barramento.publicar(resultado(true, testeSucesso(), true, false, true, true, 5,
				"Rumor aplicado com detalhe", false, rumor));

		assertEquals("SUCESSO", tela.textoVeredito());
		assertEquals(Boolean.TRUE, tela.verdadeiro());
		assertEquals(4, tela.dados().size());
		assertEquals(2, tela.sucessosDados());
		assertEquals(4, tela.totalDados());
		assertTrue(tela.dados().get(0).sucesso());
		assertFalse(tela.dados().get(2).sucesso());
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Teste bem-sucedido")));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("+1 Ponto de Glória")));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("1 Carta de Glória")));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("permanece visível no seu Tabuleiro")));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Recebeu:") && linha.contains("5 Ouros")));
		assertTrue(tela.textoFeedback().contains("Relatório pronto"));
		assertEquals("CONFIRMAR E RETORNAR AO MAPA", tela.botaoConfirmar().getText());
		assertFalse(tela.operacaoConfirmada());
		pintar(tela);

		tela.botaoConfirmar().doClick();
		assertTrue(tela.operacaoConfirmada());
		assertEquals(1, voltou.size());
		tela.confirmar();
		assertEquals(1, voltou.size(), "confirmação deve chamar aoVoltar apenas uma vez");
	}

	@Test
	void resultadoDeFalhaExibeVereditoFalsoECartaDescartada() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<Boolean> voltou = new ArrayList<>();
		TelaResolucaoRumor tela = tela(comando -> {
		}, barramento, voltou);
		JsonObject rumor = rumor("PORTO", "P01", false);
		tela.iniciar(ModelosTeste.visao(payload(true, "P01")), ModelosTeste.objeto(rumor));

		barramento.publicar(resultado(false, testeFalha(), false, true, false, false, 0, "", false,
				rumor));

		assertEquals("FALHA", tela.textoVeredito());
		assertEquals(Boolean.FALSE, tela.verdadeiro());
		assertEquals(2, tela.dados().size());
		assertEquals(0, tela.sucessosDados());
		assertTrue(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("O rumor era falso")));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Carta descartada")));
		assertEquals("CONFIRMAR E RETORNAR AO MAPA", tela.botaoConfirmar().getText());
		pintar(tela);

		tela.botaoConfirmar().doClick();
		assertTrue(tela.operacaoConfirmada());
		assertEquals(1, voltou.size());
	}

	@Test
	void erroDoServidorExibeVereditoErroEFeedbackEPermiteVoltar() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<Boolean> voltou = new ArrayList<>();
		TelaResolucaoRumor tela = tela(comando -> {
		}, barramento, voltou);
		tela.iniciar(ModelosTeste.visao(payload(true, "P01")), ModelosTeste.objeto(rumor("PORTO", "P01", false)));

		barramento.publicar(new Envelope(TipoMensagem.ERRO, "P1", "J1", 1,
				JsonObject.builder()
						.put("codigo", "RUMOR_LOCAL_INVALIDO")
						.put("mensagem", "Rumor deve ser investigado no porto P01")
						.build()));

		assertEquals("ERRO", tela.textoVeredito());
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("RUMOR_LOCAL_INVALIDO")));
		assertTrue(tela.textoFeedback().contains("RUMOR_LOCAL_INVALIDO"));
		pintar(tela);
		tela.botaoConfirmar().doClick();
		assertTrue(tela.operacaoConfirmada());
		assertEquals(1, voltou.size());
	}

	@Test
	void escolhaPendenteMudaOBotaoDoRodape() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoRumor tela = tela(comando -> {
		}, barramento, new ArrayList<>());
		JsonObject rumor = rumor("PORTO", "P01", false);
		tela.iniciar(ModelosTeste.visao(payload(true, "P01")), ModelosTeste.objeto(rumor));

		barramento.publicar(resultado(true, testeSucesso(), false, true, true, true, 5,
				"Escolha do efeito pendente", true, rumor));

		assertEquals("SUCESSO", tela.textoVeredito());
		assertEquals("RESOLVER ESCOLHA PENDENTE", tela.botaoConfirmar().getText());
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Escolha do efeito pendente")));
		pintar(tela);
	}
}
