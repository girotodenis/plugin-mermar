package com.dsg.nexusmod.network.provedor;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Canal de mensagens sobre um transporte de bytes (socket TCP ou WebSocket). A
 * escrita é sincronizada por conexão para que pings e respostas não intercalem
 * bytes no mesmo quadro.
 */
final class CanalMensagens implements AutoCloseable {

	private final InputStream entrada;
	private final OutputStream saida;
	private final Runnable aoFechar;
	private final Object escritaLock = new Object();
	private final AtomicBoolean fechado = new AtomicBoolean();

	CanalMensagens(InputStream entrada, OutputStream saida, Runnable aoFechar) {
		this.entrada = Objects.requireNonNull(entrada, "entrada é obrigatória");
		this.saida = Objects.requireNonNull(saida, "saída é obrigatória");
		this.aoFechar = aoFechar == null ? () -> {
		} : aoFechar;
	}

	void enviar(QuadroRede quadro) throws IOException {
		byte[] quadros = ProtocoloRede.enquadrar(quadro);
		synchronized (escritaLock) {
			if (fechado.get()) {
				throw new IOException("Canal já fechado");
			}
			saida.write(quadros);
			saida.flush();
		}
	}

	QuadroRede receber() throws IOException {
		return ProtocoloRede.ler(entrada);
	}

	@Override
	public void close() {
		if (fechado.compareAndSet(false, true)) {
			aoFechar.run();
		}
	}
}
