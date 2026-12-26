package com.dsg.nexusmod.network;

import java.util.Objects;

/** Participante de uma sala com estado público. Tokens nunca entram aqui. */
public record JogadorRede(String id, String nome, boolean anfitriao, boolean pronto, boolean conectado) {

	public JogadorRede {
		id = Objects.requireNonNull(id, "id do jogador é obrigatório").trim();
		nome = Objects.requireNonNull(nome, "nome do jogador é obrigatório").trim();
		if (id.isEmpty() || nome.isEmpty()) {
			throw new IllegalArgumentException("id e nome do jogador são obrigatórios");
		}
	}
}
