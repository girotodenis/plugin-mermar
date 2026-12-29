package com.dsg.nexusmod.mermar.dominio.efeito.modificacao;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;

/**
 * Capacidade de modificação disparar antes da primeira rodada do combate naval
 * (ex.: Armas de longo alcance: 1 dado por Canhão, 1 impacto por sucesso).
 *
 * <p>A máquina de combate naval consulta esta capacidade antes da primeira
 * rodada; o bloqueio por Neblina é verificado pelo estado do combate. Armas
 * especiais banidas pela regra são declaradas em {@link #armasEspeciaisBanidas()}.</p>
 */
public interface DisparoAntesPrimeiraRodadaModificacao extends EstrategiaModificacao {

	/**
	 * Indica se a modificação pode disparar no contexto informado.
	 *
	 * @param contexto contexto de uso (combate naval etc.)
	 * @return {@code true} quando o disparo antecipado é permitido
	 */
	boolean podeDispararAntes(ContextoUso contexto);

	/**
	 * Quantidade de dados rolados no disparo antecipado para a quantidade de
	 * canhões informada.
	 *
	 * @param canhoes valor de Canhão do navio
	 * @return quantidade de dados a rolar
	 */
	int dadosDisparo(int canhoes);

	/**
	 * Nomes das armas especiais banidas junto com o disparo antecipado.
	 *
	 * @return conjunto imutável de armas especiais banidas
	 */
	default java.util.Set<String> armasEspeciaisBanidas() {
		return java.util.Set.of();
	}
}
