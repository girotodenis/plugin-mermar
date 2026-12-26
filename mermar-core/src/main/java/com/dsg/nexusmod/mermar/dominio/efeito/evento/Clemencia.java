package com.dsg.nexusmod.mermar.dominio.efeito.evento;

import com.dsg.nexusmod.mermar.dominio.Evento;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoEvento;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeito;

public enum Clemencia implements EfeitoEvento {
	INSTANCIA;

	@Override
	public ResultadoEfeito aplicar(ContextoEfeitoEvento contexto, Evento evento) {
		return new ResultadoEfeito(true, false,
				"Perdão disponível no próximo turno de cada capitão (custo 5 ouros, no máximo 1 recompensa)");
	}
}
