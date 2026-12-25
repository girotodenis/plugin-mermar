package com.dsg.nexusmod.mermar.rede;

/**
 * Endereço público (host e porta) devolvido pelo túnel após a publicação da
 * sala. O texto {@code host:porta} é o que o anfitrião compartilha.
 */
public record EnderecoPublico(String host, int porta) {

	public EnderecoPublico {
		if (host == null || host.isBlank()) {
			throw new IllegalArgumentException("Endereço público é obrigatório");
		}
		host = host.trim();
		if (porta < 1 || porta > 65535) {
			throw new IllegalArgumentException("Porta pública inválida: " + porta);
		}
	}

	public String texto() {
		return host + ":" + porta;
	}
}
