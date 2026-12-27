package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;

/**
 * Efeito passivo do rumor "Abandonado" (carta visível): em Havana, recrutamento
 * e obtenção de rumores são gratuitos e dispensam Influência, e a entrada no
 * porto é sempre permitida. A estratégia não muta estado; os demais fluxos do
 * jogo verificam a carta visível.
 */
public enum Abandonado implements EfeitoRumor {
	INSTANCIA;

	@Override
	public ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor) {
		return new ResultadoEfeitoRumor(false,
				"Abandonado: em Havana, recrutamento e obtenção de rumores são gratuitos e dispensam "
						+ "Influência; entrada sempre permitida");
	}
}
