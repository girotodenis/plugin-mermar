package com.dsg.nexusmod.mermar.rede;

/** Tipos de mensagem do protocolo da sala e da partida em rede local. */
public enum TipoMensagem {
	ENTRAR,
	BEM_VINDO,
	ESTADO_SALA,
	PRONTO,
	INICIAR,
	SAIR,
	COMANDO,
	RESULTADO_COMANDO,
	ESTADO_PARTIDA,
	ERRO,
	PING,
	PONG
}
