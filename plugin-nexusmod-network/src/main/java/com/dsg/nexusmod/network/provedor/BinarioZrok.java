package com.dsg.nexusmod.network.provedor;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Localiza o executável do {@code zrok2} para publicar a sala: usa o binário
 * embutido no JAR (Linux x86_64), extraindo-o para um cache persistente do
 * usuário, ou um {@code zrok2} no PATH/caminho configurado em outras
 * plataformas. O cache é validado por SHA-256 antes de ser reutilizado.
 */
public final class BinarioZrok {

	static final String VERSAO = "v2.0.12";
	static final String NOME_ARQUIVO = "zrok-linux-x86_64";
	static final String RECURSO_BINARIO = "nexusmod-network/zrok/" + VERSAO + "/" + NOME_ARQUIVO;
	static final String RECURSO_SHA256SUMS = "nexusmod-network/zrok/" + VERSAO + "/SHA256SUMS";
	static final String NOME_BINARIO_CACHE = "zrok2";

	private BinarioZrok() {
	}

	public static Path resolverExecutavel(ConfiguracaoPublicacao configuracao) throws IOException {
		return resolverExecutavel(configuracao, BinarioZrok.class.getClassLoader(), System.getProperty("os.name"),
				System.getProperty("os.arch"), System.getenv("PATH"), System.getenv("XDG_CACHE_HOME"),
				System.getProperty("user.home"), System.getProperty("java.io.tmpdir"));
	}

	static Path resolverExecutavel(ConfiguracaoPublicacao configuracao, ClassLoader classLoader, String osName,
			String osArch, String pathEnv, String xdgCacheHome, String userHome, String tmpDir) throws IOException {
		Objects.requireNonNull(configuracao, "configuração é obrigatória");
		Path configurado = caminhoConfigurado(configuracao);
		if (configurado != null) {
			return configurado;
		}
		if (plataformaEmbutidaSuportada(osName, osArch)) {
			try {
				Path diretorioCache = escolherDiretorioCache(xdgCacheHome, userHome, tmpDir);
				return extrairOuCachear(classLoader, diretorioCache, RECURSO_BINARIO, RECURSO_SHA256SUMS,
						NOME_ARQUIVO, NOME_BINARIO_CACHE);
			} catch (IOException e) {
				Path alternativo = procurarNoPath(pathEnv, osName);
				if (alternativo != null) {
					return alternativo;
				}
				throw new IOException("Não foi possível preparar o binário zrok embutido: " + e.getMessage()
						+ " Instale o zrok2 no PATH ou configure nexusmod.network.zrok.binario.", e);
			}
		}
		Path alternativo = procurarNoPath(pathEnv, osName);
		if (alternativo != null) {
			return alternativo;
		}
		throw new IOException(
				"Publicação automática para internet está disponível nesta versão apenas para anfitrião Linux x86_64; "
						+ "neste sistema, instale o zrok2 no PATH ou configure nexusmod.network.zrok.binario.");
	}

	static boolean plataformaEmbutidaSuportada(String osName, String osArch) {
		if (osName == null || osArch == null) {
			return false;
		}
		String os = osName.toLowerCase(Locale.ROOT);
		String arch = osArch.toLowerCase(Locale.ROOT);
		boolean linux = os.contains("linux");
		boolean x86_64 = arch.equals("amd64") || arch.equals("x86_64") || arch.equals("x64");
		return linux && x86_64;
	}

	static Path caminhoConfigurado(ConfiguracaoPublicacao configuracao) throws IOException {
		String texto = configuracao.caminhoBinario();
		if (texto == null || texto.isBlank()) {
			return null;
		}
		Path caminho = Path.of(texto.trim());
		if (!Files.isRegularFile(caminho)) {
			throw new IOException("Binário zrok configurado em nexusmod.network.zrok.binario não encontrado: " + caminho);
		}
		garantirExecutavel(caminho);
		return caminho;
	}

