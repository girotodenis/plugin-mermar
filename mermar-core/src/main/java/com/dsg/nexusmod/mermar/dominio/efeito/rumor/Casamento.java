package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;

public enum Casamento implements EfeitoRumor {
	INSTANCIA;

	@Override
	public ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor) {
		contexto.registrarEfeitoRumorTurno(jogadorId, rumor);
		int bonus = rumor.parametroInteiro("bonus-ouro", 0);
		String excecao = rumor.metadado("excecao");
		return new ResultadoEfeitoRumor(false, "Casamento: bônus de " + bonus + " ouro(s) por carta vendida "
				+ "neste turno em " + contexto.portoDoLocal(rumor.local())
				+ (excecao.isEmpty() ? "" : " (exceto " + excecao + ")"));
	}
}
