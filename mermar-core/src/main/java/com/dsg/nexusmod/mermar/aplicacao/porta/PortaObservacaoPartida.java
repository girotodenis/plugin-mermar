package com.dsg.nexusmod.mermar.aplicacao.porta;

/**
 * Capacidade de observação de atualizações da partida. Toda visão entregue é
 * autorizada exclusivamente para o destinatário autenticado da porta; nenhuma
 * assinatura recebe dados privados de outro jogador.
 */
public interface PortaObservacaoPartida {

	/**
	 * Assina um ouvinte de atualizações do jogador autenticado.
	 *
	 * @param ouvinte callback de visão/resultado/erro/conexão
	 * @return assinatura cancelável (cancelar é idempotente)
	 */
	Assinatura assinar(OuvintePartida ouvinte);
}
