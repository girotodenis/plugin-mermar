package com.dsg.nexusmod.network.provedor;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Gateway WebSocket mínimo (RFC 6455) que faz ponte com o servidor TCP local
 * da partida. Cada conexão WebSocket abre uma conexão TCP em
 * {@code 127.0.0.1:<portaJogo>} e bombeia os bytes nos dois sentidos, sem
 * alterar o protocolo da partida.
 */
public final class GatewayWebSocket implements GatewayLocal {

	private static final Logger LOG = LoggerFactory.getLogger(GatewayWebSocket.class);
	private static final String GUID = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";
	private static final int MAX_QUADRO = 4 * 1024 * 1024;
	private static final int TIMEOUT_TCP_MS = 8000;

	private final int portaJogo;
	private final ServerSocket serverSocket;
	private final List<Socket> ativos = new ArrayList<>();
	private final Object lockAtivos = new Object();
	private volatile boolean parado;

	public GatewayWebSocket(int portaJogo) throws IOException {
		this.portaJogo = portaJogo;
		this.serverSocket = new ServerSocket();
		this.serverSocket.setReuseAddress(true);
		this.serverSocket.bind(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0));
		Thread.ofVirtual().name("nexusmod-network-gateway-aceite").start(this::lacoAceite);
	}

	@Override
	public int porta() {
		return serverSocket.getLocalPort();
	}

	private void lacoAceite() {
		while (!parado) {
			Socket cliente;
			try {
				cliente = serverSocket.accept();
			} catch (IOException e) {
				if (!parado) {
					LOG.debug("Gateway WebSocket encerrado: {}", e.getMessage());
				}
				return;
			}
			Thread.ofVirtual().name("nexusmod-network-gateway-conexao").start(() -> tratar(cliente));
		}
	}

	private void tratar(Socket cliente) {
		Socket jogo = null;
		registrar(cliente);
		try {
			cliente.setTcpNoDelay(true);
			InputStream entrada = new BufferedInputStream(cliente.getInputStream());
			OutputStream saida = new BufferedOutputStream(cliente.getOutputStream());
			Deque<String> linhas = lerCabecalho(entrada);
			if (linhas == null) {
				return;
			}
			String caminho = linhas.isEmpty() ? "" : linhas.peekFirst();
			String chave = null;
			String upgrade = "";
			for (String linha : linhas) {
				int doisPontos = linha.indexOf(':');
				if (doisPontos <= 0) {
					continue;
				}
				String nome = linha.substring(0, doisPontos).trim().toLowerCase(Locale.ROOT);
				String valor = linha.substring(doisPontos + 1).trim();
				if (nome.equals("sec-websocket-key")) {
					chave = valor;
				} else if (nome.equals("upgrade")) {
					upgrade = valor.toLowerCase(Locale.ROOT);
				}
			}
			if (chave == null || chave.isBlank() || !upgrade.contains("websocket")) {
				responderHttp(saida, "426 Upgrade Required", "Este endereço aceita apenas conexões WebSocket.");
				LOG.debug("Requisição HTTP não-WebSocket no gateway: {}", caminho);
				return;
			}
			jogo = new Socket();
			try {
				jogo.connect(new InetSocketAddress(InetAddress.getLoopbackAddress(), portaJogo), TIMEOUT_TCP_MS);
				jogo.setTcpNoDelay(true);
			} catch (IOException e) {
				responderHttp(saida, "502 Bad Gateway", "Servidor da partida indisponível.");
				return;
			}
			registrar(jogo);
			String resposta = "HTTP/1.1 101 Switching Protocols\r\n"
					+ "Upgrade: websocket\r\n"
					+ "Connection: Upgrade\r\n"
					+ "Sec-WebSocket-Accept: " + calcularAceite(chave) + "\r\n\r\n";
			synchronized (saida) {
				saida.write(resposta.getBytes(StandardCharsets.ISO_8859_1));
				saida.flush();
			}
			Object escrita = new Object();
			Socket clienteFinal = cliente;
			Socket jogoFinal = jogo;
			Thread.ofVirtual().name("nexusmod-network-gateway-ws-tcp").start(() -> {
				try {
					bombearWsParaTcp(entrada, jogoFinal.getOutputStream(), saida, escrita);
				} catch (IOException | RuntimeException e) {
					LOG.debug("Conexão WebSocket encerrada: {}", e.getMessage());
				} finally {
					encerrarPar(clienteFinal, jogoFinal);
				}
			});
			Thread.ofVirtual().name("nexusmod-network-gateway-tcp-ws").start(() -> {
				try {
					bombearTcpParaWs(jogoFinal.getInputStream(), saida, escrita);
				} catch (IOException | RuntimeException e) {
					LOG.debug("Conexão TCP encerrada: {}", e.getMessage());
				} finally {
					encerrarPar(clienteFinal, jogoFinal);
				}
			});
		} catch (IOException | RuntimeException e) {
			LOG.debug("Falha ao tratar conexão do gateway: {}", e.getMessage());
			fecharSilencioso(cliente);
			fecharSilencioso(jogo);
		}
	}

	private static Deque<String> lerCabecalho(InputStream entrada) throws IOException {
		Deque<String> linhas = new ArrayDeque<>();
		ByteArrayOutputStream linha = new ByteArrayOutputStream();
		int total = 0;
		while (total < 16 * 1024) {
			int b = entrada.read();
			if (b < 0) {
				throw new EOFException("Conexão encerrada antes do handshake HTTP");
			}
			total++;
			if (b == '\n') {
				String texto = linha.toString(StandardCharsets.ISO_8859_1);
				if (texto.endsWith("\r")) {
					texto = texto.substring(0, texto.length() - 1);
				}
				linha.reset();
				if (texto.isEmpty()) {
					if (linhas.isEmpty()) {
						continue;
					}
					return linhas;
				}
				linhas.add(texto);
			} else {
				linha.write(b);
			}
		}
		throw new IOException("Cabeçalho HTTP grande demais");
	}

	private static void responderHttp(OutputStream saida, String status, String corpo) throws IOException {
		byte[] dados = corpo.getBytes(StandardCharsets.UTF_8);
		String cabecalho = "HTTP/1.1 " + status + "\r\n"
				+ "Content-Type: text/plain; charset=utf-8\r\n"
				+ "Content-Length: " + dados.length + "\r\n"
				+ "Connection: close\r\n\r\n";
		synchronized (saida) {
			saida.write(cabecalho.getBytes(StandardCharsets.ISO_8859_1));
			saida.write(dados);
			saida.flush();
		}
	}

	private static void bombearWsParaTcp(InputStream entrada, OutputStream saidaJogo, OutputStream saidaWs,
			Object escrita) throws IOException {
		while (true) {
			int b0 = entrada.read();
			if (b0 < 0) {
				return;
			}
			int b1 = lerByte(entrada);
			int opcode = b0 & 0x0F;
			boolean mascarado = (b1 & 0x80) != 0;
			long tamanho = b1 & 0x7F;
			if (tamanho == 126) {
				byte[] ext = lerExato(entrada, 2);
				tamanho = ((ext[0] & 0xFF) << 8) | (ext[1] & 0xFF);
			} else if (tamanho == 127) {
				byte[] ext = lerExato(entrada, 8);
				tamanho = 0;
				for (byte valor : ext) {
					tamanho = (tamanho << 8) | (valor & 0xFF);
				}
			}
			if (tamanho < 0 || tamanho > MAX_QUADRO) {
				throw new IOException("Quadro WebSocket inválido ou grande demais: " + tamanho);
			}
			byte[] mascara = mascarado ? lerExato(entrada, 4) : null;
			byte[] carga = lerExato(entrada, (int) tamanho);
			if (mascara != null) {
				for (int i = 0; i < carga.length; i++) {
					carga[i] ^= mascara[i % 4];
				}
			}
			switch (opcode) {
			case 0x0:
			case 0x2:
				if (carga.length > 0) {
					saidaJogo.write(carga);
					saidaJogo.flush();
				}
				break;
			case 0x1:
				throw new IOException("Quadros de texto não são suportados pelo gateway");
			case 0x8:
				synchronized (escrita) {
					enviarQuadro(saidaWs, 0x8, new byte[0]);
				}
				return;
			case 0x9:
				synchronized (escrita) {
					enviarQuadro(saidaWs, 0xA, carga);
				}
				break;
			case 0xA:
				break;
			default:
				throw new IOException("Opcode WebSocket não suportado: " + opcode);
			}
		}
	}

	private static void bombearTcpParaWs(InputStream entradaJogo, OutputStream saidaWs, Object escrita)
			throws IOException {
		byte[] buffer = new byte[16 * 1024];
		int lidos;
		while ((lidos = entradaJogo.read(buffer)) >= 0) {
			if (lidos == 0) {
				continue;
			}
			byte[] carga = java.util.Arrays.copyOf(buffer, lidos);
			synchronized (escrita) {
				enviarQuadro(saidaWs, 0x2, carga);
			}
		}
		synchronized (escrita) {
			enviarQuadro(saidaWs, 0x8, new byte[0]);
		}
	}

	private static void enviarQuadro(OutputStream saida, int opcode, byte[] carga) throws IOException {
		saida.write(0x80 | (opcode & 0x0F));
		int tamanho = carga.length;
		if (tamanho <= 125) {
			saida.write(tamanho);
		} else if (tamanho <= 65535) {
			saida.write(126);
			saida.write((tamanho >> 8) & 0xFF);
			saida.write(tamanho & 0xFF);
		} else {
			saida.write(127);
			for (int i = 7; i >= 0; i--) {
				saida.write((int) (((long) tamanho >> (8 * i)) & 0xFF));
			}
		}
		if (tamanho > 0) {
			saida.write(carga);
		}
		saida.flush();
	}

	private static int lerByte(InputStream entrada) throws IOException {
		int b = entrada.read();
		if (b < 0) {
			throw new EOFException("Conexão WebSocket encerrada");
		}
		return b;
	}

	private static byte[] lerExato(InputStream entrada, int tamanho) throws IOException {
		byte[] dados = new byte[tamanho];
		int lidos = 0;
		while (lidos < tamanho) {
			int n = entrada.read(dados, lidos, tamanho - lidos);
			if (n < 0) {
				throw new EOFException("Quadro WebSocket truncado");
			}
			lidos += n;
		}
		return dados;
	}

	private static String calcularAceite(String chave) {
		try {
			MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
			byte[] digest = sha1.digest((chave.trim() + GUID).getBytes(StandardCharsets.ISO_8859_1));
			return Base64.getEncoder().encodeToString(digest);
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("SHA-1 indisponível", e);
		}
	}

	private void registrar(Socket socket) {
		synchronized (lockAtivos) {
			ativos.add(socket);
		}
	}

	private void encerrarPar(Socket a, Socket b) {
		synchronized (lockAtivos) {
			ativos.remove(a);
			ativos.remove(b);
		}
		fecharSilencioso(a);
		fecharSilencioso(b);
	}

	@Override
	public void parar() {
		parado = true;
		try {
			serverSocket.close();
		} catch (IOException ignored) {
		}
		List<Socket> copia;
		synchronized (lockAtivos) {
			copia = new ArrayList<>(ativos);
			ativos.clear();
		}
		for (Socket socket : copia) {
			fecharSilencioso(socket);
		}
	}

	private static void fecharSilencioso(Socket socket) {
		if (socket == null) {
			return;
		}
		try {
			socket.close();
		} catch (IOException ignored) {
		}
	}

	@Override
	public void close() {
		parar();
	}
}
