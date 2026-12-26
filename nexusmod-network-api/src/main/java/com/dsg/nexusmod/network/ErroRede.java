package com.dsg.nexusmod.network;

import java.util.Objects;

/** Falha reportada por evento de sessão. */
public record ErroRede(String codigo, String mensagem) {

	public ErroRede {
		codigo = Objects.requireNonNull(codigo, "código é obrigatório").trim();
		mensagem = mensagem == null ? "" : mensagem;
		if (codigo.isEmpty()) {
			throw new IllegalArgumentException("Código de erro é obrigatório");
		}
	}
}
