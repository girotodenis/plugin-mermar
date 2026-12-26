package com.dsg.nexusmod.mermar;

import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;
import com.dsg.nexusmod.ui.TaskNotificationType;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class TelaRecrutamentoTripulacaoTest {

	private static JsonObject payload(int tripulacaoAtual, int capacidade, int ouro) {
		return payload(tripulacaoAtual, capacidade, ouro, 2);
	}

	private static JsonObject payload(int tripulacaoAtual, int capacidade, int ouro, int acoesRestantes) {
		JsonObject publica = JsonObject.builder()
				.put("estado", "EM_ANDAMENTO")
				.put("jogadorAtivo", "J1")
				.put("acoesRestantes", BigDecimal.valueOf(acoesRestantes))
				.put("posicoes", JsonObject.builder()
						.put("J1", JsonObject.builder()
								.put("zona", "Z04").put("porto", "P04").put("local", "PORTO").build())
						.build())
				.put("tabuleiro", JsonObject.builder()
						.put("portos", JsonArray.of(JsonObject.builder()
								.put("id", "P04").put("nome", "Havana").build()))
						.build())
				.build();
		JsonObject privada = JsonObject.builder()
				.put("jogador", "J1")
				.put("recursos", JsonObject.builder()
						.put("ouro", BigDecimal.valueOf(ouro))
						.put("tripulacaoAtual", BigDecimal.valueOf(tripulacaoAtual))
						.put("capitao", JsonObject.builder()
								.put("id", "CAP-01")
								.put("nome", "Edward Taylor")
								.put("nacionalidade", "INGLATERRA")
								.put("pericias", JsonObject.builder()
										.put("lideranca", BigDecimal.valueOf(2))
										.build())
								.build())
						.put("navio", JsonObject.builder()
								.put("tipoRotulo", "Galeão")
								.put("tripulacao", BigDecimal.valueOf(capacidade))
								.build())
						.build())
				.put("porto", JsonObject.builder()
						.put("porto", "P04")
						.putStrings("atividadesUtilizadas", List.of())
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

	private static JsonObject testeFalha() {
		return JsonObject.builder()
				.put("pericia", "LIDERANCA")
				.put("quantidadeDados", BigDecimal.valueOf(2))
				.put("sucessos", BigDecimal.valueOf(0))
				.put("sucesso", false)
				.put("dados", JsonArray.of(dado("UM", false, 1), dado("DOIS", false, 2)))
				.build();
	}

	private static JsonObject testeSucesso() {
		return JsonObject.builder()
				.put("pericia", "LIDERANCA")
				.put("quantidadeDados", BigDecimal.valueOf(2))
				.put("sucessos", BigDecimal.valueOf(1))
				.put("sucesso", true)
				.put("dados", JsonArray.of(dado("SUCESSO_1", true, 0), dado("UM", false, 1)))
				.build();
	}

	private static Envelope resultado(String operacao, boolean sucesso, JsonObject teste, int capacidade,
			int tripulacaoAtual, int faltantes, int ouro, int contratados, int custo) {
		JsonObject.Builder resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_RECRUTAR)
				.put("operacao", operacao)
				.put("sucesso", sucesso)
				.put("capacidade", BigDecimal.valueOf(capacidade))
				.put("tripulacaoAtual", BigDecimal.valueOf(tripulacaoAtual))
				.put("faltantes", BigDecimal.valueOf(faltantes))
				.put("ouro", BigDecimal.valueOf(ouro));
		if (teste != null) {
			resultado.put("teste", teste);
		}
		if (AcaoPorto.RECRUTAMENTO_CONFIRMAR.equals(operacao)) {
			resultado.put("contratados", BigDecimal.valueOf(contratados))
					.put("custo", BigDecimal.valueOf(custo));
		}
		JsonObject resposta = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("detalhe", "Teste processado")
				.put("resultado", resultado.build())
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

	private static TelaRecrutamentoTripulacao tela(List<EventoJogo> enviados, BarramentoRede barramento,
			List<Boolean> voltou) {
		return new TelaRecrutamentoTripulacao(CatalogoXml.carregar(), enviados::add, ModelosTeste.fonte(barramento),
				() -> voltou.add(true));
	}

	@Test
	void acaoDePortoAbertaPermiteIniciarRecrutamentoSemAcoesRestantes() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		TelaRecrutamentoTripulacao tela = tela(enviados, barramento, new ArrayList<>());
		tela.iniciar(ModelosTeste.visao(payload(0, 2, 10, 0)));
		assertEquals("ROLAR TESTE DE LIDERANÇA", tela.botaoConfirmarTela().getText());
		assertTrue(tela.botaoConfirmarTela().isEnabled());
		assertTrue(enviados.isEmpty(), "o teste só é rolado quando o jogador clica");
		tela.botaoConfirmarTela().doClick();
		EventoJogo teste = aguardarComando(enviados,
				c -> AcaoPorto.RECRUTAMENTO_TESTAR.equals(c.getString("operacao").orElse("")));
		assertEquals(AcaoPorto.ATIVIDADE_RECRUTAR, teste.getString("atividade").orElse(""));
	}

	@Test
	void sucessoNoTesteAplicaRecrutamentoGratisEApenasConfirmaParaVoltar() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<Boolean> voltou = new ArrayList<>();
		TelaRecrutamentoTripulacao tela = tela(enviados, barramento, voltou);
		tela.iniciar(ModelosTeste.visao(payload(0, 2, 10)));
		tela.botaoConfirmarTela().doClick();

		EventoJogo teste = aguardarComando(enviados,
				c -> AcaoPorto.RECRUTAMENTO_TESTAR.equals(c.getString("operacao").orElse("")));
		assertEquals(AcaoPorto.ATIVIDADE_RECRUTAR, teste.getString("atividade").orElse(""));
		assertEquals("ROLANDO LIDERANÇA...", tela.botaoConfirmarTela().getText());

		barramento.publicar(resultado(AcaoPorto.RECRUTAMENTO_TESTAR, true, testeSucesso(), 2, 0, 2, 10, 0, 0));
		EventoJogo confirmar = aguardarComando(enviados,
				c -> AcaoPorto.RECRUTAMENTO_CONFIRMAR.equals(c.getString("operacao").orElse("")));
		assertEquals(2, confirmar.getNumber("tripulantes").orElseThrow().intValue());
		assertEquals("SUCESSO", tela.textoVeredito());
		assertEquals(2, tela.dados().size());
		assertEquals(1, tela.sucessosDados());
		assertEquals("Liderança", tela.periciaTeste());

		barramento.publicar(resultado(AcaoPorto.RECRUTAMENTO_CONFIRMAR, true, testeSucesso(), 2, 2, 0, 10, 2, 0));
		assertTrue(tela.resultadoAplicado());
		assertEquals(2, tela.tripulacaoAtual());
		assertEquals(2, tela.contratados());
		assertEquals(0, tela.custoAplicado());
		assertEquals(10, tela.ouro());
		assertTrue(tela.efeitoRelatado().contains("custo 0 Ouro"));
		assertEquals("CONFIRMAR RECRUTAMENTO (0 OURO)", tela.botaoConfirmarTela().getText());
		assertTrue(tela.botaoConfirmarTela().isEnabled());
		assertTrue(voltou.isEmpty(), "sucesso aguarda o jogador confirmar para voltar");

		tela.botaoConfirmarTela().doClick();
		assertTrue(tela.operacaoConfirmada());
		assertEquals(1, voltou.size());
	}

	@Test
	void falhaNoTestePermiteEscolherQuantidadeEContratarPorDoisOurosCada() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<Boolean> voltou = new ArrayList<>();
		TelaRecrutamentoTripulacao tela = tela(enviados, barramento, voltou);
		tela.iniciar(ModelosTeste.visao(payload(0, 4, 10)));
		tela.botaoConfirmarTela().doClick();
		aguardarComando(enviados,
				c -> AcaoPorto.RECRUTAMENTO_TESTAR.equals(c.getString("operacao").orElse("")));

		barramento.publicar(resultado(AcaoPorto.RECRUTAMENTO_TESTAR, false, testeFalha(), 4, 0, 4, 10, 0, 0));
		assertFalse(tela.sucesso());
		assertEquals("FALHA", tela.textoVeredito());
		assertEquals(4, tela.selecionados(), "seleção inicial usa o máximo de vagas pagáveis");
		assertEquals(8, tela.custoSelecionado());
		assertEquals("CONFIRMAR RECRUTAMENTO (8 OURO)", tela.botaoConfirmarTela().getText());
		assertTrue(tela.podeAlterarSelecaoParaTeste());

		tela.alterarSelecao(-1);
		tela.alterarSelecao(-1);
		assertEquals(2, tela.selecionados());
		assertEquals(4, tela.custoSelecionado());
		assertEquals("CONFIRMAR RECRUTAMENTO (4 OURO)", tela.botaoConfirmarTela().getText());

		tela.botaoConfirmarTela().doClick();
		EventoJogo confirmar = aguardarComando(enviados,
				c -> AcaoPorto.RECRUTAMENTO_CONFIRMAR.equals(c.getString("operacao").orElse("")));
		assertEquals(2, confirmar.getNumber("tripulantes").orElseThrow().intValue());

		barramento.publicar(resultado(AcaoPorto.RECRUTAMENTO_CONFIRMAR, false, testeFalha(), 4, 2, 2, 6, 2, 4));
		assertTrue(tela.resultadoAplicado());
		assertEquals(2, tela.contratados());
		assertEquals(4, tela.custoAplicado());
		assertEquals(6, tela.ouro());
		assertTrue(tela.efeitoRelatado().contains("4 Ouro"));
		assertTrue(tela.operacaoConfirmada());
		assertEquals(1, voltou.size(), "confirmar o recrutamento retorna ao porto");
	}

	@Test
	void falhaRespeitaSaldoLimitandoQuantidadeMaxima() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<Boolean> voltou = new ArrayList<>();
		TelaRecrutamentoTripulacao tela = tela(enviados, barramento, voltou);
		tela.iniciar(ModelosTeste.visao(payload(0, 4, 3)));
		tela.botaoConfirmarTela().doClick();
		aguardarComando(enviados,
				c -> AcaoPorto.RECRUTAMENTO_TESTAR.equals(c.getString("operacao").orElse("")));

		barramento.publicar(resultado(AcaoPorto.RECRUTAMENTO_TESTAR, false, testeFalha(), 4, 0, 4, 3, 0, 0));
		assertEquals(1, tela.selecionados(), "com 3 Ouros só cabe 1 marinheiro a 2 Ouros");
		tela.alterarSelecao(1);
		assertEquals(1, tela.selecionados());
	}

	@Test
	void fecharAntesDeConfirmarEnviaCancelamentoESemMarcarOperacao() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<Boolean> voltou = new ArrayList<>();
		TelaRecrutamentoTripulacao tela = tela(enviados, barramento, voltou);
		tela.iniciar(ModelosTeste.visao(payload(0, 2, 10)));
		tela.botaoConfirmarTela().doClick();
		aguardarComando(enviados,
				c -> AcaoPorto.RECRUTAMENTO_TESTAR.equals(c.getString("operacao").orElse("")));
		barramento.publicar(resultado(AcaoPorto.RECRUTAMENTO_TESTAR, false, testeFalha(), 2, 0, 2, 10, 0, 0));

		tela.botaoFecharTela().doClick();
		aguardarComando(enviados,
				c -> AcaoPorto.RECRUTAMENTO_CANCELAR.equals(c.getString("operacao").orElse("")));
		assertFalse(tela.operacaoConfirmada());
		assertEquals(1, voltou.size());
	}

	@Test
	void erroExibeMensagemEDesabilitaConfirmacao() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<Boolean> voltou = new ArrayList<>();
		TelaRecrutamentoTripulacao tela = tela(enviados, barramento, voltou);
		tela.iniciar(ModelosTeste.visao(payload(0, 2, 10)));
		tela.botaoConfirmarTela().doClick();
		aguardarComando(enviados,
				c -> AcaoPorto.RECRUTAMENTO_TESTAR.equals(c.getString("operacao").orElse("")));

		JsonObject erro = JsonObject.builder()
				.put("codigo", "ATIVIDADE_REPETIDA")
				.put("mensagem", "Atividade já realizada")
				.build();
		barramento.publicar(new Envelope(TipoMensagem.ERRO, "P1", "J1", 2, erro));

		assertEquals("ERRO", tela.textoVeredito());
		assertFalse(tela.botaoConfirmarTela().isEnabled());
		assertTrue(tela.textoFeedback().contains("ATIVIDADE_REPETIDA"));
	}

	@Test
	void pinturaDaTelaDeRecrutamentoFunciona() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<Boolean> voltou = new ArrayList<>();
		TelaRecrutamentoTripulacao tela = tela(enviados, barramento, voltou);
		tela.iniciar(ModelosTeste.visao(payload(1, 4, 10)));
		tela.botaoConfirmarTela().doClick();
		aguardarComando(enviados,
				c -> AcaoPorto.RECRUTAMENTO_TESTAR.equals(c.getString("operacao").orElse("")));
		barramento.publicar(resultado(AcaoPorto.RECRUTAMENTO_TESTAR, false, testeFalha(), 4, 1, 3, 10, 0, 0));

		tela.setSize(1180, 760);
		tela.doLayout();
		BufferedImage imagem = new BufferedImage(1180, 760, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			tela.paint(g);
		} finally {
			g.dispose();
		}
		assertEquals("TAVERNA DO PORTO - RECRUTAR TRIPULAÇÃO", tela.tituloTela());
		assertTrue(tela.subtituloTela().contains("HAVANA"));
		assertEquals(2, tela.dadosLideranca());
	}

	@Test
	void falhaComSelecaoZeroPermiteEncerrarSemContratar() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<Boolean> voltou = new ArrayList<>();
		TelaRecrutamentoTripulacao tela = tela(enviados, barramento, voltou);
		tela.iniciar(ModelosTeste.visao(payload(0, 4, 1)));
		tela.botaoConfirmarTela().doClick();
		aguardarComando(enviados,
				c -> AcaoPorto.RECRUTAMENTO_TESTAR.equals(c.getString("operacao").orElse("")));

		barramento.publicar(resultado(AcaoPorto.RECRUTAMENTO_TESTAR, false, testeFalha(), 4, 0, 4, 1, 0, 0));
		assertEquals(0, tela.selecionados(), "sem Ouro suficiente o seletor fica em zero");
		assertEquals("ENCERRAR SEM CONTRATAR", tela.botaoConfirmarTela().getText());
		assertTrue(tela.botaoConfirmarTela().isEnabled());

		tela.botaoConfirmarTela().doClick();
		EventoJogo confirmar = aguardarComando(enviados,
				c -> AcaoPorto.RECRUTAMENTO_CONFIRMAR.equals(c.getString("operacao").orElse("")));
		assertEquals(0, confirmar.getNumber("tripulantes").orElseThrow().intValue());
	}

	@Test
	void zonaGratuitaUsaCustoPorTripulanteEnviadoPeloServidor() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<Boolean> voltou = new ArrayList<>();
		TelaRecrutamentoTripulacao tela = tela(enviados, barramento, voltou);
		tela.iniciar(ModelosTeste.visao(payload(0, 4, 0)));
		tela.botaoConfirmarTela().doClick();
		aguardarComando(enviados,
				c -> AcaoPorto.RECRUTAMENTO_TESTAR.equals(c.getString("operacao").orElse("")));

		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_RECRUTAR)
				.put("operacao", AcaoPorto.RECRUTAMENTO_TESTAR)
				.put("sucesso", false)
				.put("capacidade", BigDecimal.valueOf(4))
				.put("tripulacaoAtual", BigDecimal.valueOf(0))
				.put("faltantes", BigDecimal.valueOf(4))
				.put("ouro", BigDecimal.valueOf(0))
				.put("custoPorTripulante", BigDecimal.valueOf(0))
				.put("teste", testeFalha())
				.build();
		JsonObject resposta = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("detalhe", "Teste processado")
				.put("resultado", resultado)
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 2, resposta));

		assertEquals(4, tela.selecionados(), "zona gratuita completa todas as vagas");
		assertEquals(0, tela.custoSelecionado());
		assertEquals("CONFIRMAR RECRUTAMENTO (0 OURO)", tela.botaoConfirmarTela().getText());
	}

	@Test
	void resultadoDoTesteDeLiderancaViraNotificacaoDeSucessoOuFalha() throws Exception {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		NotificacoesFake notificacoes = new NotificacoesFake();
		TelaRecrutamentoTripulacao tela = tela(enviados, barramento, new ArrayList<>());
		tela.definirNotificador(notificacoes.notificador());
		tela.iniciar(ModelosTeste.visao(payload(0, 2, 10)));
		tela.botaoConfirmarTela().doClick();
		aguardarComando(enviados,
				c -> AcaoPorto.RECRUTAMENTO_TESTAR.equals(c.getString("operacao").orElse("")));

		barramento.publicar(resultado(AcaoPorto.RECRUTAMENTO_TESTAR, false, testeFalha(), 4, 0, 4, 10, 0, 0));
		SwingUtilities.invokeAndWait(() -> { });

		assertEquals(1, notificacoes.enviadas.size());
		NotificacoesFake.Enviada falha = notificacoes.enviadas.get(0);
		assertEquals(TaskNotificationType.WARN, falha.tipo());
		assertTrue(falha.mensagem().contains("Falhou"));
	}
}
