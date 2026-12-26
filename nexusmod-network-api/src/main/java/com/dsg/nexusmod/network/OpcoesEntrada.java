package com.dsg.nexusmod.network;

import java.util.Objects;

/** Opções para entrar em uma sala gerenciada por um provedor de rede. */
public record OpcoesEntrada(String gameId, VersaoProtocolo versaoProtocolo, String host, int porta, String nome,
		String senha) {

	public OpcoesEntrada {
		gameId = Objects.requireNonNull(gameId, "gameId é obrigatório").trim();
		versaoProtocolo = Objects.requireNonNull(versaoProtocolo, "versão do protocolo é obrigatória");
		host = Objects.requireNonNull(host, "host é obrigatório").trim();
		nome = Objects.requireNonNull(nome, "nome do jogador é obrigatório").trim();
		if (gameId.isEmpty() || host.isEmpty() || nome.isEmpty()) {
			throw new IllegalArgumentException("gameId, host e nome são obrigatórios");
		}
		if (porta < 1 || porta > 65535) {
			throw new IllegalArgumentException("Porta inválida: " + porta);
		}
		senha = senha == null ? "" : senha.trim();
	}

	public static OpcoesEntrada de(String gameId, VersaoProtocolo versaoProtocolo, String host, int porta,
			String nome) {
		return new OpcoesEntrada(gameId, versaoProtocolo, host, porta, nome, "");
	}
}
