package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;

/**
 * Efeito passivo do rumor "Visita ao marquês": em portos franceses, reivindicar
 * missões e obter rumores dispensam Influência (o custo em ouro, quando houver,
 * continua valendo). A estratégia não muta estado.
 */
public enum VisitaAoMarques implements EfeitoRumor {
	INSTANCIA;

	@Override
	public ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor) {
		return new ResultadoEfeitoRumor(false,
				"Visita ao marquês: em portos franceses, reivindicar missões e obter rumores dispensam "
						+ "Influência");
	}
}
