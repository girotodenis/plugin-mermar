package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum ReparosEmergenciais implements EfeitoGloria, EfeitoAtaqueMercante {
	INSTANCIA;

	@Override
	public TipoCancelamento tipoCancelamento() {
		return TipoCancelamento.IMPACTO;
	}

	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		int cancelados = contexto.cancelarImpactoPendenteForaTripulacao(jogadorId);
		if (cancelados == 0) {
			cancelados = contexto.repararDanosJogador(jogadorId, 1);
		}
		return new ResultadoEfeitoGloria(false,
				"Reparos emergenciais: " + cancelados + " impacto(s) cancelado(s)/reparado(s)",
				ObjetoJson.builder().put("impactosCancelados", BigDecimal.valueOf(cancelados)).build());
	}
}
