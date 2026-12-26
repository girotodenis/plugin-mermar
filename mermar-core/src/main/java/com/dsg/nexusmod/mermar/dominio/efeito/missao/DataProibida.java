package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

public enum DataProibida implements EfeitoMissao {
	INSTANCIA;

	@Override
	public boolean suspendeRecompensaAcaoAtaqueMercante(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao) {
		return true;
	}

	@Override
	public boolean suspendeGloriaSaqueAtaqueMercante(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao) {
		return true;
	}
}
