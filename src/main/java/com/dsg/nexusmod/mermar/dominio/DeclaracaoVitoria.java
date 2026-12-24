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

	public enum Desempate {
		NENHUM, GLORIA_PUBLICA, OURO_ENTERRADO, VENCEDORES_CONJUNTOS
	}

	public record Pontuacao(String jogadorId, int gloriaPublica, int ouroEnterrado) {

		public Pontuacao {
			if (jogadorId == null || jogadorId.isBlank()) {
				throw new IllegalArgumentException("jogador é obrigatório");
			}
			if (gloriaPublica < 0 || ouroEnterrado < 0) {
				throw new IllegalArgumentException("Pontuações não podem ser negativas");
			}
		}

		public int pontosSecretos() {
			return OuroEnterrado.pontosSecretos(ouroEnterrado);
		}

		public int pontosTotais() {
			return gloriaPublica + pontosSecretos();
		}

		public boolean atingiuMeta(int meta) {
			return pontosTotais() >= meta;
		}
	}

	public record Resultado(Desempate desempate, List<String> vencedores, List<Pontuacao> pontuacoes,
			int meta) {

		public Resultado {
			Objects.requireNonNull(desempate, "desempate é obrigatório");
			vencedores = List.copyOf(vencedores == null ? List.of() : vencedores);
			pontuacoes = List.copyOf(pontuacoes == null ? List.of() : pontuacoes);
		}

		public boolean houveVencedor() {
			return !vencedores.isEmpty();
		}
	}

	private DeclaracaoVitoria() {
	}

	public static boolean elegivel(int gloriaPublica, int ouroEnterrado) {
		return elegivel(gloriaPublica, ouroEnterrado, META_PADRAO);
	}

	public static boolean elegivel(int gloriaPublica, int ouroEnterrado, int meta) {
		return pontosTotais(gloriaPublica, ouroEnterrado) >= meta;
	}

	public static boolean podeDeclarar(int gloriaPublica, int ouroEnterrado) {
		return elegivel(gloriaPublica, ouroEnterrado);
	}

	public static boolean podeDeclarar(int gloriaPublica, int ouroEnterrado, int meta) {
		return elegivel(gloriaPublica, ouroEnterrado, meta);
	}

	public static int pontosTotais(int gloriaPublica, int ouroEnterrado) {
		return Math.max(0, gloriaPublica) + OuroEnterrado.pontosSecretos(ouroEnterrado);
	}

	public static Resultado resolver(List<Pontuacao> pontuacoes) {
		return resolver(pontuacoes, META_PADRAO);
	}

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
		List<String> vencedores = new ArrayList<>();
		for (Pontuacao pontuacao : porEnterrado) {
			vencedores.add(pontuacao.jogadorId());
		}
		return new Resultado(Desempate.VENCEDORES_CONJUNTOS, vencedores, copia, meta);
	}
}
