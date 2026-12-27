package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/** Capacidade de habilidade de capitão repetir dados de Influência na obtenção de rumor. */
public interface RepetirInfluenciaRumorHabilidade extends EstrategiaHabilidadeCapitao {

	boolean aplica(HabilidadeCapitao habilidade);
}
