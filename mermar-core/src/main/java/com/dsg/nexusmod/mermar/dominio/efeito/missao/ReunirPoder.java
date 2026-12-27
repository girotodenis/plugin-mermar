package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

/**
 * Missão "Reunir poder" ({@code REUNIR_PODER}): derrotar uma embarcação
 * naval (P04).
 *
 * <p>Estratégia sem estado e sem hooks próprios. A conclusão genérica de
 * {@code DERROTAR_EMBARCACAO} ocorre ao derrotar pirata/embarcação; não há
 * ouro de missão no catálogo, mas a conclusão concede a glória/carta de glória
 * padrão. O uso do navio Alerta Pirata e a retomada do próprio navio
 * permanecem pendências de catálogo.</p>
 */
public enum ReunirPoder implements EfeitoMissao {
	INSTANCIA;
}
