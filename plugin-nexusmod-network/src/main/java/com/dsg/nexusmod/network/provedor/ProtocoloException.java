package com.dsg.nexusmod.network.provedor;

import java.io.IOException;

/** Violação de enquadramento ou de formato na leitura de mensagens. */
public class ProtocoloException extends IOException {

	private static final long serialVersionUID = 1L;

	public ProtocoloException(String message) {
		super(message);
	}

	public ProtocoloException(String message, Throwable cause) {
		super(message, cause);
	}
}
