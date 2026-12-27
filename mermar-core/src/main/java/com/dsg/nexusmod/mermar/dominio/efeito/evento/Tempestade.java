package com.dsg.nexusmod.mermar.dominio.efeito.evento;

import com.dsg.nexusmod.mermar.dominio.Evento;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoEvento;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeito;

/**
 * Carta EVENTO {@code TEMPESTADE}.
 *
 * <p>Valida o parâmetro {@code intensidade} (deve ser maior que zero) e
 * informa a tempestade ativa até o fim da rodada. A intensidade vigente é o
 * máximo entre os eventos {@code TEMPESTADE} ativos (não soma), e a aplicação de
 * perda de ação no início do turno e de teste de Navegação no fim do turno é
 * feita pelo fluxo externo, considerando imunidades (habilidade do capitão e
 * zona Tortuga). Estratégia sem estado.</p>
 */
public enum Tempestade implements EfeitoEvento {
	INSTANCIA;

	/**
	 * Valida a intensidade da tempestade.
	 *
	 * @param contexto contrato de estado da partida
	 * @param evento   carta de evento resolvida
	 * @return resultado não aplicado se {@code intensidade <= 0}; caso contrário,
	 *         aplicado com a intensidade no detalhe
	 */
	@Override
	public ResultadoEfeito aplicar(ContextoEfeitoEvento contexto, Evento evento) {
		int intensidade = evento.parametroInteiro("intensidade", 0);
		if (intensidade <= 0) {
			return new ResultadoEfeito(false, false,
					"Tempestade sem intensidade confirmada (parâmetro 'intensidade')");
		}
		return new ResultadoEfeito(true, false,
				"Tempestade intensidade " + intensidade + " ativa até o fim da rodada");
	}
}
