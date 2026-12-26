package com.dsg.nexusmod.mermar.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class ConfiguracaoPublicacaoTest {

	@Test
	void carregaValoresPadraoDoRedeProperties() {
		ConfiguracaoPublicacao configuracao = ConfiguracaoPublicacao.carregar();
		assertTrue(configuracao.habilitada());
		assertEquals("", configuracao.token());
		assertEquals(15000L, configuracao.timeoutPublicacaoMs());
		assertEquals("", configuracao.caminhoBinario());
	}

	@Test
	void leValoresCustomizadosDoProperties() {
		ClassLoader classLoader = new ClassLoader(null) {
			@Override
			public InputStream getResourceAsStream(String name) {
				if ("mermar/rede.properties".equals(name)) {
					return new ByteArrayInputStream(("""
							mermar.rede.publicacao.habilitada=false
							mermar.rede.zrok.token=token123
							mermar.rede.publicacao.timeoutMs=2500
							mermar.rede.zrok.binario=/opt/zrok2
							""").getBytes(StandardCharsets.UTF_8));
				}
				return null;
			}
		};
		ConfiguracaoPublicacao configuracao = ConfiguracaoPublicacao.carregar(classLoader);
		assertFalse(configuracao.habilitada());
		assertEquals("token123", configuracao.token());
		assertEquals(2500L, configuracao.timeoutPublicacaoMs());
		assertEquals("/opt/zrok2", configuracao.caminhoBinario());
	}

	@Test
	void rejeitaValoresInvalidos() {
		assertThrows(IllegalArgumentException.class,
				() -> new ConfiguracaoPublicacao(true, "", 0, ""));
		assertEquals("novo", ConfiguracaoPublicacao.padrao().comToken("  novo  ").token());
	}
}
