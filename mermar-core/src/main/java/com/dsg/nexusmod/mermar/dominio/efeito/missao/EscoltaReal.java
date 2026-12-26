package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

public enum EscoltaReal implements EfeitoMissao {
	INSTANCIA;

	@Override
	public void aoExpirarPrazo(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
		contexto.adicionarRecompensa(jogadorId, Nacao.ESPANHA, 1, "MISSAO:" + missao.id());
	}
}
