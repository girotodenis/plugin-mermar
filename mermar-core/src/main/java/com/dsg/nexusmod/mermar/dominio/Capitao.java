package com.dsg.nexusmod.mermar.dominio;

import java.util.Objects;

/** Capitão do jogo base com nacionalidade, porto de origem, perícias e habilidade especial. */
public record Capitao(String id, String nome, Nacao nacionalidade, String portoOrigem, Pericias pericias,
		String habilidadeEspecial, boolean placeholder, HabilidadeCapitao habilidade) {

	public Capitao {

		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("id do capitão é obrigatório");
		}
		if (nome == null || nome.isBlank()) {
			throw new IllegalArgumentException("nome do capitão é obrigatório");
		}
		Objects.requireNonNull(nacionalidade, "nacionalidade é obrigatória");
		if (portoOrigem == null || portoOrigem.isBlank()) {
			throw new IllegalArgumentException("porto de origem é obrigatório");
		}
		Objects.requireNonNull(pericias, "perícias são obrigatórias");
		if (habilidadeEspecial == null || habilidadeEspecial.isBlank()) {
			throw new IllegalArgumentException("habilidade especial é obrigatória");
		}
	}

	/** Construtor de conveniência sem a habilidade estruturada do capitão. */
	public Capitao(String id, String nome, Nacao nacionalidade, String portoOrigem, Pericias pericias,
			String habilidadeEspecial, boolean placeholder) {
		this(id, nome, nacionalidade, portoOrigem, pericias, habilidadeEspecial, placeholder, null);
	}

	/** Valor base da perícia do capitão, conforme suas perícias catalogadas. */
	public int valor(Pericia pericia) {
		return pericias.valor(pericia);
	}
}
