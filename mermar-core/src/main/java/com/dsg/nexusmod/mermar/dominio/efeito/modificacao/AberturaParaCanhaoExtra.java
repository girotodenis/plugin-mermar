package com.dsg.nexusmod.mermar.dominio.efeito.modificacao;

import com.dsg.nexusmod.mermar.dominio.Navio;
import com.dsg.nexusmod.mermar.dominio.TipoModificacao;

public enum AberturaParaCanhaoExtra implements AplicacaoNavioModificacao {
	INSTANCIA;

	@Override
	public TipoModificacao tipo() {
		return TipoModificacao.ABERTURA_PARA_CANHAO_EXTRA;
	}

	@Override
	public Navio aplicar(Navio navio) {
		return new Navio(navio.id(), navio.tipo(), navio.rigidez(), navio.carga(),
				navio.tripulacao(), RegrasModificacao.incrementar(navio.canhoes()), navio.manobrabilidade(),
				navio.placeholder(), navio.miniaturas());
	}
}
