package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import com.dsg.nexusmod.mermar.dominio.Especialista;

/**
 * Capacidade de especialista reparar um impacto do navio ao fim do turno.
 *
 * <p>O agregado consulta esta capacidade para cada especialista contratado do
 * jogador na etapa de fim de turno e interrompe após o primeiro reparo
 * bem-sucedido.</p>
 */
public interface ReparoFimDeTurnoEspecialista extends EstrategiaEspecialista {

	/**
	 * Repara no máximo um ponto de impacto do navio do jogador ao fim do
	 * turno, quando o especialista está apto e há dano elegível.
	 *
	 * @param contexto operações de especialista no agregado
	 * @param jogadorId jogador dono do especialista
	 * @param especialista especialista contratado
	 * @return {@code true} quando um impacto foi reparado
	 */
	boolean repararFimDeTurno(ContextoEspecialista contexto, String jogadorId, Especialista especialista);
}
