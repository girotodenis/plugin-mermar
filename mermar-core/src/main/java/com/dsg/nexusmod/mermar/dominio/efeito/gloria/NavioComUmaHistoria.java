package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Navio;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum NavioComUmaHistoria implements EfeitoGloria {
	INSTANCIA;

	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		contexto.ativarNavioComHistoria(jogadorId);
		Navio navio = contexto.navioDoJogador(jogadorId);
		return new ResultadoEfeitoGloria(false, "Navio com uma história: navio preservado para o sucessor",
				ObjetoJson.builder().put("navioPreservado", navio == null ? "" : navio.tipo().name()).build());
	}
}
