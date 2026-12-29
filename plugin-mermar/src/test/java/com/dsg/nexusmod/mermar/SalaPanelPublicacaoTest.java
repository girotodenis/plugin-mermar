package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.awt.FlowLayout;
import java.io.IOException;
import java.net.ServerSocket;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.border.TitledBorder;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.apresentacao.controlador.ControladorPartida;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.ConfiguracaoRede;
import com.dsg.nexusmod.mermar.rede.SessaoRede;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;
import com.dsg.nexusmod.network.provedor.ConfiguracaoProvedorRede;
import com.dsg.nexusmod.network.provedor.ProvedorRedeTcp;

class SalaPanelPublicacaoTest {

	private static ProvedorRedeTcp provedor() {
		return new ProvedorRedeTcp(new ConfiguracaoProvedorRede(2000, 2000, 10_000), Runnable::run);
	}

	@Test
	void hospedarEmRedeLocalSemPluginZrokInformaComoPublicar() throws Exception {
		int porta = portaDisponivel();
		ConfiguracaoRede configuracao = new ConfiguracaoRede(porta, 2, 2, false, 2000, 10_000, 30_000);
		ProvedorRedeTcp provedor = provedor();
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
					&& botaoOuNulo(panel, "Instalar plugin-zrok") != null
					&& !botao(panel, "Instalar plugin-zrok").isEnabled(), 5000);
			assertTrue(panel.enderecoPublicoExibido().isEmpty());
			botao(panel, "Sair da sala").doClick();
			aguardar(() -> !panel.publicacaoVisivel(), 3000);
		} finally {
			panel.parar();
			sessao.close();
			provedor.fechar();
		}
	}

	@Test
	void secoesCriarEEntrarTemLarguraFixa() {
		SessaoRede sessao = new SessaoRede(new ConfiguracaoRede(0, 2, 5, false, 2000, 10_000, 30_000),
				Runnable::run);
		try {
			SalaPanel panel = new SalaPanel(controladorSala(sessao));
			Container criar = secao(panel, "Criar sala (anfitrião)");
			Container entrar = secao(panel, "Entrar em sala (convidado)");
			assertEquals(SalaPanel.LARGURA_CARTAO, criar.getPreferredSize().width);
			assertEquals(SalaPanel.LARGURA_CARTAO, criar.getMaximumSize().width);
			assertEquals(SalaPanel.LARGURA_CARTAO, entrar.getPreferredSize().width);
			assertEquals(SalaPanel.LARGURA_CARTAO, entrar.getMaximumSize().width);
		} finally {
			sessao.close();
		}
	}

	@Test
	void cardsDeCriarEntrarESalaFicamNaMesmaLinha() {
		SessaoRede sessao = new SessaoRede(new ConfiguracaoRede(0, 2, 5, false, 2000, 10_000, 30_000),
				Runnable::run);
		try {
			SalaPanel panel = new SalaPanel(controladorSala(sessao));
			Container criar = secao(panel, "Criar sala (anfitrião)");
			Container entrar = secao(panel, "Entrar em sala (convidado)");
			Container sala = secao(panel, "Sala");
			assertSame(criar.getParent(), entrar.getParent());
			assertSame(criar.getParent(), sala.getParent());
			assertTrue(criar.getParent().getLayout() instanceof FlowLayout);
		} finally {
			sessao.close();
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
	void publicacaoMostraInstalacaoQuandoPluginZrokNaoDisponivel() throws Exception {
		int porta = portaDisponivel();
		ConfiguracaoRede configuracao = new ConfiguracaoRede(porta, 2, 2, false, 2000, 10_000, 30_000);
		ProvedorRedeTcp provedor = provedor();
		SessaoRede sessao = new SessaoRede(provedor, configuracao, new BarramentoRede(Runnable::run),
				CatalogoXml.carregar(), limite -> 0);
		try {
			sessao.hospedar("Sala Teste", "Ana", porta);
			SalaPanel panel = new SalaPanel(controladorSala(sessao));
			panel.iniciar();
			assertTrue(panel.publicacaoVisivel());
			JButton instalar = botao(panel, "Instalar plugin-zrok");
			assertFalse(instalar.isEnabled());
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

}
