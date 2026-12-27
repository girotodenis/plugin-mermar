package com.dsg.nexusmod.mermar.dominio;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Valores iniciais das embarcações conforme
 * {@code docs/plano-plugin-mermar/plano-jogo/navios.md}. O caminho principal
 * consome o catálogo ({@code navios.xml}); os valores fixos permanecem apenas
 * como referência para NPCs e testes que não carregam um {@link Catalogo}.
 */
public final class NaviosIniciais {

	private NaviosIniciais() {
	}

	/**
	 * Cria uma embarcação de escolha inicial (escuna ou caravela) com valores de
	 * referência fixos.
	 *
	 * @throws IllegalArgumentException quando o tipo não é escolha inicial
	 */
	public static Navio criar(String id, TipoNavio tipo) {
		validarEscolhaInicial(tipo);
		return criarDoTipo(id, tipo);
	}

	/** Cria uma embarcação de escolha inicial usando os atributos do catálogo. */
	public static Navio criar(String id, TipoNavio tipo, Catalogo catalogo) {
		validarEscolhaInicial(tipo);
		return criarDoTipo(id, tipo, catalogo);
	}

	/** Cria qualquer embarcação catalogada em {@code navios.md}. */
	public static Navio criarDoTipo(String id, TipoNavio tipo) {
		Objects.requireNonNull(tipo, "tipo de embarcação é obrigatório");
		return switch (tipo) {
			case ESCUNA -> new Navio(id, tipo, 2, 2, 2, 1, 4, false);
			case CARAVELA -> new Navio(id, tipo, 3, 4, 1, 1, 2, false);
			case FRAGATA -> new Navio(id, tipo, 3, 3, 3, 3, 3, false);
			case GALEAO -> new Navio(id, tipo, 4, 5, 4, 4, 2, false);
			case MAN_O_WAR -> new Navio(id, tipo, 5, 3, 5, 5, 2, false);
			default -> throw new IllegalArgumentException("Embarcação sem atributos confirmados: " + tipo.rotulo());
		};
	}

	/** Cria a embarcação com os atributos do item de catálogo do tipo informado. */
	public static Navio criarDoTipo(String id, TipoNavio tipo, Catalogo catalogo) {
		Objects.requireNonNull(tipo, "tipo de embarcação é obrigatório");
		Objects.requireNonNull(catalogo, "catálogo é obrigatório");
		Navio modelo = catalogo.navioPorTipo(tipo)
				.orElseThrow(() -> new IllegalArgumentException(
						"Embarcação sem atributos no catálogo: " + tipo.rotulo()));
		if (!modelo.atributosProvisoriosAplicaveis()) {
			throw new IllegalStateException("Embarcação do catálogo sem atributos provisórios completos: "
					+ modelo.id());
		}
		return new Navio(id, tipo, modelo.rigidez(), modelo.carga(), modelo.tripulacao(), modelo.canhoes(),
				modelo.manobrabilidade(), modelo.placeholder(), modelo.miniaturas());
	}

	private static void validarEscolhaInicial(TipoNavio tipo) {
		Objects.requireNonNull(tipo, "tipo de embarcação é obrigatório");
		if (!tipo.escolhaInicial()) {
			throw new IllegalArgumentException("Embarcação não é escolha inicial: " + tipo.rotulo());
		}
	}

	/** Mapa imutável com o valor inicial de cada local de impacto derivado do navio. */
	public static Map<LocalImpacto, Integer> locaisImpacto(Navio navio) {
		Objects.requireNonNull(navio, "navio é obrigatório");
		EnumMap<LocalImpacto, Integer> valores = new EnumMap<>(LocalImpacto.class);
		for (LocalImpacto local : LocalImpacto.values()) {
			valores.put(local, navio.valorInicial(local));
		}
		return Collections.unmodifiableMap(valores);
	}
}
