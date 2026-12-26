package com.dsg.nexusmod.network.provedor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.network.EnderecoPublico;

/**
 * Integração real com o zrok público. Fica desativado por padrão para não
 * quebrar CI offline nem exigir conta zrok; rode com
 * {@code mvn test -Dmermar.teste.zrok.real=true} em uma máquina com
 * {@code ~/.zrok2/environment.json} habilitado.
 */
class TunelPublicoRealTest {

	@Test
	void publicaEEncaminhaBytesPorWebSocketPeloZrokRealQuandoSolicitado() throws Exception {
		Assumptions.assumeTrue(Boolean.getBoolean("mermar.teste.zrok.real"),
				"Ative com -Dmermar.teste.zrok.real=true para testar o zrok público real");
		Path ambiente = Path.of(System.getProperty("user.home", "."), ".zrok2", "environment.json");
		Assumptions.assumeTrue(Files.isRegularFile(ambiente),
				"Requer ambiente zrok habilitado em ~/.zrok2/environment.json");
		ConfiguracaoPublicacao configuracao = new ConfiguracaoPublicacao(true, "", 30_000, "");
		try (ServerSocket local = new ServerSocket(0);
				TunelPublico tunel = new TunelPublico()) {
			Thread.ofVirtual().name("nexusmod-network-teste-eco").start(() -> {
				try (Socket conexao = local.accept()) {
					conexao.setSoTimeout(15_000);
					int dado = conexao.getInputStream().read();
					if (dado >= 0) {
						OutputStream saida = conexao.getOutputStream();
						saida.write(dado);
						saida.flush();
					}
				} catch (Exception ignored) {
				}
			});
			EnderecoPublico endereco = tunel.publicar(local.getLocalPort(), configuracao)
					.get(35, TimeUnit.SECONDS);
			assertTrue(endereco.internet());
			assertTrue(endereco.url().startsWith("https://"));

			try (TransporteConexao publico = TransporteConexao.abrir(endereco.url(), 443, 15_000)) {
				publico.definirTimeoutLeitura(15_000);
				publico.saida().write('M');
				publico.saida().flush();
				assertEquals('M', publico.entrada().read());
			}
		}
	}
}
