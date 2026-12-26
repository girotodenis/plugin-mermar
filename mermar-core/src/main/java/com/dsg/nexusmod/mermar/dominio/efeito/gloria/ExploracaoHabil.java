package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum ExploracaoHabil implements EfeitoGloria {
	INSTANCIA;

	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		contexto.ativarExploracaoHabil(jogadorId);
		TestePericia original = contexto.executarTestePericia(jogadorId, Pericia.RASTREAR, "CARTA_GLORIA");
		boolean convertido = !original.sucesso();
		TestePericia teste = convertido ? contexto.forcarSucessoUltimoTeste(original) : original;
		ObjetoJson extra = ObjetoJson.builder()
				.put("teste", teste.paraJson())
				.put("convertido", convertido)
				.build();
		return new ResultadoEfeitoGloria(false,
				"Exploração hábil: " + (convertido ? "falha convertida em sucesso" : "teste já bem-sucedido"),
				extra);
	}
}
