package com.dsg.nexusmod.mermar.aplicacao.fluxo;

/**
 * Efeito colateral de apresentação resultante da transição de fluxo. Fechar
 * seleção/draft/capitães indica telas temporárias a encerrar; marcar encerrada
 * sinaliza partida concluída; restaurar/limpar são utilitários de retorno ao
 * tabuleiro.
 */
public enum EfeitoFluxo {
	FECHAR_SELECAO_EVENTO,
	FECHAR_DRAFT,
	FECHAR_SELECAO_CAPITAES,
	FECHAR_FEEDBACK_EVENTO,
	RESTAURAR_TABULEIRO,
	LIMPAR_STATUS,
	MARCAR_ENCERRADA
}
