package com.dsg.nexusmod.mermar.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

class ConviteSalaTest {

	@Test
	void formataEParseiaConviteComEnderecoESenha() {
		String texto = ConviteSala.formatar("bore.pub", 45678, "segredo");
		assertTrue(texto.contains("bore.pub:45678"));
		assertTrue(texto.contains("Senha: segredo"));

		ConviteSala.Convite convite = ConviteSala.parse(texto).orElseThrow();
		assertEquals("bore.pub", convite.host());
		assertEquals(45678, convite.porta());
		assertEquals("segredo", convite.senha());
		assertEquals(texto, convite.texto());
	}

	@Test
	void formataEParseiaConviteSemSenha() {
		String texto = ConviteSala.formatar(new EnderecoPublico("bore.pub", 12345), null);
		assertEquals("Sala Mermar\nEndereço: bore.pub:12345", texto);
		ConviteSala.Convite convite = ConviteSala.parse(texto).orElseThrow();
		assertEquals("bore.pub", convite.host());
		assertEquals(12345, convite.porta());
		assertNull(convite.senha());
	}

	@Test
	void aceitaEnderecoCruEIpv4() {
		ConviteSala.Convite cru = ConviteSala.parse("bore.pub:45678").orElseThrow();
		assertEquals("bore.pub", cru.host());
		assertEquals(45678, cru.porta());
		assertNull(cru.senha());

		ConviteSala.Convite local = ConviteSala.parse("192.168.0.10:45213\nSenha: abc123").orElseThrow();
		assertEquals("192.168.0.10", local.host());
		assertEquals(45213, local.porta());
		assertEquals("abc123", local.senha());
	}

	@Test
	void ignoraRotuloDeSenhaNumericaComoEndereco() {
		Optional<ConviteSala.Convite> convite = ConviteSala.parse(
				"Sala Mermar\nSenha:12345\nEndereço: bore.pub:45678");
		assertTrue(convite.isPresent());
		assertEquals("bore.pub", convite.get().host());
		assertEquals(45678, convite.get().porta());
		assertEquals("12345", convite.get().senha());
	}

	@Test
	void textoInvalidoRetornaVazio() {
		assertTrue(ConviteSala.parse(null).isEmpty());
		assertTrue(ConviteSala.parse("   ").isEmpty());
		assertTrue(ConviteSala.parse("sem endereço nenhum").isEmpty());
		assertTrue(ConviteSala.parse("bore.pub:99999").isEmpty());
		assertTrue(ConviteSala.parse("bore.pub:0").isEmpty());
	}
}
