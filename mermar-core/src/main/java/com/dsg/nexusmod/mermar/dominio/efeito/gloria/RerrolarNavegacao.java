package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoCombate;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum RerrolarNavegacao implements EfeitoGloria, EfeitoCombate {
	INSTANCIA;

	@Override
	public boolean podeRerrolarEm(ContextoUso contexto) {
		return contexto == ContextoUso.COMBATE_NAVAL || contexto == ContextoUso.ATAQUE_MERCANTE;
	}

	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		TestePericia teste = contexto.executarTestePericia(jogadorId, Pericia.NAVEGACAO, "CARTA_GLORIA");
		return new ResultadoEfeitoGloria(false,
				"Rerrolar navegação: novo teste de Navegação com " + teste.sucessos() + " sucesso(s)",
				ObjetoJson.builder().put("teste", teste.paraJson()).put("rerrolado", true).build());
	}
}
