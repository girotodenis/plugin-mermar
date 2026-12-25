package com.dsg.nexusmod.mermar.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

class TunelPublicoTest {

	private static final Path BINARIO_FALSO = Path.of("/fake/bore");

	@Test
	void publicaEExtraiEnderecoDoLogEUsaComandoCorreto() throws Exception {
		AtomicReference<List<String>> comandoCapturado = new AtomicReference<>();
		EntradaControlada entrada = new EntradaControlada(
				"INFO bore starting\nINFO ... listening at bore.exemplo:45678\n");
		ProcessoFalso processo = new ProcessoFalso(entrada);
		TunelPublico tunel = new TunelPublico(comando -> {
			comandoCapturado.set(comando);
			return processo;
		}, configuracao -> BINARIO_FALSO);
		ConfiguracaoPublicacao configuracao = new ConfiguracaoPublicacao(true, "bore.exemplo", "segredo",
				2000, "");
		try {
			CompletableFuture<EnderecoPublico> futuro = tunel.publicar(45213, configuracao);
			EnderecoPublico endereco = futuro.get(2, TimeUnit.SECONDS);

			assertEquals("bore.exemplo", endereco.host());
			assertEquals(45678, endereco.porta());
			assertEquals("bore.exemplo:45678", endereco.texto());
			assertEquals(TunelPublico.Estado.PUBLICADO, tunel.estado());
			assertEquals(endereco, tunel.endereco());
			assertEquals(List.of("/fake/bore", "local", "45213", "--to", "bore.exemplo",
					"--local-host", "127.0.0.1", "--secret", "segredo"), comandoCapturado.get());
			assertThrows(IllegalStateException.class, () -> tunel.publicar(45213, configuracao));

			tunel.parar();
			assertEquals(TunelPublico.Estado.PARADO, tunel.estado());
			assertNull(tunel.endereco());
			assertTrue(processo.foiDestruido());
			assertTrue(tunel.ultimasLinhas().isEmpty(), "parar deve limpar o diagnóstico");
		} finally {
			tunel.parar();
			tunel.parar();
		}
	}

	@Test
	void montaComandoSemSegredoQuandoVazio() {
		ConfiguracaoPublicacao configuracao = new ConfiguracaoPublicacao(true, "bore.pub", "  ",
				1000, "");
		assertEquals(List.of("/fake/bore", "local", "9999", "--to", "bore.pub",
				"--local-host", "127.0.0.1"),
				TunelPublico.montarComando(BINARIO_FALSO, 9999, configuracao));
	}

