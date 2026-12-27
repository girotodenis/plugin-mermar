package com.dsg.nexusmod.mermar.dominio;

import java.util.Objects;

/**
 * Participante da sala com o token secreto de reconexão. O token é usado
 * apenas pelo servidor para validar a identidade e nunca entra no snapshot
 * enviado aos clientes.
 */
public record MembroSala(String id, String nome, boolean anfitriao, boolean pronto, boolean conectado,
		String tokenReconexao) {

	public MembroSala {
		Objects.requireNonNull(id, "id é obrigatório");
		Objects.requireNonNull(nome, "nome é obrigatório");
		Objects.requireNonNull(tokenReconexao, "token de reconexão é obrigatório");
	}

	/** Cópia imutável com o estado de pronto atualizado. */
	public MembroSala comPronto(boolean novoPronto) {
		return new MembroSala(id, nome, anfitriao, novoPronto, conectado, tokenReconexao);
	}

	/** Cópia imutável com o estado de conexão atualizado. */
	public MembroSala comConectado(boolean novoConectado) {
		return new MembroSala(id, nome, anfitriao, pronto, novoConectado, tokenReconexao);
	}

	/** Projeção pública sem o token de reconexão (seguro para envio a clientes). */
	public SalaSnapshot.Participante paraSnapshot() {
		return new SalaSnapshot.Participante(id, nome, anfitriao, pronto, conectado);
	}
}
