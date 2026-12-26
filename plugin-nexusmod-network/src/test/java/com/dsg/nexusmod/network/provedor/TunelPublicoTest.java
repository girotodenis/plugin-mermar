package com.dsg.nexusmod.network.provedor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.network.EnderecoPublico;
import org.junit.jupiter.api.io.TempDir;

class TunelPublicoTest {

	private static final Path BINARIO_FALSO = Path.of("/fake/zrok2");
	private static final String LINHA_URL = "{\"time\":\"2026-12-25T20:00:00Z\",\"level\":\"INFO\","
			+ "\"msg\":\"access your zrok share at the following endpoints:\\n https://abc123.shares.zrok.io\"}\n";

	@TempDir
	Path tempDir;

	private Path zrokHabilitado() throws IOException {
		Path dir = tempDir.resolve("zrok-home");
		Files.createDirectories(dir);
		Files.writeString(dir.resolve("environment.json"), "{\"zrok_token\":\"x\"}");
		return dir;
	}

	@Test
	void publicaUrlDoZrokEHabilitaGatewayLocal() throws Exception {
		AtomicReference<List<String>> comandoCapturado = new AtomicReference<>();
		EntradaControlada entrada = new EntradaControlada(LINHA_URL);
		ProcessoFalso processo = new ProcessoFalso(entrada, -1);
		AtomicReference<GatewayFalso> gatewayRef = new AtomicReference<>();
		TunelPublico tunel = new TunelPublico(comando -> {
			comandoCapturado.set(comando);
			return processo;
		}, configuracao -> BINARIO_FALSO, portaLocal -> {
			GatewayFalso novo = new GatewayFalso(18080, portaLocal);
			gatewayRef.set(novo);
			return novo;
		}, zrokHabilitado());
		ConfiguracaoPublicacao configuracao = new ConfiguracaoPublicacao(true, "", 2000, "");
		try {
			CompletableFuture<EnderecoPublico> futuro = tunel.publicar(45213, configuracao);
			EnderecoPublico endereco = futuro.get(2, TimeUnit.SECONDS);

			assertEquals("abc123.shares.zrok.io", endereco.host());
			assertEquals(443, endereco.porta());
			assertEquals("https://abc123.shares.zrok.io", endereco.url());
			assertEquals("https://abc123.shares.zrok.io", endereco.texto());
			assertTrue(endereco.internet());
			assertEquals(TunelPublico.Estado.PUBLICADO, tunel.estado());
			assertEquals(endereco, tunel.endereco());
			assertEquals(List.of("/fake/zrok2", "share", "public", "http://127.0.0.1:18080", "--headless"),
					comandoCapturado.get());
			GatewayFalso gateway = gatewayRef.get();
			assertEquals(45213, gateway.portaJogo());
			assertThrows(IllegalStateException.class, () -> tunel.publicar(45213, configuracao));

			tunel.parar();
			assertEquals(TunelPublico.Estado.PARADO, tunel.estado());
			assertNull(tunel.endereco());
			assertTrue(processo.foiDestruido());
			assertTrue(gateway.foiParado());
			assertTrue(tunel.ultimasLinhas().isEmpty(), "parar deve limpar o diagnóstico");
		} finally {
			tunel.parar();
			tunel.parar();
		}
	}

	@Test
	void extraiEnderecoDeLinhaJsonSemEsquemaComoOZrokImprime() {
		String linha = "{\"time\":\"2026-12-25T21:28:15.06945829-03:00\",\"level\":\"INFO\","
				+ "\"source\":{\"function\":\"main.(*sharePublicCommand).serveBackend\","
				+ "\"file\":\"/__w/zrok/zrok/cmd/zrok2/sharePublic.go\",\"line\":365},"
				+ "\"msg\":\"access your zrok share at the following endpoints:\\n 5rum5aog2fm.shares.zrok.io\"}";
		assertEquals("https://5rum5aog2fm.shares.zrok.io", TunelPublico.extrairEndereco(linha));
		assertEquals("https://abc.shares.zrok.io",
				TunelPublico.extrairEndereco("access your zrok share at the following endpoints: "
						+ "https://abc.shares.zrok.io"));
		assertNull(TunelPublico.extrairEndereco("INFO conectado, aguardando..."));
	}

