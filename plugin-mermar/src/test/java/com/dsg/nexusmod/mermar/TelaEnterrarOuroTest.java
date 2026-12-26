package com.dsg.nexusmod.mermar;

import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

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

class TelaEnterrarOuroTest {

	private static JsonObject payload(int ouro, int ouroEnterrado, int acoes, String zona,
			String portoAtual, String portoOrigem, List<String> atividades) {
		JsonObject publica = JsonObject.builder()
				.put("estado", "EM_ANDAMENTO")
				.put("jogadorAtivo", "J1")
				.put("acoesRestantes", BigDecimal.valueOf(acoes))
				.put("posicoes", JsonObject.builder()
						.put("J1", JsonObject.builder()
								.put("zona", zona).put("porto", portoAtual).put("local", "PORTO").build())
						.build())
				.put("tabuleiro", JsonObject.builder()
						.put("portos", JsonArray.of(
								JsonObject.builder().put("id", "P01").put("nome", "Havana").build(),
								JsonObject.builder().put("id", "P02").put("nome", "Santo Domingo").build()))
						.build())
				.build();
		JsonObject privada = JsonObject.builder()
				.put("jogador", "J1")
				.put("recursos", JsonObject.builder()
						.put("ouro", BigDecimal.valueOf(ouro))
						.put("ouroEnterrado", BigDecimal.valueOf(ouroEnterrado))
						.put("capitao", JsonObject.builder()
								.put("id", "CAP-01")
								.put("nome", "Edward Taylor")
								.put("nacionalidade", "INGLATERRA")
								.put("portoOrigem", portoOrigem)
								.build())
						.put("navio", JsonObject.builder().put("tipoRotulo", "Galeão").build())
						.build())
				.put("porto", JsonObject.builder()
						.put("porto", portoAtual)
						.putStrings("atividadesUtilizadas", atividades)
						.build())
				.build();
		return JsonObject.builder()
				.put("visaoPublica", publica)
				.put("visaoPrivada", privada)
				.build();
	}

