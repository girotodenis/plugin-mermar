package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.io.IOException;
import java.net.ServerSocket;
import java.util.List;
import java.util.function.BooleanSupplier;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JPanel;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Sala;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.ConfiguracaoRede;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;
import com.dsg.nexusmod.ui.ScreenDefinition;

class MermarSalaControllerTest {

	private static MermarEstadoJogo estadoSincrono() {
		return new MermarEstadoJogo(Catalogo.carregar(), ConfiguracaoRede.carregar(),
				new BarramentoRede(Runnable::run));
	}

	private static SalaSnapshot salaAguardando() {
		return new SalaSnapshot("SALA-1", "Sala Teste", Sala.Estado.AGUARDANDO, 2, 5, false, "J1",
				List.of(new SalaSnapshot.Participante("J1", "Ana", true, false, true),
						new SalaSnapshot.Participante("J2", "Beto", false, false, true)));
	}

	@Test
	void painelContemSalaPanelSemEscolhaDeEmbarcacao() {
		MermarSalaController controller = new MermarSalaController(estadoSincrono());
		JPanel panel = controller.getPanel();

		assertNotNull(controller.salaPanel());
		assertTrue(contem(panel, SalaPanel.class));
		assertFalse(contemBotao(panel, "Escolher Escuna"));
		assertFalse(contemBotao(panel, "Escolher Caravela"));
		assertFalse(contemCheckBox(panel, "Modo teste: Jogador 2 automático (sempre passa a vez)"));
		controller.salaPanel(); // acesso de pacote exposto para testes
	}

	@Test
	void onInitIniciaPainelAplicaCacheEOnDisposeParaIdempotente() {
		MermarEstadoJogo estado = estadoSincrono();
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_SALA, "SALA-1", "J1", 1,
				salaAguardando().paraJson()));
		MermarSalaController controller = new MermarSalaController(estado);
		UiHostFake host = new UiHostFake();

		controller.onInit(host);
		assertTrue(controller.salaPanel().ouvindo());
		assertTrue(controller.salaPanel().lobbyVisivel(), "estado de sala em cache deve ser reaplicado");
		assertTrue(controller.salaPanel().tituloLobby().contains("Sala Teste"));

		controller.onInit(host);
		controller.onDispose();
		assertFalse(controller.salaPanel().ouvindo());
		controller.onDispose();
		assertFalse(controller.salaPanel().ouvindo());
		estado.encerrar();
	}

	@Test
	void onInitFechaPaineisMermarVisiveis() {
		MermarEstadoJogo estado = estadoSincrono();
		MermarSalaController controller = new MermarSalaController(estado);
		UiHostFake host = new UiHostFake();
		estado.definirPainelAcoesVisivel(true);

		controller.onInit(host);

		assertEquals(1, host.fechamentos);
		assertFalse(estado.painelAcoesVisivel());
		controller.onDispose();
		estado.encerrar();
	}

	@Test
	void redirecionaParaTelaDoJogoQuandoConvidadoFicaProntoEOuAnfitriaoInicia() throws Exception {
		int porta = portaDisponivel();
		ConfiguracaoRede configuracao = new ConfiguracaoRede(porta, 2, 2, false, 2000, 10_000, 30_000);
		MermarEstadoJogo estadoAnfitriao = new MermarEstadoJogo(Catalogo.carregar(), configuracao,
				new BarramentoRede(Runnable::run));
		MermarEstadoJogo estadoConvidado = new MermarEstadoJogo(Catalogo.carregar(), configuracao,
				new BarramentoRede(Runnable::run));
		MermarSalaController anfitriao = new MermarSalaController(estadoAnfitriao);
		MermarSalaController convidado = new MermarSalaController(estadoConvidado);
		try {
			estadoAnfitriao.rede().hospedar("Sala Teste", "Ana", porta, false);
			estadoConvidado.rede().entrar("127.0.0.1", porta, "Beto");
			aguardar(() -> estadoAnfitriao.ultimoEstadoSala() != null
					&& estadoConvidado.ultimoEstadoSala() != null
					&& estadoAnfitriao.ultimoEstadoSala().getArray("participantes").map(a -> a.size()).orElse(0) == 2
					&& estadoConvidado.ultimoEstadoSala().getArray("participantes").map(a -> a.size()).orElse(0) == 2,
					3000);
			UiHostFake hostAnfitriao = new UiHostFake();
			UiHostFake hostConvidado = new UiHostFake();
			anfitriao.onInit(hostAnfitriao);
			convidado.onInit(hostConvidado);

			JButton prontoConvidado = botao(convidado.getPanel(), "Estou pronto");
			aguardar(prontoConvidado::isEnabled, 3000);
			prontoConvidado.doClick();
			aguardar(() -> hostConvidado.telasAbertas.stream().anyMatch(tela -> "mermar.jogo".equals(tela.id())), 3000);
			ScreenDefinition telaJogo = hostConvidado.telasAbertas.get(0);
			assertInstanceOf(MermarTelaController.class, telaJogo.create());

			JButton iniciar = botao(anfitriao.getPanel(), "Iniciar partida");
			aguardar(iniciar::isEnabled, 3000);
			assertTrue(hostAnfitriao.telasAbertas.isEmpty(), "anfitrião só deve ir para o jogo ao iniciar a partida");

			iniciar.doClick();
			aguardar(() -> hostAnfitriao.telasAbertas.stream().anyMatch(tela -> "mermar.jogo".equals(tela.id())), 3000);
		} finally {
			convidado.onDispose();
			anfitriao.onDispose();
			estadoConvidado.encerrar();
			estadoAnfitriao.encerrar();
		}
	}

	private static int portaDisponivel() throws IOException {
		try (ServerSocket socket = new ServerSocket(0)) {
			return socket.getLocalPort();
		}
	}

	private static void aguardar(BooleanSupplier condicao, long timeoutMs) {
		long prazo = System.nanoTime() + timeoutMs * 1_000_000L;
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

	private static boolean contem(Container raiz, Class<?> tipo) {
		for (Component componente : raiz.getComponents()) {
			if (tipo.isInstance(componente)) {
				return true;
			}
			if (componente instanceof Container container && contem(container, tipo)) {
				return true;
			}
		}
		return false;
	}

	private static boolean contemBotao(Container raiz, String texto) {
		for (Component componente : raiz.getComponents()) {
			if (componente instanceof JButton botao && texto.equals(botao.getText())) {
				return true;
			}
			if (componente instanceof Container container && contemBotao(container, texto)) {
				return true;
			}
		}
		return false;
	}

	private static boolean contemCheckBox(Container raiz, String texto) {
		for (Component componente : raiz.getComponents()) {
			if (componente instanceof JCheckBox caixa && texto.equals(caixa.getText())) {
				return true;
			}
			if (componente instanceof Container container && contemCheckBox(container, texto)) {
				return true;
			}
		}
		return false;
	}
}
