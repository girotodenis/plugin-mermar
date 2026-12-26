package com.dsg.nexusmod.network.provedor;

/**
 * Gateway local que expõe o servidor TCP da partida por WebSocket (usado como
 * alvo do {@code zrok share public}). {@link #porta()} devolve a porta HTTP
 * local efetiva.
 */
public interface GatewayLocal extends AutoCloseable {

	int porta();

	void parar();

	@Override
	default void close() {
		parar();
	}
}
