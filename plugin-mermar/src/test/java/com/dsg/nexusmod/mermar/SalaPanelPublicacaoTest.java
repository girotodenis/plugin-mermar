package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;

import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.border.TitledBorder;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.dsg.nexusmod.mermar.apresentacao.controlador.ControladorPartida;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.ConfiguracaoRede;
import com.dsg.nexusmod.mermar.rede.SessaoRede;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;
import com.dsg.nexusmod.network.provedor.ConfiguracaoProvedorRede;
import com.dsg.nexusmod.network.provedor.ConfiguracaoPublicacao;
import com.dsg.nexusmod.network.provedor.GatewayLocal;
import com.dsg.nexusmod.network.provedor.ProvedorRedeTcp;
import com.dsg.nexusmod.network.provedor.TunelPublico;

class SalaPanelPublicacaoTest {

	@TempDir
	Path tempDir;

	private static ProvedorRedeTcp provedor(ConfiguracaoPublicacao publicacao, TunelPublico tunel) {
		return new ProvedorRedeTcp(new ConfiguracaoProvedorRede(2000, 2000, 10_000, publicacao),
				Runnable::run, tunel);
	}

	private Path zrokHabilitado() throws IOException {
		Path dir = tempDir.resolve("zrok-home");
		Files.createDirectories(dir);
		Files.writeString(dir.resolve("environment.json"), "{\"zrok_token\":\"x\"}");
		return dir;
	}

	private static final class GatewayFalso implements GatewayLocal {

		private final int porta;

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

	@Test
	void criarSalaComSenhaPublicarCopiarColarEPararPelaInterface() throws Exception {
		int porta = portaDisponivel();
		ConfiguracaoRede configuracao = new ConfiguracaoRede(porta, 2, 2, false, 2000, 10_000, 30_000);
		ConfiguracaoPublicacao publicacao = new ConfiguracaoPublicacao(true, "", 2000, "");
		ProcessoFalso processo = new ProcessoFalso(new EntradaBloqueante(
				"{\"level\":\"INFO\",\"msg\":\"access your zrok share at the following endpoints: "
						+ "\\n https://sala-ui.shares.zrok.io\"}\n"));
		TunelPublico tunel = new TunelPublico(argumentos -> processo, cfg -> Path.of("/fake/zrok2"),
				portaJogo -> new GatewayFalso(18094), zrokHabilitado());
		ProvedorRedeTcp provedor = provedor(publicacao, tunel);
		SessaoRede sessao = new SessaoRede(provedor, configuracao, new BarramentoRede(Runnable::run),
				CatalogoXml.carregar(), limite -> 0);
		SalaPanel panel = new SalaPanel(controladorSala(sessao));
		try {
			panel.iniciar();
			assertFalse(panel.publicacaoVisivel(), "publicação deve ficar oculta sem sala ativa");

			Container criar = secao(panel, "Criar sala (anfitrião)");
			campo(criar, "Nome da sala").setText("Sala Teste");
			campo(criar, "Seu nome de capitão").setText("Ana");
			campo(criar, "Porta").setText(String.valueOf(porta));
			campo(criar, "Senha da sala (opcional)").setText("segredo");
			botao(panel, "Criar sala e aguardar").doClick();
			aguardar(() -> sessao.anfitriao() && panel.publicacaoVisivel()
					&& botaoOuNulo(panel, "Publicar para internet") != null
					&& botao(panel, "Publicar para internet").isEnabled(), 5000);

			assertTrue(panel.enderecoPublicoExibido().isEmpty());
			botao(panel, "Publicar para internet").doClick();
			aguardar(() -> "https://sala-ui.shares.zrok.io".equals(panel.enderecoPublicoExibido())
					&& botaoOuNulo(panel, "Parar publicação") != null, 3000);
			assertEquals("Parar publicação", botao(panel, "Parar publicação").getText());

			String convite = panel.textoConviteAtual();
			assertNotNull(convite);
			assertTrue(convite.contains("https://sala-ui.shares.zrok.io"));
			assertTrue(convite.contains("Senha: segredo"));

			assertTrue(panel.aplicarConvite(convite));
			assertEquals("https://sala-ui.shares.zrok.io", panel.campoHostEntrar());
			assertEquals("443", panel.campoPortaEntrar());
			assertEquals("segredo", panel.campoSenhaEntrar());

			botao(panel, "Parar publicação").doClick();
			aguardar(() -> panel.enderecoPublicoExibido().isEmpty()
					&& "Publicar para internet".equals(botao(panel, "Publicar para internet").getText()), 3000);
			aguardar(processo::foiDestruido, 2000);

			botao(panel, "Sair da sala").doClick();
			aguardar(() -> !panel.publicacaoVisivel(), 3000);
		} finally {
			panel.parar();
			sessao.close();
			provedor.fechar();
		}
	}

