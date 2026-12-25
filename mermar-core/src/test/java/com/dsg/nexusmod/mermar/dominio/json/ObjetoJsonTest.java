package com.dsg.nexusmod.mermar.dominio.json;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class ObjetoJsonTest {

	@Test
	void copiaSeguraEImutabilidadePreservamConteudoAninhado() {
		List<String> origens = new ArrayList<>(List.of("A", "B"));
		ObjetoJson original = ObjetoJson.builder()
				.put("texto", "valor")
				.put("numero", new BigDecimal("12.50"))
				.put("sim", true)
				.put("nulo", (String) null)
				.putStrings("lista", origens)
				.put("objeto", ObjetoJson.builder().put("interno", "x").build())
				.build();
		origens.add("C");

		ObjetoJson copia = original.copia();
		assertEquals(original, copia);
		assertEquals(List.of("A", "B"), copia.getArray("lista").orElseThrow().values().stream()
				.map(valor -> ((TextoJson) valor).value()).toList());
		assertTrue(copia.get("nulo") instanceof NuloJson);
		assertTrue(copia.contains("nulo"), "chave nula explícita permanece presente");
		assertFalse(copia.contains("ausente"));

		Object java = copia.toJavaObject();
		assertTrue(java instanceof Map<?, ?>);
		@SuppressWarnings("unchecked")
		Map<String, Object> mapaJava = (Map<String, Object>) java;
		assertThrows(UnsupportedOperationException.class, () -> mapaJava.put("x", "y"));
		assertThrows(UnsupportedOperationException.class,
				() -> copia.getArray("lista").orElseThrow().values().clear());
		assertThrows(UnsupportedOperationException.class, () -> copia.keys().clear());
		assertTrue(copia.getObject("objeto").orElseThrow().copia() instanceof ObjetoJson);
	}

	@Test
	void validacaoEquivalenteParaChavesTiposEValoresAusentes() {
		ObjetoJson objeto = ObjetoJson.builder()
				.put("texto", "valor")
				.put("numero", BigDecimal.valueOf(7))
				.put("sim", false)
				.put("lista", ListaJson.of(new TextoJson("x"), null))
				.build();
		assertEquals("valor", objeto.getString("texto").orElseThrow());
		assertTrue(objeto.getString("numero").isEmpty(), "tipo divergente não é convertido");
		assertTrue(objeto.getObject("texto").isEmpty());
		assertEquals(0, objeto.getNumber("numero").orElseThrow().compareTo(BigDecimal.valueOf(7)));
		assertEquals(false, objeto.getBoolean("sim").orElseThrow());
		assertTrue(objeto.getBoolean("ausente").isEmpty());
		assertNull(objeto.get("ausente"));
		assertEquals(4, objeto.size());
		assertTrue(objeto.getArray("lista").orElseThrow().get(1) instanceof NuloJson);
		assertEquals(7, objeto.inteiro("numero", 0));
		assertEquals(3, objeto.inteiro("texto", 3));
		assertEquals("padrao", objeto.texto("ausente", "padrao"));

		assertThrows(IllegalArgumentException.class, () -> objeto.contains(null));
		assertThrows(IllegalArgumentException.class, () -> objeto.get(null));
		assertThrows(IllegalArgumentException.class, () -> ObjetoJson.builder().put(null, "x"));
		assertThrows(IllegalArgumentException.class,
				() -> ObjetoJson.builder().putStrings("x", null));
		assertThrows(IllegalArgumentException.class, () -> ListaJson.of((ValorJson[]) null));
		assertThrows(IllegalArgumentException.class, () -> ListaJson.ofStrings(null));
		assertThrows(IllegalArgumentException.class, () -> new TextoJson(null));
		assertThrows(IllegalArgumentException.class, () -> new NumeroJson(null));
		assertSame(ObjetoJson.empty(), ObjetoJson.builder().build());
		assertSame(ListaJson.empty(), ListaJson.of());
		assertSame(NuloJson.INSTANCE, NuloJson.INSTANCE);
	}
}