	@Test
	void publicaQuandoZrokImprimeEndpointSemEsquema() throws Exception {
		String linha = "{\"level\":\"INFO\",\"msg\":\"access your zrok share at the following endpoints:\\n "
				+ "5rum5aog2fm.shares.zrok.io\"}\n";
		ProcessoFalso processo = new ProcessoFalso(new EntradaControlada(linha), -1);
		TunelPublico tunel = new TunelPublico(comando -> processo, configuracao -> BINARIO_FALSO,
				porta -> new GatewayFalso(18089), zrokHabilitado());
		try {
			EnderecoPublico endereco = tunel.publicar(45213,
					new ConfiguracaoPublicacao(true, "", 2000, "")).get(2, TimeUnit.SECONDS);
			assertEquals("https://5rum5aog2fm.shares.zrok.io", endereco.texto());
			assertTrue(endereco.internet());
			assertEquals(443, endereco.porta());
		} finally {
			tunel.parar();
		}
	}

	@Test
	void montaComandoDoSharePublicoApontandoParaOGateway() {
		assertEquals(List.of("/fake/zrok2", "share", "public", "http://127.0.0.1:9999", "--headless"),
				TunelPublico.montarComando(BINARIO_FALSO, 9999));
	}

	@Test
	void semAmbienteHabilitadoESemTokenFalhaComOrientacao() throws Exception {
		AtomicBoolean iniciouProcesso = new AtomicBoolean();
		GatewayFalso gateway = new GatewayFalso(18081);
		Path semAmbiente = tempDir.resolve("zrok-vazio");
		TunelPublico tunel = new TunelPublico(comando -> {
			iniciouProcesso.set(true);
			throw new IOException("não deveria iniciar");
		}, configuracao -> BINARIO_FALSO, porta -> gateway, semAmbiente);
		ConfiguracaoPublicacao configuracao = new ConfiguracaoPublicacao(true, "", 2000, "");
		CompletableFuture<EnderecoPublico> futuro = tunel.publicar(45213, configuracao);
		ExecutionException erro = assertThrows(ExecutionException.class, () -> futuro.get(2, TimeUnit.SECONDS));
		assertTrue(erro.getCause().getMessage().contains(TunelPublico.MENSAGEM_NAO_HABILITADO));
		assertTrue(erro.getCause().getMessage().contains("MERMAR_ZROK_TOKEN"));
		assertFalse(iniciouProcesso.get());
		assertTrue(gateway.foiParado());
		assertEquals(TunelPublico.Estado.ERRO, tunel.estado());
	}

	@Test
	void comTokenHabilitaZrokUmaVezEDepoisPublica() throws Exception {
		List<List<String>> comandos = new ArrayList<>();
		ProcessoFalso habilitar = new ProcessoFalso(
				new ByteArrayInputStream("{\"msg\":\"the zrok environment was successfully enabled...\"}\n"
						.getBytes(StandardCharsets.UTF_8)), 0);
		ProcessoFalso compartilhar = new ProcessoFalso(new EntradaControlada(LINHA_URL), -1);
		GatewayFalso gateway = new GatewayFalso(18082);
		Path semAmbiente = tempDir.resolve("zrok-token");
		TunelPublico tunel = new TunelPublico(comando -> {
			comandos.add(comando);
			return comandos.size() == 1 ? habilitar : compartilhar;
		}, configuracao -> BINARIO_FALSO, porta -> gateway, semAmbiente);
		ConfiguracaoPublicacao configuracao = new ConfiguracaoPublicacao(true, " tok-123 ", 2000, "");
		try {
			EnderecoPublico endereco = tunel.publicar(45213, configuracao).get(2, TimeUnit.SECONDS);
			assertEquals("https://abc123.shares.zrok.io", endereco.texto());
			assertEquals(2, comandos.size());
			assertEquals(List.of("/fake/zrok2", "enable", "--headless", "tok-123"), comandos.get(0));
			assertEquals(List.of("/fake/zrok2", "share", "public", "http://127.0.0.1:18082", "--headless"),
					comandos.get(1));
		} finally {
			tunel.parar();
		}
	}