	@Test
	void colarConvitePreencheHostPortaESenha() {
		SessaoRede sessao = new SessaoRede(new ConfiguracaoRede(0, 2, 5, false, 2000, 10_000, 30_000), Runnable::run);
		try {
			SalaPanel panel = new SalaPanel(controladorSala(sessao));
			assertTrue(panel.aplicarConvite("Sala Mermar\nEndereço: 192.168.0.10:45678\nSenha: abc"));
			assertEquals("192.168.0.10", panel.campoHostEntrar());
			assertEquals("45678", panel.campoPortaEntrar());
			assertEquals("abc", panel.campoSenhaEntrar());
			assertTrue(panel.aplicarConvite("Sala Mermar\nEndereço: https://x.shares.zrok.io\nSenha: abc"));
			assertEquals("https://x.shares.zrok.io", panel.campoHostEntrar());
			assertEquals("443", panel.campoPortaEntrar());
			assertEquals("abc", panel.campoSenhaEntrar());
			assertFalse(panel.aplicarConvite("texto sem endereço"));
		} finally {
			sessao.close();
		}
	}

	@Test
	void publicacaoOcultaQuandoConfiguracaoDesabilitada() throws Exception {
		int porta = portaDisponivel();
		ConfiguracaoRede configuracao = new ConfiguracaoRede(porta, 2, 2, false, 2000, 10_000, 30_000);
		ConfiguracaoPublicacao desabilitada = new ConfiguracaoPublicacao(false, "", 1000, "");
		ProvedorRedeTcp provedor = provedor(desabilitada, new TunelPublico());
		SessaoRede sessao = new SessaoRede(provedor, configuracao, new BarramentoRede(Runnable::run),
				CatalogoXml.carregar(), limite -> 0);
		try {
			sessao.hospedar("Sala Teste", "Ana", porta);
			SalaPanel panel = new SalaPanel(controladorSala(sessao));
			panel.iniciar();
			assertFalse(panel.publicacaoVisivel());
			panel.parar();
		} finally {
			sessao.close();
			provedor.fechar();
		}
	}


	private static ControladorSala controladorSala(SessaoRede sessao) {
		ControladorPartida partida = new ControladorPartida(new AdaptadorEventosRede.CanalRede(sessao));
		return new ControladorSala(sessao, partida, () -> {
		});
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

	private static Container secao(Container raiz, String titulo) {
		for (Component componente : raiz.getComponents()) {
			if (componente instanceof Container container && componente instanceof javax.swing.JComponent jc
					&& jc.getBorder() instanceof TitledBorder borda && titulo.equals(borda.getTitle())) {
				return container;
			}
			if (componente instanceof Container container) {
				Container encontrada = secaoOuNula(container, titulo);
				if (encontrada != null) {
					return encontrada;
				}
			}
		}
		throw new AssertionError("Seção não encontrada: " + titulo);
	}

	private static Container secaoOuNula(Container raiz, String titulo) {
		for (Component componente : raiz.getComponents()) {
			if (componente instanceof Container container && componente instanceof javax.swing.JComponent jc
					&& jc.getBorder() instanceof TitledBorder borda && titulo.equals(borda.getTitle())) {
				return container;
			}
			if (componente instanceof Container container) {
				Container encontrada = secaoOuNula(container, titulo);
				if (encontrada != null) {
					return encontrada;
				}
			}
		}
		return null;
	}

	private static JTextField campo(Container raiz, String rotulo) {
		Component[] componentes = raiz.getComponents();
		for (int i = 0; i < componentes.length; i++) {
			if (componentes[i] instanceof javax.swing.JLabel label && rotulo.equals(label.getText())) {
				for (int j = i + 1; j < componentes.length; j++) {
					if (componentes[j] instanceof JTextField campo) {
						return campo;
					}
				}
			}
		}
		throw new AssertionError("Campo não encontrado para o rótulo: " + rotulo);
	}

	private static JButton botao(Container raiz, String texto) {
		for (Component componente : raiz.getComponents()) {
			if (componente instanceof JButton botao && texto.equals(botao.getText())) {
				return botao;
			}
			if (componente instanceof Container container) {
				JButton encontrado = botaoOuNulo(container, texto);
				if (encontrado != null) {
					return encontrado;
				}
			}
		}
		throw new AssertionError("Botão não encontrado: " + texto);
	}

	private static JButton botaoOuNulo(Container raiz, String texto) {
		for (Component componente : raiz.getComponents()) {
			if (componente instanceof JButton botao && texto.equals(botao.getText())) {
				return botao;
			}
			if (componente instanceof Container container) {
				JButton encontrado = botaoOuNulo(container, texto);
				if (encontrado != null) {
					return encontrado;
				}
			}
		}
		return null;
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
