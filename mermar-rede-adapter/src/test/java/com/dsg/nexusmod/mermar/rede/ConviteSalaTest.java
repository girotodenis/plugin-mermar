package com.dsg.nexusmod.mermar.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.network.EnderecoPublico;

class ConviteSalaTest {

	@Test
	void formataEParseiaConviteComEnderecoESenha() {
		String texto = ConviteSala.formatar("exemplo.com", 45678, "segredo");
		assertTrue(texto.contains("exemplo.com:45678"));
		assertTrue(texto.contains("Senha: segredo"));

		ConviteSala.Convite convite = ConviteSala.parse(texto).orElseThrow();
		assertEquals("exemplo.com", convite.host());
		assertEquals(45678, convite.porta());
		assertEquals("segredo", convite.senha());
		assertEquals(texto, convite.texto());
	}

	@Test
	void formataEParseiaConviteSemSenha() {
		String texto = ConviteSala.formatar(new EnderecoPublico("exemplo.com", 12345), null);
		assertEquals("Sala Mermar\nEndereço: exemplo.com:12345", texto);
		ConviteSala.Convite convite = ConviteSala.parse(texto).orElseThrow();
		assertEquals("exemplo.com", convite.host());
		assertEquals(12345, convite.porta());
		assertNull(convite.senha());
	}

	@Test
	void aceitaEnderecoCruEIpv4() {
		ConviteSala.Convite cru = ConviteSala.parse("exemplo.com:45678").orElseThrow();
		assertEquals("exemplo.com", cru.host());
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
				"Sala Mermar\nSenha:12345\nEndereço: exemplo.com:45678");
		assertTrue(convite.isPresent());
		assertEquals("exemplo.com", convite.get().host());
		assertEquals(45678, convite.get().porta());
		assertEquals("12345", convite.get().senha());
	}

	@Test
	void formataEParseiaConviteComUrlPublicaZrok() {
		EnderecoPublico endereco = EnderecoPublico.deUrl("https://abc.shares.zrok.io");
		String texto = ConviteSala.formatar(endereco, "segredo");
		assertEquals("Sala Mermar\nEndereço: https://abc.shares.zrok.io\nSenha: segredo", texto);

		ConviteSala.Convite convite = ConviteSala.parse(texto).orElseThrow();
		assertTrue(convite.internet());
		assertEquals("https://abc.shares.zrok.io", convite.url());
		assertEquals("abc.shares.zrok.io", convite.host());
		assertEquals(443, convite.porta());
		assertEquals("segredo", convite.senha());
		assertEquals(texto, convite.texto());

		ConviteSala.Convite cru = ConviteSala.parse("wss://abc.shares.zrok.io:8443").orElseThrow();
		assertTrue(cru.internet());
		assertEquals("abc.shares.zrok.io", cru.host());
		assertEquals(8443, cru.porta());
		assertEquals("wss://abc.shares.zrok.io:8443", cru.url());
	}

	@Test
	void enderecoPublicoDeUrlValida() {
		EnderecoPublico endereco = EnderecoPublico.deUrl("https://abc.shares.zrok.io");
		assertTrue(endereco.internet());
		assertEquals("abc.shares.zrok.io", endereco.host());
		assertEquals(443, endereco.porta());
		assertEquals("https://abc.shares.zrok.io", endereco.texto());

		EnderecoPublico local = new EnderecoPublico("192.168.0.10", 45213);
		assertTrue(!local.internet());
		assertEquals("192.168.0.10:45213", local.texto());
	}

	@Test
	void textoInvalidoRetornaVazio() {
		assertTrue(ConviteSala.parse(null).isEmpty());
		assertTrue(ConviteSala.parse("   ").isEmpty());
		assertTrue(ConviteSala.parse("sem endereço nenhum").isEmpty());
		assertTrue(ConviteSala.parse("exemplo.com:99999").isEmpty());
		assertTrue(ConviteSala.parse("exemplo.com:0").isEmpty());
	}
}
