package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.events.EventBus;
import com.dsg.nexusmod.events.Subscription;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.rpc.PluginCapabilityChanged;
import com.dsg.nexusmod.rpc.PluginRpcRequest;
import com.dsg.nexusmod.rpc.PluginRpcResponse;

class PublicadorZrokRpcTest {

	@Test
	void detectaPluginJaAtivoConsultandoEstadoSemEventoDeCapability() {
		try (PublicadorZrokRpc publicador = new PublicadorZrokRpc(new EventBusFalso(true))) {
			aguardar(publicador::disponivel, 2000);
			assertTrue(publicador.disponivel());
		}
	}

	@Test
	void eventoDeCapabilityLigaEDesligaDisponibilidade() {
		EventBusFalso bus = new EventBusFalso(false);
		try (PublicadorZrokRpc publicador = new PublicadorZrokRpc(bus)) {
			bus.publish(new PluginCapabilityChanged(
					PublicadorZrokRpc.CAPABILITY, "plugin-zrok", true));
			assertTrue(publicador.disponivel());
			bus.publish(new PluginCapabilityChanged(
					PublicadorZrokRpc.CAPABILITY, "plugin-zrok", false));
			assertFalse(publicador.disponivel());
		}
	}

	private static void aguardar(BooleanSupplier condicao, long timeoutMs) {
		long prazo = System.nanoTime() + timeoutMs * 1_000_000L;
		while (System.nanoTime() < prazo) {
			if (condicao.getAsBoolean()) {
				return;
			}
			try {
				Thread.sleep(10);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				throw new AssertionError("Interrompido durante a espera", e);
			}
		}
		assertTrue(condicao.getAsBoolean(), "Tempo esgotado aguardando condição");
	}

	private static final class EventBusFalso implements EventBus {

		private final Map<Class<?>, List<Consumer<Object>>> ouvintes = new ConcurrentHashMap<>();
		private final boolean respondeEstado;

		private EventBusFalso(boolean respondeEstado) {
			this.respondeEstado = respondeEstado;
		}

		@SuppressWarnings("unchecked")
		@Override
		public <T> Subscription subscribe(Class<T> eventType, Consumer<T> listener) {
			Consumer<Object> adaptado = evento -> listener.accept((T) evento);
			ouvintes.computeIfAbsent(eventType, chave -> new CopyOnWriteArrayList<>()).add(adaptado);
			return () -> ouvintes.getOrDefault(eventType, List.of()).remove(adaptado);
		}

		@Override
		public <T> void publish(T event) {
			if (event instanceof PluginRpcRequest request) {
				if (respondeEstado && PublicadorZrokRpc.CAPABILITY.equals(request.capability())
						&& PublicadorZrokRpc.ACTION_ESTADO.equals(request.action())) {
					publish(PluginRpcResponse.success(request, JsonObject.empty()));
				}
				return;
			}
			for (Consumer<Object> ouvinte : List.copyOf(ouvintes.getOrDefault(event.getClass(), List.of()))) {
				ouvinte.accept(event);
			}
		}
	}
}
