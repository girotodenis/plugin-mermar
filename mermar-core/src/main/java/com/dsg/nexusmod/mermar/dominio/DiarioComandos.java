package com.dsg.nexusmod.mermar.dominio;

import java.util.LinkedHashMap;
import java.util.Map;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Registro interno de sequências e resultados idempotentes por jogador.
 * Extraído de {@link Partida} para isolar a memória de comandos sem alterar a
 * sincronização, a ordem de aplicação ou o tratamento de rejeições.
 */
final class DiarioComandos {

	private final Map<String, Long> ultimaSequenciaPorJogador = new LinkedHashMap<>();
	private final Map<String, Map<Long, ObjetoJson>> resultadosPorJogador = new LinkedHashMap<>();

	/** Última sequência registrada para o jogador (0 quando ainda não houve comando). */
	long ultimaSequencia(String jogadorId) {
		return ultimaSequenciaPorJogador.getOrDefault(jogadorId, 0L);
	}

	/** Cópia defensiva do resultado já produzido para a sequência, ou {@code null} se inédita. */
	ObjetoJson resultadoAnterior(String jogadorId, long sequencia) {
		Map<Long, ObjetoJson> resultados = resultadosPorJogador.get(jogadorId);
		ObjetoJson anterior = resultados == null ? null : resultados.get(sequencia);
		return anterior == null ? null : anterior.copia();
	}

	/** Registra o resultado idempotente da sequência e a atualiza como última do jogador. */
	void registrarResultado(String jogadorId, long sequencia, ObjetoJson resultado) {
		resultadosPorJogador.computeIfAbsent(jogadorId, chave -> new LinkedHashMap<>())
				.put(sequencia, resultado == null ? ObjetoJson.empty() : resultado.copia());
		ultimaSequenciaPorJogador.put(jogadorId, sequencia);
	}

	/** Registra uma rejeição na mesma memória idempotente, para repetição consistente. */
	void registrarRejeicao(String jogadorId, long sequencia, ObjetoJson rejeicao) {
		registrarResultado(jogadorId, sequencia, rejeicao);
	}
}
