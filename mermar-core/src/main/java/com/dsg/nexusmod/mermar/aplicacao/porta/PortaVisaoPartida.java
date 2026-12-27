package com.dsg.nexusmod.mermar.aplicacao.porta;

import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.VisaoJogador;

/** Capacidade de leitura da última visão autorizada para o jogador autenticado. */
public interface PortaVisaoPartida {

	Optional<VisaoJogador> visao();
}
