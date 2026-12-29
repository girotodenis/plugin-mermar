package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

/**
 * Capacidade de habilidade de capitão recolher cartas de glória descartadas
 * por outros jogadores, inclusive as descartadas por morte.
 *
 * <p>Interface de marca: o agregado registra as cartas descartadas para os
 * jogadores que possuem a capacidade e abre a escolha de recolha quando há
 * mais de uma carta disponível. Não há parâmetros próprios.</p>
 */
public interface RecolhaCartaGloriaHabilidade extends EstrategiaHabilidadeCapitao {
}
