package com.dsg.nexusmod.network;

import java.util.Objects;

/** Falha explícita de uma operação da API de rede. */
public class FalhaRedeException extends Exception {

	private static final long serialVersionUID = 1L;

	public static final String JOGO_INCOMPATIVEL = "jogo_incompativel";
	public static final String VERSAO_INCOMPATIVEL = "versao_incompativel";
	public static final String SENHA_INVALIDA = "senha_invalida";
	public static final String SALA_CHEIA = "sala_cheia";
	public static final String PARTIDA_JA_INICIADA = "partida_ja_iniciada";
	public static final String NAO_ANFITRIAO = "nao_anfitriao";
	public static final String NAO_CONECTADO = "nao_conectado";
	public static final String IDENTIDADE_INVALIDA = "identidade_invalida";
	public static final String SALA_NAO_ENCONTRADA = "sala_nao_encontrada";
	public static final String SESSAO_DESCONHECIDA = "sessao_desconhecida";
	public static final String PAYLOAD_INVALIDO = "payload_invalido";
	public static final String TEMPO_ESGOTADO = "tempo_esgotado";
	public static final String PROVEDOR_INDISPONIVEL = "provedor_indisponivel";
	public static final String OPERACAO_NAO_SUPORTADA = "operacao_nao_suportada";
	public static final String CONEXAO_RECUSADA = "conexao_recusada";
	public static final String ERRO_INTERNO = "erro_interno";

	private final String codigo;

	public FalhaRedeException(String codigo, String mensagem) {
		super(mensagem == null ? "" : mensagem);
		this.codigo = Objects.requireNonNull(codigo, "código é obrigatório").trim();
		if (this.codigo.isEmpty()) {
			throw new IllegalArgumentException("Código de falha é obrigatório");
		}
	}

	public FalhaRedeException(String codigo, String mensagem, Throwable causa) {
		super(mensagem == null ? "" : mensagem, causa);
		this.codigo = Objects.requireNonNull(codigo, "código é obrigatório").trim();
		if (this.codigo.isEmpty()) {
			throw new IllegalArgumentException("Código de falha é obrigatório");
		}
	}

	public String codigo() {
		return codigo;
	}
}
