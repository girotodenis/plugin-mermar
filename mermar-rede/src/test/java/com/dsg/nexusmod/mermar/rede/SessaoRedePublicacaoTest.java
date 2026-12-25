package com.dsg.nexusmod.mermar.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class SessaoRedePublicacaoTest {

	private static final Path BINARIO_FALSO = Path.of("/fake/bore");

	private static SessaoRede sessao(ConfiguracaoRede configuracao, ConfiguracaoPublicacao publicacao,
			TunelPublico tunel) {
		return new SessaoRede(configuracao, new BarramentoRede(Runnable::run), CatalogoXml.carregar(),
				new RedeFase14Fixture.AleatoriedadeNeutra(), publicacao, tunel);
	}

	private static ConfiguracaoRede configuracao(int porta) {
		return new ConfiguracaoRede(porta, 2, 2, false, 2000, 10_000, 30_000);
	}

	@Test
	void publicaSalaComPortaRealDoServidorECicloDeVida() throws Exception {
		int porta = portaDisponivel();
		ConfiguracaoRede configuracao = configuracao(porta);
		ConfiguracaoPublicacao publicacao = new ConfiguracaoPublicacao(true, "bore.teste", "", 2000, "");
		AtomicReference<List<String>> comando = new AtomicReference<>();
		ProcessoFalso processo = new ProcessoFalso(
				new EntradaBloqueante("INFO listening at bore.teste:45678\n"));
		TunelPublico tunel = new TunelPublico(argumentos -> {
			comando.set(argumentos);
			return processo;
		}, cfg -> BINARIO_FALSO);
		try (SessaoRede sessao = sessao(configuracao, publicacao, tunel)) {
			FalhaConexaoException semSala = assertThrows(FalhaConexaoException.class, sessao::publicarSala);
			assertTrue(semSala.getMessage().contains("anfitrião"));

			sessao.hospedar("Sala Publicada", "Host", porta);
			EnderecoPublico endereco = sessao.publicarSala().get(2, TimeUnit.SECONDS);
			assertEquals("bore.teste", endereco.host());
			assertEquals(45678, endereco.porta());
			assertEquals(endereco, sessao.enderecoPublico());
			assertEquals(TunelPublico.Estado.PUBLICADO, sessao.estadoPublicacao());
			assertTrue(comando.get().contains(String.valueOf(porta)),
					"o túnel deve usar a porta real do servidor");
			assertTrue(comando.get().contains("bore.teste"));

			sessao.pararPublicacao();
			assertNull(sessao.enderecoPublico());
			assertEquals(TunelPublico.Estado.PARADO, sessao.estadoPublicacao());
			aguardar(processo::foiDestruido, 2000);
		}
	}

	@Test
	void sairDaSalaEncerraTunelPublico() throws Exception {
		int porta = portaDisponivel();
		ConfiguracaoRede configuracao = configuracao(porta);
		ConfiguracaoPublicacao publicacao = new ConfiguracaoPublicacao(true, "bore.teste", "", 2000, "");
		ProcessoFalso processo = new ProcessoFalso(
				new EntradaBloqueante("INFO listening at bore.teste:55555\n"));
		TunelPublico tunel = new TunelPublico(argumentos -> processo, cfg -> BINARIO_FALSO);
		try (SessaoRede sessao = sessao(configuracao, publicacao, tunel)) {
			sessao.hospedar("Sala Publicada", "Host", porta);
			assertNotNull(sessao.publicarSala().get(2, TimeUnit.SECONDS));
			assertNotNull(sessao.enderecoPublico());

			sessao.sair();

			assertNull(sessao.enderecoPublico());
			assertEquals(TunelPublico.Estado.PARADO, sessao.estadoPublicacao());
			aguardar(processo::foiDestruido, 2000);
		}
	}

	@Test
	void closeEncerraTunelPublico() throws Exception {
		int porta = portaDisponivel();
		ConfiguracaoRede configuracao = configuracao(porta);
		ConfiguracaoPublicacao publicacao = new ConfiguracaoPublicacao(true, "bore.teste", "", 2000, "");
		ProcessoFalso processo = new ProcessoFalso(
				new EntradaBloqueante("INFO listening at bore.teste:55556\n"));
		TunelPublico tunel = new TunelPublico(argumentos -> processo, cfg -> BINARIO_FALSO);
		SessaoRede sessao = sessao(configuracao, publicacao, tunel);
		try {
			sessao.hospedar("Sala Publicada", "Host", porta);
			assertNotNull(sessao.publicarSala().get(2, TimeUnit.SECONDS));
			sessao.close();
			assertNull(sessao.enderecoPublico());
			assertEquals(TunelPublico.Estado.PARADO, sessao.estadoPublicacao());
			aguardar(processo::foiDestruido, 2000);
		} finally {
			sessao.close();
		}
	}

	@Test
	void publicacaoDesabilitadaFalhaAoPublicar() throws Exception {
		int porta = portaDisponivel();
		ConfiguracaoRede configuracao = configuracao(porta);
		ConfiguracaoPublicacao desabilitada = new ConfiguracaoPublicacao(false, "bore.pub", "", 1000, "");
		try (SessaoRede sessao = sessao(configuracao, desabilitada, new TunelPublico())) {
			sessao.hospedar("Sala", "Host", porta);
			FalhaConexaoException erro = assertThrows(FalhaConexaoException.class, sessao::publicarSala);
			assertTrue(erro.getMessage().contains("desabilitada"));
		}
	}

	@Test
	void convidadoNaoPodePublicarSala() throws Exception {
		int porta = portaDisponivel();
		ConfiguracaoRede configuracao = configuracao(porta);
		try (SessaoRede anfitriao = new SessaoRede(configuracao, new BarramentoRede(Runnable::run));
				SessaoRede convidado = new SessaoRede(configuracao, new BarramentoRede(Runnable::run))) {
			anfitriao.hospedar("Sala", "Host", porta);
			convidado.entrar("127.0.0.1", porta, "Guest");
			FalhaConexaoException erro = assertThrows(FalhaConexaoException.class, convidado::publicarSala);
			assertTrue(erro.getMessage().contains("anfitrião"));
		}
	}

	private static int portaDisponivel() throws IOException {
		try (ServerSocket socket = new ServerSocket(0)) {
			return socket.getLocalPort();
		}
	}

	private static void aguardar(BooleanSupplier condicao, long timeoutMs) {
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

	private static final class EntradaBloqueante extends InputStream {

		private final ByteArrayInputStream base;
		private final CountDownLatch fechada = new CountDownLatch(1);

		private EntradaBloqueante(String texto) {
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
