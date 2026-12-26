package com.dsg.nexusmod.mermar.aplicacao.rota;

/** Tarefa agendada cancelável; o núcleo não conhece temporizadores de UI. */
public interface Agendamento {

	void cancelar();

	static Agendamento nenhum() {
		return () -> {
		};
	}
}
