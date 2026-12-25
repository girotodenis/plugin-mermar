package com.dsg.nexusmod.mermar.apresentacao.controlador;

import com.dsg.nexusmod.mermar.aplicacao.porta.Assinatura;

/** Fonte de atualizações tipadas (partida/sala/resultado/erro/conexão) para telas. */
public interface FonteAtualizacoesPartida {

	Assinatura assinar(OuvinteTelaPartida ouvinte);
}
