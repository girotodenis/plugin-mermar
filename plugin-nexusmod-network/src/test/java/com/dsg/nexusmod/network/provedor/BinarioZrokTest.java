package com.dsg.nexusmod.network.provedor;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BinarioZrokTest {

	@TempDir
	Path tempDir;

	private static final byte[] FIXTURE = "#!/bin/sh\necho zrok-fake\n".getBytes(StandardCharsets.UTF_8);

	@Test
	void plataformaSuportadaApenasLinuxX8664() {
		assertTrue(BinarioZrok.plataformaEmbutidaSuportada("Linux", "amd64"));
		assertTrue(BinarioZrok.plataformaEmbutidaSuportada("Linux", "x86_64"));
		assertTrue(BinarioZrok.plataformaEmbutidaSuportada("linux", "X64"));
		assertFalse(BinarioZrok.plataformaEmbutidaSuportada("Windows 11", "amd64"));
		assertFalse(BinarioZrok.plataformaEmbutidaSuportada("Mac OS X", "x86_64"));
		assertFalse(BinarioZrok.plataformaEmbutidaSuportada("Linux", "aarch64"));
		assertFalse(BinarioZrok.plataformaEmbutidaSuportada(null, "amd64"));
	}

	@Test
	void binarioEmbarcadoConfereComSha256SumsDoClasspath() throws IOException {
		ClassLoader classLoader = BinarioZrokTest.class.getClassLoader();
		byte[] binario;
		try (InputStream entrada = classLoader.getResourceAsStream(BinarioZrok.RECURSO_BINARIO)) {
			assertTrue(entrada != null, "binário embutido deve estar no classpath");
			binario = entrada.readAllBytes();
		}
		String hashEsperado;
		try (InputStream sums = classLoader.getResourceAsStream(BinarioZrok.RECURSO_SHA256SUMS)) {
			assertTrue(sums != null, "SHA256SUMS deve estar no classpath");
			hashEsperado = BinarioZrok.lerHashEsperado(sums, BinarioZrok.NOME_ARQUIVO);
		}
		assertEquals(hashEsperado, BinarioZrok.sha256(binario));
	}

	@Test
	void extraiRecursoDoClasspathParaCacheEConferePermissao() throws IOException {
		Path cache = tempDir.resolve("cache");
		Path binario = BinarioZrok.extrairOuCachear(BinarioZrokTest.class.getClassLoader(), cache,
				"fixture-zrok/zrok-fake", "fixture-zrok/SHA256SUMS", "zrok-fake", "zrok2");

		assertEquals(cache.resolve("zrok2"), binario);
		assertTrue(Files.isRegularFile(binario));
		assertTrue(Files.isExecutable(binario));
		assertArrayEquals(FIXTURE, Files.readAllBytes(binario));
		if (Files.getFileAttributeView(cache, java.nio.file.attribute.PosixFileAttributeView.class) != null) {
			Set<PosixFilePermission> permissoes = Files.getPosixFilePermissions(binario);
			assertTrue(permissoes.contains(PosixFilePermission.OWNER_READ));
			assertTrue(permissoes.contains(PosixFilePermission.OWNER_WRITE));
			assertTrue(permissoes.contains(PosixFilePermission.OWNER_EXECUTE));
			assertFalse(permissoes.contains(PosixFilePermission.GROUP_READ));
			assertFalse(permissoes.contains(PosixFilePermission.OTHERS_READ));
		}
	}

	@Test
	void reutilizaCacheValidoEReextraiQuandoCorrompido() throws IOException {
		Path cache = tempDir.resolve("cache");
		ClassLoader classLoader = BinarioZrokTest.class.getClassLoader();
		Path binario = BinarioZrok.extrairOuCachear(classLoader, cache, "fixture-zrok/zrok-fake",
				"fixture-zrok/SHA256SUMS", "zrok-fake", "zrok2");
		long marca = 1_000_000_000_000L;
		Files.setLastModifiedTime(binario, FileTime.fromMillis(marca));
		Path reutilizado = BinarioZrok.extrairOuCachear(classLoader, cache, "fixture-zrok/zrok-fake",
				"fixture-zrok/SHA256SUMS", "zrok-fake", "zrok2");
		assertEquals(marca, Files.getLastModifiedTime(reutilizado).toMillis(),
				"cache válido deve ser reaproveitado sem reextrair");

		Files.writeString(binario, "corrompido");
		Path reextraido = BinarioZrok.extrairOuCachear(classLoader, cache, "fixture-zrok/zrok-fake",
				"fixture-zrok/SHA256SUMS", "zrok-fake", "zrok2");
		assertArrayEquals(FIXTURE, Files.readAllBytes(reextraido));
		assertTrue(Files.isExecutable(reextraido));
	}

	@Test
	void checksumDivergenteFalhaSemDeixarBinarioCorrompido() {
		ClassLoader classLoader = new ClassLoader(null) {
			@Override
			public InputStream getResourceAsStream(String name) {
				if (name.equals("fixture/sums")) {
					return new ByteArrayInputStream(("0".repeat(64) + "  zrok-fake\n")
							.getBytes(StandardCharsets.UTF_8));
				}
				if (name.equals("fixture/zrok2")) {
					return new ByteArrayInputStream(FIXTURE);
				}
				return null;
			}
		};
		IOException erro = assertThrows(IOException.class, () -> BinarioZrok.extrairOuCachear(classLoader,
				tempDir.resolve("cache"), "fixture/zrok2", "fixture/sums", "zrok-fake", "zrok2"));
		assertTrue(erro.getMessage().contains("Checksum"));
		assertFalse(Files.exists(tempDir.resolve("cache").resolve("zrok2")));
	}

	@Test
	void recursosAusentesFalhamComMensagemClara() {
		ClassLoader vazio = new ClassLoader(null) {
			@Override
			public InputStream getResourceAsStream(String name) {
				return null;
			}
		};
		IOException semSums = assertThrows(IOException.class, () -> BinarioZrok.extrairOuCachear(vazio,
				tempDir.resolve("cache"), "fixture/zrok2", "fixture/sums", "zrok-fake", "zrok2"));
		assertTrue(semSums.getMessage().contains("checksum"));

		ClassLoader semBinario = new ClassLoader(null) {
			@Override
			public InputStream getResourceAsStream(String name) {
				if (name.equals("fixture/sums")) {
					return new ByteArrayInputStream((BinarioZrok.sha256(FIXTURE) + "  zrok-fake\n")
							.getBytes(StandardCharsets.UTF_8));
				}
				return null;
			}
		};
		IOException erro = assertThrows(IOException.class, () -> BinarioZrok.extrairOuCachear(semBinario,
				tempDir.resolve("cache"), "fixture/zrok2", "fixture/sums", "zrok-fake", "zrok2"));
		assertTrue(erro.getMessage().contains("Binário embutido"));
	}

	@Test
	void escolheCacheNoXdgDepoisEmLocalShareEDepoisEmTmp() throws IOException {
		String xdg = tempDir.resolve("xdg").toString();
		String home = tempDir.resolve("home").toString();
		String tmp = tempDir.resolve("tmp").toString();
		assertEquals(Path.of(xdg).resolve("nexusmod-network").resolve("zrok").resolve(BinarioZrok.VERSAO),
				BinarioZrok.escolherDiretorioCache(xdg, home, tmp));

		Path bloqueado = Files.writeString(tempDir.resolve("arquivo"), "nao e diretorio");
		Path escolhido = BinarioZrok.escolherDiretorioCache(bloqueado.toString(), bloqueado.toString(), tmp);
		assertEquals(Path.of(tmp).resolve("nexusmod-network-zrok").resolve(BinarioZrok.VERSAO), escolhido);

		Path somenteHome = BinarioZrok.escolherDiretorioCache(null, home, tmp);
		assertEquals(Path.of(home).resolve(".cache").resolve("nexusmod-network").resolve("zrok").resolve(BinarioZrok.VERSAO),
				somenteHome);
	}

	@Test
	void caminhoConfiguradoTemPrioridadeEMissingFalha() throws IOException {
		Path customizado = Files.writeString(tempDir.resolve("meu-zrok"), "conteudo");
		ConfiguracaoPublicacao configuracao = new ConfiguracaoPublicacao(true, "",
				1000, customizado.toString());
		Path resolvido = BinarioZrok.resolverExecutavel(configuracao, BinarioZrokTest.class.getClassLoader(),
				"Windows 11", "amd64", "", null, null, null);
		assertEquals(customizado, resolvido);
		assertTrue(Files.isExecutable(resolvido));

		ConfiguracaoPublicacao ausente = new ConfiguracaoPublicacao(true, "",
				1000, tempDir.resolve("inexistente").toString());
		IOException erro = assertThrows(IOException.class, () -> BinarioZrok.resolverExecutavel(ausente,
				BinarioZrokTest.class.getClassLoader(), "Linux", "amd64", "", null, null, null));
		assertTrue(erro.getMessage().contains("nexusmod.network.zrok.binario"));
	}

	@Test
	void foraDoLinuxX8664ProcuraNoPathOuFalhaComMensagemClara() throws IOException {
		ConfiguracaoPublicacao padrao = ConfiguracaoPublicacao.padrao();
		IOException erro = assertThrows(IOException.class, () -> BinarioZrok.resolverExecutavel(padrao,
				BinarioZrokTest.class.getClassLoader(), "Windows 11", "amd64", "", null, null, null));
		assertTrue(erro.getMessage().contains("Linux x86_64"));
		assertTrue(erro.getMessage().contains("nexusmod.network.zrok.binario"));

		Path pasta = Files.createDirectories(tempDir.resolve("path-bin"));
		Path zrokNoPath = Files.writeString(pasta.resolve("zrok2"), "#!/bin/sh\n");
		assertTrue(zrokNoPath.toFile().setExecutable(true));
		Path encontrado = BinarioZrok.resolverExecutavel(padrao, BinarioZrokTest.class.getClassLoader(),
				"Windows 11", "amd64", pasta.toString(), null, null, null);
		assertEquals(zrokNoPath.toAbsolutePath(), encontrado.toAbsolutePath());
	}

	@Test
	void linuxX8664ExtraiBinarioRealParaCacheTemporario() throws IOException {
		Path xdg = tempDir.resolve("xdg-real");
		ConfiguracaoPublicacao configuracao = ConfiguracaoPublicacao.padrao();
		Path binario = BinarioZrok.resolverExecutavel(configuracao, BinarioZrokTest.class.getClassLoader(),
				"Linux", "amd64", "", xdg.toString(), tempDir.resolve("home").toString(),
				tempDir.resolve("tmp").toString());
		assertTrue(Files.isRegularFile(binario));
		assertTrue(Files.isExecutable(binario));
		assertEquals(xdg.resolve("nexusmod-network").resolve("zrok").resolve(BinarioZrok.VERSAO).resolve("zrok2"), binario);
		Path novamente = BinarioZrok.resolverExecutavel(configuracao, BinarioZrokTest.class.getClassLoader(),
				"Linux", "amd64", "", xdg.toString(), tempDir.resolve("home").toString(),
				tempDir.resolve("tmp").toString());
		assertEquals(binario, novamente);
	}
}
