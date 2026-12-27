package com.dsg.nexusmod.mermar.dominio;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Fonte de aleatoriedade usada na preparação da partida. Partidas reais usam
 * {@link #deProducao()} (ThreadLocalRandom); testes injetam uma implementação
 * própria para tornar sorteios e embaralhamentos determinísticos.
 */
@FunctionalInterface
public interface Aleatoriedade {

	/** Sorteia um inteiro no intervalo [0, limite). */
	int proximoInt(int limite);

	/** Embaralha a lista no lugar usando Fisher-Yates com a fonte injetada. */
	default <T> void embaralhar(List<T> lista) {
		Objects.requireNonNull(lista, "lista é obrigatória");
		for (int i = lista.size() - 1; i > 0; i--) {
			int j = proximoInt(i + 1);
			if (j < 0 || j > i) {
				throw new IllegalStateException("Índice sorteado fora do intervalo: " + j);
			}
			Collections.swap(lista, i, j);
		}
	}

	/**
	 * Sorteia um elemento da lista informada.
	 *
	 * @param lista lista não vazia de candidatos
	 * @return o elemento sorteado
	 * @throws IllegalArgumentException quando a lista está vazia
	 */
	default <T> T sortear(List<T> lista) {
		Objects.requireNonNull(lista, "lista é obrigatória");
		if (lista.isEmpty()) {
			throw new IllegalArgumentException("Não é possível sortear de uma lista vazia");
		}
		return lista.get(proximoInt(lista.size()));
	}

	/** Implementação de produção baseada em {@link ThreadLocalRandom}; exige limite positivo. */
	static Aleatoriedade deProducao() {
		return limite -> {
			if (limite <= 0) {
				throw new IllegalArgumentException("Limite de sorteio deve ser positivo: " + limite);
			}
			return ThreadLocalRandom.current().nextInt(limite);
		};
	}
}