	@Test
	void falhaAoHabilitarComTokenReportaSaida() throws Exception {
		ProcessoFalso habilitar = new ProcessoFalso(
				new ByteArrayInputStream("there was a problem enabling your environment!".getBytes(StandardCharsets.UTF_8)),
				1);
		GatewayFalso gateway = new GatewayFalso(18083);
		TunelPublico tunel = new TunelPublico(comando -> habilitar, configuracao -> BINARIO_FALSO,
				porta -> gateway, tempDir.resolve("zrok-erro"));
		ConfiguracaoPublicacao configuracao = new ConfiguracaoPublicacao(true, "tok-ruim", 2000, "");
		CompletableFuture<EnderecoPublico> futuro = tunel.publicar(45213, configuracao);
		ExecutionException erro = assertThrows(ExecutionException.class, () -> futuro.get(2, TimeUnit.SECONDS));
		assertTrue(erro.getCause().getMessage().contains("Falha ao habilitar o zrok2"));
		assertTrue(erro.getCause().getMessage().contains("problem enabling"));
		assertTrue(gateway.foiParado());
	}

	@Test
	void falhaPorTimeoutEEncerraProcessoEGateway() throws Exception {
		EntradaControlada entrada = new EntradaControlada("INFO tentando conectar...\n");
		ProcessoFalso processo = new ProcessoFalso(entrada, -1);
		GatewayFalso gateway = new GatewayFalso(18084);
		TunelPublico tunel = new TunelPublico(comando -> processo, configuracao -> BINARIO_FALSO,
				porta -> gateway, zrokHabilitado());
		ConfiguracaoPublicacao configuracao = new ConfiguracaoPublicacao(true, "", 500, "");
		try {
			CompletableFuture<EnderecoPublico> futuro = tunel.publicar(45213, configuracao);
			aguardar(() -> !tunel.ultimasLinhas().isEmpty(), 2000);
			ExecutionException erro = assertThrows(ExecutionException.class,
					() -> futuro.get(2, TimeUnit.SECONDS));
			assertTrue(erro.getCause().getMessage().contains("Tempo esgotado"));
			assertTrue(erro.getCause().getMessage().contains("tentando conectar"));
			aguardar(processo::foiDestruido, 2000);
			assertEquals(TunelPublico.Estado.ERRO, tunel.estado());
			assertNull(tunel.endereco());
			assertTrue(gateway.foiParado());
		} finally {
			tunel.parar();
		}
	}

	@Test
	void falhaQuandoProcessoEncerraAntesDePublicar() throws Exception {
		ProcessoFalso processo = new ProcessoFalso(new ByteArrayInputStream(
				"[ERROR]: unable to create share (unable to load environment; did you 'zrok2 enable'?)\n"
						.getBytes(StandardCharsets.UTF_8)), -1);
		GatewayFalso gateway = new GatewayFalso(18085);
		TunelPublico tunel = new TunelPublico(comando -> processo, configuracao -> BINARIO_FALSO,
				porta -> gateway, zrokHabilitado());
		ConfiguracaoPublicacao configuracao = new ConfiguracaoPublicacao(true, "", 2000, "");
		try {
			CompletableFuture<EnderecoPublico> futuro = tunel.publicar(45213, configuracao);
			ExecutionException erro = assertThrows(ExecutionException.class,
					() -> futuro.get(2, TimeUnit.SECONDS));
			assertTrue(erro.getCause().getMessage().contains("encerrou antes de publicar"));
			assertTrue(erro.getCause().getMessage().contains("zrok2 enable"));
			assertEquals(TunelPublico.Estado.ERRO, tunel.estado());
			assertNull(tunel.endereco());
			assertTrue(gateway.foiParado());
		} finally {
			tunel.parar();
		}
	}

