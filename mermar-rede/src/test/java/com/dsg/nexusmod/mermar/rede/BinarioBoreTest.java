package com.dsg.nexusmod.mermar.rede;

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

class BinarioBoreTest {

	@TempDir
	Path tempDir;

	private static final byte[] FIXTURE = "#!/bin/sh\necho bore-fake\n".getBytes(StandardCharsets.UTF_8);

	@Test
	void plataformaSuportadaApenasLinuxX8664() {
		assertTrue(BinarioBore.plataformaEmbutidaSuportada("Linux", "amd64"));
		assertTrue(BinarioBore.plataformaEmbutidaSuportada("Linux", "x86_64"));
		assertTrue(BinarioBore.plataformaEmbutidaSuportada("linux", "X64"));
		assertFalse(BinarioBore.plataformaEmbutidaSuportada("Windows 11", "amd64"));
		assertFalse(BinarioBore.plataformaEmbutidaSuportada("Mac OS X", "x86_64"));
		assertFalse(BinarioBore.plataformaEmbutidaSuportada("Linux", "aarch64"));
		assertFalse(BinarioBore.plataformaEmbutidaSuportada(null, "amd64"));
	}

	@Test
	void binarioEmbarcadoConfereComSha256SumsDoClasspath() throws IOException {
		ClassLoader classLoader = BinarioBoreTest.class.getClassLoader();
		byte[] binario;
		try (InputStream entrada = classLoader.getResourceAsStream(BinarioBore.RECURSO_BINARIO)) {
			assertTrue(entrada != null, "binário embutido deve estar no classpath");
			binario = entrada.readAllBytes();
		}
		String hashEsperado;
		try (InputStream sums = classLoader.getResourceAsStream(BinarioBore.RECURSO_SHA256SUMS)) {
			assertTrue(sums != null, "SHA256SUMS deve estar no classpath");
			hashEsperado = BinarioBore.lerHashEsperado(sums, BinarioBore.NOME_ARQUIVO);
		}
		assertEquals(hashEsperado, BinarioBore.sha256(binario));
	}

	@Test
	void extraiRecursoDoClasspathParaCacheEConferePermissao() throws IOException {
		Path cache = tempDir.resolve("cache");
		Path binario = BinarioBore.extrairOuCachear(BinarioBoreTest.class.getClassLoader(), cache,
				"fixture-bore/bore-fake", "fixture-bore/SHA256SUMS", "bore-fake", "bore");

		assertEquals(cache.resolve("bore"), binario);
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
		ClassLoader classLoader = BinarioBoreTest.class.getClassLoader();
		Path binario = BinarioBore.extrairOuCachear(classLoader, cache, "fixture-bore/bore-fake",
				"fixture-bore/SHA256SUMS", "bore-fake", "bore");
		long marca = 1_000_000_000_000L;
		Files.setLastModifiedTime(binario, FileTime.fromMillis(marca));
		Path reutilizado = BinarioBore.extrairOuCachear(classLoader, cache, "fixture-bore/bore-fake",
				"fixture-bore/SHA256SUMS", "bore-fake", "bore");
		assertEquals(marca, Files.getLastModifiedTime(reutilizado).toMillis(),
				"cache válido deve ser reaproveitado sem reextrair");

		Files.writeString(binario, "corrompido");
		Path reextraido = BinarioBore.extrairOuCachear(classLoader, cache, "fixture-bore/bore-fake",
				"fixture-bore/SHA256SUMS", "bore-fake", "bore");
		assertArrayEquals(FIXTURE, Files.readAllBytes(reextraido));
		assertTrue(Files.isExecutable(reextraido));
	}

	@Test
	void checksumDivergenteFalhaSemDeixarBinarioCorrompido() {
		ClassLoader classLoader = new ClassLoader(null) {
			@Override
			public InputStream getResourceAsStream(String name) {
				if (name.equals("fixture/sums")) {
					return new ByteArrayInputStream(("0".repeat(64) + "  bore-fake\n")
							.getBytes(StandardCharsets.UTF_8));
				}
				if (name.equals("fixture/bore")) {
					return new ByteArrayInputStream(FIXTURE);
				}
				return null;
			}
		};
		IOException erro = assertThrows(IOException.class, () -> BinarioBore.extrairOuCachear(classLoader,
				tempDir.resolve("cache"), "fixture/bore", "fixture/sums", "bore-fake", "bore"));
		assertTrue(erro.getMessage().contains("Checksum"));
		assertFalse(Files.exists(tempDir.resolve("cache").resolve("bore")));
	}

