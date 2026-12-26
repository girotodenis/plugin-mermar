package com.dsg.nexusmod.network.provedor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonBoolean;
import com.dsg.nexusmod.json.JsonNull;
import com.dsg.nexusmod.json.JsonNumber;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonString;
import com.dsg.nexusmod.json.JsonValue;

class JsonTextoTest {

	@Test
	void idaEVoltaPreservaObjetosArraysTextosENumeros() {
		JsonObject original = JsonObject.builder()
				.put("texto", "Ação \"marítima\"\nlinha\\barra\tfim")
				.put("inteiro", BigDecimal.valueOf(42))
				.put("negativo", new BigDecimal("-12.50"))
				.put("expoente", new BigDecimal("1E+3"))
				.put("verdadeiro", true)
				.put("falso", false)
				.put("nulo", (JsonValue) null)
				.put("array", JsonArray.of(new JsonString("um"), new JsonNumber(BigDecimal.valueOf(2)),
						new JsonBoolean(false), JsonNull.INSTANCE,
						JsonObject.builder().put("aninhado", "sim").build()))
				.build();

		String texto = JsonTexto.paraTexto(original);
		JsonValue lido = JsonTexto.ler(texto);

		assertEquals(original, lido);
	}

	@Test
	void aceitaEspacosEEscapesUnicode() {
		JsonObject objeto = JsonTexto.lerObjeto(" { \"nome\" : \"\\u0041\\u00e7\\u00e3o\" , \"valor\" : -0.5 } ");

		assertEquals("Ação", objeto.getString("nome").orElseThrow());
		assertEquals(0, new BigDecimal("-0.5").compareTo(objeto.getNumber("valor").orElseThrow()));
	}

	@Test
	void rejeitaJsonInvalido() {
		assertThrows(IllegalArgumentException.class, () -> JsonTexto.ler(""));
		assertThrows(IllegalArgumentException.class, () -> JsonTexto.ler("{\"a\":1,}"));
		assertThrows(IllegalArgumentException.class, () -> JsonTexto.ler("{\"a\":1} extra"));
		assertThrows(IllegalArgumentException.class, () -> JsonTexto.ler("{\"a\":1,\"a\":2}"));
		assertThrows(IllegalArgumentException.class, () -> JsonTexto.ler("{\"a\":01}"));
		assertThrows(IllegalArgumentException.class, () -> JsonTexto.ler("\"quebra\nlinha\""));
		assertThrows(IllegalArgumentException.class, () -> JsonTexto.ler("\"escape\\x\""));
		assertThrows(IllegalArgumentException.class, () -> JsonTexto.ler("[1,]"));
		assertThrows(IllegalArgumentException.class, () -> JsonTexto.ler("{\"a\":}"));
		assertThrows(IllegalArgumentException.class, () -> JsonTexto.ler("nao-e-json"));
	}

	@Test
	void rejeitaProfundidadeExcessiva() {
		String texto = "[".repeat(80) + "]".repeat(80);
		IllegalArgumentException erro = assertThrows(IllegalArgumentException.class, () -> JsonTexto.ler(texto));
		assertTrue(erro.getMessage().contains("profundidade"));
	}

	@Test
	void escreveTiposSimplesEEscapaControles() {
		assertEquals("\"a\\bb\"", JsonTexto.paraTexto(new JsonString("a" + (char) 8 + "b")));
		assertEquals("true", JsonTexto.paraTexto(new JsonBoolean(true)));
		assertEquals("null", JsonTexto.paraTexto(JsonNull.INSTANCE));
		assertEquals("0.10", JsonTexto.paraTexto(new JsonNumber(new BigDecimal("0.10"))));
		assertEquals("[1,\"x\",false]",
				JsonTexto.paraTexto(JsonArray.of(new JsonNumber(BigDecimal.ONE), new JsonString("x"),
						new JsonBoolean(false))));
		assertInstanceOf(JsonObject.class, JsonTexto.ler("{}"));
		List<String> textos = JsonTexto.lerObjeto("{\"lista\":[\"a\",\"b\"]}").getArray("lista").orElseThrow()
				.values().stream().map(valor -> ((JsonString) valor).value()).toList();
		assertEquals(List.of("a", "b"), textos);
	}
}
