package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;

/**
 * Capacidade de especialista cancelar um impacto pendente no próprio navio
 * (ex.: Mestre atirador cancela um impacto em {@code CANHOES}).
 *
 * <p>O agregado consulta esta capacidade no combate naval e no ataque mercante
 * antes de aplicar o dano. A capacidade é sem estado; o limite de uso por
 * batalha/ataque fica no estado do combate ({@code EstadoCombateNaval}) e do
 * ataque ({@code AtaqueMercante}), limpo ao final.</p>
 */
public interface EfeitoMitigacaoImpactoEspecialista extends EstrategiaEspecialista {

	/**
	 * Indica se o especialista pode cancelar um impacto no local e contexto
	 * informados.
	 *
	 * @param local    local do impacto pendente
	 * @param contexto contexto de uso (combate naval, ataque mercante etc.)
	 * @return {@code true} quando o cancelamento é permitido
	 */
	boolean podeMitigarImpactoEm(LocalImpacto local, ContextoUso contexto);

	/**
	 * Rótulo curto do especialista exibido nas decisões de cancelamento de
	 * impacto.
	 *
	 * @return rótulo legível do especialista
	 */
	String rotuloMitigacaoImpacto();
}
