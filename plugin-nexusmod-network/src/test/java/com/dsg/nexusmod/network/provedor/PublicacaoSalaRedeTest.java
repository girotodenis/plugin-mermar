package com.dsg.nexusmod.network.provedor;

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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.dsg.nexusmod.network.CapacidadeRede;
import com.dsg.nexusmod.network.EnderecoPublico;
import com.dsg.nexusmod.network.EstadoPublicacao;
import com.dsg.nexusmod.network.FalhaRedeException;
import com.dsg.nexusmod.network.OpcoesEntrada;
import com.dsg.nexusmod.network.OpcoesSala;
import com.dsg.nexusmod.network.SessaoRede;
import com.dsg.nexusmod.network.VersaoProtocolo;

class PublicacaoSalaRedeTest {

	private static final Path BINARIO_FALSO = Path.of("/fake/zrok2");
	private static final String LINHA_URL = "{\"level\":\"INFO\",\"msg\":\"access your zrok share at the following "
			+ "endpoints:\\n https://sala-test.shares.zrok.io\"}\n";
	private static final VersaoProtocolo V1 = new VersaoProtocolo(1, 0);

	@TempDir
	Path tempDir;

	private Path zrokHabilitado() throws IOException {
		Path dir = tempDir.resolve("zrok-" + System.nanoTime());
		Files.createDirectories(dir);
		Files.writeString(dir.resolve("environment.json"), "{\"zrok_token\":\"x\"}");
		return dir;
	}

	private static final class GatewayFalso implements GatewayLocal {

		private final int porta;
		private final AtomicReference<Integer> portaJogo = new AtomicReference<>();

		private GatewayFalso(int porta) {
			this.porta = porta;
		}

		@Override
		public int porta() {
			return porta;
		}

		@Override
		public void parar() {
		}
	}

	private static ConfiguracaoProvedorRede configuracao(ConfiguracaoPublicacao publicacao) {
		return new ConfiguracaoProvedorRede(2000, 2000, 10_000, publicacao);
	}

	private static OpcoesSala opcoesSala(int porta) {
		return new OpcoesSala("jogo-teste", V1, "Sala Publicada", "Host", porta, "", 2, 2, null);
	}

	private static ProvedorRedeTcp provedor(ConfiguracaoPublicacao publicacao, TunelPublico tunel) {
		return new ProvedorRedeTcp(configuracao(publicacao), Runnable::run, tunel);
	}

	@Test
	void publicaSalaComPortaRealDoServidorECicloDeVida() throws Exception {
		int porta = portaDisponivel();
		ConfiguracaoPublicacao publicacao = new ConfiguracaoPublicacao(true, "", 2000, "");
		AtomicReference<List<String>> comando = new AtomicReference<>();
		ProcessoFalso processo = new ProcessoFalso(new EntradaBloqueante(LINHA_URL));
		GatewayFalso gateway = new GatewayFalso(18090);
		TunelPublico tunel = new TunelPublico(argumentos -> {
			comando.set(argumentos);
			return processo;
		}, cfg -> BINARIO_FALSO, portaJogo -> {
			gateway.portaJogo.set(portaJogo);
			return gateway;
		}, zrokHabilitado());
		try (ProvedorRedeTcp provedor = provedor(publicacao, tunel)) {
			assertTrue(provedor.capacidades().contains(CapacidadeRede.PUBLICACAO_INTERNET));
			SessaoRede anfitriao = provedor.criarSala(opcoesSala(porta));
			EnderecoPublico endereco = anfitriao.publicar("").get(2, TimeUnit.SECONDS);
			assertEquals("sala-test.shares.zrok.io", endereco.host());
			assertEquals(443, endereco.porta());
			assertEquals("https://sala-test.shares.zrok.io", endereco.texto());
			assertEquals(endereco, anfitriao.enderecoPublico());
			assertEquals(EstadoPublicacao.PUBLICADO, anfitriao.estadoPublicacao());
			assertEquals(porta, gateway.portaJogo.get(),
					"o gateway deve apontar para a porta real do servidor");
			assertTrue(comando.get().contains("http://127.0.0.1:18090"));

			anfitriao.pararPublicacao();
			assertNull(anfitriao.enderecoPublico());
			assertEquals(EstadoPublicacao.PARADO, anfitriao.estadoPublicacao());
			aguardar(processo::foiDestruido, 2000);
		}
	}

