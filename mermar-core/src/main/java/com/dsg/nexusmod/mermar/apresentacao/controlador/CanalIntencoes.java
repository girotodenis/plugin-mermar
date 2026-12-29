package com.dsg.nexusmod.mermar.apresentacao.controlador;

import java.io.IOException;

import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;

/**
 * Canal pelo qual o controller de apresentação envia intenções tipadas ao
 * adaptador de transporte/porta. O adaptador traduz para o protocolo vigente;
 * nenhuma tela conhece protocolo, JSON do host ou assinatura de rede.
 */
@FunctionalInterface
public interface CanalIntencoes {

	/**
	 * Envia uma intenção tipada ao adaptador de transporte e devolve a
	 * sequência atribuída pelo envio, usada para correlacionar respostas e
	 * resultados.
	 *
	 * @param intencao intenção de caso de uso; não deve ser {@code null}
	 * @return número de sequência devolvido pelo protocolo/transporte
	 * @throws IOException em falha de envio ou ausência de conexão
	 */
	long enviar(IntencaoJogo intencao) throws IOException;
}
