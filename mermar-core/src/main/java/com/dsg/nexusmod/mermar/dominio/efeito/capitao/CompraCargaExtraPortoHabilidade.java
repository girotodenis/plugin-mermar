package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/** Capacidade de habilidade de capitão oferecer compra de carga extra em porto. */
public interface CompraCargaExtraPortoHabilidade extends EstrategiaHabilidadeCapitao {

	boolean portoElegivel(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade, String portoId);

	int custo(HabilidadeCapitao habilidade);
}
