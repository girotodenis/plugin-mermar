package com.dsg.nexusmod.mermar.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

/**
 * Integração real com bore.pub. Fica desativado por padrão para não quebrar
 * CI offline; rode com {@code mvn test -Dmermar.teste.bore.real=true}.
 */
class TunelPublicoRealTest {

	@Test
	void publicaEEncaminhaTcpPeloBoreRealQuandoSolicitado() throws Exception {
		Assumptions.assumeTrue(Boolean.getBoolean("mermar.teste.bore.real"),
				"Ative com -Dmermar.teste.bore.real=true para testar o bore.pub real");
		ConfiguracaoPublicacao configuracao = new ConfiguracaoPublicacao(true, "bore.pub", "", 30_000, "");
		try (ServerSocket local = new ServerSocket(0);
				TunelPublico tunel = new TunelPublico()) {
			Thread.ofVirtual().name("mermar-teste-eco").start(() -> {
				try (Socket conexao = local.accept()) {
					conexao.setSoTimeout(15_000);
					InputStream entrada = conexao.getInputStream();
					OutputStream saida = conexao.getOutputStream();
					int dado = entrada.read();
					if (dado >= 0) {
						saida.write(dado);
						saida.flush();
					}
				} catch (Exception ignored) {
				}
			});
			EnderecoPublico endereco = tunel.publicar(local.getLocalPort(), configuracao)
					.get(35, TimeUnit.SECONDS);
			assertNotNull(endereco);
			assertTrue(endereco.porta() > 0);
			assertEquals("bore.pub", endereco.host());

			try (Socket publico = new Socket()) {
				publico.connect(new InetSocketAddress(endereco.host(), endereco.porta()), 15_000);
				publico.setSoTimeout(15_000);
				publico.getOutputStream().write('M');
				publico.getOutputStream().flush();
				assertEquals('M', publico.getInputStream().read());
			}
		}
	}
}
