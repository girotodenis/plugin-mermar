package com.dsg.nexusmod.mermar.aplicacao.fluxo;

/**
 * Ação de apresentação recomendada pela transição de fluxo. {@link #ABRIR}
 * abre uma tela/dedicada, {@link #ATUALIZAR} atualiza a já aberta,
 * {@link #MANTER} preserva a tela atual, {@link #FECHAR} indica que a
 * apresentação pode fechar telas temporárias e {@link #ATUALIZAR_GLORIA}
 * mantém a tela de glória ativa.
 */
public enum AcaoFluxo {
	NENHUMA,
	ABRIR,
	ATUALIZAR,
	MANTER,
	FECHAR,
	ATUALIZAR_GLORIA
}
