package com.dsg.nexusmod.mermar.rede;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonValue;

/**
 * Enquadramento binário do protocolo: cada mensagem é um texto JSON em UTF-8
 * precedido por um inteiro de 4 bytes big-endian com o tamanho do corpo.
 */
public final class Protocolo {

	public static final int TAMANHO_MAXIMO_BYTES = 1_048_576;
	private static final int BYTES_CABECALHO = 4;

	private Protocolo() {
	}

	public static byte[] enquadrar(Envelope envelope) {
		Objects.requireNonNull(envelope, "envelope é obrigatório");
		byte[] corpo = JsonTexto.paraTexto(envelope.paraJson()).getBytes(StandardCharsets.UTF_8);
		if (corpo.length == 0 || corpo.length > TAMANHO_MAXIMO_BYTES) {
			throw new IllegalArgumentException("Tamanho de mensagem inválido: " + corpo.length);
		}
		ByteBuffer buffer = ByteBuffer.allocate(BYTES_CABECALHO + corpo.length);
		buffer.putInt(corpo.length);
		buffer.put(corpo);
		return buffer.array();
	}

	public static void escrever(OutputStream saida, Envelope envelope) throws IOException {
		Objects.requireNonNull(saida, "saída é obrigatória");
		byte[] quadros = enquadrar(envelope);
		saida.write(quadros);
		saida.flush();
	}

	/**
	 * Lê a próxima mensagem completa.
	 *
	 * @throws EOFException       quando o fluxo termina de forma limpa entre mensagens
	 * @throws ProtocoloException quando o cabeçalho, o corpo, o UTF-8 ou o JSON são inválidos
	 */
	public static Envelope ler(InputStream entrada) throws IOException {
		Objects.requireNonNull(entrada, "entrada é obrigatória");
		byte[] cabecalho = lerExato(entrada, BYTES_CABECALHO, true);
		if (cabecalho == null) {
			throw new EOFException("Fim de fluxo entre mensagens");
		}
		int tamanho = ByteBuffer.wrap(cabecalho).getInt();
		if (tamanho <= 0 || tamanho > TAMANHO_MAXIMO_BYTES) {
			throw new ProtocoloException("Tamanho de mensagem inválido: " + tamanho);
		}
		byte[] corpo = lerExato(entrada, tamanho, false);
		String texto = decodificarUtf8(corpo);
		JsonValue valor;
		try {
			valor = JsonTexto.ler(texto);
		} catch (RuntimeException e) {
			throw new ProtocoloException("JSON inválido: " + e.getMessage(), e);
		}
		if (!(valor instanceof JsonObject objeto)) {
			throw new ProtocoloException("Envelope deve ser um objeto JSON");
		}
		try {
			return Envelope.deJson(objeto);
		} catch (RuntimeException e) {
			throw new ProtocoloException("Envelope inválido: " + e.getMessage(), e);
		}
	}

	private static byte[] lerExato(InputStream entrada, int tamanho, boolean permitirFimLimpo) throws IOException {
		byte[] dados = new byte[tamanho];
		int lidos = 0;
		while (lidos < tamanho) {
			int n = entrada.read(dados, lidos, tamanho - lidos);
			if (n < 0) {
				if (lidos == 0 && permitirFimLimpo) {
					return null;
				}
				throw new ProtocoloException("Fluxo truncado: esperados " + tamanho + " bytes, recebidos " + lidos);
			}
			lidos += n;
		}
		return dados;
	}

	private static String decodificarUtf8(byte[] corpo) throws ProtocoloException {
		CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
				.onMalformedInput(CodingErrorAction.REPORT)
				.onUnmappableCharacter(CodingErrorAction.REPORT);
		try {
			return decoder.decode(ByteBuffer.wrap(corpo)).toString();
		} catch (CharacterCodingException e) {
			throw new ProtocoloException("Mensagem não está em UTF-8 válido", e);
		}
	}

	public static Envelope ping(String partida, String jogador, long enviadoEmMs) {
		return new Envelope(TipoMensagem.PING, partida, jogador, 0,
				JsonObject.builder().put("enviadoEm", java.math.BigDecimal.valueOf(enviadoEmMs)).build());
	}

	public static Envelope pong(String partida, String jogador, long enviadoEmMs) {
		return new Envelope(TipoMensagem.PONG, partida, jogador, 0,
				JsonObject.builder().put("enviadoEm", java.math.BigDecimal.valueOf(enviadoEmMs)).build());
	}
}
