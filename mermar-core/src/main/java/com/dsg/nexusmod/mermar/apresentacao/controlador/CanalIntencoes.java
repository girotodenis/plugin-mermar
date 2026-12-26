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

	long enviar(IntencaoJogo intencao) throws IOException;
}
