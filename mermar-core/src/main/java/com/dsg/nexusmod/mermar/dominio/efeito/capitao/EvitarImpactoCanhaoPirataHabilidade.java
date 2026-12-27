package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/** Capacidade de habilidade de capitão evitar impacto de canhão de pirata em combate. */
public interface EvitarImpactoCanhaoPirataHabilidade extends EfeitoCombateHabilidade {

	boolean podeEvitar(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade, String oponenteId);
}
