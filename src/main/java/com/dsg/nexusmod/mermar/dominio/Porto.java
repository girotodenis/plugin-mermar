package com.dsg.nexusmod.mermar.dominio;

import java.util.Objects;

/**
 * Porto do tabuleiro com nacionalidade, ficha de demanda e carta de
 * modificação associadas. Os dados de origem permanecem em placeholder até o
 * catálogo oficial do mapa ser disponibilizado (seção 19 das regras).
 */
public record Porto(String id, String nome, String zonaId, Nacao nacao, Ficha demanda, Carta modificacao,
		boolean placeholder, TipoModificacao tipoModificacao) {

	public Porto {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("id do porto é obrigatório");
		}
		if (nome == null || nome.isBlank()) {
			throw new IllegalArgumentException("nome do porto é obrigatório");
		}
		if (zonaId == null || zonaId.isBlank()) {
			throw new IllegalArgumentException("zona do porto é obrigatória");
		}
		Objects.requireNonNull(nacao, "nação do porto é obrigatória");
	}

	public Porto(String id, String nome, String zonaId, Nacao nacao, Ficha demanda, Carta modificacao,
			boolean placeholder) {
		this(id, nome, zonaId, nacao, demanda, modificacao, placeholder, null);
	}

	public Porto(String id, String nome, String zonaId, Nacao nacao, boolean placeholder) {
		this(id, nome, zonaId, nacao, null, null, placeholder, null);
	}

	public boolean possuiDemanda() {
		return demanda != null;
	}

	public boolean possuiModificacao() {
		return modificacao != null || tipoModificacao != null;
	}

	public Porto comDemanda(Ficha novaDemanda) {
		return new Porto(id, nome, zonaId, nacao, novaDemanda, modificacao, placeholder, tipoModificacao);
	}

	public Porto comModificacao(Carta novaModificacao, TipoModificacao novoTipo) {
		return new Porto(id, nome, zonaId, nacao, demanda, novaModificacao, placeholder, novoTipo);
	}

	public Porto comNacao(Nacao novaNacao) {
		return new Porto(id, nome, zonaId, novaNacao, demanda, modificacao, placeholder, tipoModificacao);
	}

	public Porto comNome(String novoNome) {
		return new Porto(id, novoNome, zonaId, nacao, demanda, modificacao, placeholder, tipoModificacao);
	}
}
