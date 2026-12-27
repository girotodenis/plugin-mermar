package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

/**
 * Missão de corso ({@code CARTA_HOLANDESA_DE_CORSO},
 * {@code CARTA_FRANCESA_DE_CORSO}, {@code CARTA_ESPANHOLA_DE_CORSO} e
 * {@code CARTA_INGLESA_DE_CORSO}), parametrizada pela nação corsária.
 *
 * <p>Cada constante representa a nação cujos navios a carta protege; o
 * registro de efeitos aponta cada código para a constante correspondente. No
 * ataque mercante, {@link #bonusAtaqueMercante} conclui o bônus de
 * {@code bonus-ouro} (padrão 0) quando a nacionalidade atacada difere da nação
 * corsária. A conclusão usa o fluxo genérico {@code DERROTAR_EMBARCACAO} e
 * receber recompensa da própria nação corsária faz a missão falhar no
 * agregado. Estratégia sem estado por constante.</p>
 */
public enum CartaCorsaria implements EfeitoMissao {
	HOLANDA(Nacao.HOLANDA),
	FRANCA(Nacao.FRANCA),
	ESPANHA(Nacao.ESPANHA),
	INGLATERRA(Nacao.INGLATERRA);

	private final Nacao nacao;

	/**
	 * Cria a variante ligada à nação corsária indicada.
	 *
	 * @param nacao nação corsária da carta
	 */
	CartaCorsaria(Nacao nacao) {
		this.nacao = nacao;
	}

	/**
	 * Nação corsária da carta, usada pelo agregado para conceder bônus em
	 * ataques mercantes e para falhar a missão ao ganhar recompensa dessa nação.
	 *
	 * @return nação corsária configurada
	 */
	@Override
	public Nacao nacaoCorsaria() {
		return nacao;
	}

	/**
	 * Concede {@code bonus-ouro} (padrão 0) quando o alvo do ataque mercante
	 * pertence a outra nação que não a corsária; nacionalidade nula também é
	 * tratada como diferente.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador dono da missão
	 * @param missao missão com o parâmetro {@code bonus-ouro}
	 * @param nacionalidade nacionalidade do mercador atacado
	 * @return bônus de ouro ou 0 quando a nacionalidade é a própria nação
	 *         corsária
	 */
	@Override
	public int bonusAtaqueMercante(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			Nacao nacionalidade) {
		return nacao != null && nacionalidade != nacao ? missao.parametroInteiro("bonus-ouro", 0) : 0;
	}
}
