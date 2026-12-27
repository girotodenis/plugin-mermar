package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/** Capacidade de habilidade de capitão aplicar um efeito inicial uma única vez. */
public interface EfeitoInicialHabilidade extends EstrategiaHabilidadeCapitao {

	void aplicarInicial(ContextoHabilidadeCapitao contexto, String jogadorId, HabilidadeCapitao habilidade);
}
