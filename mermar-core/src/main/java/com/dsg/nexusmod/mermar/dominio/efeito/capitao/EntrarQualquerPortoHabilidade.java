package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.Pericia;

/** Capacidade de habilidade de capitão permitir aportar em porto proibido mediante teste. */
public interface EntrarQualquerPortoHabilidade extends EstrategiaHabilidadeCapitao {

	boolean ativa(HabilidadeCapitao habilidade);

	Pericia periciaAporte(HabilidadeCapitao habilidade);
}
