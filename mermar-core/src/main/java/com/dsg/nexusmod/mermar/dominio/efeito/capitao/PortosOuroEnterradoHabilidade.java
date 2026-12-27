package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/** Capacidade de habilidade de capitão permitir ouro enterrado em portos adicionais. */
public interface PortosOuroEnterradoHabilidade extends EstrategiaHabilidadeCapitao {

	Set<String> portosAdicionais(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade);
}
