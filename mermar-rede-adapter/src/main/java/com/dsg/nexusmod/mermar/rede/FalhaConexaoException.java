package com.dsg.nexusmod.mermar.rede;

import java.io.IOException;

/** Falha ao conectar, reconectar ou enviar mensagem pela rede. */
public class FalhaConexaoException extends IOException {

	private static final long serialVersionUID = 1L;

	private final String codigo;

	public FalhaConexaoException(String mensagem) {
		this(mensagem, CodigosErro.CONEXAO_RECUSADA, null);
	}

	public FalhaConexaoException(String mensagem, Throwable causa) {
		this(mensagem, CodigosErro.CONEXAO_RECUSADA, causa);
	}

	public FalhaConexaoException(String mensagem, String codigo) {
		this(mensagem, codigo, null);
	}

	public FalhaConexaoException(String mensagem, String codigo, Throwable causa) {
		super(mensagem, causa);
		this.codigo = codigo == null ? CodigosErro.CONEXAO_RECUSADA : codigo;
	}

	public String codigo() {
		return codigo;
	}
}