	@Test
	void pararDurantePublicacaoInterrompeFutureEVoltaAParado() throws Exception {
		CountDownLatch iniciado = new CountDownLatch(1);
		EntradaControlada entrada = new EntradaControlada("");
		ProcessoFalso processo = new ProcessoFalso(entrada, -1);
		GatewayFalso gateway = new GatewayFalso(18086);
		TunelPublico tunel = new TunelPublico(comando -> {
			iniciado.countDown();
			return processo;
		}, configuracao -> BINARIO_FALSO, porta -> gateway, zrokHabilitado());
		ConfiguracaoPublicacao configuracao = new ConfiguracaoPublicacao(true, "", 5000, "");
		CompletableFuture<EnderecoPublico> futuro = tunel.publicar(45213, configuracao);
		assertTrue(iniciado.await(1, TimeUnit.SECONDS));
		aguardar(() -> tunel.estado() == TunelPublico.Estado.PUBLICANDO, 1000);

		tunel.parar();

		assertEquals(TunelPublico.Estado.PARADO, tunel.estado());
		ExecutionException erro = assertThrows(ExecutionException.class, () -> futuro.get(1, TimeUnit.SECONDS));
		assertTrue(erro.getCause().getMessage().contains("interrompida"));
		aguardar(processo::foiDestruido, 2000);
		assertTrue(gateway.foiParado());
	}

	@Test
	void publicacaoDesabilitadaFalhaSemIniciarGatewayOuProcesso() throws Exception {
		AtomicBoolean iniciou = new AtomicBoolean();
		AtomicBoolean gatewayAberto = new AtomicBoolean();
		TunelPublico tunel = new TunelPublico(comando -> {
			iniciou.set(true);
			throw new IOException("não deveria iniciar");
		}, configuracao -> BINARIO_FALSO, porta -> {
			gatewayAberto.set(true);
			return new GatewayFalso(18087);
		}, zrokHabilitado());
		ConfiguracaoPublicacao configuracao = new ConfiguracaoPublicacao(false, "", 1000, "");
		CompletableFuture<EnderecoPublico> futuro = tunel.publicar(45213, configuracao);
		ExecutionException erro = assertThrows(ExecutionException.class, () -> futuro.get(1, TimeUnit.SECONDS));
		assertTrue(erro.getCause().getMessage().contains("desabilitada"));
		assertFalse(iniciou.get());
		assertFalse(gatewayAberto.get());
		assertEquals(TunelPublico.Estado.PARADO, tunel.estado());
	}

	@Test
	void linhaSemUrlNaoPublicaEFalhaComDiagnostico() throws Exception {
		ProcessoFalso processo = new ProcessoFalso(new ByteArrayInputStream(
				"INFO zrok2 2.0.12\nINFO conectado, aguardando...\n".getBytes(StandardCharsets.UTF_8)), -1);
		GatewayFalso gateway = new GatewayFalso(18088);
		TunelPublico tunel = new TunelPublico(comando -> processo, configuracao -> BINARIO_FALSO,
				porta -> gateway, zrokHabilitado());
		ConfiguracaoPublicacao configuracao = new ConfiguracaoPublicacao(true, "", 2000, "");
		try {
			CompletableFuture<EnderecoPublico> futuro = tunel.publicar(45213, configuracao);
			ExecutionException erro = assertThrows(ExecutionException.class,
					() -> futuro.get(2, TimeUnit.SECONDS));
			assertTrue(erro.getCause().getMessage().contains("zrok2 2.0.12"));
			assertEquals(TunelPublico.Estado.ERRO, tunel.estado());
			assertTrue(gateway.foiParado());
		} finally {
			tunel.parar();
		}
	}

	@Test
	void falhaSeGatewayNaoAbrir() throws Exception {
		AtomicInteger tentativas = new AtomicInteger();
		TunelPublico tunel = new TunelPublico(comando -> {
			throw new IOException("não deveria iniciar");
		}, configuracao -> BINARIO_FALSO, porta -> {
			tentativas.incrementAndGet();
			throw new IOException("porta indisponível");
		}, zrokHabilitado());
		CompletableFuture<EnderecoPublico> futuro = tunel.publicar(45213,
				new ConfiguracaoPublicacao(true, "", 1000, ""));
		ExecutionException erro = assertThrows(ExecutionException.class, () -> futuro.get(1, TimeUnit.SECONDS));
		assertTrue(erro.getCause().getMessage().contains("porta indisponível"));
		assertEquals(1, tentativas.get());
		assertEquals(TunelPublico.Estado.ERRO, tunel.estado());
	}