	static Path escolherDiretorioCache(String xdgCacheHome, String userHome, String tmpDir) throws IOException {
		List<Path> candidatos = new ArrayList<>();
		if (xdgCacheHome != null && !xdgCacheHome.isBlank()) {
			candidatos.add(Path.of(xdgCacheHome.trim()).resolve("nexusmod-network").resolve("zrok").resolve(VERSAO));
		}
		if (userHome != null && !userHome.isBlank()) {
			Path base = Path.of(userHome.trim());
			candidatos.add(base.resolve(".cache").resolve("nexusmod-network").resolve("zrok").resolve(VERSAO));
			candidatos.add(base.resolve(".local").resolve("share").resolve("nexusmod-network").resolve("zrok").resolve(VERSAO));
		}
		if (tmpDir != null && !tmpDir.isBlank()) {
			candidatos.add(Path.of(tmpDir.trim()).resolve("nexusmod-network-zrok").resolve(VERSAO));
		}
		IOException ultima = null;
		for (Path candidato : candidatos) {
			try {
				Files.createDirectories(candidato);
				if (Files.isDirectory(candidato) && Files.isWritable(candidato)) {
					restringirDiretorio(candidato);
					return candidato;
				}
			} catch (IOException | SecurityException e) {
				ultima = e instanceof IOException io ? io : new IOException(e.getMessage(), e);
			}
		}
		throw new IOException("Nenhum diretório de cache gravável disponível para o binário zrok", ultima);
	}

	static Path extrairOuCachear(ClassLoader classLoader, Path diretorioCache) throws IOException {
		return extrairOuCachear(classLoader, diretorioCache, RECURSO_BINARIO, RECURSO_SHA256SUMS, NOME_ARQUIVO,
				NOME_BINARIO_CACHE);
	}

	static Path extrairOuCachear(ClassLoader classLoader, Path diretorioCache, String recursoBinario,
			String recursoSum, String nomeNoSum, String nomeArquivo) throws IOException {
		Objects.requireNonNull(classLoader, "classloader é obrigatório");
		if (diretorioCache == null) {
			throw new IllegalArgumentException("diretório de cache é obrigatório");
		}
		String hashEsperado;
		try (InputStream entradaSums = classLoader.getResourceAsStream(recursoSum)) {
			if (entradaSums == null) {
				throw new IOException("Recurso de checksum do zrok não encontrado no classpath: " + recursoSum);
			}
			hashEsperado = lerHashEsperado(entradaSums, nomeNoSum);
		}
		if (hashEsperado == null) {
			throw new IOException("Checksum do zrok não encontrado em " + recursoSum + " para " + nomeNoSum);
		}
		Files.createDirectories(diretorioCache);
		restringirDiretorio(diretorioCache);
		Path destino = diretorioCache.resolve(nomeArquivo);
		if (Files.isRegularFile(destino)) {
			String hashAtual = sha256(destino);
			if (hashEsperado.equalsIgnoreCase(hashAtual)) {
				garantirExecutavel(destino);
				return destino;
			}
		}
		extrairRecurso(classLoader, recursoBinario, destino, hashEsperado);
		garantirExecutavel(destino);
		return destino;
	}

	static void extrairRecurso(ClassLoader classLoader, String recurso, Path destino, String hashEsperado)
			throws IOException {
		Path temporario = Files.createTempFile(destino.getParent(), "zrok-", ".tmp");
		try {
			try (InputStream entrada = classLoader.getResourceAsStream(recurso)) {
				if (entrada == null) {
					throw new IOException("Binário embutido do zrok não encontrado no classpath: " + recurso);
				}
				try (OutputStream saida = Files.newOutputStream(temporario, StandardOpenOption.TRUNCATE_EXISTING)) {
					entrada.transferTo(saida);
				}
			}
			String hashObtido = sha256(temporario);
			if (!hashEsperado.equalsIgnoreCase(hashObtido)) {
				throw new IOException("Checksum do binário zrok embutido não corresponde ao esperado (obtido "
						+ hashObtido + ", esperado " + hashEsperado + ")");
			}
			garantirExecutavel(temporario);
			try {
				Files.move(temporario, destino, StandardCopyOption.ATOMIC_MOVE,
						StandardCopyOption.REPLACE_EXISTING);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(temporario, destino, StandardCopyOption.REPLACE_EXISTING);
			}
		} finally {
			Files.deleteIfExists(temporario);
		}
	}

