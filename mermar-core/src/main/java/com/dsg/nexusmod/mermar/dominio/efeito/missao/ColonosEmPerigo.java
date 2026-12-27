package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

/**
 * Missão "Colonos em perigo" ({@code COLONOS_EM_PERIGO}): combate de
 * tripulação em Santo Domingo (P07).
 *
 * <p>Estratégia sem estado e sem hooks próprios. A reivindicação testa
 * Influência e a conclusão genérica de {@code COMBATE_TRIPULACAO} ocorre ao
 * vencer o combate de tripulação, pagando 10 ouros do catálogo. Regras
 * específicas de sobrevivência e das atividades em Santo Domingo permanecem
 * pendências de catálogo.</p>
 */
public enum ColonosEmPerigo implements EfeitoMissao {
	INSTANCIA;
}
