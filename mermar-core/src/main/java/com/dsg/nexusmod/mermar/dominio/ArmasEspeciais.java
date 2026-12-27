package com.dsg.nexusmod.mermar.dominio;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeSet;

/**
 * Regras das armas especiais (seção 13.3): ganchos, tiros de corrente e tiros
 * de estilhaços. O catálogo oficial está em transcrição provisória; o tipo é
 * lido dos metadados estruturados ({@code arma-tipo}/efeito) e id/texto ficam
 * apenas como fallback legado de fixtures.
 */
public final class ArmasEspeciais {

	public enum Tipo {
		GANCHOS("Ganchos", "Após a disputa em que escolheu abordar, permite repetir qualquer quantidade de dados"),
		TIROS_DE_CORRENTE("Tiros de corrente", "Após rolar localizações, direciona sucessos aos mastros"),
		TIROS_DE_ESTILHACOS("Tiros de estilhaços",
				"Após rolar localizações, direciona sucessos à tripulação");

		private final String rotulo;
		private final String descricao;

		Tipo(String rotulo, String descricao) {
			this.rotulo = rotulo;
			this.descricao = descricao;
		}

		public String rotulo() {
			return rotulo;
		}

		public String descricao() {
			return descricao;
		}

		/**
		 * Local de impacto para onde os sucessos são redirecionados após a rolagem
		 * de localizações; {@code null} quando o tipo não redireciona (ganchos).
		 */
		public LocalImpacto localRedirecionado() {
			return switch (this) {
				case GANCHOS -> null;
				case TIROS_DE_CORRENTE -> LocalImpacto.MASTROS;
				case TIROS_DE_ESTILHACOS -> LocalImpacto.TRIPULACAO;
			};
		}
	}

	private ArmasEspeciais() {
	}

	/** Classifica somente pelos metadados estruturados do catálogo, sem inferir por id/texto. */
	public static Optional<Tipo> classificarEstruturado(Carta carta) {
		if (carta == null) {
			return Optional.empty();
		}
		return classificarDetalhes(carta.detalhes());
	}

	/**
	 * Classifica o tipo da arma a partir dos detalhes da carta, priorizando o
	 * campo estruturado {@code tipoArma} e caindo para o código do efeito.
	 *
	 * @param detalhes detalhes da carta; {@code null} resulta em vazio
	 * @return tipo identificado, se houver
	 */
	public static Optional<Tipo> classificarDetalhes(DetalhesCarta detalhes) {
		if (detalhes == null) {
			return Optional.empty();
		}
		Optional<Tipo> porTipoOficial = classificarTexto(detalhes.tipoArma());
		if (porTipoOficial.isPresent()) {
			return porTipoOficial;
		}
		return classificarTexto(detalhes.efeito().codigo());
	}

	/** Prontidão provisória: arma com tipo estruturado pode ser comprada e usada. */
	public static boolean possuiDadosProvisorios(Carta carta) {
		return classificarEstruturado(carta).isPresent();
	}

	/**
	 * Classificação permissiva (fallback legado): tenta metadados estruturados,
	 * depois id e por fim o texto da carta. Preferir {@link #classificarEstruturado}.
	 *
	 * @param carta carta a classificar
	 * @return tipo identificado, se houver
	 */
	public static Optional<Tipo> classificar(Carta carta) {
		if (carta == null) {
			return Optional.empty();
		}
		Optional<Tipo> estruturado = classificarEstruturado(carta);
		if (estruturado.isPresent()) {
			return estruturado;
		}
		Optional<Tipo> porId = classificarTexto(carta.id());
		if (porId.isPresent()) {
			return porId;
		}
		return classificarTexto(carta.texto());
	}

	/** Classifica pelo identificador textual da arma usando as palavras-chave de tipo. */
	public static Optional<Tipo> classificarId(String armaId) {
		return classificarTexto(armaId);
	}

	/**
	 * Classifica um texto normalizado (sem acentos, minúsculo) por palavras-chave:
	 * gancho/hook, corrente/chain e estilhaço/grape/metralha.
	 *
	 * @param texto texto livre a inspecionar
	 * @return tipo identificado ou vazio
	 */
	public static Optional<Tipo> classificarTexto(String texto) {
		if (texto == null || texto.isBlank()) {
			return Optional.empty();
		}
		String normalizado = normalizar(texto);
		if (normalizado.contains("gancho") || normalizado.contains("hook")) {
			return Optional.of(Tipo.GANCHOS);
		}
		if (normalizado.contains("corrente") || normalizado.contains("chain")) {
			return Optional.of(Tipo.TIROS_DE_CORRENTE);
		}
		if (normalizado.contains("estilha") || normalizado.contains("grape") || normalizado.contains("metralh")) {
			return Optional.of(Tipo.TIROS_DE_ESTILHACOS);
		}
		return Optional.empty();
	}

	private static String normalizar(String texto) {
		String semAcento = Normalizer.normalize(texto, Normalizer.Form.NFD)
				.replaceAll("\\p{M}", "");
		return semAcento.toLowerCase(Locale.ROOT);
	}

	/** Repete os dados nos índices informados (0-based) sem alterar os demais. */
	public static TestePericia repetirDados(TestePericia original, Collection<Integer> indices, Dado dado) {
		Objects.requireNonNull(original, "teste original é obrigatório");
		Objects.requireNonNull(dado, "dado é obrigatório");
		TreeSet<Integer> escolhidos = new TreeSet<>();
		if (indices != null) {
			for (Integer indice : indices) {
				if (indice == null) {
					continue;
				}
				if (indice < 0 || indice >= original.quantidadeDados()) {
					throw new IllegalArgumentException("Índice de dado inválido para repetição: " + indice);
				}
				escolhidos.add(indice);
			}
		}
		List<FaceDado> faces = new ArrayList<>(original.rolagem().dados());
		if (escolhidos.isEmpty()) {
			return original;
		}
		Rolagem novas = dado.rolar(escolhidos.size());
		int posicao = 0;
		for (Integer indice : escolhidos) {
			faces.set(indice, novas.dados().get(posicao++));
		}
		return new TestePericia(original.id(), original.jogadorId(), original.pericia(), original.valorPericia(),
				original.modificadores(), original.criterio(), original.contexto(), original.quantidadeDados(),
				new Rolagem(faces));
	}

	/** Repete todos os dados do teste com o dado informado (efeito dos ganchos). */
	public static TestePericia repetirTodos(TestePericia original, Dado dado) {
		return repetirDados(original, todosOsIndices(original.quantidadeDados()), dado);
	}

	private static List<Integer> todosOsIndices(int quantidade) {
		List<Integer> indices = new ArrayList<>(quantidade);
		for (int i = 0; i < quantidade; i++) {
			indices.add(i);
		}
		return indices;
	}
}
