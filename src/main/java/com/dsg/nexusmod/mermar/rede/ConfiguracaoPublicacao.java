package com.dsg.nexusmod.mermar.rede;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Configuração da publicação da sala na internet via túnel {@code bore}, lida
 * de {@code mermar/rede.properties}. Separada de {@link ConfiguracaoRede} para
 * não alterar seu record/construtores usados por toda a camada de rede.
 */
public record ConfiguracaoPublicacao(boolean habilitada, String servidorBore, String segredo,
		long timeoutPublicacaoMs, String caminhoBinario) {

	private static final String RECURSO = "mermar/rede.properties";

	public ConfiguracaoPublicacao {
		if (servidorBore == null || servidorBore.isBlank()) {
			throw new IllegalArgumentException("Servidor bore é obrigatório");
		}
		if (timeoutPublicacaoMs <= 0) {
			throw new IllegalArgumentException("Timeout de publicação deve ser positivo");
		}
		servidorBore = servidorBore.trim();
		segredo = segredo == null ? "" : segredo.trim();
		caminhoBinario = caminhoBinario == null ? "" : caminhoBinario.trim();
	}

	public static ConfiguracaoPublicacao carregar() {
		return carregar(ConfiguracaoPublicacao.class.getClassLoader());
	}

	public static ConfiguracaoPublicacao carregar(ClassLoader classLoader) {
		Properties propriedades = new Properties();
		if (classLoader != null) {
			try (InputStream entrada = classLoader.getResourceAsStream(RECURSO)) {
				if (entrada != null) {
					try (Reader reader = new InputStreamReader(entrada, StandardCharsets.UTF_8)) {
						propriedades.load(reader);
					}
				}
			} catch (IOException e) {
				throw new IllegalStateException("Falha ao carregar " + RECURSO, e);
			}
		}
		return new ConfiguracaoPublicacao(
				booleano(propriedades, "mermar.rede.publicacao.habilitada", true),
				propriedades.getProperty("mermar.rede.bore.servidor", "bore.pub"),
				propriedades.getProperty("mermar.rede.bore.segredo", ""),
				inteiroLongo(propriedades, "mermar.rede.publicacao.timeoutMs", 15000L),
				propriedades.getProperty("mermar.rede.bore.binario", ""));
	}

	public static ConfiguracaoPublicacao padrao() {
		return new ConfiguracaoPublicacao(true, "bore.pub", "", 15000L, "");
	}

	private static boolean booleano(Properties props, String chave, boolean padrao) {
		String valor = props.getProperty(chave);
		if (valor == null || valor.isBlank()) {
			return padrao;
		}
		return Boolean.parseBoolean(valor.trim());
	}

	private static long inteiroLongo(Properties props, String chave, long padrao) {
		String valor = props.getProperty(chave);
		if (valor == null || valor.isBlank()) {
			return padrao;
		}
		try {
			return Long.parseLong(valor.trim());
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Valor inválido para " + chave + ": " + valor, e);
		}
	}
}
