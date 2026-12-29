package com.dsg.nexusmod.mermar.aplicacao.porta;

import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;
import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;

/**
 * Capacidade de comandos de uma partida: identifica o jogador autenticado e
 * executa intenções tipadas na autoridade. O método
 * {@link #executar(IntencaoJogo)} pode bloquear aguardando resposta remota e
 * não deve ser chamado na thread de interface.
 */
public interface PortaComandosPartida {

	/** Identidade autenticada dona desta porta (usada como remetente dos comandos). */
	String jogadorId();

	/**
	 * Envia a intenção à autoridade e aguarda o resultado. Pode bloquear em
	 * implementações remotas; não executar na thread de interface.
	 *
	 * @throws FalhaPortaException em falha de transporte/ciclo de vida
	 */
	ResultadoJogo executar(IntencaoJogo intencao);
}
