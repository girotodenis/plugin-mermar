package com.dsg.nexusmod.network.provedor;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Locale;

/**
 * Transporte de bytes do cliente para o anfitrião: socket TCP direto (rede
 * local ou endereço {@code host:porta}) ou WebSocket (URL pública do zrok).
 */
interface TransporteConexao extends AutoCloseable {

	InputStream entrada() throws IOException;

	OutputStream saida() throws IOException;

	void definirTimeoutLeitura(int timeoutMs);

	boolean aberto();

	@Override
	void close();

	static TransporteConexao abrir(String host, int porta, int timeoutMs) throws IOException {
		if (ehUrlWebSocket(host)) {
			return TransporteWebSocket.abrir(host, porta, timeoutMs);
		}
		return TransporteTcp.abrir(host, porta, timeoutMs);
	}

	static boolean ehUrlWebSocket(String host) {
		if (host == null) {
			return false;
		}
		String normalizado = host.trim().toLowerCase(Locale.ROOT);
		return normalizado.startsWith("ws://") || normalizado.startsWith("wss://")
				|| normalizado.startsWith("http://") || normalizado.startsWith("https://");
	}
}
