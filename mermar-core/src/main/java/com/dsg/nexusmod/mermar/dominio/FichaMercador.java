package com.dsg.nexusmod.mermar.dominio;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Dados estruturados de uma ficha de {@link TipoFicha#MERCADOR}. A ficha segue
 * {@code placeholder=true} até a conferência oficial; o encontro mercante pode
 * ser aberto provisoriamente quando há dados mínimos: nacionalidade impressa na
 * ficha ou revelada pela nacionalidade da zona do encontro (regra 10.2).
 */
public final class FichaMercador {

	/** Metadado que indica a origem da nacionalidade revelada no encontro. */
	public static final String META_NACIONALIDADE_REVELACAO = "nacionalidade-revelacao";
	/** A ficha não traz nacionalidade transcrita; a revelação usa a zona. */
	public static final String REVELACAO_ZONA = "zona";

	private FichaMercador() {
	}

	/** Indica se a ficha é do tipo mercador. */
	public static boolean ehMercador(Ficha ficha) {
		return ficha != null && ficha.tipo() == TipoFicha.MERCADOR;
	}

	/**
	 * Indica se a ficha de mercador instrui que a nacionalidade seja revelada
	 * pela zona do encontro (em vez de impressa na ficha).
	 */
	public static boolean revelaNacionalidadePelaZona(Ficha ficha) {
		return ehMercador(ficha)
				&& REVELACAO_ZONA.equalsIgnoreCase(valor(ficha, META_NACIONALIDADE_REVELACAO));
	}

	/**
	 * Nacionalidade conhecida no encontro: a impressa na ficha ou, quando o
	 * metadado manda revelar pela zona, a nacionalidade da zona. Vazio quando
	 * não há dados mínimos (nem ficha nem zona têm nacionalidade conhecida).
	 */
	public static Optional<Nacao> nacionalidadeRevelada(Ficha ficha, Nacao nacionalidadeZona) {
		if (!ehMercador(ficha)) {
			return Optional.empty();
		}
		if (ficha.nacionalidadeConhecida()) {
			return Optional.of(ficha.nacionalidade());
		}
		if (revelaNacionalidadePelaZona(ficha) && nacionalidadeZona != null
				&& nacionalidadeZona != Nacao.DESCONHECIDA) {
			return Optional.of(nacionalidadeZona);
		}
		return Optional.empty();
	}

	/**
	 * Nacionalidade provisória estável para fichas sem nacionalidade transcrita
	 * quando a zona do encontro também não informa nação (ex.: Mar do Caribe).
	 * Alterna entre as quatro nações conforme o número da ficha.
	 */
	public static Nacao nacionalidadeProvisoria(Ficha ficha) {
		if (ficha == null) {
			return Nacao.DESCONHECIDA;
		}
		if (ficha.nacionalidadeConhecida()) {
			return ficha.nacionalidade();
		}
		int numero = 0;
		String id = ficha.id();
		for (int i = 0; i < id.length(); i++) {
			char c = id.charAt(i);
			if (Character.isDigit(c)) {
				numero = numero * 10 + (c - '0');
			}
		}
		Nacao[] nacoes = { Nacao.ESPANHA, Nacao.INGLATERRA, Nacao.FRANCA, Nacao.HOLANDA };
		return nacoes[Math.floorMod(numero, nacoes.length)];
	}

	/**
	 * Indica se a ficha tem dados mínimos para abrir encontro/ataque mercante
	 * provisório, mesmo com o selo placeholder do catálogo.
	 */
	public static boolean efeitoProvisorioAplicavel(Ficha ficha, Nacao nacionalidadeZona) {
		return nacionalidadeRevelada(ficha, nacionalidadeZona).isPresent();
	}

	/** Pendências de conferência registradas no metadado {@code confirmacao-pendente}. */
	public static List<String> pendencias(Ficha ficha) {
		String valor = ficha == null ? "" : valor(ficha, "confirmacao-pendente");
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
