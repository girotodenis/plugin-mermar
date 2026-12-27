package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

/**
 * Missão "Transporte de prisioneiro" ({@code TRANSPORTE_DE_PRISIONEIRO}):
 * transporte de Port Royal (P09) a Nassau (P01).
 *
 * <p>Estratégia sem estado e sem hooks próprios. A reivindicação em P09 testa
 * Influência; a conclusão genérica de {@code TRANSPORTE_ENTRE_PORTOS} em P01
 * paga 10 ouros do catálogo. Frequência, duração, proteção e custos
 * descritos no texto permanecem pendências de catálogo.</p>
 */
public enum TransporteDePrisioneiro implements EfeitoMissao {
	INSTANCIA;
}
