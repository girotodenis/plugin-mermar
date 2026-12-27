package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/** Capacidade de habilidade de capitão alterar o limite de cartas de glória na mão. */
public interface LimiteMaoGloriaHabilidade extends EstrategiaHabilidadeCapitao {

	int limiteMao(HabilidadeCapitao habilidade, int limitePadrao);
}
