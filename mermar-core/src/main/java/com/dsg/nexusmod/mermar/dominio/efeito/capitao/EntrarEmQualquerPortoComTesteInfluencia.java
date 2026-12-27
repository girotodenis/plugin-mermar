package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import java.util.Locale;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.Pericia;

public enum EntrarEmQualquerPortoComTesteInfluencia implements EntrarQualquerPortoHabilidade {
	INSTANCIA;

	@Override
	public boolean ativa(HabilidadeCapitao habilidade) {
		String pericia = habilidade.parametro("pericia");
		return pericia == null || pericia.isBlank()
				|| Pericia.INFLUENCIA.name().equalsIgnoreCase(pericia.trim());
	}

	@Override
	public Pericia periciaAporte(HabilidadeCapitao habilidade) {
		String periciaParam = habilidade.parametro("pericia");
		Pericia pericia = Pericia.INFLUENCIA;
		if (periciaParam != null && !periciaParam.isBlank()) {
			pericia = Pericia.valueOf(periciaParam.trim().toUpperCase(Locale.ROOT));
		}
		return pericia;
	}
}
