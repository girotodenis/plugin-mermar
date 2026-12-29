package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;

/**
 * Rumor "Cores falsas": exige o pagamento de {@code custo-ouro} (validado antes
 * do teste de investigação). Enquanto a carta estiver visível, qualquer navio
 * naval exige 2 sucessos em Rastrear para encontrar o jogador; ao encontrá-lo, a
 * carta é consumida e gera recompensa para a nação naval do NPC.
 */
public enum CoresFalsas implements EfeitoRumor {
	INSTANCIA;

	@Override
	public ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor) {
		int custo = rumor.parametroInteiro("custo-ouro", 0);
		if (custo > 0) {
			// Débito limitado ao ouro existente (não deixa saldo negativo).
			contexto.definirOuro(jogadorId, Math.max(0, contexto.ouroDe(jogadorId) - custo));
		}
		return new ResultadoEfeitoRumor(false, "Cores falsas: " + custo
				+ " ouros pagos; carta visível (navios navais exigem 2 sucessos em Rastrear e, ao encontrar "
				+ "o jogador, a carta é descartada e gera recompensa da nação naval)");
	}
}
