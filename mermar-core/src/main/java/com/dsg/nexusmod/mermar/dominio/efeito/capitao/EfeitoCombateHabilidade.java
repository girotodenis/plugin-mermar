package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/** Capacidade de habilidade de capitão atuar no combate naval com limite de usos por batalha. */
public interface EfeitoCombateHabilidade extends EstrategiaHabilidadeCapitao {

	int usosPorBatalha(HabilidadeCapitao habilidade);
}
