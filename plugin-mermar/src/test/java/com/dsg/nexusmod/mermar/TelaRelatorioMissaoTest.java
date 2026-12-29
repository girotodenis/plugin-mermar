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
import com.dsg.nexusmod.mermar.dominio.efeito.missao.ContratadorDeNavio;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class TelaRelatorioMissaoTest {

	private static JsonObject missao(String id, String status, String porto, String nome) {
		return JsonObject.builder()
				.put("id", id)
				.put("status", status)
				.put("porto", porto)
				.put("nome", nome)
				.put("dadosProvisorios", true)
				.build();
	}

	private static JsonObject payload(List<JsonObject> missoes, String porto, String decisaoId,
			List<String> opcoes) {
		JsonObject.Builder privada = JsonObject.builder()
				.put("jogador", "J1")
				.put("recursos", JsonObject.builder()
						.put("capitao", JsonObject.builder().put("nome", "Edward Taylor").build())
						.build())
				.put("porto", JsonObject.builder()
						.put("porto", porto)
						.putStrings("atividadesUtilizadas", List.of())
						.build());
		JsonObject.Builder publica = JsonObject.builder()
				.put("estado", "EM_ANDAMENTO")
				.put("jogadorAtivo", "J1")
				.put("posicoes", JsonObject.builder()
						.put("J1", JsonObject.builder()
								.put("zona", "Z04").put("porto", porto).put("local", "PORTO").build())
						.build())
				.put("missoes", JsonArray.of(missoes.toArray(com.dsg.nexusmod.json.JsonValue[]::new)))
				.put("tabuleiro", JsonObject.builder()
						.put("portos", JsonArray.of(JsonObject.builder()
								.put("id", porto).put("nome", "Tortuga").build()))
						.build());
		if (decisaoId != null) {
			JsonObject decisao = JsonObject.builder()
					.put("id", decisaoId)
					.put("jogador", "J1")
					.putStrings("opcoes", opcoes)
					.build();
			privada.put("decisaoPendente", decisao);
			publica.put("decisaoPendente", decisao);
		}
		return JsonObject.builder()
				.put("visaoPublica", publica.build())
				.put("visaoPrivada", privada.build())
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

	private static Envelope resultado(String missaoId, boolean sucesso, JsonObject teste, String novaMissao,
			boolean escolhaPendente, String missaoAtual) {
		JsonObject.Builder resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "REIVINDICAR")
				.put("missao", missaoId)
				.put("sucesso", sucesso)
				.put("missaoMantidaDisponivel", !sucesso);
		if (teste != null) {
			resultado.put("teste", teste);
		}
		if (novaMissao != null) {
			resultado.put("novaMissao", novaMissao);
		}
		if (escolhaPendente) {
			resultado.put("escolhaPendente", true).put("missaoAtual", missaoAtual);
		}
		JsonObject resposta = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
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

	private static TelaRelatorioMissao tela(EnviadorFake enviador, BarramentoRede barramento,
			List<Boolean> voltou, String missaoId) {
		return new TelaRelatorioMissao(CatalogoXml.carregar(), enviador, ModelosTeste.fonte(barramento), () -> voltou.add(true),
				missaoId);
	}

	@FunctionalInterface
	private interface EnviadorFake extends TelaRelatorioMissao.Enviador {
	}

	@Test
	void relatorioDeSucessoMostraCartaDadosVereditoEEfeitoAplicado() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<Boolean> voltou = new ArrayList<>();
		TelaRelatorioMissao tela = tela(comando -> {
		}, barramento, voltou, "CARTA-MISSAO-01");
		tela.iniciar(ModelosTeste.visao(payload(List.of(missao("CARTA-MISSAO-01", "DISPONIVEL", "P04", "Caçado")), "P04",
				null, List.of())));

		barramento.publicar(resultado("CARTA-MISSAO-01", true, testeSucesso(), "CARTA-MISSAO-13",
				false, null));

		assertEquals("PORTO DE TORTUGA - REIVINDICAR MISSÃO", tela.tituloTela());
		assertEquals("Caçado", tela.tituloMissao());
		assertTrue(tela.textoGanhe().contains("15 Ouro"));
		assertTrue(tela.textoGanhe().contains("Ponto de Glória"));
		assertTrue(tela.textoRequisito().contains("Teste de Influência"));
		assertEquals("Tortuga", tela.textoLugar());
		assertEquals("SUCESSO", tela.textoVeredito());
		assertEquals(4, tela.dados().size());
		assertEquals(2, tela.sucessosDados());
		assertEquals(4, tela.totalDados());
		assertTrue(tela.dados().get(0).sucesso());
		assertEquals("SUCESSO", tela.dados().get(0).rotulo());
		assertFalse(tela.dados().get(2).sucesso());
		assertEquals("FALHA", tela.dados().get(2).rotulo());
		assertEquals(2, tela.dados().get(3).pips());
		assertTrue(tela.efeitosRelatados().contains("Missão reivindicada com sucesso!"));
		assertTrue(tela.efeitosRelatados().contains("Adicionada ao seu Tabuleiro do Jogador"));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Nova missão revelada no tabuleiro: Reunir informação")));
		assertTrue(tela.textoFeedback().contains("Relatório pronto"));
		assertFalse(tela.operacaoConfirmada());

		tela.setSize(1180, 760);
		BufferedImage imagem = new BufferedImage(1180, 760, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			tela.paint(g);
		} finally {
			g.dispose();
		}

		tela.botaoConfirmar().doClick();
		assertTrue(tela.operacaoConfirmada());
		assertEquals(1, voltou.size());
	}

	@Test
	void relatorioDeCacadoMostraEfeitoAtivoERegistraMensagem() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<Boolean> voltou = new ArrayList<>();
		TelaRelatorioMissao tela = tela(comando -> {
		}, barramento, voltou, "CARTA-MISSAO-01");
		tela.iniciar(ModelosTeste.visao(payload(List.of(missao("CARTA-MISSAO-01", "DISPONIVEL", "P04", "Caçado")),
				"P04", null, List.of())));
		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "REIVINDICAR")
				.put("missao", "CARTA-MISSAO-01")
				.put("sucesso", true)
				.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto",
						"Caçado ativo: prioridade de caça pirata; navio pirata será colocado na sua zona no início do próximo turno")
				.build();
		JsonObject resposta = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", resultado)
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, resposta));

		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Caçado ativo") && linha.contains("prioridade de caça pirata")));
		assertTrue(tela.efeitosRelatados().stream()
				.noneMatch(linha -> linha.contains("CARTA-MISSAO-01") || linha.contains("CACADO-PIRATA")));
	}

	@Test
	void relatorioDeMagiaNegraMostraEfeitoAtivoSemCodigoCru() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<Boolean> voltou = new ArrayList<>();
		TelaRelatorioMissao tela = tela(comando -> {
		}, barramento, voltou, "CARTA-MISSAO-06");
		tela.iniciar(ModelosTeste.visao(payload(
				List.of(missao("CARTA-MISSAO-06", "DISPONIVEL", "P02", "Magia negra")),
				"P02", null, List.of())));
		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "REIVINDICAR")
				.put("missao", "CARTA-MISSAO-06")
				.put("sucesso", true)
				.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto",
						"Magia negra ativo: teste de Liderança em cada zona marítima alcançada (o primeiro ao sair do porto de reivindicação, um por zona); nenhuma zona testada ainda")
				.build();
		JsonObject resposta = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", resultado)
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, resposta));

		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Magia negra ativo")
						&& linha.contains("Liderança") && linha.contains("nenhuma zona testada")));
		assertTrue(tela.efeitosRelatados().stream()
				.noneMatch(linha -> linha.contains("CARTA-MISSAO-06") || linha.contains("MAGIA_NEGRA")));
	}

	@Test
	void relatorioDeCartaEspanholaDeCorsoMostraEfeitoAtivo() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<Boolean> voltou = new ArrayList<>();
		TelaRelatorioMissao tela = tela(comando -> {
		}, barramento, voltou, "CARTA-MISSAO-11");
		tela.iniciar(ModelosTeste.visao(payload(
				List.of(missao("CARTA-MISSAO-11", "DISPONIVEL", "P10", "Carta espanhola de corso")),
				"P10", null, List.of())));
		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "REIVINDICAR")
				.put("missao", "CARTA-MISSAO-11")
				.put("sucesso", true)
				.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto",
						"Carta espanhola de corso ativo: navios da nação ESPANHA ignoram você; outras nações tratam você como pirata; ataque mercante contra outra nação recebe +3 ouros; receber recompensa ESPANHA encerra a missão")
				.build();
		JsonObject resposta = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", resultado)
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, resposta));

		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Carta espanhola de corso ativo")
						&& linha.contains("ESPANHA") && linha.contains("+3 ouros")));
		assertTrue(tela.efeitosRelatados().stream()
				.noneMatch(linha -> linha.contains("CARTA_ESPANHOLA_DE_CORSO")));
	}

	@Test
	void relatorioDeCartaInglesaDeCorsoMostraEfeitoAtivo() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<Boolean> voltou = new ArrayList<>();
		TelaRelatorioMissao tela = tela(comando -> {
		}, barramento, voltou, "CARTA-MISSAO-15");
		tela.iniciar(ModelosTeste.visao(payload(
				List.of(missao("CARTA-MISSAO-15", "DISPONIVEL", "P14", "Carta inglesa de corso")),
				"P14", null, List.of())));
		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "REIVINDICAR")
				.put("missao", "CARTA-MISSAO-15")
				.put("sucesso", true)
				.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto",
						"Carta inglesa de corso ativo: navios da nação INGLATERRA ignoram você; outras nações tratam você como pirata; ataque mercante contra outra nação recebe +3 ouros; receber recompensa INGLATERRA encerra a missão")
				.build();
		JsonObject resposta = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", resultado)
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, resposta));

		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Carta inglesa de corso ativo")
						&& linha.contains("INGLATERRA") && linha.contains("+3 ouros")));
		assertTrue(tela.efeitosRelatados().stream()
				.noneMatch(linha -> linha.contains("CARTA_INGLESA_DE_CORSO")));
	}

	@Test
	void relatorioDeFalhaInformaQueMissaoContinuaDisponivelParaProximoTurno() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<Boolean> voltou = new ArrayList<>();
		TelaRelatorioMissao tela = tela(comando -> {
		}, barramento, voltou, "CARTA-MISSAO-01");
		tela.iniciar(ModelosTeste.visao(payload(List.of(missao("CARTA-MISSAO-01", "DISPONIVEL", "P04", "Caçado")), "P04",
				null, List.of())));

		barramento.publicar(resultado("CARTA-MISSAO-01", false, testeFalha(), null, false, null));

		assertEquals("FALHA", tela.textoVeredito());
		assertEquals(2, tela.dados().size());
		assertEquals(0, tela.sucessosDados());
		assertEquals(2, tela.totalDados());
		assertTrue(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains(
				"A missão continua disponível em jogo. Você poderá tentar novamente apenas no "
						+ "próximo turno, durante uma nova ação de Aportar.")));
		tela.botaoConfirmar().doClick();
		assertTrue(tela.operacaoConfirmada());
		assertEquals(1, voltou.size());
	}

	@Test
	void relatorioDeSucessoSemTesteNaoExibeDados() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<Boolean> voltou = new ArrayList<>();
		TelaRelatorioMissao tela = tela(comando -> {
		}, barramento, voltou, "CARTA-MISSAO-10");
		tela.iniciar(ModelosTeste.visao(payload(List.of(missao("CARTA-MISSAO-10", "DISPONIVEL", "P04", "Reunir poder")),
				"P04", null, List.of())));

		barramento.publicar(resultado("CARTA-MISSAO-10", true, null, "CARTA-MISSAO-18", false, null));

		assertEquals("SUCESSO", tela.textoVeredito());
		assertTrue(tela.dados().isEmpty());
		assertTrue(tela.efeitosRelatados().contains("Missão reivindicada com sucesso!"));
	}

	@Test
	void relatorioResolveLimiteDeMissaoDescartandoAnteriorERevelandoNova() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<Boolean> voltou = new ArrayList<>();
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		TelaRelatorioMissao tela = tela(enviados::add, barramento, voltou, "CARTA-MISSAO-01");
		tela.iniciar(ModelosTeste.visao(payload(List.of(
				missao("CARTA-MISSAO-06", "REIVINDICADA", "P02", "Magia negra"),
				missao("CARTA-MISSAO-01", "DISPONIVEL", "P04", "Caçado")), "P04", null, List.of())));

		barramento.publicar(resultado("CARTA-MISSAO-01", true, testeSucesso(), null, true,
				"CARTA-MISSAO-06"));
		assertEquals("SUCESSO", tela.textoVeredito());
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("limite de uma missão")));

		List<JsonObject> missoesComDecisao = List.of(
				missao("CARTA-MISSAO-06", "REIVINDICADA", "P02", "Magia negra"),
				missao("CARTA-MISSAO-01", "DISPONIVEL", "P04", "Caçado"));
		barramento.publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2,
				payload(missoesComDecisao, "P04", "MISSAO_ESCOLHA_1",
						List.of("CARTA-MISSAO-06", "CARTA-MISSAO-01"))));

		EventoJogo escolha = aguardarComando(enviados,
				c -> Partida.ACAO_RESOLVER_DECISAO.equals(c.getString("acao").orElse("")));
		assertEquals("MISSAO_ESCOLHA_1", escolha.getString("decisaoId").orElse(""));
		assertEquals("CARTA-MISSAO-01", escolha.getString("opcao").orElse(""));

		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 3,
				JsonObject.builder()
						.put("aplicado", true)
						.put("duplicado", false)
						.put("resultado", JsonObject.builder()
								.put("acao", Partida.ACAO_RESOLVER_DECISAO)
								.put("opcao", "CARTA-MISSAO-01")
								.build())
						.build()));

		barramento.publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 4,
				payload(List.of(
						missao("CARTA-MISSAO-06", "DESCARTADA", "P02", "Magia negra"),
						missao("CARTA-MISSAO-01", "REIVINDICADA", "P04", "Caçado"),
						missao("CARTA-MISSAO-13", "DISPONIVEL", "P01", "Reunir informação")),
						"P04", null, List.of())));

		assertTrue(tela.efeitosRelatados().contains("Missão reivindicada com sucesso!"));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("(Antiga missão 'Magia negra' foi descartada)")));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Nova missão revelada no tabuleiro: Reunir informação")));
		assertTrue(tela.textoFeedback().contains("Relatório pronto"));
	}

	@Test
	void erroDeComandoApareceNoRelatorioEPermiteVoltarAoMapa() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<Boolean> voltou = new ArrayList<>();
		TelaRelatorioMissao tela = tela(comando -> {
		}, barramento, voltou, "CARTA-MISSAO-01");
		tela.iniciar(ModelosTeste.visao(payload(List.of(missao("CARTA-MISSAO-01", "DISPONIVEL", "P04", "Caçado")), "P04",
				null, List.of())));

		barramento.publicar(new Envelope(TipoMensagem.ERRO, "P1", "J1", 1,
				JsonObject.builder()
						.put("codigo", "MISSAO_PORTO_INVALIDO")
						.put("mensagem", "Missão deve ser reivindicada no porto indicado")
						.build()));

		assertEquals("ERRO", tela.textoVeredito());
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("MISSAO_PORTO_INVALIDO")));
		assertTrue(tela.textoFeedback().contains("MISSAO_PORTO_INVALIDO"));
		tela.botaoConfirmar().doClick();
		assertTrue(tela.operacaoConfirmada());
		assertEquals(1, voltou.size());
	}

	@Test
	void relatorioDeFraudeSujaMostraRequisitoDe12OurosEContraAdversarioFixo() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<Boolean> voltou = new ArrayList<>();
		TelaRelatorioMissao tela = tela(comando -> {
		}, barramento, voltou, "CARTA-MISSAO-17");
		tela.iniciar(ModelosTeste.visao(payload(
				List.of(missao("CARTA-MISSAO-17", "DISPONIVEL", "P09", "Fraude suja")),
				"P09", null, List.of())));

		assertTrue(tela.textoRequisito().contains("12 ouros"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("Adversário"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("tripulação 1"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("Liderança 2"), tela.textoRequisito());
		assertFalse(tela.textoRequisito().contains("FRAUDE_SUJA"), tela.textoRequisito());
		assertTrue(tela.textoMissao().contains("Fraude suja"), tela.textoMissao());
	}

	@Test
	void relatorioDeColonosEmPerigoMostraRequisitoEAdversarioFixo() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<Boolean> voltou = new ArrayList<>();
		TelaRelatorioMissao tela = tela(comando -> {
		}, barramento, voltou, "CARTA-MISSAO-18");
		tela.iniciar(ModelosTeste.visao(payload(
				List.of(missao("CARTA-MISSAO-18", "DISPONIVEL", "P07", "Colonos em perigo")),
				"P07", null, List.of())));

		assertTrue(tela.textoRequisito().contains("Influência"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("sem recompensa espanhola"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("Adversário"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("tripulação 2"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("Liderança 1"), tela.textoRequisito());
		assertFalse(tela.textoRequisito().contains("COLONOS_EM_PERIGO"), tela.textoRequisito());
		assertTrue(tela.textoMissao().contains("Colonos em perigo"), tela.textoMissao());
	}

	@Test
	void relatorioDeColonosEmPerigoMostraDesfechoDeSobrevivenciaEPermanenciaNoPorto() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<Boolean> voltou = new ArrayList<>();
		TelaRelatorioMissao tela = tela(comando -> {
		}, barramento, voltou, "CARTA-MISSAO-18");
		tela.iniciar(ModelosTeste.visao(payload(
				List.of(missao("CARTA-MISSAO-18", "DISPONIVEL", "P07", "Colonos em perigo")),
				"P07", null, List.of())));

		JsonObject vitoria = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "REIVINDICAR")
				.put("missao", "CARTA-MISSAO-18")
				.put("sucesso", true)
				.put("missaoConcluida", true)
				.put("missaoRemovidaDoTabuleiro", true)
				.put("missaoMantida", false)
				.put("ouroRecebido", BigDecimal.valueOf(10))
				.put("vitoria", true)
				.put("adversarioNome", "Grupo")
				.put("adversarioTripulacao", BigDecimal.valueOf(2))
				.put("adversarioLideranca", BigDecimal.ONE)
				.put("combateDesfecho", "VITORIA_PRIMEIRO")
				.put("desfechoCombateTexto", "Colonos em perigo: vitória no combate de tripulação contra Grupo (tripulação 2, Liderança 1); sobreviveu e a missão foi concluída com +10 ouros")
				.put("efeitoEncerradoTexto", "Colonos em perigo encerrado: +10 ouros recebidos; você permanece em Santo Domingo e as demais atividades de porto seguem disponíveis neste turno")
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
				JsonObject.builder().put("aplicado", true).put("duplicado", false)
						.put("resultado", vitoria).build()));

		assertEquals("SUCESSO", tela.textoVeredito());
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("vitória no combate de tripulação")),
				tela.efeitosRelatados().toString());
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Santo Domingo")),
				tela.efeitosRelatados().toString());
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("+10 Ouro")),
				tela.efeitosRelatados().toString());
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("removida do Tabuleiro do Jogador")),
				tela.efeitosRelatados().toString());
		assertFalse(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("COLONOS_EM_PERIGO")),
				tela.efeitosRelatados().toString());
	}

	@Test
	void relatorioDeColonosEmPerigoMostraEmpateESobrevivencia() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaRelatorioMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>(), "CARTA-MISSAO-18");
		tela.iniciar(ModelosTeste.visao(payload(
				List.of(missao("CARTA-MISSAO-18", "DISPONIVEL", "P07", "Colonos em perigo")),
				"P07", null, List.of())));

		JsonObject empate = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "REIVINDICAR")
				.put("missao", "CARTA-MISSAO-18")
				.put("sucesso", true)
				.put("missaoConcluida", true)
				.put("missaoRemovidaDoTabuleiro", true)
				.put("missaoMantida", false)
				.put("ouroRecebido", BigDecimal.valueOf(10))
				.put("empate", true)
				.put("combateDesfecho", "SEM_VENCEDOR")
				.put("desfechoCombateTexto", "Colonos em perigo: combate de tripulação contra Grupo (tripulação 2, Liderança 1) empatou sem vencedor; sobreviveu e a missão foi concluída com +10 ouros")
				.put("efeitoEncerradoTexto", "Colonos em perigo encerrado: +10 ouros recebidos; você permanece em Santo Domingo e as demais atividades de porto seguem disponíveis neste turno")
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
				JsonObject.builder().put("aplicado", true).put("duplicado", false)
						.put("resultado", empate).build()));

		assertEquals("SUCESSO", tela.textoVeredito());
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("empatou sem vencedor")),
				tela.efeitosRelatados().toString());
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Santo Domingo")),
				tela.efeitosRelatados().toString());
	}

	@Test
	void relatorioDeColonosEmPerigoMostraDerrotaEMorteDoCapitao() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaRelatorioMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>(), "CARTA-MISSAO-18");
		tela.iniciar(ModelosTeste.visao(payload(
				List.of(missao("CARTA-MISSAO-18", "DISPONIVEL", "P07", "Colonos em perigo")),
				"P07", null, List.of())));

		JsonObject derrota = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "REIVINDICAR")
				.put("missao", "CARTA-MISSAO-18")
				.put("sucesso", false)
				.put("missaoFalhada", true)
				.put("missaoRemovidaDoTabuleiro", true)
				.put("missaoMantida", false)
				.put("derrota", true)
				.put("capitaoMorto", true)
				.put("combateDesfecho", "VITORIA_SEGUNDO")
				.put("desfechoCombateTexto", "Colonos em perigo: derrota no combate de tripulação contra Grupo (tripulação 2, Liderança 1); o capitão morreu")
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
				JsonObject.builder().put("aplicado", true).put("duplicado", false)
						.put("resultado", derrota).build()));

		assertEquals("FALHA", tela.textoVeredito());
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("derrota no combate de tripulação")),
				tela.efeitosRelatados().toString());
		assertTrue(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("capitão morreu")),
				tela.efeitosRelatados().toString());
		assertFalse(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("continua disponível em jogo")),
				"derrota não pode dizer que a missão continua disponível");
	}

	@Test
	void relatorioDeLillyLivreMostraAlmiranteRodadaEInterrupcao() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<Boolean> voltou = new ArrayList<>();
		TelaRelatorioMissao tela = tela(comando -> {
		}, barramento, voltou, "CARTA-MISSAO-20");
		tela.iniciar(ModelosTeste.visao(payload(
				List.of(missao("CARTA-MISSAO-20", "DISPONIVEL", "P15", "Lilly livre")),
				"P15", null, List.of())));

		assertTrue(tela.textoRequisito().contains("Influência"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("almirante"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("NPC naval ativo"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("1 rodada"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("interromper"), tela.textoRequisito());
		assertFalse(tela.textoRequisito().contains("LILLY_LIVRE"), tela.textoRequisito());
		assertTrue(tela.textoMissao().contains("Lilly livre"), tela.textoMissao());

		JsonObject reivindicacao = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "REIVINDICAR")
				.put("missao", "CARTA-MISSAO-20")
				.put("sucesso", true)
				.put("efeitoAtivoTexto", "Lilly livre ativo: na conclusão em St. John escolha o almirante adversário entre os NPCs navais ativos; após sobreviver a 1 rodada você pode interromper e concluir com +15 ouros ou continuar.")
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
				JsonObject.builder().put("aplicado", true).put("duplicado", false)
						.put("resultado", reivindicacao).build()));

		assertTrue(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("almirante")),
				tela.efeitosRelatados().toString());
		assertTrue(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("1 rodada")),
				tela.efeitosRelatados().toString());
		assertTrue(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("interromper")),
				tela.efeitosRelatados().toString());
		assertFalse(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("LILLY_LIVRE")),
				tela.efeitosRelatados().toString());
	}

	@Test
	void relatorioDeOPaiDaDesculpaMostraSequenciaEPosicaoFinal() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaRelatorioMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>(), "CARTA-MISSAO-04");
		tela.iniciar(ModelosTeste.visao(payload(
				List.of(missao("CARTA-MISSAO-04", "DISPONIVEL", "P12", "O pai da desculpa")),
				"P12", null, List.of())));

		assertTrue(tela.textoRequisito().contains("Rastrear"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("Influência"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("não ocorre"), tela.textoRequisito());
		assertFalse(tela.textoRequisito().contains("O_PAI_DA_DESCULPA"), tela.textoRequisito());
		assertEquals("Curaçao", tela.textoLugar());
		assertTrue(tela.textoGanhe().contains("10 Ouro"), tela.textoGanhe());

		JsonObject reivindicacao = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "REIVINDICAR")
				.put("missao", "CARTA-MISSAO-04")
				.put("sucesso", true)
				.put("efeitoAtivoTexto",
						"O pai da desculpa ativo: na atividade de missão em Curaçao teste Rastrear e depois Influência; se Rastrear falhar, o teste de Influência não ocorre e a missão fracassa; ambos os sucessos concluem com +10 ouros e você permanece no porto de Curaçao")
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
				JsonObject.builder().put("aplicado", true).put("duplicado", false)
						.put("resultado", reivindicacao).build()));

		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("O pai da desculpa ativo")), tela.efeitosRelatados().toString());
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("permanece no porto de Curaçao")),
				tela.efeitosRelatados().toString());
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Influência não ocorre")), tela.efeitosRelatados().toString());
		assertFalse(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("CARTA-MISSAO-04") || linha.contains("O_PAI_DA_DESCULPA")),
				tela.efeitosRelatados().toString());
	}

	@Test
	void relatorioDeContrabandoDeArmasMostraCargaEspecialECalculo() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaRelatorioMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>(), "CARTA-MISSAO-05");
		tela.iniciar(ModelosTeste.visao(payload(
				List.of(missao("CARTA-MISSAO-05", "DISPONIVEL", "P14", "Contrabando de armas")),
				"P14", null, List.of())));

		assertTrue(tela.textoGanhe().contains("5 Ouro por espaço de carga"), tela.textoGanhe());
		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "REIVINDICAR")
				.put("missao", "CARTA-MISSAO-05")
				.put("sucesso", true)
				.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto",
						"Contrabando de armas ativo: Armas da missão: ocupa toda a capacidade (2 espaços) e não permite carregar outros produtos.")
				.put("cargaEspecialTexto", "Armas da missão: ocupa toda a capacidade (2 espaços)")
				.put("calculoRecompensa", "2 espaço(s) × 5 Ouro = 10 Ouro")
				.put("destinoArmas", "Armas da missão descartadas em caso de falha")
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
				JsonObject.builder().put("aplicado", true).put("duplicado", false)
						.put("resultado", resultado).build()));

		String efeitos = String.join(" | ", tela.efeitosRelatados());
		assertTrue(efeitos.contains("Contrabando de armas ativo"), efeitos);
		assertTrue(efeitos.contains("Armas da missão"), efeitos);
		assertTrue(efeitos.contains("ocupa toda a capacidade"), efeitos);
		assertTrue(efeitos.contains("2 espaço(s) × 5 Ouro = 10 Ouro"), efeitos);
		assertFalse(efeitos.contains("CONTRABANDO_DE_ARMAS"), efeitos);
		assertFalse(efeitos.contains("CARTA-MISSAO-05"), efeitos);
	}

	@Test
	void relatorioDeCargaPreciosaMostraSeguroOpcoesECalculo() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaRelatorioMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>(), "CARTA-MISSAO-19");
		tela.iniciar(ModelosTeste.visao(payload(
				List.of(missao("CARTA-MISSAO-19", "DISPONIVEL", "P01", "Carga preciosa")),
				"P01", null, List.of())));

		assertTrue(tela.textoRequisito().contains("Influência"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("seguro 15 ouros"), tela.textoRequisito());
		assertTrue(tela.textoGanhe().contains("35 Ouro (opção A)"), tela.textoGanhe());
		assertTrue(tela.textoGanhe().contains("25 Ouro (opção B)"), tela.textoGanhe());
		assertTrue(tela.textoGanhe().contains("Inglaterra"), tela.textoGanhe());

		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "REIVINDICAR")
				.put("missao", "CARTA-MISSAO-19")
				.put("sucesso", true)
				.put("seguroPago", BigDecimal.valueOf(15))
				.put("ouro", BigDecimal.valueOf(5))
				.put("efeitoAtivoTexto",
						"Carga preciosa ativa: as joias da missão ocupam 1 espaço do porão e perdem-se como carga comum.")
				.put("cargaEspecialTexto",
						"Joias da missão (Carga preciosa): ocupa 1 espaço da capacidade do porão; não podem ser vendidas")
				.put("opcoesConclusao",
						"Opção A — Bridgetown (P14): 35 ouros; Opção B — porto francês: 25 ouros + recompensa INGLATERRA")
				.put("calculoRecompensa",
						"Opção A: 35 ouros (líquido de 20 após o seguro de 15 ouros); Opção B: 25 ouros + recompensa INGLATERRA (líquido de 10)")
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
				JsonObject.builder().put("aplicado", true).put("duplicado", false)
						.put("resultado", resultado).build()));

		String efeitos = String.join(" | ", tela.efeitosRelatados());
		assertTrue(efeitos.contains("Seguro pago na reivindicação: 15 Ouro."), efeitos);
		assertTrue(efeitos.contains("Opção A — Bridgetown (P14): 35 ouros"), efeitos);
		assertTrue(efeitos.contains("recompensa INGLATERRA"), efeitos);
		assertTrue(efeitos.contains("Joias da missão"), efeitos);
		assertTrue(efeitos.contains("1 espaço"), efeitos);
		assertTrue(efeitos.contains("Cálculo da entrega: Opção A: 35 ouros"), efeitos);
		assertFalse(efeitos.contains("CARGA_PRECIOSA"), efeitos);
		assertFalse(efeitos.contains("CARTA-MISSAO-19"), efeitos);
	}

	@Test
	void relatorioDeCargaPreciosaComTesteFalhoMostraSeguroNaoReembolsado() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaRelatorioMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>(), "CARTA-MISSAO-19");
		tela.iniciar(ModelosTeste.visao(payload(
				List.of(missao("CARTA-MISSAO-19", "DISPONIVEL", "P01", "Carga preciosa")),
				"P01", null, List.of())));

		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "REIVINDICAR")
				.put("missao", "CARTA-MISSAO-19")
				.put("sucesso", false)
				.put("missaoMantidaDisponivel", true)
				.put("seguroPago", BigDecimal.valueOf(15))
				.put("ouro", BigDecimal.valueOf(5))
				.put("teste", testeFalha())
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
				JsonObject.builder().put("aplicado", true).put("duplicado", false)
						.put("resultado", resultado).build()));

		assertEquals("FALHA", tela.textoVeredito());
		String efeitos = String.join(" | ", tela.efeitosRelatados());
		assertTrue(efeitos.contains("Seguro de 15 Ouro pago e não reembolsado."), efeitos);
		assertTrue(efeitos.contains("A missão continua disponível em jogo."), efeitos);
		assertFalse(efeitos.contains("CARTA-MISSAO-19"), efeitos);
	}

	@Test
	void relatorioDeTransporteDePrisioneiroMostraEfeitoAtivoEOpcoes() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<Boolean> voltou = new ArrayList<>();
		TelaRelatorioMissao tela = tela(comando -> {
		}, barramento, voltou, "CARTA-MISSAO-22");
		tela.iniciar(ModelosTeste.visao(payload(List.of(
				missao("CARTA-MISSAO-22", "DISPONIVEL", "P09", "Transporte de prisioneiro")),
				"P09", null, List.of())));
		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "REIVINDICAR")
				.put("missao", "CARTA-MISSAO-22")
				.put("sucesso", true)
				.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto",
						"Transporte de prisioneiro ativa: leve o prisioneiro a Nassau para concluir por 10 ouros ou, "
								+ "ao sair de Port Royal com a missão ativa, liberte-o e contrate-o como especialista "
								+ "Prisioneiro libertado (sem custo; +1 recompensa INGLATERRA; anula 1 impacto na "
								+ "tripulação uma vez por batalha/ataque, permanente enquanto contratado; conclui a missão).")
				.put("opcoesConclusao",
						"Opção A — Nassau (P01): 10 ouros; Opção B — sair de Port Royal: libertar o prisioneiro como "
								+ "especialista (+1 recompensa INGLATERRA, missão concluída sem ouro).")
				.build();
		JsonObject resposta = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", resultado)
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, resposta));

		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Transporte de prisioneiro ativa")));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Prisioneiro libertado")));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Opção A") && linha.contains("Nassau")));
		assertTrue(tela.efeitosRelatados().stream()
				.noneMatch(linha -> linha.contains("TRANSPORTE_DE_PRISIONEIRO")));
	}

	@Test
	void relatorioDeContratadorDeNavioMostraBonusEfeitoAtivoEDesfechoDaDecisao() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaRelatorioMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>(), "CARTA-MISSAO-21");
		tela.iniciar(ModelosTeste.visao(payload(List.of(
				missao("CARTA-MISSAO-21", "DISPONIVEL", "P03", "Contratador de navio")),
				"P03", null, List.of())));
		assertTrue(tela.textoGanhe().contains("3 Ouro por carta de madeira elegível em Old Providence"),
				tela.textoGanhe());
		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "REIVINDICAR")
				.put("missao", "CARTA-MISSAO-21")
				.put("sucesso", true)
				.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto", "Contratador de navio ativa: em Old Providence (P03), cada carta "
						+ "de Madeira comprada em outro porto recebe +3 ouros extras na venda; cada venda "
						+ "elegível oferece a decisão de concluir a missão agora ou continuar vendendo. "
						+ "Madeira comprada em Old Providence não é elegível.")
				.put("opcoesConclusao", "Cada venda de madeira elegível em Old Providence oferece a "
						+ "escolha: concluir a missão agora ou continuar vendendo.")
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
				JsonObject.builder().put("aplicado", true).put("duplicado", false)
						.put("resultado", resultado).build()));
		String efeitos = String.join(" | ", tela.efeitosRelatados());
		assertTrue(efeitos.contains("Contratador de navio ativa"), efeitos);
		assertTrue(efeitos.contains("Old Providence"), efeitos);
		assertTrue(efeitos.contains("não é elegível"), efeitos);
		assertFalse(efeitos.contains("CONTRATADOR_DE_NAVIO"), efeitos);

		BarramentoRede barramentoDecisao = new BarramentoRede(Runnable::run);
		TelaRelatorioMissao decisao = tela(comando -> {
		}, barramentoDecisao, new ArrayList<>(), "CARTA-MISSAO-21");
		decisao.iniciar(ModelosTeste.visao(payload(List.of(
				missao("CARTA-MISSAO-21", "REIVINDICADA", "P03", "Contratador de navio")),
				"P03", null, List.of())));
		JsonObject conclusao = JsonObject.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("operacao", "CONCLUIR_VENDA")
				.put("missao", "CARTA-MISSAO-21")
				.put("sucesso", true)
				.put("missaoConcluida", true)
				.put("missaoRemovidaDoTabuleiro", true)
				.put("missaoMantida", false)
				.put("ouroRecebido", BigDecimal.ZERO)
				.put("efeitoEncerradoTexto", "Contratador de navio encerrado: missão concluída na venda "
						+ "de madeira em Old Providence")
				.build();
		barramentoDecisao.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
				JsonObject.builder().put("aplicado", true).put("duplicado", false)
						.put("resultado", conclusao).build()));
		String efeitosConclusao = String.join(" | ", decisao.efeitosRelatados());
		assertTrue(efeitosConclusao.contains("Contratador de navio encerrado"), efeitosConclusao);
		assertTrue(efeitosConclusao.contains("removida do Tabuleiro do Jogador"), efeitosConclusao);
		assertFalse(efeitosConclusao.contains("CONTRATADOR_DE_NAVIO"), efeitosConclusao);

		assertEquals("CONCLUIR A MISSÃO", RotulosMapa.rotuloOpcaoDecisao(CatalogoXml.carregar(),
				ContratadorDeNavio.OPCAO_CONCLUIR));
		assertEquals("CONTINUAR VENDENDO", RotulosMapa.rotuloOpcaoDecisao(CatalogoXml.carregar(),
				ContratadorDeNavio.OPCAO_CONTINUAR));
	}

	@Test
	void relatorioDeContratadorDeNavioMantemMissaoAtivaAoContinuarVendendo() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaRelatorioMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>(), "CARTA-MISSAO-21");
		tela.iniciar(ModelosTeste.visao(payload(List.of(
				missao("CARTA-MISSAO-21", "REIVINDICADA", "P03", "Contratador de navio")),
				"P03", null, List.of())));
		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("operacao", "CONTINUAR_VENDA")
				.put("missao", "CARTA-MISSAO-21")
				.put("sucesso", false)
				.put("missaoConcluida", false)
				.put("missaoMantida", true)
				.put("missaoRemovidaDoTabuleiro", false)
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
				JsonObject.builder().put("aplicado", true).put("duplicado", false)
						.put("resultado", resultado).build()));
		String efeitos = String.join(" | ", tela.efeitosRelatados());
		assertTrue(efeitos.contains("A missão permanece ativa."), efeitos);
		assertFalse(efeitos.contains("A missão continua disponível em jogo."), efeitos);
	}

	@Test
	void relatorioDeOperitoExibeGanhePorCartaEDesfechoDaVendaAutomatica() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<Boolean> voltou = new ArrayList<>();
		TelaRelatorioMissao tela = tela(comando -> {
		}, barramento, voltou, "CARTA-MISSAO-25");
		tela.iniciar(ModelosTeste.visao(payload(
				List.of(missao("CARTA-MISSAO-25", "REIVINDICADA", "P06", "O perito")),
				"P06", null, List.of())));

		assertEquals("O perito", tela.tituloMissao());
		assertTrue(tela.textoGanhe().contains("9 Ouro por carta elegível em Basse-Terre"),
				tela.textoGanhe());

		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
				.put("sucesso", true)
				.put("missao", "CARTA-MISSAO-25")
				.put("missaoConcluida", true)
				.put("missaoRemovidaDoTabuleiro", true)
				.put("missaoMantida", false)
				.put("ouroRecebido", BigDecimal.ZERO)
				.put("gloriaGanha", true)
				.put("cartaGloriaConcedida", false)
				.put("efeitoEncerradoTexto", "O perito encerrado: missão concluída na venda de "
						+ "especiarias de Curaçao em Basse-Terre")
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
				JsonObject.builder().put("aplicado", true).put("duplicado", false)
						.put("resultado", resultado).build()));

		assertEquals("SUCESSO", tela.textoVeredito());
		String efeitos = String.join(" | ", tela.efeitosRelatados());
		assertTrue(efeitos.contains("O perito encerrado"), efeitos);
		assertTrue(efeitos.contains("Carta de Missão removida do Tabuleiro do Jogador"), efeitos);
		assertFalse(efeitos.contains("O_PERITO"), efeitos);
	}
}
