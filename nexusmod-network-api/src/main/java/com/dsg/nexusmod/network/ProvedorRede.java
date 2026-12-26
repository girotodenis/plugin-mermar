package com.dsg.nexusmod.network;

import java.util.Set;

/**
 * Serviço genérico de salas e mensagens de rede. Implementações devem ser
 * seguras para uso concorrente e entregar eventos fora de locks internos, em
 * ordem por sessão, sem duplicar uma mesma mensagem recebida.
 */
public interface ProvedorRede extends AutoCloseable {

	String idProvedor();

	Set<CapacidadeRede> capacidades() throws FalhaRedeException;

	SessaoRede criarSala(OpcoesSala opcoes) throws FalhaRedeException;

	SessaoRede entrar(OpcoesEntrada opcoes) throws FalhaRedeException;

	void fechar();

	@Override
	default void close() {
		fechar();
	}
}
