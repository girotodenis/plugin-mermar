package com.dsg.nexusmod.mermar.dominio.efeito.modificacao;

import com.dsg.nexusmod.mermar.dominio.Navio;
import com.dsg.nexusmod.mermar.dominio.TipoModificacao;

public enum PoraoEstendido implements AplicacaoNavioModificacao {
	INSTANCIA;

	@Override
	public TipoModificacao tipo() {
		return TipoModificacao.PORAO_ESTENDIDO;
	}

	@Override
	public Navio aplicar(Navio navio) {
		return new Navio(navio.id(), navio.tipo(), navio.rigidez(),
				RegrasModificacao.incrementar(navio.carga()), navio.tripulacao(), navio.canhoes(),
				navio.manobrabilidade(), navio.placeholder(), navio.miniaturas());
	}
}
