package com.dsg.nexusmod.mermar.rede;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Canal de mensagens sobre um {@link Socket}. A escrita é sincronizada por
 * conexão para que pings e respostas não intercalem bytes no mesmo quadro.
 */
final class CanalMensagens implements AutoCloseable {

	private final Socket socket;
	private final InputStream entrada;
	private final OutputStream saida;
	private final Object escritaLock = new Object();
	private final AtomicBoolean fechado = new AtomicBoolean();

	CanalMensagens(Socket socket) throws IOException {
		this.socket = Objects.requireNonNull(socket, "socket é obrigatório");
		this.socket.setTcpNoDelay(true);
		this.entrada = socket.getInputStream();
		this.saida = socket.getOutputStream();
	}

	void enviar(Envelope envelope) throws IOException {
		byte[] quadros = Protocolo.enquadrar(envelope);
		synchronized (escritaLock) {
			if (fechado.get()) {
				throw new IOException("Canal já fechado");
			}
			saida.write(quadros);
			saida.flush();
		}
	}

	Envelope receber() throws IOException {
		return Protocolo.ler(entrada);
	}

	Socket socket() {
		return socket;
	}

	@Override
	public void close() {
		if (fechado.compareAndSet(false, true)) {
			try {
				socket.close();
			} catch (IOException ignored) {
			}
		}
	}
}
