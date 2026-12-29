package com.dsg.nexusmod.mermar.dominio.efeito.evento;

import java.util.List;

import com.dsg.nexusmod.mermar.dominio.Evento;
import com.dsg.nexusmod.mermar.dominio.Ficha;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoEvento;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeito;

/**
 * Carta EVENTO {@code PRAGA}.
 *
 * <p>Retira da reserva a quantidade de fichas de demanda informada pelo
 * parâmetro {@code fichas} (padrão 4) e as registra para o evento; os portos
 * correspondentes às fichas sorteadas ficam inacessíveis até o fim da rodada,
 * quando as fichas retornam à reserva (fluxo externo). Sem preparação,
 * quantidade não positiva ou fichas insuficientes, retorna não aplicado.
 * A imunidade de especialista a {@code PRAGA} (ex.: Médico do navio) é
 * avaliada por jogador pelo agregado no cálculo do impacto, sem alterar as
 * fichas sorteadas nem o bloqueio público dos portos. Estratégia sem
 * estado.</p>
 */
public enum Praga implements EfeitoEvento {
	INSTANCIA;

	/**
	 * Retira e registra as fichas de demanda da Praga.
	 *
	 * @param contexto contrato de estado da partida
	 * @param evento   carta de evento resolvida
	 * @return resultado não aplicado quando faltam preparação/fichas; caso
	 *         contrário, aplicado com o número de fichas sorteadas
	 */
	@Override
	public ResultadoEfeito aplicar(ContextoEfeitoEvento contexto, Evento evento) {
		int quantidade = evento.parametroInteiro("fichas", 4);
		if (!contexto.possuiPreparacao() || quantidade <= 0) {
			return new ResultadoEfeito(false, false, "Fichas de demanda insuficientes para Praga");
		}
		List<Ficha> fichas = contexto.retirarFichasDemandaReserva(quantidade);
		if (fichas.size() < quantidade) {
			return new ResultadoEfeito(false, false, "Fichas de demanda insuficientes para Praga");
		}
		contexto.registrarDemandasPraga(evento.id(), fichas);
		return new ResultadoEfeito(true, false,
				"Praga: " + fichas.size()
						+ " fichas de demanda sorteadas; portos correspondentes inacessíveis até o fim da rodada");
	}
}
