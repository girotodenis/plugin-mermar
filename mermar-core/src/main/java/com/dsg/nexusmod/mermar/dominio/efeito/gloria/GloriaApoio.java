package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;

final class GloriaApoio {

	private GloriaApoio() {
	}

	static String outroJogadorNoMar(ContextoEfeitoGloria contexto, String jogadorId) {
		for (String outro : contexto.jogadores()) {
			if (outro.equals(jogadorId)) {
				continue;
			}
			PosicaoNavio posicao = contexto.posicaoDe(outro).orElse(null);
			if (posicao != null && !posicao.emPorto()) {
				return outro;
			}
		}
		return null;
	}

	static String outroJogador(ContextoEfeitoGloria contexto, String jogadorId) {
		for (String outro : contexto.jogadores()) {
			if (!outro.equals(jogadorId)) {
				return outro;
			}
		}
		return null;
	}

	static int totalRecompensas(ContextoEfeitoGloria contexto, String jogadorId) {
		int total = 0;
		for (Nacao nacao : Nacao.values()) {
			if (nacao != Nacao.DESCONHECIDA) {
				total += contexto.recompensaDe(jogadorId, nacao);
			}
		}
		return total;
	}

	static Nacao primeiraNacaoComRecompensa(ContextoEfeitoGloria contexto, String jogadorId) {
		for (Nacao candidata : Nacao.values()) {
			if (candidata != Nacao.DESCONHECIDA && contexto.recompensaDe(jogadorId, candidata) > 0) {
				return candidata;
			}
		}
		return null;
	}
}
