package com.dsg.nexusmod.mermar;

import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Dimension;
import java.math.BigDecimal;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.ConfiguracaoRede;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;
import com.dsg.nexusmod.ui.TaskNotificationType;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class MermarTelaControllerTest {

	private static MermarEstadoJogo estadoSincrono() {
		return new MermarEstadoJogo(CatalogoXml.carregar(), ConfiguracaoRede.carregar(),
				new BarramentoRede(Runnable::run));
	}

	@Test
	void resultadoComDadosAbreTelaDeRolagemEnquantoConfiguracaoEstaAtiva() throws Exception {
		MermarEstadoJogo estado = estadoSincrono();
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());

		JsonObject dado = JsonObject.builder()
				.put("face", "SUCESSO_1")
				.put("sucesso", true)
				.put("valorNumerico", BigDecimal.ZERO)
				.build();
		JsonObject resultado = JsonObject.builder()
				.put("acao", "TESTAR")
				.put("teste", JsonObject.builder()
						.put("id", "teste-controller")
						.put("pericia", "NAVEGACAO")
						.put("quantidadeDados", BigDecimal.ONE)
						.put("sucessos", BigDecimal.ONE)
						.put("sucesso", true)
						.put("dados", JsonArray.of(dado))
						.build())
				.build();
		JsonObject envelope = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("sequencia", BigDecimal.ONE)
				.put("resultado", resultado)
				.build();
		estado.rede().barramento().publicar(
				new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, envelope));

		SwingUtilities.invokeAndWait(() -> {
			assertNotNull(controller.telaRolagemDados());
		});
		SwingUtilities.invokeAndWait(controller::fecharTelaRolagemDados);
		controller.onDispose();
		estado.encerrar();
	}

	private static JsonObject payloadPartida() {
		return JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.valueOf(1))
						.put("tabuleiro", JsonObject.builder()
								.put("mapaPlaceholder", true)
								.put("zonas", com.dsg.nexusmod.json.JsonArray.empty())
								.put("portos", com.dsg.nexusmod.json.JsonArray.empty())
								.build())
						.build())
				.put("visaoPrivada", JsonObject.builder().put("jogador", "J1").build())
				.build();
	}

	@Test
	void timerIniciaEmOnInitEParaEmOnDispose() {
		MermarTelaController controller = new MermarTelaController(new MermarEstadoJogo(CatalogoXml.carregar()), TabuleiroClassicoTeste.dependencias());
		assertFalse(controller.tabuleiro().isAnimando());

		controller.onInit(new UiHostFake());
		assertTrue(controller.tabuleiro().isAnimando());

		controller.onDispose();
		assertFalse(controller.tabuleiro().isAnimando());
	}

	@Test
	void timerParaEmOnHide() {
		MermarTelaController controller = new MermarTelaController(new MermarEstadoJogo(CatalogoXml.carregar()), TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());
		assertTrue(controller.tabuleiro().isAnimando());

		controller.onHide();
		assertFalse(controller.tabuleiro().isAnimando());
	}

	@Test
	void telaIntegraTabuleiroEPainelAcoesNoMesmoSplit() {
		MermarTelaController controller = new MermarTelaController(new MermarEstadoJogo(CatalogoXml.carregar()), TabuleiroClassicoTeste.dependencias());
		JPanel panel = controller.getPanel();

		assertSame(panel, controller.getPanel());
		assertSame(controller.painelJogo(), controller.tabuleiro().getParent().getParent());
		assertFalse(contem(panel, SalaPanel.class));
		assertTrue(contem(panel, AcoesPanel.class));
		assertTrue(contem(panel, InformacoesPanel.class));
		assertEquals(1.0, controller.painelJogo().getResizeWeight());
		assertEquals(0, controller.painelJogo().getDividerSize());
		assertEquals(600, controller.painelJogo().getRightComponent().getPreferredSize().width);
		assertEquals(600, controller.painelJogo().getRightComponent().getMinimumSize().width);
		assertNotNull(controller.statusLabel());
		assertTrue(controller.statusLabel().getText().contains("Sala em rede"));
	}

	@Test
	void painelMantemAcoesFixaEm600pxEExpandeTabuleiroComEspacoExtra() {
		MermarTelaController controller = new MermarTelaController(new MermarEstadoJogo(CatalogoXml.carregar()), TabuleiroClassicoTeste.dependencias());
		JSplitPane split = controller.painelJogo();

		split.setSize(1400, 900);
		split.doLayout();
		controller.tabuleiro().getParent().doLayout();
		assertEquals(600, split.getRightComponent().getWidth());
		Dimension tamanhoMapa = controller.tabuleiro().getSize();
		assertEquals(split.getLeftComponent().getSize(), tamanhoMapa);

		split.setSize(1700, 900);
		split.doLayout();
		controller.tabuleiro().getParent().doLayout();

		assertEquals(600, split.getRightComponent().getWidth());
		assertEquals(1700 - 600, controller.tabuleiro().getWidth());
		assertTrue(controller.tabuleiro().getWidth() > tamanhoMapa.width);
	}

	@Test
	void onInitIntegraPainelDeAcoesEOnHideLimpaEstadoVisivel() {
		MermarEstadoJogo estado = estadoSincrono();
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		UiHostFake host = new UiHostFake();

		controller.onInit(host);
		assertTrue(host.abertos.isEmpty(), "painel integrado não deve abrir um dock lateral");
		assertTrue(estado.painelAcoesVisivel());

		controller.onHide();
		assertEquals(0, host.fechamentos);
		assertFalse(estado.painelAcoesVisivel());
		estado.encerrar();
	}

	@Test
	void estadoPartidaAtualizaTabuleiroECacheSobreviveAReabertura() {
		MermarEstadoJogo estado = estadoSincrono();
		MermarTelaController primeiro = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		primeiro.onInit(new UiHostFake());
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1,
				payloadPartida()));
		assertTrue(primeiro.statusLabel().getText().startsWith("Mermar — tabuleiro e catálogos consolidados"));
		assertNotNull(estado.ultimoEstadoPartida());
		primeiro.onDispose();

		MermarTelaController segundo = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		segundo.onInit(new UiHostFake());
		assertTrue(segundo.statusLabel().getText().startsWith("Mermar — tabuleiro e catálogos consolidados"),
				"reabrir a tela deve rehidratar a última visão do tabuleiro");
		segundo.onDispose();
		estado.encerrar();
	}

	private static JsonObject payloadPortoComOferta() {
		return JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.valueOf(2))
						.put("posicoes", JsonObject.builder()
								.put("J1", JsonObject.builder()
										.put("zona", "Z02").put("porto", "P02").put("local", "PORTO").build())
								.build())
						.put("tabuleiro", JsonObject.builder()
								.put("portos", JsonArray.of(JsonObject.builder()
										.put("id", "P02").put("nome", "Havana").put("nacionalidade", "ESPANHA")
										.put("demanda", JsonObject.builder()
												.put("revelada", true).put("mercadoria", "RUM").build())
										.build()))
								.build())
						.build())
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("recursos", JsonObject.builder()
								.put("ouro", BigDecimal.valueOf(100))
								.put("capitao", JsonObject.builder()
										.put("id", "CAP-01").put("nome", "Edward Taylor")
										.put("nacionalidade", "ESPANHA").build())
								.put("navio", JsonObject.builder().put("id", "NAV-1").put("tipo", "GALEAO")
										.put("tipoRotulo", "Galeão").put("carga", BigDecimal.valueOf(4)).build())
								.put("danos", JsonObject.builder().put("carga", BigDecimal.ZERO).build())
								.put("carga", JsonArray.of(JsonObject.builder()
										.put("id", "CARGA-1").put("mercadoria", "RUM").build()))
								.build())
						.put("porto", JsonObject.builder()
								.put("porto", "P02")
								.put("compraEmAndamento", true)
								.put("vendasBloqueadas", false)
								.put("atividadesUtilizadas", JsonArray.empty())
								.put("oferta", JsonArray.of(JsonObject.builder()
										.put("id", "OFERTA-1").put("mercadoria", "RUM").build()))
								.build())
						.build())
				.build();
	}

	@Test
	void compraEVendaAbremTelasDedicadasEVoltamAoTabuleiro() {
		MermarEstadoJogo estado = estadoSincrono();
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1,
				payloadPortoComOferta()));

		controller.abrirTelaCompra();
		assertTrue(controller.telaComercio() instanceof TelaCompraMercadoria);
		assertTrue(contem(controller.getPanel(), TelaCompraMercadoria.class));
		assertTrue(contem(controller.getPanel(), AcoesPanel.class),
				"o painel de ações permanece visível durante telas dedicadas");
		assertFalse(contem(controller.getPanel(), TabuleiroPanel.class));
		controller.telaComercio().botaoVoltar().doClick();
		assertNull(controller.telaComercio());
		assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));

		controller.abrirTelaVenda();
		assertTrue(controller.telaComercio() instanceof TelaVendaMercadoria);
		assertTrue(contem(controller.getPanel(), TelaVendaMercadoria.class));
		assertFalse(contem(controller.getPanel(), TabuleiroPanel.class));
		controller.telaComercio().botaoVoltar().doClick();
		assertNull(controller.telaComercio());
		assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));

		controller.onDispose();
		estado.encerrar();
	}

	@Test
	void vendaNaoAbreTelaQuandoPoraoEstaVazio() {
		MermarEstadoJogo estado = estadoSincrono();
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());
		JsonObject semCarga = payloadPortoComOferta();
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1,
				semCargaComPoraoVazio(semCarga)));

		controller.abrirTelaVenda();
		assertNull(controller.telaComercio(), "porão vazio não deve abrir a tela de venda");
		assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));

		controller.onDispose();
		estado.encerrar();
	}

	private static JsonObject semCargaComPoraoVazio(JsonObject payload) {
		JsonObject privada = payload.getObject("visaoPrivada").orElse(JsonObject.empty());
		JsonObject recursos = JsonObject.builder()
				.put("ouro", privada.getObject("recursos").flatMap(r -> r.getNumber("ouro"))
						.orElse(BigDecimal.valueOf(100)))
				.put("carga", JsonArray.empty())
				.build();
		return JsonObject.builder()
				.put("visaoPublica", payload.getObject("visaoPublica").orElse(JsonObject.empty()))
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("recursos", recursos)
						.put("porto", privada.getObject("porto").orElse(JsonObject.empty()))
						.build())
				.build();
	}

	@Test
	void estaleiroAbreTelaDedicadaEVoltaAoTabuleiro() {
		MermarEstadoJogo estado = estadoSincrono();
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1,
				payloadPortoComOferta()));

		controller.abrirTelaEstaleiro();
		assertTrue(controller.telaComercio() instanceof TelaEstaleiro);
		assertTrue(contem(controller.getPanel(), TelaEstaleiro.class));
		assertFalse(contem(controller.getPanel(), TabuleiroPanel.class));
		controller.telaComercio().botaoVoltar().doClick();
		assertNull(controller.telaComercio());
		assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));

		controller.onDispose();
		estado.encerrar();
	}

	@Test
	void enterrarOuroAbreTelaDedicadaEVoltaAoTabuleiro() {
		MermarEstadoJogo estado = estadoSincrono();
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1,
				payloadPortoComOferta()));

		controller.abrirTelaEnterrarOuro();
		assertTrue(controller.telaComercio() instanceof TelaEnterrarOuro);
		assertTrue(contem(controller.getPanel(), TelaEnterrarOuro.class));
		assertFalse(contem(controller.getPanel(), TabuleiroPanel.class));
		assertTrue(contem(controller.getPanel(), AcoesPanel.class),
				"o painel de ações permanece visível durante a tela de enterrar");
		controller.telaComercio().botaoVoltar().doClick();
		assertNull(controller.telaComercio());
		assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));

		controller.onDispose();
		estado.encerrar();
	}

	private static JsonObject payloadDecisaoMercante(String decisaoId, List<String> opcoes) {
		JsonObject.Builder privada = JsonObject.builder()
				.put("jogador", "J1")
				.put("recursos", JsonObject.builder()
						.put("ouro", BigDecimal.valueOf(20))
						.put("capitao", JsonObject.builder()
								.put("id", "CAP-01").put("nome", "Edward Taylor")
								.put("nacionalidade", "ESPANHA")
								.put("pericias", JsonObject.builder()
										.put("navegacao", BigDecimal.valueOf(3)).build())
								.build())
						.put("navio", JsonObject.builder()
								.put("id", "NAV-1").put("tipo", "ESCUNA").put("tipoRotulo", "Escuna")
								.put("carga", BigDecimal.valueOf(2)).put("canhoes", BigDecimal.valueOf(2))
								.put("tripulacao", BigDecimal.valueOf(2)).build())
						.build());
		if (decisaoId != null) {
			privada.put("decisaoPendente", JsonObject.builder()
					.put("id", decisaoId)
					.put("jogador", "J1")
					.put("descricao", "Mercador FICHA-MERCADOR-01 (INGLATERRA) em Z01: atacar ou deixar partir?")
					.putStrings("opcoes", opcoes)
					.build());
		}
		return JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.valueOf(2))
						.putStrings("jogadores", List.of("J1", "J2"))
						.put("posicoes", JsonObject.builder()
								.put("J1", JsonObject.builder()
										.put("zona", "Z01").put("porto", "").put("local", "MAR").build())
								.build())
						.put("tabuleiro", JsonObject.builder()
								.put("zonas", JsonArray.of(JsonObject.builder()
										.put("id", "Z01").put("nome", "Nassau").build()))
								.put("mercadoresNaTrilha", JsonArray.of(JsonObject.builder()
										.put("id", "FICHA-MERCADOR-01").put("nacionalidade", "INGLATERRA")
										.build()))
								.build())
						.build())
				.put("visaoPrivada", privada.build())
				.build();
	}

	@Test
	void resultadoMercanteAtualizaTelaJaAbertaEmAtaque() {
		MermarEstadoJogo estado = estadoSincrono();
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());

		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1,
				payloadDecisaoMercante("MERCANTE_ATAQUE_1",
						List.of(Partida.OPCAO_ATACAR_MERCANTE, Partida.OPCAO_DEIXAR_PARTIR_MERCANTE))));
		TelaAtaqueMercante tela = controller.telaAtaque();
		assertNotNull(tela);

		JsonObject payloadAberto = payloadDecisaoMercante(null, List.of());
		JsonObject privada = payloadAberto.getObject("visaoPrivada").orElse(JsonObject.empty());
		JsonObject.Builder novaPrivada = JsonObject.builder();
		for (String chave : privada.keys()) {
			novaPrivada.put(chave, privada.get(chave));
		}
		novaPrivada.put("relatorioAtaqueMercante", JsonObject.builder()
				.put("jogador", "J1")
				.put("venceu", false)
				.put("sucesso", false)
				.put("motivo", "Embarcação afundada")
				.put("danos", JsonArray.empty())
				.put("perdas", JsonObject.empty())
				.put("estadoFicha", "Afundada")
				.build());
		JsonObject.Builder novoPayload = JsonObject.builder();
		for (String chave : payloadAberto.keys()) {
			novoPayload.put(chave, payloadAberto.get(chave));
		}
		novoPayload.put("visaoPrivada", novaPrivada.build());

		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2,
				novoPayload.build()));

		assertNotNull(controller.telaAtaque());
		assertTrue(tela.emResultadoDerrota());
		assertEquals("CONFIRMAR", tela.textoBotaoPrincipal());
		controller.onDispose();
		estado.encerrar();
	}

	@Test
	void decisaoMercanteAbreTelaDeAtaqueEVoltaAoTabuleiroAoResolver() {
		MermarEstadoJogo estado = estadoSincrono();
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());

		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1,
				payloadDecisaoMercante("MERCANTE_ATAQUE_1",
						List.of(Partida.OPCAO_ATACAR_MERCANTE, Partida.OPCAO_DEIXAR_PARTIR_MERCANTE))));
		assertTrue(controller.telaAtaque() instanceof TelaAtaqueMercante);
		assertTrue(contem(controller.getPanel(), TelaAtaqueMercante.class));
		assertFalse(contem(controller.getPanel(), TabuleiroPanel.class));

		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2,
				payloadDecisaoMercante(null, List.of())));
		assertNull(controller.telaAtaque());
		assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));
		controller.onDispose();
		estado.encerrar();
	}

	@Test
	void cancelarDecisaoMercanteSemComandoNaoReabreMesmaDecisao() {
		MermarEstadoJogo estado = estadoSincrono();
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());
		JsonObject payload = payloadDecisaoMercante("MERCANTE_NACIONALIDADE_1",
				List.of("ESPANHA", "INGLATERRA"));

		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1, payload));
		TelaAtaqueMercante tela = controller.telaAtaque();
		assertNotNull(tela);
		tela.botaoDesistir().doClick();
		assertNull(controller.telaAtaque());
		assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));

		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2, payload));
		assertNull(controller.telaAtaque(), "decisão dispensada não deve reabrir a tela sozinha");
		controller.onDispose();
		estado.encerrar();
	}

	private static JsonObject rumorInvestigavel(String acao, String local) {
		return JsonObject.builder()
				.put("id", "RUMOR-01")
				.put("nome", "Rumor de teste")
				.put("texto", "[placeholder] Rumor de teste")
				.put("placeholder", true)
				.put("dadosProvisorios", true)
				.put("recompensaOuro", BigDecimal.valueOf(5))
				.put("manterVisivel", false)
				.put("local", local)
				.put("acao", acao)
				.put("pericia", "PORTO".equals(acao) ? "INFLUENCIA" : "RASTREAR")
				.put("efeitoCodigo", "RUMOR_PADRAO")
				.build();
	}

	private static JsonObject payloadComRumor(JsonObject rumor, boolean emPorto, String local) {
		JsonObject posicao = emPorto
				? JsonObject.builder().put("zona", "Z01").put("porto", local).put("local", "PORTO").build()
				: JsonObject.builder().put("zona", local).put("porto", "").put("local", "MAR").build();
		return JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.valueOf(2))
						.put("posicoes", JsonObject.builder().put("J1", posicao).build())
						.put("tabuleiro", JsonObject.builder()
								.put("portos", JsonArray.of(JsonObject.builder()
										.put("id", "P01").put("nome", "Nassau").build()))
								.put("zonas", JsonArray.of(JsonObject.builder()
										.put("id", "Z01").put("nome", "Nassau").build()))
								.build())
						.build())
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("recursos", JsonObject.builder()
								.put("capitao", JsonObject.builder()
										.put("id", "CAP-01").put("nome", "Edward Taylor").build())
								.put("navio", JsonObject.builder()
										.put("id", "NAV-1").put("tipo", "GALEAO")
										.put("tipoRotulo", "Galeão").build())
								.put("ouro", BigDecimal.valueOf(10))
								.put("rumor", rumor)
								.build())
						.build())
				.build();
	}

	private static EventoJogo aguardarComando(List<EventoJogo> enviados,
			java.util.function.Predicate<EventoJogo> condicao) {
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

	@Test
	void abrirTelaResolucaoRumorNoPortoEnviaInvestigacaoEVoltaAoTabuleiro() {
		MermarEstadoJogo estado = estadoSincrono();
		List<EventoJogo> enviados = new java.util.concurrent.CopyOnWriteArrayList<>();
		AcoesPanel acoes = new AcoesPanel(enviados::add);
		estado.registrarAcoesPanel(acoes);
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1,
				payloadComRumor(rumorInvestigavel("PORTO", "P01"), true, "P01")));

		controller.abrirTelaResolucaoRumor();
		assertNotNull(controller.telaRumor());
		assertTrue(contem(controller.getPanel(), TelaResolucaoRumor.class));
		assertFalse(contem(controller.getPanel(), TabuleiroPanel.class));
		EventoJogo comando = aguardarComando(enviados,
				c -> Partida.ACAO_PORTO.equals(c.getString("acao").orElse(""))
						&& AcaoPorto.ATIVIDADE_RUMOR.equals(c.getString("atividade").orElse("")));
		assertEquals("INVESTIGAR", comando.getString("operacao").orElse(""));

		controller.telaRumor().botaoConfirmar().doClick();
		assertNull(controller.telaRumor());
		assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));
		controller.onDispose();
		estado.encerrar();
	}

	@Test
	void abrirTelaResolucaoRumorNoMarEnviaRastrearComInvestigacaoEFecharRemoveTela() {
		MermarEstadoJogo estado = estadoSincrono();
		List<EventoJogo> enviados = new java.util.concurrent.CopyOnWriteArrayList<>();
		AcoesPanel acoes = new AcoesPanel(enviados::add);
		estado.registrarAcoesPanel(acoes);
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1,
				payloadComRumor(rumorInvestigavel("RASTREAR", "Z01"), false, "Z01")));

		controller.abrirTelaResolucaoRumor();
		assertNotNull(controller.telaRumor());
		EventoJogo comando = aguardarComando(enviados,
				c -> Partida.ACAO_RASTREAR.equals(c.getString("acao").orElse("")));
		assertTrue(comando.getBoolean("investigarRumor").orElse(false));
		assertEquals("RUMOR-01", comando.getString("rumor").orElse(""));

		controller.onHide();
		assertNull(controller.telaRumor());
		assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));
		controller.onDispose();
		estado.encerrar();
	}


	private static JsonObject missaoConcluivel(String id, String conclusao, String localConclusao) {
		return JsonObject.builder()
				.put("id", id)
				.put("nome", "Missão de teste")
				.put("texto", "[placeholder] Missão de teste")
				.put("placeholder", true)
				.put("dadosProvisorios", true)
				.put("recompensaOuro", BigDecimal.valueOf(10))
				.put("porto", "P01")
				.put("localConclusao", localConclusao)
				.put("conclusao", conclusao)
				.put("requisitoPericia", "INFLUENCIA")
				.build();
	}

	private static JsonObject payloadComMissao(JsonObject missao, boolean emPorto, String local) {
		JsonObject posicao = emPorto
				? JsonObject.builder().put("zona", "Z16").put("porto", local).put("local", "PORTO").build()
				: JsonObject.builder().put("zona", local).put("porto", "").put("local", "MAR").build();
		return JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.valueOf(2))
						.put("posicoes", JsonObject.builder().put("J1", posicao).build())
						.put("navios", JsonArray.of(JsonObject.builder().put("jogador", "J1")
								.put("posicao", posicao).build()))
						.put("tabuleiro", JsonObject.builder()
								.put("portos", JsonArray.of(JsonObject.builder()
										.put("id", "P01").put("nome", "Nassau").build()))
								.put("zonas", JsonArray.of(JsonObject.builder()
										.put("id", "Z14").put("nome", "Bridgetown").build(),
										JsonObject.builder().put("id", "Z16").put("nome", "Trinidad").build()))
								.build())
						.build())
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("recursos", JsonObject.builder()
								.put("capitao", JsonObject.builder()
										.put("id", "CAP-01").put("nome", "Edward Taylor").build())
								.put("navio", JsonObject.builder()
										.put("id", "NAV-1").put("tipo", "GALEAO")
										.put("tipoRotulo", "Galeão").build())
								.put("ouro", BigDecimal.valueOf(10))
								.put("missao", missao)
								.build())
						.build())
				.build();
	}

	@Test
	void acaoDaCartaEnviaProgressoEmPortoValidoERecusaPortoHolandes() {
		MermarEstadoJogo estado = estadoSincrono();
		List<EventoJogo> enviados = new java.util.concurrent.CopyOnWriteArrayList<>();
		AcoesPanel acoes = new AcoesPanel(enviados::add);
		estado.registrarAcoesPanel(acoes);
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());
		controller.tabuleiro().setSize(1100, 800);
		JsonObject missao = JsonObject.builder().put("id", "CARTA-MISSAO-16")
				.put("nome", "Postos comerciais").put("dadosProvisorios", true)
				.put("conclusao", "PROGRESSO_EM_PORTOS").put("localConclusao", "P12")
				.put("postosEstabelecidos", BigDecimal.ZERO).put("postosNecessarios", BigDecimal.valueOf(4))
				.build();
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1,
				payloadComMissao(missao, true, "P12")));
		estado.solicitarResolucaoMissao();
		assertNull(controller.telaMissao());
		assertTrue(enviados.isEmpty());
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2,
				payloadComMissao(missao, true, "P01")));
		estado.solicitarResolucaoMissao();
		assertNotNull(controller.telaMissao(), controller.statusLabel().getText());
		EventoJogo comando = aguardarComando(enviados,
				c -> "PROGRESSO".equals(c.getString("operacao").orElse("")));
		assertEquals("CARTA-MISSAO-16", comando.getString("missao").orElse(""));
		controller.onDispose();
		estado.encerrar();
	}

	@Test
	void abrirTelaResolucaoMissaoNoPortoEnviaConcluirEVoltaAoTabuleiro() {
		MermarEstadoJogo estado = estadoSincrono();
		List<EventoJogo> enviados = new java.util.concurrent.CopyOnWriteArrayList<>();
		AcoesPanel acoes = new AcoesPanel(enviados::add);
		estado.registrarAcoesPanel(acoes);
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1,
				payloadComMissao(missaoConcluivel("CARTA-MISSAO-01", "ACAO_PORTO", "P01"), true,
						"P01")));

		controller.abrirTelaResolucaoMissao();
		assertNotNull(controller.telaMissao());
		assertTrue(contem(controller.getPanel(), TelaResolucaoMissao.class));
		assertFalse(contem(controller.getPanel(), TabuleiroPanel.class));
		EventoJogo comando = aguardarComando(enviados,
				c -> Partida.ACAO_PORTO.equals(c.getString("acao").orElse(""))
						&& AcaoPorto.ATIVIDADE_MISSAO.equals(c.getString("atividade").orElse("")));
		assertEquals("CONCLUIR", comando.getString("operacao").orElse(""));
		assertEquals("CARTA-MISSAO-01", comando.getString("missao").orElse(""));

		controller.telaMissao().botaoConfirmar().doClick();
		assertNull(controller.telaMissao());
		assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));
		controller.onDispose();
		estado.encerrar();
	}

	@Test
	void abrirTelaResolucaoMissaoNoMarEnviaRastrearEFecharRemoveTela() {
		MermarEstadoJogo estado = estadoSincrono();
		List<EventoJogo> enviados = new java.util.concurrent.CopyOnWriteArrayList<>();
		AcoesPanel acoes = new AcoesPanel(enviados::add);
		estado.registrarAcoesPanel(acoes);
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1,
				payloadComMissao(missaoConcluivel("CARTA-MISSAO-02", "RASTREAR_NO_MAR", ""), false,
						"Z14")));

		controller.abrirTelaResolucaoMissao();
		assertNotNull(controller.telaMissao());
		EventoJogo comando = aguardarComando(enviados,
				c -> Partida.ACAO_RASTREAR.equals(c.getString("acao").orElse("")));
		assertFalse(comando.getBoolean("investigarRumor").orElse(false));

		controller.onHide();
		assertNull(controller.telaMissao());
		assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));
		controller.onDispose();
		estado.encerrar();
	}

	private static JsonObject payloadResumo(String resumoId, boolean lido, String jogadorAtivo,
			JsonObject decisaoPendente) {
		JsonObject.Builder privada = JsonObject.builder()
				.put("jogador", "J1")
				.put("resumoTurno", JsonObject.builder()
						.put("id", resumoId)
						.put("rodada", BigDecimal.valueOf(1))
						.put("turnoDoJogador", BigDecimal.valueOf(1))
						.put("lido", lido)
						.put("mesa", JsonArray.of(JsonObject.builder()
								.put("tipo", "EVENTO_ATIVO").put("texto", "Evento da rodada").build()))
						.put("outrosJogadores", JsonArray.empty())
						.build());
		if (decisaoPendente != null) {
			privada.put("decisaoPendente", decisaoPendente);
		}
		return JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", jogadorAtivo)
						.put("acoesRestantes", BigDecimal.valueOf(3))
						.put("rodada", BigDecimal.valueOf(1))
						.put("tabuleiro", JsonObject.builder()
								.put("mapaPlaceholder", true)
								.put("zonas", JsonArray.empty())
								.put("portos", JsonArray.empty())
								.build())
						.build())
				.put("visaoPrivada", privada.build())
				.build();
	}

	@Test
	void estadoPartidaComResumoDoMeuTurnoAbreTelaESubstituiTabuleiro() {
		MermarEstadoJogo estado = estadoSincrono();
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());

		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1,
				payloadResumo("R1-J1-T1", false, "J1", null)));
		assertNotNull(controller.telaResumo());
		assertTrue(contem(controller.getPanel(), TelaResumoInicioTurno.class));
		assertFalse(contem(controller.getPanel(), TabuleiroPanel.class));
		controller.onDispose();
		estado.encerrar();
	}

	@Test
	void resumoNaoAbreParaTurnoAlheioLidoOuComDecisaoPendenteEAbreDepoisDaDecisao() {
		MermarEstadoJogo alheio = estadoSincrono();
		MermarTelaController controllerAlheio = new MermarTelaController(alheio, TabuleiroClassicoTeste.dependencias());
		controllerAlheio.onInit(new UiHostFake());
		alheio.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1,
				payloadResumo("R1-J1-T1", false, "J2", null)));
		assertNull(controllerAlheio.telaResumo());
		assertTrue(contem(controllerAlheio.getPanel(), TabuleiroPanel.class));
		controllerAlheio.onDispose();
		alheio.encerrar();

		MermarEstadoJogo lido = estadoSincrono();
		MermarTelaController controllerLido = new MermarTelaController(lido, TabuleiroClassicoTeste.dependencias());
		controllerLido.onInit(new UiHostFake());
		lido.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1,
				payloadResumo("R1-J1-T1", true, "J1", null)));
		assertNull(controllerLido.telaResumo());
		controllerLido.onDispose();
		lido.encerrar();

		MermarEstadoJogo decisao = estadoSincrono();
		MermarTelaController controllerDecisao = new MermarTelaController(decisao, TabuleiroClassicoTeste.dependencias());
		controllerDecisao.onInit(new UiHostFake());
		decisao.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1,
				payloadResumo("R1-J1-T1", false, "J1",
						JsonObject.builder().put("id", "DEC-1").put("jogador", "J1")
								.put("descricao", "Descarte uma carga").build())));
		assertNull(controllerDecisao.telaResumo(), "decisão pendente tem precedência sobre o resumo");

		decisao.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2,
				payloadResumo("R1-J1-T1", false, "J1", null)));
		assertNotNull(controllerDecisao.telaResumo(), "sem decisão pendente o resumo deve abrir");
		controllerDecisao.onDispose();
		decisao.encerrar();
	}

	@Test
	void confirmarResumoEnviaComandoFechaTelaEDevolveTabuleiroSemReabrirMesmoId() {
		MermarEstadoJogo estado = estadoSincrono();
		List<EventoJogo> enviados = new java.util.concurrent.CopyOnWriteArrayList<>();
		AcoesPanel acoes = new AcoesPanel(enviados::add);
		estado.registrarAcoesPanel(acoes);
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());
		JsonObject payload = payloadResumo("R1-J1-T1", false, "J1", null);
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1, payload));

		TelaResumoInicioTurno tela = controller.telaResumo();
		assertNotNull(tela);
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2, payload));
		assertSame(tela, controller.telaResumo(), "estados repetidos não devem recriar a tela");

		tela.botaoConfirmar().doClick();
		assertNull(controller.telaResumo());
		assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));
		EventoJogo comando = aguardarComando(enviados,
				c -> Partida.ACAO_CONFIRMAR_RESUMO.equals(c.getString("acao").orElse("")));
		assertEquals("R1-J1-T1", comando.getString("resumoId").orElse(""));

		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 3, payload));
		assertNull(controller.telaResumo(), "o mesmo resumo confirmado não deve reabrir (RN03)");
		controller.onDispose();
		estado.encerrar();
	}

	private static JsonObject payloadFeedbackEvento(String feedbackId) {
		JsonObject dado = JsonObject.builder().put("face", "UM").put("sucesso", false)
				.put("valorNumerico", BigDecimal.ONE).build();
		JsonObject feedback = JsonObject.builder()
				.put("id", feedbackId)
				.put("tipo", "TEMPESTADE")
				.put("titulo", "Tempestade")
				.put("descricao", "Tempestade: jogador J1 sofreu 1 dano em CASCO")
				.put("jogadorAfetado", "J1")
				.put("pericia", "NAVEGACAO")
				.put("intensidade", BigDecimal.valueOf(2))
				.put("escapou", false)
				.put("locaisDano", JsonArray.ofStrings(List.of("CASCO")))
				.put("confirmado", false)
				.put("teste", JsonObject.builder().put("pericia", "NAVEGACAO")
						.put("dados", JsonArray.of(dado)).build())
				.build();
		return JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.ZERO)
						.put("tabuleiro", JsonObject.builder()
								.put("mapaPlaceholder", true)
								.put("zonas", JsonArray.empty())
								.put("portos", JsonArray.empty())
								.build())
						.build())
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("feedbackEvento", feedback)
						.build())
				.build();
	}

	@Test
	void estadoComFeedbackDeEventoAbreTelaEConfirmaEnviandoComando() {
		MermarEstadoJogo estado = estadoSincrono();
		List<EventoJogo> enviados = new java.util.concurrent.CopyOnWriteArrayList<>();
		AcoesPanel acoes = new AcoesPanel(enviados::add);
		estado.registrarAcoesPanel(acoes);
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());

		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1,
				payloadFeedbackEvento("FB1")));
		TelaFeedbackEvento tela = controller.telaFeedbackEvento();
		assertNotNull(tela, "feedback de evento deve abrir a tela dedicada");
		assertTrue(contem(controller.getPanel(), TelaFeedbackEvento.class));
		assertFalse(contem(controller.getPanel(), TabuleiroPanel.class));

		tela.botaoConfirmar().doClick();
		assertNull(controller.telaFeedbackEvento());
		assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));
		EventoJogo comando = aguardarComando(enviados,
				c -> Partida.ACAO_CONFIRMAR_FEEDBACK.equals(c.getString("acao").orElse("")));
		assertEquals("FB1", comando.getString("feedbackId").orElse(""));
		controller.onDispose();
		estado.encerrar();
	}

	@Test
	void ocultarTelaFechaResumoDedicado() {
		MermarEstadoJogo estado = estadoSincrono();
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1,
				payloadResumo("R1-J1-T1", false, "J1", null)));
		assertNotNull(controller.telaResumo());

		controller.onHide();
		assertNull(controller.telaResumo());
		assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));
		controller.onDispose();
		estado.encerrar();
	}


	private static JsonObject payloadCombate(String papel, boolean emCombate, boolean encerrado,
			String meuId, String decisaoId, String aguardando, boolean... sucessaoPendente) {
		JsonObject.Builder combate = JsonObject.builder()
				.put("agressor", "J1")
				.put("defensor", "J2")
				.put("numero", BigDecimal.ONE)
				.put("rodada", BigDecimal.ONE)
				.put("fase", encerrado ? "" : "DECLARACAO")
				.put("papel", papel)
				.put("zonaId", "Z09")
				.put("zonaNome", "Port Royal")
				.put("encerrado", encerrado)
				.put("desfecho", encerrado ? "VITORIA_NAVAL" : "EM_ANDAMENTO")
				.put("motivoEncerramento", encerrado ? "Navio defensor afundou" : "")
				.put("vencedor", encerrado ? "J1" : "")
				.put("perdedor", encerrado ? "J2" : "")
				.put("declaracoes", JsonObject.empty())
				.put("impactos", JsonArray.empty())
				.put("impactosPendentes", BigDecimal.ZERO)
				.put("participantes", JsonArray.of(
						JsonObject.builder().put("id", "J1").put("papel", "AGRESSOR")
								.put("tipo", "JOGADOR").put("nome", "Denis")
								.put("capitaoNome", "Edward Taylor").put("navioTipoRotulo", "Fragata")
								.put("casco", BigDecimal.valueOf(4)).put("cascoMax", BigDecimal.valueOf(4))
								.put("velame", BigDecimal.valueOf(4)).put("velameMax", BigDecimal.valueOf(4))
								.put("tripulacao", BigDecimal.valueOf(3))
								.put("tripulacaoMax", BigDecimal.valueOf(3))
								.put("canhoes", BigDecimal.valueOf(2)).put("canhoesMax", BigDecimal.valueOf(2))
								.put("carga", BigDecimal.valueOf(2)).put("cargaMax", BigDecimal.valueOf(2))
								.build(),
						JsonObject.builder().put("id", "J2").put("papel", "DEFENSOR")
								.put("tipo", "JOGADOR").put("nome", "Sikuma")
								.put("capitaoNome", "Henry Morgan").put("navioTipoRotulo", "Escuna")
								.put("casco", BigDecimal.valueOf(4)).put("cascoMax", BigDecimal.valueOf(4))
								.put("velame", BigDecimal.valueOf(4)).put("velameMax", BigDecimal.valueOf(4))
								.put("tripulacao", BigDecimal.valueOf(3))
								.put("tripulacaoMax", BigDecimal.valueOf(3))
								.put("canhoes", BigDecimal.valueOf(2)).put("canhoesMax", BigDecimal.valueOf(2))
								.put("carga", BigDecimal.valueOf(2)).put("cargaMax", BigDecimal.valueOf(2))
								.build()));
		JsonObject.Builder publica = JsonObject.builder()
				.put("estado", "EM_ANDAMENTO")
				.put("jogadorAtivo", "J1")
				.put("acoesRestantes", BigDecimal.valueOf(3))
				.putStrings("jogadores", List.of("J1", "J2"))
				.put("emCombate", emCombate)
				.put("combate", combate.build())
				.put("aguardandoJogador", aguardando == null ? "" : aguardando)
				.put("tabuleiro", JsonObject.builder()
						.put("mapaPlaceholder", true)
						.put("zonas", JsonArray.empty())
						.put("portos", JsonArray.empty())
						.build());
		JsonObject.Builder privada = JsonObject.builder().put("jogador", meuId);
		if (decisaoId != null) {
			privada.put("decisaoPendente", JsonObject.builder()
					.put("id", decisaoId)
					.put("jogador", meuId)
					.put("descricao", "Combate naval (rodada 1): " + meuId + " declara sua ação")
					.putStrings("opcoes", List.of("ATIRAR", "ABORDAR", "FUGIR"))
					.build());
		}
		if (sucessaoPendente.length > 0 && sucessaoPendente[0]) {
			privada.put("sucessaoPendente", JsonObject.builder()
					.put("motivo", "MORTE")
					.put("escolhaPendente", true)
					.put("capitao", "")
					.put("portoOrigem", "P01")
					.put("navio", "")
					.put("lote", JsonArray.of(JsonObject.builder()
							.put("id", "CAP-01")
							.put("nome", "Capitão sucessor")
							.put("nacionalidade", "INGLATERRA")
							.build()))
					.put("capitaesRestantesNoLote", BigDecimal.ONE)
					.build());
		}
		return JsonObject.builder()
				.put("visaoPublica", publica.build())
				.put("visaoPrivada", privada.build())
				.build();
	}

	@Test
	void combateAbreTelaParaAgressorEDefensor() {
		MermarEstadoJogo estado = estadoSincrono();
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());

		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1,
				payloadCombate("AGRESSOR", true, false, "J1", "COMBATE_DECLARACAO_1", "J1")));
		assertTrue(controller.telaCombate() instanceof TelaCombate);
		assertTrue(contem(controller.getPanel(), TelaCombate.class));
		assertFalse(contem(controller.getPanel(), TabuleiroPanel.class));
		assertTrue(controller.statusLabel().getText().contains("Combate naval"));
		assertEquals("COMBATE_DECLARACAO_1", controller.telaCombate().decisaoIdAtual());

		controller.voltarAoTabuleiro();
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J2", 2,
				payloadCombate("DEFENSOR", true, false, "J2", null, "J1")));
		assertTrue(controller.telaCombate() instanceof TelaCombate);
		assertEquals("DEFENSOR", controller.telaCombate().papel());
		assertFalse(controller.telaCombate().botaoPrincipal().isEnabled());
		controller.onDispose();
		estado.encerrar();
	}

	@Test
	void combateNaoAbreTelaParaEspectador() {
		MermarEstadoJogo estado = estadoSincrono();
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());

		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J3", 1,
				payloadCombate("ESPECTADOR", true, false, "J3", null, "J1")));

		assertNull(controller.telaCombate());
		assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));
		controller.onDispose();
		estado.encerrar();
	}

	@Test
	void combateEncerradoMostraResultadoEVoltaAoTabuleiroSemReabrir() {
		MermarEstadoJogo estado = estadoSincrono();
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());

		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1,
				payloadCombate("AGRESSOR", true, false, "J1", "COMBATE_DECLARACAO_1", "J1")));
		assertNotNull(controller.telaCombate());

		JsonObject encerrado = payloadCombate("AGRESSOR", false, true, "J1", null, "");
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2, encerrado));
		assertNotNull(controller.telaCombate());
		assertTrue(controller.telaCombate().emResultado());

		controller.telaCombate().botaoPrincipal().doClick();
		assertNull(controller.telaCombate());
		assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));

		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 3, encerrado));
		assertNull(controller.telaCombate(), "resultado já dispensado não deve reabrir a tela");
		controller.onDispose();
		estado.encerrar();
	}

	@Test
	void confirmarDerrotaDeMorteAbreTelaDeSucessao() {
		MermarEstadoJogo estado = estadoSincrono();
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());

		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1,
				payloadCombate("AGRESSOR", true, false, "J1", "COMBATE_DECLARACAO_1", "J1")));
		assertNotNull(controller.telaCombate());

		JsonObject encerradoComSucessao = payloadCombate(
				"AGRESSOR", false, true, "J1", null, "", true);
		estado.rede().barramento().publicar(new Envelope(
				TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2, encerradoComSucessao));
		assertNotNull(controller.telaCombate());
		assertTrue(controller.telaCombate().emResultado());

		controller.telaCombate().botaoPrincipal().doClick();
		assertNull(controller.telaCombate());
		assertTrue(contem(controller.getPanel(), TelaSelecaoCapitaes.class),
				"a confirmação da derrota deve reavaliar o fluxo e abrir a sucessão");
		assertNotNull(controller.telaSelecaoCapitaes());

		controller.onDispose();
		estado.encerrar();
	}

	@Test
	void ocultarCombateAtivoNaoReabreAteNovaDecisao() {
		MermarEstadoJogo estado = estadoSincrono();
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());
		JsonObject primeiro = payloadCombate("AGRESSOR", true, false, "J1", "COMBATE_DECLARACAO_1", "J1");

		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1, primeiro));
		assertNotNull(controller.telaCombate());
		controller.telaCombate().botaoVoltar().doClick();
		assertNull(controller.telaCombate());
		assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));

		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2, primeiro));
		assertNull(controller.telaCombate(), "tela ocultada não deve reabrir para a mesma decisão");

		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 3,
				payloadCombate("AGRESSOR", true, false, "J1", "COMBATE_LOCAL_9", "J1")));
		assertNotNull(controller.telaCombate());
		assertEquals("COMBATE_LOCAL_9", controller.telaCombate().decisaoIdAtual());
		controller.onDispose();
		estado.encerrar();
	}

	private static JsonObject capitaoJson(String id, String nome, String nacao, String porto) {
		return JsonObject.builder()
				.put("id", id)
				.put("nome", nome)
				.put("nacionalidade", nacao)
				.put("portoOrigem", porto)
				.build();
	}

	private static JsonObject visaoPublicaTabuleiro(List<String> jogadores) {
		return JsonObject.builder()
				.put("estado", "EM_ANDAMENTO")
				.put("jogadorAtivo", "")
				.put("jogadores", JsonArray.ofStrings(jogadores))
				.put("tabuleiro", JsonObject.builder()
						.put("mapaPlaceholder", true)
						.put("zonas", JsonArray.empty())
						.put("portos", JsonArray.empty())
						.build())
				.build();
	}

	private static JsonObject payloadPreparacaoLote(boolean revelada, boolean comDecisao) {
		JsonObject.Builder privada = JsonObject.builder()
				.put("jogador", "J1")
				.put("loteCapitaes", JsonArray.of(capitaoJson("CAP-01", "Anne Bonny", "INGLATERRA", "P01")));
		if (!revelada && comDecisao) {
			privada.put("decisaoPendente", JsonObject.builder()
					.put("id", "PREPARACAO_ESCOLHA_CAPITAO_NAVIO")
					.put("jogador", "J1")
					.put("descricao", "Escolher 1 capitão do lote e a embarcação inicial")
					.put("opcoes", JsonArray.ofStrings(List.of("ESCUNA", "CARAVELA")))
					.build());
		}
		JsonObject.Builder publica = JsonObject.builder()
				.put("fase", revelada ? "REVELADA" : "ESCOLHA_NAVIO")
				.put("revelada", revelada)
				.put("modoCapitaes", "LOTE_ESCOLHA");
		if (!revelada) {
			publica.put("capitaesPorJogador", BigDecimal.valueOf(3))
					.put("capitaesNaReserva", BigDecimal.valueOf(4))
					.put("jogadores", BigDecimal.valueOf(4));
		}
		return JsonObject.builder()
				.put("visaoPublica", visaoPublicaTabuleiro(List.of("J1", "J2", "J3", "J4")))
				.put("visaoPrivada", JsonObject.builder().put("jogador", "J1").build())
				.put("preparacao", JsonObject.builder()
						.put("publica", publica.build())
						.put("privada", privada.build())
						.build())
				.build();
	}

	private static JsonObject payloadPreparacaoSorteioDireto() {
		return JsonObject.builder()
				.put("visaoPublica", visaoPublicaTabuleiro(List.of("J1", "J2")))
				.put("visaoPrivada", JsonObject.builder().put("jogador", "J1").build())
				.put("preparacao", JsonObject.builder()
						.put("publica", JsonObject.builder()
								.put("fase", "ESCOLHA_NAVIO")
								.put("revelada", false)
								.put("modoCapitaes", "SORTEIO_DIRETO")
								.build())
						.put("privada", JsonObject.builder()
								.put("jogador", "J1")
								.put("decisaoPendente", JsonObject.builder()
										.put("id", "PREPARACAO_ESCOLHA_NAVIO")
										.put("jogador", "J1")
										.put("opcoes", JsonArray.ofStrings(List.of("ESCUNA", "CARAVELA")))
										.build())
								.build())
						.build())
				.build();
	}

	private static JsonObject payloadSelecaoEvento(boolean pendente) {
		JsonObject.Builder publica = JsonObject.builder()
				.put("estado", "EM_ANDAMENTO")
				.put("jogadorAtivo", "")
				.put("jogadores", JsonArray.ofStrings(List.of("J1", "J2")))
				.put("modoTeste", true)
				.put("tabuleiro", JsonObject.builder()
						.put("mapaPlaceholder", true)
						.put("zonas", JsonArray.empty())
						.put("portos", JsonArray.empty())
						.build());
		if (pendente) {
			publica.put("selecaoEvento", JsonObject.builder()
					.put("pendente", true)
					.put("rodada", BigDecimal.valueOf(2))
					.put("responsavel", "J1")
					.put("opcoes", JsonArray.of(JsonObject.builder()
							.put("id", "EVENTO-02")
							.put("texto", "Evento disponível")
							.build()))
					.build());
		}
		return JsonObject.builder()
				.put("visaoPublica", publica.build())
				.put("visaoPrivada", JsonObject.builder().put("jogador", "J1").build())
				.build();
	}

	private static JsonObject payloadSucessaoLote(boolean escolhaPendente) {
		return JsonObject.builder()
				.put("visaoPublica", visaoPublicaTabuleiro(List.of("J1", "J2")))
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("sucessaoPendente", JsonObject.builder()
								.put("motivo", "APOSENTADORIA")
								.put("escolhaPendente", escolhaPendente)
								.put("capitao", "")
								.put("portoOrigem", "")
								.put("navio", "")
								.put("lote", JsonArray.of(capitaoJson("CAP-02", "Edward Taylor", "ESPANHA",
										"P02")))
								.put("capitaesRestantesNoLote", BigDecimal.ONE)
								.build())
						.build())
				.put("preparacao", JsonObject.builder()
						.put("publica", JsonObject.builder()
								.put("revelada", true)
								.put("modoCapitaes", "LOTE_ESCOLHA")
								.build())
						.build())
				.build();
	}

	@Test
	void abreTelaDeSelecaoInicialNoModoLoteEFechaAoRevelar() {
		MermarEstadoJogo estado = estadoSincrono();
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());

		controller.atualizarVisaoPartida(ModelosTeste.visao(payloadPreparacaoLote(false, true)));

		assertNotNull(controller.telaSelecaoCapitaes());
		assertEquals(TelaSelecaoCapitaes.ModoSelecao.INICIAL, controller.telaSelecaoCapitaes().modo());
		assertFalse(contem(controller.getPanel(), TabuleiroPanel.class),
				"tela de seleção substitui o tabuleiro enquanto pendente");

		controller.atualizarVisaoPartida(ModelosTeste.visao(payloadPreparacaoLote(true, false)));

		assertNull(controller.telaSelecaoCapitaes());
		assertTrue(contem(controller.getPanel(), TabuleiroPanel.class),
				"revelar a preparação devolve o tabuleiro");
		controller.onDispose();
		estado.encerrar();
	}

	@Test
	void naoAbreTelaDeSelecaoNoSorteioDireto() {
		MermarEstadoJogo estado = estadoSincrono();
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());

		controller.atualizarVisaoPartida(ModelosTeste.visao(payloadPreparacaoSorteioDireto()));

		assertNull(controller.telaSelecaoCapitaes());
		assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));
		controller.onDispose();
		estado.encerrar();
	}

	@Test
	void abreTelaDeSucessaoQuandoEscolhaPendenteERetornaAoTabuleiro() {
		MermarEstadoJogo estado = estadoSincrono();
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());

		controller.atualizarVisaoPartida(ModelosTeste.visao(payloadSucessaoLote(true)));
		assertNotNull(controller.telaSelecaoCapitaes());
		assertEquals(TelaSelecaoCapitaes.ModoSelecao.SUCESSAO,
				controller.telaSelecaoCapitaes().modo());

		controller.atualizarVisaoPartida(ModelosTeste.visao(payloadSucessaoLote(false)));
		assertNull(controller.telaSelecaoCapitaes());
		assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));
		controller.onDispose();
		estado.encerrar();
	}

	@Test
	void abreTelaDeSelecaoDeEventoNoModoTesteEFechaAposEscolha() {
		MermarEstadoJogo estado = estadoSincrono();
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());

		controller.atualizarVisaoPartida(ModelosTeste.visao(payloadSelecaoEvento(true)));

		assertNotNull(controller.telaSelecaoEvento());
		assertFalse(contem(controller.getPanel(), TabuleiroPanel.class),
				"seleção de evento substitui o tabuleiro enquanto pendente");

		controller.atualizarVisaoPartida(ModelosTeste.visao(payloadSelecaoEvento(false)));

		assertNull(controller.telaSelecaoEvento());
		assertTrue(contem(controller.getPanel(), TabuleiroPanel.class),
				"após a escolha o tabuleiro volta a ser exibido");
		controller.onDispose();
		estado.encerrar();
	}

	@Test
	void avisosDaTelaDeJogoSaoEncaminhadosAoNexusMod() throws Exception {
		MermarEstadoJogo estado = estadoSincrono();
		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		UiHostFake host = new UiHostFake();
		controller.onInit(host);

		SwingUtilities.invokeAndWait(() -> estado.acoesPanel().aoReceberErro(ModelosTeste.erro(new Envelope(TipoMensagem.ERRO,
				"", "", 1, JsonObject.builder()
						.put("codigo", "ERRO_TESTE")
						.put("mensagem", "falha de teste")
						.build()))));

		assertTrue(estado.acoesPanel().textoFeedback().contains("ERRO_TESTE: falha de teste"));
		assertTrue(host.notificacoes.enviadas.stream()
				.anyMatch(n -> n.tipo() == TaskNotificationType.ERROR
						&& n.mensagem().contains("ERRO_TESTE: falha de teste")),
				"aviso de erro deve ser encaminhado ao sistema de notificações do NexusMod");
		controller.onDispose();
		estado.encerrar();
	}

	private static boolean contem(java.awt.Container raiz, Class<?> tipo) {
		for (java.awt.Component componente : raiz.getComponents()) {
			if (tipo.isInstance(componente)) {
				return true;
			}
			if (componente instanceof java.awt.Container container && contem(container, tipo)) {
				return true;
			}
		}
		return false;
	}
}
