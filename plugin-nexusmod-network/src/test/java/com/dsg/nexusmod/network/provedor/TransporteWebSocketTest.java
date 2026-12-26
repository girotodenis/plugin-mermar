package com.dsg.nexusmod.network.provedor;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Random;

import org.junit.jupiter.api.Test;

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
			Thread.ofVirtual().name("nexusmod-teste-eco").start(() -> ecoLoop(eco));
			try (TransporteConexao cliente = TransporteConexao.abrir(
					"ws://127.0.0.1:" + gateway.porta(), 443, 3000)) {
				cliente.definirTimeoutLeitura(5000);
				byte[] pequeno = "Sala NexusMod".getBytes(StandardCharsets.UTF_8);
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

	private static void ecoLoop(ServerSocket eco) {
		try (Socket cliente = eco.accept()) {
			InputStream entrada = cliente.getInputStream();
			var saida = cliente.getOutputStream();
			byte[] buffer = new byte[8192];
			int lidos;
			while ((lidos = entrada.read(buffer)) >= 0) {
				saida.write(buffer, 0, lidos);
				saida.flush();
			}
		} catch (IOException ignored) {
		}
	}

	private static int lerCompleto(InputStream entrada, byte[] destino) throws IOException {
		int total = 0;
		while (total < destino.length) {
			int lidos = entrada.read(destino, total, destino.length - total);
			if (lidos < 0) {
				break;
			}
			total += lidos;
		}
		return total;
	}
}
