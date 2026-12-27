package com.dsg.nexusmod.mermar.dominio;

import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Ícone de ativação de NPC impresso em uma carta de evento. Navais são
 * identificados pela nação; piratas, pela embarcação (escuna ou fragata).
 */
public record AtivacaoNpc(CategoriaNpc categoria, Nacao nacao, TipoNavio embarcacao, Direcao direcao) {

	public AtivacaoNpc {
		Objects.requireNonNull(categoria, "categoria do NPC é obrigatória");
		Objects.requireNonNull(direcao, "direção do ícone é obrigatória");
		if (categoria == CategoriaNpc.NAVAL) {
			if (nacao == null || nacao == Nacao.DESCONHECIDA) {
				throw new IllegalArgumentException("Ativação naval exige nação conhecida");
			}
			if (embarcacao != null && embarcacao != TipoNavio.FRAGATA && embarcacao != TipoNavio.MAN_O_WAR) {
				throw new IllegalArgumentException("Navio naval inválido: " + embarcacao);
			}
		} else {
			if (embarcacao != TipoNavio.ESCUNA && embarcacao != TipoNavio.FRAGATA) {
				throw new IllegalArgumentException("Navio pirata NPC deve ser ESCUNA ou FRAGATA");
			}
		}
	}

	/** Ícone de ativação de um NPC naval identificado pela nação. */
	public static AtivacaoNpc naval(Nacao nacao, Direcao direcao) {
		return new AtivacaoNpc(CategoriaNpc.NAVAL, nacao, null, direcao);
	}

	/** Ícone de ativação de um NPC pirata identificado pela embarcação (escuna ou fragata). */
	public static AtivacaoNpc pirata(TipoNavio embarcacao, Direcao direcao) {
		return new AtivacaoNpc(CategoriaNpc.PIRATA, Nacao.DESCONHECIDA, embarcacao, direcao);
	}

	/** Chave canônica do NPC ativado (ex.: {@code NAVAL:FRANCA} ou {@code PIRATA:ESCUNA}). */
	public String chaveNpc() {
		return chaveNpc(categoria, nacao, embarcacao);
	}

	/**
	 * Compõe a chave canônica do NPC: navais usam a nação; piratas, a embarcação.
	 *
	 * @param categoria categoria do NPC
	 * @param nacao nação (usada apenas para navais)
	 * @param embarcacao embarcação (usada apenas para piratas)
	 * @return chave canônica do NPC
	 */
	public static String chaveNpc(CategoriaNpc categoria, Nacao nacao, TipoNavio embarcacao) {
		if (categoria == CategoriaNpc.NAVAL) {
			return "NAVAL:" + nacao.name();
		}
		return "PIRATA:" + embarcacao.name();
	}

	public ObjetoJson paraJson() {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("categoria", categoria.name())
				.put("direcao", direcao.name())
				.put("letra", String.valueOf(direcao.letra()));
		if (nacao != null && nacao != Nacao.DESCONHECIDA) {
			builder.put("nacao", nacao.name());
		}
		if (embarcacao != null) {
			builder.put("embarcacao", embarcacao.name());
		}
		return builder.build();
	}
}
