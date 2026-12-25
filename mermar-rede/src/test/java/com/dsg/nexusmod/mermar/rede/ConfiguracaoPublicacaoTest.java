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
		assertEquals("bore.pub", configuracao.servidorBore());
		assertEquals("", configuracao.segredo());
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
							mermar.rede.bore.servidor=meu.servidor
							mermar.rede.bore.segredo=segredo123
							mermar.rede.publicacao.timeoutMs=2500
							mermar.rede.bore.binario=/opt/bore
							""").getBytes(StandardCharsets.UTF_8));
				}
				return null;
			}
		};
		ConfiguracaoPublicacao configuracao = ConfiguracaoPublicacao.carregar(classLoader);
		assertFalse(configuracao.habilitada());
		assertEquals("meu.servidor", configuracao.servidorBore());
		assertEquals("segredo123", configuracao.segredo());
		assertEquals(2500L, configuracao.timeoutPublicacaoMs());
		assertEquals("/opt/bore", configuracao.caminhoBinario());
	}

	@Test
	void rejeitaValoresInvalidos() {
		assertThrows(IllegalArgumentException.class,
				() -> new ConfiguracaoPublicacao(true, "  ", "", 1000, ""));
		assertThrows(IllegalArgumentException.class,
				() -> new ConfiguracaoPublicacao(true, "bore.pub", "", 0, ""));
	}
}
