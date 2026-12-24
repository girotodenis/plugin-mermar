package com.dsg.nexusmod.mermar.rede;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonObject;

class ProtocoloTest {

	private static Envelope envelopeExemplo() {
		return new Envelope(TipoMensagem.COMANDO, "M-1", "J2", 7,
				JsonObject.builder().put("acao", "MOVER").put("zona", "Zona Ação").build());
	}

	@Test
	void enquadraComQuatroBytesBigEndianETextoUtf8() throws IOException {
		Envelope envelope = envelopeExemplo();
		byte[] quadros = Protocolo.enquadrar(envelope);
		int tamanho = ByteBuffer.wrap(quadros, 0, 4).getInt();

		assertEquals(quadros.length - 4, tamanho);
		String json = new String(quadros, 4, tamanho, StandardCharsets.UTF_8);
		assertTrue(json.contains("\"tipo\":\"COMANDO\""));
		assertTrue(json.contains("Zona Ação"));

		Envelope lido = Protocolo.ler(new ByteArrayInputStream(quadros));
		assertEquals(envelope, lido);
	}

	@Test
	void escreveELeVariasMensagensNaOrdemSemPerderDados() throws IOException {
		ByteArrayOutputStream saida = new ByteArrayOutputStream();
		Envelope primeiro = envelopeExemplo();
		Envelope segundo = Protocolo.ping("M-1", "J2", 123456L);
		Protocolo.escrever(saida, primeiro);
		Protocolo.escrever(saida, segundo);
		byte[] dados = saida.toByteArray();

		InputStream parcial = new InputStreamParcial(dados, 3);
		assertEquals(primeiro, Protocolo.ler(parcial));
		assertEquals(segundo, Protocolo.ler(parcial));
		assertThrows(EOFException.class, () -> Protocolo.ler(parcial));
	}

	@Test
	void rejeitaTamanhoZeroNegativoOuAcimaDoLimite() {
		assertThrows(ProtocoloException.class,
				() -> Protocolo.ler(new ByteArrayInputStream(ByteBuffer.allocate(4).putInt(0).array())));
		assertThrows(ProtocoloException.class,
				() -> Protocolo.ler(new ByteArrayInputStream(ByteBuffer.allocate(4).putInt(-1).array())));
		assertThrows(ProtocoloException.class, () -> Protocolo.ler(new ByteArrayInputStream(
				ByteBuffer.allocate(4).putInt(Protocolo.TAMANHO_MAXIMO_BYTES + 1).array())));
	}

	@Test
	void rejeitaCabecalhoECorpoTruncados() {
		assertThrows(ProtocoloException.class,
				() -> Protocolo.ler(new ByteArrayInputStream(new byte[] { 0, 0 })));
		byte[] truncado = ByteBuffer.allocate(8).putInt(10).putInt(0).array();
		assertThrows(ProtocoloException.class, () -> Protocolo.ler(new ByteArrayInputStream(truncado)));
	}

	@Test
	void rejeitaUtf8Invalido() {
		byte[] corpo = { '{', '"', 'a', '"', ':', '"', (byte) 0xC3, (byte) 0x28, '"', '}' };
		byte[] quadros = ByteBuffer.allocate(4 + corpo.length).putInt(corpo.length).put(corpo).array();

		ProtocoloException erro = assertThrows(ProtocoloException.class,
				() -> Protocolo.ler(new ByteArrayInputStream(quadros)));
		assertTrue(erro.getMessage().contains("UTF-8"));
	}

	@Test
	void rejeitaJsonOuEnvelopeInvalidos() {
		assertThrows(ProtocoloException.class, () -> lerTexto("nao-json"));
		assertThrows(ProtocoloException.class, () -> lerTexto("[]"));
		assertThrows(ProtocoloException.class, () -> lerTexto("{\"partida\":\"M-1\"}"));
		assertThrows(ProtocoloException.class, () -> lerTexto("{\"tipo\":\"DESCONHECIDO\"}"));
		assertThrows(ProtocoloException.class, () -> lerTexto("{\"tipo\":\"PING\",\"sequencia\":-1}"));
		assertThrows(ProtocoloException.class, () -> lerTexto("{\"tipo\":\"PING\",\"payload\":[]}"));
		assertThrows(ProtocoloException.class, () -> lerTexto("{\"tipo\":\"PING\",\"sequencia\":1.5}"));
	}

	@Test
	void envelopeSerializaCamposObrigatorios() {
		JsonObject json = envelopeExemplo().paraJson();
		assertEquals(java.util.Set.of("tipo", "partida", "jogador", "sequencia", "payload"), json.keys());
		assertEquals("COMANDO", json.getString("tipo").orElseThrow());
		assertEquals(0, BigDecimal.valueOf(7).compareTo(json.getNumber("sequencia").orElseThrow()));
		assertThrows(IllegalArgumentException.class,
				() -> new Envelope(TipoMensagem.PING, "M-1", "J1", -1, JsonObject.empty()));
	}

	private static void lerTexto(String texto) throws IOException {
		byte[] corpo = texto.getBytes(StandardCharsets.UTF_8);
		byte[] quadros = ByteBuffer.allocate(4 + corpo.length).putInt(corpo.length).put(corpo).array();
		Protocolo.ler(new ByteArrayInputStream(quadros));
	}

	private static final class InputStreamParcial extends InputStream {

		private final byte[] dados;
		private final int maximoPorLeitura;
		private int posicao;

		private InputStreamParcial(byte[] dados, int maximoPorLeitura) {
			this.dados = dados.clone();
			this.maximoPorLeitura = maximoPorLeitura;
		}

		@Override
		public int read() {
			return posicao >= dados.length ? -1 : dados[posicao++] & 0xFF;
		}

		@Override
		public int read(byte[] destino, int offset, int tamanho) {
			if (posicao >= dados.length) {
				return -1;
			}
			int quantidade = Math.min(Math.min(tamanho, maximoPorLeitura), dados.length - posicao);
			System.arraycopy(dados, posicao, destino, offset, quantidade);
			posicao += quantidade;
			return quantidade;
		}
	}
}
