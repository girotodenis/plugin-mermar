package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.util.List;

import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

public enum OPaiDaDesculpa implements EfeitoMissao {
	INSTANCIA;

	@Override
	public List<TesteSequenciaConclusao> testesSequenciaConclusao() {
		return List.of(
				new TesteSequenciaConclusao(Pericia.RASTREAR, "testeRastrear"),
				new TesteSequenciaConclusao(Pericia.INFLUENCIA, "testeInfluencia"));
	}
}
