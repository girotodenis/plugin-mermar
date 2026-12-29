package com.dsg.nexusmod.mermar.dominio.efeito.modificacao;

import com.dsg.nexusmod.mermar.dominio.Navio;
import com.dsg.nexusmod.mermar.dominio.TipoModificacao;

public enum VelasEAmarracoesAvancadas implements AplicacaoNavioModificacao {
	INSTANCIA;

	@Override
	public TipoModificacao tipo() {
		return TipoModificacao.VELAS_E_AMARRACOES_AVANCADAS;
	}

	@Override
	public Navio aplicar(Navio navio) {
		return new Navio(navio.id(), navio.tipo(), navio.rigidez(), navio.carga(), navio.tripulacao(),
				navio.canhoes(), RegrasModificacao.incrementar(navio.manobrabilidade()), navio.placeholder(),
				navio.miniaturas());
	}
}
