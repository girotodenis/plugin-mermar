package com.dsg.nexusmod.mermar.dominio;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Dados estruturados de uma ficha de {@link TipoFicha#RECOMPENSA}. A ficha segue
 * {@code placeholder=true} até a conferência oficial; a trilha pode expor
 * nacionalidade, posição e valor provisórios quando os dados mínimos estão
 * preenchidos.
 */
public final class FichaRecompensa {

	/** Metadado alternativo de nacionalidade da trilha (compatível com fixtures). */
	public static final String META_NACAO = "nacao";
	public static final String META_CONFIRMACAO_PENDENTE = "confirmacao-pendente";

	private FichaRecompensa() {
	}

	/** Indica se a ficha é do tipo recompensa. */
	public static boolean ehRecompensa(Ficha ficha) {
		return ficha != null && ficha.tipo() == TipoFicha.RECOMPENSA;
	}

	/**
	 * Nacionalidade da trilha: a declarada em {@code <nacionalidade>} ou no
	 * metadado {@code nacao}. O metadado tem precedência, mantendo o
	 * comportamento anterior do tabuleiro.
	 */
	public static Optional<Nacao> nacao(Ficha ficha) {
		if (!ehRecompensa(ficha)) {
			return Optional.empty();
		}
		String meta = ficha.metadado(META_NACAO);
		if (meta != null && !meta.isBlank()) {
			try {
				return Optional.of(Nacao.valueOf(meta.trim().toUpperCase(Locale.ROOT)));
			} catch (IllegalArgumentException ignorado) {
				// valor inválido é recusado no carregamento do catálogo
			}
		}
		return ficha.nacionalidadeConhecida() ? Optional.of(ficha.nacionalidade()) : Optional.empty();
	}

	/** Metadados mínimos ausentes para a trilha: nacionalidade, posição e valor. */
	public static List<String> dadosFaltantes(Ficha ficha) {
		List<String> faltantes = new ArrayList<>();
		if (!ehRecompensa(ficha) || nacao(ficha).isEmpty()) {
			faltantes.add("nacionalidade");
		}
		if (ficha == null || ficha.posicao().isBlank()) {
			faltantes.add("posicao");
		}
		if (ficha == null || ficha.valor() == null) {
			faltantes.add("valor");
		}
		return List.copyOf(faltantes);
	}

	/**
	 * Indica se a ficha tem dados mínimos para a trilha estruturada, mesmo com o
	 * selo placeholder do catálogo.
	 */
	public static boolean dadosMinimos(Ficha ficha) {
		return dadosFaltantes(ficha).isEmpty();
	}

	/** Pendências de conferência registradas no metadado {@code confirmacao-pendente}. */
	public static List<String> pendencias(Ficha ficha) {
		String valor = ficha == null ? "" : valor(ficha, META_CONFIRMACAO_PENDENTE);
		if (valor.isEmpty()) {
			return List.of();
		}
		return Arrays.stream(valor.split(","))
				.map(String::trim)
				.filter(texto -> !texto.isEmpty())
				.toList();
	}

	/** Indica se a ficha declara a pendência de confirmação informada. */
	public static boolean possuiPendencia(Ficha ficha, String codigo) {
		return codigo != null && pendencias(ficha).contains(codigo);
	}

	private static String valor(Ficha ficha, String nome) {
		String valor = ficha.metadado(nome);
		return valor == null ? "" : valor.trim();
	}
}
