package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/**
 * Capacidade de habilidade de capitão evitar um impacto de canhão causado por
 * pirata em combate, antes de definir os locais atingidos.
 */
public interface EvitarImpactoCanhaoPirataHabilidade extends EfeitoCombateHabilidade {

	/**
	 * Indica se a habilidade pode evitar o impacto no oponente informado.
	 *
	 * @param contexto operações de habilidade no agregado
	 * @param habilidade habilidade com o parâmetro opcional {@code origem}
	 * @param oponenteId id do oponente que disparou
	 * @return {@code true} quando {@code origem} aceita {@code pirata} (ou
	 *         ausente) e o oponente é pirata
	 */
	boolean podeEvitar(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade, String oponenteId);
}
