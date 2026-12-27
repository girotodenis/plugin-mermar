package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;

/**
 * Estratégia neutra do rumor "Um empregador desesperado". A carta não possui
 * ação nem local, então a investigação direta é bloqueada como placeholder;
 * o gatilho real ocorre ao concluir uma missão, quando o fluxo de jogo remove
 * o rumor secreto, descarta a carta, testa Influência e, em sucesso, concede a
 * recompensa em ouro.
 */
public enum UmEmpregadorDesesperado implements EfeitoRumor {
	INSTANCIA;

	@Override
	public ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor) {
		return new ResultadoEfeitoRumor(false,
				"Um empregador desesperado: revelado após concluir uma missão (teste de Influência)");
	}
}
