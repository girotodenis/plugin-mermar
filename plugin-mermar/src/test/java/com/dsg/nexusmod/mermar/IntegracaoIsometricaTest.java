package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.AbstractExecutorService;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.JComponent;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.apresentacao.ModeloItemZona;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.FornecedorArtes;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.FornecedorArtesPlaceholder;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.LayoutIsometrico;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.TabuleiroIsometricoPanel;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.osgi.SimplePluginScope;
import com.dsg.nexusmod.ui.SettingsContributor;
import com.dsg.nexusmod.ui.SettingsService;

class IntegracaoIsometricaTest {

	private static final String CHAVE_MAPA_2D = "mermar:" + MermarSettingsContributor.CHAVE_MAPA_2D;
	private static final String CHAVE_JOGADORES_TESTE = "mermar:"
			+ MermarSettingsContributor.CHAVE_QUANTIDADE_JOGADORES_TESTE;

	private static final class Ambiente implements AutoCloseable {

		final SimplePluginScope escopo;
		final MermarEstadoJogo estado;

		Ambiente(SimplePluginScope escopo, MermarEstadoJogo estado) {
			this.escopo = escopo;
			this.estado = estado;
		}

		@Override
		public void close() {
			estado.encerrar();
			escopo.close();
		}
	}

	private static Ambiente ambiente(String valorMapa2d) {
		return ambiente(valorMapa2d, null);
	}

	private static Ambiente ambiente(String valorMapa2d, String quantidadeJogadoresTeste) {
		SimplePluginScope escopo = new SimplePluginScope("mermar");
		Map<String, String> valores = new HashMap<>();
		if (valorMapa2d != null) {
			valores.put(CHAVE_MAPA_2D, valorMapa2d);
		}
		if (quantidadeJogadoresTeste != null) {
			valores.put(CHAVE_JOGADORES_TESTE, quantidadeJogadoresTeste);
		}
		SettingsService settings = new SettingsService() {
			@Override
			public String get(String pluginId, String key, String defaultValue) {
				return valores.getOrDefault(pluginId + ":" + key, defaultValue);
			}

			@Override
			public void set(String pluginId, String key, String value) {
				valores.put(pluginId + ":" + key, value);
			}

			@Override
			public Map<String, String> getAll(String pluginId) {
				return Map.of();
			}

			@Override
			public void register(SettingsContributor contributor) {
			}

			@Override
			public List<SettingsContributor> getContributors() {
				return List.of();
			}
		};
		PluginServices services = (PluginServices) Proxy.newProxyInstance(
				IntegracaoIsometricaTest.class.getClassLoader(), new Class<?>[] { PluginServices.class },
				(proxy, method, args) -> {
					if ("scope".equals(method.getName())) {
						return escopo;
					}
					if ("settings".equals(method.getName())) {
						return settings;
					}
					return null;
				});
		return new Ambiente(escopo, MermarEstadoJogo.obter(services));
	}

	private static FornecedorArtes semArtes() {
		return new FornecedorArtes() {
			@Override
			public Optional<Image> imagem(String chave) {
				return Optional.empty();
			}

			@Override
			public Optional<Image> embarcacao(TipoNavio tipo, int direcao, Nacao nacao) {
				return Optional.empty();
			}

			@Override
			public Optional<Image> porto(String portoId, Nacao nacao) {
				return Optional.empty();
			}
		};
	}

	private static FabricaTabuleiroJogo.Dependencias dependencias(boolean arteBase, boolean falharLayout) {
		return new FabricaTabuleiroJogo.Dependencias() {
			@Override
			public LayoutIsometrico carregarLayout(Catalogo catalogo) {
				if (falharLayout) {
					throw new IllegalStateException("layout isométrico indisponível para teste");
				}
				return LayoutIsometrico.carregar(catalogo.mapa());
			}

			@Override
			public FornecedorArtes criarFornecedorArtes() {
				return arteBase ? new FornecedorArtesPlaceholder() : semArtes();
			}

			@Override
			public TabuleiroIsometricoPanel criarPainel(LayoutIsometrico layout,
					com.dsg.nexusmod.mermar.dominio.MapaCatalogo mapa, FornecedorArtes artes) {
				return new TabuleiroIsometricoPanel(layout, mapa, artes);
			}

			@Override
			public SuperficieTabuleiroIsometrica criarSuperficie(TabuleiroIsometricoPanel painel,
					Catalogo catalogo) {
				return new SuperficieTabuleiroIsometrica(painel, catalogo);
			}
		};
	}

	private static final class ExecutorControlado extends AbstractExecutorService {

		private final ExecutorService delegate = Executors.newSingleThreadExecutor(execucao -> {
			Thread thread = new Thread(execucao, "teste-carregamento-isometrico");
			thread.setDaemon(true);
			return thread;
		});
		final CountDownLatch concluido = new CountDownLatch(1);
		final AtomicReference<Thread> threadExecucao = new AtomicReference<>();

