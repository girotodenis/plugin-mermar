package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.Nacao;

public enum CargaAdicionalPortoFrancesEOuroExtraAcucar implements CargaExtraGratuitaPortoHabilidade {
	INSTANCIA;

	@Override
	public boolean portoElegivel(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade,
			String portoId) {
		return ParametrosHabilidadeCapitao.portoDaNacao(contexto, habilidade, portoId, Nacao.FRANCA);
	}

	@Override
	public int ouroExtraPorAcucar(HabilidadeCapitao habilidade) {
		return Math.max(0, habilidade.parametroInteiro("ouroExtraPorAcucar", 1));
	}
}
