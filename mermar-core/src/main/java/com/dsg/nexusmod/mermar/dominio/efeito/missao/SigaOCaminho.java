package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

/**
 * Missão "Siga o caminho" ({@code SIGA_O_CAMINHO}): rastreio de jogador
 * pirata a partir de Port Royal (P08).
 *
 * <p>Estratégia sem estado. A reivindicação em P08 não testa perícia; a
 * conclusão ocorre no rastreio bem-sucedido quando o alvo é um jogador pirata
 * ({@link #concluiRastreioPirata}) e paga 10 ouros do catálogo. A carta não
 * possui {@code conclusao-zona}:
 * {@link #permiteRastreioSemZonaConclusao} libera a validação de placeholder
 * de {@code Missao} para {@code RASTREAR_NO_MAR}. O encontro com navio naval
 * espanhol descrito no texto permanece pendência de catálogo.</p>
 */
public enum SigaOCaminho implements EfeitoMissao {
	INSTANCIA;

	/**
	 * Conclui a missão somente quando o rastreio tem sucesso, o alvo é um
	 * jogador e esse alvo é pirata.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador que rastreia
	 * @param missao missão ativa
	 * @param sucesso resultado do teste de rastreio
	 * @param alvoJogador se o alvo rastreado é um jogador
	 * @param alvoId identificador do alvo rastreado
	 * @return {@code true} quando as três condições de conclusão se satisfazem
	 */
	@Override
	public boolean concluiRastreioPirata(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			boolean sucesso, boolean alvoJogador, String alvoId) {
		return sucesso && alvoJogador && contexto.alvoEhPirata(alvoId);
	}

	/**
	 * Dispensa {@code conclusao-zona} no catálogo para esta missão de
	 * rastreio.
	 *
	 * @return sempre {@code true}
	 */
	@Override
	public boolean permiteRastreioSemZonaConclusao() {
		return true;
	}
}