		@Override
		public void execute(Runnable command) {
			delegate.execute(() -> {
				threadExecucao.set(Thread.currentThread());
				try {
					command.run();
				} finally {
					concluido.countDown();
				}
			});
		}

		boolean aguardarConclusao() throws InterruptedException {
			return concluido.await(5, TimeUnit.SECONDS);
		}

		@Override
		public void shutdown() {
			delegate.shutdown();
		}

		@Override
		public List<Runnable> shutdownNow() {
			return delegate.shutdownNow();
		}

		@Override
		public boolean isShutdown() {
			return delegate.isShutdown();
		}

		@Override
		public boolean isTerminated() {
			return delegate.isTerminated();
		}

		@Override
		public boolean awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
			return delegate.awaitTermination(timeout, unit);
		}
	}

	private static final class FornecedorRastreado implements FornecedorArtes {

		private final FornecedorArtes delegate = new FornecedorArtesPlaceholder();
		final AtomicInteger chamadas = new AtomicInteger();
		final List<Boolean> chamadasNaEdt = new CopyOnWriteArrayList<>();

		private void registrar() {
			chamadas.incrementAndGet();
			chamadasNaEdt.add(SwingUtilities.isEventDispatchThread());
		}

		@Override
		public Optional<Image> imagem(String chave) {
			registrar();
			return delegate.imagem(chave);
		}

		@Override
		public Optional<Image> embarcacao(TipoNavio tipo, int direcao, Nacao nacao) {
			registrar();
			return delegate.embarcacao(tipo, direcao, nacao);
		}

		@Override
		public Optional<Image> porto(String portoId, Nacao nacao) {
			registrar();
			return delegate.porto(portoId, nacao);
		}

		@Override
		public Optional<Image> embarcacaoJogador(TipoNavio tipo, int direcao) {
			registrar();
			return delegate.embarcacaoJogador(tipo, direcao);
		}

		@Override
		public Optional<Image> embarcacaoNpc(TipoNavio tipo, int direcao, Nacao nacao, boolean pirata) {
			registrar();
			return delegate.embarcacaoNpc(tipo, direcao, nacao, pirata);
		}
	}

	private static final class DependenciasRastreadas implements FabricaTabuleiroJogo.Dependencias {

		private final CountDownLatch iniciou;
		private final CountDownLatch liberar;
		private final FornecedorRastreado fornecedor = new FornecedorRastreado();
		private final List<String> eventos = new CopyOnWriteArrayList<>();
		private final List<Boolean> eventosNaEdt = new CopyOnWriteArrayList<>();

		DependenciasRastreadas(CountDownLatch iniciou, CountDownLatch liberar) {
			this.iniciou = iniciou;
			this.liberar = liberar;
		}

		private void registrar(String evento) {
			eventos.add(evento);
			eventosNaEdt.add(SwingUtilities.isEventDispatchThread());
		}

		boolean contemEvento(String evento) {
			return eventos.contains(evento);
		}

		boolean eventoNaEdt(String evento) {
			int indice = eventos.lastIndexOf(evento);
			return indice >= 0 && eventosNaEdt.get(indice);
		}

		@Override
		public LayoutIsometrico carregarLayout(Catalogo catalogo) {
			registrar("layout");
			if (iniciou != null) {
				iniciou.countDown();
			}
			if (liberar != null) {
				try {
					liberar.await(5, TimeUnit.SECONDS);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					throw new IllegalStateException("carregamento interrompido", e);
				}
			}
			return LayoutIsometrico.carregar(catalogo.mapa());
		}

		@Override
		public FornecedorArtes criarFornecedorArtes() {
			registrar("fornecedor");
			return fornecedor;
		}

		@Override
		public Map<String, Image> precarregarImagens(LayoutIsometrico layout,
				com.dsg.nexusmod.mermar.dominio.MapaCatalogo mapa, FornecedorArtes artes) {
			registrar("precarga");
			return FabricaTabuleiroJogo.Dependencias.super.precarregarImagens(layout, mapa, artes);
		}

		@Override
		public TabuleiroIsometricoPanel criarPainel(LayoutIsometrico layout,
				com.dsg.nexusmod.mermar.dominio.MapaCatalogo mapa, FornecedorArtes artes) {
			throw new AssertionError("criarPainel síncrono não deve ser usado no fluxo assíncrono");
		}

		@Override
		public TabuleiroIsometricoPanel criarPainelPrecarregado(LayoutIsometrico layout,
				com.dsg.nexusmod.mermar.dominio.MapaCatalogo mapa, FornecedorArtes artes,
				Map<String, Image> imagens) {
			registrar("painel");
			return new TabuleiroIsometricoPanel(layout, mapa, artes, imagens);
		}

		@Override
		public SuperficieTabuleiroIsometrica criarSuperficie(TabuleiroIsometricoPanel painel,
				Catalogo catalogo) {
			registrar("superficie");
			return new SuperficieTabuleiroIsometrica(painel, catalogo);
		}
	}

	private static void aguardarEdt() throws Exception {
		SwingUtilities.invokeAndWait(() -> {
		});
	}

	private static boolean contem(Container raiz, Class<?> tipo) {
		for (java.awt.Component componente : raiz.getComponents()) {
			if (tipo.isInstance(componente)) {
				return true;
			}
			if (componente instanceof Container container && contem(container, tipo)) {
				return true;
			}
		}
		return false;
	}

	@Test
	void defaultConstroiTabuleiroIsometrico() throws Exception {
		ExecutorControlado executor = new ExecutorControlado();
		try (Ambiente ambiente = ambiente(null)) {
			MermarTelaController controller = new MermarTelaController(ambiente.estado,
					dependencias(true, false), executor);
			assertTrue(executor.aguardarConclusao(), "carregamento assíncrono deve concluir");
			aguardarEdt();
			assertFalse(ambiente.estado.mapa2dAtivo());
			assertNull(controller.tabuleiro(), "o clássico não deve ser usado no modo isométrico");
			assertTrue(controller.superficieTabuleiro() instanceof SuperficieTabuleiroIsometrica);
			assertTrue(controller.componenteTabuleiro() instanceof SuperficieTabuleiroIsometrica);
			assertTrue(contem(controller.getPanel(), SuperficieTabuleiroIsometrica.class));
			assertTrue(contem(controller.getPanel(), TabuleiroIsometricoPanel.class));
			assertFalse(contem(controller.getPanel(), TabuleiroPanel.class));
			assertNotNull(controller.painelJogo());
			controller.onDispose();
		} finally {
			executor.shutdownNow();
		}
	}

	@Test
	void mapa2dComModoTesteAtivoConstroiTabuleiroClassico() {
		ExecutorControlado executor = new ExecutorControlado();
		try (Ambiente ambiente = ambiente("true", "1")) {
			MermarTelaController controller = new MermarTelaController(ambiente.estado,
					dependencias(true, false), executor);
			assertTrue(ambiente.estado.mapa2dAtivo());
			assertNotNull(controller.tabuleiro());
			assertTrue(controller.superficieTabuleiro() instanceof TabuleiroPanel);
			assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));
			assertFalse(contem(controller.getPanel(), SuperficieTabuleiroIsometrica.class));
			assertNull(executor.threadExecucao.get(), "o carregamento isométrico não deve ser agendado");
			controller.onDispose();
		} finally {
			executor.shutdownNow();
		}
	}

	@Test
	void mapa2dSemModoTesteAtivoMantemTabuleiroIsometrico() throws Exception {
		ExecutorControlado executor = new ExecutorControlado();
		try (Ambiente ambiente = ambiente("true")) {
			MermarTelaController controller = new MermarTelaController(ambiente.estado,
					dependencias(true, false), executor);
			assertFalse(ambiente.estado.mapa2dAtivo(), "sem modo teste a opção de mapa 2D é ignorada");
			assertTrue(executor.aguardarConclusao(), "carregamento assíncrono deve concluir");
			aguardarEdt();
			assertNull(controller.tabuleiro(), "o clássico não deve ser usado fora do modo teste");
			assertTrue(controller.superficieTabuleiro() instanceof SuperficieTabuleiroIsometrica);
			assertFalse(contem(controller.getPanel(), TabuleiroPanel.class));
			controller.onDispose();
		} finally {
			executor.shutdownNow();
		}
	}

	@Test
	void carregamentoIsometricoOcorreForaDaEdtEPaintNaoChamaFornecedor() throws Exception {
		CountDownLatch iniciou = new CountDownLatch(1);
		CountDownLatch liberar = new CountDownLatch(1);
		ExecutorControlado executor = new ExecutorControlado();
		DependenciasRastreadas deps = new DependenciasRastreadas(iniciou, liberar);
		try (Ambiente ambiente = ambiente(null)) {
			MermarTelaController controller = new MermarTelaController(ambiente.estado, deps, executor);
			try {
				assertTrue(iniciou.await(5, TimeUnit.SECONDS), "carregamento deve iniciar em thread de fundo");
				assertTrue(controller.superficieTabuleiro() instanceof TabuleiroPanel,
						"o clássico deve ficar instalado imediatamente enquanto carrega");
				assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));
				assertFalse(contem(controller.getPanel(), SuperficieTabuleiroIsometrica.class));
				liberar.countDown();
				assertTrue(executor.aguardarConclusao(), "carregamento deve concluir");
				aguardarEdt();

				assertFalse(ambiente.estado.mapa2dAtivo(), "a configuração não deve ser alterada no fallback");
				assertNull(controller.tabuleiro());
				assertTrue(controller.superficieTabuleiro() instanceof SuperficieTabuleiroIsometrica);
				assertFalse(contem(controller.getPanel(), TabuleiroPanel.class));
				assertNotNull(executor.threadExecucao.get());
				assertTrue(deps.contemEvento("layout"));
				assertFalse(deps.eventoNaEdt("layout"), "layout deve carregar fora da EDT");
				assertFalse(deps.eventoNaEdt("fornecedor"), "fornecedor deve ser criado fora da EDT");
				assertFalse(deps.eventoNaEdt("precarga"), "pré-carregamento deve rodar fora da EDT");
				assertTrue(deps.eventoNaEdt("painel"), "painel swing deve ser criado na EDT");
				assertTrue(deps.eventoNaEdt("superficie"), "superfície swing deve ser criada na EDT");
				assertFalse(deps.fornecedor.chamadasNaEdt.contains(true),
						"fornecedor não pode ser chamado na EDT durante a preparação");
				assertTrue(deps.fornecedor.chamadas.get() > 0);

				int chamadasAntesDoPaint = deps.fornecedor.chamadas.get();
				SuperficieTabuleiro superficie = controller.superficieTabuleiro();
				SwingUtilities.invokeAndWait(() -> {
					JComponent componente = controller.componenteTabuleiro();
					componente.setSize(900, 600);
					componente.doLayout();
					superficie.atualizarVisao(ModelosTeste.objeto(publicoJ1()), "J1", Map.of("J2", "Ana"),
							Set.of(), ModelosTeste.objeto(privadoJ1()));
					superficie.fecharMenuAcoes();
					BufferedImage imagem = new BufferedImage(900, 600, BufferedImage.TYPE_INT_ARGB);
					Graphics2D g = imagem.createGraphics();
					try {
						componente.paint(g);
					} finally {
						g.dispose();
					}
				});
				assertEquals(chamadasAntesDoPaint, deps.fornecedor.chamadas.get(),
						"paint não deve chamar o fornecedor (imagens pré-carregadas)");
				assertFalse(deps.fornecedor.chamadasNaEdt.contains(true),
						"nenhuma chamada ao fornecedor pode ocorrer na EDT");
				controller.onDispose();
			} finally {
				liberar.countDown();
			}
		} finally {
			executor.shutdownNow();
		}
	}

	@Test
	void descarteAntesDeConcluirNaoInstalaIsometrico() throws Exception {
		CountDownLatch iniciou = new CountDownLatch(1);
		CountDownLatch liberar = new CountDownLatch(1);
		ExecutorControlado executor = new ExecutorControlado();
		DependenciasRastreadas deps = new DependenciasRastreadas(iniciou, liberar);
		try (Ambiente ambiente = ambiente(null)) {
			MermarTelaController controller = new MermarTelaController(ambiente.estado, deps, executor);
			try {
				assertTrue(iniciou.await(5, TimeUnit.SECONDS));
				controller.onDispose();
				assertTrue(executor.aguardarConclusao(), "tarefa deve terminar após descarte");
				aguardarEdt();
				assertTrue(controller.superficieTabuleiro() instanceof TabuleiroPanel,
						"isométrico não pode ser instalado depois de onDispose");
				assertFalse(contem(controller.getPanel(), SuperficieTabuleiroIsometrica.class));
				assertFalse(ambiente.estado.mapa2dAtivo(), "a configuração não deve ser alterada no fallback");
			} finally {
				liberar.countDown();
			}
		} finally {
			executor.shutdownNow();
		}
	}

	@Test
	void swapParaIsometricoEncerraTimerERemoveClassicoAnterior() throws Exception {
		CountDownLatch iniciou = new CountDownLatch(1);
		CountDownLatch liberar = new CountDownLatch(1);
		ExecutorControlado executor = new ExecutorControlado();
		DependenciasRastreadas deps = new DependenciasRastreadas(iniciou, liberar);
		try (Ambiente ambiente = ambiente(null)) {
			MermarTelaController controller = new MermarTelaController(ambiente.estado, deps, executor);
			try {
				assertTrue(iniciou.await(5, TimeUnit.SECONDS));
				TabuleiroPanel classico = controller.tabuleiro();
				assertNotNull(classico);
				SwingUtilities.invokeAndWait(classico::iniciarAnimacao);
				boolean[] animando = new boolean[1];
				SwingUtilities.invokeAndWait(() -> animando[0] = classico.isAnimando());
				assertTrue(animando[0], "timer clássico deve estar ativo antes do swap");
				assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));
				liberar.countDown();
				assertTrue(executor.aguardarConclusao());
				aguardarEdt();
				SwingUtilities.invokeAndWait(() -> animando[0] = classico.isAnimando());
				assertFalse(animando[0], "timer clássico deve ser parado no swap");
				assertNull(classico.getParent());
				assertFalse(contem(controller.getPanel(), TabuleiroPanel.class));
				assertTrue(controller.superficieTabuleiro() instanceof SuperficieTabuleiroIsometrica);
				controller.onDispose();
			} finally {
				liberar.countDown();
			}
		} finally {
			executor.shutdownNow();
		}
	}

	@Test
	void swapComTelaDeRolagemAbertaAnexaSuperficieAtualAoFechar() throws Exception {
		CountDownLatch iniciou = new CountDownLatch(1);
		CountDownLatch liberar = new CountDownLatch(1);
		ExecutorControlado executor = new ExecutorControlado();
		DependenciasRastreadas deps = new DependenciasRastreadas(iniciou, liberar);
		try (Ambiente ambiente = ambiente(null)) {
			MermarTelaController controller = new MermarTelaController(ambiente.estado, deps, executor);
			try {
				assertTrue(iniciou.await(5, TimeUnit.SECONDS));
				TabuleiroPanel classico = controller.tabuleiro();
				assertNotNull(classico);
				SwingUtilities.invokeAndWait(() -> controller.onInit(new UiHostFake()));
				SwingUtilities.invokeAndWait(classico::iniciarAnimacao);
				JsonObject dado = JsonObject.builder()
						.put("face", "SUCESSO_1").put("sucesso", true)
						.put("valorNumerico", BigDecimal.ZERO).build();
				JsonObject resultado = JsonObject.builder()
						.put("acao", "TESTAR")
						.put("teste", JsonObject.builder()
								.put("id", "teste-iso-rolagem").put("pericia", "NAVEGACAO")
								.put("quantidadeDados", BigDecimal.ONE)
								.put("sucessos", BigDecimal.ONE).put("sucesso", true)
								.put("dados", JsonArray.of(dado)).build())
						.build();
				JsonObject envelope = JsonObject.builder()
						.put("aplicado", true).put("duplicado", false)
						.put("sequencia", BigDecimal.ONE).put("resultado", resultado).build();
				ambiente.estado.rede().barramento().publicar(
						new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, envelope));
				aguardarTelaRolagemDados(controller);
				assertNotNull(controller.telaRolagemDados());
				assertNull(classico.getParent());
				liberar.countDown();
				assertTrue(executor.aguardarConclusao());
				aguardarEdt();
				assertTrue(controller.superficieTabuleiro() instanceof SuperficieTabuleiroIsometrica);
				JComponent isometrico = controller.componenteTabuleiro();
				assertTrue(isometrico instanceof SuperficieTabuleiroIsometrica);
				assertNull(isometrico.getParent(), "iso não deve ser anexado sob a tela de rolagem");
				SwingUtilities.invokeAndWait(controller::fecharTelaRolagemDados);
				assertNull(controller.telaRolagemDados());
				JComponent painelTabuleiro = (JComponent) controller.painelJogo().getLeftComponent();
				assertEquals(1, painelTabuleiro.getComponentCount(),
						"o painel do tabuleiro deve ter apenas a superfície corrente");
				assertTrue(painelTabuleiro.getComponent(0) == isometrico);
				assertNull(classico.getParent());
				assertFalse(contem(painelTabuleiro, TabuleiroPanel.class));
				controller.onDispose();
			} finally {
				liberar.countDown();
			}
		} finally {
			executor.shutdownNow();
		}
	}

	private static void aguardarTelaRolagemDados(MermarTelaController controller) throws Exception {
		long prazo = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
		while (System.nanoTime() < prazo) {
			SwingUtilities.invokeAndWait(() -> {
			});
			if (controller.telaRolagemDados() != null) {
				return;
			}
			Thread.sleep(10);
		}
		throw new AssertionError("Tela de rolagem de dados não abriu");
	}

	private static JsonObject publicoJ1() {
		return JsonObject.builder()
				.put("estado", "EM_ANDAMENTO")
				.put("jogadorAtivo", "J1")
				.put("acoesRestantes", BigDecimal.valueOf(2))
				.put("posicoes", JsonObject.builder()
						.put("J1", JsonObject.builder()
								.put("zona", "Z02").put("porto", "P02").put("local", "PORTO").build())
						.build())
				.put("navios", com.dsg.nexusmod.json.JsonArray.of(JsonObject.builder()
						.put("jogador", "J1")
						.put("posicao", JsonObject.builder()
								.put("zona", "Z02").put("porto", "P02").put("local", "PORTO").build())
						.put("navio", JsonObject.builder()
								.put("tipo", "CARAVELA").put("tipoRotulo", "Caravela").build())
						.build()))
				.put("npcs", com.dsg.nexusmod.json.JsonArray.of(JsonObject.builder()
						.put("id", "N01").put("capitao", "Pirata Teste").put("categoria", "PIRATA")
						.put("nacao", "DESCONHECIDA").put("embarcacao", "FRAGATA")
						.put("embarcacaoRotulo", "Fragata").put("zona", "Z09").build()))
				.build();
	}

	private static JsonObject privadoJ1() {
		return JsonObject.builder()
				.put("jogador", "J1")
				.put("recursos", JsonObject.builder().put("podeEnterrarOuro", true).build())
				.build();
	}

	@Test
	void arteBaseAusenteFallsBackParaClassicoSemAlterarSetting() throws Exception {
		ExecutorControlado executor = new ExecutorControlado();
		try (Ambiente ambiente = ambiente(null)) {
			MermarTelaController controller = new MermarTelaController(ambiente.estado,
					dependencias(false, false), executor);
			assertTrue(executor.aguardarConclusao(), "carregamento assíncrono deve concluir");
			aguardarEdt();
			assertFalse(ambiente.estado.mapa2dAtivo(), "a configuração não deve ser alterada no fallback");
			assertNotNull(controller.tabuleiro());
			assertTrue(controller.superficieTabuleiro() instanceof TabuleiroPanel);
			assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));
			assertFalse(contem(controller.getPanel(), SuperficieTabuleiroIsometrica.class));
			controller.onDispose();
		} finally {
			executor.shutdownNow();
		}
	}

	@Test
	void falhaNoLayoutFallsBackParaClassicoSemAlterarSetting() throws Exception {
		ExecutorControlado executor = new ExecutorControlado();
		try (Ambiente ambiente = ambiente(null)) {
			MermarTelaController controller = new MermarTelaController(ambiente.estado,
					dependencias(true, true), executor);
			assertTrue(executor.aguardarConclusao(), "carregamento assíncrono deve concluir");
			aguardarEdt();
			assertFalse(ambiente.estado.mapa2dAtivo(), "a configuração não deve ser alterada no fallback");
			assertNotNull(controller.tabuleiro());
			assertTrue(controller.superficieTabuleiro() instanceof TabuleiroPanel);
			assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));
			assertFalse(contem(controller.getPanel(), SuperficieTabuleiroIsometrica.class));
			controller.onDispose();
		} finally {
			executor.shutdownNow();
		}
	}

	@Test
	void falhaDePaintTrocaParaClassicoSemAlterarSetting() throws Exception {
		ExecutorControlado executor = new ExecutorControlado();
		try (Ambiente ambiente = ambiente(null)) {
			MermarTelaController controller = new MermarTelaController(ambiente.estado,
					dependencias(true, false), executor);
			assertTrue(executor.aguardarConclusao(), "carregamento assíncrono deve concluir");
			aguardarEdt();
			assertTrue(controller.superficieTabuleiro() instanceof SuperficieTabuleiroIsometrica);
			JComponent isometrico = controller.componenteTabuleiro();
			SwingUtilities.invokeAndWait(() -> controller.substituirPorClassicoAposFalhaPaint(
					new IllegalStateException("falha simulada de paint")));
			assertFalse(ambiente.estado.mapa2dAtivo(), "a configuração não deve ser alterada no fallback");
			assertTrue(controller.superficieTabuleiro() instanceof TabuleiroPanel);
			assertNotNull(controller.tabuleiro());
			assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));
			assertFalse(contem(controller.getPanel(), SuperficieTabuleiroIsometrica.class));
			assertNull(isometrico.getParent());
			controller.onDispose();
		} finally {
			executor.shutdownNow();
		}
	}

	@Test
	void fabricaPadraoComArteBaseRealConstroiIsometrico() {
		FabricaTabuleiroJogo.Resultado resultado = FabricaTabuleiroJogo.criar(true, CatalogoXml.carregar());

		assertTrue(resultado.isometrico(), "mapa-base real deve habilitar o isométrico sem fallback");
		assertTrue(resultado.superficie() instanceof SuperficieTabuleiroIsometrica);
		assertNull(resultado.classico(), "o clássico não deve ser criado no caminho isométrico");
	}

	@Test
	void smokeHeadlessPintaTabuleiroIsometricoComArtesReais() throws Exception {
		Catalogo catalogo = CatalogoXml.carregar();
		LayoutIsometrico layout = LayoutIsometrico.carregar(catalogo.mapa());
		FornecedorArtes artes = new ArtesMermarFornecedor();
		Map<String, Image> imagensPrecarregadas = TabuleiroIsometricoPanel.precarregarImagens(layout,
				catalogo.mapa(), artes);
		BufferedImage[] renderizado = new BufferedImage[1];
		SwingUtilities.invokeAndWait(() -> {
			TabuleiroIsometricoPanel painel = new TabuleiroIsometricoPanel(layout, catalogo.mapa(), artes,
					imagensPrecarregadas);
			SuperficieTabuleiroIsometrica superficie = new SuperficieTabuleiroIsometrica(painel, catalogo);
			superficie.setSize(900, 600);
			superficie.doLayout();
			JsonObject publico = JsonObject.builder()
					.put("estado", "EM_ANDAMENTO")
					.put("jogadorAtivo", "J1")
					.put("acoesRestantes", BigDecimal.valueOf(2))
					.put("posicoes", JsonObject.builder()
							.put("J1", JsonObject.builder()
									.put("zona", "Z02").put("porto", "P02").put("local", "PORTO").build())
							.build())
					.put("navios", com.dsg.nexusmod.json.JsonArray.of(JsonObject.builder()
							.put("jogador", "J1")
							.put("posicao", JsonObject.builder()
									.put("zona", "Z02").put("porto", "P02").put("local", "PORTO").build())
							.put("navio", JsonObject.builder()
									.put("tipo", "CARAVELA").put("tipoRotulo", "Caravela").build())
							.build()))
					.build();
			JsonObject privado = JsonObject.builder()
					.put("jogador", "J1")
					.put("recursos", JsonObject.builder().put("podeEnterrarOuro", true).build())
					.build();
			superficie.atualizarVisao(ModelosTeste.objeto(publico), "J1", Map.of("J2", "Ana"), Set.of(),
					ModelosTeste.objeto(privado));
			BufferedImage imagem = new BufferedImage(900, 600, BufferedImage.TYPE_INT_ARGB);
			Graphics2D g = imagem.createGraphics();
			try {
				superficie.paint(g);
			} finally {
				g.dispose();
			}
			renderizado[0] = imagem;
		});
		assertNotNull(renderizado[0]);
		assertEquals(900, renderizado[0].getWidth());
		assertEquals(600, renderizado[0].getHeight());
	}

	@Test
	void superficieIsometricaMontaMenusAncorasECliqueNoNavioProprio() throws Exception {
		Catalogo catalogo = CatalogoXml.carregar();
		LayoutIsometrico layout = LayoutIsometrico.carregar();
		SwingUtilities.invokeAndWait(() -> {
		FornecedorArtes artes = new FornecedorArtesPlaceholder();
		TabuleiroIsometricoPanel painel = new TabuleiroIsometricoPanel(layout, catalogo.mapa(), artes);
		SuperficieTabuleiroIsometrica superficie = new SuperficieTabuleiroIsometrica(painel, catalogo);
		superficie.setSize(900, 600);
		superficie.doLayout();

		JsonObject publico = JsonObject.builder()
				.put("estado", "EM_ANDAMENTO")
				.put("jogadorAtivo", "J1")
				.put("acoesRestantes", BigDecimal.valueOf(2))
				.put("posicoes", JsonObject.builder()
						.put("J1", JsonObject.builder()
								.put("zona", "Z02").put("porto", "P02").put("local", "PORTO").build())
						.build())
				.put("navios", com.dsg.nexusmod.json.JsonArray.of(JsonObject.builder()
						.put("jogador", "J1")
						.put("posicao", JsonObject.builder()
								.put("zona", "Z02").put("porto", "P02").put("local", "PORTO").build())
						.put("navio", JsonObject.builder()
								.put("tipo", "CARAVELA").put("tipoRotulo", "Caravela").build())
						.build()))
				.build();
		JsonObject privado = JsonObject.builder()
				.put("jogador", "J1")
				.put("recursos", JsonObject.builder()
						.put("podeEnterrarOuro", true).build())
				.build();
		superficie.atualizarVisao(ModelosTeste.objeto(publico), "J1", Map.of("J2", "Ana"), Set.of(),
				ModelosTeste.objeto(privado));

		MenuAcoesFlutuante.Contexto contexto = superficie.contextoMenuAtual();
		assertEquals("Z02", contexto.zona());
		assertTrue(contexto.podeAgir());
		SuperficieTabuleiro.AncoraTela navio = superficie.ancoraNavioProprio();
		assertNotNull(navio);
		assertNotNull(superficie.ancoraZona("Z02"));
		assertNotNull(superficie.ancoraPorto("P02"));
		List<ModeloItemZona> itens = superficie.itensZona("Z02");
		assertFalse(itens.isEmpty());

		superficie.receberClique((int) Math.round(navio.x()), (int) Math.round(navio.y()), true);
		assertTrue(superficie.abrirMenuAcoes(), "clique no navio próprio abre o menu de ações");
		superficie.fecharMenuAcoes();

		// Clique na borda do anel colorido (fora do casco do navio) também abre o
		// menu flutuante do jogador.
		superficie.receberClique((int) Math.round(navio.x()) + 16, (int) Math.round(navio.y()), true);
		assertTrue(superficie.overlay().isVisible(), "clique no anel do navio próprio abre o menu");
		superficie.fecharMenuAcoes();
		assertFalse(superficie.overlay().isVisible());

		assertTrue(superficie.abrirMenuZona("Z02"));
		superficie.fecharMenuZona();
		});
	}

	@Test
	void overlayFicaNoTopoEPintaMenuAcoesSobreOTabuleiro() throws Exception {
		Catalogo catalogo = CatalogoXml.carregar();
		LayoutIsometrico layout = LayoutIsometrico.carregar();
		BufferedImage[] semMenu = new BufferedImage[1];
		BufferedImage[] comMenu = new BufferedImage[1];
		BufferedImage[] aposFechar = new BufferedImage[1];
		int[] ancora = new int[2];
		SwingUtilities.invokeAndWait(() -> {
			TabuleiroIsometricoPanel painel = new TabuleiroIsometricoPanel(layout, catalogo.mapa(),
					new FornecedorArtesPlaceholder());
			SuperficieTabuleiroIsometrica superficie = new SuperficieTabuleiroIsometrica(painel, catalogo);
			superficie.setSize(900, 600);
			superficie.doLayout();
			JsonObject publico = JsonObject.builder()
					.put("estado", "EM_ANDAMENTO")
					.put("jogadorAtivo", "J1")
					.put("acoesRestantes", BigDecimal.valueOf(2))
					.put("posicoes", JsonObject.builder()
							.put("J1", JsonObject.builder()
									.put("zona", "Z02").put("porto", "P02").put("local", "PORTO").build())
							.build())
					.put("navios", com.dsg.nexusmod.json.JsonArray.of(JsonObject.builder()
							.put("jogador", "J1")
							.put("posicao", JsonObject.builder()
									.put("zona", "Z02").put("porto", "P02").put("local", "PORTO").build())
							.put("navio", JsonObject.builder()
									.put("tipo", "CARAVELA").put("tipoRotulo", "Caravela").build())
							.build()))
					.build();
			JsonObject privado = JsonObject.builder()
					.put("jogador", "J1")
					.put("recursos", JsonObject.builder().put("podeEnterrarOuro", true).build())
					.build();
			superficie.atualizarVisao(ModelosTeste.objeto(publico), "J1", Map.of("J2", "Ana"), Set.of(),
					ModelosTeste.objeto(privado));
			superficie.fecharMenuAcoes();

			assertEquals(0, superficie.getComponentZOrder(superficie.overlay()),
					"overlay deve ser o topo do z-order");
			assertFalse(superficie.overlay().isVisible());
			semMenu[0] = pintar(superficie);

			SuperficieTabuleiro.AncoraTela posicao = superficie.ancoraNavioProprio();
			assertNotNull(posicao);
			ancora[0] = (int) Math.round(posicao.x());
			ancora[1] = (int) Math.round(posicao.y());
			assertTrue(superficie.abrirMenuAcoes());
			assertEquals(0, superficie.getComponentZOrder(superficie.overlay()));
			assertTrue(superficie.overlay().isVisible());
			comMenu[0] = pintar(superficie);

			superficie.fecharMenuAcoes();
			assertFalse(superficie.overlay().isVisible());
			aposFechar[0] = pintar(superficie);
		});

		int diferentes = contarDiferencas(semMenu[0], comMenu[0]);
		assertTrue(diferentes > 1000, "menu deve alterar a pintura completa; pixels diferentes=" + diferentes);
		int[] caixa = caixaDiferencas(semMenu[0], comMenu[0]);
		assertTrue(caixa[2] - caixa[0] > 100 && caixa[3] - caixa[1] > 100,
				"região do menu deve ter largura/altura visíveis");
		int distanciaX = Math.max(Math.max(caixa[0] - ancora[0], 0), Math.max(ancora[0] - caixa[2], 0));
		int distanciaY = Math.max(Math.max(caixa[1] - ancora[1], 0), Math.max(ancora[1] - caixa[3], 0));
		assertTrue(distanciaX <= 120 && distanciaY <= 120,
				"menu deve ser desenhado próximo da âncora do navio (caixa=" + java.util.Arrays.toString(caixa)
						+ ", âncora=" + java.util.Arrays.toString(ancora) + ")");
		assertEquals(0, contarDiferencas(semMenu[0], aposFechar[0]),
				"fechar o menu deve restaurar a pintura do tabuleiro");
	}

	private static BufferedImage pintar(SuperficieTabuleiroIsometrica superficie) {
		BufferedImage imagem = new BufferedImage(superficie.getWidth(), superficie.getHeight(),
				BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			superficie.paint(g);
		} finally {
			g.dispose();
		}
		return imagem;
	}

	private static int contarDiferencas(BufferedImage a, BufferedImage b) {
		if (a.getWidth() != b.getWidth() || a.getHeight() != b.getHeight()) {
			return Integer.MAX_VALUE;
		}
		int diferentes = 0;
		for (int y = 0; y < a.getHeight(); y++) {
			for (int x = 0; x < a.getWidth(); x++) {
				if (a.getRGB(x, y) != b.getRGB(x, y)) {
					diferentes++;
				}
			}
		}
		return diferentes;
	}

	private static int[] caixaDiferencas(BufferedImage a, BufferedImage b) {
		int minX = a.getWidth();
		int minY = a.getHeight();
		int maxX = -1;
		int maxY = -1;
		for (int y = 0; y < a.getHeight(); y++) {
			for (int x = 0; x < a.getWidth(); x++) {
				if (a.getRGB(x, y) != b.getRGB(x, y)) {
					if (x < minX) {
						minX = x;
					}
					if (x > maxX) {
						maxX = x;
					}
					if (y < minY) {
						minY = y;
					}
					if (y > maxY) {
						maxY = y;
					}
				}
			}
		}
		return new int[] { minX, minY, maxX, maxY };
	}
}
