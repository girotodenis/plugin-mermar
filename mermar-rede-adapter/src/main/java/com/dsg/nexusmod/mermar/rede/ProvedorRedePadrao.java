package com.dsg.nexusmod.mermar.rede;

import java.util.ServiceLoader;

import com.dsg.nexusmod.network.ProvedorRede;

/**
 * Localiza um provedor da API genérica de rede via {@link ServiceLoader} para
 * uso local e em testes. No plugin integrado, o provedor é obtido pelo
 * mecanismo RPC do NexusMod e injetado explicitamente.
 */
final class ProvedorRedePadrao {

	private ProvedorRedePadrao() {
	}

	static ProvedorRede novo() throws com.dsg.nexusmod.network.FalhaRedeException {
		for (ProvedorRede provedor : ServiceLoader.load(ProvedorRede.class)) {
			return provedor;
		}
		throw new com.dsg.nexusmod.network.FalhaRedeException(
				com.dsg.nexusmod.network.FalhaRedeException.PROVEDOR_INDISPONIVEL,
				"Nenhum provedor de rede disponível no classpath; instale o plugin nexusmod-network");
	}
}
