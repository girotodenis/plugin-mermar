package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

/**
 * Missão "Contrabando de armas" ({@code CONTRABANDO_DE_ARMAS}): transporte de
 * armas de Curaçao (P14) a Trinidad (P16) em ação de porto.
 *
 * <p>Estratégia sem estado e sem hooks próprios. A reivindicação em P14 testa
 * Influência; a conclusão genérica em P16 paga
 * {@code recompensa-por-espaco-carga × capacidadeDeCarga} (5 ouros por espaço
 * de carga no catálogo) e concede glória pela conclusão. Restrições de carga e
 * armas descritas no texto não são modeladas.</p>
 */
public enum ContrabandoDeArmas implements EfeitoMissao {
	INSTANCIA;
}
