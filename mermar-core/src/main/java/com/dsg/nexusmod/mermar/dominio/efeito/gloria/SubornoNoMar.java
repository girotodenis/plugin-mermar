package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum SubornoNoMar implements EfeitoGloria {
	INSTANCIA;

	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		int ouro = contexto.ouroDe(jogadorId);
		if (ouro < 5) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
					"Suborno no mar exige 5 ouros");
		}
		contexto.definirOuro(jogadorId, ouro - 5);
		return new ResultadoEfeitoGloria(false, "Suborno no mar: pagou 5 ouros para evitar a batalha",
				ObjetoJson.builder().put("custo", BigDecimal.valueOf(5)).put("batalhaEvitada", true).build());
	}
}
