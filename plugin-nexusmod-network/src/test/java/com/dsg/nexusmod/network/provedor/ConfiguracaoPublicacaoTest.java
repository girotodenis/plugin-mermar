package com.dsg.nexusmod.network.provedor;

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
	void carregaValoresPadraoDoPropertiesDoProvedor() {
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
				if ("nexusmod-network/rede.properties".equals(name)) {
					return new ByteArrayInputStream(("""
							nexusmod.network.publicacao.habilitada=false
							nexusmod.network.zrok.token=token123
							nexusmod.network.publicacao.timeoutMs=2500
							nexusmod.network.zrok.binario=/opt/zrok2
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
