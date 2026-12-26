package com.dsg.nexusmod.mermar.rede;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Parâmetros de rede/sala carregados de {@code mermar/rede.properties}. O
 * intervalo de jogadores é provisório enquanto a quantidade oficial não está
 * confirmada (seção 19 das regras): o arquivo permite ajuste sem recompilar e
 * a interface sinaliza que o intervalo ainda não foi validado.
 */
public record ConfiguracaoRede(int portaPadrao, int limiteMinimoJogadores, int limiteMaximoJogadores,
		boolean intervaloConfirmado, int timeoutConexaoMs, long intervaloHeartbeatMs, long timeoutInatividadeMs) {

	private static final String RECURSO = "mermar/rede.properties";
	private static final int PORTA_PADRAO = 45213;
	private static final int MIN_PADRAO = 2;
	private static final int MAX_PADRAO = 5;
	private static final int TIMEOUT_CONEXAO_PADRAO_MS = 10000;
	private static final long INTERVALO_HEARTBEAT_PADRAO_MS = 3000;
	private static final long TIMEOUT_INATIVIDADE_PADRAO_MS = 15000;

	public ConfiguracaoRede {
		if (portaPadrao < 0 || portaPadrao > 65535) {
			throw new IllegalArgumentException("Porta padrão inválida: " + portaPadrao);
		}
		if (limiteMinimoJogadores < 1) {
			throw new IllegalArgumentException("Limite mínimo de jogadores deve ser ao menos 1");
		}
		if (limiteMaximoJogadores < limiteMinimoJogadores) {
			throw new IllegalArgumentException("Limite máximo deve ser >= limite mínimo");
		}
		if (timeoutConexaoMs <= 0) {
			throw new IllegalArgumentException("Timeout de conexão deve ser positivo");
		}
		if (intervaloHeartbeatMs <= 0 || timeoutInatividadeMs <= 0) {
			throw new IllegalArgumentException("Intervalos de heartbeat devem ser positivos");
		}
		if (intervaloHeartbeatMs >= timeoutInatividadeMs) {
			throw new IllegalArgumentException("Intervalo de heartbeat deve ser menor que o timeout de inatividade");
		}
	}

	public static ConfiguracaoRede carregar() {
		return carregar(ConfiguracaoRede.class.getClassLoader());
	}

	public static ConfiguracaoRede carregar(ClassLoader classLoader) {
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
		return new ConfiguracaoRede(
				inteiro(propriedades, "mermar.rede.portaPadrao", PORTA_PADRAO),
				inteiro(propriedades, "mermar.sala.minJogadores", MIN_PADRAO),
				inteiro(propriedades, "mermar.sala.maxJogadores", MAX_PADRAO),
				booleano(propriedades, "mermar.sala.intervaloConfirmado", false),
				inteiro(propriedades, "mermar.rede.timeoutConexaoMs", TIMEOUT_CONEXAO_PADRAO_MS),
				longo(propriedades, "mermar.rede.intervaloHeartbeatMs", INTERVALO_HEARTBEAT_PADRAO_MS),
				longo(propriedades, "mermar.rede.timeoutInatividadeMs", TIMEOUT_INATIVIDADE_PADRAO_MS));
	}

	public static ConfiguracaoRede padrao() {
		return new ConfiguracaoRede(PORTA_PADRAO, MIN_PADRAO, MAX_PADRAO, false,
				TIMEOUT_CONEXAO_PADRAO_MS, INTERVALO_HEARTBEAT_PADRAO_MS, TIMEOUT_INATIVIDADE_PADRAO_MS);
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

	private static boolean booleano(Properties props, String chave, boolean padrao) {
		String valor = props.getProperty(chave);
		if (valor == null || valor.isBlank()) {
			return padrao;
		}
		return Boolean.parseBoolean(valor.trim());
	}
}