	static String lerHashEsperado(InputStream entrada, String nomeArquivo) throws IOException {
		BufferedReader leitor = new BufferedReader(new InputStreamReader(entrada, StandardCharsets.UTF_8));
		String linha;
		while ((linha = leitor.readLine()) != null) {
			String limpa = linha.trim();
			if (limpa.isEmpty() || limpa.startsWith("#")) {
				continue;
			}
			String[] partes = limpa.split("\\s+", 2);
			if (partes.length == 2 && partes[1].trim().equals(nomeArquivo)
					&& partes[0].trim().matches("[0-9a-fA-F]{64}")) {
				return partes[0].trim().toLowerCase(Locale.ROOT);
			}
		}
		return null;
	}

	static String sha256(Path arquivo) throws IOException {
		MessageDigest digest = novoDigest();
		try (InputStream entrada = Files.newInputStream(arquivo)) {
			byte[] buffer = new byte[8192];
			int lidos;
			while ((lidos = entrada.read(buffer)) != -1) {
				digest.update(buffer, 0, lidos);
			}
		}
		return HexFormat.of().formatHex(digest.digest());
	}

	static String sha256(byte[] dados) {
		MessageDigest digest = novoDigest();
		digest.update(dados);
		return HexFormat.of().formatHex(digest.digest());
	}

	static Path procurarNoPath(String pathEnv, String osName) {
		if (pathEnv == null || pathEnv.isBlank()) {
			return null;
		}
		boolean windows = osName != null && osName.toLowerCase(Locale.ROOT).contains("win");
		List<String> nomes = windows ? List.of("zrok2.exe", "zrok2") : List.of("zrok2");
		for (String diretorio : pathEnv.split(Pattern.quote(File.pathSeparator))) {
			if (diretorio == null || diretorio.isBlank()) {
				continue;
			}
			for (String nome : nomes) {
				Path candidato = Path.of(diretorio.trim()).resolve(nome);
				if (Files.isRegularFile(candidato) && (Files.isExecutable(candidato) || tentarExecutavel(candidato))) {
					return candidato;
				}
			}
		}
		return null;
	}

	private static void restringirDiretorio(Path diretorio) {
		try {
			Files.setPosixFilePermissions(diretorio, PosixFilePermissions.fromString("rwx------"));
		} catch (UnsupportedOperationException | IOException | SecurityException ignored) {
		}
	}

	private static void garantirExecutavel(Path arquivo) throws IOException {
		try {
			Files.setPosixFilePermissions(arquivo, PosixFilePermissions.fromString("rwx------"));
		} catch (UnsupportedOperationException | IOException | SecurityException e) {
			if (!arquivo.toFile().setExecutable(true, true) && !Files.isExecutable(arquivo)) {
				throw new IOException("Não foi possível marcar o binário zrok como executável: " + arquivo, e);
			}
		}
		if (!Files.isExecutable(arquivo) && !arquivo.toFile().setExecutable(true, true)) {
			throw new IOException("Não foi possível marcar o binário zrok como executável: " + arquivo);
		}
	}

	private static boolean tentarExecutavel(Path arquivo) {
		try {
			return arquivo.toFile().setExecutable(true, true) || Files.isExecutable(arquivo);
		} catch (SecurityException e) {
			return false;
		}
	}

	private static MessageDigest novoDigest() {
		try {
			return MessageDigest.getInstance("SHA-256");
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("SHA-256 indisponível", e);
		}
	}
}
