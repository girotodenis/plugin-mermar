package com.dsg.nexusmod.network;

import java.util.Objects;

/** Mensagem entregue a uma sessão, com o remetente identificado pelo provedor. */
public record MensagemRecebida(String remetenteId, MensagemRede mensagem) {

	public MensagemRecebida {
		remetenteId = remetenteId == null ? "" : remetenteId.trim();
		mensagem = Objects.requireNonNull(mensagem, "mensagem é obrigatória");
	}
}
