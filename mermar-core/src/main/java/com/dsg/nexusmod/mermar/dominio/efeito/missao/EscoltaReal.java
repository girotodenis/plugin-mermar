package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

/**
 * Missão "Escolta real" ({@code ESCOLTA_REAL}): transporte de Caracas (P11)
 * a Havana (P02) com prazo.
 *
 * <p>É a única carta de missão com prazo ({@code prazo-acoes=6}), controlado
 * pelo agregado. Quando o prazo expira, a missão falha/é descartada e o hook
 * {@link #aoExpirarPrazo} aplica {@code +1} de recompensa à nação
 * {@code ESPANHA} com motivo {@code MISSAO:<id>}. A conclusão dentro do prazo
 * em P02 paga 20 ouros do catálogo. Estratégia sem estado.</p>
 */
public enum EscoltaReal implements EfeitoMissao {
	INSTANCIA;

	/**
	 * Penalidade por expiração do prazo: adiciona {@code +1} de recompensa à
	 * nação {@code ESPANHA} com motivo {@code MISSAO:<id>}.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador que perdeu o prazo
	 * @param missao missão expirada
	 */
	@Override
	public void aoExpirarPrazo(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
		contexto.adicionarRecompensa(jogadorId, Nacao.ESPANHA, 1, "MISSAO:" + missao.id());
	}
}
