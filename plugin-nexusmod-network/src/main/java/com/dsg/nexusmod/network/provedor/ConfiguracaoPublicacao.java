package com.dsg.nexusmod.network.provedor;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Configuração da publicação da sala na internet via zrok público, lida de
 * {@code nexusmod-network/rede.properties}. Separada de {@link ConfiguracaoRede} para
 * não alterar seu record/construtores usados por toda a camada de rede.
 */
public record ConfiguracaoPublicacao(boolean habilitada, String token, long timeoutPublicacaoMs,
		String caminhoBinario) {

	private static final String RECURSO = "nexusmod-network/rede.properties";

	public ConfiguracaoPublicacao {
		if (timeoutPublicacaoMs <= 0) {
			throw new IllegalArgumentException("Timeout de publicação deve ser positivo");
		}
		token = token == null ? "" : token.trim();
		caminhoBinario = caminhoBinario == null ? "" : caminhoBinario.trim();
	}

	public ConfiguracaoPublicacao comToken(String novoToken) {
		return new ConfiguracaoPublicacao(habilitada, novoToken, timeoutPublicacaoMs, caminhoBinario);
	}

	public static ConfiguracaoPublicacao carregar() {
		ConfiguracaoPublicacao configuracao = carregar(ConfiguracaoPublicacao.class.getClassLoader());
		if (configuracao.token().isEmpty()) {
			String ambiente = System.getenv("NEXUSMOD_NETWORK_ZROK_TOKEN");
			if (ambiente != null && !ambiente.isBlank()) {
				configuracao = configuracao.comToken(ambiente);
			}
		}
		return configuracao;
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
				booleano(propriedades, "nexusmod.network.publicacao.habilitada", true),
				propriedades.getProperty("nexusmod.network.zrok.token", ""),
				inteiroLongo(propriedades, "nexusmod.network.publicacao.timeoutMs", 15000L),
				propriedades.getProperty("nexusmod.network.zrok.binario", ""));
	}

	public static ConfiguracaoPublicacao padrao() {
		return new ConfiguracaoPublicacao(true, "", 15000L, "");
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
