package com.dsg.nexusmod.mermar.dominio;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Regras da declaração de vitória (seção 17.1): a meta padrão é 10 pontos
 * somando glória pública e pontos secretos do ouro enterrado. Ao fim da
 * rodada, entre os jogadores que atingiram a meta, vence primeiro quem tiver
 * mais glória pública; depois, mais ouro enterrado; persistindo empate, há
 * vencedores conjuntos.
 */
public final class DeclaracaoVitoria {

	public static final int META_PADRAO = OuroEnterrado.META_PADRAO;

	/** Critério que decidiu a vitória; {@code NENHUM} quando há zero ou um elegível. */
	public enum Desempate {
		/** Sem necessidade de desempate (nenhum ou único elegível). */
		NENHUM,
		/** Desempatado pela maior glória pública. */
		GLORIA_PUBLICA,
		/** Desempatado pelo maior valor de ouro enterrado. */
		OURO_ENTERRADO,
		/** Persistiu o empate; todos os remanescentes vencem. */
		VENCEDORES_CONJUNTOS
	}

	/**
	 * Pontuação de um jogador na declaração de vitória: glória pública mais os
	 * pontos secretos derivados do ouro enterrado.
	 *
	 * @param jogadorId identificador do jogador
	 * @param gloriaPublica pontos de glória pública (não negativo)
	 * @param ouroEnterrado ouro enterrado em pontos (não negativo)
	 */
	public record Pontuacao(String jogadorId, int gloriaPublica, int ouroEnterrado) {

		public Pontuacao {
			if (jogadorId == null || jogadorId.isBlank()) {
				throw new IllegalArgumentException("jogador é obrigatório");
			}
			if (gloriaPublica < 0 || ouroEnterrado < 0) {
				throw new IllegalArgumentException("Pontuações não podem ser negativas");
			}
		}

		/** Pontos secretos convertidos a partir do ouro enterrado. */
		public int pontosSecretos() {
			return OuroEnterrado.pontosSecretos(ouroEnterrado);
		}

		/** Total de pontos: glória pública mais pontos secretos. */
		public int pontosTotais() {
			return gloriaPublica + pontosSecretos();
		}

		/** Indica se o jogador atingiu a meta informada de pontos totais. */
		public boolean atingiuMeta(int meta) {
			return pontosTotais() >= meta;
		}
	}

	/**
	 * Resultado da declaração de vitória: critério de desempate aplicado,
	 * vencedores (vazio quando ninguém atingiu a meta), pontuações consideradas e
	 * a meta avaliada.
	 */
	public record Resultado(Desempate desempate, List<String> vencedores, List<Pontuacao> pontuacoes,
			int meta) {

		public Resultado {
			Objects.requireNonNull(desempate, "desempate é obrigatório");
			vencedores = List.copyOf(vencedores == null ? List.of() : vencedores);
			pontuacoes = List.copyOf(pontuacoes == null ? List.of() : pontuacoes);
		}

		/** Indica se houve pelo menos um vencedor. */
		public boolean houveVencedor() {
			return !vencedores.isEmpty();
		}
	}

	private DeclaracaoVitoria() {
	}

	/** Indica se a pontuação atinge a meta padrão ({@link #META_PADRAO}). */
	public static boolean elegivel(int gloriaPublica, int ouroEnterrado) {
		return elegivel(gloriaPublica, ouroEnterrado, META_PADRAO);
	}

	/** Indica se a pontuação atinge a meta informada. */
	public static boolean elegivel(int gloriaPublica, int ouroEnterrado, int meta) {
		return pontosTotais(gloriaPublica, ouroEnterrado) >= meta;
	}

	/** Alias de {@link #elegivel(int, int)} usando a meta padrão. */
	public static boolean podeDeclarar(int gloriaPublica, int ouroEnterrado) {
		return elegivel(gloriaPublica, ouroEnterrado);
	}

	/** Alias de {@link #elegivel(int, int, int)} para a meta informada. */
	public static boolean podeDeclarar(int gloriaPublica, int ouroEnterrado, int meta) {
		return elegivel(gloriaPublica, ouroEnterrado, meta);
	}

	/** Soma glória pública (saturada em zero) aos pontos secretos do ouro enterrado. */
	public static int pontosTotais(int gloriaPublica, int ouroEnterrado) {
		return Math.max(0, gloriaPublica) + OuroEnterrado.pontosSecretos(ouroEnterrado);
	}

	/** Resolve a declaração de vitória com a meta padrão. */
	public static Resultado resolver(List<Pontuacao> pontuacoes) {
		return resolver(pontuacoes, META_PADRAO);
	}

	/**
	 * Resolve a declaração de vitória: filtra os elegíveis pela meta e, havendo
	 * empate, aplica em ordem: maior glória pública, maior ouro enterrado e, por
	 * fim, vencedores conjuntos.
	 *
	 * @param pontuacoes pontuações dos jogadores (pode ser {@code null})
	 * @param meta meta de pontos totais
	 * @return o resultado com vencedores e critério de desempate
	 */
	public static Resultado resolver(List<Pontuacao> pontuacoes, int meta) {
		List<Pontuacao> copia = List.copyOf(pontuacoes == null ? List.of() : pontuacoes);
		List<Pontuacao> elegiveis = copia.stream().filter(p -> p.atingiuMeta(meta)).toList();
		if (elegiveis.isEmpty()) {
			return new Resultado(Desempate.NENHUM, List.of(), copia, meta);
		}
		if (elegiveis.size() == 1) {
			return new Resultado(Desempate.NENHUM, List.of(elegiveis.get(0).jogadorId()), copia, meta);
		}
		int maiorPublica = elegiveis.stream().mapToInt(Pontuacao::gloriaPublica).max().orElse(0);
		List<Pontuacao> porPublica = elegiveis.stream()
				.filter(p -> p.gloriaPublica() == maiorPublica).toList();
		if (porPublica.size() == 1) {
			return new Resultado(Desempate.GLORIA_PUBLICA, List.of(porPublica.get(0).jogadorId()), copia,
					meta);
		}
		int maiorEnterrado = porPublica.stream().mapToInt(Pontuacao::ouroEnterrado).max().orElse(0);
		List<Pontuacao> porEnterrado = porPublica.stream()
				.filter(p -> p.ouroEnterrado() == maiorEnterrado).toList();
		if (porEnterrado.size() == 1) {
			return new Resultado(Desempate.OURO_ENTERRADO, List.of(porEnterrado.get(0).jogadorId()), copia,
					meta);
		}
		// Empate persistente: todos os remanescentes vencem conjuntamente.
		List<String> vencedores = new ArrayList<>();
		for (Pontuacao pontuacao : porEnterrado) {
			vencedores.add(pontuacao.jogadorId());
		}
		return new Resultado(Desempate.VENCEDORES_CONJUNTOS, vencedores, copia, meta);
	}
}
