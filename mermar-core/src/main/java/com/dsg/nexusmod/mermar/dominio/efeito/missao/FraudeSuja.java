package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

public enum FraudeSuja implements EfeitoMissao {
	INSTANCIA;

	@Override
	public void validarReivindicacao(ContextoEfeitoMissao contexto, String jogadorId, long sequencia,
			String missaoId, Missao missao) {
		if (contexto.ouroDe(jogadorId) < 12) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
					"Fraude suja exige ao menos 12 ouros para reivindicar a missão " + missaoId);
		}
	}

	@Override
	public void aoVencerCombateTripulacao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
		contexto.removerRecompensa(jogadorId, Nacao.INGLATERRA, 1);
	}
}
