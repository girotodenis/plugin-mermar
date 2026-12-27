package com.dsg.nexusmod.mermar.aplicacao.porta;

/**
 * Falha de transporte/ciclo de vida da porta de partida (não é rejeição de
 * regra). Rejeições de regra trafegam como {@code RegraJogoException} ou
 * {@link ErroJogo}; esta exceção cobre porta fechada, falta de conexão,
 * timeout, protocolo inválido e identidade inválida. Código nulo/vazio é
 * normalizado para {@link #SEM_CONEXAO}.
 */
public final class FalhaPortaException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public static final String FECHADA = "PORTA_FECHADA";
	public static final String SEM_CONEXAO = "SEM_CONEXAO";
	public static final String TEMPO_ESGOTADO = "TEMPO_ESGOTADO";
	public static final String PROTOCOLO = "PROTOCOLO_INVALIDO";
	public static final String IDENTIDADE = "IDENTIDADE_INVALIDA";

	private final String codigo;

	public FalhaPortaException(String codigo, String mensagem) {
		super(mensagem);
		this.codigo = codigo == null || codigo.isBlank() ? SEM_CONEXAO : codigo;
	}

	public FalhaPortaException(String codigo, String mensagem, Throwable causa) {
		super(mensagem, causa);
		this.codigo = codigo == null || codigo.isBlank() ? SEM_CONEXAO : codigo;
	}

	/** Código estável da falha de porta (ex.: {@link #FECHADA}). */
	public String codigo() {
		return codigo;
	}
}
