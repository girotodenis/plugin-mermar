package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum EvitarAbordagem implements EfeitoGloria, EfeitoAtaqueMercante {
	INSTANCIA;

	@Override
	public TipoCancelamento tipoCancelamento() {
		return TipoCancelamento.FUGA;
	}

	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		return new ResultadoEfeitoGloria(false, "Evitar abordagem: abordagem oponente cancelada",
				ObjetoJson.builder().put("abordagemEvitada", true).build());
	}
}
