package com.dsg.nexusmod.network;

import java.util.Map;
import java.util.Objects;

/** Opções de criação de uma sala local genérica. */
public record OpcoesSala(String gameId, VersaoProtocolo versaoProtocolo, String nomeSala, String nomeAnfitriao,
		int porta, String senha, int limiteMinimoJogadores, int limiteMaximoJogadores,
		Map<String, String> parametros) {

	public OpcoesSala {
		gameId = Objects.requireNonNull(gameId, "gameId é obrigatório").trim();
		versaoProtocolo = Objects.requireNonNull(versaoProtocolo, "versão do protocolo é obrigatória");
		nomeSala = Objects.requireNonNull(nomeSala, "nome da sala é obrigatório").trim();
		nomeAnfitriao = Objects.requireNonNull(nomeAnfitriao, "nome do anfitrião é obrigatório").trim();
		if (gameId.isEmpty() || nomeSala.isEmpty() || nomeAnfitriao.isEmpty()) {
			throw new IllegalArgumentException("gameId, nome da sala e nome do anfitrião são obrigatórios");
		}
		if (porta < 0 || porta > 65535) {
			throw new IllegalArgumentException("Porta inválida: " + porta);
		}
		senha = senha == null ? "" : senha.trim();
		if (limiteMinimoJogadores < 1 || limiteMaximoJogadores < limiteMinimoJogadores) {
			throw new IllegalArgumentException("Limites de jogadores inválidos");
		}
		parametros = parametros == null ? Map.of() : Map.copyOf(parametros);
	}

	public static OpcoesSala de(String gameId, VersaoProtocolo versaoProtocolo, String nomeSala,
			String nomeAnfitriao, int porta, int limiteMinimo, int limiteMaximo) {
		return new OpcoesSala(gameId, versaoProtocolo, nomeSala, nomeAnfitriao, porta, "", limiteMinimo,
				limiteMaximo, Map.of());
	}

	public OpcoesSala comSenha(String novaSenha) {
		return new OpcoesSala(gameId, versaoProtocolo, nomeSala, nomeAnfitriao, porta, novaSenha,
				limiteMinimoJogadores, limiteMaximoJogadores, parametros);
	}
}
