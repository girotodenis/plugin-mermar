package com.dsg.nexusmod.mermar.dominio;

/**
 * Forma documentada de conclusão de uma missão. Os valores além de
 * {@link #ACAO_PORTO} ainda não possuem automatização confirmada: as cartas
 * permanecem placeholder até a conferência da Sessão 00/CM-06.
 */
public enum TipoConclusaoMissao {
	ACAO_PORTO,
	RASTREAR_NO_MAR,
	DERROTAR_EMBARCACAO,
	DERROTAR_PIRATA,
	ATAQUE_MERCANTE,
	COMBATE_TRIPULACAO,
	VENDA,
	TRANSPORTE_ENTRE_PORTOS,
	SEQUENCIA_DE_TESTES,
	CONTAGEM_DE_BONUS,
	PROGRESSO_EM_PORTOS
}