	@Test
	void sairDaSalaEncerraTunelPublico() throws Exception {
		int porta = portaDisponivel();
		ConfiguracaoPublicacao publicacao = new ConfiguracaoPublicacao(true, "", 2000, "");
		ProcessoFalso processo = new ProcessoFalso(new EntradaBloqueante(LINHA_URL));
		TunelPublico tunel = new TunelPublico(argumentos -> processo, cfg -> BINARIO_FALSO,
				portaJogo -> new GatewayFalso(18091), zrokHabilitado());
		try (ProvedorRedeTcp provedor = provedor(publicacao, tunel)) {
			SessaoRede anfitriao = provedor.criarSala(opcoesSala(porta));
			assertNotNull(anfitriao.publicar("").get(2, TimeUnit.SECONDS));
			assertNotNull(anfitriao.enderecoPublico());

			anfitriao.sair();

			assertNull(anfitriao.enderecoPublico());
			assertEquals(EstadoPublicacao.PARADO, anfitriao.estadoPublicacao());
			aguardar(processo::foiDestruido, 2000);
		}
	}

	@Test
	void closeEncerraTunelPublico() throws Exception {
		int porta = portaDisponivel();
		ConfiguracaoPublicacao publicacao = new ConfiguracaoPublicacao(true, "", 2000, "");
		ProcessoFalso processo = new ProcessoFalso(new EntradaBloqueante(LINHA_URL));
		TunelPublico tunel = new TunelPublico(argumentos -> processo, cfg -> BINARIO_FALSO,
				portaJogo -> new GatewayFalso(18092), zrokHabilitado());
		ProvedorRedeTcp provedor = provedor(publicacao, tunel);
		try {
			SessaoRede anfitriao = provedor.criarSala(opcoesSala(porta));
			assertNotNull(anfitriao.publicar("").get(2, TimeUnit.SECONDS));
			provedor.close();
			assertNull(anfitriao.enderecoPublico());
			assertEquals(EstadoPublicacao.PARADO, anfitriao.estadoPublicacao());
			aguardar(processo::foiDestruido, 2000);
		} finally {
			provedor.close();
		}
	}

	@Test
	void publicacaoDesabilitadaFalhaAoPublicar() throws Exception {
		int porta = portaDisponivel();
		ConfiguracaoPublicacao desabilitada = new ConfiguracaoPublicacao(false, "", 1000, "");
		try (ProvedorRedeTcp provedor = provedor(desabilitada, new TunelPublico())) {
			assertTrue(!provedor.capacidades().contains(CapacidadeRede.PUBLICACAO_INTERNET));
			SessaoRede anfitriao = provedor.criarSala(opcoesSala(porta));
			CompletionException erro = assertThrows(CompletionException.class,
					() -> anfitriao.publicar("").join());
			assertTrue(((FalhaRedeException) erro.getCause()).codigo()
					.equals(FalhaRedeException.OPERACAO_NAO_SUPORTADA));
		}
	}

	@Test
	void publicarComTokenHabilitaZrokQuandoSolicitado() throws Exception {
		int porta = portaDisponivel();
		ConfiguracaoPublicacao publicacao = new ConfiguracaoPublicacao(true, "", 2000, "");
		Path semAmbiente = tempDir.resolve("zrok-sem-token");
		AtomicInteger comandos = new AtomicInteger();
		ProcessoFalso habilitar = new ProcessoFalso(
				new ByteArrayInputStream("{\"msg\":\"enabled\"}\n".getBytes(StandardCharsets.UTF_8)), 0);
		ProcessoFalso compartilhar = new ProcessoFalso(new EntradaBloqueante(LINHA_URL));
		TunelPublico tunel = new TunelPublico(argumentos -> comandos.incrementAndGet() == 1 ? habilitar : compartilhar,
				cfg -> BINARIO_FALSO, portaJogo -> new GatewayFalso(18093), semAmbiente);
		try (ProvedorRedeTcp provedor = provedor(publicacao, tunel)) {
			SessaoRede anfitriao = provedor.criarSala(opcoesSala(porta));
			assertThrows(CompletionException.class, () -> anfitriao.publicar("").join());
			EnderecoPublico endereco = anfitriao.publicar("tok-abc").get(2, TimeUnit.SECONDS);
			assertEquals("https://sala-test.shares.zrok.io", endereco.texto());
			assertEquals(2, comandos.get(), "1 enable + 1 share");
		}
	}

	@Test
	void convidadoNaoPodePublicarSala() throws Exception {
		int porta = portaDisponivel();
		ConfiguracaoPublicacao publicacao = new ConfiguracaoPublicacao(true, "", 2000, "");
		try (ProvedorRedeTcp provedor = provedor(publicacao, new TunelPublico())) {
			SessaoRede anfitriao = provedor.criarSala(opcoesSala(porta));
			SessaoRede convidado = provedor.entrar(
					new OpcoesEntrada("jogo-teste", V1, "127.0.0.1", porta, "Guest", ""));
			CompletionException falha = assertThrows(CompletionException.class,
					() -> convidado.publicar("").join());
			assertEquals(FalhaRedeException.NAO_ANFITRIAO,
					((FalhaRedeException) falha.getCause()).codigo());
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
		private final int codigoSaida;
		private final boolean encerraSozinho;

		private ProcessoFalso(InputStream entrada) {
			this(entrada, -1);
		}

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
