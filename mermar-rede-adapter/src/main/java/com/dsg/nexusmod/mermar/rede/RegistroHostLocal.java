package com.dsg.nexusmod.mermar.rede;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Ponte local (mesmo processo) entre um servidor anfitrião e o cliente local
 * do anfitrião. Não transporta dados pela rede: apenas permite que o cliente
 * local do anfitrião encaminhe comandos e receba eventos sem duplicar a
 * autoridade da partida.
 */
final class RegistroHostLocal {

	private static final Map<Integer, ServidorPartida> SERVIDORES = new ConcurrentHashMap<>();

	private RegistroHostLocal() {
	}

	static void registrar(int porta, ServidorPartida servidor) {
		if (servidor != null) {
			SERVIDORES.put(porta, servidor);
		}
	}

	static void remover(int porta, ServidorPartida servidor) {
		SERVIDORES.remove(porta, servidor);
	}

	static ServidorPartida buscar(int porta) {
		return SERVIDORES.get(porta);
	}
}
