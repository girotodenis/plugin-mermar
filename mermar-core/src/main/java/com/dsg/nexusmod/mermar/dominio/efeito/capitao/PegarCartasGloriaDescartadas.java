package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

/**
 * Habilidade do capitão Thomas Nelson
 * ({@code PEGAR_CARTAS_GLORIA_DESCARTADAS}): permite recolher cartas de glória
 * descartadas por outros jogadores, inclusive em consequência de mortes.
 *
 * <p>Estratégia sem estado e sem parâmetros; o agregado usa a presença de
 * {@link RecolhaCartaGloriaHabilidade} para registrar as cartas descartadas e
 * abrir a escolha de recolha. Momento e limite permanecem definidos pelo
 * agregado/regras pendentes de catálogo.</p>
 */
public enum PegarCartasGloriaDescartadas implements RecolhaCartaGloriaHabilidade {
	INSTANCIA;
}
