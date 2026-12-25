package com.dsg.nexusmod.mermar.aplicacao.rota;

/**
 * Porta de agenda/relógio injetada no coordenador de rota. Adaptadores de
 * apresentação podem usar temporizador Swing/EDT; testes usam agenda
 * determinística.
 */
@FunctionalInterface
public interface Agendador {

	Agendamento agendar(long atrasoMs, Runnable tarefa);
}
