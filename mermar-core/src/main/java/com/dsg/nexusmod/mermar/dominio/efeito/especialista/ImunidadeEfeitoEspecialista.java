package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import java.util.Set;

/**
 * Capacidade de especialista tornar o jogador imune a efeitos/cartas
 * específicos (ex.: Médico imune a Praga; Observador imune a Neblina e
 * Escolta).
 *
 * <p>Complementa {@link ImunidadeMalandragemEspecialista} generalizando os
 * códigos imunizados. As estratégias consultam esta capacidade antes de aplicar
 * o efeito ao alvo.</p>
 */
public interface ImunidadeEfeitoEspecialista extends EstrategiaEspecialista {

	/**
	 * Códigos de efeito ({@code EfeitoCarta}) contra os quais o especialista
	 * torna o jogador imune.
	 *
	 * @return conjunto imutável de códigos imunizados
	 */
	Set<String> efeitosImunizados();
}
