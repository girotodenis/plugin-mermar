package com.dsg.nexusmod.mermar.apresentacao.controlador;

import com.dsg.nexusmod.mermar.aplicacao.porta.Assinatura;

/** Fonte de atualizações tipadas (partida/sala/resultado/erro/conexão) para telas. */
public interface FonteAtualizacoesPartida {

	/**
	 * Registra um ouvinte para receber atualizações tipadas.
	 *
	 * @param ouvinte ouvinte da tela; não nulo
	 * @return assinatura para cancelar o registro de forma idempotente
	 */
	Assinatura assinar(OuvinteTelaPartida ouvinte);
}
