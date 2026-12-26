package com.dsg.nexusmod.network;

import java.util.Objects;

/**
 * Envelope genérico de mensagem entre jogadores/servidor. O payload é opaco
 * para a API: cada jogo define e valida seu próprio formato e versão.
 */
public record MensagemRede(String gameId, VersaoProtocolo versaoProtocolo, String tipo, String payload,
		long sequencia) {

	public MensagemRede {
		gameId = Objects.requireNonNull(gameId, "gameId é obrigatório").trim();
		versaoProtocolo = Objects.requireNonNull(versaoProtocolo, "versão do protocolo é obrigatória");
		tipo = Objects.requireNonNull(tipo, "tipo é obrigatório").trim();
		if (gameId.isEmpty() || tipo.isEmpty()) {
			throw new IllegalArgumentException("Mensagem exige gameId e tipo não vazios");
		}
		payload = payload == null ? "" : payload;
		if (sequencia < 0) {
			throw new IllegalArgumentException("Sequência não pode ser negativa: " + sequencia);
		}
	}

	public static MensagemRede de(String gameId, VersaoProtocolo versaoProtocolo, String tipo, String payload) {
		return new MensagemRede(gameId, versaoProtocolo, tipo, payload, 0);
	}

	public static MensagemRede comSequencia(String gameId, VersaoProtocolo versaoProtocolo, String tipo,
			String payload, long sequencia) {
		return new MensagemRede(gameId, versaoProtocolo, tipo, payload, sequencia);
	}
}