	private static Envelope resultadoEnterro(int quantidade, int total, int pontos, int ouro) {
		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ENTERRAR_OURO)
				.put("quantidadeEnterrada", BigDecimal.valueOf(quantidade))
				.put("ouroEnterrado", BigDecimal.valueOf(total))
				.put("pontosSecretos", BigDecimal.valueOf(pontos))
				.put("ouro", BigDecimal.valueOf(ouro))
				.build();
		JsonObject resposta = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", resultado)
				.build();
		return new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, resposta);
	}

	private static EventoJogo aguardarComando(List<EventoJogo> enviados, Predicate<EventoJogo> condicao) {
		long prazo = System.nanoTime() + 2_000_000_000L;
		while (System.nanoTime() < prazo) {
			for (EventoJogo comando : enviados) {
				if (condicao.test(comando)) {
					return comando;
				}
			}
			try {
				Thread.sleep(5);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				throw new AssertionError(e);
			}
		}
		throw new AssertionError("Comando não enviado; enviados=" + enviados);
	}

	private static TelaEnterrarOuro tela(List<EventoJogo> enviados, BarramentoRede barramento,
			List<Boolean> voltou) {
		return new TelaEnterrarOuro(CatalogoXml.carregar(), enviados::add, ModelosTeste.fonte(barramento),
				() -> voltou.add(true));
	}

	private static void pintar(TelaEnterrarOuro tela) {
		tela.setSize(1180, 760);
		tela.doLayout();
		BufferedImage imagem = new BufferedImage(1180, 760, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			tela.paint(g);
		} finally {
			g.dispose();
		}
	}

	@Test
	void selecionaQuantiaPorStepperAtalhosECampoEEnviaComando() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<Boolean> voltou = new ArrayList<>();
		TelaEnterrarOuro tela = tela(enviados, barramento, voltou);
		tela.iniciar(ModelosTeste.visao(payload(45, 15, 2, "Z01", "P01", "P01", List.of())));

		assertEquals(15, tela.ouroEnterradoTotal());
		assertEquals(1, tela.pontosSecretosAtuais());
		assertEquals(5, tela.quantidadeSelecionada(), "seleção inicial completa o próximo ponto");
		assertEquals(45, tela.maximoSelecionavelTela());
		assertTrue(tela.textoSugestao().contains("+1 Ponto de Glória"));
		assertTrue(tela.textoLocal().contains("Havana"));
		assertTrue(tela.textoStatus().contains("Ouro restante a bordo"));
		assertTrue(tela.botaoConfirmar().isEnabled());
		pintar(tela);

		tela.botaoMaisTela().doClick();
		assertEquals(6, tela.quantidadeSelecionada());
		tela.botaoMenosTela().doClick();
		assertEquals(5, tela.quantidadeSelecionada());

		tela.botaoTudoTela().doClick();
		assertEquals(45, tela.quantidadeSelecionada());
		tela.botaoProximoTela().doClick();
		assertEquals(5, tela.quantidadeSelecionada());

		tela.campoQuantidadeTela().setText("12");
		assertEquals(12, tela.quantidadeSelecionada());
		tela.botaoConfirmar().doClick();
		EventoJogo comando = aguardarComando(enviados,
				c -> AcaoPorto.ATIVIDADE_ENTERRAR_OURO.equals(c.getString("atividade").orElse("")));
		assertEquals(Partida.ACAO_PORTO, comando.getString("acao").orElse(""));
		assertEquals(12, comando.getNumber("quantidade").orElseThrow().intValue());
		assertFalse(tela.botaoConfirmar().isEnabled(), "envio em andamento bloqueia novo clique");
		pintar(tela);

		barramento.publicar(resultadoEnterro(12, 27, 2, 33));
		assertTrue(tela.operacaoConfirmada());
		assertEquals(1, voltou.size());
		assertEquals(33, tela.ouro());
		assertEquals(27, tela.ouroEnterradoTotal());
		assertEquals(2, tela.pontosSecretosAtuais());
	}

	@Test
	void stMaartenDescontaTaxaDeCincoOuroDoMaximo() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<Boolean> voltou = new ArrayList<>();
		TelaEnterrarOuro tela = tela(enviados, barramento, voltou);
		tela.iniciar(ModelosTeste.visao(payload(20, 8, 2, "Z13", "P01", "P01", List.of())));

		assertEquals(5, tela.taxaZona());
		assertEquals(15, tela.maximoSelecionavelTela());
		assertTrue(tela.textoAviso().contains("St. Maarten"));
		assertTrue(tela.textoStatus().contains("taxa"));
		tela.botaoTudoTela().doClick();
		assertEquals(15, tela.quantidadeSelecionada());

		tela.campoQuantidadeTela().setText("16");
		assertEquals(16, tela.quantidadeSelecionada());
		assertFalse(tela.botaoConfirmar().isEnabled(), "acima do máximo não confirma");
		assertTrue(tela.textoSugestao().contains("acima do Ouro disponível"));

		tela.botaoTudoTela().doClick();
		assertTrue(tela.botaoConfirmar().isEnabled());
		tela.botaoConfirmar().doClick();
		EventoJogo comando = aguardarComando(enviados,
				c -> AcaoPorto.ATIVIDADE_ENTERRAR_OURO.equals(c.getString("atividade").orElse("")));
		assertEquals(15, comando.getNumber("quantidade").orElseThrow().intValue());

		barramento.publicar(new Envelope(TipoMensagem.ERRO, "P1", "J1", 1,
				JsonObject.builder()
						.put("codigo", "OURO_INSUFICIENTE")
						.put("mensagem", "Ouro a bordo insuficiente")
						.build()));
		assertTrue(tela.textoFeedback().contains("OURO_INSUFICIENTE"));
		assertTrue(tela.botaoConfirmar().isEnabled(), "erro do servidor libera nova tentativa");
	}

	@Test
	void resultadoDuplicadoReabilitaOConfirmar() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<Boolean> voltou = new ArrayList<>();
		TelaEnterrarOuro tela = tela(enviados, barramento, voltou);
		tela.iniciar(ModelosTeste.visao(payload(50, 0, 2, "Z01", "P01", "P01", List.of())));
		tela.botaoTudoTela().doClick();
		tela.botaoConfirmar().doClick();
		aguardarComando(enviados,
				c -> AcaoPorto.ATIVIDADE_ENTERRAR_OURO.equals(c.getString("atividade").orElse("")));
		assertFalse(tela.botaoConfirmar().isEnabled());

		JsonObject resposta = JsonObject.builder()
				.put("aplicado", false)
				.put("duplicado", true)
				.put("detalhe", "Duplicado")
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, resposta));

		assertTrue(tela.botaoConfirmar().isEnabled());
		assertTrue(tela.textoFeedback().contains("duplicado"));
		assertTrue(voltou.isEmpty());
	}

	@Test
	void atividadeJaUsadaBloqueiaEnterroEMantemSaida() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<Boolean> voltou = new ArrayList<>();
		TelaEnterrarOuro tela = tela(enviados, barramento, voltou);
		tela.iniciar(ModelosTeste.visao(payload(50, 0, 1, "Z01", "P01", "P01",
				List.of(AcaoPorto.ATIVIDADE_ENTERRAR_OURO))));

		assertFalse(tela.botaoConfirmar().isEnabled());
		assertTrue(tela.textoMotivo().contains("já foi realizado"));
		tela.botaoConfirmar().doClick();
		assertTrue(enviados.isEmpty(), "atividade usada não deve enviar comando");
		pintar(tela);

		tela.botaoVoltar().doClick();
		assertEquals(1, voltou.size());
	}

	@Test
	void foraDaVezDesabilitaControlesDeEnterro() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<Boolean> voltou = new ArrayList<>();
		JsonObject payload = payload(100, 0, 2, "Z01", "P02", "P01", List.of());
		JsonObject publica = payload.getObject("visaoPublica").orElseThrow();
		JsonObject publicaOutro = JsonObject.builder()
				.put("estado", publica.getString("estado").orElse(""))
				.put("jogadorAtivo", "J2")
				.put("acoesRestantes", publica.getNumber("acoesRestantes").orElse(BigDecimal.ZERO))
				.put("posicoes", publica.getObject("posicoes").orElse(JsonObject.empty()))
				.put("tabuleiro", publica.getObject("tabuleiro").orElse(JsonObject.empty()))
				.build();
		JsonObject outroTurno = JsonObject.builder()
				.put("visaoPublica", publicaOutro)
				.put("visaoPrivada", payload.getObject("visaoPrivada").orElse(JsonObject.empty()))
				.build();
		TelaEnterrarOuro tela = tela(enviados, barramento, voltou);
		tela.iniciar(ModelosTeste.visao(outroTurno));

		assertFalse(tela.botaoConfirmar().isEnabled());
		assertFalse(tela.botaoTudoTela().isEnabled());
		assertFalse(tela.campoQuantidadeTela().isEnabled());
		assertTrue(tela.textoMotivo().contains("Aguarde sua vez"));
		assertTrue(tela.textoAviso().contains("porto de origem"));
		tela.botaoConfirmar().doClick();
		assertTrue(enviados.isEmpty());
	}
}
