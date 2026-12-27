package com.dsg.nexusmod.mermar.aplicacao.fluxo;

/**
 * Etapa de apresentação derivada do estado autorizado da partida. A ordem
 * descreve a prioridade da decisão de fluxo (seleção de evento, glória, draft,
 * capitães, combate, ataque mercante, resumo e tabuleiro); {@link #ENCERRADA}
 * indica fim de partida.
 */
public enum EtapaFluxo {
	TABULEIRO,
	SELECAO_EVENTO,
	RESOLUCAO_GLORIA,
	DRAFT,
	SELECAO_CAPITAES,
	COMBATE,
	ATAQUE_MERCANTE,
	FEEDBACK_EVENTO,
	RESUMO_INICIO_TURNO,
	ENCERRADA
}
