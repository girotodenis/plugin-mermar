package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

public enum SigaOCaminho implements EfeitoMissao {
	INSTANCIA;

	@Override
	public boolean concluiRastreioPirata(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			boolean sucesso, boolean alvoJogador, String alvoId) {
		return sucesso && alvoJogador && contexto.alvoEhPirata(alvoId);
	}

	@Override
	public boolean permiteRastreioSemZonaConclusao() {
		return true;
	}
}
