package com.dsg.nexusmod.mermar;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import com.dsg.nexusmod.events.EventBus;
import com.dsg.nexusmod.events.Subscription;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.rpc.PluginCapabilityChanged;
import com.dsg.nexusmod.rpc.PluginRpcClient;
import com.dsg.nexusmod.rpc.PluginRpcResponse;

final class PublicadorZrokRpc implements AutoCloseable {
	static final String CAPABILITY = "nexusmod.zrok";
	static final String ACTION_PUBLICAR = "publicar";
	static final String ACTION_PARAR = "parar";
	static final String ACTION_ESTADO = "estado";

	private final PluginRpcClient client;
	private final Subscription assinaturaCapability;
	private final AtomicBoolean disponivel = new AtomicBoolean();

	PublicadorZrokRpc(EventBus events) {
		if (events == null) {
			client = null;
			assinaturaCapability = null;
			return;
		}
		client = new PluginRpcClient(events);
		assinaturaCapability = client.onCapabilityChanged(CAPABILITY, this::aoDisponibilidade);
	}

	boolean disponivel() {
		return disponivel.get();
	}

	private void aoDisponibilidade(PluginCapabilityChanged evento) {
		disponivel.set(evento.available());
	}

	String publicar(int portaLocal, String token) throws Exception {
		if (client == null || !disponivel.get()) {
			throw new IllegalStateException(
					"Para publicar para internet, instale o plugin-zrok.");
		}
		JsonObject payload = JsonObject.builder()
				.put("portaLocal", java.math.BigDecimal.valueOf(portaLocal))
				.put("token", token == null ? "" : token)
				.build();
		PluginRpcResponse resposta = client.call(CAPABILITY, ACTION_PUBLICAR, payload,
				Duration.ofSeconds(30)).get(35, TimeUnit.SECONDS);
		if (!resposta.success()) {
			throw new IllegalStateException(
					resposta.errorMessage() == null ? "Falha ao publicar pela internet" : resposta.errorMessage());
		}
		return resposta.payload().getString("url").orElse("");
	}

	void parar() throws Exception {
		if (client == null || !disponivel.get()) {
			return;
		}
		PluginRpcResponse resposta = client.call(CAPABILITY, ACTION_PARAR, JsonObject.empty(),
				Duration.ofSeconds(10)).get(12, TimeUnit.SECONDS);
		if (!resposta.success()) {
			throw new IllegalStateException(
					resposta.errorMessage() == null ? "Falha ao parar publicação" : resposta.errorMessage());
		}
	}

	CompletableFuture<PluginRpcResponse> estado() {
		if (client == null || !disponivel.get()) {
			return CompletableFuture.failedFuture(
					new IllegalStateException("Para publicar para internet, instale o plugin-zrok."));
		}
		return client.call(CAPABILITY, ACTION_ESTADO, JsonObject.empty(), Duration.ofSeconds(5));
	}

	@Override
	public void close() {
		if (assinaturaCapability != null) {
			assinaturaCapability.unsubscribe();
		}
		if (client != null) {
			client.close();
		}
	}
}
