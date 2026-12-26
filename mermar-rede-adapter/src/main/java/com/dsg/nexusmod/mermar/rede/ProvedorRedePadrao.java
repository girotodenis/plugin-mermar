package com.dsg.nexusmod.mermar.rede;

import java.util.ServiceLoader;

import com.dsg.nexusmod.network.ProvedorRede;

/**
 * Localiza um provedor da API genérica de rede via {@link ServiceLoader} no
 * classloader do próprio consumidor (o provedor pode estar sombreado no JAR do
 * plugin ou disponível no classpath de testes).
 */
final class ProvedorRedePadrao {

	private ProvedorRedePadrao() {
	}

	static ProvedorRede novo() throws com.dsg.nexusmod.network.FalhaRedeException {
		ClassLoader classLoader = ProvedorRedePadrao.class.getClassLoader();
		for (ProvedorRede provedor : ServiceLoader.load(ProvedorRede.class, classLoader)) {
			return provedor;
		}
		throw new com.dsg.nexusmod.network.FalhaRedeException(
				com.dsg.nexusmod.network.FalhaRedeException.PROVEDOR_INDISPONIVEL,
				"Nenhum provedor de rede disponível no classpath; instale o plugin nexusmod-network");
	}
}
