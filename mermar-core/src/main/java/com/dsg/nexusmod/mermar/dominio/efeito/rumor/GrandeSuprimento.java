package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;

/**
 * Rumor "Grande suprimento": registra efeito de turno no porto do local do
 * rumor; compras normais de carga neste turno custam {@code custo-por-carta}
 * (padrão 1) ouro por carta.
 */
public enum GrandeSuprimento implements EfeitoRumor {
	INSTANCIA;

	@Override
	public ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor) {
		contexto.registrarEfeitoRumorTurno(jogadorId, rumor);
		return new ResultadoEfeitoRumor(false, "Grande suprimento: compras neste turno em "
				+ contexto.portoDoLocal(rumor.local()) + " por "
				+ rumor.parametroInteiro("custo-por-carta", 1) + " ouro(s) por carta");
	}
}
