package com.dsg.nexusmod.network.provedor;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/** Parâmetros de transporte e heartbeat do provedor genérico de rede. */
public record ConfiguracaoProvedorRede(int timeoutConexaoMs, long intervaloHeartbeatMs, long timeoutInatividadeMs,
		ConfiguracaoPublicacao publicacao) {

	private static final String RECURSO = "nexusmod-network/rede.properties";
	private static final int TIMEOUT_CONEXAO_PADRAO_MS = 10000;
	private static final long INTERVALO_HEARTBEAT_PADRAO_MS = 3000;
	private static final long TIMEOUT_INATIVIDADE_PADRAO_MS = 15000;

	public ConfiguracaoProvedorRede {
		if (timeoutConexaoMs <= 0) {
			throw new IllegalArgumentException("Timeout de conexão deve ser positivo");
		}
		if (intervaloHeartbeatMs <= 0 || timeoutInatividadeMs <= 0) {
			throw new IllegalArgumentException("Intervalos de heartbeat devem ser positivos");
		}
		if (intervaloHeartbeatMs >= timeoutInatividadeMs) {
			throw new IllegalArgumentException("Intervalo de heartbeat deve ser menor que o timeout de inatividade");
		}
		publicacao = publicacao == null ? ConfiguracaoPublicacao.padrao() : publicacao;
	}

	public static ConfiguracaoProvedorRede padrao() {
		return new ConfiguracaoProvedorRede(TIMEOUT_CONEXAO_PADRAO_MS, INTERVALO_HEARTBEAT_PADRAO_MS,
				TIMEOUT_INATIVIDADE_PADRAO_MS, ConfiguracaoPublicacao.padrao());
	}

	public static ConfiguracaoProvedorRede carregar() {
		return carregar(ConfiguracaoProvedorRede.class.getClassLoader());
	}

	public static ConfiguracaoProvedorRede carregar(ClassLoader classLoader) {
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
		return new ConfiguracaoProvedorRede(
				inteiro(propriedades, "nexusmod.network.timeoutConexaoMs", TIMEOUT_CONEXAO_PADRAO_MS),
				longo(propriedades, "nexusmod.network.intervaloHeartbeatMs", INTERVALO_HEARTBEAT_PADRAO_MS),
				longo(propriedades, "nexusmod.network.timeoutInatividadeMs", TIMEOUT_INATIVIDADE_PADRAO_MS),
				ConfiguracaoPublicacao.carregar(classLoader));
	}

	private static int inteiro(Properties props, String chave, int padrao) {
		String valor = props.getProperty(chave);
		if (valor == null || valor.isBlank()) {
			return padrao;
		}
		try {
			return Integer.parseInt(valor.trim());
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Valor inválido para " + chave + ": " + valor, e);
		}
	}

	private static long longo(Properties props, String chave, long padrao) {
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
