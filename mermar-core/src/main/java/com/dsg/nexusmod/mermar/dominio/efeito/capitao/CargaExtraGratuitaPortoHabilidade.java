package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/** Capacidade de habilidade de capitão conceder carga extra gratuita em porto. */
public interface CargaExtraGratuitaPortoHabilidade extends EstrategiaHabilidadeCapitao {

	boolean portoElegivel(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade, String portoId);

	int ouroExtraPorAcucar(HabilidadeCapitao habilidade);
}
