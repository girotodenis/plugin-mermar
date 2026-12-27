package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

/**
 * Missão "Mate a escória pirata" ({@code MATE_A_ESCORIA_PIRATA}): derrotar um
 * pirata (jogador ou NPC) a partir de Port Royal (P10).
 *
 * <p>Estratégia sem estado. A conclusão genérica de {@code DERROTAR_PIRATA}
 * ocorre ao derrotar jogador ou NPC pirata e paga 10 ouros adicionais ao
 * prêmio do pirata. A missão não dispara o rumor
 * {@code UM_EMPREGADOR_DESESPERADO} após a conclusão (ver
 * {@link #permiteAcionarEmpregadorDesesperado}). Não exige teste na
 * reivindicação.</p>
 */
public enum MateAEscoriaPirata implements EfeitoMissao {
	INSTANCIA;

	/**
	 * Impede o acionamento do rumor secreto "Um empregador desesperado" após a
	 * conclusão desta missão.
	 *
	 * @return sempre {@code false}
	 */
	@Override
	public boolean permiteAcionarEmpregadorDesesperado() {
		return false;
	}
}
