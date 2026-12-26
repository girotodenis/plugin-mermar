package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Rolagem;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum PresaFacil implements EfeitoGloria {
	INSTANCIA;

	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		int recompensas = GloriaApoio.totalRecompensas(contexto, jogadorId);
		int dados = Math.min(5, recompensas);
		Rolagem rolagem = contexto.rolarDados(dados);
		int sucessos = rolagem.sucessos();
		return new ResultadoEfeitoGloria(false,
				"Presa fácil: " + sucessos + " sucesso(s) para ignorar impactos",
				ObjetoJson.builder().put("dadosRolados", BigDecimal.valueOf(dados))
						.put("sucessos", BigDecimal.valueOf(sucessos))
						.put("impactosIgnorados", BigDecimal.valueOf(sucessos)).build());
	}
}