	private static void aguardar(java.util.function.BooleanSupplier condicao, long timeoutMs) {
		long prazo = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMs);
		while (System.nanoTime() < prazo) {
			if (condicao.getAsBoolean()) {
				return;
			}
			try {
				Thread.sleep(10);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				throw new AssertionError("Interrompido durante a espera", e);
			}
		}
		assertTrue(condicao.getAsBoolean(), "Tempo esgotado aguardando condição");
	}

	private static final class GatewayFalso implements GatewayLocal {

		private final int porta;
		private final int portaJogo;
		private final AtomicBoolean parado = new AtomicBoolean();

		private GatewayFalso(int porta) {
			this(porta, 0);
		}

		private GatewayFalso(int porta, int portaJogo) {
			this.porta = porta;
			this.portaJogo = portaJogo;
		}

		@Override
		public int porta() {
			return porta;
		}

		private int portaJogo() {
			return portaJogo;
		}

		private boolean foiParado() {
			return parado.get();
		}

		@Override
		public void parar() {
			parado.set(true);
		}
	}

	private static final class EntradaControlada extends InputStream {

		private final ByteArrayInputStream base;
		private final CountDownLatch fechada = new CountDownLatch(1);

		private EntradaControlada(String texto) {
			this.base = new ByteArrayInputStream(texto.getBytes(StandardCharsets.UTF_8));
		}

		@Override
		public int read() throws IOException {
			int valor = base.read();
			if (valor >= 0) {
				return valor;
			}
			aguardarFechamento();
			return -1;
		}

		@Override
		public int read(byte[] destino, int deslocamento, int tamanho) throws IOException {
			if (tamanho == 0) {
				return 0;
			}
			int lidos = base.read(destino, deslocamento, tamanho);
			if (lidos != -1) {
				return lidos;
			}
			aguardarFechamento();
			return -1;
		}

		@Override
		public void close() {
			fechada.countDown();
		}

		private void aguardarFechamento() throws IOException {
			try {
				fechada.await();
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				throw new IOException("leitura interrompida", e);
			}
		}
	}

	private static final class ProcessoFalso extends Process {

		private final InputStream entrada;
		private final int codigoSaida;
		private final CountDownLatch destruido = new CountDownLatch(1);
		private final AtomicBoolean foiDestruido = new AtomicBoolean();
		private final boolean encerraSozinho;

		private ProcessoFalso(InputStream entrada, int codigoSaida) {
			this.entrada = entrada;
			this.codigoSaida = codigoSaida;
			this.encerraSozinho = codigoSaida >= 0;
		}

		private boolean foiDestruido() {
			return foiDestruido.get();
		}

		@Override
		public OutputStream getOutputStream() {
			return OutputStream.nullOutputStream();
		}

		@Override
		public InputStream getInputStream() {
			return entrada;
		}

		@Override
		public InputStream getErrorStream() {
			return InputStream.nullInputStream();
		}

		@Override
		public int waitFor() throws InterruptedException {
			if (encerraSozinho) {
				return codigoSaida;
			}
			destruido.await();
			return 143;
		}

		@Override
		public boolean waitFor(long timeout, TimeUnit unit) throws InterruptedException {
			if (encerraSozinho) {
				return true;
			}
			return destruido.await(timeout, unit);
		}

		@Override
		public int exitValue() {
			if (encerraSozinho) {
				return codigoSaida;
			}
			if (!foiDestruido.get()) {
				throw new IllegalThreadStateException();
			}
			return 143;
		}

		@Override
		public void destroy() {
			if (foiDestruido.compareAndSet(false, true)) {
				try {
					entrada.close();
				} catch (IOException ignored) {
				}
				destruido.countDown();
			}
		}

		@Override
		public Process destroyForcibly() {
			destroy();
			return this;
		}

		@Override
		public boolean isAlive() {
			return !encerraSozinho && !foiDestruido.get();
		}
	}
}
