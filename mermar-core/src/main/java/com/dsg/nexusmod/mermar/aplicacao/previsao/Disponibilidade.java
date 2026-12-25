package com.dsg.nexusmod.mermar.aplicacao.previsao;

/** Resultado de uma previsão de disponibilidade: nunca altera o jogo. */
public record Disponibilidade(boolean disponivel, String codigo, String motivo) {

	public Disponibilidade {
		codigo = codigo == null ? "" : codigo;
		motivo = motivo == null ? "" : motivo;
	}

	public static Disponibilidade ok() {
		return new Disponibilidade(true, "", "");
	}

	public static Disponibilidade bloqueado(String codigo, String motivo) {
		return new Disponibilidade(false, codigo, motivo == null ? "" : motivo);
	}

	public String motivoOuVazio() {
		return disponivel ? "" : motivo;
	}
}
