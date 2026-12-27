package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/** Capacidade de habilidade de capitão definir a quantidade de cartas de glória iniciais. */
public interface CartasGloriaIniciaisHabilidade extends EstrategiaHabilidadeCapitao {

	int cartasGloriaIniciais(HabilidadeCapitao habilidade);
}
