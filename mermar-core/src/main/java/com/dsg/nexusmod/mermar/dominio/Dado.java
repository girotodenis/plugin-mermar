package com.dsg.nexusmod.mermar.dominio;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Rolagem de dados do jogo base: seis faces equiprováveis com valores 1, 2, 3
 * e 4, mais duas faces de sucesso (caveira). Partidas reais usam
 * {@link #aleatorio()}; testes usam {@link #comResultadosFixos(FaceDado...)}.
 */
public final class Dado {

	public static final int FACES = 6;
	public static final int FACES_NUMERICAS = 4;
	public static final int FACES_SUCESSO = 2;

	/** Fonte de faces de um único dado; permite injetar sorteios determinísticos em testes. */
	@FunctionalInterface
	public interface Sorteio {
		/** Sorteia a próxima face do dado. */
		FaceDado sortear();
	}

	private final Sorteio sorteio;

	private Dado(Sorteio sorteio) {
		this.sorteio = Objects.requireNonNull(sorteio, "sorteio é obrigatório");
	}

	/** Dado de produção: seis faces equiprováveis via {@link ThreadLocalRandom}. */
	public static Dado aleatorio() {
		return new Dado(() -> FaceDado.deIndice(ThreadLocalRandom.current().nextInt(FACES)));
	}

	/** Dado com fonte de sorteio injetada (usada em testes ou simulações). */
	public static Dado comSorteio(Sorteio sorteio) {
		return new Dado(sorteio);
	}

	/**
	 * Dado que devolve as faces informadas em sequência; esgotadas as faces,
	 * lança {@link IllegalStateException}.
	 */
	public static Dado comResultadosFixos(FaceDado... resultados) {
		Objects.requireNonNull(resultados, "resultados são obrigatórios");
		FaceDado[] copia = resultados.clone();
		for (FaceDado face : copia) {
			Objects.requireNonNull(face, "face do resultado fixo é obrigatória");
		}
		return new Dado(new Sorteio() {
			private int indice;

			@Override
			public FaceDado sortear() {
				if (indice >= copia.length) {
					throw new IllegalStateException("Resultados fixos do Dado esgotados");
				}
				return copia[indice++];
			}
		});
	}

	/**
	 * Rola a quantidade informada de dados.
	 *
	 * @param quantidade número de dados (não pode ser negativo)
	 * @return a rolagem com as faces obtidas, na ordem sorteada
	 */
	public Rolagem rolar(int quantidade) {
		if (quantidade < 0) {
			throw new IllegalArgumentException("Quantidade de dados não pode ser negativa: " + quantidade);
		}
		List<FaceDado> resultados = new ArrayList<>(quantidade);
		for (int i = 0; i < quantidade; i++) {
			resultados.add(sorteio.sortear());
		}
		return new Rolagem(resultados);
	}
}
