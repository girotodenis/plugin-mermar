package com.dsg.nexusmod.mermar.dominio.efeito.evento;

import com.dsg.nexusmod.mermar.dominio.Evento;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoEvento;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeito;

public enum ForteNoCrime implements EfeitoEvento {
	INSTANCIA;

	@Override
	public ResultadoEfeito aplicar(ContextoEfeitoEvento contexto, Evento evento) {
		int aumentos = 0;
		for (String jogador : contexto.jogadores()) {
			if (!contexto.possuiTabuleiro()) {
				break;
			}
			if (contexto.recompensaDe(jogador, Nacao.INGLATERRA) > 0) {
				contexto.adicionarRecompensa(jogador, Nacao.INGLATERRA, 1, "EVENTO_FORTE_NO_CRIME");
				aumentos++;
			}
			if (contexto.recompensaDe(jogador, Nacao.HOLANDA) > 0) {
				contexto.adicionarRecompensa(jogador, Nacao.HOLANDA, 1, "EVENTO_FORTE_NO_CRIME");
				aumentos++;
			}
		}
		return new ResultadoEfeito(true, false,
				"Recompensas inglesas e holandesas existentes aumentadas (" + aumentos + " aumento(s))");
	}
}
