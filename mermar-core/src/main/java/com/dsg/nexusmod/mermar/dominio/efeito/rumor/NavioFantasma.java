package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;

/**
 * Efeito passivo do rumor "Navio fantasma": a carta visível exige teste de
 * Liderança na primeira tentativa de mover à zona marítima do porto de origem.
 * A estratégia não muta estado; o movimento consulta a carta visível.
 */
public enum NavioFantasma implements EfeitoRumor {
	INSTANCIA;

	@Override
	public ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor) {
		return new ResultadoEfeitoRumor(false,
				"Navio fantasma: carta visível; a primeira tentativa de mover à zona marítima do porto "
						+ "de origem exige teste de Liderança");
	}
}