	@Test
	void recursosAusentesFalhamComMensagemClara() {
		ClassLoader vazio = new ClassLoader(null) {
			@Override
			public InputStream getResourceAsStream(String name) {
				return null;
			}
		};
		IOException semSums = assertThrows(IOException.class, () -> BinarioBore.extrairOuCachear(vazio,
				tempDir.resolve("cache"), "fixture/bore", "fixture/sums", "bore-fake", "bore"));
		assertTrue(semSums.getMessage().contains("checksum"));

		ClassLoader semBinario = new ClassLoader(null) {
			@Override
			public InputStream getResourceAsStream(String name) {
				if (name.equals("fixture/sums")) {
					return new ByteArrayInputStream((BinarioBore.sha256(FIXTURE) + "  bore-fake\n")
							.getBytes(StandardCharsets.UTF_8));
				}
				return null;
			}
		};
		IOException erro = assertThrows(IOException.class, () -> BinarioBore.extrairOuCachear(semBinario,
				tempDir.resolve("cache"), "fixture/bore", "fixture/sums", "bore-fake", "bore"));
		assertTrue(erro.getMessage().contains("Binário embutido"));
	}

	@Test
	void escolheCacheNoXdgDepoisEmLocalShareEDepoisEmTmp() throws IOException {
		String xdg = tempDir.resolve("xdg").toString();
		String home = tempDir.resolve("home").toString();
		String tmp = tempDir.resolve("tmp").toString();
		assertEquals(Path.of(xdg).resolve("mermar").resolve("bore").resolve(BinarioBore.VERSAO),
				BinarioBore.escolherDiretorioCache(xdg, home, tmp));

		Path bloqueado = Files.writeString(tempDir.resolve("arquivo"), "nao e diretorio");
		Path escolhido = BinarioBore.escolherDiretorioCache(bloqueado.toString(), bloqueado.toString(), tmp);
		assertEquals(Path.of(tmp).resolve("mermar-bore").resolve(BinarioBore.VERSAO), escolhido);

		Path somenteHome = BinarioBore.escolherDiretorioCache(null, home, tmp);
		assertEquals(Path.of(home).resolve(".cache").resolve("mermar").resolve("bore").resolve(BinarioBore.VERSAO),
				somenteHome);
	}

	@Test
	void caminhoConfiguradoTemPrioridadeEMissingFalha() throws IOException {
		Path customizado = Files.writeString(tempDir.resolve("meu-bore"), "conteudo");
		ConfiguracaoPublicacao configuracao = new ConfiguracaoPublicacao(true, "bore.pub", "",
				1000, customizado.toString());
		Path resolvido = BinarioBore.resolverExecutavel(configuracao, BinarioBoreTest.class.getClassLoader(),
				"Windows 11", "amd64", "", null, null, null);
		assertEquals(customizado, resolvido);
		assertTrue(Files.isExecutable(resolvido));

		ConfiguracaoPublicacao ausente = new ConfiguracaoPublicacao(true, "bore.pub", "",
				1000, tempDir.resolve("inexistente").toString());
		IOException erro = assertThrows(IOException.class, () -> BinarioBore.resolverExecutavel(ausente,
				BinarioBoreTest.class.getClassLoader(), "Linux", "amd64", "", null, null, null));
		assertTrue(erro.getMessage().contains("mermar.rede.bore.binario"));
	}

	@Test
	void foraDoLinuxX8664ProcuraNoPathOuFalhaComMensagemClara() throws IOException {
		ConfiguracaoPublicacao padrao = ConfiguracaoPublicacao.padrao();
		IOException erro = assertThrows(IOException.class, () -> BinarioBore.resolverExecutavel(padrao,
				BinarioBoreTest.class.getClassLoader(), "Windows 11", "amd64", "", null, null, null));
		assertTrue(erro.getMessage().contains("Linux x86_64"));
		assertTrue(erro.getMessage().contains("mermar.rede.bore.binario"));

		Path pasta = Files.createDirectories(tempDir.resolve("path-bin"));
		Path boreNoPath = Files.writeString(pasta.resolve("bore"), "#!/bin/sh\n");
		assertTrue(boreNoPath.toFile().setExecutable(true));
		Path encontrado = BinarioBore.resolverExecutavel(padrao, BinarioBoreTest.class.getClassLoader(),
				"Windows 11", "amd64", pasta.toString(), null, null, null);
		assertEquals(boreNoPath.toAbsolutePath(), encontrado.toAbsolutePath());
	}

	@Test
	void linuxX8664ExtraiBinarioRealParaCacheTemporario() throws IOException {
		Path xdg = tempDir.resolve("xdg-real");
		ConfiguracaoPublicacao configuracao = ConfiguracaoPublicacao.padrao();
		Path binario = BinarioBore.resolverExecutavel(configuracao, BinarioBoreTest.class.getClassLoader(),
				"Linux", "amd64", "", xdg.toString(), tempDir.resolve("home").toString(),
				tempDir.resolve("tmp").toString());
		assertTrue(Files.isRegularFile(binario));
		assertTrue(Files.isExecutable(binario));
		assertEquals(xdg.resolve("mermar").resolve("bore").resolve(BinarioBore.VERSAO).resolve("bore"), binario);
		Path novamente = BinarioBore.resolverExecutavel(configuracao, BinarioBoreTest.class.getClassLoader(),
				"Linux", "amd64", "", xdg.toString(), tempDir.resolve("home").toString(),
				tempDir.resolve("tmp").toString());
		assertEquals(binario, novamente);
	}
}
