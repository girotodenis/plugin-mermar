package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum Neblina implements EfeitoGloria {
	INSTANCIA;

	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		contexto.ativarNeblina(jogadorId);
		ContextoUso uso = contexto.contextoUso();
		return new ResultadoEfeitoGloria(false,
				"Neblina: efeito preparado para " + uso.name(),
				ObjetoJson.builder().put("contexto", uso.name()).put("neblinaAtiva", true).build());
	}
}
