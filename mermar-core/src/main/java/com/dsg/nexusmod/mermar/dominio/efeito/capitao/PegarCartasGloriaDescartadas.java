package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

/**
 * Habilidade do capitão Thomas Nelson
 * ({@code PEGAR_CARTAS_GLORIA_DESCARTADAS}): permite recolher cartas de glória
 * descartadas por outros jogadores, inclusive em consequência de mortes.
 *
 * <p>Estratégia sem estado e sem parâmetros; o agregado usa a presença de
 * {@link RecolhaCartaGloriaHabilidade} para registrar as cartas descartadas e,
 * no início do turno, oferecer a recolha enquanto houver espaço no limite de
 * mão (D-79).</p>
 */
public enum PegarCartasGloriaDescartadas implements RecolhaCartaGloriaHabilidade {
	INSTANCIA;
}
