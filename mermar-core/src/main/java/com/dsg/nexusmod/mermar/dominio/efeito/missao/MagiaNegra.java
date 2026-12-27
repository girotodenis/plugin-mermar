package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

/**
 * Missão "Magia negra" ({@code MAGIA_NEGRA}): transporte de passageira de
 * Petit-Goâve (P02) a Petite Goave (P05).
 *
 * <p>Estratégia sem estado e sem hooks próprios. A reivindicação em P02 testa
 * Influência; a conclusão genérica de {@code TRANSPORTE_ENTRE_PORTOS} em P05
 * paga 5 ouros, concede 2 cartas de carga ({@code recompensa-carga}) e 1 rumor
 * secreto ({@code recompensa-rumor}), respeitando limites e baralhos. Os
 * testes de Liderança por zona descritos no texto não são executados pelo
 * domínio da missão.</p>
 */
public enum MagiaNegra implements EfeitoMissao {
	INSTANCIA;
}
