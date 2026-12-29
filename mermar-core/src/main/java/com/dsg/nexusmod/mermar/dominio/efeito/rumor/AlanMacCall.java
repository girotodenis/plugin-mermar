package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;

/**
 * Efeito passivo do rumor "Alan Armeiro MacCall" (carta visível funciona como
 * especialista): armas especiais custam 1 ouro e um canhão é reparado após cada
 * batalha. A estratégia não muta estado; os fluxos de estaleiro e de pós-batalha
 * consultam a carta visível.
 */
public enum AlanMacCall implements EfeitoRumor {
	INSTANCIA;

	@Override
	public ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor) {
		return new ResultadoEfeitoRumor(false,
				"Alan Armeiro MacCall: carta visível funciona como especialista (armas especiais por 1 ouro "
						+ "e reparo gratuito de um canhão após cada batalha)");
	}
}
