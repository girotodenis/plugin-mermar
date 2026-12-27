package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

public enum EvitarImpactoCanhaoPirataUmaVezPorBatalha implements EvitarImpactoCanhaoPirataHabilidade {
	INSTANCIA;

	@Override
	public int usosPorBatalha(HabilidadeCapitao habilidade) {
		return Math.max(1, habilidade.parametroInteiro("usos", 1));
	}

	@Override
	public boolean podeEvitar(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade,
			String oponenteId) {
		String origem = habilidade.parametro("origem");
		if (origem != null && !"pirata".equalsIgnoreCase(origem)) {
			return false;
		}
		return contexto.alvoEhPirata(oponenteId);
	}
}
