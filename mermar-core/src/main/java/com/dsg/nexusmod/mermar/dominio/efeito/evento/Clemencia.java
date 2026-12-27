package com.dsg.nexusmod.mermar.dominio.efeito.evento;

import com.dsg.nexusmod.mermar.dominio.Evento;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoEvento;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeito;

/**
 * Carta EVENTO {@code CLEMENCIA}.
 *
 * <p>Habilita o perdão livre no próximo turno de cada capitão: comando livre que
 * custa 5 ouros e remove no máximo 1 recompensa, uma vez por jogador por carta.
 * O efeito executado aqui é apenas informativo; a execução real fica no fluxo
 * externo da partida. Estratégia sem estado.</p>
 */
public enum Clemencia implements EfeitoEvento {
	INSTANCIA;

	/**
	 * Sinaliza a disponibilidade do perdão de Clemência na rodada.
	 *
	 * @param contexto contrato de estado da partida
	 * @param evento   carta de evento resolvida
	 * @return resultado aplicado com o detalhe do custo e limite do perdão
	 */
	@Override
	public ResultadoEfeito aplicar(ContextoEfeitoEvento contexto, Evento evento) {
		return new ResultadoEfeito(true, false,
				"Perdão disponível no próximo turno de cada capitão (custo 5 ouros, no máximo 1 recompensa)");
	}
}
