package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Rolagem;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum RecargaRapida implements EfeitoGloria {
	INSTANCIA;

	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		int impactos = contexto.impactosCombateAtual();
		int dados = Math.max(1, Math.min(5, impactos));
		Rolagem rolagem = contexto.rolarDados(dados);
		int sucessos = rolagem.sucessos();
		String alvo = contexto.oponenteCombate(jogadorId);
		int causados = 0;
		if (alvo != null && sucessos > 0) {
			for (int i = 0; i < sucessos; i++) {
				contexto.aplicarUmPontoDanoParticipante(alvo, LocalImpacto.CASCO);
				causados++;
			}
		}
		return new ResultadoEfeitoGloria(false,
				"Recarga rápida: " + sucessos + " impacto(s) adicional(is)"
						+ (alvo == null ? "" : " em " + alvo),
				ObjetoJson.builder().put("dadosRolados", BigDecimal.valueOf(dados))
						.put("sucessos", BigDecimal.valueOf(sucessos))
						.put("impactosAdicionais", BigDecimal.valueOf(causados))
						.put("alvo", alvo == null ? "" : alvo).build());
	}
}
