package com.dsg.nexusmod.mermar.dominio.efeito.evento;

import com.dsg.nexusmod.mermar.dominio.Evento;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoEvento;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeito;

/**
 * Carta EVENTO {@code FORTE_NO_CRIME}.
 *
 * <p>Aumenta em 1 nível as recompensas existentes de Inglaterra e Holanda de
 * todos os jogadores, com motivo {@code EVENTO_FORTE_NO_CRIME}. Apenas nações
 * em que o jogador já possui recompensa são incrementadas. Sem tabuleiro, o
 * laço é interrompido e nada é alterado. Estratégia sem estado.</p>
 */
public enum ForteNoCrime implements EfeitoEvento {
	INSTANCIA;

	/**
	 * Incrementa as recompensas inglesas e holandesas existentes.
	 *
	 * @param contexto contrato de estado da partida
	 * @param evento   carta de evento resolvida
	 * @return resultado aplicado com o total de aumentos no detalhe
	 */
	@Override
	public ResultadoEfeito aplicar(ContextoEfeitoEvento contexto, Evento evento) {
		int aumentos = 0;
		for (String jogador : contexto.jogadores()) {
			if (!contexto.possuiTabuleiro()) {
				break;
			}
			if (contexto.recompensaDe(jogador, Nacao.INGLATERRA) > 0) {
				contexto.adicionarRecompensa(jogador, Nacao.INGLATERRA, 1, "EVENTO_FORTE_NO_CRIME");
				aumentos++;
			}
			if (contexto.recompensaDe(jogador, Nacao.HOLANDA) > 0) {
				contexto.adicionarRecompensa(jogador, Nacao.HOLANDA, 1, "EVENTO_FORTE_NO_CRIME");
				aumentos++;
			}
		}
		return new ResultadoEfeito(true, false,
				"Recompensas inglesas e holandesas existentes aumentadas (" + aumentos + " aumento(s))");
	}
}
