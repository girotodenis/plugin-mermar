package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.Pericia;

public enum RepetirSucessosRastrearPiratas implements RastrearPirataHabilidade {
	INSTANCIA;

	@Override
	public boolean aplica(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade, String alvoId,
			int sucessos) {
		if (alvoId == null || sucessos <= 0 || !contexto.alvoEhPirata(alvoId)) {
			return false;
		}
		String pericia = habilidade.parametro("pericia");
		if (pericia != null && !pericia.isBlank()
				&& !Pericia.RASTREAR.name().equalsIgnoreCase(pericia.trim())) {
			return false;
		}
		return true;
	}
}
