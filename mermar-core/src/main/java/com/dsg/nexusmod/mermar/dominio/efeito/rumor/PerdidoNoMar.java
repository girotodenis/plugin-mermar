package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;

/**
 * Rumor "Perdido no mar": zera a recompensa do jogador com a HOLANDA (quando
 * positiva). O {@code recompensaOuro} da carta é creditado automaticamente pelo
 * fluxo de resolução.
 */
public enum PerdidoNoMar implements EfeitoRumor {
	INSTANCIA;

	@Override
	public ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor) {
		int antes = contexto.recompensaDe(jogadorId, Nacao.HOLANDA);
		// Só grava quando há recompensa a remover, preservando o nível 0 já existente.
		if (antes > 0) {
			contexto.definirRecompensa(jogadorId, Nacao.HOLANDA, 0);
		}
		return new ResultadoEfeitoRumor(false, "Perdido no mar: " + rumor.recompensaOuro()
				+ " ouros; recompensas HOLANDA removidas (eram " + antes + ")");
	}
}
