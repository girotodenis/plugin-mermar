package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum SalveOQuePuder implements EfeitoGloria {
	INSTANCIA;

	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		int reparados = contexto.repararDanosJogador(jogadorId, 3);
		return new ResultadoEfeitoGloria(false, "Salve o que puder: " + reparados + " ponto(s) de dano reparado(s)",
				ObjetoJson.builder().put("danosReparados", BigDecimal.valueOf(reparados)).build());
	}
}
