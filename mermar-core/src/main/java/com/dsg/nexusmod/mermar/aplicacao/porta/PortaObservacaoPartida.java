package com.dsg.nexusmod.mermar.aplicacao.porta;

/**
 * Capacidade de observação de atualizações da partida. Toda visão entregue é
 * autorizada exclusivamente para o destinatário autenticado da porta; nenhuma
 * assinatura recebe dados privados de outro jogador.
 */
public interface PortaObservacaoPartida {

	Assinatura assinar(OuvintePartida ouvinte);
}
