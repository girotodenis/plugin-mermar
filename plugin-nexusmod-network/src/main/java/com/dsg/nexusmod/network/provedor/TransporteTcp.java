package com.dsg.nexusmod.network.provedor;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;

/** Transporte TCP direto (rede local). */
final class TransporteTcp implements TransporteConexao {

	private final Socket socket;

	private TransporteTcp(Socket socket) {
		this.socket = socket;
	}

	static TransporteTcp abrir(String host, int porta, int timeoutMs) throws IOException {
		Socket socket = new Socket();
		try {
			socket.connect(new InetSocketAddress(host, porta), Math.max(1, timeoutMs));
			socket.setTcpNoDelay(true);
			socket.setSoTimeout(Math.max(1, timeoutMs));
			return new TransporteTcp(socket);
		} catch (IOException | RuntimeException e) {
			try {
				socket.close();
			} catch (IOException ignored) {
			}
			throw e;
		}
	}

	@Override
	public InputStream entrada() throws IOException {
		return socket.getInputStream();
	}

	@Override
	public OutputStream saida() throws IOException {
		return socket.getOutputStream();
	}

	@Override
	public void definirTimeoutLeitura(int timeoutMs) {
		try {
			socket.setSoTimeout(Math.max(0, timeoutMs));
		} catch (IOException ignored) {
		}
	}

	@Override
	public boolean aberto() {
		return !socket.isClosed();
	}

	@Override
	public void close() {
		try {
			socket.close();
		} catch (IOException ignored) {
		}
	}
}
