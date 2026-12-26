package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;

public enum NobresEspanhois implements EfeitoRumor {
	INSTANCIA;

	@Override
	public ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor) {
		int antes = contexto.recompensaDe(jogadorId, Nacao.ESPANHA);
		int depois = contexto.definirRecompensa(jogadorId, Nacao.ESPANHA, antes + 1);
		return new ResultadoEfeitoRumor(false, "Nobres espanhóis: " + rumor.recompensaOuro()
				+ " ouros e recompensa ESPANHA nível " + depois
				+ "; carta visível evita combate naval espanhol");
	}
}
