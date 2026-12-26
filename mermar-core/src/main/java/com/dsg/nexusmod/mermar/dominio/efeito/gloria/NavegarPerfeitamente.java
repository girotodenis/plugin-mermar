package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum NavegarPerfeitamente implements EfeitoGloria {
	INSTANCIA;

	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		TestePericia teste = contexto.executarTestePericia(jogadorId, Pericia.NAVEGACAO, "CARTA_GLORIA");
		int acoesAdicionais = teste.sucesso() ? Math.max(1, teste.sucessos()) : 1;
		if (contexto.turnoDe(jogadorId)) {
			contexto.adicionarAcoesNoTurno(jogadorId, acoesAdicionais);
		}
		ObjetoJson extra = ObjetoJson.builder()
				.put("teste", teste.paraJson())
				.put("sucesso", teste.sucesso())
				.put("acoesAdicionais", BigDecimal.valueOf(acoesAdicionais))
				.build();
		String detalhe = "Navegar perfeitamente: +" + acoesAdicionais + " ação(ões) adicional(is)";
		return new ResultadoEfeitoGloria(false, detalhe, extra);
	}
}
