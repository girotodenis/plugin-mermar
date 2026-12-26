package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

public enum MateAEscoriaPirata implements EfeitoMissao {
	INSTANCIA;

	@Override
	public boolean permiteAcionarEmpregadorDesesperado() {
		return false;
	}
}
