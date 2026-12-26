package com.dsg.nexusmod.network.provedor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.network.VersaoProtocolo;

class ProtocoloRedeTest {

	private static final VersaoProtocolo V1 = new VersaoProtocolo(1, 0);

	private static QuadroRede quadroExemplo() {
		return new QuadroRede("mermar", V1, TipoQuadro.MENSAGEM, "S1", "J2", 7, "COMANDO",
				"{\"acao\":\"MOVER\",\"zona\":\"Zona Ação\"}");
	}

	@Test
	void enquadraComQuatroBytesBigEndianETextoUtf8() throws IOException {
		QuadroRede quadro = quadroExemplo();
		byte[] bytes = ProtocoloRede.enquadrar(quadro);
		int tamanho = ByteBuffer.wrap(bytes, 0, 4).getInt();
		assertEquals(bytes.length - 4, tamanho);
		String json = new String(bytes, 4, tamanho, StandardCharsets.UTF_8);
		assertTrue(json.contains("\"tipo\":\"MENSAGEM\""));
		assertTrue(json.contains("Zona Ação"));
		assertTrue(json.contains("\"mensagemTipo\":\"COMANDO\""));
		assertEquals(quadro, ProtocoloRede.ler(new ByteArrayInputStream(bytes)));
	}

	@Test
	void leVariosQuadrosNaOrdem() throws IOException {
		ByteArrayOutputStream saida = new ByteArrayOutputStream();
		QuadroRede primeiro = quadroExemplo();
		QuadroRede segundo = new QuadroRede("mermar", V1, TipoQuadro.PING, "S1", "J1", 0, "",
				"{\"enviadoEm\":1}");
		saida.write(ProtocoloRede.enquadrar(primeiro));
		saida.write(ProtocoloRede.enquadrar(segundo));
		InputStream parcial = new InputStreamParcial(saida.toByteArray(), 3);
		assertEquals(primeiro, ProtocoloRede.ler(parcial));
		assertEquals(segundo, ProtocoloRede.ler(parcial));
	}

	@Test
	void rejeitaTamanhoInvalidoOuTruncado() {
		assertThrows(ProtocoloException.class,
				() -> ProtocoloRede.ler(new ByteArrayInputStream(ByteBuffer.allocate(4).putInt(0).array())));
		assertThrows(ProtocoloException.class,
				() -> ProtocoloRede.ler(new ByteArrayInputStream(ByteBuffer.allocate(4).putInt(-1).array())));
		assertThrows(ProtocoloException.class, () -> ProtocoloRede.ler(new ByteArrayInputStream(
				ByteBuffer.allocate(4).putInt(ProtocoloRede.TAMANHO_MAXIMO_BYTES + 1).array())));
		assertThrows(ProtocoloException.class,
				() -> ProtocoloRede.ler(new ByteArrayInputStream(new byte[] { 0, 0 })));
	}

	@Test
	void rejeitaUtf8InvalidoEJsonOuQuadroInvalidos() {
		byte[] corpo = { '{', '"', 'a', '"', ':', '"', (byte) 0xC3, (byte) 0x28, '"', '}' };
		byte[] bytes = ByteBuffer.allocate(4 + corpo.length).putInt(corpo.length).put(corpo).array();
		ProtocoloException utf8 = assertThrows(ProtocoloException.class,
				() -> ProtocoloRede.ler(new ByteArrayInputStream(bytes)));
		assertTrue(utf8.getMessage().contains("UTF-8"));

		assertThrows(ProtocoloException.class, () -> lerTexto("nao-json"));
		assertThrows(ProtocoloException.class, () -> lerTexto("[]"));
		assertThrows(ProtocoloException.class, () -> lerTexto("{\"jogo\":\"x\"}"));
		assertThrows(ProtocoloException.class, () -> lerTexto("{\"tipo\":\"DESCONHECIDO\",\"versao\":\"1.0\"}"));
		assertThrows(ProtocoloException.class,
				() -> lerTexto("{\"tipo\":\"PING\",\"versao\":\"1.0\",\"sequencia\":-1}"));
		assertThrows(ProtocoloException.class,
				() -> lerTexto("{\"tipo\":\"PING\",\"versao\":\"9\",\"sequencia\":1}"));
	}

	@Test
	void quadroSerializaCamposObrigatoriosEValidaPayloadJson() {
		JsonObject json = quadroExemplo().paraJson();
		assertEquals(Set.of("jogo", "versao", "tipo", "sala", "jogador", "sequencia", "mensagemTipo", "payload"),
				json.keys());
		assertEquals(0, BigDecimal.valueOf(7).compareTo(json.getNumber("sequencia").orElseThrow()));
		assertEquals("MOVER", quadroExemplo().payloadJson().getString("acao").orElseThrow());
		assertThrows(IllegalArgumentException.class,
				() -> new QuadroRede("jogo", V1, TipoQuadro.MENSAGEM, "S1", "J1", -1, "T", "{}"));
		assertThrows(IllegalArgumentException.class,
				() -> new QuadroRede("jogo", V1, TipoQuadro.MENSAGEM, "S1", "J1", 0, "T", "nao-json")
						.payloadJson());
	}

	private static void lerTexto(String texto) throws IOException {
		byte[] corpo = texto.getBytes(StandardCharsets.UTF_8);
		byte[] bytes = ByteBuffer.allocate(4 + corpo.length).putInt(corpo.length).put(corpo).array();
		ProtocoloRede.ler(new ByteArrayInputStream(bytes));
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
