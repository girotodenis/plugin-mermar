package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;

/**
 * Utilitário sem estado compartilhado pelas estratégias de GLÓRIA para consultas
 * repetidas sobre jogadores e recompensas.
 */
final class GloriaApoio {

	private GloriaApoio() {
	}

	/**
	 * Retorna o primeiro outro jogador cujo navio está no mar (fora de porto).
	 *
	 * @return id do jogador encontrado ou {@code null} se nenhum estiver no mar
	 */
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

	/**
	 * Retorna o primeiro jogador que não seja o informado, independentemente da
	 * posição do navio.
	 *
	 * @return id do jogador encontrado ou {@code null} se não houver outro
	 */
	static String outroJogador(ContextoEfeitoGloria contexto, String jogadorId) {
		for (String outro : contexto.jogadores()) {
			if (!outro.equals(jogadorId)) {
				return outro;
			}
		}
		return null;
	}

	/**
	 * Soma os níveis de recompensa do jogador em todas as nações conhecidas,
	 * ignorando {@code Nacao.DESCONHECIDA}.
	 */
	static int totalRecompensas(ContextoEfeitoGloria contexto, String jogadorId) {
		int total = 0;
		for (Nacao nacao : Nacao.values()) {
			if (nacao != Nacao.DESCONHECIDA) {
				total += contexto.recompensaDe(jogadorId, nacao);
			}
		}
		return total;
	}

	/**
	 * Retorna a primeira nação (na ordem de declaração de {@code Nacao}) em que o
	 * jogador possui recompensa, ou {@code null} se não possuir nenhuma.
	 */
	static Nacao primeiraNacaoComRecompensa(ContextoEfeitoGloria contexto, String jogadorId) {
		for (Nacao candidata : Nacao.values()) {
			if (candidata != Nacao.DESCONHECIDA && contexto.recompensaDe(jogadorId, candidata) > 0) {
				return candidata;
			}
		}
		return null;
	}
}
