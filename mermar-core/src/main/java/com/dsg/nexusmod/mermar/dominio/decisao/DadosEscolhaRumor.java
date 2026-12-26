package com.dsg.nexusmod.mermar.dominio.decisao;

import java.util.List;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.Carta;

/** Dados imutáveis necessários para continuar uma escolha de efeito de rumor. */
public record DadosEscolhaRumor(List<Carta> cartasDesenhadas) {

	public DadosEscolhaRumor {
		cartasDesenhadas = List.copyOf(Objects.requireNonNullElse(cartasDesenhadas, List.of()));
	}

	public static DadosEscolhaRumor vazios() {
		return new DadosEscolhaRumor(List.of());
	}
}
