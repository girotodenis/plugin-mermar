package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;

/**
 * Rumor "Navios baratos e reparos": registra efeito de turno no porto do local
 * do rumor; nesta rodada nesse porto, reparo completo custa {@code custo-reparo}
 * (padrão 2) ouros, fragata ou galeão custam {@code custo-navio} (padrão 25) e
 * modificação custa {@code custo-modificacao} (padrão 1) ouro.
 */
public enum NaviosBaratosEReparos implements EfeitoRumor {
	INSTANCIA;

	@Override
	public ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor) {
		contexto.registrarEfeitoRumorTurno(jogadorId, rumor);
		return new ResultadoEfeitoRumor(false, "Navios baratos e reparos: nesta rodada em "
				+ contexto.portoDoLocal(rumor.local()) + " reparo completo por "
				+ rumor.parametroInteiro("custo-reparo", 2) + " ouros, fragata ou galeão por "
				+ rumor.parametroInteiro("custo-navio", 25) + " ouros e modificação por "
				+ rumor.parametroInteiro("custo-modificacao", 1) + " ouro");
	}
}
