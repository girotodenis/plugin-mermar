package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum Motim implements EfeitoGloria {
	INSTANCIA;

	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		TestePericia teste = contexto.executarTestePericia(jogadorId, Pericia.LIDERANCA, "CARTA_GLORIA");
		ObjetoJson.Builder extra = ObjetoJson.builder().put("teste", teste.paraJson());
		if (teste.sucesso()) {
			return new ResultadoEfeitoGloria(false, "Motim: teste de Liderança vencido; nenhum pagamento",
					extra.put("ouroPago", BigDecimal.ZERO).build());
		}
		int disponivel = contexto.ouroDe(jogadorId);
		if (disponivel >= 10) {
			contexto.definirOuro(jogadorId, disponivel - 10);
			return new ResultadoEfeitoGloria(false, "Motim: falha no teste; pagou 10 ouros",
					extra.put("ouroPago", BigDecimal.TEN).build());
		}
		contexto.derrotarCapitao(jogadorId);
		return new ResultadoEfeitoGloria(false, "Motim: falha no teste sem 10 ouros; capitão morreu",
				extra.put("capitaoMorto", true).build());
	}
}
