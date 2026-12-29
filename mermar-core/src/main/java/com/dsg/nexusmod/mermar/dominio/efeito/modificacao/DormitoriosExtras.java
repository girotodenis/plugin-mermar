package com.dsg.nexusmod.mermar.dominio.efeito.modificacao;

import com.dsg.nexusmod.mermar.dominio.Navio;
import com.dsg.nexusmod.mermar.dominio.TipoModificacao;

public enum DormitoriosExtras implements AplicacaoNavioModificacao {
	INSTANCIA;

	@Override
	public TipoModificacao tipo() {
		return TipoModificacao.DORMITORIOS_EXTRAS;
	}

	@Override
	public Navio aplicar(Navio navio) {
		return new Navio(navio.id(), navio.tipo(), navio.rigidez(), navio.carga(),
				RegrasModificacao.incrementar(navio.tripulacao()), navio.canhoes(), navio.manobrabilidade(),
				navio.placeholder(), navio.miniaturas());
	}
}
