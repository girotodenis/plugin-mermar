package com.dsg.nexusmod.mermar.aplicacao.previsao;

/**
 * Resultado de uma previsão de disponibilidade: nunca altera o jogo. Quando
 * bloqueado, carrega um código estável (ex.: {@code FORA_DO_TURNO}) e um
 * motivo legível para a interface; quando disponível, ambos ficam vazios.
 */
public record Disponibilidade(boolean disponivel, String codigo, String motivo) {

	public Disponibilidade {
		codigo = codigo == null ? "" : codigo;
		motivo = motivo == null ? "" : motivo;
	}

	/** Resultado disponível (código/motivo vazios). */
	public static Disponibilidade ok() {
		return new Disponibilidade(true, "", "");
	}

	/** Resultado bloqueado com código e motivo (motivo nulo vira vazio). */
	public static Disponibilidade bloqueado(String codigo, String motivo) {
		return new Disponibilidade(false, codigo, motivo == null ? "" : motivo);
	}

	/** Motivo apenas quando bloqueado; vazio se disponível. */
	public String motivoOuVazio() {
		return disponivel ? "" : motivo;
	}
}