	@Test
	void falhaPorTimeoutEEncerraProcesso() throws Exception {
		EntradaControlada entrada = new EntradaControlada("INFO tentando conectar...\n");
		ProcessoFalso processo = new ProcessoFalso(entrada);
		TunelPublico tunel = new TunelPublico(comando -> processo, configuracao -> BINARIO_FALSO);
		ConfiguracaoPublicacao configuracao = new ConfiguracaoPublicacao(true, "bore.pub", "",
				500, "");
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
		} finally {
			tunel.parar();
		}
	}

	@Test
	void falhaQuandoProcessoEncerraAntesDePublicar() throws Exception {
		ProcessoFalso processo = new ProcessoFalso(new ByteArrayInputStream(
				"Error: could not connect to bore.pub:7835\nCaused by: timed out\n"
						.getBytes(StandardCharsets.UTF_8)));
		TunelPublico tunel = new TunelPublico(comando -> processo, configuracao -> BINARIO_FALSO);
		ConfiguracaoPublicacao configuracao = new ConfiguracaoPublicacao(true, "bore.pub", "",
				2000, "");
		try {
			CompletableFuture<EnderecoPublico> futuro = tunel.publicar(45213, configuracao);
			ExecutionException erro = assertThrows(ExecutionException.class,
					() -> futuro.get(2, TimeUnit.SECONDS));
			assertTrue(erro.getCause().getMessage().contains("encerrou antes de publicar"));
			assertTrue(erro.getCause().getMessage().contains("timed out"));
			assertEquals(TunelPublico.Estado.ERRO, tunel.estado());
			assertNull(tunel.endereco());
		} finally {
			tunel.parar();
		}
	}

	@Test
	void pararDurantePublicacaoInterrompeFutureEVoltaAParado() throws Exception {
		CountDownLatch iniciado = new CountDownLatch(1);
		EntradaControlada entrada = new EntradaControlada("");
		ProcessoFalso processo = new ProcessoFalso(entrada);
		TunelPublico tunel = new TunelPublico(comando -> {
			iniciado.countDown();
			return processo;
		}, configuracao -> BINARIO_FALSO);
		ConfiguracaoPublicacao configuracao = new ConfiguracaoPublicacao(true, "bore.pub", "",
				5000, "");
		CompletableFuture<EnderecoPublico> futuro = tunel.publicar(45213, configuracao);
		assertTrue(iniciado.await(1, TimeUnit.SECONDS));
		aguardar(() -> tunel.estado() == TunelPublico.Estado.PUBLICANDO, 1000);

		tunel.parar();

		assertEquals(TunelPublico.Estado.PARADO, tunel.estado());
		ExecutionException erro = assertThrows(ExecutionException.class, () -> futuro.get(1, TimeUnit.SECONDS));
		assertTrue(erro.getCause().getMessage().contains("interrompida"));
		aguardar(processo::foiDestruido, 2000);
	}

	@Test
	void publicacaoDesabilitadaFalhaSemIniciarProcesso() throws Exception {
		AtomicBoolean iniciou = new AtomicBoolean();
		TunelPublico tunel = new TunelPublico(comando -> {
			iniciou.set(true);
			throw new IOException("não deveria iniciar");
		}, configuracao -> BINARIO_FALSO);
		ConfiguracaoPublicacao configuracao = new ConfiguracaoPublicacao(false, "bore.pub", "",
				1000, "");
		CompletableFuture<EnderecoPublico> futuro = tunel.publicar(45213, configuracao);
		ExecutionException erro = assertThrows(ExecutionException.class, () -> futuro.get(1, TimeUnit.SECONDS));
		assertTrue(erro.getCause().getMessage().contains("desabilitada"));
		assertFalse(iniciou.get());
		assertEquals(TunelPublico.Estado.PARADO, tunel.estado());
	}

	@Test
	void linhaSemEnderecoNaoPublicaEFalhaComDiagnostico() throws Exception {
		ProcessoFalso processo = new ProcessoFalso(new ByteArrayInputStream(
				"INFO bore 0.6.0\nINFO conectado, aguardando...\n".getBytes(StandardCharsets.UTF_8)));
		TunelPublico tunel = new TunelPublico(comando -> processo, configuracao -> BINARIO_FALSO);
		ConfiguracaoPublicacao configuracao = new ConfiguracaoPublicacao(true, "bore.pub", "",
				2000, "");
		try {
			CompletableFuture<EnderecoPublico> futuro = tunel.publicar(45213, configuracao);
			ExecutionException erro = assertThrows(ExecutionException.class,
					() -> futuro.get(2, TimeUnit.SECONDS));
			assertNotEquals(-1, erro.getCause().getMessage().indexOf("bore 0.6.0"));
			assertEquals(TunelPublico.Estado.ERRO, tunel.estado());
		} finally {
			tunel.parar();
		}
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
		private final CountDownLatch destruido = new CountDownLatch(1);
		private final AtomicBoolean foiDestruido = new AtomicBoolean();

		private ProcessoFalso(InputStream entrada) {
			this.entrada = entrada;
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
			destruido.await();
			return 143;
		}

		@Override
		public boolean waitFor(long timeout, TimeUnit unit) throws InterruptedException {
			return destruido.await(timeout, unit);
		}

		@Override
		public int exitValue() {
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
			return !foiDestruido.get();
		}
	}
}
