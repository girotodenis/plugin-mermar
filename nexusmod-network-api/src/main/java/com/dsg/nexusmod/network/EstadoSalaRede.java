package com.dsg.nexusmod.network;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Retrato imutável e público de uma sala gerenciada pelo provedor. */
public record EstadoSalaRede(String id, String gameId, VersaoProtocolo versaoProtocolo, String nome,
		String anfitriaoId, boolean iniciada, int limiteMinimo, int limiteMaximo, List<JogadorRede> jogadores) {

	public EstadoSalaRede {
		id = Objects.requireNonNull(id, "id da sala é obrigatório").trim();
		gameId = Objects.requireNonNull(gameId, "gameId é obrigatório").trim();
		versaoProtocolo = Objects.requireNonNull(versaoProtocolo, "versão do protocolo é obrigatória");
		nome = Objects.requireNonNull(nome, "nome da sala é obrigatório").trim();
		anfitriaoId = Objects.requireNonNull(anfitriaoId, "anfitrião é obrigatório").trim();
		if (id.isEmpty() || gameId.isEmpty() || nome.isEmpty() || anfitriaoId.isEmpty()) {
			throw new IllegalArgumentException("Sala exige id, jogo, nome e anfitrião não vazios");
		}
		if (limiteMinimo < 1 || limiteMaximo < limiteMinimo) {
			throw new IllegalArgumentException("Limites de jogadores inválidos");
		}
		jogadores = List.copyOf(Objects.requireNonNull(jogadores, "jogadores são obrigatórios"));
	}

	public Optional<JogadorRede> jogador(String idJogador) {
		return jogadores.stream().filter(jogador -> jogador.id().equals(idJogador)).findFirst();
	}

	public boolean todosProntos() {
		return !jogadores.isEmpty() && jogadores.stream().allMatch(JogadorRede::pronto);
	}

	public boolean todosConectados() {
		return !jogadores.isEmpty() && jogadores.stream().allMatch(JogadorRede::conectado);
	}
}
