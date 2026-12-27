package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/** Capacidade de habilidade de capitão repetir sucessos ao rastrear alvo pirata. */
public interface RastrearPirataHabilidade extends EstrategiaHabilidadeCapitao {

	boolean aplica(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade, String alvoId, int sucessos);
}
