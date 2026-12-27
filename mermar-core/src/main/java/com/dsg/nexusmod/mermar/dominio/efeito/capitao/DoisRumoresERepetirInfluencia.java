package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.Pericia;

public enum DoisRumoresERepetirInfluencia
		implements LimiteRumoresHabilidade, RepetirInfluenciaRumorHabilidade {
	INSTANCIA;

	@Override
	public int limiteRumores(HabilidadeCapitao habilidade) {
		return Math.max(1, habilidade.parametroInteiro("limiteRumores", 2));
	}

	@Override
	public boolean aplica(HabilidadeCapitao habilidade) {
		String pericia = habilidade.parametro("pericia");
		return pericia == null || pericia.isBlank()
				|| Pericia.INFLUENCIA.name().equalsIgnoreCase(pericia.trim());
	}
}
