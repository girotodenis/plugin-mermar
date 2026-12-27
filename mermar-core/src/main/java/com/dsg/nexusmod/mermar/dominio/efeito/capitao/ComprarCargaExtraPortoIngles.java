package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.Nacao;

public enum ComprarCargaExtraPortoIngles implements CompraCargaExtraPortoHabilidade {
	INSTANCIA;

	@Override
	public boolean portoElegivel(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade,
			String portoId) {
		return ParametrosHabilidadeCapitao.portoDaNacao(contexto, habilidade, portoId, Nacao.INGLATERRA);
	}

	@Override
	public int custo(HabilidadeCapitao habilidade) {
		return Math.max(0, habilidade.parametroInteiro("custo", 1));
	}
}
