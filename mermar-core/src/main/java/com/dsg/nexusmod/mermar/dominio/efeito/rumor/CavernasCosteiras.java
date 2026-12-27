package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;

/**
 * Efeito passivo do rumor "Cavernas costeiras": a carta visível permite
 * depositar ou recuperar ouro na zona marítima de Cartagena. A estratégia não
 * muta estado; o comando de ouro enterrado verifica a carta visível.
 */
public enum CavernasCosteiras implements EfeitoRumor {
	INSTANCIA;

	@Override
	public ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor) {
		return new ResultadoEfeitoRumor(false,
				"Cavernas costeiras: carta visível permite depositar ou recuperar ouro na zona marítima "
						+ "de Cartagena");
	}
}
