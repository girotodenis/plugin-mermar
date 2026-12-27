package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

public enum MudarLocalImpactoUmaVezPorBatalha implements MudarLocalImpactoHabilidade {
	INSTANCIA;

	@Override
	public int usosPorBatalha(HabilidadeCapitao habilidade) {
		return Math.max(1, habilidade.parametroInteiro("usos", 1));
	}
}
