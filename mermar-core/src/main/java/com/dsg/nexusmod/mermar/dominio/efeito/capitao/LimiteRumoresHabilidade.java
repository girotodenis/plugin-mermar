package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/** Capacidade de habilidade de capitão alterar o limite de rumores secretos. */
public interface LimiteRumoresHabilidade extends EstrategiaHabilidadeCapitao {

	int limiteRumores(HabilidadeCapitao habilidade);
}
