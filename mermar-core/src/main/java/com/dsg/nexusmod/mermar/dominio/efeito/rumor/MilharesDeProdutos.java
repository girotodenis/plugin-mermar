package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;

/**
 * Rumor "Milhares de produtos": registra efeito de turno no porto do local do
 * rumor; na próxima compra nesse porto, a oferta apresenta {@code quantidade}
 * (padrão 5) cartas de carga fora de demanda (ignorando a demanda do porto).
 */
public enum MilharesDeProdutos implements EfeitoRumor {
	INSTANCIA;

	@Override
	public ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor) {
		contexto.registrarEfeitoRumorTurno(jogadorId, rumor);
		return new ResultadoEfeitoRumor(false, "Milhares de produtos: na próxima compra em "
				+ contexto.portoDoLocal(rumor.local()) + ", oferta de "
				+ rumor.parametroInteiro("quantidade", 5) + " cartas de carga fora de demanda");
	}
}
