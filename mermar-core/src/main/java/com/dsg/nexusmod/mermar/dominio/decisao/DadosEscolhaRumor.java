package com.dsg.nexusmod.mermar.dominio.decisao;

import java.util.List;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.Carta;

/** Dados imutáveis necessários para continuar uma escolha de efeito de rumor. */
public record DadosEscolhaRumor(List<Carta> cartasDesenhadas) {

	public DadosEscolhaRumor {
		// Lista defensiva e imutável; nulo é tratado como lista vazia.
		cartasDesenhadas = List.copyOf(Objects.requireNonNullElse(cartasDesenhadas, List.of()));
	}

	/**
	 * Instância sem cartas desenhadas.
	 *
	 * @return dados vazios
	 */
	public static DadosEscolhaRumor vazios() {
		return new DadosEscolhaRumor(List.of());
	}
}
