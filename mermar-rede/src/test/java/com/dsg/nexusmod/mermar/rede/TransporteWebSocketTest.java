package com.dsg.nexusmod.mermar.rede;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;

class TransporteWebSocketTest {

	@Test
	void converteUrlsHttpParaWebSocketComPortaCorreta() throws IOException {
		assertEquals(URI.create("wss://abc.shares.zrok.io:443/"),
				TransporteWebSocket.uriWebSocket("https://abc.shares.zrok.io", 443));
		assertEquals(URI.create("ws://127.0.0.1:18080/"),
				TransporteWebSocket.uriWebSocket("http://127.0.0.1:18080", 0));
		assertEquals(URI.create("ws://127.0.0.1:18080/"),
				TransporteWebSocket.uriWebSocket("ws://127.0.0.1:18080", 443));
		assertEquals(URI.create("wss://host.exemplo:443/"),
				TransporteWebSocket.uriWebSocket("wss://host.exemplo", 444));
		assertTrue(TransporteConexao.ehUrlWebSocket("https://x.shares.zrok.io"));
		assertTrue(TransporteConexao.ehUrlWebSocket("WS://127.0.0.1:1"));
		assertFalse(TransporteConexao.ehUrlWebSocket("127.0.0.1"));
	}

	@Test
	void gatewayEncaminhaBytesEmQuadrosBinarios() throws Exception {
		try (ServerSocket eco = new ServerSocket(0);
				GatewayWebSocket gateway = new GatewayWebSocket(eco.getLocalPort())) {
			Thread.ofVirtual().name("mermar-teste-eco").start(() -> ecoLoop(eco));
			try (TransporteConexao cliente = TransporteConexao.abrir(
					"ws://127.0.0.1:" + gateway.porta(), 443, 3000)) {
				cliente.definirTimeoutLeitura(5000);
				byte[] pequeno = "Sala Mermar".getBytes(StandardCharsets.UTF_8);
				cliente.saida().write(pequeno);
				cliente.saida().flush();
				byte[] recebido = new byte[pequeno.length];
				int lidos = lerCompleto(cliente.entrada(), recebido);
				assertEquals(pequeno.length, lidos);
				assertArrayEquals(pequeno, recebido);

				byte[] grande = new byte[100_000];
				new Random(42).nextBytes(grande);
				cliente.saida().write(grande);
				cliente.saida().flush();
				byte[] devolvido = new byte[grande.length];
				int total = lerCompleto(cliente.entrada(), devolvido);
				assertEquals(grande.length, total);
				assertArrayEquals(grande, devolvido);
			}
		}
	}

	@Test
	void gatewayRejeitaHttpSemUpgrade() throws Exception {
		try (GatewayWebSocket gateway = new GatewayWebSocket(1)) {
			try (Socket socket = new Socket()) {
				socket.connect(new java.net.InetSocketAddress("127.0.0.1", gateway.porta()), 3000);
				socket.setSoTimeout(3000);
				socket.getOutputStream().write(
						"GET / HTTP/1.1\r\nHost: localhost\r\n\r\n".getBytes(StandardCharsets.ISO_8859_1));
				socket.getOutputStream().flush();
				String resposta = new String(socket.getInputStream().readNBytes(64), StandardCharsets.ISO_8859_1);
				assertTrue(resposta.startsWith("HTTP/1.1 426"), resposta);
			}
		}
	}

	@Test
	void convidadoEntraNoServidorDoAnfitriaoPeloGatewayWebSocket() throws Exception {
		ConfiguracaoRede configuracao = RedeFase14Fixture.configuracao();
		RedeFase14Fixture.Coletor hostBus = new RedeFase14Fixture.Coletor();
		RedeFase14Fixture.Coletor guestBus = new RedeFase14Fixture.Coletor();
		try (ServidorPartida servidor = new ServidorPartida("P-WS", "Sala WS", "Anfitriao", 0, configuracao,
				new BarramentoRede(Runnable::run), RedeFase14Fixture.catalogoTeste(),
				new RedeFase14Fixture.AleatoriedadeNeutra());
				GatewayWebSocket gateway = new GatewayWebSocket(servidor.portaLocal())) {
			servidor.iniciar();
			ClientePartida host = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, hostBus);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			BarramentoRede barramentoConvidado = new BarramentoRede(Runnable::run);
			barramentoConvidado.adicionarOuvinte(guestBus);
			ClientePartida convidado = new ClientePartida("ws://127.0.0.1:" + gateway.porta(), 443, configuracao,
					barramentoConvidado);
			try {
				convidado.conectar("Convidado");
				assertNotNull(convidado.idJogador());
				assertTrue(convidado.conectado());
				convidado.marcarPronto(true);
				String idConvidado = convidado.idJogador();
				hostBus.aguardarSala(sala -> participantes(sala) == 2 && pronto(sala, idConvidado), 5000);
				assertTrue(guestBus.aguardarEstado(BarramentoRede.EstadoConexao.CONECTADO, 3000));
			} finally {
				convidado.fechar();
				host.fechar();
			}
		}
	}

	private static int participantes(SalaSnapshot sala) {
		return sala.participantes().size();
	}

	private static boolean pronto(SalaSnapshot sala, String jogadorId) {
		SalaSnapshot.Participante participante = sala.participante(jogadorId);
		return participante != null && participante.pronto();
	}

	private static void ecoLoop(ServerSocket servidor) {
		try (Socket conexao = servidor.accept()) {
			InputStream entrada = conexao.getInputStream();
			OutputStream saida = conexao.getOutputStream();
			byte[] buffer = new byte[4096];
			int lidos;
			while ((lidos = entrada.read(buffer)) >= 0) {
				if (lidos == 0) {
					continue;
				}
				saida.write(buffer, 0, lidos);
				saida.flush();
			}
		} catch (IOException ignored) {
		}
	}

	private static int lerCompleto(InputStream entrada, byte[] destino) throws IOException {
		int total = 0;
		long prazo = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
		while (total < destino.length && System.nanoTime() < prazo) {
			int lidos = entrada.read(destino, total, destino.length - total);
			if (lidos < 0) {
				break;
			}
			total += lidos;
		}
		return total;
	}
}
