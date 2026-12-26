package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum AcumularEmQualquerPorto implements EfeitoGloria {
	INSTANCIA;

	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		PosicaoNavio posicao = contexto.posicaoDe(jogadorId).orElse(null);
		if (posicao == null || !posicao.emPorto()) {
			throw new RegraJogoException(RegraJogoException.ACAO_PORTO_INVALIDA,
					"Acumular em qualquer porto exige estar em um porto");
		}
		contexto.permitirAcumularQualquerPorto(jogadorId);
		return new ResultadoEfeitoGloria(false,
				"Acumular em qualquer porto: ouro pode ser enterrado neste porto",
				ObjetoJson.builder().put("porto", posicao.portoId()).build());
	}
}
