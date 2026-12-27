package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import com.dsg.nexusmod.mermar.dominio.Especialista;

/** Capacidade de especialista reparar um impacto do navio ao fim do turno. */
public interface ReparoFimDeTurnoEspecialista extends EstrategiaEspecialista {

	/**
	 * Repara no máximo um impacto do navio do jogador ao fim do turno.
	 *
	 * @return {@code true} quando um impacto foi reparado
	 */
	boolean repararFimDeTurno(ContextoEspecialista contexto, String jogadorId, Especialista especialista);
}
