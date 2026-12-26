package com.dsg.nexusmod.network.provedor;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.ByteBuffer;
import java.time.Duration;
import java.util.Locale;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Transporte WebSocket cliente (usado para entrar em salas publicadas pelo
 * zrok). Os bytes do protocolo da partida trafegam em quadros binários; o
 * handshake, o TLS e o proxy ficam a cargo do {@link HttpClient}.
 */
final class TransporteWebSocket implements TransporteConexao {

	private static final HttpClient CLIENTE = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(10))
			.build();
	private static final Object FIM = new Object();
	private static final long TIMEOUT_ENVIO_MS = 15_000;

	private final WebSocket webSocket;
	private final Ouvinte ouvinte;
	private final FluxoEntrada entrada;
	private final FluxoSaida saida;
	private volatile boolean fechado;

	private TransporteWebSocket(WebSocket webSocket, Ouvinte ouvinte) {
		this.webSocket = webSocket;
		this.ouvinte = ouvinte;
		this.entrada = new FluxoEntrada(ouvinte.fila);
		this.saida = new FluxoSaida(webSocket, ouvinte.escrita);
	}

	static TransporteWebSocket abrir(String host, int porta, int timeoutMs) throws IOException {
		URI uri = uriWebSocket(host, porta);
		int espera = Math.max(1, timeoutMs);
		Ouvinte ouvinte = new Ouvinte();
		WebSocket webSocket;
		try {
			webSocket = CLIENTE.newWebSocketBuilder()
					.connectTimeout(Duration.ofMillis(espera))
					.buildAsync(uri, ouvinte)
					.get(espera, TimeUnit.MILLISECONDS);
		} catch (TimeoutException e) {
			throw new IOException("Tempo esgotado ao conectar ao WebSocket " + uri, e);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IOException("Conexão WebSocket interrompida", e);
		} catch (ExecutionException e) {
			Throwable causa = e.getCause();
			throw new IOException("Falha ao conectar ao WebSocket " + uri + ": "
					+ (causa == null || causa.getMessage() == null ? "erro desconhecido" : causa.getMessage()), causa);
		}
		return new TransporteWebSocket(webSocket, ouvinte);
	}

	static URI uriWebSocket(String host, int porta) throws IOException {
		if (host == null || host.isBlank()) {
			throw new IOException("Endereço WebSocket é obrigatório");
		}
		String texto = host.trim();
		if (texto.regionMatches(true, 0, "https://", 0, 8)) {
			texto = "wss://" + texto.substring(8);
		} else if (texto.regionMatches(true, 0, "http://", 0, 7)) {
			texto = "ws://" + texto.substring(7);
		}
		URI uri;
		try {
			uri = new URI(texto);
		} catch (URISyntaxException e) {
			throw new IOException("Endereço WebSocket inválido: " + host, e);
		}
		String esquema = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
		if (!esquema.equals("ws") && !esquema.equals("wss")) {
			throw new IOException("Endereço WebSocket inválido: " + host);
		}
		if (uri.getHost() == null || uri.getHost().isBlank()) {
			throw new IOException("Endereço WebSocket inválido: " + host);
		}
		int portaFinal = uri.getPort() > 0 ? uri.getPort() : (esquema.equals("wss") ? 443 : 80);
		String caminho = uri.getRawPath();
		if (caminho == null || caminho.isEmpty()) {
			caminho = "/";
		}
		if (uri.getRawQuery() != null && !uri.getRawQuery().isEmpty()) {
			caminho = caminho + "?" + uri.getRawQuery();
		}
		return URI.create(esquema + "://" + uri.getHost() + ":" + portaFinal + caminho);
	}

	@Override
	public InputStream entrada() {
		return entrada;
	}

	@Override
	public OutputStream saida() {
		return saida;
	}

	@Override
	public void definirTimeoutLeitura(int timeoutMs) {
		entrada.definirTimeout(timeoutMs);
	}

	@Override
	public boolean aberto() {
		return !fechado && !ouvinte.encerrado;
	}

	@Override
	public void close() {
		if (fechado) {
			return;
		}
		fechado = true;
		entrada.encerrar();
		try {
			webSocket.abort();
		} catch (RuntimeException ignored) {
		}
	}

	private static final class Ouvinte implements WebSocket.Listener {

		private final LinkedBlockingQueue<Object> fila = new LinkedBlockingQueue<>();
		private final Object escrita = new Object();
		private volatile boolean encerrado;

		@Override
		public void onOpen(WebSocket webSocket) {
			webSocket.request(1);
		}

		@Override
		public CompletionStage<?> onBinary(WebSocket webSocket, ByteBuffer data, boolean last) {
			byte[] bytes = new byte[data.remaining()];
			data.get(bytes);
			if (bytes.length > 0) {
				fila.add(bytes);
			}
			webSocket.request(1);
			return null;
		}

		@Override
		public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
			webSocket.request(1);
			return null;
		}

		@Override
		public CompletionStage<?> onPing(WebSocket webSocket, ByteBuffer message) {
			byte[] bytes = new byte[message.remaining()];
			message.get(bytes);
			synchronized (escrita) {
				try {
					webSocket.sendPong(ByteBuffer.wrap(bytes));
				} catch (RuntimeException ignored) {
				}
			}
			webSocket.request(1);
			return null;
		}

		@Override
		public CompletionStage<?> onPong(WebSocket webSocket, ByteBuffer message) {
			webSocket.request(1);
			return null;
		}

		@Override
		public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
			encerrado = true;
			fila.add(FIM);
			return null;
		}

		@Override
		public void onError(WebSocket webSocket, Throwable error) {
			encerrado = true;
			fila.add(new IOException("Falha no WebSocket: "
					+ (error == null || error.getMessage() == null ? "erro desconhecido" : error.getMessage()), error));
		}
	}

	private static final class FluxoEntrada extends InputStream {

		private final LinkedBlockingQueue<Object> fila;
		private byte[] atual;
		private int posicao;
		private volatile int timeoutMs;
		private volatile IOException erro;

		private FluxoEntrada(LinkedBlockingQueue<Object> fila) {
			this.fila = fila;
		}

		private void definirTimeout(int timeoutMs) {
			this.timeoutMs = Math.max(0, timeoutMs);
		}

		private void encerrar() {
			fila.add(FIM);
		}

		@Override
		public int read() throws IOException {
			if (!preparar()) {
				return -1;
			}
			return atual[posicao++] & 0xFF;
		}

		@Override
		public int read(byte[] destino, int deslocamento, int tamanho) throws IOException {
			if (destino == null) {
				throw new NullPointerException();
			}
			if (deslocamento < 0 || tamanho < 0 || deslocamento + tamanho > destino.length) {
				throw new IndexOutOfBoundsException();
			}
			if (tamanho == 0) {
				return 0;
			}
			if (!preparar()) {
				return -1;
			}
			int copiar = Math.min(tamanho, atual.length - posicao);
			System.arraycopy(atual, posicao, destino, deslocamento, copiar);
			posicao += copiar;
			return copiar;
		}

		private boolean preparar() throws IOException {
			while (atual == null || posicao >= atual.length) {
				if (erro != null) {
					throw erro;
				}
				Object item;
				try {
					item = timeoutMs > 0 ? fila.poll(timeoutMs, TimeUnit.MILLISECONDS) : fila.take();
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					throw new IOException("Leitura do WebSocket interrompida", e);
				}
				if (item == null) {
					throw new IOException("Tempo limite de leitura do WebSocket esgotado");
				}
				if (item == FIM) {
					return false;
				}
				if (item instanceof IOException falha) {
					erro = falha;
					throw falha;
				}
				atual = (byte[]) item;
				posicao = 0;
			}
			return true;
		}
	}

	private static final class FluxoSaida extends OutputStream {

		private final WebSocket webSocket;
		private final Object escrita;
		private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();

		private FluxoSaida(WebSocket webSocket, Object escrita) {
			this.webSocket = webSocket;
			this.escrita = escrita;
		}

		@Override
		public void write(int b) {
			buffer.write(b);
		}

		@Override
		public void write(byte[] dados, int deslocamento, int tamanho) {
			buffer.write(dados, deslocamento, tamanho);
		}

		@Override
		public void flush() throws IOException {
			if (buffer.size() == 0) {
				return;
			}
			byte[] dados = buffer.toByteArray();
			buffer.reset();
			synchronized (escrita) {
				try {
					webSocket.sendBinary(ByteBuffer.wrap(dados), true)
							.get(TIMEOUT_ENVIO_MS, TimeUnit.MILLISECONDS);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					throw new IOException("Envio WebSocket interrompido", e);
				} catch (TimeoutException e) {
					throw new IOException("Tempo esgotado ao enviar pelo WebSocket", e);
				} catch (ExecutionException e) {
					Throwable causa = e.getCause();
					throw new IOException("Falha ao enviar pelo WebSocket: "
							+ (causa == null || causa.getMessage() == null ? "erro desconhecido" : causa.getMessage()),
							causa);
				}
			}
		}
	}
}
