package com.dsg.nexusmod.mermar.aplicacao.porta;

/**
 * Estado de conexão exposto pela porta de partida, neutro de tecnologia.
 * {@link #CONECTADO} é o único estado que permite envio de comandos e não
 * interrompe rotas de movimento; os demais representam indisponibilidade.
 */
public enum EstadoConexao {
	DESCONECTADO, CONECTANDO, CONECTADO, RECONECTANDO, ERRO
}
