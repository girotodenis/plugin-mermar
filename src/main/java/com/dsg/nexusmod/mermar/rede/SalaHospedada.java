package com.dsg.nexusmod.mermar.rede;

import java.util.List;
import java.util.Objects;

/**
 * Informações de acesso exibidas pelo anfitrião ao criar uma sala: endereços
 * IPv4 locais, porta e intervalo de participantes configurado.
 */
public record SalaHospedada(String partidaId, String nomeSala, List<String> enderecos, int porta,
		int limiteMinimo, int limiteMaximo, boolean intervaloConfirmado) {

	public SalaHospedada {
		Objects.requireNonNull(partidaId, "partida é obrigatória");
		Objects.requireNonNull(nomeSala, "nome da sala é obrigatório");
		enderecos = List.copyOf(Objects.requireNonNull(enderecos, "endereços são obrigatórios"));
	}

	public String enderecoPrincipal() {
		return enderecos.isEmpty() ? "127.0.0.1" : enderecos.get(0);
	}

	public String textoEnderecos() {
		if (enderecos.isEmpty()) {
			return "127.0.0.1:" + porta;
		}
		StringBuilder sb = new StringBuilder();
		for (String endereco : enderecos) {
			if (sb.length() > 0) {
				sb.append(", ");
			}
			sb.append(endereco).append(':').append(porta);
		}
		return sb.toString();
	}
}
