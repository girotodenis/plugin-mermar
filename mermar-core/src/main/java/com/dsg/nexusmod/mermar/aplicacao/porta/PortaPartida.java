package com.dsg.nexusmod.mermar.aplicacao.porta;

/**
 * Porta de acesso de uma partida para um jogador autenticado, composta pelas
 * capacidades segregadas de comandos, visão, sala, observação e ciclo de vida.
 * A autoridade permanece no servidor/agregado: o cliente envia intenções
 * tipadas e recebe apenas resultados e visões autorizadas para a própria
 * identidade. Consumidores que precisam de uma única capacidade podem depender
 * da interface menor correspondente.
 */
public interface PortaPartida extends PortaComandosPartida, PortaVisaoPartida, PortaSalaPartida,
		PortaObservacaoPartida, PortaCicloVidaPartida, AutoCloseable {
}
