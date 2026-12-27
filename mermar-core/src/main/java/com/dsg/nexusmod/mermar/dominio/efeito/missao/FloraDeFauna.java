package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

/**
 * Missão "Flora de fauna" ({@code FLORA_DE_FAUNA}): rastreio na zona
 * marítima de Bridgetown (Z14).
 *
 * <p>Estratégia sem estado e sem hooks próprios. A reivindicação em P06 testa
 * Influência; a conclusão genérica de {@code RASTREAR_NO_MAR} em Z14 concede
 * {@code recompensa-por-sucesso × sucessos} (5 ouros por sucesso no catálogo).
 * A falha encerra/descarta a missão, salvo {@code mantem-em-falha}.</p>
 */
public enum FloraDeFauna implements EfeitoMissao {
	INSTANCIA;
}
