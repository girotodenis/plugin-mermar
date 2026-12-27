package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/** Capacidade de habilidade de capitão ampliar a capacidade de carga do navio. */
public interface CargaAdicionalHabilidade extends EstrategiaHabilidadeCapitao {

	int cargaAdicional(HabilidadeCapitao habilidade);
}
