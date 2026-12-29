package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

/**
 * Missão "Reunir informação" ({@code REUNIR_INFORMACAO}): ação de porto de
 * Havana (P01) a Nassau (P02).
 *
 * <p>Estratégia sem estado e sem hooks próprios. A reivindicação testa
 * Influência; a conclusão genérica de {@code ACAO_PORTO} em P02 paga 10 ouros
 * e concede 1 rumor secreto ({@code recompensa-rumor=1}), sujeita ao limite de
 * rumores e ao baralho de rumores.</p>
 */
public enum ReunirInformacao implements EfeitoMissao {
	INSTANCIA;
}
