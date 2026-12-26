package com.dsg.nexusmod.network.provedor;

import org.pf4j.Extension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.di.Inject;
import com.dsg.nexusmod.events.Observer;
import com.dsg.nexusmod.events.ObserverExtension;
import com.dsg.nexusmod.network.rpc.ProtocoloRpcRede;
import com.dsg.nexusmod.network.rpc.ServidorRpcRede;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.rpc.PluginCapabilityChanged;
import com.dsg.nexusmod.rpc.PluginRpcRequest;
import com.dsg.nexusmod.ui.lifecycle.OnDispose;
import com.dsg.nexusmod.ui.lifecycle.OnInit;

/**
 * Expõe o provedor de rede via capability RPC {@code nexusmod.network} no
 * EventBus do host e publica a disponibilidade ao iniciar/encerrar.
 */
@Extension
public class RedeExtension implements ObserverExtension {

	private static final Logger LOG = LoggerFactory.getLogger(RedeExtension.class);

	@Inject
	private PluginServices services;

	private volatile ProvedorRedeTcp provedor;
	private volatile ServidorRpcRede servidorRpc;

	@OnInit
	public void onInit() {
		PluginServices atuais = services;
		if (atuais == null) {
			LOG.warn("PluginServices não injetado; provedor de rede não será iniciado");
			return;
		}
		if (servidorRpc != null) {
			return;
		}
		ProvedorRedeTcp novoProvedor = new ProvedorRedeTcp();
		servidorRpc = new ServidorRpcRede(atuais.events(), novoProvedor);
		provedor = novoProvedor;
		try {
			atuais.events().publish(new PluginCapabilityChanged(ProtocoloRpcRede.CAPABILITY,
					ProtocoloRpcRede.PROVIDER_ID, true));
		} catch (RuntimeException e) {
			LOG.warn("Falha ao publicar disponibilidade do provedor de rede: {}", e.getMessage());
		}
		LOG.info("Provedor de rede NexusMod iniciado");
	}

	@OnDispose
	public void onDispose() {
		PluginServices atuais = services;
		ServidorRpcRede atual = servidorRpc;
		servidorRpc = null;
		provedor = null;
		if (atuais != null) {
			try {
				atuais.events().publish(new PluginCapabilityChanged(ProtocoloRpcRede.CAPABILITY,
						ProtocoloRpcRede.PROVIDER_ID, false));
			} catch (RuntimeException e) {
				LOG.debug("Falha ao publicar indisponibilidade do provedor de rede: {}", e.getMessage());
			}
		}
		if (atual != null) {
			atual.close();
		}
	}

	@Observer(async = true)
	public void onRpcRequest(PluginRpcRequest request) {
		ServidorRpcRede atual = servidorRpc;
		if (atual == null) {
			return;
		}
		atual.handle(request);
	}

	ProvedorRedeTcp provedor() {
		return provedor;
	}
}
